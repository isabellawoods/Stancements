package melonystudios.stancements.client;

import com.mojang.logging.LogUtils;
import melonystudios.reutilities.client.api.ReClientAPI;
import melonystudios.stancements.Stancements;
import melonystudios.stancements.block.STBlockStateProperties;
import melonystudios.stancements.client.command.SendCurrentTrackToServerCommand;
import melonystudios.stancements.client.command.SendTrackToServerCommand;
import melonystudios.stancements.client.option.STClientOptions;
import melonystudios.stancements.command.ApplyDiscStyleCommand;
import melonystudios.stancements.command.ConvertDiscToJukeboxSongCommand;
import melonystudios.stancements.command.RunVinylModifiersCommand;
import melonystudios.stancements.command.UpdateRecordedDiscCommand;
import melonystudios.stancements.component.STDataComponents;
import melonystudios.stancements.component.custom.InventoryRecorder;
import melonystudios.stancements.item.STItems;
import melonystudios.stancements.tag.STItemTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.slf4j.Logger;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import static melonystudios.stancements.Stancements.MOD_ID;

@Mod(value = MOD_ID, dist = Dist.CLIENT)
public class STClient {
    /// A **queue** of all music discs blocking the [`MusicManager`][net.minecraft.client.sounds.MusicManager] from playing.
    public static final Queue<SoundInstance> DISCS_BLOCKING_MUSIC = new ConcurrentLinkedQueue<>();
    public static final Logger LOGGER = LogUtils.getLogger();

    public STClient(IEventBus eventBus, ModContainer container) {
        eventBus.addListener(this::clientSetup);

        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        container.registerConfig(ModConfig.Type.CLIENT, STClientOptions.SPEC, "melonystudios/" + MOD_ID + "-client.toml");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        // Item overrides
        ItemProperties.registerGeneric(Stancements.stancements("label"), (stack, level, livEntity, seed) -> {
            Float label = stack.get(STDataComponents.LABEL);
            return label == null ? 1 : label;
        });
        ItemProperties.registerGeneric(Stancements.stancements("state"), (stack, level, livEntity, seed) -> {
            InventoryRecorder recorder = stack.get(STDataComponents.INVENTORY_RECORDER);
            if (recorder == null) return 0;
            return InventoryRecorder.State.get(recorder.active(), recorder.track().isPresent()).id();
        });
        ItemProperties.registerGeneric(Stancements.stancements("storage_inserted"), (stack, level, livEntity, seed) -> {
            InventoryRecorder recorder = stack.get(STDataComponents.INVENTORY_RECORDER);
            return recorder != null && !recorder.item().isEmpty() && recorder.item().is(STItemTags.INSERTED_STORAGE_DISPLAYS) ? 1 : 0;
        });
        ItemProperties.register(STItems.CROP_POT.get(), Stancements.stancements("hopping"), (stack, level, livEntity, seed) -> {
            BlockItemStateProperties blockState = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
            Boolean hopping = blockState.get(STBlockStateProperties.HOPPING);
            return hopping != null && hopping ? 1 : 0;
        });
        ItemProperties.registerGeneric(Stancements.stancements("open"), (stack, level, livEntity, seed) -> {
            BlockItemStateProperties blockState = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
            Boolean open = blockState.get(BlockStateProperties.OPEN);
            return open != null && open ? 1 : 0;
        });

        // "/mstudios help" command registry
        ReClientAPI.registerStudiosCommand(MOD_ID, ConvertDiscToJukeboxSongCommand.IDENTIFIER);
        ReClientAPI.registerStudiosCommand(MOD_ID, UpdateRecordedDiscCommand.IDENTIFIER);
        ReClientAPI.registerStudiosCommand(MOD_ID, ApplyDiscStyleCommand.IDENTIFIER);
        ReClientAPI.registerStudiosCommand(MOD_ID, SendTrackToServerCommand.IDENTIFIER);
        ReClientAPI.registerStudiosCommand(MOD_ID, SendCurrentTrackToServerCommand.IDENTIFIER);
        ReClientAPI.registerStudiosCommand(MOD_ID, RunVinylModifiersCommand.IDENTIFIER);
    }

    /// @return Whether a music disc in the [`#stancements:cancels_ambient_music`][melonystudios.stancements.tag.STJukeboxSongTags#CANCELS_AMBIENT_MUSIC]
    /// jukebox song tag is currently playing.
    public static boolean isMusicDiscPlaying() {
        for (SoundInstance sound : DISCS_BLOCKING_MUSIC) {
            if (Minecraft.getInstance().getSoundManager().isActive(sound)) return true;
            DISCS_BLOCKING_MUSIC.remove(sound);
        }

        return !DISCS_BLOCKING_MUSIC.isEmpty();
    }
}
