package melonystudios.stancements.event;

import melonystudios.reutilities.event.custom.AddComponentTooltipsEvent;
import melonystudios.stancements.Stancements;
import melonystudios.stancements.block.STBlocks;
import melonystudios.stancements.blockentity.STBlockEntities;
import melonystudios.stancements.client.network.ClientPayloadHandler;
import melonystudios.stancements.client.network.RequestRecordingAttempt;
import melonystudios.stancements.command.ApplyDiscStyleCommand;
import melonystudios.stancements.command.ConvertDiscToJukeboxSongCommand;
import melonystudios.stancements.command.RunVinylModifiersCommand;
import melonystudios.stancements.command.UpdateRecordedDiscCommand;
import melonystudios.stancements.component.STDataComponents;
import melonystudios.stancements.data.loot.STLootModifierProvider;
import melonystudios.stancements.data.loot.STLootTableProvider;
import melonystudios.stancements.data.model.STBlockStateProvider;
import melonystudios.stancements.data.model.STItemModelProvider;
import melonystudios.stancements.data.registry.STDataMapProvider;
import melonystudios.stancements.data.registry.STDataPackRegistriesProvider;
import melonystudios.stancements.data.registry.STRecipeProvider;
import melonystudios.stancements.data.registry.Stadvancements;
import melonystudios.stancements.data.tag.STBlockTagsProvider;
import melonystudios.stancements.data.tag.STItemTagsProvider;
import melonystudios.stancements.data.tag.STJukeboxSongTagsProvider;
import melonystudios.stancements.data.tag.STVinylModifierTagsProvider;
import melonystudios.stancements.misc.STRegistries;
import melonystudios.stancements.misc.album.Album;
import melonystudios.stancements.misc.attachment.STAttachmentTypes;
import melonystudios.stancements.misc.attachment.STCapabilities;
import melonystudios.stancements.misc.discstyle.RecordedDiscStyle;
import melonystudios.stancements.misc.modifier.VinylModifier;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.RegisterCauldronFluidContentEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Stancements.MOD_ID)
public class STEvents {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        event.createDatapackRegistryObjects(STDataPackRegistriesProvider.BUILDER);
        DataGenerator generator = event.getGenerator();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();
        PackOutput output = generator.getPackOutput();

        if (event.includeClient()) {
            // Models
            generator.addProvider(true, new STBlockStateProvider(output, fileHelper));
            generator.addProvider(true, new STItemModelProvider(output, fileHelper));
        }

        if (event.includeServer()) {
            // Miscellaneous
            generator.addProvider(true, new STDataPackRegistriesProvider(output, registries));
            generator.addProvider(true, new AdvancementProvider(output, registries, fileHelper, List.of(new Stadvancements())));
            generator.addProvider(true, new STRecipeProvider(output, registries));
            generator.addProvider(true, new STLootTableProvider(output, registries));
            generator.addProvider(true, new STLootModifierProvider(output, registries));
            generator.addProvider(true, new STDataMapProvider(output, registries));

            // Tags
            STBlockTagsProvider blockTags = new STBlockTagsProvider(output, registries, fileHelper);
            generator.addProvider(true, blockTags);
            generator.addProvider(true, new STItemTagsProvider(output, registries, blockTags.contentsGetter(), fileHelper));
            generator.addProvider(true, new STJukeboxSongTagsProvider(output, registries, fileHelper));
            generator.addProvider(true, new STVinylModifierTagsProvider(output, registries, fileHelper));
        }
    }

    @SubscribeEvent
    public static void addComponentTooltips(AddComponentTooltipsEvent event) {
        event.addComponent(1, STDataComponents.INVENTORY_RECORDER.get());
        event.addComponent(2, STDataComponents.MINECART_TAG_COLOR.get());
    }

    @SubscribeEvent
    public static void registerBuiltInDataPacks(AddPackFindersEvent event) {
        event.addPackFinders(
                Stancements.stancements("datapacks/" + Stancements.RMS_ID),
                PackType.SERVER_DATA,
                Component.translatable(Util.makeDescriptionId("pack", Stancements.stancements(Stancements.RMS_ID)), Component.translatable("pack.stancements.prefix").withColor(Stancements.ACCENT_COLOR)),
                PackSource.BUILT_IN,
                false,
                Pack.Position.TOP
        );
    }

    @SubscribeEvent
    public static void addBuiltInRegistries(NewRegistryEvent event) {
        event.register(STRegistries.VINYL_MODIFIER_COMPONENT_TYPE);
    }

    @SubscribeEvent
    public static void addDataDrivenRegistries(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(STRegistries.RECORDED_DISC_STYLE, RecordedDiscStyle.CODEC, RecordedDiscStyle.CODEC);
        event.dataPackRegistry(STRegistries.VINYL_MODIFIER, VinylModifier.DIRECT_CODEC, VinylModifier.DIRECT_CODEC);
        event.dataPackRegistry(STRegistries.ALBUM, Album.DIRECT_CODEC, Album.DIRECT_CODEC);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        Album.clearListingMappings("as the server is closing");
    }

    @SubscribeEvent
    public static void onResourceReload(AddReloadListenerEvent event) {
        Album.clearListingMappings("due to a resource manager reload");
    }

    @SubscribeEvent
    public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(Stancements.NETWORK_VERSION);
        registrar.playToClient(RequestRecordingAttempt.TYPE, RequestRecordingAttempt.STREAM_CODEC, (receival, context) -> context.enqueueWork(
                () -> ClientPayloadHandler.requestRecordingAttempt(receival, context)
        ).exceptionally(throwable -> {
            Stancements.LOGGER.error("Exception while sending {}'s music data to the server", context.player().getDisplayName().getString(), throwable);
            return null;
        }));
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        UpdateRecordedDiscCommand.register(event.getDispatcher());
        ConvertDiscToJukeboxSongCommand.register(event.getDispatcher());
        ApplyDiscStyleCommand.register(event.getDispatcher(), event.getBuildContext());
        RunVinylModifiersCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void registerCauldrons(RegisterCauldronFluidContentEvent event) {
        event.register(STBlocks.MILK_CAULDRON.get(), NeoForgeMod.MILK.get(), FluidType.BUCKET_VOLUME, BlockStateProperties.LEVEL_CAULDRON);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (type.getBaseClass().isAssignableFrom(AbstractMinecart.class)) {
                event.registerEntity(STCapabilities.MINECART_TAGS, type, (entity, data) -> entity.getData(STAttachmentTypes.MINECART_TAGS.get()));
            }
        }

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STBlockEntities.MUSIC_RECORDER.get(),
                (recorder, side) -> new InvWrapper(recorder));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STBlockEntities.ALBUM.get(),
                (album, side) -> new InvWrapper(album));
    }
}
