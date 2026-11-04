package me.cryo.zombierool.network.packet;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Music updates must not depend on chat/overlay handling by other mods. */
public record S2CMusicPresetPacket(String preset) {
    public static void encode(S2CMusicPresetPacket m,FriendlyByteBuf b){b.writeUtf(m.preset,256);}
    public static S2CMusicPresetPacket decode(FriendlyByteBuf b){return new S2CMusicPresetPacket(b.readUtf(256));}
    public static void handle(S2CMusicPresetPacket m,Supplier<NetworkEvent.Context> c){
        c.get().enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->me.cryo.zombierool.client.ZombieSoundHandler.applyMusicPreset(m.preset)));
        c.get().setPacketHandled(true);
    }
}
