package melonystudios.stancements.client.item;

import com.mojang.blaze3d.systems.RenderSystem;
import melonystudios.renderslice.api.Alignment;
import melonystudios.renderslice.api.SliceComponents;
import melonystudios.reutilities.api.ReAPI;
import melonystudios.stancements.Stancements;
import melonystudios.stancements.block.custom.MusicRecorderBlock;
import melonystudios.stancements.component.custom.JukeboxPlayableWrapper;
import melonystudios.stancements.misc.STRegistries;
import melonystudios.stancements.misc.album.Album;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.JukeboxSong;

import java.util.Optional;

import static net.minecraft.util.FastColor.ARGB32.*;

public class ClientJukeboxSongTooltip implements ClientTooltipComponent {
    public static final int COVER_SIZE = 32;
    public static final int BORDERED_COVER_SIZE = 36;
    public static final int TOOLTIP_WIDTH = 160;
    private final int displayColor;
    private final Holder<JukeboxSong> song;
    private final Album.Listing listing;

    public ClientJukeboxSongTooltip(JukeboxPlayableWrapper wrapper) {
        this.displayColor = wrapper.displayColor();
        this.song = wrapper.song();
        ClientLevel level = Minecraft.getInstance().level;
        this.listing = level != null ? Album.findJukeboxSong(level.registryAccess().registryOrThrow(STRegistries.ALBUM), this.song) : null;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Component songName = this.song.value().description();

        if (this.listing != null) {
            // cover art
            x = this.renderCoverArt(graphics, x, y);

            String[] authorAndName = songName.getString().split(I18n.get("tooltip.stancements.author_song_separator_regex"));
            int darkerDisplayColor = darkenColor(this.displayColor, 255, 0.25F);

            // song name and author(s)
            if (authorAndName.length >= 2) {
                this.alignedScrollingText(graphics, font, Component.literal(authorAndName[1].trim()).withColor(this.displayColor), x, y, 0xFFFFFF, darkerDisplayColor);
                this.alignedScrollingText(graphics, font, MusicRecorderBlock.prettyPrintAuthorNames(authorAndName[0].trim()).withStyle(ChatFormatting.GRAY), x, y + font.lineHeight + 2, 0xFFFFFF, 0x2A2A2A);
            } else {
                this.alignedScrollingText(graphics, font, songName.copy().withColor(this.displayColor), x, y + 6, 0xFFFFFF, darkerDisplayColor);
            }

            // album line
            int albumLineY = authorAndName.length >= 2 ? font.lineHeight * 2 + 4 : font.lineHeight + 7;
            this.alignedScrollingText(graphics, font, this.listing.album().value().name().copy().append(
                    Component.translatable("tooltip.stancements.track_number", this.listing.positionInAlbum())
            ).withStyle(style -> style.withItalic(false).withColor(ChatFormatting.DARK_GRAY)), x, y + albumLineY, 0xFFFFFF, 0x151515);
        } else {
            // draw the vanilla text if the song isn't in an album
            graphics.drawString(font, songName.copy().withStyle(ChatFormatting.GRAY), x, y - 1, 0xFFFFFF);
        }
    }

    private int renderCoverArt(GuiGraphics graphics, int x, int y) {
        Optional<ResourceLocation> albumCoverArt = this.listing.album().value().coverArt().map(ReAPI::toTexturePath);
        ResourceLocation coverArt;
        if (albumCoverArt.isPresent() && Minecraft.getInstance().getResourceManager().getResource(albumCoverArt.get()).isPresent()) {
            coverArt = albumCoverArt.get();
        } else {
            coverArt = ReAPI.toTexturePath(Stancements.stancements("gui/album_cover_art/unknown_cover"));
        }
        x += 2;
        RenderSystem.enableBlend();

        // cover art border
        graphics.setColor((float) red(this.displayColor) / 255, (float) green(this.displayColor) / 255, (float) blue(this.displayColor) / 255, 1);
        graphics.blitSprite(Stancements.stancements("container/jukebox_song/cover_art_frame"), x - 2 - 9, y - 2 - 9, BORDERED_COVER_SIZE + 18, BORDERED_COVER_SIZE + 18);
        graphics.setColor(1, 1, 1, 1);

        // cover art
        graphics.blit(coverArt, x, y, 0, 0, COVER_SIZE, COVER_SIZE, COVER_SIZE, COVER_SIZE);
        RenderSystem.disableBlend();
        x += BORDERED_COVER_SIZE;
        return x;
    }

    private void alignedScrollingText(GuiGraphics graphics, Font font, Component text, int x, int y, int textColor, int dropShadowColor) {
        SliceComponents.alignedScrollingText(graphics, font, text, Alignment.LEFT, x, y - 1, x + (TOOLTIP_WIDTH - BORDERED_COVER_SIZE - 2), y + font.lineHeight + 1, textColor, dropShadowColor);
    }

    /// Darkens a color based on a darkening factor.
    /// @param color The color to be darkened.
    /// @param alpha The transparency to be applied on the color. Defaults to `255`.
    /// @param darkeningFactor How much to darken the color. Defaults to `0.25`.
    /// @author isabellawoods, adapted from [*Mellow UI* `5.0.0-beta.4`](https://github.com/isabellawoods/Mellow-UI/blob/536a0b4e4dc3c3b472d1e2c6df149f4324f83740/src/main/java/melonystudios/mellowui/element/text/TextComponents.java#L152-L157)
    // todo: move this to SliceComponents
    public static int darkenColor(int color, int alpha, float darkeningFactor) {
        float red = red(color) * darkeningFactor;
        float green = green(color) * darkeningFactor;
        float blue = blue(color) * darkeningFactor;
        return color(alpha, (int) red, (int) green, (int) blue);
    }

    @Override
    public int getWidth(Font font) {
        if (this.listing != null) {
            return TOOLTIP_WIDTH;
        } else {
            return font.width(this.song.value().description());
        }
    }

    @Override
    public int getHeight() {
        if (this.listing != null) {
            return BORDERED_COVER_SIZE;
        } else {
            return Minecraft.getInstance().font.lineHeight;
        }
    }
}
