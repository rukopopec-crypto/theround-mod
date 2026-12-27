package theround.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import theround.ModRegistry;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(SaveConfigPayload.ID, (payload, context) -> {
            var player = context.player();
            if (player == null) return;
            ItemStack stack = player.getMainHandStack();
            if (!stack.isEmpty()) {
                stack.set(ModRegistry.ITEM_CONFIG, payload.config());
            }
        });
    }
}
