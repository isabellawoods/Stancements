package melonystudios.stancements.option;

import net.neoforged.neoforge.common.ModConfigSpec;

public class STCommonOptions {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // Crop pots
    public static final ModConfigSpec.IntValue CROP_POT_GROWTH_CHANCE = BUILDER.comment("The chance of a planted crop pot advancing its growth stage.", "Vanilla defaults to 1 in 25, and Stancements to 1 in 15.").translation("option.stancements.crop_pot_growth_chance").defineInRange("block.cropPotGrowthChance", 15, 1, 100);

    // Gilded rails (still broken)
    public static final ModConfigSpec.DoubleValue GILDED_RAIL_SPEED_MULTIPLIER = BUILDER.comment("The base speed multiplier applied to minecarts in gilded rails.").translation("option.stancements.gilded_rail_speed_multiplier").defineInRange("block.gildedRail.speedMultiplier", 1.2D, 0, 5);
    public static final ModConfigSpec.IntValue GILDED_RAIL_ACCELERATION_TIME = BUILDER.comment("How many ticks the minecart takes to reach maximum speed on this rail.").translation("option.stancements.gilded_rail_acceleration_time").defineInRange("block.gildedRail.maxAcceleration", 100, 1, 1200);

    // Music recorder
    public static final ModConfigSpec.IntValue DEFAULT_RECORDING_DURATION = BUILDER.comment("How long ambient song recordings should be. Defaults to 600 ticks (30 seconds).").translation("option.stancements.default_recording_duration").defineInRange("block.defaultRecordingDuration", 600, 1, 72000);
    public static final ModConfigSpec.BooleanValue RECORDER_FREE_WILL = BUILDER.comment("Whether the music recorder has the right to eject discs out by itself after a certain amount of time.").translation("option.stancements.recorder_free_will").define("block.recorderFreeWill", true);
    public static final ModConfigSpec.BooleanValue RECORDED_DISC_AUTO_CONVERSION = BUILDER.comment("Whether recorded discs should try to automatically re-record themselves if they don't have an existing song.").translation("option.stancements.recorded_disc_auto_conversion").define("item.recordedDiscAutoConversion", true);

    // Inventory recorder
    public static final ModConfigSpec.IntValue ACTION_BAR_DISPLAY_DELAY_TICKS = BUILDER.comment("The amount of time, in ticks, until the text from the \"delayed action bar text\" component is shown on the player's action bar.").translation("option.stancements.action_bar_display_delay_ticks").defineInRange("item.actionBarDisplayDelayTicks", 40, 0, 1200);
    public static final ModConfigSpec.IntValue TRACKS_PER_RECORDER_PAGE = BUILDER.comment("How many music tracks should be shown at once in the tooltips of cassette tapes and on other items with the \"track_storage\" component.").translation("option.stancements.tracks_per_recorder_page").defineInRange("item.tracksPerRecorderPage", 5, 1, 30);

    // Albums
    public static final ModConfigSpec.BooleanValue EXTENDED_JUKEBOX_SONG_TOOLTIP = BUILDER.comment("Updates the look of jukebox songs in item descriptions to show the album it's included in.", "Songs not included in an album appear the same as vanilla.").translation("option.stancements.extended_jukebox_song_tooltip").define("item.extendedJukeboxSongTooltip", true);

    // Miscellaneous
    public static final ModConfigSpec.BooleanValue POPULATE_DYED_WATER_BUCKETS = BUILDER.comment("Whether to populate all dyed water buckets in Stancements' creative tab.").worldRestart().translation("option.stancements.populate_dyed_water_buckets").define("item.populateDyedWaterBuckets", true);
    public static final ModConfigSpec.BooleanValue ADD_ITEMS_TO_VANILLA_TABS = BUILDER.comment("Whether to add Stancements' items to vanilla creative tabs instead of its own.").worldRestart().translation("option.stancements.add_items_to_vanilla_tabs").define("item.addItemsToVanillaTabs", false);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
