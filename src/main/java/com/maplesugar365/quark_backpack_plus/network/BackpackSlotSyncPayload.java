package com.maplesugar365.quark_backpack_plus.network;

import java.util.ArrayList;
import java.util.List;

import com.maplesugar365.quark_backpack_plus.QuarkBackpackPlus;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.violetmoon.quark.addons.oddities.inventory.BackpackContainer;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

public record BackpackSlotSyncPayload(int entityId, String curioId, int curioSlot, List<SlotChange> changes) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BackpackSlotSyncPayload> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(QuarkBackpackPlus.MOD_ID, "sync_backpack_slots"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BackpackSlotSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BackpackSlotSyncPayload::entityId,
            ByteBufCodecs.STRING_UTF8, BackpackSlotSyncPayload::curioId,
            ByteBufCodecs.VAR_INT, BackpackSlotSyncPayload::curioSlot,
            ByteBufCodecs.collection(ArrayList::new, SlotChange.STREAM_CODEC), BackpackSlotSyncPayload::changes,
            BackpackSlotSyncPayload::new);

    public BackpackSlotSyncPayload {
        changes = List.copyOf(changes);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BackpackSlotSyncPayload message, IPayloadContext context) {
        context.enqueueWork(() -> apply(message));
    }

    @OnlyIn(Dist.CLIENT)
    private static void apply(BackpackSlotSyncPayload message) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Entity entity = level.getEntity(message.entityId());
        if (!(entity instanceof Player player)) {
            return;
        }
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> inventory.getStacksHandler(message.curioId()).ifPresent(handler -> {
            IDynamicStackHandler stacks = handler.getStacks();
            if (message.curioSlot() < 0 || message.curioSlot() >= stacks.getSlots()) {
                return;
            }
            ItemStack backpack = stacks.getStackInSlot(message.curioSlot()).copy();
            if (backpack.isEmpty()) {
                return;
            }
            BackpackContainer container = new BackpackContainer(backpack);
            for (SlotChange change : message.changes()) {
                if (change.slot() >= 0 && change.slot() < container.getContainerSize()) {
                    container.setItem(change.slot(), change.stack().copy());
                }
            }
            stacks.setStackInSlot(message.curioSlot(), backpack);
        }));
    }

    public record SlotChange(int slot, ItemStack stack) {
        public static final StreamCodec<RegistryFriendlyByteBuf, SlotChange> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SlotChange::slot,
                ItemStack.OPTIONAL_STREAM_CODEC, SlotChange::stack,
                SlotChange::new);
    }
}
