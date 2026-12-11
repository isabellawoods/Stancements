package melonystudios.stancements.event.custom;

import melonystudios.stancements.misc.recording.Track;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Optional;

/// This event is fired when a music track starts being recorded by a **music recorder** block or an **inventory recorder** item, usually a pocket recorder.
///
/// This event is fired on the [main *NeoForge* event bus][NeoForge#EVENT_BUS], and is [cancelable][ICancellableEvent].
/// @see MusicRecorder
/// @see InventoryRecorder
public class StartRecordingAttemptEvent extends PlayerEvent implements ICancellableEvent {
    private Optional<Track> clientTrack;

    /// @param player The player recording the music.
    /// @param clientTrack An *optional* music [track][Track] of the client's currently playing music from their [`MusicStation`][melonystudios.stancements.misc.recording.MusicStation].
    public StartRecordingAttemptEvent(Player player, Optional<Track> clientTrack) {
        super(player);
        this.clientTrack = clientTrack;
    }

    /// @return An *optional* music [track][Track] of the client's currently playing music from their [`MusicStation`][melonystudios.stancements.misc.recording.MusicStation].
    public Optional<Track> clientTrack() {
        return this.clientTrack;
    }

    /// Sets the client's music to the provided track.
    /// @param track The music [track][Track] to use for the recording.
    public void withClientTrack(Track track) {
        this.clientTrack = Optional.of(track);
    }

    public static MusicRecorder recordTrack(Player player, Optional<Track> clientTrack, BlockPos recorderPosition, ItemStack recordableDisc) {
        MusicRecorder event = new MusicRecorder(player, clientTrack, recorderPosition, recordableDisc);
        NeoForge.EVENT_BUS.post(event);
        return event;
    }

    public static InventoryRecorder recordTrack(Player player, Optional<Track> clientTrack, ItemStack inventoryRecorder, short slotIndex) {
        InventoryRecorder event = new InventoryRecorder(player, clientTrack, inventoryRecorder, slotIndex);
        NeoForge.EVENT_BUS.post(event);
        return event;
    }

    /// This event is fired when the player attempts to record any music using the **music recorder**, regardless of what type of recording it may be (client music or adjacent).
    ///
    /// This event is fired on the [main *NeoForge* event bus][NeoForge#EVENT_BUS], and is [cancelable][ICancellableEvent].
    /// @see melonystudios.stancements.block.custom.MusicRecorderBlock#tryRecordingFromPlayer MusicRecorderBlock.tryRecordingFromPlayer()
    /// @see melonystudios.stancements.block.custom.MusicRecorderBlock#tryRecordingFromAdjacentBlock MusicRecorderBlock.tryRecordingFromAdjacentBlock()
    public static class MusicRecorder extends StartRecordingAttemptEvent {
        private final BlockPos recorderPosition;
        private final ItemStack recordableDisc;

        /// @param player The player recording the music.
        /// @param recorderPosition The block position of the music recorder.
        /// @param recordableDisc The item stack of the item being used to record (should always have the `stancements:recordable_transform` component).
        /// @param clientTrack An *optional* music [track][Track] of the client's currently playing music from their [`MusicStation`][melonystudios.stancements.misc.recording.MusicStation].
        public MusicRecorder(Player player, Optional<Track> clientTrack, BlockPos recorderPosition, ItemStack recordableDisc) {
            super(player, clientTrack);
            this.recorderPosition = recorderPosition;
            this.recordableDisc = recordableDisc;
        }

        /// @return The block position of the music recorder.
        public BlockPos recorderPosition() {
            return this.recorderPosition;
        }

        /// @return The item stack of the item being used to record. This item should *always* have the
        /// `stancements:recordable_transform` component.
        public ItemStack recordableDisc() {
            return this.recordableDisc;
        }
    }

    /// This event is fired when one of the player's inventory recorders, usually a pocket recorder, attempts to record any music.
    ///
    /// This event is fired on the [main *NeoForge* event bus][NeoForge#EVENT_BUS], and is [cancelable][ICancellableEvent].
    /// @see melonystudios.stancements.network.ServerPayloadHandler#startRecordingAttempt ServerPayloadHandler.startRecordingAttempt()
    public static class InventoryRecorder extends StartRecordingAttemptEvent {
        private final ItemStack inventoryRecorder;
        private final short slotIndex;

        /// @param player The player recording the music.
        /// @param clientTrack An *optional* music [track][Track] of the client's currently playing music from their [`MusicStation`][melonystudios.stancements.misc.recording.MusicStation].
        /// @param inventoryRecorder An [ItemStack] of the inventory recorder where this music track may be saved.
        /// @param slotIndex The location of the inventory recorder in the player's inventory. Based off of [`SlotRanges`][net.minecraft.world.inventory.SlotRanges].
        public InventoryRecorder(Player player, Optional<Track> clientTrack, ItemStack inventoryRecorder, short slotIndex) {
            super(player, clientTrack);
            this.inventoryRecorder = inventoryRecorder;
            this.slotIndex = slotIndex;
        }

        /// @return An [ItemStack] of the inventory recorder where this music track may be saved.
        public ItemStack inventoryRecorder() {
            return this.inventoryRecorder;
        }

        /// @return The location of the inventory recorder in the player's inventory. Based off of [`SlotRanges`][net.minecraft.world.inventory.SlotRanges].
        public short slotIndex() {
            return this.slotIndex;
        }
    }
}
