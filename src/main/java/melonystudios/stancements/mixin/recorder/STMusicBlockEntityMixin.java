package melonystudios.stancements.mixin.recorder;

import com.aetherteam.aetherii.blockentity.MusicBlockEntity;
import melonystudios.stancements.blockentity.BlockBasedMusicSource;
import melonystudios.stancements.misc.recording.Track;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(MusicBlockEntity.class)
public abstract class STMusicBlockEntityMixin implements BlockBasedMusicSource {
    @Shadow public abstract MusicBlockEntity.SongPlayer getSongPlayer();
    @Shadow public abstract ItemStack getTheItem();

    @Override
    public @Nullable Track track() {
        return Track.forJukeboxSong(((JukeboxSongHolderAccessor) this.getSongPlayer()).stancements$songAsHolder());
    }

    @Override
    public int recordingDuration() {
        // exact duration of the song, so it always finishes when the song ends
        return (int) (this.getSongPlayer().getSong().lengthInTicks() - this.getSongPlayer().getTicksSinceSongStarted()) + JUKEBOX_PADDING_TICKS; // 20 ticks for padding
    }

    @Override
    @NonNull
    public ItemStack musicDisc() {
        return this.getTheItem();
    }
}
