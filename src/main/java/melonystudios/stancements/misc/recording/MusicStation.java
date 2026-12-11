package melonystudios.stancements.misc.recording;

import melonystudios.stancements.component.custom.InventoryRecorder;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;

import java.util.function.Consumer;
import java.util.stream.Stream;

// todo: docs for all methods below, and this class
public class MusicStation {
    @SuppressWarnings("unchecked")
    public static Stream<JukeboxPlayable> findJukeboxPlayable(ItemStack stack) {
        return (Stream<JukeboxPlayable>) stack.getComponents().stream()
                .filter(component -> component.value() instanceof JukeboxPlayable)
                .map(TypedDataComponent::value);
    }

    public static boolean hasJukeboxPlayable(ItemStack stack) {
        return stack.getComponents().stream().anyMatch(component -> component.value() instanceof JukeboxPlayable);
    }

    public static void findFirstInventoryRecorder(Player player, Track track, Consumer<Short> onFind, Runnable onFail) {
        for (int i = 0; i < player.getInventory().offhand.size(); i++) {
            if (InventoryRecorder.canRecord(player.getInventory().offhand.get(i), track)) {
                onFind.accept((short) (i + 150));
                return;
            }
        }

        for (int i = 0; i < player.getInventory().items.size(); i++) {
            if (InventoryRecorder.canRecord(player.getInventory().items.get(i), track)) {
                onFind.accept((short) i);
                return;
            }
        }

        for (int i = 0; i < player.getInventory().armor.size(); i++) {
            if (InventoryRecorder.canRecord(player.getInventory().armor.get(i), track)) {
                onFind.accept((short) (i + 100));
                break;
            }
        }
        onFail.run();
    }
}
