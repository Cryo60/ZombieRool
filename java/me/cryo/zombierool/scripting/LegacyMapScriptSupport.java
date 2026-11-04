package me.cryo.zombierool.scripting;

import java.util.UUID;
import me.cryo.zombierool.gameplay.PerksManager;
import me.cryo.zombierool.player.PlayerDownManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.luaj.vm2.*;
import org.luaj.vm2.lib.VarArgFunction;

/** Native implementations of old map helpers. Never exposes Java objects to Lua. */
public final class LegacyMapScriptSupport {
    private LegacyMapScriptSupport() {}
    private interface Body { Varargs call(Varargs args); }
    private static void replace(Globals g,String name,Body body){
        if(g.get(name).isfunction())g.set(name,new VarArgFunction(){@Override public Varargs invoke(Varargs args){return ((LuaSandbox.Budget)g.debuglib).nativeCall(()->body.call(args));}});
    }
    private static ServerPlayer player(ServerLevel level,LuaValue id){
        try{var p=level.getServer().getPlayerList().getPlayer(UUID.fromString(id.checkjstring()));return p!=null&&p.serverLevel()==level?p:null;}
        catch(IllegalArgumentException|LuaError ignored){return null;}
    }
    public static void install(Globals g,ServerLevel level){
        // Detect the legacy helper families by their companion functions and state.
        // Current map callbacks, timers and local quest state remain in the original Lua chunk.
        if(g.get("LOW_HEALTH_loadGameClass").isfunction()&&g.get("LOW_HEALTH_BORDER_STATE").istable()){
            replace(g,"LOW_HEALTH_setRedBorder",a->{var p=player(level,a.arg1());if(p==null)return LuaValue.FALSE;
                var border=level.getWorldBorder();
                if(a.arg(2).checkboolean()){border=new net.minecraft.world.level.border.WorldBorder();border.setWarningBlocks(2_000_000_000);}
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetBorderWarningDistancePacket(border));return LuaValue.TRUE;
            });
        }
        if(!g.get("ZR_getJavaPlayerContext").isfunction()||!g.get("ELYTRA_PERK_IDS").istable())return;
        replace(g,"protectElytraPlayerFromFallDamage",a->{var p=player(level,a.arg1());if(p!=null)p.fallDistance=0;return LuaValue.NONE;});
        replace(g,"isElytraAboutToCrossLowLimit",a->{double y=a.arg(2).checkdouble(),limit=g.get("ELYTRA_MIN_Y").checkdouble();var p=player(level,a.arg1());
            return LuaValue.valueOf(y<=limit||p!=null&&p.getDeltaMovement().y<0&&y+p.getDeltaMovement().y*g.get("ELYTRA_LOW_Y_LOOKAHEAD_TICKS").checkdouble()<=limit);
        });
        replace(g,"resetElytraPlayerMovement",a->{var p=player(level,a.arg1());if(p!=null){p.stopFallFlying();p.setDeltaMovement(0,0,0);p.fallDistance=0;p.hurtMarked=true;}return LuaValue.NONE;});
        replace(g,"snapshotElytraPerks",a->{var p=player(level,a.arg1());var saved=new LuaTable();var counts=new LuaTable();var ids=g.get("ELYTRA_PERK_IDS").checktable();
            if(p!=null)for(int i=1;i<=ids.length();i++){String id=ids.get(i).checkjstring();var perk=PerksManager.ALL_PERKS.get(id);
                if(perk!=null&&perk.getAssociatedEffect()!=null&&p.hasEffect(perk.getAssociatedEffect()))saved.set(id,LuaValue.TRUE);
                counts.set(id,PerksManager.getCurrentPerkPurchases(id,p));
            }
            g.set("elytraSavedPerks",saved);g.set("elytraSavedPerkPurchases",counts);return LuaValue.NONE;
        });
        replace(g,"restoreElytraPerksOfficial",a->{var p=player(level,a.arg1());if(p==null)return LuaValue.NONE;
            var saved=a.arg(2).checktable();var counts=a.arg(3).checktable();var ids=g.get("ELYTRA_PERK_IDS").checktable();
            for(int i=1;i<=ids.length();i++){String id=ids.get(i).checkjstring();if(saved.get(id).toboolean()){
                var perk=PerksManager.ALL_PERKS.get(id);if(perk==null)continue;
                perk.applyEffect(p);
                p.getCapability(me.cryo.zombierool.core.capability.ZombieCapabilitySystem.Provider.PLAYER_DATA).ifPresent(cap->{cap.setPerkPurchases(id,Math.max(0,counts.get(id).optint(0)));cap.sync(p);});
            }}return LuaValue.NONE;
        });
        replace(g,"removeTemporaryElytraQuickRevive",a->{
            if(g.get("elytraTemporaryQuickRevive").toboolean()){var p=player(level,g.get("elytraChallengePlayerUUID"));var perk=PerksManager.ALL_PERKS.get("quick_revive");if(p!=null&&perk!=null)p.removeEffect(perk.getAssociatedEffect());}
            g.set("elytraTemporaryQuickRevive",LuaValue.FALSE);return LuaValue.NONE;
        });
        replace(g,"ensureElytraSoloDownProtection",a->{var id=g.get("elytraChallengePlayerUUID");var p=player(level,id);
            if(p!=null&&!g.get("elytraSavedPerks").get("quick_revive").toboolean()&&level.getServer().getPlayerList().getPlayerCount()==1){
                var perk=PerksManager.ALL_PERKS.get("quick_revive");if(perk!=null){perk.applyEffect(p);g.set("elytraTemporaryQuickRevive",LuaValue.TRUE);}
            }return LuaValue.NONE;
        });
        replace(g,"reviveElytraPlayerPreservingLoadout",a->{var p=player(level,a.arg1());if(p==null)return LuaValue.FALSE;
            if(PlayerDownManager.isPlayerDown(p.getUUID())&&!PlayerDownManager.reviveFromScript(p))return LuaValue.FALSE;
            g.get("scheduleElytraPerkRestore").call(a.arg1());return LuaValue.TRUE;
        });
        LuaScriptManager.log("Legacy map health/elytra helpers use native gameplay support.");
    }
}
