package theround;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import org.joml.Vector3f;

/** Чёрный огонь: красные частицы "0 и 1" с чёрным дымом. */
public class BlackFireEffect extends StatusEffect {
    private static final DustParticleEffect RED_DUST =
            new DustParticleEffect(new Vector3f(1.0f, 0.05f, 0.05f), 1.4f);

    protected BlackFireEffect(StatusEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
        if (world.getTime() % 10 == 0) {
            double x = entity.getX(), y = entity.getBodyY(0.6), z = entity.getZ();
            // "1" - красная искра, "0" - чёрный дым
            world.spawnParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 3, 0.25, 0.3, 0.25, 0.01);
            world.spawnParticles(RED_DUST, x, y, z, 3, 0.3, 0.35, 0.3, 0.02);
        }
        return true;
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return true;
    }
}
