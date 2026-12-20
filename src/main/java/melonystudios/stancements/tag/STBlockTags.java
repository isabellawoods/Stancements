package melonystudios.stancements.tag;

import melonystudios.stancements.Stancements;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class STBlockTags {
    // Stancements' tags
    /// @deprecated Use [`#stancements:support_shelves`][#SUPPORT_SHELVES] instead.
    @Deprecated(since = "5.0.0-beta.5")
    public static final TagKey<Block> SHELVES = stancements("shelves");
    public static final TagKey<Block> SUPPORT_SHELVES = stancements("support_shelves");
    public static final TagKey<Block> CRAFTING_TABLE_CLOTHS = stancements("crafting_table_cloths");
    public static final TagKey<Block> CROP_POTS = stancements("crop_pots");
    public static final TagKey<Block> TAGGING_RAILS = stancements("tagging_rails");
    public static final TagKey<Block> REPLACEABLE_BY_CASINGS = stancements("replaceable_by_casings");
    public static final TagKey<Block> CASINGS = stancements("casings");

    public static TagKey<Block> stancements(String name) {
        return TagKey.create(Registries.BLOCK, Stancements.stancements(name));
    }
}
