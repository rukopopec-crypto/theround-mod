package theround.blockentities;

import net.minecraft.block.entity.BlockEntity;
import theround.ModRegistry;

public class AdvancedRepeaterBlockEntity extends BlockEntity {
    /** Задержка в тиках. */
    private int delayTicks = 20;
    private int remaining = -1; // -1 = таймер не запущен

    public AdvancedRepeaterBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(ModBlockEntities.ADVANCED_REPEATER, pos, state);
    }

    public int getDelayTicks() { return delayTicks; }

    public void setDelayTicks(int ticks) {
        delayTicks = Math.max(1, ticks);
        markDirty();
    }

    /** Пресеты задержки: 1с, 5с, 10с, 30с, 1м, 5м, 15м, 1ч. */
    public static final int[] PRESETS = {20, 100, 200, 600, 1200, 6000, 18000, 72000};

    public String cycleDelay() {
        int idx = 0;
        for (int i = 0; i < PRESETS.length; i++) if (PRESETS[i] == delayTicks) idx = (i + 1) % PRESETS.length;
        delayTicks = PRESETS[idx];
        markDirty();
        return formatDelay(delayTicks);
    }

    public static String formatDelay(int ticks) {
        int sec = ticks / 20;
        if (sec < 60) return sec + "с";
        if (sec < 3600) return (sec / 60) + "м";
        return (sec / 3600) + "ч";
    }

    public boolean isTimerActive() { return remaining >= 0; }

    public void startTimer() {
        remaining = delayTicks;
        markDirty();
    }

    public void cancelTimer() { remaining = -1; }

    /** Вызывается тикером блока на сервере. */
    public void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos) {
        if (remaining >= 0 && --remaining <= 0) {
            remaining = -1;
            net.minecraft.block.BlockState st = world.getBlockState(pos);
            if (st.getBlock() == ModRegistry.ADVANCED_REPEATER_BLOCK && !st.get(theround.blocks.AdvancedRepeaterBlock.POWERED)) {
                world.setBlockState(pos, st.with(theround.blocks.AdvancedRepeaterBlock.POWERED, true), 3);
            }
        }
    }
}
