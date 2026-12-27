package theround;

import net.minecraft.nbt.NbtCompound;
import java.util.Optional;

/** Запись/чтение ItemConfig в NBT через кодек. */
public final class ItemConfigCodecBridge {
    private ItemConfigCodecBridge() {}

    public static NbtCompound write(ItemConfig cfg) {
        NbtCompound n = new NbtCompound();
        n.putInt("cooldown", cfg.cooldownTicks());
        n.putFloat("damage", cfg.damage());
        n.putBoolean("killerOnly", cfg.killerOnly());
        n.putInt("effectType", cfg.effectType());
        n.putInt("duration", cfg.effectDurationSec());
        n.putInt("amplifier", cfg.effectAmplifier());
        n.putFloat("fireDps", cfg.fireDps());
        n.putFloat("speed", cfg.speedhackSpeed());
        n.putBoolean("fullProtection", cfg.fullProtection());
        n.putBoolean("trail", cfg.trail());
        n.putBoolean("leftHand", cfg.leftHandEffect());
        n.putInt("puddleDuration", cfg.puddleDurationSec());
        return n;
    }

    public static Optional<ItemConfig> read(NbtCompound n) {
        try {
            return Optional.of(new ItemConfig(
                    n.getInt("cooldown"), n.getFloat("damage"), n.getBoolean("killerOnly"),
                    n.getInt("effectType"), n.getInt("duration"), n.getInt("amplifier"),
                    n.getFloat("fireDps"), n.getFloat("speed"),
                    n.getBoolean("fullProtection"), n.getBoolean("trail"),
                    n.getBoolean("leftHand"), n.getInt("puddleDuration")));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
