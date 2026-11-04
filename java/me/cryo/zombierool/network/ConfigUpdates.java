package me.cryo.zombierool.network;

import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.function.Supplier;
import io.netty.buffer.Unpooled;
import me.cryo.zombierool.network.packet.C2SUpdateConfigPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.*;

/** Serverbound custom payloads have a 32767-byte limit, before NBT is decoded. */
@Mod.EventBusSubscriber(modid="zombierool")
public final class ConfigUpdates {
    public static final int CHUNK=24*1024, LIMIT=2*1024*1024;
    private static final Set<String> DISPLAY_ONLY=Set.of("mapConfigDefaults","mapConfigSchemas","bossDefinitions","availableBossLootTables","focusTab");
    public static CompoundTag changes(CompoundTag original,CompoundTag edited){
        var delta=new CompoundTag();
        for(String key:edited.getAllKeys())if(!DISPLAY_ONLY.contains(key)&&!key.startsWith("_")&&!Objects.equals(original.get(key),edited.get(key)))delta.put(key,edited.get(key).copy());
        delta.putString("action","save_all");return delta;
    }
    public static List<Part> parts(CompoundTag tag){
        var buffer=new FriendlyByteBuf(Unpooled.buffer());byte[] bytes;
        try{buffer.writeNbt(tag);if(buffer.readableBytes()>LIMIT)throw new IllegalArgumentException("Map configuration is too large");bytes=new byte[buffer.readableBytes()];buffer.readBytes(bytes);}finally{buffer.release();}
        int count=(bytes.length+CHUNK-1)/CHUNK;UUID transfer=UUID.randomUUID();var parts=new ArrayList<Part>();
        for(int index=0;index<count;index++)parts.add(new Part(transfer,index,count,Arrays.copyOfRange(bytes,index*CHUNK,Math.min(bytes.length,(index+1)*CHUNK))));
        return parts;
    }
    public static void send(CompoundTag tag){for(var part:parts(tag))NetworkHandler.INSTANCE.sendToServer(part);}
    private static final class Pending {
        final UUID transfer;final int count;final long started=System.nanoTime();int next;
        final ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        Pending(Part part){transfer=part.transfer;count=part.count;}
    }
    private static final Map<UUID,Pending> PENDING=new HashMap<>();
    public record Part(UUID transfer,int index,int count,byte[] bytes){
        public static void encode(Part m,FriendlyByteBuf b){b.writeUUID(m.transfer);b.writeVarInt(m.index);b.writeVarInt(m.count);b.writeByteArray(m.bytes);}
        public static Part decode(FriendlyByteBuf b){return new Part(b.readUUID(),b.readVarInt(),b.readVarInt(),b.readByteArray(CHUNK));}
        public static void handle(Part m,Supplier<NetworkEvent.Context> c){c.get().enqueueWork(()->{
            var player=c.get().getSender();if(player==null||!player.hasPermissions(2))return;
            UUID owner=player.getUUID();
            if(m.count<1||m.count>(LIMIT+CHUNK-1)/CHUNK||m.index<0||m.index>=m.count||m.bytes.length==0)return;
            Pending pending=PENDING.get(owner);
            if(m.index==0){pending=new Pending(m);PENDING.put(owner,pending);}
            if(pending==null)return;
            if(!pending.transfer.equals(m.transfer)||pending.count!=m.count||pending.next!=m.index||System.nanoTime()-pending.started>30_000_000_000L||pending.bytes.size()+m.bytes.length>LIMIT){PENDING.remove(owner);return;}
            pending.bytes.writeBytes(m.bytes);pending.next++;
            if(pending.next!=pending.count)return;
            PENDING.remove(owner);var buffer=new FriendlyByteBuf(Unpooled.wrappedBuffer(pending.bytes.toByteArray()));
            try{var tag=buffer.readNbt();if(tag!=null&&buffer.readableBytes()==0)C2SUpdateConfigPacket.handle(new C2SUpdateConfigPacket(tag),c);}
            finally{buffer.release();}
        });c.get().setPacketHandled(true);}
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){PENDING.remove(event.getEntity().getUUID());}
}
