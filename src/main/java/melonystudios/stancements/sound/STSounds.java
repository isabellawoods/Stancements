package melonystudios.stancements.sound;

import melonystudios.stancements.Stancements;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class STSounds {
    public static final DeferredRegister<SoundEvent> STANCEMENTS = DeferredRegister.create(Registries.SOUND_EVENT, Stancements.MOD_ID);
    public static final DeferredRegister<SoundEvent> MINECRAFT = DeferredRegister.create(Registries.SOUND_EVENT, Identifier.DEFAULT_NAMESPACE);

    // Blocks
    public static final DeferredHolder<SoundEvent, SoundEvent> DYE_ITEM = STANCEMENTS.register("block.cauldron.dye", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("block.cauldron.dye")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_RECORDER_EJECT = STANCEMENTS.register("block.music_recorder.eject", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("block.music_recorder.eject")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_REMIXER_OPEN = STANCEMENTS.register("block.music_remixer.open", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("block.music_remixer.open")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_REMIXER_CLOSE = STANCEMENTS.register("block.music_remixer.close", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("block.music_remixer.close")));

    // Items
    public static final DeferredHolder<SoundEvent, SoundEvent> INVENTORY_RECORDER_TOGGLE = STANCEMENTS.register("item.inventory_recorder.toggle", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("item.inventory_recorder.toggle")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INVENTORY_RECORDER_FULL = STANCEMENTS.register("item.inventory_recorder.full", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("item.inventory_recorder.full")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INVENTORY_RECORDER_INSERT_STORAGE = STANCEMENTS.register("item.inventory_recorder.insert_storage", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("item.inventory_recorder.insert_storage")));
    public static final DeferredHolder<SoundEvent, SoundEvent> INVENTORY_RECORDER_REMOVE_STORAGE = STANCEMENTS.register("item.inventory_recorder.remove_storage", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("item.inventory_recorder.remove_storage")));
    public static final DeferredHolder<SoundEvent, SoundEvent> TAG_MINECART = STANCEMENTS.register("item.tag.latch", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("item.tag.latch")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SHATTER_MUSIC_DISC = STANCEMENTS.register("item.vinyl_disc.shatter", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("item.vinyl_disc.shatter")));

    // Entities
    public static final DeferredHolder<SoundEvent, SoundEvent> SHEAR_MINECART = STANCEMENTS.register("entity.minecart.shear", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("entity.minecart.shear")));

    // Vinyl modifiers
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_DISC_DECAY_MODIFIER = STANCEMENTS.register("vinyl_modifier.music_disc_decay", () -> SoundEvent.createVariableRangeEvent(Stancements.stancements("vinyl_modifier.music_disc_decay")));

    // Volume Alpha
    public static final DeferredHolder<SoundEvent, SoundEvent> MINECRAFT_SONG = register("music.game.minecraft");
    public static final DeferredHolder<SoundEvent, SoundEvent> CLARK_SONG = register("music.game.clark");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWEDEN_SONG = register("music.game.sweden");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUBWOOFER_LULLABY_SONG = register("music.game.subwoofer_lullaby");
    public static final DeferredHolder<SoundEvent, SoundEvent> LIVING_MICE_SONG = register("music.game.living_mice");
    public static final DeferredHolder<SoundEvent, SoundEvent> HAGGSTROM_SONG = register("music.game.haggstrom");
    public static final DeferredHolder<SoundEvent, SoundEvent> DANNY_SONG = register("music.game.danny");
    public static final DeferredHolder<SoundEvent, SoundEvent> KEY_SONG = register("music.game.key");
    public static final DeferredHolder<SoundEvent, SoundEvent> OXYGENE_SONG = register("music.game.oxygene");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRY_HANDS_SONG = register("music.game.dry_hands");
    public static final DeferredHolder<SoundEvent, SoundEvent> WET_HANDS_SONG = register("music.game.wet_hands");
    public static final DeferredHolder<SoundEvent, SoundEvent> MICE_ON_VENUS_SONG = register("music.game.mice_on_venus");

    // Volume Beta
    public static final DeferredHolder<SoundEvent, SoundEvent> BIOME_FEST_SONG = register("music.game.creative.biome_fest");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLIND_SPOTS_SONG = register("music.game.creative.blind_spots");
    public static final DeferredHolder<SoundEvent, SoundEvent> HAUNT_MUSKIE_SONG = register("music.game.creative.haunt_muskie");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARIA_MATH_SONG = register("music.game.creative.aria_math");
    public static final DeferredHolder<SoundEvent, SoundEvent> DREITON_SONG = register("music.game.creative.dreiton");
    public static final DeferredHolder<SoundEvent, SoundEvent> TASWELL_SONG = register("music.game.creative.taswell");
    public static final DeferredHolder<SoundEvent, SoundEvent> CONCRETE_HALLS_SONG = register("music.game.nether.concrete_halls");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEAD_VOXEL_SONG = register("music.game.nether.dead_voxel");
    public static final DeferredHolder<SoundEvent, SoundEvent> WARMTH_SONG = register("music.game.nether.warmth");
    public static final DeferredHolder<SoundEvent, SoundEvent> BALLAD_OF_THE_CATS_SONG = register("music.game.nether.ballad_of_the_cats");
    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_SONG = register("music.game.end.boss");
    public static final DeferredHolder<SoundEvent, SoundEvent> THE_END_SONG = register("music.game.end.the_end");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALPHA_SONG = register("music.game.end.alpha");

    // Underwater Singles
    public static final DeferredHolder<SoundEvent, SoundEvent> SHUNIJI_SONG = register("music.game.water.shuniji");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_FISH_SONG = register("music.game.water.dragon_fish");
    public static final DeferredHolder<SoundEvent, SoundEvent> AXOLOTL_SONG = register("music.game.water.axolotl");

    // Nether Update (1.16)
    public static final DeferredHolder<SoundEvent, SoundEvent> RUBEDO_SONG = register("music.game.nether.nether_wastes.rubedo");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHRYSOPOEIA_SONG = register("music.game.nether.crimson_forest.chrysopoeia");
    public static final DeferredHolder<SoundEvent, SoundEvent> SO_BELOW_SONG = register("music.game.nether.soulsand_valley.so_below");

    // Caves & Cliffs (1.17 / 1.18)
    public static final DeferredHolder<SoundEvent, SoundEvent> STAND_TALL_SONG = register("music.game.stand_tall");
    public static final DeferredHolder<SoundEvent, SoundEvent> LEFT_TO_BLOOM_SONG = register("music.game.left_to_bloom");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANCESTRY_SONG = register("music.game.ancestry");
    public static final DeferredHolder<SoundEvent, SoundEvent> WENDING_SONG = register("music.game.wending");
    public static final DeferredHolder<SoundEvent, SoundEvent> INFINITE_AMETHYST_SONG = register("music.game.infinite_amethyst");
    public static final DeferredHolder<SoundEvent, SoundEvent> ONE_MORE_DAY_SONG = register("music.game.one_more_day");
    public static final DeferredHolder<SoundEvent, SoundEvent> FLOATING_DREAM_SONG = register("music.game.floating_dream");
    public static final DeferredHolder<SoundEvent, SoundEvent> COMFORTING_MEMORIES_SONG = register("music.game.comforting_memories");
    public static final DeferredHolder<SoundEvent, SoundEvent> AN_ORDINARY_DAY_SONG = register("music.game.an_ordinary_day");

    // The Wild Update (1.19)
    public static final DeferredHolder<SoundEvent, SoundEvent> FIREBUGS_SONG = register("music.game.swamp.firebugs");
    public static final DeferredHolder<SoundEvent, SoundEvent> AERIE_SONG = register("music.game.swamp.aerie");
    public static final DeferredHolder<SoundEvent, SoundEvent> LABYRINTHINE_SONG = register("music.game.swamp.labyrinthine");

    // Trails & Tales (1.20)
    public static final DeferredHolder<SoundEvent, SoundEvent> ECHO_IN_THE_WIND_SONG = register("music.game.echo_in_the_wind");
    public static final DeferredHolder<SoundEvent, SoundEvent> A_FAMILIAR_ROOM_SONG = register("music.game.a_familiar_room");
    public static final DeferredHolder<SoundEvent, SoundEvent> BROMELIAD_SONG = register("music.game.bromeliad");
    public static final DeferredHolder<SoundEvent, SoundEvent> CRESCENT_DUNES_SONG = register("music.game.crescent_dunes");

    // Tricky Trials (1.21)
    public static final DeferredHolder<SoundEvent, SoundEvent> FEATHERFALL_SONG = register("music.game.featherfall");
    public static final DeferredHolder<SoundEvent, SoundEvent> WATCHER_SONG = register("music.game.watcher");
    public static final DeferredHolder<SoundEvent, SoundEvent> PUZZLEBOX_SONG = register("music.game.puzzlebox");
    public static final DeferredHolder<SoundEvent, SoundEvent> KOMOREBI_SONG = register("music.game.komorebi");
    public static final DeferredHolder<SoundEvent, SoundEvent> POKOPOKO_SONG = register("music.game.pokopoko");
    public static final DeferredHolder<SoundEvent, SoundEvent> YAKUSOKU_SONG = register("music.game.yakusoku");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEPER_SONG = register("music.game.deeper");
    public static final DeferredHolder<SoundEvent, SoundEvent> ELD_UNKNOWN_SONG = register("music.game.eld_unknown");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENDLESS_SONG = register("music.game.endless");

    // Chase the Skies (1.21.6)
    public static final DeferredHolder<SoundEvent, SoundEvent> LILYPAD_SONG = register("music.game.lilypad");
    public static final DeferredHolder<SoundEvent, SoundEvent> BELOW_AND_ABOVE_SONG = register("music.game.below_and_above");
    public static final DeferredHolder<SoundEvent, SoundEvent> OS_PIANO_SONG = register("music.game.os_piano");
    public static final DeferredHolder<SoundEvent, SoundEvent> BROKEN_CLOCKS_SONG = register("music.game.broken_clocks");
    public static final DeferredHolder<SoundEvent, SoundEvent> FIREFLIES_SONG = register("music.game.fireflies");

    public static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return MINECRAFT.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(name)));
    }
}
