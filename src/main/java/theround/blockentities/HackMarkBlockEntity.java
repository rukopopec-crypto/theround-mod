package theround.blockentities;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import theround.ModRegistry;
import theround.ItemConfig;

/** Общий BlockEntity для хакнутого следа и хакнутой лужи. */
public class HackMarkBlockEntity extends BlockEntity {
    private java.util.UUID creator;
    private ItemConfig config = ItemConfig.DEFAULT;
    private long createdAt;

    public HackMarkBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(ModBlockEntities.HACK_MARK, pos, state);
    }

    public void setCreator(java.util.UUID u) { this.creator = u; markDirty(); }
    public java.util.UUID getCreator() { return creator; }

    public void setConfig(ItemConfig c, long now) {
        this.config = c;
        this.createdAt = now;
        markDirty();
    }

    public ItemConfig getConfig() { return config; }
    public long getCreatedAt() { return createdAt; }

    @Override
    protected void readNbt(net.minecraft.nbt.NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registries) {
        super.readNbt(nbt, registries);
        if (nbt.containsUuid("creator")) creator = nbt.getUuid("creator");
        createdAt = nbt.getLong("created");
        config = ItemConfig.DEFAULT;
        if (nbt.contains("cfg")) {
            ItemConfigCodecBridge.read(nbt.getCompound("cfg")).ifPresent(c -> config = c);
        }
    }

    @Override
    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registries) {
        super.writeNbt(nbt, registries);
        if (creator != null) nbt.putUuid("creator", creator);
        nbt.putLong("created", createdAt);
        nbt.put("cfg", ItemConfigCodecBridge.write(config));
    }
}
