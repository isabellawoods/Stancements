package melonystudios.stancements.data.registry;

import melonystudios.stancements.Stancements;
import melonystudios.stancements.item.STItems;
import melonystudios.stancements.tag.STItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class STDataMapProvider extends DataMapProvider {
    public STDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
        super(packOutput, registries);
    }

    @Override
    @NonNull
    public String getName() {
        return Stancements.generatorName("Data Maps");
    }

    @Override
    protected void gather(HolderLookup.Provider registries) {
        // NeoForge data maps
        this.builder(NeoForgeDataMaps.FURNACE_FUELS)
                .add(STItemTags.SUPPORT_SHELVES, new FurnaceFuel(300), false)
                .add(STItemTags.CRAFTING_TABLE_CLOTHS, new FurnaceFuel(67), false)
                .add(STItems.MUSIC_RECORDER.getKey(), new FurnaceFuel(300), false);
    }
}
