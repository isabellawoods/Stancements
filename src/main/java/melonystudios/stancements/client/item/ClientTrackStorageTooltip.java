package melonystudios.stancements.client.item;

import melonystudios.stancements.Stancements;
import melonystudios.stancements.client.STClient;
import melonystudios.stancements.client.element.StackedRenderComponents;
import melonystudios.stancements.component.custom.TrackStorage;
import melonystudios.stancements.option.STCommonOptions;
import melonystudios.stancements.util.Alignment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.ARGB;

import java.util.List;

public class ClientTrackStorageTooltip implements ClientTooltipComponent {
    private static final int FULLNESS_BAR_HEIGHT = 20;
    private static final int PAGE_TEXT_HEIGHT = 13;
    private static final Component DESCRIPTION_TEXT = Component.translatable("tooltip.stancements.cassette_tape").withStyle(ChatFormatting.GRAY);
    private final TrackStorage storage;

    public ClientTrackStorageTooltip(TrackStorage storage) {
        this.storage = storage;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) return;
        int contentWidth = this.getWidth(font);
        int contentX = x + (width - contentWidth) / 2;

        List<MutableComponent> lines = this.storage.getLinesToDisplay(level, STCommonOptions.TRACKS_PER_RECORDER_PAGE.get());

        if (!lines.isEmpty()) {
            if (this.storage.tracklist().size() > STCommonOptions.TRACKS_PER_RECORDER_PAGE.get()) {
                graphics.centeredText(font, Component.translatable(
                        "tooltip.stancements.inventory_recorder.page",
                        this.storage.page(), TrackStorage.getPageCount(this.storage)
                ), contentX + contentWidth / 2, y, ARGB.opaque(0xFFFFFF));
                y += PAGE_TEXT_HEIGHT;
            }

            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Stancements.stancements("container/inventory_recorder/track_storage_background"), contentX, y - 2, contentWidth, 3 + (font.lineHeight + 2) * lines.size());

            for (MutableComponent line : lines) {
                MutableComponent backdroppedLine = line.copy().withStyle(style -> style.withShadowColor(STClient.TRANSPARENT_DROP_SHADOW_COLOR));
                StackedRenderComponents.alignedScrollingText(graphics, font, backdroppedLine, Alignment.LEFT, contentX + 3, y, contentX + contentWidth - 3, y + font.lineHeight + 1, ARGB.opaque(0xFFFFFF));
                y += font.lineHeight + 2;
            }
            y += 3;
        } else {
            StackedRenderComponents.centeredTextWithWordWrap(graphics, font, DESCRIPTION_TEXT, contentX + contentWidth / 2, y, contentWidth, ARGB.opaque(0xFFFFFF));
            y += font.split(DESCRIPTION_TEXT, contentWidth).size() * font.lineHeight + 2;
        }

        this.extractFullnessBar(graphics, font, contentX, y);
    }

    private void extractFullnessBar(GuiGraphicsExtractor graphics, Font font, int x, int y) {
        float fullnessFraction = (float) this.storage.tracklist().size() / this.storage.capacity();
        int width = this.getWidth(font);
        MutableComponent fullnessText = this.storage.getFullnessText().copy().withStyle(style -> style.withShadowColor(STClient.TRANSPARENT_DROP_SHADOW_COLOR));

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.storage.backgroundSprite(), x, y, width, 14);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.storage.fillSprite(), x, y, (int) (width * fullnessFraction), 14);
        graphics.centeredText(font, fullnessText, x + 75, y + 3, ARGB.opaque(0xFFFFFF));
    }

    @Override
    public int getWidth(Font font) {
        return 150;
    }

    @Override
    public int getHeight(Font font) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return FULLNESS_BAR_HEIGHT;

        int tracksPerStoragePage = STCommonOptions.TRACKS_PER_RECORDER_PAGE.get();
        int lineCount = this.storage.getLineCountForHeight(tracksPerStoragePage);

        if (lineCount <= 0) {
            int descriptionLines = font.split(DESCRIPTION_TEXT, this.getWidth(font)).size();
            return descriptionLines * font.lineHeight + FULLNESS_BAR_HEIGHT;
        } else {
            return lineCount * (font.lineHeight + 2) + FULLNESS_BAR_HEIGHT + (this.storage.tracklist().size() > tracksPerStoragePage ? PAGE_TEXT_HEIGHT : 0);
        }
    }
}
