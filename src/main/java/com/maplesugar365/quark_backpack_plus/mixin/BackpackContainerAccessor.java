package com.maplesugar365.quark_backpack_plus.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.violetmoon.quark.addons.oddities.inventory.BackpackContainer;

@Mixin(BackpackContainer.class)
public interface BackpackContainerAccessor {
    @Accessor(value = "sourceStack", remap = false)
    ItemStack quarkBackpackPlus$getSourceStack();
}
