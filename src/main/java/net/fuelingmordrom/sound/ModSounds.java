package net.fuelingmordrom.sound;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;


public class ModSounds {
    public static final Identifier WHISPER_KEY     = new Identifier("fuelingmordrom", "whisper");
    public static final Identifier CUTSCENE_KEY    = new Identifier("fuelingmordrom", "cutscene");
    public static final Identifier DISTORTED_KEY   = new Identifier("fuelingmordrom", "distorted");
    public static final Identifier JUMPSCARE1_KEY  = new Identifier("fuelingmordrom", "jumpscare1");
    public static final Identifier JUMPSCARE2_KEY  = new Identifier("fuelingmordrom", "jumpscare2");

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

    private static SoundEvent registerSound(Identifier id) {
    SoundEvent soundEvent = SoundEvent.of(id); // Use factory method
    return Registry.register(Registries.SOUND_EVENT, id, soundEvent);
}

}


