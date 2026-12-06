package net.fuelingmordrom.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Gui.class)
public class InGameHudMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void renderJumpscareHUD(GuiGraphics context, float tickDelta, CallbackInfo ci) {
        try {
            Class.forName("net.fuelingmordrom.hud.JumpscareHUD")
                    .getMethod("render", GuiGraphics.class, float.class)
                    .invoke(null, context, tickDelta);
        } catch (Exception ignored) {}

        // Multiplayer Tab Overlay simulation
        Minecraft client = Minecraft.getInstance();
        if (client.options.keyPlayerList.isDown() && client.player != null) {
            PlayerTabOverlay playerListHud = ((Gui)(Object)this).getTabList();

            PlayerInfo entry = client.getConnection() != null
                    ? client.getConnection().getPlayerInfo(client.player.getUUID())
                    : null;
            if (entry != null) {
                entry.setTabListDisplayName(Component.literal(client.player.getName().getString()).withStyle(ChatFormatting.YELLOW));
            }

            playerListHud.setFooter(Component.literal("Fueling Mordröm - Local Simulation"));
            playerListHud.setHeader(Component.literal("Players"));
            // Use the client's scoreboard and objective for the render method
            playerListHud.render(
                context,
                client.getWindow().getGuiScaledWidth(),
                client.level != null ? client.level.getScoreboard() : null,
                client.level != null ? client.level.getScoreboard().getDisplayObjective(0) : null
            );
        }
    }
}

