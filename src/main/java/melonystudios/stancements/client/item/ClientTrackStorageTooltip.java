package melonystudios.stancements.client.item;

import com.mojang.blaze3d.systems.RenderSystem;
import melonystudios.renderslice.api.Alignment;
import melonystudios.renderslice.api.SliceComponents;
import melonystudios.stancements.Stancements;
import melonystudios.stancements.component.custom.TrackStorage;
import melonystudios.stancements.option.STCommonOptions;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class ClientTrackStorageTooltip implements ClientTooltipComponent {
    private static final int FULLNESS_BAR_HEIGHT = 20;
    private static final int PAGE_TEXT_HEIGHT = 13;
    private static final Component DESCRIPTION_TEXT = Component.translatable("tooltip.stancements.cassette_tape").withStyle(ChatFormatting.GRAY);
    private final TrackStorage storage;

    public ClientTrackStorageTooltip(TrackStorage storage) {
        this.storage = storage;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        int width = this.getWidth(font);

        List<MutableComponent> lines = this.storage.getLinesToDisplay(level, STCommonOptions.TRACKS_PER_RECORDER_PAGE.get());

        if (!lines.isEmpty()) {
            if (this.storage.tracklist().size() > STCommonOptions.TRACKS_PER_RECORDER_PAGE.get()) {
                graphics.drawCenteredString(font, Component.translatable(
                        "tooltip.stancements.inventory_recorder.page",
                        this.storage.page(), TrackStorage.getPageCount(this.storage)
                ), x + width / 2, y, 0xFFFFFF);
                y += PAGE_TEXT_HEIGHT;
            }

            RenderSystem.enableBlend();
            graphics.blitSprite(Stancements.stancements("container/inventory_recorder/track_storage_background"), x, y - 2, width, 3 + (font.lineHeight + 2) * lines.size());

            for (MutableComponent line : lines) {
                SliceComponents.alignedScrollingText(graphics, font, line, Alignment.LEFT, x + 3, y, x + width - 3, y + font.lineHeight + 1, 0xFFFFFF, SliceComponents.TRANSPARENT_DROP_SHADOW_COLOR);
                y += font.lineHeight + 2;
            }
            RenderSystem.disableBlend();
            y += 3;
        } else {
            SliceComponents.centeredTextWithWordWrap(graphics, font, DESCRIPTION_TEXT, x + width / 2, y, width, 0xFFFFFF);
            y += font.split(DESCRIPTION_TEXT, width).size() * font.lineHeight + 2;
        }

        this.renderFullnessBar(graphics, font, x, y);
    }

    private void renderFullnessBar(GuiGraphics graphics, Font font, int x, int y) {
        float fullnessFraction = (float) this.storage.tracklist().size() / this.storage.capacity();
        int width = this.getWidth(font);

        RenderSystem.enableBlend();
        graphics.blitSprite(this.storage.backgroundSprite(), x, y, width, 14);
        graphics.blitSprite(this.storage.fillSprite(), x, y, (int) (width * fullnessFraction), 14);
        RenderSystem.disableBlend();
        SliceComponents.centeredTextWithDropShadow(graphics, font, this.storage.getFullnessText(), x + 75, y + 3, 0xFFFFFF, SliceComponents.TRANSPARENT_DROP_SHADOW_COLOR);
    }

    @Override
    public int getWidth(Font font) {
        return this.getWidth();
    }

    public int getWidth() {
        return 150;
    }

    @Override
    public int getHeight() {
        ClientLevel level = Minecraft.getInstance().level;
        Font font = Minecraft.getInstance().font;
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
