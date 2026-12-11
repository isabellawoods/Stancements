package melonystudios.stancements.client.network;

import melonystudios.stancements.Stancements;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/// ### This is a payload directed towards the *client*.
/// Asks the client to start the music recording process, as it requires the [currently playing song in `ClientMusicStation`][melonystudios.stancements.client.ClientMusicStation].
/// @param position *(optional)* The in-world position of the recorder, assuming it is in the same dimension.
/// @param recordableItem The item stack where the track will be written to.<br>If [#position()] is present, this represents any item with the [`recordable_transform`][melonystudios.stancements.component.STDataComponents#RECORDABLE_TRANSFORM] component, like a vinyl disc.<br>If it's not present, this represents an item with the [`inventory_recorder`][melonystudios.stancements.component.STDataComponents#INVENTORY_RECORDER] component, like a pocket recorder.
public record RequestRecordingAttempt(Optional<BlockPos> position, ItemStack recordableItem) implements CustomPacketPayload {
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestRecordingAttempt> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC),
            RequestRecordingAttempt::position,
            ItemStack.OPTIONAL_STREAM_CODEC,
            RequestRecordingAttempt::recordableItem,
            RequestRecordingAttempt::new
    );
    public static final Type<RequestRecordingAttempt> TYPE = new Type<>(Stancements.stancements("request_recording_attempt"));

    @Override
    @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
