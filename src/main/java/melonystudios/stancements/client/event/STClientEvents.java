package melonystudios.stancements.client.event;

import com.mojang.datafixers.util.Either;
import melonystudios.stancements.Stancements;
import melonystudios.stancements.block.STBlocks;
import melonystudios.stancements.blockentity.custom.DyedWaterCauldronBlockEntity;
import melonystudios.stancements.client.STClient;
import melonystudios.stancements.client.command.MelonyStudiosHelpCommands;
import melonystudios.stancements.client.command.SendCurrentTrackToServerCommand;
import melonystudios.stancements.client.command.SendTrackToServerCommand;
import melonystudios.stancements.client.item.ClientExtendedSongTooltip;
import melonystudios.stancements.client.item.ClientTrackStorageTooltip;
import melonystudios.stancements.client.item.RecordedDiscClientExtension;
import melonystudios.stancements.client.item.properties.InventoryRecorderState;
import melonystudios.stancements.client.item.properties.StorageInserted;
import melonystudios.stancements.client.screen.AlbumScreen;
import melonystudios.stancements.component.STDataComponents;
import melonystudios.stancements.component.custom.InventoryRecorder;
import melonystudios.stancements.component.custom.ExtendedSongComponentWrapper;
import melonystudios.stancements.component.custom.JukeboxSongWrapper;
import melonystudios.stancements.component.custom.TrackStorage;
import melonystudios.stancements.container.STMenuTypes;
import melonystudios.stancements.item.STItems;
import melonystudios.stancements.misc.recording.MusicStation;
import melonystudios.stancements.network.SendClientTrack;
import melonystudios.stancements.network.ServerPayloadHandler;
import melonystudios.stancements.network.StartRecordingAttempt;
import melonystudios.stancements.option.STCommonOptions;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;
import java.util.function.Consumer;

@EventBusSubscriber(modid = Stancements.MOD_ID, value = Dist.CLIENT)
public class STClientEvents {
    @SubscribeEvent
    public static void registerSelectModelProperties(RegisterSelectItemModelPropertyEvent event) {
        event.register(Stancements.stancements("inventory_recorder/state"), InventoryRecorderState.TYPE);
    }

    @SubscribeEvent
    public static void registerConditionalModelProperties(RegisterConditionalItemModelPropertyEvent event) {
        event.register(Stancements.stancements("inventory_recorder/storage_inserted"), StorageInserted.CODEC);
    }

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
        event.register(ExtendedSongComponentWrapper.class, ClientExtendedSongTooltip::new);
    }

    @SubscribeEvent
    public static void gatherClientTooltips(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();

        // Track storage display
        if (stack.has(STDataComponents.TRACK_STORAGE)) {
            getClientTooltipIndex(stack, event.getTooltipElements().size(), STDataComponents.TRACK_STORAGE.get(),
                    index -> event.getTooltipElements().add(index, Either.right(stack.get(STDataComponents.TRACK_STORAGE)))
            );
        } else if (stack.has(STDataComponents.INVENTORY_RECORDER)) {
            InventoryRecorder recorder = stack.getOrDefault(STDataComponents.INVENTORY_RECORDER, InventoryRecorder.EMPTY);
            if (recorder.item().isPresent() && recorder.item().get().has(STDataComponents.TRACK_STORAGE)) {
                getClientTooltipIndex(stack, event.getTooltipElements().size(), STDataComponents.TRACK_STORAGE.get(),
                        index -> event.getTooltipElements().add(index, Either.right(recorder.item().get().get(STDataComponents.TRACK_STORAGE)))
                );
            }
        }

        // Extended jukebox song tooltip
        if (STCommonOptions.EXTENDED_JUKEBOX_SONG_TOOLTIP.get()) MusicStation.findJukeboxPlayableType(stack)
                .forEach(playable -> getClientTooltipIndex(stack, event.getTooltipElements().size(), playable.type(),
                        index -> event.getTooltipElements().add(index, Either.right(ExtendedSongComponentWrapper.fromStack(stack, ((JukeboxSongWrapper) playable.value()).getSong())))
                ));
    }

    private static void getClientTooltipIndex(ItemStack stack, int elementCount, DataComponentType<?> componentType, Consumer<Integer> tooltipIndex) {
        TooltipDisplay display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        if (!display.shows(componentType)) return;
        tooltipIndex.accept(elementCount <= 0 ? 0 : 1);
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        MelonyStudiosHelpCommands.register(event.getDispatcher());
        SendTrackToServerCommand.register(event.getDispatcher());
        SendCurrentTrackToServerCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void registerBlockColorHandlers(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(DyedWaterCauldronBlockEntity.dyedWaterCauldron()), STBlocks.DYED_WATER_CAULDRON.get());
    }

    @SubscribeEvent
    public static void stopAmbientMusicWhilePlayingDisc(SelectMusicEvent event) {
        if (STClient.isMusicDiscPlaying()) event.setMusic(null);
    }

    @SubscribeEvent
    public static void turnTrackStoragePage(ScreenEvent.MouseScrolled.Pre event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> container && container.getHoveredSlot() != null) {
            ItemStack slotStack = container.getHoveredSlot().getItem();
            if (slotStack.has(STDataComponents.TRACK_STORAGE) && TrackStorage.isPaginated(slotStack.get(STDataComponents.TRACK_STORAGE))) {
                event.setCanceled(true);
                TrackStorage.turnPage(slotStack, event.getScrollDeltaY() > 0.0);
            } else if (slotStack.has(STDataComponents.INVENTORY_RECORDER)) {
                InventoryRecorder recorder = slotStack.getOrDefault(STDataComponents.INVENTORY_RECORDER, InventoryRecorder.EMPTY);
                if (recorder.item().isPresent() && recorder.item().get().has(STDataComponents.TRACK_STORAGE) && TrackStorage.isPaginated(recorder.item().get().get(STDataComponents.TRACK_STORAGE))) {
                    event.setCanceled(true);
                    // in 26.1 inventory recorders use item stack templates, which makes this a little convoluted since they're not modifiable directly ~isa 20-12-26
                    ItemStack recorderItem = recorder.item().get().create();
                    InventoryRecorder.Mutable mutable = new InventoryRecorder.Mutable(recorder);

                    TrackStorage.turnPage(recorderItem, event.getScrollDeltaY() > 0.0);
                    mutable.insertTrackStorage(ItemStackTemplate.fromNonEmptyStack(recorderItem));
                    slotStack.set(STDataComponents.INVENTORY_RECORDER, mutable.toImmutable());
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
