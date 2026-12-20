package melonystudios.stancements.client;

import melonystudios.stancements.client.event.custom.CurrentClientTrackEvent;
import melonystudios.stancements.client.option.STClientOptions;
import melonystudios.stancements.misc.recording.MusicStation;
import melonystudios.stancements.misc.recording.Track;
import melonystudios.stancements.mixin.recorder.CurrentMusicAccessor;
import melonystudios.stancements.network.SendClientTrack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

/// A client-side utility class for handling the music-related parts of *Stancements*.
/// @see MusicStation
public class ClientMusicStation extends MusicStation {
    /// Returns the currently playing music track as a [SoundInstance], if available.
    ///
    /// This will first get the music from the vanilla [MusicManager][net.minecraft.client.sounds.MusicManager], and will then call the ["Current Client Track" event][CurrentClientTrackEvent].
    public static @Nullable SoundInstance nowPlayingInstance() {
        SoundInstance musicInstance = ((CurrentMusicAccessor) Minecraft.getInstance().getMusicManager()).stancements$getCurrentMusic();
        CurrentClientTrackEvent event = new CurrentClientTrackEvent(musicInstance);
        NeoForge.EVENT_BUS.post(event);
        return event.musicInstance();
    }

    /// Returns this currently playing music track as a [track][Track], if available.
    public static @Nullable Track nowPlaying() {
        return nowPlaying(nowPlayingInstance());
    }

    /// Returns this currently playing music track as a [track][Track], if available.
    /// @param nowPlaying *(optional)* The [SoundInstance] to source the track.
    public static @Nullable Track nowPlaying(@Nullable SoundInstance nowPlaying) {
        return nowPlaying != null && nowPlaying.getSound() != null ? new Track(nowPlaying.getSound().getLocation(), false) : null;
    }

    /// Whether the given [SoundInstance] can be recorded. This is true if the **"Master Volume"** and **"Music"** sound sliders are above `0%`.
    /// @param musicInstance *(optional)* The `SoundInstance` to check.
    public static boolean canRecord(@Nullable SoundInstance musicInstance) {
        Options options = Minecraft.getInstance().options;
        return musicInstance != null && musicInstance.getSound() != null && options.getSoundSourceVolume(SoundSource.MASTER) != 0.0 &&
                options.getSoundSourceVolume(SoundSource.MUSIC) != 0.0;
    }

    /// Whether the given [SoundInstance] can be recorded by an inventory recorder. This is true if:
    /// 1. [#canRecord(SoundInstance)] is true, and;
    /// 2. The currently open screen isn't included in the [**Screen Music Blacklist**][STClientOptions#SCREEN_MUSIC_BLACKLIST] (has the credits screen by default).
    /// @param musicInstance *(optional)* The `SoundInstance` to check.
    public static boolean canInventoryRecorderRecord(@Nullable SoundInstance musicInstance) {
        Screen screen = Minecraft.getInstance().screen;
        // intentionally blocks the credits screen music ("C418 - Alpha") from being recorded
        boolean currentScreenProhibits = (screen != null && STClientOptions.SCREEN_MUSIC_BLACKLIST.get().contains(screen.getClass().getName())) || Minecraft.getInstance().isPaused();

        return canRecord(musicInstance) && !currentScreenProhibits;
    }

    /// Finds a valid inventory recorder in the player's inventory and tells the server to record the [currently playing track][#nowPlaying()] on it.
    /// @param player The player whose inventory will be checked.
    /// @param showRecordingText Whether to show the "Recording "\<song>", by \<authors>..." text on the player's action bar when the recorder starts the recording.
    public static void handleInventoryRecorderTrack(Player player, boolean showRecordingText) {
        SoundInstance musicInstance = nowPlayingInstance();
        if (player != null && canInventoryRecorderRecord(musicInstance)) {
            Track track = nowPlaying(musicInstance);
            findFirstInventoryRecorder(player, track, slotIndex -> ClientPacketDistributor.sendToServer(new SendClientTrack(track, slotIndex, showRecordingText)), () -> {});
        }
    }
}
