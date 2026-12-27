package theround.blockentities;

import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import theround.ModRegistry;

public final class ModBlockEntities {
    private ModBlockEntities() {}

    public static BlockEntityType<CommandReaderBlockEntity> COMMAND_READER;
    public static BlockEntityType<AdvancedRepeaterBlockEntity> ADVANCED_REPEATER;
    public static BlockEntityType<HackMarkBlockEntity> HACK_MARK;

    public static void register() {
        COMMAND_READER = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                ModRegistry.id("command_reader"),
                BlockEntityType.Builder.create(CommandReaderBlockEntity::new, ModRegistry.COMMAND_READER_BLOCK).build());
        ADVANCED_REPEATER = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                ModRegistry.id("advanced_repeater"),
                BlockEntityType.Builder.create(AdvancedRepeaterBlockEntity::new, ModRegistry.ADVANCED_REPEATER_BLOCK).build());
        HACK_MARK = Registry.register(Registries.BLOCK_ENTITY_TYPE,
                ModRegistry.id("hack_mark"),
                BlockEntityType.Builder.create(HackMarkBlockEntity::new,
                        ModRegistry.HACKED_FIRE_BLOCK, ModRegistry.HACKED_PUDDLE_BLOCK).build());
    }
}
