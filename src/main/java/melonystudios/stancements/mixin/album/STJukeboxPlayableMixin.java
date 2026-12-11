package melonystudios.stancements.mixin.album;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import melonystudios.stancements.option.STCommonOptions;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.JukeboxPlayable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(JukeboxPlayable.class)
public class STJukeboxPlayableMixin {
    @WrapOperation(method = "addToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/EitherHolder;unwrap(Lnet/minecraft/core/HolderLookup$Provider;)Ljava/util/Optional;"))
    private <T> Optional<Holder<T>> stancements$toggleDefaultTooltip(EitherHolder<T> holder, HolderLookup.Provider registries, Operation<Optional<Holder<T>>> original) {
        if (STCommonOptions.UPDATED_JUKEBOX_SONG_TOOLTIP.get()) return Optional.empty();
        return original.call(holder, registries);
    }
}
