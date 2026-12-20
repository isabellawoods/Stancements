package melonystudios.stancements.client.item;

import melonystudios.stancements.Stancements;
import melonystudios.stancements.block.custom.MusicRecorderBlock;
import melonystudios.stancements.client.element.StackedRenderComponents;
import melonystudios.stancements.component.custom.ExtendedSongComponentWrapper;
import melonystudios.stancements.misc.STRegistries;
import melonystudios.stancements.misc.album.Album;
import melonystudios.stancements.util.Alignment;
import melonystudios.stancements.util.ReAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.JukeboxSong;

import java.util.Optional;

public class ClientExtendedSongTooltip implements ClientTooltipComponent {
    public static final int COVER_SIZE = 32;
    public static final int BORDERED_COVER_SIZE = 36;
    public static final int TOOLTIP_WIDTH = 160;
    private final int displayColor;
    private final Holder<JukeboxSong> song;
    private final Album.Listing listing;

    public ClientExtendedSongTooltip(ExtendedSongComponentWrapper wrapper) {
        this.displayColor = wrapper.displayColor();
        this.song = wrapper.song();
        ClientLevel level = Minecraft.getInstance().level;
        this.listing = level != null ? Album.findJukeboxSong(level.registryAccess().lookupOrThrow(STRegistries.ALBUM), this.song) : null;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Component songName = this.song.value().description();

        if (this.listing != null) {
            // cover art
            x = this.extractCoverArt(graphics, x, y);

            String[] authorAndName = songName.getString().split(I18n.get("tooltip.stancements.author_song_separator_regex"));

            // song name and author(s)
            if (authorAndName.length >= 2) {
                this.alignedScrollingText(graphics, font, Component.literal(authorAndName[1].trim()).withColor(this.displayColor), x, y, width, ARGB.opaque(0xFFFFFF));
                this.alignedScrollingText(graphics, font, MusicRecorderBlock.prettyPrintAuthorNames(authorAndName[0].trim()).withStyle(ChatFormatting.GRAY), x, y + font.lineHeight + 2, width, ARGB.opaque(0xFFFFFF));
            } else {
                this.alignedScrollingText(graphics, font, songName.copy().withColor(this.displayColor), x, y + 6, width, ARGB.opaque(0xFFFFFF));
            }

            // album line
            int albumLineY = authorAndName.length >= 2 ? font.lineHeight * 2 + 4 : font.lineHeight + 7;
            this.alignedScrollingText(graphics, font, this.listing.album().value().name().copy().append(
                    Component.translatable("tooltip.stancements.track_number", this.listing.positionInAlbum())
            ).withStyle(style -> style.withItalic(false).withColor(ChatFormatting.DARK_GRAY)), x, y + albumLineY, width, ARGB.opaque(0xFFFFFF));
        } else {
            // draw the vanilla text if the song isn't in an album
            graphics.text(font, songName.copy().withStyle(ChatFormatting.GRAY), x, y, ARGB.opaque(0xFFFFFF));
        }
    }

    private int extractCoverArt(GuiGraphicsExtractor graphics, int x, int y) {
        Optional<Identifier> albumCoverArt = this.listing.album().value().coverArt().map(ReAPI::toTexturePath);
        Identifier coverArt;
        if (albumCoverArt.isPresent() && Minecraft.getInstance().getResourceManager().getResource(albumCoverArt.get()).isPresent()) {
            coverArt = albumCoverArt.get();
        } else {
            coverArt = ReAPI.toTexturePath(Stancements.stancements("gui/album_cover_art/unknown_cover"));
        }
        x += 2;

        // cover art border
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Stancements.stancements("container/jukebox_song/cover_art_frame"), x - 2 - 9, y - 2 - 9, BORDERED_COVER_SIZE + 18, BORDERED_COVER_SIZE + 18, ARGB.opaque(this.displayColor));

        // cover art
        graphics.blit(RenderPipelines.GUI_TEXTURED, coverArt, x, y, 0, 0, COVER_SIZE, COVER_SIZE, COVER_SIZE, COVER_SIZE);
        x += BORDERED_COVER_SIZE;
        return x;
    }

    private void alignedScrollingText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int tooltipWidth, int textColor) {
        StackedRenderComponents.alignedScrollingText(graphics, font, text, Alignment.LEFT, x, y - 1, x + (Math.max(TOOLTIP_WIDTH, tooltipWidth) - BORDERED_COVER_SIZE - 2), y + font.lineHeight + 1, textColor);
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
    public int getHeight(Font font) {
        if (this.listing != null) {
            return BORDERED_COVER_SIZE;
        } else {
            return Minecraft.getInstance().font.lineHeight + 1;
        }
    }
}
