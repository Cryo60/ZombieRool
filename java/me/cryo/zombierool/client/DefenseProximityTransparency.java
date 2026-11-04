package me.cryo.zombierool.client;

import java.util.*;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.cryo.zombierool.block.system.DefenseDoorSystem;
import me.cryo.zombierool.gameplay.WaveManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="zombierool",value=Dist.CLIENT)
public final class DefenseProximityTransparency {
    private static final Map<BlockPos,Integer> NEAR=new HashMap<>();
    private static volatile Set<BlockPos> faded=Set.of();
    private static ClientLevel world;
    public static boolean hidden(BlockPos pos){return faded.contains(pos);}
    private static boolean defense(BlockState state){
        if(state.getBlock() instanceof me.cryo.zombierool.block.system.GlassDefenseDoorBlock
                &&!state.getValue(me.cryo.zombierool.block.system.GlassDefenseDoorBlock.BREACHED))return false;
        return state.getBlock() instanceof DefenseDoorSystem.BaseDefenseDoor;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
        if(world!=mc.level){NEAR.clear();faded=Set.of();world=mc.level;}
        boolean running=WaveManager.isGameRunning();
        if(mc.isPaused()&&running)return;
        var next=new HashSet<BlockPos>();var nearby=new HashSet<BlockPos>();
        if(running&&world!=null&&mc.player!=null&&!mc.player.isSpectator()){
            var center=mc.player.blockPosition();var visited=new HashSet<BlockPos>();
            for(var cursor:BlockPos.betweenClosed(center.offset(-4,-3,-4),center.offset(4,4,4))){
                if(!world.hasChunkAt(cursor))continue;var state=world.getBlockState(cursor);if(!defense(state))continue;
                BlockPos root=root(cursor,state);if(!visited.add(root)||!world.hasChunkAt(root))continue;
                var main=world.getBlockState(root);var box=bounds(root,main);if(!defense(main)||box.distanceToSqr(mc.player.position())>2.25||!lookingToward(mc.player.getEyePosition(),mc.player.getViewVector(1),box))continue;
                nearby.add(root);int ticks=NEAR.merge(root,1,(x,y)->Math.min(40,x+y));
                if(ticks>=40)addParts(root,main,next);
            }
        }
        NEAR.keySet().retainAll(nearby);
        if(!next.equals(faded)){
            var previous=faded;var changed=new HashSet<>(previous);changed.addAll(next);faded=Set.copyOf(next);
            if(world!=null)for(var pos:changed)if(previous.contains(pos)!=next.contains(pos))mc.levelRenderer.setBlocksDirty(pos.getX(),pos.getY(),pos.getZ(),pos.getX(),pos.getY(),pos.getZ());
        }
    }
    private static BlockPos root(BlockPos pos,BlockState state){
        if(state.getBlock() instanceof DefenseDoorSystem.BaseDefenseDoor&&state.getValue(net.minecraft.world.level.block.DoorBlock.HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)return pos.below().immutable();
        return pos.immutable();
    }
    public static boolean lookingToward(net.minecraft.world.phys.Vec3 eye,net.minecraft.world.phys.Vec3 direction,net.minecraft.world.phys.AABB box){
        // A narrow viewing cone also works while standing directly against the door.
        var target=new net.minecraft.world.phys.Vec3(Math.max(box.minX,Math.min(box.maxX,eye.x)),Math.max(box.minY,Math.min(box.maxY,eye.y)),Math.max(box.minZ,Math.min(box.maxZ,eye.z)));
        var delta=target.subtract(eye);
        if(delta.lengthSqr()<1.0e-6)delta=box.getCenter().subtract(eye);
        return delta.lengthSqr()<1.0e-6||direction.normalize().dot(delta.normalize())>=.5;
    }
    private static net.minecraft.world.phys.AABB bounds(BlockPos root,BlockState state){
        var box=new net.minecraft.world.phys.AABB(root);
        return box.expandTowards(0,1,0);
    }
    private static void addParts(BlockPos root,BlockState main,Set<BlockPos> output){
        addPart(root,root,output);addPart(root.above(),root,output);
    }
    private static void addPart(BlockPos pos,BlockPos expectedRoot,Set<BlockPos> output){
        if(!world.hasChunkAt(pos))return;var state=world.getBlockState(pos);
        if(defense(state)&&root(pos,state).equals(expectedRoot))output.add(pos.immutable());
    }
    public static MultiBufferSource translucent(MultiBufferSource source){
        var layer=RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
        return ignored->new Alpha(source.getBuffer(layer));
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent event){
        if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||world==null||faded.isEmpty())return;
        var mc=Minecraft.getInstance();if(mc.level!=world)return;
        var pose=event.getPoseStack();var camera=event.getCamera().getPosition();var buffers=mc.renderBuffers().bufferSource();
        var layer=RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
        MultiBufferSource transparent=translucent(buffers);
        for(var pos:faded){
            BlockState state=world.getBlockState(pos);
            if(!defense(state)||state.getRenderShape()!=net.minecraft.world.level.block.RenderShape.MODEL)continue;
            pose.pushPose();pose.translate(pos.getX()-camera.x,pos.getY()-camera.y,pos.getZ()-camera.z);
            var be=world.getBlockEntity(pos);
            mc.getBlockRenderer().renderSingleBlock(state,pose,transparent,LevelRenderer.getLightColor(world,pos),OverlayTexture.NO_OVERLAY,
                be==null?net.minecraftforge.client.model.data.ModelData.EMPTY:be.getModelData(),layer);
            pose.popPose();
        }
        buffers.endBatch(layer);
    }
    private record Alpha(VertexConsumer delegate) implements VertexConsumer {
        @Override public VertexConsumer vertex(double x,double y,double z){delegate.vertex(x,y,z);return this;}
        @Override public VertexConsumer color(int r,int g,int b,int a){delegate.color(r,g,b,Math.round(a*.22f));return this;}
        @Override public VertexConsumer uv(float u,float v){delegate.uv(u,v);return this;}
        @Override public VertexConsumer overlayCoords(int u,int v){delegate.overlayCoords(u,v);return this;}
        @Override public VertexConsumer uv2(int u,int v){delegate.uv2(u,v);return this;}
        @Override public VertexConsumer normal(float x,float y,float z){delegate.normal(x,y,z);return this;}
        @Override public void endVertex(){delegate.endVertex();}
        @Override public void defaultColor(int r,int g,int b,int a){delegate.defaultColor(r,g,b,Math.round(a*.22f));}
        @Override public void unsetDefaultColor(){delegate.unsetDefaultColor();}
    }
}
