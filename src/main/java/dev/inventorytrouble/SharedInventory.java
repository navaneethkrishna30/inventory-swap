package dev.inventorytrouble;

import com.mojang.serialization.Codec;
import dev.challengecore.Challenge;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * All its players use the same inventory, armor and offhand. The world keeps the real contents. A member is marked, because
 * the player's own save file also holds a copy, which must not count when they come back.
 */
final class SharedInventory {
    private static final int SAVE_TICKS = 100;
    /** On the overworld: the shared items. */
    private static final AttachmentType<List<ItemStack>> SAVED =
            AttachmentRegistry.createPersistent(id("shared"), ItemStack.OPTIONAL_CODEC.listOf());
    /** On a player: their items belong to the group. */
    private static final AttachmentType<Boolean> MEMBER = AttachmentRegistry.create(id("member"),
            builder -> builder.persistent(Codec.BOOL).copyOnDeath());

    private final Challenge challenge = Challenge.register("shared-inventory", "Shared Inventory",
            "Everyone uses the same inventory and armor.").onStart(this::started).onStop(this::stopped);
    private Contents shared;

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("inventory-trouble", path);
    }

    void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            List<ItemStack> saved = server.overworld().getAttached(SAVED);
            shared = saved == null ? null : Contents.load(saved);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(this::save);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> shared = null);
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    boolean isMember(ServerPlayer player) {
        return shared != null && shared.isHeldBy(player);
    }

    private void save(MinecraftServer server) {
        if (shared == null) server.overworld().removeAttached(SAVED);
        else server.overworld().setAttached(SAVED, shared.save());
    }

    private void started(MinecraftServer server) {
        if (shared == null) shared = Contents.empty();
    }

    /** The members who are here get the items. If nobody is, the first one to come back does. */
    private void stopped(MinecraftServer server) {
        List<ServerPlayer> members = server.getPlayerList().getPlayers().stream().filter(this::isMember).toList();
        if (members.isEmpty()) return;
        List<Contents> parts = shared.split(members.size());
        for (int i = 0; i < members.size(); i++) {
            parts.get(i).giveTo(members.get(i));
            members.get(i).removeAttached(MEMBER);
        }
        shared = null;
        save(server);
        if (members.size() > 1) server.getPlayerList().broadcastSystemMessage(
                Component.literal("The shared items were split between you.").withStyle(ChatFormatting.GOLD), false);
    }

    private void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean marked = player.getAttachedOrElse(MEMBER, false);
            if (challenge.includes(player)) {
                if (!isMember(player)) join(player, marked);
            } else if (marked) {
                leave(server, player);
            }
        }
        if (shared != null && server.getTickCount() % SAVE_TICKS == 0) save(server);
    }

    /** A new member brings their items. One who was away or died only has an old copy, which is dropped. */
    private void join(ServerPlayer player, boolean marked) {
        if (shared == null) shared = Contents.empty();
        if (!player.isAlive()) return;
        if (!marked) {
            for (ItemStack stack : shared.addAll(Contents.of(player))) player.level().addFreshEntity(
                    new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack));
            player.setAttached(MEMBER, true);
        }
        shared.giveTo(player);
        player.containerMenu.broadcastFullState();
    }

    /** Leaves with nothing, unless the challenge ended while everybody was away. */
    private void leave(MinecraftServer server, ServerPlayer player) {
        boolean over = shared != null && !challenge.isOn(server);
        (over ? shared : Contents.empty()).giveTo(player);
        player.removeAttached(MEMBER);
        player.containerMenu.broadcastFullState();
        if (over) {
            shared = null;
            save(server);
        }
    }
}
