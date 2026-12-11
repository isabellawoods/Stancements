package melonystudios.stancements.misc.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import melonystudios.reutilities.registry.loot.function.SetRandomDyesFunction;
import melonystudios.stancements.blockentity.custom.MusicRecorderBlockEntity;
import melonystudios.stancements.component.STDataComponents;
import melonystudios.stancements.item.custom.RecordedDiscItem;
import melonystudios.stancements.misc.STRegistries;
import melonystudios.stancements.misc.discstyle.RecordedDiscStyle;
import melonystudios.stancements.misc.loot.STLootFunctions;
import melonystudios.stancements.misc.loot.ModificationContextAware;
import melonystudios.stancements.misc.modifier.ModificationContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StyleRecordableDiscFunction extends LootItemConditionalFunction implements ModificationContextAware {
    public static final MapCodec<StyleRecordableDiscFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).and(instance.group(
            SetRandomDyesFunction.CODEC.fieldOf("fallback_dyes_setter").forGetter(function -> function.dyesSetter),
            SetRandomLabelFunction.CODEC.fieldOf("fallback_label_setter").forGetter(function -> function.labelSetter)
    )).apply(instance, StyleRecordableDiscFunction::new));
    private final SetRandomDyesFunction dyesSetter;
    private final SetRandomLabelFunction labelSetter;
    private @Nullable ModificationContext context;

    public StyleRecordableDiscFunction(List<LootItemCondition> conditions, SetRandomDyesFunction dyesSetter, SetRandomLabelFunction labelSetter) {
        super(conditions);
        this.dyesSetter = dyesSetter;
        this.labelSetter = labelSetter;
    }

    @Override
    @NotNull
    protected ItemStack run(ItemStack stack, LootContext context) {
        ItemStack copyStack = stack.copy();
        ResourceLocation stylesID;
        if (this.context != null && this.context.track() != null) {
            stylesID = this.context.track().jukeboxSongID();
        } else if (context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof MusicRecorderBlockEntity recorder && recorder.track() != null) {
            stylesID = recorder.track().jukeboxSongID();
        } else {
            return copyStack;
        }

        var discStyles = context.getLevel().registryAccess().registryOrThrow(STRegistries.RECORDED_DISC_STYLE);
        RecordedDiscStyle copyStyle = discStyles.get(stylesID);

        // color
        if (copyStyle != null && copyStyle.color().isPresent()) {
            copyStack.set(DataComponents.DYED_COLOR, new DyedItemColor(copyStyle.color().get(), false));
        } else {
            copyStack = this.dyesSetter.run(copyStack, context);
        }

        // label
        if (copyStyle != null && copyStyle.label() >= RecordedDiscItem.DISC_LABEL_MIN) {
            copyStack.set(STDataComponents.LABEL, copyStyle.label());
        } else {
            copyStack = this.labelSetter.run(copyStack, context);
        }

        // rarity
        if (copyStyle != null) {
            copyStack.set(DataComponents.RARITY, copyStyle.rarity());
        }

        return copyStack;
    }

    public static LootItemConditionalFunction.Builder<?> style(SetRandomDyesFunction dyesSetter, SetRandomLabelFunction labelSetter) {
        return simpleBuilder(conditions -> new StyleRecordableDiscFunction(conditions, dyesSetter, labelSetter));
    }

    @Override
    public void withContext(ModificationContext context) {
        this.context = context;
    }

    @Override
    @NotNull
    public LootItemFunctionType<? extends LootItemConditionalFunction> getType() {
        return STLootFunctions.STYLE_RECORDABLE_DISC.get();
    }
}
