package theround;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheRound implements ModInitializer {
    public static final String MOD_ID = "theround";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) { return Identifier.of(MOD_ID, path); }

    @Override
    public void onInitialize() {
        ModRegistry.registerAll();
        CommandRegistrationCallback.EVENT.register(TheroundCommand::register);
        GameEvents.register();
        TickHandlers.register();
        ModNetworking.register();
        LOGGER.info("The Round загружен!");
    }
}
