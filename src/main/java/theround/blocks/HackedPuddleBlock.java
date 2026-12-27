package theround.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import theround.GameEvents;
import theround.ItemConfig;
import theround.blockentities.HackMarkBlockEntity;

/** Хакнутая лужа: исчезает по таймеру, создателю урона не даёт, остальным — эффект из конфига. */
public class HackedPuddleBlock extends Block implements net.minecraft.block.BlockEntityProvider {
    public HackedPuddleBlock(Settings settings) { super(settings); }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new theround.blockentities.HackMarkBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        world.removeBlock(pos, false);
    }

    @Override
    protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (world.isClient || !(entity instanceof ServerPlayerEntity p)) return;
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof HackMarkBlockEntity mark)) return;
        if (p.getUuid().equals(mark.getCreator())) return; // создатель не получает урон от своей лужи

        ItemConfig cfg = mark.getConfig();
        if (cfg == null) cfg = ItemConfig.DEFAULT;
        // эффект как при наступании на след
        GameEvents.applyBlackFire(p, 4);
        GameEvents.applyEffect(p, cfg);
    }
}
