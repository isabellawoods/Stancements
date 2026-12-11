package melonystudios.stancements.client.event.custom;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.Nullable;

// todo: docs
public class CurrentClientTrackEvent extends Event implements ICancellableEvent {
    @Nullable
    private SoundInstance musicInstance;

    public CurrentClientTrackEvent(@Nullable SoundInstance musicInstance) {
        this.musicInstance = musicInstance;
    }

    @Nullable
    public SoundInstance musicInstance() {
        return this.musicInstance;
    }

    public void setMusicInstance(@Nullable SoundInstance musicInstance) {
        this.musicInstance = musicInstance;
    }
}
