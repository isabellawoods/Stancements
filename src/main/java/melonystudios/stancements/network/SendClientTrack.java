package melonystudios.stancements.network;

import io.netty.buffer.ByteBuf;
import melonystudios.stancements.Stancements;
import melonystudios.stancements.misc.recording.Track;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/// ### This is a payload directed towards the *server*.
/// Sends a client's [music track][melonystudios.stancements.client.ClientMusicStation#nowPlaying()] to the server to be recorder by an [inventory recorder][melonystudios.stancements.component.custom.InventoryRecorder].
/// @param clientTrack A music [track][Track].
/// @param slotIndex Which slot the recorder has been found in (according to the client's `Inventory` at least).
/// @param showRecordingText Whether the recorder should display a "Recording: "\<song>", by \<artist>" text when it receives the music track.
public record SendClientTrack(Track clientTrack, short slotIndex, boolean showRecordingText) implements CustomPacketPayload {
    public static final StreamCodec<ByteBuf, SendClientTrack> STREAM_CODEC = StreamCodec.composite(
            Track.STREAM_CODEC,
            SendClientTrack::clientTrack,
            ByteBufCodecs.SHORT,
            SendClientTrack::slotIndex,
            ByteBufCodecs.BOOL,
            SendClientTrack::showRecordingText,
            SendClientTrack::new
    );
    public static final CustomPacketPayload.Type<SendClientTrack> TYPE = new Type<>(Stancements.stancements("send_client_track"));

    public ItemStack inventoryRecorderByIndex(Inventory inventory) {
        short index = this.slotIndex();

        if (index >= 0 && index < inventory.items.size()) {
            return inventory.items.get(index);
        } else if (index >= 100 && index < inventory.armor.size() + 100) {
            return inventory.armor.get(index - 100);
        } else if (index >= 150 && index < inventory.offhand.size() + 150) {
            return inventory.offhand.get(index - 150);
        }
        return ItemStack.EMPTY;
    }

    @Override
    @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
