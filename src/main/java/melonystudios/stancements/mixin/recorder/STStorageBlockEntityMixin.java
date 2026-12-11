package melonystudios.stancements.mixin.recorder;

import melonystudios.stancements.blockentity.BlockBasedMusicSource;
import melonystudios.stancements.misc.recording.Track;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.JukeboxUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.JukeboxUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Optional;

@Pseudo
@Mixin(StorageBlockEntity.class)
public abstract class STStorageBlockEntityMixin extends BlockEntity implements BlockBasedMusicSource {
    @Shadow
    public abstract StorageWrapper getStorageWrapper();

    public STStorageBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public @Nullable Track track() {
        if (this.getLevel() == null) return null;
        return BlockBasedMusicSource.sourceTrackFromItem(this.musicDisc());
    }

    @Override
    public int recordingDuration() {
        var upgrade = this.getJukeboxUpgrade();
        if (upgrade.isPresent() && this.getLevel() != null) {
            return (int) (upgrade.get().getDiscFinishTime() - this.getLevel().getGameTime());
        }
        return DEFAULT_TICKS_UNTIL_FINISHED;
    }

    @Override
    @NotNull
    public ItemStack musicDisc() {
        if (this.getJukeboxUpgrade().isPresent()) {
            return this.getJukeboxUpgrade().get().getDisc();
        }
        return ItemStack.EMPTY;
    }

    @Unique
    private Optional<JukeboxUpgradeWrapper> getJukeboxUpgrade() {
        return this.getStorageWrapper().getUpgradeHandler().getTypeWrappers(JukeboxUpgradeItem.TYPE).stream()
                .filter(JukeboxUpgradeWrapper::isPlaying).findFirst();
    }
}
