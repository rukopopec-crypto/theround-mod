package theround;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

final class ItemConfigCodecHolder {
    static final Codec<ItemConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("cooldown").forGetter(ItemConfig::cooldownTicks),
            Codec.FLOAT.fieldOf("damage").forGetter(ItemConfig::damage),
            Codec.BOOL.fieldOf("killerOnly").forGetter(ItemConfig::killerOnly),
            Codec.INT.fieldOf("effectType").forGetter(ItemConfig::effectType),
            Codec.INT.fieldOf("duration").forGetter(ItemConfig::effectDurationSec),
            Codec.INT.fieldOf("amplifier").forGetter(ItemConfig::effectAmplifier),
            Codec.FLOAT.fieldOf("fireDps").forGetter(ItemConfig::fireDps),
            Codec.FLOAT.fieldOf("speed").forGetter(ItemConfig::speedhackSpeed),
            Codec.BOOL.fieldOf("fullProtection").forGetter(ItemConfig::fullProtection),
            Codec.BOOL.fieldOf("trail").forGetter(ItemConfig::trail),
            Codec.BOOL.fieldOf("leftHand").forGetter(ItemConfig::leftHandEffect),
            Codec.INT.fieldOf("puddleDuration").forGetter(ItemConfig::puddleDurationSec)
    ).apply(i, ItemConfig::new));
}
