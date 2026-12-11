package melonystudios.stancements.misc;

import melonystudios.reutilities.api.picker.ColorPicker;
import melonystudios.reutilities.util.ReRegistries;
import melonystudios.stancements.Stancements;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;

import java.util.List;

public class STColorPickers {
    public static final ResourceKey<ColorPicker> RECORDED_DISC = register("recorded_disc");

    public static void bootstrap(BootstrapContext<ColorPicker> context) {
        context.register(RECORDED_DISC, ColorPicker.picker(Stancements.stancements("color_picker/recorded_disc"))
                // more biased towards lighter colors since darker colors look quite dull on the already-gray discs ~isa 03-12-26
                .withInitial(0xFFFFFF).withInitial(0xFFFFFF).withInitial(0x202020)
                .pickAndMix(UniformInt.of(1, 3))
                .withTargets(List.of(0xF8F8F8, 0xB1ACA3, 0x6C7B83, 0x8F5B35, 0xD2382E, 0xFF8118, 0xFFDA39, 0x7BC618, 0x4A6313, 0x129E9D, 0x62C4EF, 0x3A4DA5, 0x942ACA, 0xCC49B9, 0xF8A6BD,
                        0xFDE4AB, 0xB3C583))
                .build()
        );
    }

    private static ResourceKey<ColorPicker> register(String name) {
        return ResourceKey.create(ReRegistries.COLOR_PICKER, Stancements.stancements(name));
    }
}
