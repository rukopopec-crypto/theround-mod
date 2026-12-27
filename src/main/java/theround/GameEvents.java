package theround;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class GameEvents {
    private GameEvents() {}

    /** dps огня, навешанного конфигом: uuid -> dps */
    public static final Map<UUID, Float> FIRE_DPS = new HashMap<>();

    public static void register() {
        // атака с настроенным уроном
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient || hand != Hand.MAIN_HAND) return ActionResult.PASS;
            ItemStack stack = player.getStackInHand(hand);
            ItemConfig cfg = stack.get(ModRegistry.ITEM_CONFIG);
            if (cfg == null) return ActionResult.PASS;
            if (!(entity instanceof LivingEntity target)) return ActionResult.PASS;

            // урон наносится только киллеру, если стоит галочка
            if (cfg.killerOnly() && !TeamManager.isKiller(target)) return ActionResult.FAIL;

            int cd = Math.max(cfg.cooldownTicks(), 0);
            if (cd > 0) player.getItemCooldownManager().set(stack, cd);

            if (cfg.damage() > 0) {
                ServerWorld sw = (ServerWorld) world;
                target.damage(sw, player.getDamageSources().playerAttack(player), cfg.damage());
            }
            if (cfg.effectType() != 0) applyEffect(target, cfg);
            return ActionResult.SUCCESS; // отменяет ванильную атаку, чтобы урон был точным
        });

        // полная защита брони: все 4 предмета с галочкой -> неуязвимость
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayerEntity p) || p.getWorld().isClient) return true;
            int full = 0;
            for (ItemStack is : p.getArmorItems())
                if (!is.isEmpty() && is.contains(ModRegistry.ITEM_CONFIG) && is.get(ModRegistry.ITEM_CONFIG).fullProtection())
                    full++;
            return full < 4;
        });

        // смерть -> нейтрал
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (newPlayer.getServer() != null) {
                TeamManager.ensureTeams(newPlayer.getServer());
                TeamManager.setNeutral(newPlayer);
            }
        });
    }

    /** Чёрный огонь (след/лужа): 4 секунды, красные частицы "0 и 1" с чёрным дымом. */
    public static void applyBlackFire(LivingEntity target, int seconds) {
        target.setOnFireFor(Math.max(1, seconds));
        target.addStatusEffect(new StatusEffectInstance(ModRegistry.BLACK_FIRE, Math.max(1, seconds) * 20, 0));
        FIRE_DPS.putIfAbsent(target.getUuid(), 1.0f);
    }

    /** Эффект из конфига верстака оруженосца. */
    public static void applyEffect(LivingEntity target, ItemConfig cfg) {
        int dur = Math.max(cfg.effectDurationSec(), 0) * 20;
        switch (cfg.effectType()) {
            case 1 -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, dur, Math.max(0, cfg.effectAmplifier())));
            case 2 -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, dur, Math.max(0, cfg.effectAmplifier())));
            case 3 -> applyBlackFire(target, Math.max(1, cfg.effectDurationSec()));
        }
    }
}
