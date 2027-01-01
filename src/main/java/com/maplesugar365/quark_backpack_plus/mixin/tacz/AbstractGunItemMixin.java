package com.maplesugar365.quark_backpack_plus.mixin.tacz;

import java.util.Optional;

import com.maplesugar365.quark_backpack_plus.compat.tacz.TaczBackpackAmmo;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractGunItem.class)
public abstract class AbstractGunItemMixin {
    @Inject(method = "canReload", at = @At("RETURN"), cancellable = true, remap = false)
    private void quarkBackpackPlus$canReloadFromBackpack(LivingEntity shooter, ItemStack gunItem, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            return;
        }
        AbstractGunItem gun = (AbstractGunItem) (Object) this;
        if (gun.useInventoryAmmo(gunItem) || gun.useDummyAmmo(gunItem)) {
            return;
        }
        ResourceLocation gunId = gun.getGunId(gunItem);
        Optional<CommonGunIndex> index = TimelessAPI.getCommonGunIndex(gunId);
        if (index.isEmpty()) {
            return;
        }
        if (index.get().getGunData().getReloadData().isInfinite()) {
            return;
        }
        int current = gun.getCurrentAmmoCount(gunItem);
        int max = AttachmentDataUtils.getAmmoCountWithAttachment(gunItem, index.get().getGunData());
        if (current >= max) {
            return;
        }
        if (TaczBackpackAmmo.hasAmmo(shooter, gunItem)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "hasInventoryAmmo", at = @At("RETURN"), cancellable = true, remap = false)
    private void quarkBackpackPlus$hasInventoryAmmoInBackpack(LivingEntity shooter, ItemStack gunItem, boolean needCheckAmmo, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            return;
        }
        AbstractGunItem gun = (AbstractGunItem) (Object) this;
        if (!needCheckAmmo || !gun.useInventoryAmmo(gunItem) || gun.useDummyAmmo(gunItem)) {
            return;
        }
        if (TaczBackpackAmmo.hasAmmo(shooter, gunItem)) {
            cir.setReturnValue(true);
        }
    }
}
