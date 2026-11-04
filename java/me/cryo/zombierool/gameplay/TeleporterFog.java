package me.cryo.zombierool.gameplay;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import me.cryo.zombierool.config.WorldConfig;
import me.cryo.zombierool.network.NetworkHandler;
import me.cryo.zombierool.network.packet.S2CSetFogPresetPacket;
import net.minecraftforge.network.PacketDistributor;

/** Per-player fog changes, independent of atmosphere and sky presets. */
public final class TeleporterFog {
    private static final String KEY="zr_teleporter_fog";
    public static final List<String> PRESETS=List.of("normal","dense","clear","dark","blood","nightmare","green_acid","none","sunrise","sunset","underwater","swamp","volcanic","mystic","toxic","dreamy","winter","haunted","arctic","prehistoric","radioactive","desert","ashstorm","eldritch","space","corrupted","celestial","storm","abyssal","netherburn","elderswamp","nebula","wasteland","void","festival","temple","stormy_night","obsidian");
    private TeleporterFog(){}
    public static CompoundTag sanitize(CompoundTag input){
        var n=new CompoundTag();
        for(String key:List.of("r","g","b","near","far")){double value=input.contains(key)?input.getDouble(key):key.equals("far")?32:key.equals("near")?.5:0;n.putFloat(key,(float)(Double.isFinite(value)?Math.max(0,Math.min(key.equals("near")||key.equals("far")?4096:1,value)):0));}
        n.put("options",me.cryo.zombierool.config.FogOptions.sanitize(input.getCompound("options")));return n;
    }
    public static CompoundTag snapshot(ServerPlayer p){if(p.getPersistentData().contains(KEY,10))return p.getPersistentData().getCompound(KEY).copy();var config=WorldConfig.get(p.serverLevel());var n=new CompoundTag();n.putString("preset",config.getFogPreset());n.putFloat("r",config.getCustomFogR());n.putFloat("g",config.getCustomFogG());n.putFloat("b",config.getCustomFogB());n.putFloat("near",config.getCustomFogNear());n.putFloat("far",config.getCustomFogFar());n.putBoolean("outdoorsOnly",config.isFogOutdoorsOnly());n.put("options",config.getFogOptions());return n;}
    public static void restore(ServerPlayer p,CompoundTag n){
        if(n.isEmpty())return;
        p.getPersistentData().put(KEY,n.copy());
        NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(()->p),new S2CSetFogPresetPacket(n.getString("preset"),n.getFloat("r"),n.getFloat("g"),n.getFloat("b"),n.getFloat("near"),n.getFloat("far"),n.getBoolean("outdoorsOnly")).withOptions(n.getCompound("options")));
    }
    public static void apply(ServerPlayer p,CompoundTag config){String id=config.getString("arrivalFogPreset");if(id.isBlank())return;if(id.equals("@map")){p.getPersistentData().remove(KEY);restore(p,snapshot(p));return;}if(!PRESETS.contains(id)&&!id.equals("custom"))return;var n=sanitize(config.getCompound("arrivalFogSettings"));n.putString("preset",id);restore(p,n);}
    public static void reset(ServerPlayer p){p.getPersistentData().remove(KEY);restore(p,snapshot(p));p.getPersistentData().remove(KEY);}
}
