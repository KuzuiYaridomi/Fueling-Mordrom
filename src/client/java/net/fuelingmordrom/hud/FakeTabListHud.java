package net.fuelingmordrom.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Scoreboard;

/**
 * "Multiplayer Tab Overlay simulation": shows the tab player list even in singleplayer
 * (vanilla hides it when you are alone). Previously a mixin into Gui.render.
 */
@Environment(EnvType.CLIENT)
public class FakeTabListHud {

    public static void render(GuiGraphics context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        PlayerTabOverlay playerListHud = client.gui.getTabList();

        LocalPlayer player = client.player;
        ClientLevel level = client.level;
        ClientPacketListener connection = client.getConnection();
        if (!client.options.keyPlayerList.isDown() || player == null || level == null || connection == null) return;

        PlayerInfo entry = connection.getPlayerInfo(player.getUUID());
        if (entry != null) {
            entry.setTabListDisplayName(Component.literal(player.getName().getString()).withStyle(ChatFormatting.YELLOW));
        }

        playerListHud.setFooter(Component.literal("Fueling Mordröm - Local Simulation"));
        playerListHud.setHeader(Component.literal("Players"));

        Scoreboard scoreboard = level.getScoreboard();
        playerListHud.render(context, context.guiWidth(), scoreboard, scoreboard.getDisplayObjective(DisplaySlot.LIST));
    }
}
