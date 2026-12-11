package melonystudios.stancements.compat.infmusic;

import dev.plasticstraw.inf_music.InfiniteMusic;
import melonystudios.stancements.mixin.recorder.infmusic.CurrentInfiniteMusicAccessor;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.jetbrains.annotations.Nullable;

/// An interface between [*Music Delay Remover*](https://modrinth.com/mod/infinite-music)'s music [`Tracker`][InfiniteMusic.Tracker] and *Stancements*.
public class MusicDelayRemoverCompat {
    /// Gets the currently playing music from [*Music Delay Remover*](https://modrinth.com/mod/infinite-music)'s music [`Tracker`][InfiniteMusic.Tracker].
    /// @return A *nullable* sound instance of the music.
    public static @Nullable SoundInstance get() {
        return ((CurrentInfiniteMusicAccessor) InfiniteMusic.TRACKER).stancements$getCurrentMusic();
    }
}
