package com.maplesugar365.quark_backpack_plus.mixin.tacz;

import com.maplesugar365.quark_backpack_plus.compat.tacz.TaczBackpackAmmo;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.animation.statemachine.GunAnimationStateContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GunAnimationStateContext.class)
public abstract class GunAnimationStateContextMixin {
    @Shadow(remap = false)
    private ItemStack currentGunItem;

    @Shadow(remap = false)
    private IGun iGun;

    @Inject(method = "hasAmmoToConsume", at = @At("RETURN"), cancellable = true, remap = false)
    private void quarkBackpackPlus$hasAmmoToConsumeFromBackpack(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || iGun == null || currentGunItem == null || iGun.useDummyAmmo(currentGunItem)) {
            return;
        }
        Entity camera = Minecraft.getInstance().cameraEntity;
        if (camera instanceof Player player && TaczBackpackAmmo.hasAmmo(player, currentGunItem)) {
            cir.setReturnValue(true);
        }
    }
}
