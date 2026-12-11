package melonystudios.stancements.client;

import melonystudios.stancements.client.event.custom.CurrentClientTrackEvent;
import melonystudios.stancements.client.option.STClientOptions;
import melonystudios.stancements.compat.infmusic.MusicDelayRemoverCompat;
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
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public class ClientMusicStation extends MusicStation {
    public static @Nullable SoundInstance nowPlayingInstance() {
        SoundInstance musicInstance = ((CurrentMusicAccessor) Minecraft.getInstance().getMusicManager()).stancements$getCurrentMusic();
        // Infinite Music is a fabric mod, so i can't just throw an event listener in its main class ~isa 04-12-26
        try {
            if (ModList.get().isLoaded("infinite_music")) {
                musicInstance = MusicDelayRemoverCompat.get();
            }
        } catch (Exception ignored) {}
        CurrentClientTrackEvent event = new CurrentClientTrackEvent(musicInstance);
        NeoForge.EVENT_BUS.post(event);
        return event.musicInstance();
    }

    public static @Nullable Track nowPlaying() {
        return nowPlaying(nowPlayingInstance());
    }

    public static @Nullable Track nowPlaying(@Nullable SoundInstance nowPlaying) {
        // noinspection ConstantValue
        return nowPlaying != null && nowPlaying.getSound() != null ? new Track(nowPlaying.getSound().getLocation(), false) : null;
    }

    public static boolean canRecord(@Nullable SoundInstance musicInstance) {
        Options options = Minecraft.getInstance().options;
        // noinspection ConstantValue
        return musicInstance != null && musicInstance.getSound() != null && options.getSoundSourceVolume(SoundSource.MASTER) != 0.0 &&
                options.getSoundSourceVolume(SoundSource.MUSIC) != 0.0;
    }

    public static boolean canInventoryRecorderRecord(@Nullable SoundInstance musicInstance) {
        Screen screen = Minecraft.getInstance().screen;
        // intentionally blocks the credits screen music ("C418 - Alpha") from being recorded
        boolean currentScreenProhibits = (screen != null && STClientOptions.SCREEN_MUSIC_BLACKLIST.get().contains(screen.getClass().getName())) || Minecraft.getInstance().isPaused();

        return canRecord(musicInstance) && !currentScreenProhibits;
    }

    public static void handleInventoryRecorderTrack(Player player, boolean showRecordingText) {
        SoundInstance musicInstance = nowPlayingInstance();
        if (player != null && canInventoryRecorderRecord(musicInstance)) {
            Track track = nowPlaying(musicInstance);
            findFirstInventoryRecorder(player, track, slotIndex -> PacketDistributor.sendToServer(new SendClientTrack(track, slotIndex, showRecordingText)), () -> {});
        }
    }
}
