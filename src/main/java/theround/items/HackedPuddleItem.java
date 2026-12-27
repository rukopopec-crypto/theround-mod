package theround.items;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import theround.ItemConfig;
import theround.ModRegistry;
import theround.blockentities.HackMarkBlockEntity;

/** Хакнутая лужа: ПКМ — под игроком появляется чёрная лужа. */
public class HackedPuddleItem extends Item {
    public HackedPuddleItem(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        ItemConfig cfg = stack.getOrDefault(ModRegistry.ITEM_CONFIG, ItemConfig.DEFAULT);
        int cd = Math.max(20, cfg.cooldownTicks());

        if (world.isClient) return ActionResult.SUCCESS;

        ServerWorld sw = (ServerWorld) world;
        BlockPos pos = user.getBlockPos();
        if (!sw.getBlockState(pos).isReplaceable()) {
            BlockPos below = pos.down();
            if (!sw.getBlockState(below).isReplaceable()) return ActionResult.FAIL;
            pos = below;
        }

        sw.setBlockState(pos, ModRegistry.HACKED_PUDDLE_BLOCK.getDefaultState(), 3);
        if (sw.getBlockEntity(pos) instanceof HackMarkBlockEntity be) {
            be.setCreator(user.getUuid());
            be.setConfig(cfg, sw.getTime());
            sw.scheduleBlockTick(pos, ModRegistry.HACKED_PUDDLE_BLOCK, Math.max(20, cfg.puddleDurationSec() * 20));
        }

        user.getItemCooldownManager().set(stack, cd);
        return ActionResult.SUCCESS;
    }
}
