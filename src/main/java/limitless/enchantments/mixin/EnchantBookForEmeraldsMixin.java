package limitless.enchantments.mixin;

import java.util.Iterator;
import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import limitless.enchantments.LimitlessEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;

// 26.x made villager trades data-driven, so EnchantBookForEmeralds no longer exists.
// Vanilla still picks the enchantment; level and price are rerolled with the original formulas.
@Mixin(VillagerTrade.class)
public class EnchantBookForEmeraldsMixin {
    @Inject(at = @At("RETURN"), method = "getOffer", cancellable = true)
    private void create(LootContext context, CallbackInfoReturnable<MerchantOffer> info) {
        MerchantOffer offer = info.getReturnValue();
        if (offer == null || !offer.getResult().is(Items.ENCHANTED_BOOK))
            return;

        Iterator<Holder<Enchantment>> entries = offer.getResult()
            .getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
            .keySet().iterator();
        if (!entries.hasNext())
            return;

        RandomSource random = context.getRandom();
        Holder<Enchantment> registryEntry = entries.next();
        Enchantment enchantment = registryEntry.value();
        int i = enchantment.getMinLevel();
        int j = enchantment.getMaxLevel();
        if (LimitlessEnchantments.blackListedEnchantments.contains(registryEntry.getRegisteredName()))
            j = enchantment.definition().maxLevel();

        int k = Mth.nextInt(random, i, j);
        if (LimitlessEnchantments.MAX_TRADE_LEVEL > 0)
            k = Mth.nextInt(random, Math.min(i, LimitlessEnchantments.MAX_TRADE_LEVEL), LimitlessEnchantments.MAX_TRADE_LEVEL);
        else if (LimitlessEnchantments.MAX_TRADE_LEVEL == -1)
            k = Mth.nextInt(random, i, enchantment.definition().maxLevel());

        ItemStack itemStack = EnchantmentHelper.createBook(new EnchantmentInstance(registryEntry, k));

        int l;
        int baseCost = 5 + random.nextInt(5);
        int scalingCost = (int) (Math.log(k + 1) * 10);

        if (LimitlessEnchantments.REBALANCED_TRADES)
            l = baseCost + scalingCost;
        else
            l = 2 + random.nextInt(5 + k * 10) + 3 * k;
        if (registryEntry.is(EnchantmentTags.DOUBLE_TRADE_PRICE))
            l *= 2;

        l = Math.min(l, 64);

        info.setReturnValue(new MerchantOffer(new ItemCost(Items.EMERALD, l), Optional.of(new ItemCost(Items.BOOK)), itemStack,
            offer.getMaxUses(), offer.getXp(), offer.getPriceMultiplier()));
    }
}
