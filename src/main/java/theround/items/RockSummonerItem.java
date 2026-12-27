package theround.items;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import theround.ItemConfig;
import theround.ModRegistry;

/** Призыватель скал: ПКМ — 10 скал (1x1, высотой 3) стеной впереди игрока. */
public class RockSummonerItem extends Item {
    public RockSummonerItem(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        ItemConfig cfg = stack.getOrDefault(ModRegistry.ITEM_CONFIG, ItemConfig.DEFAULT);
        int cd = Math.max(20, cfg.cooldownTicks());

        if (world.isClient) return ActionResult.SUCCESS;

        ServerWorld sw = (ServerWorld) world;
        Direction facing = user.getHorizontalFacing();
        Direction side = facing.rotateYCounterclockwise();
        BlockPos front = user.getBlockPos().offset(facing, 2);

        int placed = 0;
        for (int i = -5; i <= 4; i++) {          // 10 колонн
            BlockPos base = front.offset(side, i);
            for (int y = 0; y < 3; y++) {        // высота 3
                BlockPos p = base.up(y);
                if (sw.getBlockState(p).isReplaceable()) {
                    sw.setBlockState(p, ModRegistry.ROCK_BLOCK.getDefaultState(), 3);
                    placed++;
                }
            }
        }

        user.getItemCooldownManager().set(stack, cd);
        return ActionResult.SUCCESS;
    }
}
