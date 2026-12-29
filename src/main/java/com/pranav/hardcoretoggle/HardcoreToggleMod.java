package com.pranav.hardcoretoggle;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HardcoreToggleMod implements ModInitializer {
    public static final String MOD_ID = "hardcoretoggle";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(TogglePayload.TYPE, TogglePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TogglePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer server = context.server();
            server.execute(() -> handleToggle(player, server));
        });

        LOGGER.info("Hardcore Creative Toggle loaded for Minecraft 26.3.");
    }

    public static void handleToggle(ServerPlayer player, MinecraftServer server) {
        if (!player.level().getLevelData().isHardcore()) {
            player.sendSystemMessage(
                    Component.literal("Ye world Hardcore mode mein nahi hai!").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        boolean isHost = server.isSingleplayer()
                && server.isSingleplayerOwner(player.nameAndId());
        boolean isOp = server.getPlayerList().isOp(player.nameAndId());

        if (!isHost && !isOp) {
            player.sendSystemMessage(
                    Component.literal("Server par OP permission chahiye!").withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        GameType current = player.gameMode.getGameModeForPlayer();
        GameType next = (current == GameType.CREATIVE) ? GameType.SURVIVAL : GameType.CREATIVE;

        player.setGameMode(next);

        if (next == GameType.CREATIVE) {
            player.sendSystemMessage(
                    Component.literal("Hardcore: Creative ON").withStyle(ChatFormatting.GREEN),
                    true
            );
        } else {
            player.sendSystemMessage(
                    Component.literal("Hardcore: Survival ON").withStyle(ChatFormatting.YELLOW),
                    true
            );
        }
    }
}
