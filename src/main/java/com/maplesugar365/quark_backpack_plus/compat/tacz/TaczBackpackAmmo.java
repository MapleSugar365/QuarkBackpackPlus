package com.maplesugar365.quark_backpack_plus.compat.tacz;

import java.util.ArrayList;
import java.util.List;

import com.maplesugar365.quark_backpack_plus.mixin.BackpackContainerAccessor;
import com.maplesugar365.quark_backpack_plus.network.BackpackSlotSyncPayload;
import com.maplesugar365.quark_backpack_plus.network.BackpackSlotSyncPayload.SlotChange;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.violetmoon.quark.addons.oddities.inventory.BackpackContainer;
import org.violetmoon.quark.addons.oddities.inventory.BackpackMenu;
import org.violetmoon.quark.addons.oddities.inventory.slot.BackpackSlot;
import org.violetmoon.quark.addons.oddities.module.BackpackModule;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

public final class TaczBackpackAmmo {
    private record BackpackSource(ItemStack stack, String curioId, int curioSlot, boolean curio) {
    }

    private TaczBackpackAmmo() {
    }

    public static boolean hasAmmo(LivingEntity shooter, ItemStack gunItem) {
        if (!(shooter instanceof Player player)) {
            return false;
        }
        for (BackpackSource source : findEquipped(player)) {
            BackpackContainer container = new BackpackContainer(source.stack());
            for (int i = 0; i < container.getContainerSize(); i++) {
                if (isUsableAmmo(container.getItem(i), gunItem)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static int count(Player player, ItemStack gunItem, int limit) {
        if (limit <= 0) {
            return 0;
        }
        int count = 0;
        for (BackpackSource source : findEquipped(player)) {
            BackpackContainer container = new BackpackContainer(source.stack());
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (stack.isEmpty()) {
                    continue;
                }
                if (stack.getItem() instanceof IAmmo ammo) {
                    if (ammo.isAmmoOfGun(gunItem, stack)) {
                        count += Math.min(stack.getCount(), limit - count);
                    }
                } else if (stack.getItem() instanceof IAmmoBox box) {
                    if (!box.isAmmoBoxOfGun(gunItem, stack)) {
                        continue;
                    }
                    if (box.isCreative(stack) || box.isAllTypeCreative(stack)) {
                        return limit;
                    }
                    int amount = box.getAmmoCount(stack);
                    if (amount > 0) {
                        count += Math.min(amount, limit - count);
                    }
                }
                if (count >= limit) {
                    return limit;
                }
            }
        }
        return count;
    }

    public static int consume(LivingEntity shooter, ItemStack gunItem, int neededAmount) {
        if (neededAmount <= 0 || !(shooter instanceof Player player)) {
            return 0;
        }
        int remaining = neededAmount;
        boolean chestChanged = false;
        boolean menuChanged = false;
        for (BackpackSource source : findEquipped(player)) {
            if (remaining <= 0) {
                break;
            }
            BackpackContainer container = findOpenContainer(player, source);
            boolean sourceChanged = false;
            List<SlotChange> changes = new ArrayList<>();
            for (int i = 0; i < container.getContainerSize() && remaining > 0; i++) {
                ItemStack stack = container.getItem(i);
                if (stack.isEmpty()) {
                    continue;
                }
                if (stack.getItem() instanceof IAmmo ammo) {
                    if (!ammo.isAmmoOfGun(gunItem, stack)) {
                        continue;
                    }
                    int take = Math.min(stack.getCount(), remaining);
                    if (take <= 0) {
                        continue;
                    }
                    int left = stack.getCount() - take;
                    ItemStack updated = left > 0 ? stack.copyWithCount(left) : ItemStack.EMPTY;
                    container.setItem(i, updated);
                    changes.add(new SlotChange(i, updated));
                    remaining -= take;
                    sourceChanged = true;
                } else if (stack.getItem() instanceof IAmmoBox box) {
                    if (!box.isAmmoBoxOfGun(gunItem, stack)) {
                        continue;
                    }
                    int available = box.getAmmoCount(stack);
                    if (available <= 0) {
                        continue;
                    }
                    int take = Math.min(available, remaining);
                    remaining -= take;
                    if (box.isCreative(stack) || box.isAllTypeCreative(stack)) {
                        continue;
                    }
                    int left = available - take;
                    ItemStack updated = stack.copy();
                    box.setAmmoCount(updated, left);
                    if (left <= 0) {
                        box.setAmmoId(updated, DefaultAssets.EMPTY_AMMO_ID);
                    }
                    container.setItem(i, updated);
                    changes.add(new SlotChange(i, updated));
                    sourceChanged = true;
                }
            }
            if (sourceChanged) {
                menuChanged = true;
                if (source.curio()) {
                    syncCurio(player, source, changes);
                } else {
                    chestChanged = true;
                    player.getInventory().setChanged();
                }
            }
        }
        if (player instanceof ServerPlayer serverPlayer) {
            if (menuChanged && serverPlayer.containerMenu != null && serverPlayer.containerMenu != serverPlayer.inventoryMenu) {
                serverPlayer.containerMenu.broadcastChanges();
            }
            if (chestChanged) {
                serverPlayer.inventoryMenu.broadcastChanges();
            }
        }
        return neededAmount - remaining;
    }

    private static BackpackContainer findOpenContainer(Player player, BackpackSource source) {
        if (player.containerMenu instanceof BackpackMenu menu) {
            for (Slot slot : menu.slots) {
                if (slot instanceof BackpackSlot && slot.container instanceof BackpackContainer container
                        && ((BackpackContainerAccessor) (Object) container).quarkBackpackPlus$getSourceStack() == source.stack()) {
                    return container;
                }
            }
        }
        return new BackpackContainer(source.stack());
    }

    private static boolean isUsableAmmo(ItemStack stack, ItemStack gunItem) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof IAmmo ammo) {
            return ammo.isAmmoOfGun(gunItem, stack);
        }
        if (stack.getItem() instanceof IAmmoBox box) {
            return box.isAmmoBoxOfGun(gunItem, stack) && box.getAmmoCount(stack) > 0;
        }
        return false;
    }

    private static List<BackpackSource> findEquipped(Player player) {
        List<BackpackSource> sources = new ArrayList<>();
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean chestBackpack = chest.getItem() == BackpackModule.backpack;
        if (chestBackpack) {
            sources.add(new BackpackSource(chest, null, -1, false));
        }
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            for (SlotResult result : inventory.findCurios(BackpackModule.backpack)) {
                ItemStack stack = result.stack();
                if (result.slotContext().cosmetic() || (chestBackpack && stack == chest)) {
                    continue;
                }
                sources.add(new BackpackSource(stack, result.slotContext().identifier(), result.slotContext().index(), true));
            }
        });
        return sources;
    }

    private static void syncCurio(Player player, BackpackSource source, List<SlotChange> changes) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new BackpackSlotSyncPayload(serverPlayer.getId(), source.curioId(), source.curioSlot(), changes));
        }
    }
}
