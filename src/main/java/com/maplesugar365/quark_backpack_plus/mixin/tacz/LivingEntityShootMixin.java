package com.maplesugar365.quark_backpack_plus.mixin.tacz;

import com.maplesugar365.quark_backpack_plus.compat.tacz.TaczBackpackAmmo;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.entity.shooter.LivingEntityShoot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityShoot.class)
public abstract class LivingEntityShootMixin {
    @Shadow(remap = false)
    private LivingEntity shooter;

    @Inject(method = "consumeAmmoFromPlayer", at = @At("HEAD"), cancellable = true, remap = false)
    private void quarkBackpackPlus$consumeAmmoFromPlayer(int neededAmount, ItemStack gunItem, boolean needCheckAmmo, CallbackInfo ci) {
        if (!needCheckAmmo || !(gunItem.getItem() instanceof AbstractGunItem gun)) {
            ci.cancel();
            return;
        }
        if (gun.useDummyAmmo(gunItem)) {
            gun.findAndExtractDummyAmmo(gunItem, neededAmount);
            ci.cancel();
            return;
        }
        IItemHandler inventory = shooter.getCapability(Capabilities.ItemHandler.ENTITY, null);
        int consumed = inventory == null ? 0 : gun.findAndExtractInventoryAmmo(inventory, gunItem, neededAmount);
        if (consumed < neededAmount) {
            TaczBackpackAmmo.consume(shooter, gunItem, neededAmount - consumed);
        }
        ci.cancel();
    }
}
