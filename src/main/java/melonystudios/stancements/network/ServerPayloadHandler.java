package melonystudios.stancements.network;

import melonystudios.stancements.block.custom.MusicRecorderBlock;
import melonystudios.stancements.blockentity.custom.MusicRecorderBlockEntity;
import melonystudios.stancements.component.custom.InventoryRecorder;
import melonystudios.stancements.event.custom.StartRecordingAttemptEvent;
import melonystudios.stancements.misc.recording.Track;
import melonystudios.stancements.option.STCommonOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

/// Handles all serverbound payloads registered by *Stancements*.
/// @see StartRecordingAttempt
/// @see SendClientTrack
public class ServerPayloadHandler {
    /// Attempts to start a recording of music from the [client's music station][melonystudios.stancements.client.ClientMusicStation] or from adjacent jukeboxes.
    /// @param receival The [StartRecordingAttempt] payload, containing the position, inserted disc, the client's music and the volumes of the client's sound-related sliders.
    /// @param context The payload context.
    @SuppressWarnings("deprecation")
    public static void startRecordingAttempt(StartRecordingAttempt receival, IPayloadContext context) {
        if (!(context.player().level() instanceof ServerLevel level) || !level.hasChunkAt(receival.position())) return;
        BlockState state = level.getBlockState(receival.position());

        if (!(state.getBlock() instanceof MusicRecorderBlock recorder)) return;
        if (!(level.getBlockEntity(receival.position()) instanceof MusicRecorderBlockEntity blockEntity)) return;

        // block any type of recording if their "Master Volume" is 0
        var volumes = receival.volumes();
        if (!volumes.master()) {
            // at least put the disc in the recorder if it can't be recorded
            blockEntity.insertDisc(receival.recordableDisc());
            return;
        }

        // fire recording event ~isa 26-06-26
        StartRecordingAttemptEvent event = StartRecordingAttemptEvent.recordTrack(context.player(), receival.clientTrack(), receival.position(), receival.recordableDisc());
        if (event.isCanceled()) {
            // at least put the disc in the recorder if it can't be recorded
            blockEntity.insertDisc(receival.recordableDisc());
            return;
        }

        Optional<Track> clientTrack = receival.clientTrack();
        if (event.clientTrack().isPresent()) clientTrack = event.clientTrack();

        if (clientTrack.isPresent() && volumes.music()) {
            // always record current song first
            recorder.tryRecordingFromPlayer(level, state, receival.position(), context.player(), receival.recordableDisc(), clientTrack.get(), STCommonOptions.DEFAULT_RECORDING_DURATION.get());
        } else if (volumes.records()) {
            // if none is playing, try recording from an adjacent jukebox
            recorder.tryRecordingFromAdjacentBlock(level, state, receival.position(), context.player(), receival.recordableDisc());
        } else {
            // at least put the disc in the recorder if it can't be recorded
            blockEntity.insertDisc(receival.recordableDisc());
        }

        context.player().awardStat(Stats.ITEM_USED.get(receival.recordableDisc().getItem()));
    }

    /// Starts a recording on the `inventory_recorder` located at the given slot index.
    /// @param payload The [SendClientTrack] payload, containing the music [track][melonystudios.stancements.misc.recording.Track] to record at a given slot.
    /// @param context The payload context.
    public static void receiveClientTrack(SendClientTrack payload, IPayloadContext context) {
        ItemStack recorderStack = payload.inventoryRecorderByIndex(context.player().getInventory());

        StartRecordingAttemptEvent event = StartRecordingAttemptEvent.recordTrack(context.player(), payload.clientTrack().optionally(), recorderStack, payload.slotIndex());
        if (event.isCanceled() || event.clientTrack().isEmpty()) return;

        InventoryRecorder.startRecording(context.player().level(), recorderStack, event.clientTrack().get(), payload.showRecordingText());
    }
}
