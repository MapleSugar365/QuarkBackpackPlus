package com.maplesugar365.quark_backpack_plus.mixin.tacz;

import com.maplesugar365.quark_backpack_plus.compat.tacz.TaczBackpackAmmo;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.item.ModernKineticGunScriptAPI;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModernKineticGunScriptAPI.class)
public abstract class ModernKineticGunScriptAPIMixin {
    @Shadow(remap = false)
    private LivingEntity shooter;

    @Shadow(remap = false)
    private ItemStack itemStack;

    @Shadow(remap = false)
    private AbstractGunItem abstractGunItem;

    @Shadow(remap = false)
    public abstract boolean isReloadingNeedConsumeAmmo();

    @Inject(method = "consumeAmmoFromPlayer", at = @At("RETURN"), cancellable = true, remap = false)
    private void quarkBackpackPlus$consumeAmmoFromBackpack(int neededAmount, CallbackInfoReturnable<Integer> cir) {
        int consumed = cir.getReturnValue();
        if (consumed >= neededAmount || abstractGunItem == null || shooter == null || itemStack == null) {
            return;
        }
        if (!isReloadingNeedConsumeAmmo() || abstractGunItem.useDummyAmmo(itemStack)) {
            return;
        }
        int extra = TaczBackpackAmmo.consume(shooter, itemStack, neededAmount - consumed);
        if (extra > 0) {
            cir.setReturnValue(consumed + extra);
        }
    }

    @Inject(method = "hasAmmoToConsume", at = @At("RETURN"), cancellable = true, remap = false)
    private void quarkBackpackPlus$hasAmmoToConsumeFromBackpack(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || abstractGunItem == null || shooter == null || itemStack == null) {
            return;
        }
        if (abstractGunItem.useDummyAmmo(itemStack)) {
            return;
        }
        if (TaczBackpackAmmo.hasAmmo(shooter, itemStack)) {
            cir.setReturnValue(true);
        }
    }
}
