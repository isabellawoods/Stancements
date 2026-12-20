package melonystudios.stancements.mixin.album;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import melonystudios.stancements.component.custom.JukeboxSongWrapper;
import melonystudios.stancements.option.STCommonOptions;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.JukeboxSong;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

@Mixin(JukeboxPlayable.class)
public abstract class STJukeboxPlayableMixin implements JukeboxSongWrapper {
    @Shadow
    public abstract Holder<JukeboxSong> song();

    @WrapOperation(method = "addToTooltip", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
    private <T> void stancements$toggleDefaultTooltip(Consumer<T> instance, T component, Operation<Void> original, @Local(argsOnly = true) DataComponentGetter components) {
        if (!STCommonOptions.EXTENDED_JUKEBOX_SONG_TOOLTIP.get() || this.showsJukeboxSongTooltip(components)) original.call(instance, component);
    }

    @Override
    public Holder<JukeboxSong> getSong() {
        return this.song();
    }
}
