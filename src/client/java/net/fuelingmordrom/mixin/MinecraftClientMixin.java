package net.fuelingmordrom.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fuelingmordrom.FuelingMordromMod;
import net.fuelingmordrom.client.ClientEffects;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.Path;
import java.nio.file.Files;

@Environment(EnvType.CLIENT)
@Mixin(Minecraft.class)
public class MinecraftClientMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void injectFakeCrash(CallbackInfo ci) {
        if (ClientEffects.crashNow) {
            ClientEffects.crashNow = false;

            // 1. Create and save custom fake crash report
            String fakeReport = generateCustomCrashReport();
            saveCrashReport(fakeReport);

            // 2. Trigger real crash
            throw new RuntimeException("crash triggered by Fueling Mordröm. A file has been downloaded onto your pc. ");
        }
    }

    private String generateCustomCrashReport() {
        return """
                ---- Fueling Mordröm ----
                There's no beating him in a staring contest.
                Anyway, you cannot do anything but weep once the ritual takes place.
                I will be watching you, always.
                you will never know how to avoid it.
                
                - The Owner.
                """;
    }

    private void saveCrashReport(String content) {
    try {
        Path downloadsPath = Paths.get(System.getProperty("user.home"), "Downloads");

        // Fallback: create Downloads if it doesn't exist
        if (!Files.exists(downloadsPath)) {
            Files.createDirectories(downloadsPath);
        }

        // Save crash report
        Path reportPath = downloadsPath.resolve("FromHim.txt");
        Files.writeString(reportPath, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        FuelingMordromMod.LOGGER.info("Fake crash report written to {}", reportPath.toAbsolutePath());

        // Open it in the system's text editor. (java.awt.Desktop never worked: Minecraft runs AWT headless.)
        net.minecraft.util.Util.getPlatform().openPath(reportPath);
    } catch (IOException e) {
        FuelingMordromMod.LOGGER.warn("Failed to write or open the fake crash report", e);
    }
}

}
