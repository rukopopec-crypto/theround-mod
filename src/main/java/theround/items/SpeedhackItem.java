package theround.items;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import theround.GameEvents;
import theround.ItemConfig;
import theround.ModRegistry;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Спидхак: не ускорение, а рывок-полёт вперёд. Врезался в стену — полёт прекращается. */
public class SpeedhackItem extends Item {

    public static final class Flight {
        public int ticksLeft;
        public final Set<UUID> hit = new HashSet<>();
        public final ItemConfig cfg;
        public Flight(int ticks, ItemConfig cfg) { this.ticksLeft = ticks; this.cfg = cfg; }
    }

    /** активные полёты: uuid игрока -> полёт */
    public static final Map<UUID, Flight> FLIGHTS = new ConcurrentHashMap<>();

    public SpeedhackItem(Settings settings) { super(settings); }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        ItemConfig cfg = stack.getOrDefault(ModRegistry.ITEM_CONFIG, ItemConfig.DEFAULT);
        float speed = cfg.speedhackSpeed() > 0 ? cfg.speedhackSpeed() : 2.0f;
        int cd = Math.max(20, cfg.cooldownTicks());

        if (world.isClient) return ActionResult.SUCCESS;

        Vec3d dir = user.getRotationVec(1.0f);
        user.setVelocity(dir.multiply(speed).add(0, 0.2, 0));
        user.velocityModified = true;
        FLIGHTS.put(user.getUuid(), new Flight(40, cfg));
        user.getItemCooldownManager().set(stack, cd);
        return ActionResult.SUCCESS;
    }

    /** Обработка полётов. Вызывается из TickHandlers каждый тик. */
    public static void tickFlights(ServerWorld world) {
        FLIGHTS.entrySet().removeIf(e -> {
            if (!(world.getEntity(e.getKey()) instanceof ServerPlayerEntity p) || p.isRemoved()) return true;
            Flight f = e.getValue();

            // врезался в стену/пол — конец полёта
            if (p.horizontalCollision || p.verticalCollision) {
                p.setVelocity(0, 0, 0);
                p.velocityModified = true;
                return true;
            }

            // удар по игрокам на пути
            if (f.cfg.damage() > 0) {
                Vec3d v = p.getVelocity();
                Box box = p.getBoundingBox().stretch(v).expand(0.6);
                for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, box,
                        t -> t != p && !t.isSpectator() && !f.hit.contains(t.getUuid()))) {
                    f.hit.add(target.getUuid());
                    if (f.cfg.killerOnly() && !theround.TeamManager.isKiller(target)) continue;
                    target.damage(world, p.getDamageSources().playerAttack(p), f.cfg.damage());
                    if (f.cfg.effectType() != 0) GameEvents.applyEffect(target, f.cfg);
                }
            }

            return --f.ticksLeft <= 0;
        });
    }
}
