package melonystudios.stancements.misc.loot;

import melonystudios.stancements.Stancements;
import melonystudios.stancements.misc.loot.function.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class STLootFunctions {
    public static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, Stancements.MOD_ID);

    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<SetRandomLabelFunction>> SET_RANDOM_LABEL = FUNCTIONS.register("set_random_label",
            () -> new LootItemFunctionType<>(SetRandomLabelFunction.CODEC));
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<StyleRecordableDiscFunction>> STYLE_RECORDABLE_DISC = FUNCTIONS.register("style_recordable_disc/dye_color",
            () -> new LootItemFunctionType<>(StyleRecordableDiscFunction.CODEC));
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<StyleRecordableDiscPickerFunction>> STYLE_RECORDABLE_DISC_PICKER = FUNCTIONS.register("style_recordable_disc/color_picker",
            () -> new LootItemFunctionType<>(StyleRecordableDiscPickerFunction.CODEC));
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<TransformRecordableFunction>> TRANSFORM_RECORDABLE = FUNCTIONS.register("transform_recordable",
            () -> new LootItemFunctionType<>(TransformRecordableFunction.CODEC));
}
