package melonystudios.stancements.client.event;

import com.mojang.datafixers.util.Either;
import melonystudios.reutilities.api.ReAPI;
import melonystudios.stancements.Stancements;
import melonystudios.stancements.block.STBlocks;
import melonystudios.stancements.blockentity.custom.DyedWaterCauldronBlockEntity;
import melonystudios.stancements.client.STClient;
import melonystudios.stancements.client.command.SendCurrentTrackToServerCommand;
import melonystudios.stancements.client.command.SendTrackToServerCommand;
import melonystudios.stancements.client.item.ClientJukeboxSongTooltip;
import melonystudios.stancements.client.item.ClientTrackStorageTooltip;
import melonystudios.stancements.client.item.RecordedDiscClientExtension;
import melonystudios.stancements.client.screen.AlbumScreen;
import melonystudios.stancements.component.STDataComponents;
import melonystudios.stancements.component.custom.InventoryRecorder;
import melonystudios.stancements.component.custom.JukeboxPlayableWrapper;
import melonystudios.stancements.component.custom.TrackStorage;
import melonystudios.stancements.container.STMenuTypes;
import melonystudios.stancements.item.STItems;
import melonystudios.stancements.item.custom.DyedWaterBucketItem;
import melonystudios.stancements.item.custom.RecordedDiscItem;
import melonystudios.stancements.misc.recording.MusicStation;
import melonystudios.stancements.network.SendClientTrack;
import melonystudios.stancements.network.ServerPayloadHandler;
import melonystudios.stancements.network.StartRecordingAttempt;
import melonystudios.stancements.option.STCommonOptions;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.function.Consumer;

import static melonystudios.stancements.item.custom.DyedWaterBucketItem.DEFAULT_WATER_COLOR;

@EventBusSubscriber(modid = Stancements.MOD_ID, value = Dist.CLIENT)
public class STClientEvents {
    @SubscribeEvent
    public static void registerBuiltInResourcePacks(AddPackFindersEvent event) {
        event.addPackFinders(
                Stancements.stancements("resourcepacks/" + Stancements.RMS_ID),
                PackType.CLIENT_RESOURCES,
                Component.translatable(Util.makeDescriptionId("pack", Stancements.stancements(Stancements.RMS_ID)), Component.translatable("pack.stancements.prefix").withColor(Stancements.ACCENT_COLOR)),
                PackSource.BUILT_IN,
                false,
                Pack.Position.TOP
        );
    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(STMenuTypes.ALBUM.get(), AlbumScreen::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new RecordedDiscClientExtension(), STItems.RECORDED_DISC, STItems.SCULK_INFESTED_RECORDED_DISC);
    }

    @SubscribeEvent
    public static void registerClientTooltips(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(TrackStorage.class, ClientTrackStorageTooltip::new);
        event.register(JukeboxPlayableWrapper.class, ClientJukeboxSongTooltip::new);
    }

    @SubscribeEvent
    public static void gatherClientTooltips(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();

        // Track storage display
        if (stack.has(STDataComponents.TRACK_STORAGE)) {
            getClientTooltipIndex(stack, event.getTooltipElements().size(), "track_storage",
                    index -> event.getTooltipElements().add(index, Either.right(stack.get(STDataComponents.TRACK_STORAGE)))
            );
        } else if (stack.has(STDataComponents.INVENTORY_RECORDER)) {
            InventoryRecorder recorder = stack.getOrDefault(STDataComponents.INVENTORY_RECORDER, InventoryRecorder.EMPTY);
            if (!recorder.item().isEmpty() && recorder.item().has(STDataComponents.TRACK_STORAGE)) {
                getClientTooltipIndex(recorder.item(), event.getTooltipElements().size(), "track_storage",
                        index -> event.getTooltipElements().add(1, Either.right(recorder.item().get(STDataComponents.TRACK_STORAGE)))
                );
            }
        }

        // Extended jukebox song tooltip
        if (STCommonOptions.UPDATED_JUKEBOX_SONG_TOOLTIP.get()) MusicStation.findJukeboxPlayable(stack)
                .forEach(playable -> getClientTooltipIndex(stack, event.getTooltipElements().size(), "extended_jukebox_song",
                        index -> event.getTooltipElements().add(index, Either.right(JukeboxPlayableWrapper.fromStack(stack, JukeboxPlayableWrapper.unwrapHolder(playable.song()))))
                ));
    }

    private static void getClientTooltipIndex(ItemStack stack, int elementCount, String hidingName, Consumer<Integer> tooltipIndex) {
        if (stack.has(DataComponents.HIDE_TOOLTIP) || !ReAPI.shouldDisplay(stack, Stancements.stancements(hidingName))) {
            return;
        }
        tooltipIndex.accept(elementCount <= 0 ? 0 : 1);
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        SendTrackToServerCommand.register(event.getDispatcher());
        SendCurrentTrackToServerCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void registerBlockColorHandlers(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (level == null || pos == null) return DEFAULT_WATER_COLOR;
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof DyedWaterCauldronBlockEntity cauldron) {
                return cauldron.getWaterColor();
            } else {
                return 0x5DB7EF; // Cherry grove water color (for testing)
            }
        }, STBlocks.DYED_WATER_CAULDRON.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? -1 : DyedItemColor.getOrDefault(stack, RecordedDiscItem.DEFAULT_DISC_COLOR), STItems.RECORDED_DISC.get());
        event.register((stack, tintIndex) -> tintIndex <= 1 ? -1 : DyedItemColor.getOrDefault(stack, RecordedDiscItem.DEFAULT_DISC_COLOR), STItems.SCULK_INFESTED_RECORDED_DISC.get());
        event.register((stack, tintIndex) -> tintIndex > 0 ? -1 : DyedWaterBucketItem.getColor(stack), STItems.DYED_WATER_BUCKET.get());
    }

    @SubscribeEvent
    public static void stopAmbientMusicWhilePlayingDisc(SelectMusicEvent event) {
        if (STClient.isMusicDiscPlaying()) event.setMusic(null);
    }

    @SubscribeEvent
    public static void turnTrackStoragePage(ScreenEvent.MouseScrolled.Pre event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> container && container.getSlotUnderMouse() != null) {
            ItemStack slotStack = container.getSlotUnderMouse().getItem();
            if (slotStack.has(STDataComponents.TRACK_STORAGE) && TrackStorage.isPaginated(slotStack.get(STDataComponents.TRACK_STORAGE))) {
                TrackStorage.turnPage(slotStack, event.getScrollDeltaY() > 0.0);
                event.setCanceled(true);
            } else if (slotStack.has(STDataComponents.INVENTORY_RECORDER)) {
                InventoryRecorder recorder = slotStack.getOrDefault(STDataComponents.INVENTORY_RECORDER, InventoryRecorder.EMPTY);
                if (!recorder.item().isEmpty() && recorder.item().has(STDataComponents.TRACK_STORAGE) && TrackStorage.isPaginated(recorder.item().get(STDataComponents.TRACK_STORAGE))) {
                    TrackStorage.turnPage(recorder.item(), event.getScrollDeltaY() > 0.0);
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(Stancements.NETWORK_VERSION);
        registrar.playToServer(StartRecordingAttempt.TYPE, StartRecordingAttempt.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ServerPayloadHandler.startRecordingAttempt(payload, context)
        ).exceptionally(throwable -> logExceptionMessage(context.player(), throwable)));

        registrar.playToServer(SendClientTrack.TYPE, SendClientTrack.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> ServerPayloadHandler.receiveClientTrack(payload, context)
        ).exceptionally(throwable -> logExceptionMessage(context.player(), throwable)));
    }

    private static Void logExceptionMessage(Player player, Throwable throwable) {
        Stancements.LOGGER.error("Exception while processing music data send by {}'s client", player.getDisplayName().getString(), throwable);
        return null;
    }
}
