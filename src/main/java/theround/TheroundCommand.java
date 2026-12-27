package theround;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Random;

public final class TheroundCommand {
    private TheroundCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("theround")
            .then(CommandManager.literal("start").executes(ctx -> {
                ServerPlayerEntity src = ctx.getSource().getPlayerOrThrow();
                List<ServerPlayerEntity> players = src.getServer().getPlayerManager().getPlayerList();
                if (players.isEmpty()) return 0;
                TeamManager.ensureTeams(src.getServer());
                for (ServerPlayerEntity p : players) TeamManager.setTeam(p, TeamManager.SURVIVOR);
                ServerPlayerEntity killer = players.get(new Random().nextInt(players.size()));
                TeamManager.setTeam(killer, TeamManager.KILLER);
                src.getServer().getPlayerManager().broadcast(
                        Text.literal("Раунд начался! ").formatted(Formatting.GOLD)
                                .append(Text.literal(killer.getName().getString() + " — КИЛЛЕР!").formatted(Formatting.RED)),
                        false);
                return 1;
            }))
            .then(CommandManager.literal("stop").executes(ctx -> {
                ServerPlayerEntity src = ctx.getSource().getPlayerOrThrow();
                TeamManager.ensureTeams(src.getServer());
                for (ServerPlayerEntity p : src.getServer().getPlayerManager().getPlayerList())
                    TeamManager.setNeutral(p);
                src.getServer().getPlayerManager().broadcast(
                        Text.literal("Раунд окончен. Все игроки теперь нейтралы.").formatted(Formatting.GOLD), false);
                return 1;
            })));
    }
}
