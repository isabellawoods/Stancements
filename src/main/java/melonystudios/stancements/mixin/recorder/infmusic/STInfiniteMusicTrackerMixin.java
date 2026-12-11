package melonystudios.stancements.mixin.recorder.infmusic;

import dev.plasticstraw.inf_music.InfiniteMusic;
import melonystudios.stancements.client.ClientMusicStation;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = InfiniteMusic.Tracker.class, remap = false)
public class STInfiniteMusicTrackerMixin {
    @Inject(method = "play", at = @At("TAIL"))
    private void stancements$recordOnPlay(Music type, CallbackInfo callback) {
        ClientMusicStation.handleInventoryRecorderTrack(Minecraft.getInstance().player, false);
    }
}
