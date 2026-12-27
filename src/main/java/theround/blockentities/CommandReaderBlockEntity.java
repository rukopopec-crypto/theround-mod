package theround.blockentities;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import theround.ModRegistry;
import theround.TeamManager;

public class CommandReaderBlockEntity extends BlockEntity {
    private String team = "killer";
    private int checkTimer;

    public CommandReaderBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(ModBlockEntities.COMMAND_READER, pos, state);
    }

    public void cycleTeam() {
        team = switch (team) {
            case "killer" -> "survivor";
            case "survivor" -> "neutral";
            default -> "killer";
        };
        markDirty();
    }

    public String getTeam() { return team; }

    /** Активен: есть питание на блоке И в выбранной команде есть хотя бы 1 игрок. */
    public boolean isActive(World world) {
        return world.isReceivingPower(pos) && hasTeamPlayers();
    }

    public boolean hasTeamPlayers() {
        if (world == null || world.isClient) return false;
        MinecraftServer server = world.getServer();
        if (server == null) return false;
        return server.getPlayerManager().getPlayerList().stream()
                .anyMatch(p -> TeamManager.teamOf(p).equals(team));
    }

    /** Раз в секунду обновляем соседей, чтобы сигнал менялся, когда состав команды меняется. */
    public void tick(World w, BlockPos p) {
        if (checkTimer++ >= 20) {
            checkTimer = 0;
            w.updateNeighborsAlways(p, ModRegistry.COMMAND_READER_BLOCK);
        }
    }
}
