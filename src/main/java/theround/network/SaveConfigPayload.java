package theround.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import theround.ItemConfig;

public record SaveConfigPayload(ItemConfig config) implements CustomPayload {
    public static final CustomPayload.Id<SaveConfigPayload> ID =
            new CustomPayload.Id<>(Identifier.of("theround", "save_config"));

    public static final PacketCodec<net.minecraft.network.RegistryByteBuf, SaveConfigPayload> CODEC =
            PacketCodec.of(SaveConfigPayload::write, SaveConfigPayload::read);

    private SaveConfigPayload(PacketByteBuf buf) { this(ItemConfig.fromBuf(buf)); }

    public static SaveConfigPayload read(PacketByteBuf buf) { return new SaveConfigPayload(ItemConfig.fromBuf(buf)); }

    public void write(PacketByteBuf buf) { config.toBuf(buf); }

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}
