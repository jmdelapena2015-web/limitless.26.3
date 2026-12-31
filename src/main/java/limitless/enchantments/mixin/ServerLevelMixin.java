package limitless.enchantments.mixin;

import java.util.function.BooleanSupplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import limitless.enchantments.LimitlessEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.item.enchantment.Enchantment;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Inject(at = @At("TAIL"), method = "<init>")
    public void init(CallbackInfo info) {
        ServerLevel world = (ServerLevel) (Object) this;
        LimitlessEnchantments.loadSettings(world);
    }

    @Inject(at = @At("TAIL"), method = "tick")
    public void tick(BooleanSupplier shouldKeepTicking, CallbackInfo info) {
        @SuppressWarnings("resource")
        ServerLevel world = (ServerLevel) (Object) this;
        TickRateManager tickManager = world.tickRateManager();
        boolean bl = tickManager.runsNormally();

        if (bl) {
            try {
                world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).forEach((e) -> {
                    Holder<Enchantment> entry = world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).wrapAsHolder(e);
                    if (entry != null && LimitlessEnchantments.blackListedEnchantments.contains(entry.getRegisteredName())) {
                        LimitlessEnchantments.blackListedEnchantmentsMap.put(entry.getRegisteredName(), entry.value());
                    }
                });
            }
            catch (Exception e) {
            }
        }
    }
}
