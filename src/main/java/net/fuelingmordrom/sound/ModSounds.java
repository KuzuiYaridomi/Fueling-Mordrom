package net.fuelingmordrom.sound;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;


public class ModSounds {
    public static final Identifier WHISPER_KEY     = Identifier.fromNamespaceAndPath("fuelingmordrom", "whisper");
    public static final Identifier CUTSCENE_KEY    = Identifier.fromNamespaceAndPath("fuelingmordrom", "cutscene");
    public static final Identifier DISTORTED_KEY   = Identifier.fromNamespaceAndPath("fuelingmordrom", "distorted");
    public static final Identifier JUMPSCARE1_KEY  = Identifier.fromNamespaceAndPath("fuelingmordrom", "jumpscare1");
    public static final Identifier JUMPSCARE2_KEY  = Identifier.fromNamespaceAndPath("fuelingmordrom", "jumpscare2");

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
    SoundEvent soundEvent = SoundEvent.createVariableRangeEvent(id); // Use factory method
    return Registry.register(BuiltInRegistries.SOUND_EVENT, id, soundEvent);
}

}


