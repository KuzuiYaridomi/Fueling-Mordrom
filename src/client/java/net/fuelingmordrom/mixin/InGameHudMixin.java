package net.fuelingmordrom.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void renderJumpscareHUD(DrawContext context, float tickDelta, CallbackInfo ci) {
        try {
            Class.forName("net.fuelingmordrom.hud.JumpscareHUD")
                    .getMethod("render", DrawContext.class, float.class)
                    .invoke(null, context, tickDelta);
        } catch (Exception ignored) {}

        // Multiplayer Tab Overlay simulation
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.playerListKey.isPressed() && client.player != null) {
            PlayerListHud playerListHud = ((InGameHud)(Object)this).getPlayerListHud();

            PlayerListEntry entry = client.getNetworkHandler() != null
                    ? client.getNetworkHandler().getPlayerListEntry(client.player.getUuid())
                    : null;
            if (entry != null) {
                entry.setDisplayName(Text.literal(client.player.getName().getString()).formatted(Formatting.YELLOW));
            }

            playerListHud.setFooter(Text.literal("Fueling Mordröm - Local Simulation"));
            playerListHud.setHeader(Text.literal("Players"));
            // Use the client's scoreboard and objective for the render method
            playerListHud.render(
                context,
                client.getWindow().getScaledWidth(),
                client.world != null ? client.world.getScoreboard() : null,
                client.world != null ? client.world.getScoreboard().getObjectiveForSlot(0) : null
            );
        }
    }
}

