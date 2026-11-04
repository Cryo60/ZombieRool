package me.cryo.zombierool.gameplay;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

/** A normal Minecraft sword attack whose selection trace can pass map defenses. */
public final class VanillaSwordCombat {
    private static final String LAST_ATTACK="zr_defense_sword_tick";
    public static boolean permeable(BlockState state){
        return state.getBlock() instanceof me.cryo.zombierool.block.system.DefenseDoorSystem.BaseDefenseDoor
            ||state.getBlock() instanceof me.cryo.zombierool.block.system.ObstacleDoorSystem.ObstacleDoorBlock
            ||me.cryo.zombierool.block.system.DefenseWallSystem.bulletsPass(state);
    }
    public static boolean attack(ServerPlayer player){
        if(player==null||player.isCreative()||!(player.getMainHandItem().getItem() instanceof SwordItem)||!MeleeCombat.allowed(player))return false;
        double reach=player.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get());
        if(!Double.isFinite(reach)||reach<=0)return false;
        reach=Math.min(6,reach);Vec3 start=player.getEyePosition(),end=start.add(player.getLookAngle().scale(reach));
        var barrier=player.level().clip(new ClipContext(start,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
        if(barrier.getType()!=HitResult.Type.BLOCK||!permeable(player.level().getBlockState(barrier.getBlockPos())))return false;
        long now=player.level().getGameTime();var data=player.getPersistentData();
        if(data.contains(LAST_ATTACK)&&data.getLong(LAST_ATTACK)==now)return false;
        data.putLong(LAST_ATTACK,now);
        LivingEntity target=null;double distance=reach*reach;
        for(var candidate:player.level().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(1),e->e!=player&&e.isAlive()&&!e.isSpectator()&&e.isPickable())){
            var box=candidate.getBoundingBox().inflate(candidate.getPickRadius());
            var hit=box.clip(start,end);if(hit.isEmpty()&&!box.contains(start))continue;
            Vec3 point=hit.orElse(start);double d=start.distanceToSqr(point);
            if(d<distance&&MeleeTrace.clear(player.level(),start,point)){target=candidate;distance=d;}
        }
        if(target==null)return false;
        // Minecraft applies attack cooldown, enchantments, critical hits and durability.
        player.attack(target);return true;
    }
    public record Request(){
        public static void encode(Request m,FriendlyByteBuf b){}
        public static Request decode(FriendlyByteBuf b){return new Request();}
        public static void handle(Request m,Supplier<NetworkEvent.Context> c){c.get().enqueueWork(()->attack(c.get().getSender()));c.get().setPacketHandled(true);}
    }
    public static void register(SimpleChannel channel,int id){channel.registerMessage(id,Request.class,Request::encode,Request::decode,Request::handle,Optional.of(NetworkDirection.PLAY_TO_SERVER));}
}
