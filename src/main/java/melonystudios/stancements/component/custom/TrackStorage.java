package melonystudios.stancements.component.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import melonystudios.stancements.Stancements;
import melonystudios.stancements.component.STDataComponents;
import melonystudios.stancements.misc.recording.Track;
import melonystudios.stancements.option.STCommonOptions;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record TrackStorage(List<Track> tracklist, int capacity, int page) implements TooltipComponent {
    public static final Codec<TrackStorage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Track.LIST_CODEC.fieldOf("tracklist").forGetter(TrackStorage::tracklist),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("capacity").forGetter(TrackStorage::capacity)
    ).apply(instance, (tracklist, capacity) -> new TrackStorage(tracklist, capacity, capacity > 0 && !tracklist.isEmpty() ? getPageCount(tracklist.size()) : 0)));
    public static final StreamCodec<ByteBuf, TrackStorage> STREAM_CODEC = StreamCodec.composite(
            Track.STREAM_CODEC.apply(ByteBufCodecs.list()),
            TrackStorage::tracklist,
            ByteBufCodecs.VAR_INT,
            TrackStorage::capacity,
            (tracklist, capacity) -> new TrackStorage(tracklist, capacity, capacity > 0 && !tracklist.isEmpty() ? getPageCount(tracklist.size()) : 0)
    );
    public static final TrackStorage DEFAULT_15 = new TrackStorage(List.of(), 15, 0);
    public static final TrackStorage DEFAULT_30 = new TrackStorage(List.of(), 30, 0);
    public static final int UNRESOLVED_TEXT_COLOR = 0xFDF4FE;
    public static final int RESOLVED_TEXT_COLOR = 0xF89BDD;

    public static ItemStack store(ItemStack stack, Track track) {
        TrackStorage storage = stack.get(STDataComponents.TRACK_STORAGE);
        if (storage == null) {
            stack.set(STDataComponents.TRACK_STORAGE, new TrackStorage(List.of(track), 15, 0));
        } else if (storage.tracklist().size() < storage.capacity()) {
            List<Track> tracklist = new ArrayList<>(storage.tracklist());
            tracklist.add(track);
            int page = getPageCount(storage) == storage.page() ? getPageCount(tracklist.size()) : storage.page();
            stack.set(STDataComponents.TRACK_STORAGE, new TrackStorage(List.copyOf(tracklist), storage.capacity(), page));
        }
        return stack;
    }

    public static boolean isPaginated(TrackStorage storage) {
        return storage != null && storage.capacity() > 0 && !storage.tracklist().isEmpty();
    }

    public static int getPageCount(TrackStorage storage) {
        return isPaginated(storage) ? getPageCount(storage.tracklist().size()) : 0;
    }

    public static int getPageCount(int tracks) {
        return Mth.ceil((float) tracks / STCommonOptions.TRACKS_PER_RECORDER_PAGE.get());
    }

    public static void turnPage(ItemStack stack, boolean backwards) {
        TrackStorage storage = stack.get(STDataComponents.TRACK_STORAGE);
        if (!isPaginated(storage)) return;

        int totalPages = getPageCount(storage);
        if (backwards) {
            stack.set(STDataComponents.TRACK_STORAGE, new TrackStorage(List.copyOf(storage.tracklist()), storage.capacity(),
                    storage.page() - 1 <= 0 ? totalPages : storage.page() - 1
            ));
        } else {
            stack.set(STDataComponents.TRACK_STORAGE, new TrackStorage(List.copyOf(storage.tracklist()), storage.capacity(),
                    storage.page() + 1 > totalPages ? 1 : storage.page() + 1
            ));
        }
    }

    public static boolean isFull(ItemStackTemplate storageStack) {
        TrackStorage storage = storageStack.getOrDefault(STDataComponents.TRACK_STORAGE, DEFAULT_15);
        return storage.tracklist().size() >= storage.capacity();
    }

    public boolean isFull() {
        return this.tracklist().size() >= this.capacity();
    }

    public List<MutableComponent> getLinesToDisplay(Level level, int maxLinesBeforeCollapsing) {
        Registry<JukeboxSong> jukeboxSongs = level.registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG);

        List<MutableComponent> lines = new ArrayList<>();
        int offset = Math.clamp(this.page() - 1, 0, Integer.MAX_VALUE) * maxLinesBeforeCollapsing;
        for (int i = offset; i < Math.min(offset + maxLinesBeforeCollapsing, this.tracklist().size()); i++) {
            lines.add(this.tracklist().get(i).displayName(jukeboxSongs));
        }

        return lines;
    }

    public int getLineCountForHeight(int maxLinesBeforeCollapsing) {
        int offset = Math.clamp(this.page() - 1, 0, Integer.MAX_VALUE) * maxLinesBeforeCollapsing;
        return Math.clamp(this.tracklist().size() - offset, 0, maxLinesBeforeCollapsing);
    }

    public Component getFullnessText() {
        return Component.translatable("tooltip.stancements.inventory_recorder.capacity", this.tracklist().size(), this.capacity());
    }

    public Identifier backgroundSprite() {
        String suffix = "";
        if (this.isFull()) {
            suffix = "_full";
        } else if (this.tracklist().size() >= Math.round(this.capacity() * 0.75)) {
            suffix = "_near_full";
        }
        return Stancements.stancements("container/inventory_recorder/storage_capacity_background" + suffix);
    }

    public Identifier fillSprite() {
        String suffix = this.isFull() ? "_full" : "";
        if (this.isFull()) {
            suffix = "_full";
        } else if (this.tracklist().size() >= Math.round(this.capacity() * 0.75)) {
            suffix = "_near_full";
        }
        return Stancements.stancements("container/inventory_recorder/storage_capacity_fill" + suffix);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.tracklist(), this.capacity());
    }
}
