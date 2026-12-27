package theround.blocks;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockEntityTicker;
import net.minecraft.block.BlockEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import theround.blockentities.AdvancedRepeaterBlockEntity;
import theround.blockentities.ModBlockEntities;

/**
 * Продвинутый повторитель. Вход — сзади, выход — вперёд (куда смотрит блок).
 * ПКМ без Shift — цикл пресетов задержки: 1с, 5с, 10с, 30с, 1м, 5м, 15м, 1ч.
 */
public class AdvancedRepeaterBlock extends Block implements BlockEntityProvider {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = Properties.POWERED;

    public AdvancedRepeaterBlock(AbstractBlock.Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(FACING, Direction.NORTH).with(POWERED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.with(FACING, mirror.apply(state.get(FACING)));
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
        if (!world.isClient && world.getBlockEntity(pos) instanceof AdvancedRepeaterBlockEntity be) {
            be.setDelayTicks(AdvancedRepeaterBlockEntity.PRESETS[0]);
        }
        super.onPlaced(world, pos, state, placer, itemStack);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world.getBlockEntity(pos) instanceof AdvancedRepeaterBlockEntity be) {
            String d = be.cycleDelay();
            player.sendMessage(Text.literal("Задержка повторителя: " + d), true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    protected void neighborUpdate(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify) {
        if (world.isClient) return;
        if (!(world.getBlockEntity(pos) instanceof AdvancedRepeaterBlockEntity be)) return;
        boolean input = world.isReceivingPower(pos);
        if (input && !state.get(POWERED)) {
            if (!be.isTimerActive()) be.startTimer();
        } else if (!input && state.get(POWERED)) {
            world.setBlockState(pos, state.with(POWERED, false), 3);
            be.cancelTimer();
        } else if (!input) {
            be.cancelTimer();
        }
    }

    @Override
    public boolean emitsRedstonePower(BlockState state) { return true; }

    @Override
    public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
        return state.get(POWERED) && direction == state.get(FACING) ? 15 : 0;
    }

    @Override
    public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
        return getWeakRedstonePower(state, world, pos, direction);
    }

    @Override
    public <T extends net.minecraft.block.entity.BlockEntity> BlockEntityTicker<T> getTicker(
            World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient || type != ModBlockEntities.ADVANCED_REPEATER) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<AdvancedRepeaterBlockEntity>)
                (w, p, s, be) -> be.tick(w, p);
    }
}
