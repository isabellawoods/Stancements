package melonystudios.stancements.component.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import melonystudios.stancements.util.STCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record DelayedActionBarDisplay(Component text, long displayTick) {
    public static final Codec<DelayedActionBarDisplay> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ComponentSerialization.CODEC.fieldOf("text").forGetter(DelayedActionBarDisplay::text),
            STCodecs.longRange(0, Long.MAX_VALUE).fieldOf("display_tick").forGetter(DelayedActionBarDisplay::displayTick)
    ).apply(instance, DelayedActionBarDisplay::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, DelayedActionBarDisplay> STREAM_CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC,
            DelayedActionBarDisplay::text,
            ByteBufCodecs.VAR_LONG,
            DelayedActionBarDisplay::displayTick,
            DelayedActionBarDisplay::new
    );

    @Override
    @NotNull
    public String toString() {
        return String.format("DelayedActionBarDisplay[text=%s, displayTick=%s", this.text(), this.displayTick());
    }
}
