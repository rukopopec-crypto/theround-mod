package theround;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import theround.blockentities.HackMarkBlockEntity;
import theround.items.SpeedhackItem;

import org.joml.Vector3f;

public final class TickHandlers {
    private TickHandlers() {}

    private static final DustParticleEffect RED_DUST =
            new DustParticleEffect(new Vector3f(1.0f, 0.1f, 0.1f), 1.2f);
    public static int counter = 0;

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (!(world instanceof ServerWorld sw)) return;
            counter++;

            // огонь по конфигу: dps
            if (counter % 20 == 0 && !GameEvents.FIRE_DPS.isEmpty()) {
                GameEvents.FIRE_DPS.entrySet().removeIf(e -> {
                    LivingEntity en = (LivingEntity) sw.getEntity(e.getKey());
                    if (en == null || !en.isOnFire()) return true;
                    en.damage(sw, sw.getDamageSources().onFire(), e.getValue());
                    return en.isRemoved() || !en.isAlive();
                });
            }

            for (var player : sw.getPlayers()) {
                // ботинки: хакнутый след
                if (counter % 4 == 0) {
                    ItemStack boots = player.getEquippedStack(net.minecraft.entity.EquipmentSlot.FEET);
                    ItemConfig cfg = boots.isEmpty() ? null : boots.get(ModRegistry.ITEM_CONFIG);
                    if (cfg != null && cfg.trail()) {
                        Vec3d behind = player.getPos().subtract(player.getRotationVec(1.0f).multiply(0.6));
                        BlockPos pos = BlockPos.ofFloored(behind.x, behind.y - 0.2, behind.z);
                        if (world.getBlockState(pos).isReplaceable()) {
                            world.setBlockState(pos, ModRegistry.HACKED_FIRE_BLOCK.getDefaultState(), 3);
                            if (world.getBlockEntity(pos) instanceof HackMarkBlockEntity be) {
                                be.setCreator(player.getUuid());
                                world.scheduleBlockTick(pos, (Block) ModRegistry.HACKED_FIRE_BLOCK, 80);
                            }
                        }
                    }
                }

                // эффект 0 и 1 на левой руке
                if (counter % 6 == 0) {
                    ItemStack off = player.getOffHandStack();
                    ItemConfig cfg = off.isEmpty() ? null : off.get(ModRegistry.ITEM_CONFIG);
                    if (cfg != null && cfg.leftHandEffect()) {
                        double hx = player.getX(), hy = player.getY() + 1.2, hz = player.getZ();
                        if (counter % 12 == 0) {
                            sw.spawnParticles(ParticleTypes.LARGE_SMOKE, hx, hy, hz, 2, 0.15, 0.15, 0.15, 0.005);
                        } else {
                            sw.spawnParticles(RED_DUST, hx, hy, hz, 2, 0.15, 0.15, 0.15, 0.01);
                        }
                    }
                }
            }
        });
    }
}
