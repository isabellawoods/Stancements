package melonystudios.stancements.mixin.recorder.infmusic;

import dev.plasticstraw.inf_music.InfiniteMusic;
import melonystudios.stancements.client.STClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = InfiniteMusic.class, remap = false)
public class STInfiniteMusicMixin {
    @Inject(method = "isMusicDiscMusicPlaying", at = @At("TAIL"), cancellable = true)
    private static void stancements$hasBlockingDisc(CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(STClient.isMusicDiscPlaying());
    }
}
