package me.cryo.zombierool.client;

import me.cryo.zombierool.gameplay.VanillaSwordCombat;
import me.cryo.zombierool.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="zombierool",value=Dist.CLIENT)
public final class VanillaSwordClient {
    /** Also works in Adventure mode, where Minecraft sends no block-destruction packet. */
    public static boolean attack(){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null||mc.screen!=null||mc.player.isCreative()||mc.player.isSpectator()
                ||!(mc.player.getMainHandItem().getItem() instanceof SwordItem)||!(mc.hitResult instanceof BlockHitResult hit)
                ||!VanillaSwordCombat.permeable(mc.level.getBlockState(hit.getBlockPos())))return false;
        NetworkHandler.INSTANCE.sendToServer(new VanillaSwordCombat.Request());
        mc.player.resetAttackStrengthTicker();return true;
    }
    @SubscribeEvent public static void input(InputEvent.InteractionKeyMappingTriggered event){
        if(event.isAttack()&&attack()){event.setCanceled(true);event.setSwingHand(true);}
    }
}
