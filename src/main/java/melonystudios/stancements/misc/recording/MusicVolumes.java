package melonystudios.stancements.misc.recording;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MusicVolumes(boolean master, boolean music, boolean records) {
    public static final StreamCodec<ByteBuf, MusicVolumes> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            MusicVolumes::master,
            ByteBufCodecs.BOOL,
            MusicVolumes::music,
            ByteBufCodecs.BOOL,
            MusicVolumes::records,
            MusicVolumes::new
    );
}
