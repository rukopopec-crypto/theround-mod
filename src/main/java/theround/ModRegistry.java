package theround;

import net.minecraft.component.DataComponentType;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import theround.blockentities.ModBlockEntities;
import theround.blocks.AdvancedRepeaterBlock;
import theround.blocks.CommandReaderBlock;
import theround.blocks.HackedFireBlock;
import theround.blocks.HackedPuddleBlock;
import theround.blocks.RockBlock;
import theround.blocks.SquireBenchBlock;
import theround.items.HackedPuddleItem;
import theround.items.RockSummonerItem;
import theround.items.SpeedhackItem;

public final class ModRegistry {
    private ModRegistry() {}

    // ==== компоненты ====
    public static DataComponentType<ItemConfig> ITEM_CONFIG;

    // ==== эффекты ====
    public static StatusEffect BLACK_FIRE;

    // ==== блоки ====
    public static SquireBenchBlock SQUIRE_BENCH_BLOCK;
    public static RockBlock ROCK_BLOCK;
    public static HackedFireBlock HACKED_FIRE_BLOCK;
    public static HackedPuddleBlock HACKED_PUDDLE_BLOCK;
    public static CommandReaderBlock COMMAND_READER_BLOCK;
    public static AdvancedRepeaterBlock ADVANCED_REPEATER_BLOCK;

    // ==== предметы ====
    public static Item SQUIRE_BENCH;
    public static Item ROCK_SUMMONER;
    public static Item SPEEDHACK;
    public static Item HACKED_PUDDLE;

    public static final String[][] SKINS = {
            {"john_doe", "Джон Доу"},
            {"shedletsky", "Шедлетски"},
            {"elliot", "Эллиот"},
            {"c00lkidd", "c00lkidd"}
    };
    public static Item[][] ARMOR = new Item[SKINS.length][4]; // [скин][шлем/нагрудник/штаны/ботинки]

    private static Item armorItem(String skin, ArmorItem.Type type) {
        RegistryKey<net.minecraft.item.ArmorMaterial> mat =
                RegistryKey.of(RegistryKeys.ARMOR_MATERIAL, Identifier.ofVanilla("leather"));
        return new ArmorItem(mat, type, new Item.Settings().maxCount(1));
    }

    public static void registerAll() {
        // компонент
        ITEM_CONFIG = Registry.register(Registries.DATA_COMPONENT_TYPE,
                id("item_config"),
                DataComponentType.<ItemConfig>builder().codec(ItemConfigCodecHolder.CODEC).build());

        // эффект чёрного огня
        BLACK_FIRE = Registry.register(Registries.STATUS_EFFECT,
                id("black_fire"),
                new BlackFireEffect(StatusEffectCategory.HARMFUL, 0xFF2200));

        // блоки
        SQUIRE_BENCH_BLOCK = Registry.register(Registries.BLOCK,
                id("squire_bench"),
                new SquireBenchBlock(net.minecraft.block.AbstractBlock.Settings.create()
                        .strength(2.0f).sounds(BlockSoundGroup.WOOD).nonOpaque()));
        ROCK_BLOCK = Registry.register(Registries.BLOCK,
                id("rock"),
                new RockBlock(net.minecraft.block.AbstractBlock.Settings.create()
                        .strength(5.0f, 6.0f).sounds(BlockSoundGroup.STONE)));
        HACKED_FIRE_BLOCK = Registry.register(Registries.BLOCK,
                id("hacked_fire"),
                new HackedFireBlock(net.minecraft.block.AbstractBlock.Settings.create()
                        .strength(0.0f).luminance(s -> 12).sounds(BlockSoundGroup.WOOL).nonOpaque()));
        HACKED_PUDDLE_BLOCK = Registry.register(Registries.BLOCK,
                id("hacked_puddle"),
                new HackedPuddleBlock(net.minecraft.block.AbstractBlock.Settings.create()
                        .strength(0.0f).sounds(BlockSoundGroup.WOOL).nonOpaque()));
        COMMAND_READER_BLOCK = Registry.register(Registries.BLOCK,
                id("command_reader"),
                new CommandReaderBlock(net.minecraft.block.AbstractBlock.Settings.create()
                        .strength(3.0f).sounds(BlockSoundGroup.STONE)));
        ADVANCED_REPEATER_BLOCK = Registry.register(Registries.BLOCK,
                id("advanced_repeater"),
                new AdvancedRepeaterBlock(net.minecraft.block.AbstractBlock.Settings.create()
                        .strength(3.0f).sounds(BlockSoundGroup.STONE)));

        ModBlockEntities.register();

        // блоковые предметы
        SQUIRE_BENCH = Registry.register(Registries.ITEM, id("squire_bench"),
                new BlockItem(SQUIRE_BENCH_BLOCK, new Item.Settings()));
        Registry.register(Registries.ITEM, id("rock"),
                new BlockItem(ROCK_BLOCK, new Item.Settings()));
        Registry.register(Registries.ITEM, id("hacked_fire"),
                new BlockItem(HACKED_FIRE_BLOCK, new Item.Settings()));
        Registry.register(Registries.ITEM, id("hacked_puddle"),
                new BlockItem(HACKED_PUDDLE_BLOCK, new Item.Settings()));
        Registry.register(Registries.ITEM, id("command_reader"),
                new BlockItem(COMMAND_READER_BLOCK, new Item.Settings()));
        Registry.register(Registries.ITEM, id("advanced_repeater"),
                new BlockItem(ADVANCED_REPEATER_BLOCK, new Item.Settings()));

        // причудливые вещицы
        ROCK_SUMMONER = Registry.register(Registries.ITEM, id("rock_summoner"),
                new RockSummonerItem(new Item.Settings().maxCount(1)));
        SPEEDHACK = Registry.register(Registries.ITEM, id("speedhack"),
                new SpeedhackItem(new Item.Settings().maxCount(1)));
        HACKED_PUDDLE = Registry.register(Registries.ITEM, id("hacked_puddle_item"),
                new HackedPuddleItem(new Item.Settings().maxCount(1)));

        // броня из скинов (4 комплекта)
        for (int i = 0; i < SKINS.length; i++) {
            String skin = SKINS[i][0];
            Registry.register(Registries.ITEM, id(skin + "_helmet"),
                    ARMOR[i][0] = armorItem(skin, ArmorItem.Type.HELMET));
            Registry.register(Registries.ITEM, id(skin + "_chestplate"),
                    ARMOR[i][1] = armorItem(skin, ArmorItem.Type.CHESTPLATE));
            Registry.register(Registries.ITEM, id(skin + "_leggings"),
                    ARMOR[i][2] = armorItem(skin, ArmorItem.Type.LEGGINGS));
            Registry.register(Registries.ITEM, id(skin + "_boots"),
                    ARMOR[i][3] = armorItem(skin, ArmorItem.Type.BOOTS));
        }

        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(
                net.minecraft.item.ItemGroups.COMBAT).register(entries -> {
            entries.add(ROCK_SUMMONER);
            entries.add(SPEEDHACK);
            entries.add(HACKED_PUDDLE);
            for (Item[] set : ARMOR) for (Item it : set) entries.add(it);
        });
        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(
                net.minecraft.item.ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(SQUIRE_BENCH);
            entries.add(COMMAND_READER_BLOCK);
            entries.add(ADVANCED_REPEATER_BLOCK);
        });
        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(
                net.minecraft.item.ItemGroups.BUILDING_BLOCKS).register(entries -> {
            entries.add(ROCK_BLOCK);
        });
    }

    public static Identifier id(String path) { return TheRound.id(path); }
}
