package melonystudios.stancements.mixin.recorder;

import melonystudios.stancements.blockentity.BlockBasedMusicSource;
import melonystudios.stancements.misc.recording.Track;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(JukeboxBlockEntity.class)
public abstract class STJukeboxBlockEntityMixin implements BlockBasedMusicSource {
    @Shadow public abstract JukeboxSongPlayer getSongPlayer();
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
    @NotNull
    public ItemStack musicDisc() {
        return this.getTheItem();
    }
}
