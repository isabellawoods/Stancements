package melonystudios.stancements.mixin.recorder.inventory;

import melonystudios.stancements.client.ClientMusicStation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public class STMusicManagerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "startPlaying", at = @At("TAIL"))
    public void stancements$recordOnPlay(Music selector, CallbackInfo callback) {
        ClientMusicStation.handleInventoryRecorderTrack(this.minecraft.player, false);
    }
}
