package melonystudios.stancements.data.registry;

import melonystudios.stancements.Stancements;
import melonystudios.stancements.block.STBlocks;
import melonystudios.stancements.block.custom.croppot.EmptyCropPotBlock;
import melonystudios.stancements.component.STDataComponents;
import melonystudios.stancements.item.STItems;
import melonystudios.stancements.misc.advancement.RecordSongTrigger;
import melonystudios.stancements.misc.recording.RecordingSource;
import melonystudios.stancements.misc.recording.Track;
import melonystudios.stancements.misc.recording.Tracks;
import net.minecraft.advancements.*;
import net.minecraft.advancements.criterion.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.function.Consumer;

public class Stadvancements implements AdvancementSubProvider { // stancements advancements
    @Override
    @SuppressWarnings("removal") // todo: figure out a way to make this not crash to replace deprecated .parent() call ~isa 08-11-25
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver) {
        Identifier sweetDreamsIdentifier = Identifier.withDefaultNamespace("adventure/sleep_in_bed");
        Identifier aSeedyPlaceIdentifier = Identifier.withDefaultNamespace("husbandry/plant_seed");
        var items = registries.lookupOrThrow(Registries.ITEM);
        var blocks = registries.lookupOrThrow(Registries.BLOCK);

        AdvancementHolder recordSong = Advancement.Builder.advancement()
                .parent(sweetDreamsIdentifier)
                .display(
                        STItems.MUSIC_RECORDER,
                        Component.translatable("advancements.stancements.record_song.title"),
                        Component.translatable("advancements.stancements.record_song.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion(
                        "record_song",
                        RecordSongTrigger.TriggerInstance.recordedAnySong(RecordingSource.MUSIC_RECORDER, false, List.of())
                )
                .save(saver, Stancements.stancements("adventure/record_song").toString());

        Advancement.Builder.advancement()
                .parent(recordSong)
                .display(
                        createCopyDiscIcon(),
                        Component.translatable("advancements.stancements.copy_disc.title"),
                        Component.translatable("advancements.stancements.copy_disc.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion(
                        "copy_disc_except_alpha",
                        RecordSongTrigger.TriggerInstance.recordedAnySong(RecordingSource.MUSIC_RECORDER, true, Tracks.C418_ALPHA.listOf())
                )
                .save(saver, Stancements.stancements("adventure/copy_disc").toString());

        Advancement.Builder.advancement()
                .parent(recordSong)
                .display(
                        createRecordAllSongsIcon(),
                        Component.translatable("advancements.stancements.record_all_songs.title"),
                        Component.translatable("advancements.stancements.record_all_songs.description"),
                        null,
                        AdvancementType.CHALLENGE,
                        true,
                        true,
                        false
                )
                .rewards(AdvancementRewards.Builder.experience(500))
                // Volume Alpha
                .addCriterion("recorded/minecraft", recordVanilla("music/game/minecraft"))
                .addCriterion("recorded/clark", recordVanilla("music/game/clark"))
                .addCriterion("recorded/sweden", recordVanilla("music/game/sweden"))
                .addCriterion("recorded/subwoofer_lullaby", recordVanilla("music/game/subwoofer_lullaby"))
                .addCriterion("recorded/living_mice", recordVanilla("music/game/living_mice"))
                .addCriterion("recorded/haggstrom", recordVanilla("music/game/haggstrom"))
                .addCriterion("recorded/danny", recordVanilla("music/game/danny"))
                .addCriterion("recorded/key", recordVanilla("music/game/key"))
                .addCriterion("recorded/oxygene", recordVanilla("music/game/oxygene"))
                .addCriterion("recorded/dry_hands", recordVanilla("music/game/dry_hands"))
                .addCriterion("recorded/wet_hands", recordVanilla("music/game/wet_hands"))
                .addCriterion("recorded/mice_on_venus", recordVanilla("music/game/mice_on_venus"))

                // Volume Beta (creative songs not included for obvious reasons)
                .addCriterion("recorded/concrete_halls", recordVanilla("music/game/nether/concrete_halls"))
                .addCriterion("recorded/dead_voxel", recordVanilla("music/game/nether/dead_voxel"))
                .addCriterion("recorded/warmth", recordVanilla("music/game/nether/warmth"))
                .addCriterion("recorded/ballad_of_the_cats", recordVanilla("music/game/nether/ballad_of_the_cats"))
                .addCriterion("recorded/boss", recordVanilla("music/game/end/boss"))
                .addCriterion("recorded/the_end", recordVanilla("music/game/end/the_end"))
                .addCriterion("recorded/alpha", recordVanilla(Tracks.C418_ALPHA.identifier().getPath(), Tracks.C418_ALPHA.resolved(), true))

                // Underwater Singles (1.13)
                .addCriterion("recorded/shuniji", recordVanilla("music/game/water/shuniji"))
                .addCriterion("recorded/dragon_fish", recordVanilla("music/game/water/dragon_fish"))
                .addCriterion("recorded/axolotl", recordVanilla("music/game/water/axolotl"))

                // Nether Update (1.16)
                .addCriterion("recorded/rubedo", recordVanilla("music/game/nether/nether_wastes/rubedo"))
                .addCriterion("recorded/chrysopoeia", recordVanilla("music/game/nether/crimson_forest/chrysopoeia"))
                .addCriterion("recorded/so_below", recordVanilla("music/game/nether/soulsand_valley/so_below"))

                // Caves & Cliffs (1.17 / 1.18)
                .addCriterion("recorded/stand_tall", recordVanilla("music/game/stand_tall"))
                .addCriterion("recorded/left_to_bloom", recordVanilla("music/game/left_to_bloom"))
                .addCriterion("recorded/ancestry", recordVanilla("music/game/ancestry"))
                .addCriterion("recorded/wending", recordVanilla("music/game/wending"))
                .addCriterion("recorded/infinite_amethyst", recordVanilla("music/game/infinite_amethyst"))
                .addCriterion("recorded/one_more_day", recordVanilla("music/game/one_more_day"))
                .addCriterion("recorded/floating_dream", recordVanilla("music/game/floating_dream"))
                .addCriterion("recorded/comforting_memories", recordVanilla("music/game/comforting_memories"))
                .addCriterion("recorded/an_ordinary_day", recordVanilla("music/game/an_ordinary_day"))

                // The Wild Update (1.19)
                .addCriterion("recorded/firebugs", recordVanilla("music/game/swamp/firebugs"))
                .addCriterion("recorded/aerie", recordVanilla("music/game/swamp/aerie"))
                .addCriterion("recorded/labyrinthine", recordVanilla("music/game/swamp/labyrinthine"))

                // Trails & Tales (1.20)
                .addCriterion("recorded/echo_in_the_wind", recordVanilla("music/game/echo_in_the_wind"))
                .addCriterion("recorded/a_familiar_room", recordVanilla("music/game/a_familiar_room"))
                .addCriterion("recorded/bromeliad", recordVanilla("music/game/bromeliad"))
                .addCriterion("recorded/crescent_dunes", recordVanilla("music/game/crescent_dunes"))

                // Tricky Trials (1.21)
                .addCriterion("recorded/featherfall", recordVanilla("music/game/featherfall"))
                .addCriterion("recorded/watcher", recordVanilla("music/game/watcher"))
                .addCriterion("recorded/puzzlebox", recordVanilla("music/game/puzzlebox"))
                .addCriterion("recorded/komorebi", recordVanilla("music/game/komorebi"))
                .addCriterion("recorded/pokopoko", recordVanilla("music/game/pokopoko"))
                .addCriterion("recorded/yakusoku", recordVanilla("music/game/yakusoku"))
                .addCriterion("recorded/deeper", recordVanilla("music/game/deeper"))
                .addCriterion("recorded/eld_unknown", recordVanilla("music/game/eld_unknown"))
                .addCriterion("recorded/endless", recordVanilla("music/game/endless"))

                // Chase the Skies (1.21.6)
                .addCriterion("recorded/lilypad", recordVanilla("music/game/lilypad"))
                .addCriterion("recorded/below_and_above", recordVanilla("music/game/below_and_above"))
                .addCriterion("recorded/os_piano", recordVanilla("music/game/os_piano"))
                .addCriterion("recorded/broken_clocks", recordVanilla("music/game/broken_clocks"))
                .addCriterion("recorded/fireflies", recordVanilla("music/game/fireflies"))
                .save(saver, Stancements.stancements("adventure/record_all_songs").toString());

        Advancement.Builder.advancement()
                .parent(recordSong)
                .display(
                        STItems.POCKET_RECORDER,
                        Component.translatable("advancements.stancements.record_song_with_pocket.title"),
                        Component.translatable("advancements.stancements.record_song_with_pocket.description"),
                        null,
                        AdvancementType.GOAL,
                        true,
                        true,
                        false
                )
                .addCriterion(
                        "record_using_inventory_recorder",
                        RecordSongTrigger.TriggerInstance.recordedAnySong(RecordingSource.INVENTORY_RECORDER, false, List.of())
                )
                .save(saver, Stancements.stancements("adventure/record_song_with_pocket").toString());

        AdvancementHolder plantInCropPot = Advancement.Builder.advancement()
                .parent(aSeedyPlaceIdentifier)
                .display(
                        STItems.cropPot(1, false),
                        Component.translatable("advancements.stancements.plant_in_crop_pot.title"),
                        Component.translatable("advancements.stancements.plant_in_crop_pot.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion(
                        "plant_crop",
                        ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                                LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(blocks, STBlocks.CROP_POT.get())),
                                ItemPredicate.Builder.item().of(items, Items.WHEAT_SEEDS, Items.CARROT, Items.POTATO, Items.BEETROOT_SEEDS, Items.NETHER_WART)
                        )
                )
                .save(saver, Stancements.stancements("husbandry/plant_in_crop_pot").toString());

        Advancement.Builder.advancement()
                .parent(plantInCropPot)
                .display(
                        STItems.cropPot(1, true),
                        Component.translatable("advancements.stancements.plant_in_hopping_pot.title"),
                        Component.translatable("advancements.stancements.plant_in_hopping_pot.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion(
                        "plant_crop",
                        ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                                LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block()
                                        .of(blocks, STBlocks.CROP_POT.get())
                                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(EmptyCropPotBlock.HOPPING, true))
                                ),
                                ItemPredicate.Builder.item().of(items, Items.WHEAT_SEEDS, Items.CARROT, Items.POTATO, Items.BEETROOT_SEEDS, Items.NETHER_WART)
                        )
                )
                .save(saver, Stancements.stancements("husbandry/plant_in_hopping_pot").toString());
    }

    private static ItemStackTemplate createRecordAllSongsIcon() {
        return new ItemStackTemplate(
                STItems.RECORDED_DISC,
                DataComponentPatch.builder()
                .set(DataComponents.DYED_COLOR, new DyedItemColor(0xAA00AA))
                .set(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.DYED_COLOR, true))
                .set(STDataComponents.LABEL.get(), 7F)
                .build()
        );
    }

    private static ItemStackTemplate createCopyDiscIcon() {
        return new ItemStackTemplate(
                STItems.RECORDED_DISC,
                DataComponentPatch.builder()
                        .set(DataComponents.DYED_COLOR, new DyedItemColor(0xFFDD99))
                        .set(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.DYED_COLOR, true))
                        .set(STDataComponents.LABEL.get(), 10F)
                        .build()
        );
    }

    private static Criterion<?> recordVanilla(String id) {
        return recordVanilla(id, false, false);
    }

    private static Criterion<?> recordVanilla(String id, boolean resolved, boolean copying) {
        return RecordSongTrigger.TriggerInstance.recordedSong(new Track(Identifier.withDefaultNamespace(id), resolved), copying);
    }
}
