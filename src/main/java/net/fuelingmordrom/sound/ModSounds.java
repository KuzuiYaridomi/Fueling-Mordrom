package net.fuelingmordrom.sound;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;


public class ModSounds {
    public static final ResourceLocation WHISPER_KEY     = new ResourceLocation("fuelingmordrom", "whisper");
    public static final ResourceLocation CUTSCENE_KEY    = new ResourceLocation("fuelingmordrom", "cutscene");
    public static final ResourceLocation DISTORTED_KEY   = new ResourceLocation("fuelingmordrom", "distorted");
    public static final ResourceLocation JUMPSCARE1_KEY  = new ResourceLocation("fuelingmordrom", "jumpscare1");
    public static final ResourceLocation JUMPSCARE2_KEY  = new ResourceLocation("fuelingmordrom", "jumpscare2");

    public static SoundEvent WHISPER;
    public static SoundEvent CUTSCENE;
    public static SoundEvent DISTORTED;
    public static SoundEvent JUMPSCARE1;
    public static SoundEvent JUMPSCARE2;

    public static void register() {
        WHISPER    = registerSound(WHISPER_KEY);
        CUTSCENE   = registerSound(CUTSCENE_KEY);
        DISTORTED  = registerSound(DISTORTED_KEY);
        JUMPSCARE1 = registerSound(JUMPSCARE1_KEY);
        JUMPSCARE2 = registerSound(JUMPSCARE2_KEY);

        System.out.println("Fueling Mordröm: Sounds registered");
    }

    private static SoundEvent registerSound(ResourceLocation id) {
    SoundEvent soundEvent = SoundEvent.createVariableRangeEvent(id); // Use factory method
    return Registry.register(BuiltInRegistries.SOUND_EVENT, id, soundEvent);
}

}


