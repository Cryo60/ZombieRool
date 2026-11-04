package me.cryo.zombierool.event;

import me.cryo.zombierool.util.PlayerVoiceManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import me.cryo.zombierool.ZombieroolMod;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import java.util.List;
import java.util.Optional;

@Mod.EventBusSubscriber(modid = ZombieroolMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonWeaponEventHandler {

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        
        LivingEntity killedEntity = event.getEntity();
        Entity eventKiller = event.getSource().getEntity(); 
        
        if (eventKiller instanceof Player player) {
            if (killedEntity instanceof me.cryo.zombierool.entity.AbstractZombieRoolEntity || killedEntity instanceof me.cryo.zombierool.entity.DummyEntity) {
                PlayerVoiceManager.playKillConfirmedSound(player, player.level());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.side.isServer() && event.player != null) {
            PlayerVoiceManager.checkAndPlayReloadingSoundOnTick(event.player);
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();

         ItemStack stack = event.getItemStack();
        if(stack.getItem() instanceof SwordItem&&!player.isCreative()&&me.cryo.zombierool.gameplay.VanillaSwordCombat.permeable(event.getLevel().getBlockState(event.getPos()))){
            event.setCanceled(true);
            if(player instanceof net.minecraft.server.level.ServerPlayer server)me.cryo.zombierool.gameplay.VanillaSwordCombat.attack(server);
            return;
        }
        if(stack.getItem() instanceof me.cryo.zombierool.core.system.WeaponImplementations.MeleeWeaponItem){event.setCanceled(true);if(player instanceof net.minecraft.server.level.ServerPlayer server)me.cryo.zombierool.gameplay.MeleeCombat.request(server,false);return;}
        if(!event.getLevel().isClientSide()&&(stack.getItem() instanceof me.cryo.zombierool.item.BowieKnifeItem||stack.getItem() instanceof me.cryo.zombierool.item.ScarletWeaponItem knife&&java.util.Set.of("knife","dagger").contains(knife.kind()))){var p=event.getPos();me.cryo.zombierool.scripting.LuaScriptManager.callEvent("OnBlockKnifed",player.getUUID().toString(),p.getX(),p.getY(),p.getZ());}
        
        if (stack.getItem() instanceof SwordItem ||
            stack.getItem() instanceof AxeItem ||
            stack.getItem() instanceof me.cryo.zombierool.core.system.WeaponImplementations.MeleeWeaponItem) {
            
            BlockState state = event.getLevel().getBlockState(event.getPos());
            if (state.getBlock() instanceof me.cryo.zombierool.block.system.DefenseDoorSystem.BaseDefenseDoor ||
                state.getBlock() instanceof me.cryo.zombierool.block.system.ObstacleDoorSystem.ObstacleDoorBlock) {
                
                event.setCanceled(true); 
                
                if (!event.getLevel().isClientSide()) {
                    double reach = player.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get());
                    Vec3 start = player.getEyePosition(1.0F);
                    Vec3 look = player.getViewVector(1.0F);
                    Vec3 end = start.add(look.scale(reach));
                    
                    AABB searchBox = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0);
                    List<LivingEntity> entities = player.level().getEntitiesOfClass(
                        LivingEntity.class, searchBox,
                        e -> e != player && !e.isSpectator() && e.isAlive() && e.isPickable()
                    );
                    
                    LivingEntity target = null;
                    double minDistance = Double.MAX_VALUE;
                    
                    for (LivingEntity e : entities) {
                        AABB bbox = e.getBoundingBox().inflate(e.getPickRadius());
                        Optional<Vec3> clip = bbox.clip(start, end);
                        if (clip.isPresent() || bbox.contains(start)) {
                            double dist = start.distanceTo(clip.orElse(start));
                            if (dist < minDistance) {
                                target = e;
                                minDistance = dist;
                            }
                        }
                    }
                    
                    if (target != null) {
                        player.attack(target);
                        player.resetAttackStrengthTicker();
                    }
                }
            }
        }
    }
}
