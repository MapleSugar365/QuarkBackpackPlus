package com.maplesugar365.quark_backpack_plus.mixin.tacz;

import com.maplesugar365.quark_backpack_plus.compat.tacz.TaczBackpackAmmo;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gameplay.ClientAmmoCount;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientAmmoCount.class)
public abstract class ClientAmmoCountMixin {
    @Inject(method = "get", at = @At("RETURN"), cancellable = true, remap = false)
    private static void quarkBackpackPlus$countBackpackAmmo(LocalPlayer player, ItemStack gunItem, IGun gun, CallbackInfoReturnable<Integer> cir) {
        int count = cir.getReturnValue();
        if (count >= ClientAmmoCount.MAX_DISPLAY_COUNT) {
            return;
        }
        if (!IGunOperator.fromLivingEntity(player).needCheckAmmo() || gun.useDummyAmmo(gunItem)) {
            return;
        }
        int extra = TaczBackpackAmmo.count(player, gunItem, ClientAmmoCount.MAX_DISPLAY_COUNT - count);
        if (extra > 0) {
            cir.setReturnValue(count + extra);
        }
    }
}
