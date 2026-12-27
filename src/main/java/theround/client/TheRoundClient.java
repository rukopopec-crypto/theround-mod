package theround.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import theround.ItemConfig;
import theround.ModRegistry;
import theround.blocks.SquireBenchBlock;
import theround.network.SaveConfigPayload;

public class TheRoundClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // ПКМ по верстаку оруженосца -> экран настройки предмета в главной руке
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient) return ActionResult.PASS;
            BlockState st = world.getBlockState(hit.getBlockPos());
            if (st.getBlock() instanceof SquireBenchBlock) {
                ItemStack main = player.getMainHandStack();
                if (!main.isEmpty()) {
                    ItemConfig cfg = main.getOrDefault(ModRegistry.ITEM_CONFIG, ItemConfig.DEFAULT);
                    MinecraftClient.getInstance().setScreen(new SquireBenchScreen(main, cfg));
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });
    }

    public static void sendConfig(ItemConfig cfg) {
        ClientPlayNetworking.send(new SaveConfigPayload(cfg));
    }
}
