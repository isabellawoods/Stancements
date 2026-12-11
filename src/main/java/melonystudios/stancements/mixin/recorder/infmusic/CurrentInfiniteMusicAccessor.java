package melonystudios.stancements.mixin.recorder.infmusic;

import dev.plasticstraw.inf_music.InfiniteMusic;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(value = InfiniteMusic.Tracker.class, remap = false)
public interface CurrentInfiniteMusicAccessor {
    @Accessor("currentMusicPlaying")
    @Nullable SoundInstance stancements$getCurrentMusic();
}
