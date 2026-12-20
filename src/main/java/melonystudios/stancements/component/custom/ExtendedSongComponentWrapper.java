package melonystudios.stancements.component.custom;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/// Wraps a data component that provides a [jukebox song][JukeboxSong] holder so the [TooltipComponent] interface can be implemented for the **extended jukebox song tooltip**.
/// @param displayColor The color used for the song title and album cover art border. Defaults to using the item's name color or the item's rarity.
/// @param song A [Holder] of the wrapped jukebox song.
public record ExtendedSongComponentWrapper(int displayColor, Holder<JukeboxSong> song) implements TooltipComponent {
    /// Wraps a data component that provides a [jukebox song][JukeboxSong] holder so the **extended jukebox song tooltip** works.
    /// @param stack An [item stack][ItemStack] to source the display color and jukebox song.
    /// @param song A [Holder] of the wrapped jukebox song.
    public static ExtendedSongComponentWrapper fromStack(ItemStack stack, Holder<JukeboxSong> song) {
        TextColor hoverColor = stack.getHoverName().getStyle().getColor();
        if (hoverColor != null) return new ExtendedSongComponentWrapper(hoverColor.getValue(), song);
        return fromRarity(stack.get(DataComponents.RARITY), song);
    }

    /// Wraps a data component that provides a [jukebox song][JukeboxSong] holder so the **extended jukebox song tooltip** works.
    /// @param rarity The item's rarity. Used to source the display color.
    /// @param song A [Holder] of the wrapped jukebox song.
    public static ExtendedSongComponentWrapper fromRarity(@Nullable Rarity rarity, Holder<JukeboxSong> song) {
        return new ExtendedSongComponentWrapper(rarity == null || rarity.getStyleModifier().apply(Style.EMPTY).getColor() == null ? -1 :
                rarity.getStyleModifier().apply(Style.EMPTY).getColor().getValue(), song);
    }

    @Override
    @NonNull
    public String toString() {
        return String.format("ExtendedSongComponentWrapper[displayColor=%s, song=%s]", this.displayColor(), this.song());
    }
}
