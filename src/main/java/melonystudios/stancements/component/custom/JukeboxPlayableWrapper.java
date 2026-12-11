package melonystudios.stancements.component.custom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.Rarity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record JukeboxPlayableWrapper(int displayColor, Holder<JukeboxSong> song) implements TooltipComponent {
    public static JukeboxPlayableWrapper fromStack(ItemStack stack, Holder<JukeboxSong> song) {
        TextColor hoverColor = stack.getHoverName().getStyle().getColor();
        if (hoverColor != null) return new JukeboxPlayableWrapper(hoverColor.getValue(), song);
        return fromRarity(stack.get(DataComponents.RARITY), song);
    }

    public static JukeboxPlayableWrapper fromRarity(@Nullable Rarity rarity, Holder<JukeboxSong> song) {
        return new JukeboxPlayableWrapper(rarity == null || rarity.getStyleModifier().apply(Style.EMPTY).getColor() == null ? -1 :
                rarity.getStyleModifier().apply(Style.EMPTY).getColor().getValue(), song);
    }

    public static Holder<JukeboxSong> unwrapHolder(EitherHolder<JukeboxSong> song) {
        ClientLevel level = Minecraft.getInstance().level;

        if (song.holder().isPresent()) {
            return song.holder().get();
        } else if (level != null) {
            return song.unwrap(level.registryAccess()).orElse(null);
        }
        return null;
    }

    @Override
    @NotNull
    public String toString() {
        return String.format("JukeboxPlayableWrapper[displayColor=%s, song=%s", this.displayColor(), this.song());
    }
}
