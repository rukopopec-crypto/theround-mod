package theround;

import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class TeamManager {
    public static final String KILLER = "killer";
    public static final String SURVIVOR = "survivor";
    public static final String NEUTRAL = "neutral";

    private TeamManager() {}

    public static void ensureTeams(net.minecraft.server.MinecraftServer server) {
        Scoreboard sb = server.getScoreboard();
        makeTeam(sb, KILLER, Formatting.RED, "Киллер");
        makeTeam(sb, SURVIVOR, Formatting.GREEN, "Выживший");
        makeTeam(sb, NEUTRAL, Formatting.WHITE, "Нейтрал");
    }

    private static void makeTeam(Scoreboard sb, String name, Formatting color, String display) {
        if (sb.getTeam(name) == null) {
            Team t = sb.addTeam(name);
            t.setDisplayName(Text.literal(display));
            t.setColor(color);
        }
    }

    public static void setTeam(ServerPlayerEntity p, String teamName) {
        Scoreboard sb = p.getServer().getScoreboard();
        Team t = sb.getTeam(teamName);
        if (t == null) return;
        Team cur = sb.getScoreHolderTeam(p.getNameForScoreboard());
        if (cur == t) return;
        sb.clearPlayerAndTeams(p.getNameForScoreboard());
        sb.addPlayerToTeam(p.getNameForScoreboard(), t);
    }

    public static void setNeutral(ServerPlayerEntity p) { setTeam(p, NEUTRAL); }

    public static String teamOf(ServerPlayerEntity p) {
        Team t = p.getServer().getScoreboard().getScoreHolderTeam(p.getNameForScoreboard());
        return t == null ? NEUTRAL : t.getName();
    }

    public static boolean isKiller(net.minecraft.entity.Entity e) {
        if (!(e instanceof ServerPlayerEntity p)) return false;
        return teamOf(p).equals(KILLER);
    }
}
