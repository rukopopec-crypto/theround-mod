package theround;

import net.minecraft.network.PacketByteBuf;

/** Настройки предмета, которые задаёт верстак оруженосца. Хранятся в NBT предмета. */
public record ItemConfig(
        int cooldownTicks,      // кулдаун использования (в тиках)
        float damage,           // точный урон
        boolean killerOnly,     // урон наносится только киллеру
        int effectType,         // 0 нет, 1 скорость, 2 замедление, 3 огонь
        int effectDurationSec,  // длительность эффекта, сек
        int effectAmplifier,    // сила ускорения/замедления (для огня - не используется)
        float fireDps,          // урон огня за секунду
        float speedhackSpeed,   // скорость полёта спидхака (блоков/тик * 10)
        boolean fullProtection, // броня: полная защита
        boolean trail,          // ботинки: хакнутый след
        boolean leftHandEffect, // эффект 0 и 1 на левой руке
        int puddleDurationSec   // длительность существования лужи, сек
) {
    public static final ItemConfig DEFAULT =
            new ItemConfig(0, 0.0f, false, 0, 0, 0, 1.0f, 2.0f, false, false, false, 10);

    public static ItemConfig fromBuf(PacketByteBuf buf) {
        return new ItemConfig(
                buf.readVarInt(), buf.readFloat(), buf.readBoolean(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readFloat(),
                buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readVarInt());
    }

    public void toBuf(PacketByteBuf buf) {
        buf.writeVarInt(cooldownTicks);
        buf.writeFloat(damage);
        buf.writeBoolean(killerOnly);
        buf.writeVarInt(effectType);
        buf.writeVarInt(effectDurationSec);
        buf.writeVarInt(effectAmplifier);
        buf.writeFloat(fireDps);
        buf.writeFloat(speedhackSpeed);
        buf.writeBoolean(fullProtection);
        buf.writeBoolean(trail);
        buf.writeBoolean(leftHandEffect);
        buf.writeVarInt(puddleDurationSec);
    }
}
