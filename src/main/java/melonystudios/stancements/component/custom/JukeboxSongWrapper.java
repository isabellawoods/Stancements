package melonystudios.stancements.component.custom;

import melonystudios.stancements.tag.STItemTags;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;

/// Simple wrapper interface for data components that provide a [jukebox song][JukeboxSong] holder.
public interface JukeboxSongWrapper {
    /// @return A [Holder] of the stored jukebox song.
    Holder<JukeboxSong> getSong();

    /// Whether this *data component getter* should display the vanilla jukebox song tooltip.
    /// @param getter The *component getter*, usually an [item stack][ItemStack], to check.
    /// @return `true` if the getter is in the [`#stancements:shows_jukebox_song_tooltip`][STItemTags#SHOWS_JUKEBOX_SONG_TOOLTIP] item tag.
    default boolean showsJukeboxSongTooltip(DataComponentGetter getter) {
        return getter instanceof ItemStack stack && stack.is(STItemTags.SHOWS_JUKEBOX_SONG_TOOLTIP);
    }
}
