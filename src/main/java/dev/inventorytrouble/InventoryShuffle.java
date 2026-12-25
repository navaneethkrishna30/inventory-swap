package dev.inventorytrouble;

import dev.challengecore.Challenge;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Every few minutes the inventories change owners. Nobody keeps their own. */
final class InventoryShuffle {
    private static final int WARNING_SECONDS = 5;

    private final Challenge challenge = Challenge.register("inventory-shuffle", "Inventory Shuffle",
            "Your items go to someone else, and you get theirs.")
            .setting(180, 10, 3600, n -> "every " + n + " s").onStart(server -> this.ticks = 0);
    private final SharedInventory shared;
    private int ticks;

    InventoryShuffle(SharedInventory shared) {
        this.shared = shared;
    }

    void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> ticks = 0);
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void tick(MinecraftServer server) {
        if (!challenge.isRunning(server) || !server.tickRateManager().runsNormally()) return;
        int left = challenge.value(server) * 20 - ++ticks;
        if (left > 0 && (left % 20 != 0 || left > WARNING_SECONDS * 20)) return;
        List<ServerPlayer> players = new ArrayList<>(server.getPlayerList().getPlayers().stream()
                .filter(p -> p.isAlive() && !p.isSpectator() && challenge.affects(p) && !shared.isMember(p)).toList());
        if (left > 0) {
            if (players.size() > 1) for (ServerPlayer p : players) p.sendOverlayMessage(
                    Component.literal("Inventories change in " + left / 20).withStyle(ChatFormatting.GOLD));
            return;
        }
        ticks = 0;
        if (players.size() > 1) shuffle(players);
    }

    private static void shuffle(List<ServerPlayer> players) {
        // an item on the mouse pointer or in the crafting grid goes back into the inventory first
        for (ServerPlayer p : players) p.closeContainer();
        Collections.shuffle(players, ThreadLocalRandom.current());
        List<Contents> contents = players.stream().map(Contents::of).toList();
        for (int i = 0; i < players.size(); i++) {
            int from = (i + 1) % players.size();
            contents.get(from).giveTo(players.get(i));
            players.get(i).containerMenu.broadcastFullState();
            players.get(i).sendSystemMessage(Component.literal("You now have " + players.get(from).getName().getString() + "'s items.")
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
