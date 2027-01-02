package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.elektrosonikai.orcsntrolls.entity.dig.TrollDigging;
import net.elektrosonikai.orcsntrolls.item.custom.TrollhammerItem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.PacketByteBuf;

/** Left click on a troll with a trollhammer: blocks the normal attack, and tells the server while the key is held. */
public final class TrollDigClient {
    private static boolean reportedHeld;

    private TrollDigClient() {}

    public static void register() {
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> ridesDiggingTroll(player));
        ClientTickEvents.END_CLIENT_TICK.register(TrollDigClient::reportKey);
    }

    private static boolean ridesDiggingTroll(ClientPlayerEntity player) {
        return player.getVehicle() instanceof CaveTroll1Entity troll
                && troll.getSyncedTool().getItem() instanceof TrollhammerItem;
    }

    private static void reportKey(MinecraftClient client) {
        if (client.player == null) {
            reportedHeld = false;
            return;
        }
        boolean held = client.currentScreen == null && client.options.attackKey.isPressed() && ridesDiggingTroll(client.player);
        if (held != reportedHeld) {
            reportedHeld = held;
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeBoolean(held);
            ClientPlayNetworking.send(TrollDigging.DIG_PACKET, buf);
        }
    }
}
