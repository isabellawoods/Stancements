package melonystudios.stancements.tag;

import melonystudios.stancements.Stancements;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class STItemTags {
    // Stancements' tags
    /// @deprecated Use [`#stancements:support_shelves`][#SUPPORT_SHELVES] instead.
    @Deprecated(since = "5.0.0-beta.5")
    public static final TagKey<Item> SHELVES = stancements("shelves");
    public static final TagKey<Item> SUPPORT_SHELVES = stancements("support_shelves");
    public static final TagKey<Item> CRAFTING_TABLE_CLOTHS = stancements("crafting_table_cloths");
    public static final TagKey<Item> TAGGING_RAILS = stancements("tagging_rails");
    public static final TagKey<Item> VINYL_DISC_DYES = stancements("vinyl_disc_dyes");
    public static final TagKey<Item> MINECART_TAGS = stancements("minecart_tags");
    public static final TagKey<Item> DISPLAYS_AS_RECORDING = stancements("displays_as_recording");
    public static final TagKey<Item> CASSETTE_TAPES = stancements("cassette_tapes");
    public static final TagKey<Item> INSERTED_STORAGE_DISPLAYS = stancements("inserted_storage_displays");
    public static final TagKey<Item> SHOWS_JUKEBOX_SONG_TOOLTIP = stancements("shows_jukebox_song_tooltip");

    // Common tags
    public static final TagKey<Item> DYED_WATER_BUCKETS = common("buckets/dyed_water");
    public static final TagKey<Item> LOGOS = common("logos");

    public static TagKey<Item> stancements(String name) {
        return TagKey.create(Registries.ITEM, Stancements.stancements(name));
    }

    public static TagKey<Item> common(String name) {
        return TagKey.create(Registries.ITEM, Stancements.common(name));
    }
}
