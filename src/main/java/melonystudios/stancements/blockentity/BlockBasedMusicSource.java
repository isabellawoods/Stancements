package melonystudios.stancements.blockentity;

import melonystudios.stancements.misc.recording.MusicStation;
import melonystudios.stancements.misc.recording.Track;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/// Necessary data about the adjacent block for music recording.
/// @see melonystudios.stancements.block.custom.MusicRecorderBlock#tryRecordingFromAdjacentBlock MusicRecorderBlock.tryRecordingFromAdjacentBlock()
public interface BlockBasedMusicSource {
    int DEFAULT_TICKS_UNTIL_FINISHED = -1;
    int JUKEBOX_PADDING_TICKS = 20;

    /// The music [track][Track] being played by this block entity. May be `null`.
    @Nullable Track track();

    /// The time it takes to finish recording this song, in ticks. For jukeboxes,
    /// an extra [`20` ticks][#JUKEBOX_PADDING_TICKS] is added to the end.
    int recordingDuration();

    /// The item stack of the disc playing the song.
    /// Recording is blocked if this disc is marked as a [copy][melonystudios.stancements.component.custom.MusicData#copied()].
    @NotNull ItemStack musicDisc();

    static Track sourceTrackFromItem(ItemStack stack) {
        return MusicStation.findJukeboxPlayable(stack)
                .filter(playable -> playable.song().holder().isPresent())
                .map(playable -> Track.forJukeboxSong(playable.song().holder().get()))
                .findFirst()
                .orElse(null);
    }
}
