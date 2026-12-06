package net.fuelingmordrom;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fuelingmordrom.entity.ModEntities;
import net.fuelingmordrom.event.BanEventHandler;
import net.fuelingmordrom.event.SleepEventHandler;
import net.fuelingmordrom.item.FreeWillItem;
import net.fuelingmordrom.item.ModItems;
import net.fuelingmordrom.item.StructureCompassItem;
import net.fuelingmordrom.network.ScarePayload;
import net.fuelingmordrom.sound.ModSounds;
import net.fuelingmordrom.story.StoryDirector;
import net.fuelingmordrom.util.CompassUtils;
import net.fuelingmordrom.world.StructureSpawner;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FuelingMordromMod implements ModInitializer {
    public static final String MOD_ID = "fuelingmordrom";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    /** Spawns an entity directly (replaces the old "/summon" commands, which needed op permissions). */
    public static <T extends Entity> @Nullable T spawnAt(ServerLevel level, EntityType<T> type, BlockPos pos) {
        return type.spawn(level, pos, EntitySpawnReason.MOB_SUMMONED);
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(ScarePayload.TYPE, ScarePayload.CODEC);
        ModSounds.register();
        ModItems.register();
        ModEntities.registerModEntities();
        SleepEventHandler.register();
        BanEventHandler.register();

        // Singleplayer keeps static state between worlds: clear it whenever a world opens.
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            SleepEventHandler.reset();
            StoryDirector.reset();
            StructureSpawner.reset();
        });
        ServerLifecycleEvents.SERVER_STARTED.register(StructureSpawner::spawnStructureOnLoad);

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            SleepEventHandler.tick(server);
            StoryDirector.tick(server);
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                StructureSpawner.checkFreeWillItem(player);
                if (player.getMainHandItem().getItem() instanceof StructureCompassItem
                    || player.getOffhandItem().getItem() instanceof StructureCompassItem) {
                    CompassUtils.tickCompassSubtitle(player, player.level().getGameTime(), StructureSpawner.freeWillChestPos);
                }
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            StructureSpawner.restockForPlayer(handler.getPlayer()));

        // The Free Will survives death (see FreeWillDropMixin): give it back on respawn.
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> FreeWillItem.returnHeld(newPlayer));

        LOGGER.info("Fueling Mordröm initialized");
    }
}
