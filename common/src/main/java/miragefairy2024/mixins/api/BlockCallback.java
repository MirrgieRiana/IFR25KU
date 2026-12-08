package miragefairy2024.mixins.api;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
/* MIGRATION2612_0 +++++ ADD START +++++ //
import net.minecraft.world.item.ItemInstance;
// MIGRATION2612_0 +++++ ADD END +++++ */
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BlockCallback {
    public final static Event<AfterBreak> AFTER_BREAK = EventFactory.createArrayBacked(AfterBreak.class, callbacks -> (level, player, pos, state, blockEntity, tool) -> {
        for (AfterBreak callback : callbacks) {
            callback.afterBreak(level, player, pos, state, blockEntity, tool);
        }
    });

    public final static Event<GetDropsByEntity> GET_DROPS_BY_ENTITY = EventFactory.createArrayBacked(GetDropsByEntity.class, callbacks -> (state, level, pos, blockEntity, entity, tool, drops) -> {
        List<ItemStack> newDrops = drops;
        for (GetDropsByEntity callback : callbacks) {
            newDrops = callback.getDrops(state, level, pos, blockEntity, entity, tool, newDrops);
        }
        return newDrops;
    });

    public final static Event<DropByEntity> BEFORE_DROP_BY_ENTITY = EventFactory.createArrayBacked(DropByEntity.class, callbacks -> (state, level, pos, blockEntity, entity, tool) -> {
        for (DropByEntity callback : callbacks) {
            callback.onDropByEntity(state, level, pos, blockEntity, entity, tool);
        }
    });

    public final static Event<DropByEntity> AFTER_DROP_BY_ENTITY = EventFactory.createArrayBacked(DropByEntity.class, callbacks -> (state, level, pos, blockEntity, entity, tool) -> {
        for (DropByEntity callback : callbacks) {
            callback.onDropByEntity(state, level, pos, blockEntity, entity, tool);
        }
    });

    public final static Event<OverrideDestroySpeed> OVERRIDE_DESTROY_SPEED = EventFactory.createArrayBacked(OverrideDestroySpeed.class, callbacks -> (state, player, level, pos, f) -> {
        float newF = f;
        for (OverrideDestroySpeed callback : callbacks) {
            newF = callback.overrideDestroySpeed(state, player, level, pos, newF);
        }
        return newF;
    });

    public interface AfterBreak {
        void afterBreak(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool);
    }

    public interface GetDropsByEntity {
        // MIGRATION2612_0 ----- DELETE START ----- //
        List<ItemStack> getDrops(BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity entity, ItemStack tool, List<ItemStack> drops);
        // MIGRATION2612_0 ----- DELETE END ----- //
        /* MIGRATION2612_0 +++++ ADD START +++++ //
        List<ItemStack> getDrops(BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity entity, ItemInstance tool, List<ItemStack> drops);
        // MIGRATION2612_0 +++++ ADD END +++++ */
    }

    public interface DropByEntity {
        void onDropByEntity(BlockState state, Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity entity, ItemStack tool);
    }

    public interface OverrideDestroySpeed {
        float overrideDestroySpeed(BlockState state, Player player, BlockGetter level, BlockPos pos, float f);
    }
}
