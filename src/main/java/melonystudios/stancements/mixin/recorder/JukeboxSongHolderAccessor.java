package melonystudios.stancements.mixin.recorder;

import net.minecraft.core.Holder;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(JukeboxSongPlayer.class)
public interface JukeboxSongHolderAccessor {
    @Accessor("song")
    Holder<JukeboxSong> stancements$songAsHolder();
}
