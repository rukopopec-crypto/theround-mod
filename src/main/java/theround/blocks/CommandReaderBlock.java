package theround.blocks;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockEntityTicker;
import net.minecraft.block.BlockEntityType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import theround.blockentities.CommandReaderBlockEntity;
import theround.blockentities.ModBlockEntities;

/**
 * Считыватель команд. Пока на него подаётся сигнал и в выбранной команде есть игрок —
 * отдаёт силу на сторону, куда смотрит блок (клином по установке).
 * ПКМ без Shift — переключение команды (киллер/выживший/нейтрал).
 */
public class CommandReaderBlock extends Block implements BlockEntityProvider {
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    public CommandReaderBlock(AbstractBlock.Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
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
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world.getBlockEntity(pos) instanceof CommandReaderBlockEntity be) {
            be.cycleTeam();
            player.sendMessage(Text.literal("Считыватель команд: " + be.getTeam()), true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean emitsRedstonePower(BlockState state) { return true; }

    private boolean active(World world, BlockPos pos) {
        BlockEntity be = world.getBlockEntity(pos);
        return be instanceof CommandReaderBlockEntity r && r.isActive(world);
    }

    @Override
    public int getWeakRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
        if (world instanceof World w && direction == state.get(FACING) && active(w, pos)) return 15;
        return 0;
    }

    @Override
    public int getStrongRedstonePower(BlockState state, BlockView world, BlockPos pos, Direction direction) {
        return getWeakRedstonePower(state, world, pos, direction);
    }

    @Override
    public <T extends net.minecraft.block.entity.BlockEntity> BlockEntityTicker<T> getTicker(
            World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient || type != ModBlockEntities.COMMAND_READER) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<CommandReaderBlockEntity>)
                (w, p, s, be) -> be.tick(w, p);
    }
}
