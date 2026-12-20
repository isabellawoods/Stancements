package melonystudios.stancements.misc.recording;

import com.google.common.collect.ImmutableMap;
import melonystudios.stancements.component.custom.InventoryRecorder;
import melonystudios.stancements.component.custom.JukeboxSongWrapper;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

/// A (mostly server-side) utility class for handling the music-related parts of *Stancements*.
/// @see melonystudios.stancements.client.ClientMusicStation ClientMusicStation
public class MusicStation {
    /// A map of slot indexes for the vanilla equipment slots.
    public static final Map<EquipmentSlot, Short> EQUIPMENT_SLOT_INDEXES = new ImmutableMap.Builder<EquipmentSlot, Short>()
            .put(EquipmentSlot.MAINHAND, (short) 98).put(EquipmentSlot.OFFHAND, (short) 99)
            .put(EquipmentSlot.HEAD, (short) (100 + EquipmentSlot.HEAD.getIndex()))
            .put(EquipmentSlot.CHEST, (short) (100 + EquipmentSlot.CHEST.getIndex()))
            .put(EquipmentSlot.LEGS, (short) (100 + EquipmentSlot.LEGS.getIndex()))
            .put(EquipmentSlot.FEET, (short) (100 + EquipmentSlot.FEET.getIndex()))
            .put(EquipmentSlot.BODY, (short) 105)
            .put(EquipmentSlot.SADDLE, (short) 106)
            .build();

    /// Creates a [stream][Stream] of all data components that are store music information of some kind (those that implement [JukeboxSongWrapper]).
    /// @param holder A *data component holder*, usually an [item stack][ItemStack], to source the components.
    /// @return A stream of the component's jukebox song (if available), wrapped by a `JukeboxSongWrapper`
    @SuppressWarnings("unchecked")
    public static Stream<JukeboxSongWrapper> findJukeboxPlayable(DataComponentHolder holder) {
        return (Stream<JukeboxSongWrapper>) holder.getComponents().stream()
                .filter(component -> component.value() instanceof JukeboxSongWrapper)
                .map(TypedDataComponent::value);
    }

    /// Creates a [stream][Stream] of all data components that are store music information of some kind (those that implement [JukeboxSongWrapper]).
    /// @param holder A *data component holder*, usually an [item stack][ItemStack], to source the components.
    /// @return A stream of the available components wrapped as a [TypedDataComponent].
    public static Stream<TypedDataComponent<?>> findJukeboxPlayableType(DataComponentHolder holder) {
        return holder.getComponents().stream().filter(component -> component.value() instanceof JukeboxSongWrapper);
    }

    /// Whether this *data component holder*, usually an [item stack][ItemStack], has a data component that stores music information of some kind (those that implement [JukeboxSongWrapper]).
    /// @param holder The component holder.
    public static boolean hasJukeboxPlayable(DataComponentHolder holder) {
        return holder.getComponents().stream().anyMatch(component -> component.value() instanceof JukeboxSongWrapper);
    }

    /// Finds the first item in the player's inventory with the [`inventory_recorder`][melonystudios.stancements.component.STDataComponents#INVENTORY_RECORDER] component that can record the given track.
    ///
    /// An inventory recorder is valid if it's **in the "Idle" state**, and **has not recorded the provided track**.
    ///
    /// The inventory is searched in the following order:
    /// 1. The player's offhand;
    /// 2. The player's regular inventory;
    /// 3. The player's armor slots.
    ///
    /// Items inside containers (bundles, shulker boxes, backpacks) or accessory slots (*Curios*, *Accessories*, *Trinkets*) are not checked.
    /// @param player The player whose inventory will be checked.
    /// @param track The [track][Track] to be recorded.
    /// @param onFind A [Consumer] to run when a valid inventory recorder is found. The `short` parameter is the [slot index that the item is in][net.minecraft.world.inventory.SlotRanges#SLOTS].
    ///  @param onFail A [Runnable] callback for when no valid items are found. Currently, this is only used by the `/mstudios develop/send_track_to_server` commands.
    public static void findFirstInventoryRecorder(Player player, Track track, Consumer<Short> onFind, Runnable onFail) {
        if (InventoryRecorder.canRecord(player.getOffhandItem(), track)) {
            onFind.accept((short) 150);
            return;
        }

        for (int i = 0; i < player.getInventory().getNonEquipmentItems().size(); i++) {
            if (InventoryRecorder.canRecord(player.getInventory().getNonEquipmentItems().get(i), track)) {
                onFind.accept((short) i);
                return;
            }
        }

        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            if (InventoryRecorder.canRecord(player.getItemBySlot(slot), track)) {
                onFind.accept(EQUIPMENT_SLOT_INDEXES.get(slot));
                break;
            }
        }
        onFail.run();
    }
}
