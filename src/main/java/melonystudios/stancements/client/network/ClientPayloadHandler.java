package melonystudios.stancements.client.network;

import melonystudios.stancements.client.ClientMusicStation;
import melonystudios.stancements.misc.recording.MusicVolumes;
import melonystudios.stancements.network.StartRecordingAttempt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

/// Handles all clientbound payloads registered by *Stancements*.
/// @see RequestRecordingAttempt
public class ClientPayloadHandler {
    /// Tells the server to start a recording. It passes through the client to get the song playing (or not) for it.
    /// @param request The [RequestRecordingAttempt] payload, containing the position of the music recorder (if present) and inserted disc or inventory recorder.
    /// @param context The payload context.
    public static void requestRecordingAttempt(RequestRecordingAttempt request, IPayloadContext context) {
        if (request.position().isPresent()) {
            Options options = Minecraft.getInstance().options;
            MusicVolumes volumes = new MusicVolumes(
                    options.getSoundSourceVolume(SoundSource.MASTER) != 0.0,
                    options.getSoundSourceVolume(SoundSource.MUSIC) != 0.0,
                    options.getSoundSourceVolume(SoundSource.RECORDS) != 0.0
            );

            context.reply(new StartRecordingAttempt(request.position().get(), request.recordableItem(), Optional.ofNullable(ClientMusicStation.nowPlaying()), volumes));
        } else {
            ClientMusicStation.handleInventoryRecorderTrack(context.player(), true);
        }
    }
}
