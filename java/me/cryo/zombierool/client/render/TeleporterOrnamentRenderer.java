package me.cryo.zombierool.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.cryo.zombierool.block.system.TeleporterSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Cuboid chamber, coil tower and diagonal insulators aligned with the existing 3x3 platform. */
@Mod.EventBusSubscriber(modid="zombierool",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class TeleporterOrnamentRenderer implements BlockEntityRenderer<TeleporterSystem.Pad> {
    public TeleporterOrnamentRenderer(BlockEntityRendererProvider.Context context){}
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event){event.registerBlockEntityRenderer(TeleporterSystem.TYPE.get(),TeleporterOrnamentRenderer::new);}
    @Override public boolean shouldRenderOffScreen(TeleporterSystem.Pad pad){return true;}
    @Override public void render(TeleporterSystem.Pad pad,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(!me.cryo.zombierool.block.system.TeleporterOrnament.active(pad))return;
        pose.pushPose();pose.translate(.5,me.cryo.zombierool.block.system.TeleporterOrnament.anchor(pad),.5);pose.mulPose(Axis.YP.rotationDegrees((float)-pad.config.getDouble("ornamentYaw")));
        float size=(float)pad.config.getDouble("ornamentScale");pose.scale(size,size,size);
        // Open lower chamber; stepped metalwork keeps the 3x3 entrance usable.
        box(pose,buffers,Blocks.POLISHED_DEEPSLATE,-1.2,.13,-1.15,2.4,2.08,.22,light,overlay);
        for(int side:new int[]{-1,1}){
            double x=side*1.14;
            box(pose,buffers,Blocks.IRON_BLOCK,x-.12,.13,-1.05,.24,2.2,1.85,light,overlay);
            box(pose,buffers,Blocks.POLISHED_DEEPSLATE,x-.24,.13,.35,.48,.17,.5,light,overlay);
            box(pose,buffers,Blocks.POLISHED_DEEPSLATE,x-.17,.22,.43,.34,1.85,.34,light,overlay);
            for(int i=0;i<8;i++)box(pose,buffers,Blocks.CUT_COPPER,x-.24,.3+i*.23,.35,.48,.07,.5,light,overlay);
        }
        // Rear wall paneling, bolts and three green status lamps.
        for(int x=0;x<5;x++)for(int y=0;y<3;y++){
            box(pose,buffers,Blocks.IRON_BLOCK,-1.03+x*.42,.31+y*.55,-.91,.38,.49,.045,light,overlay);
            box(pose,buffers,Blocks.NETHERITE_BLOCK,-.89+x*.42,.48+y*.55,-.85,.055,.055,.04,light,overlay);
        }
        box(pose,buffers,Blocks.NETHERITE_BLOCK,-.43,2.0,-.98,.86,.28,.3,light,overlay);
        for(int i=0;i<3;i++)box(pose,buffers,Blocks.EMERALD_BLOCK,-.28+i*.23,2.07,-.66,.13,.12,.045,0xF000F0,overlay);
        // Heavy upper housing and ribbed collars, above the player's head.
        box(pose,buffers,Blocks.POLISHED_DEEPSLATE,-1.13,2.28,-1.13,2.26,1.16,2.26,light,overlay);
        box(pose,buffers,Blocks.IRON_BLOCK,-.94,2.45,-1.18,1.88,.8,.075,light,overlay);
        box(pose,buffers,Blocks.NETHERITE_BLOCK,-.5,2.62,1.135,1,.46,.045,light,overlay);
        box(pose,buffers,Blocks.CUT_COPPER,-.09,2.67,1.19,.18,.36,.035,light,overlay);
        for(double y:new double[]{2.28,2.39,3.25,3.36})ring(pose,buffers,Blocks.IRON_BLOCK,1.18,y,.07,light,overlay);
        // Side-mounted red canister and its brass retaining straps.
        box(pose,buffers,Blocks.RED_CONCRETE,1.17,2.45,-.36,.34,.91,.34,light,overlay);
        for(double y:new double[]{2.48,3.05})box(pose,buffers,Blocks.CUT_COPPER,1.14,y,-.39,.4,.07,.4,light,overlay);
        // Tapered tower surrounding the exposed violet core.
        box(pose,buffers,Blocks.PURPUR_PILLAR,-.18,3.44,-.18,.36,1.75,.36,0xD000D0,overlay);
        for(int i=0;i<12;i++)ring(pose,buffers,Blocks.PURPUR_BLOCK,.29,3.52+i*.13,.04,0xD000D0,overlay);
        for(int x:new int[]{-1,1})for(int z:new int[]{-1,1}){
            beam(pose,buffers,Blocks.POLISHED_DEEPSLATE,new net.minecraft.world.phys.Vec3(x*.8,3.45,z*.8),new net.minecraft.world.phys.Vec3(x*.34,5.48,z*.34),.16,light,overlay);
            insulator(pose,buffers,x,z,light,overlay);
        }
        box(pose,buffers,Blocks.NETHERITE_BLOCK,-.43,5.42,-.43,.86,.84,.86,light,overlay);
        for(int i=0;i<4;i++)ring(pose,buffers,Blocks.IRON_BLOCK,.65,5.48+i*.22,.09,light,overlay);
        double drop=2.15*me.cryo.zombierool.block.system.TeleporterOrnament.opening(pad,partial);
        for(int i=0;i<10;i++){
            double low=.13+i*.215-drop,high=low+.215;
            if(high<=.13)continue;low=Math.max(.13,low);
            box(pose,buffers,i%2==0?Blocks.IRON_BLOCK:Blocks.POLISHED_DEEPSLATE,-1.02,low,.83,2.04,high-low,.12,light,overlay);
        }
        pose.popPose();
    }
    private static void ring(PoseStack pose,MultiBufferSource buffers,Block material,double radius,double y,double height,int light,int overlay){
        for(int i=0;i<8;i++){double a=(i+.5)*Math.PI/4;pose.pushPose();pose.translate(Math.cos(a)*radius,y,Math.sin(a)*radius);pose.mulPose(Axis.YP.rotationDegrees((float)(90-a*180/Math.PI)));box(pose,buffers,material,-radius*.42,0,-.06,radius*.84,height,.12,light,overlay);pose.popPose();}
    }
    private static void beam(PoseStack pose,MultiBufferSource buffers,Block material,net.minecraft.world.phys.Vec3 from,net.minecraft.world.phys.Vec3 to,double width,int light,int overlay){
        var delta=to.subtract(from);var unit=delta.normalize();pose.pushPose();pose.translate(from.x,from.y,from.z);pose.mulPose(new org.joml.Quaternionf().rotationTo(0,1,0,(float)unit.x,(float)unit.y,(float)unit.z));box(pose,buffers,material,-width/2,0,-width/2,width,delta.length(),width,light,overlay);pose.popPose();
    }
    private static void insulator(PoseStack pose,MultiBufferSource buffers,int x,int z,int light,int overlay){
        var direction=new net.minecraft.world.phys.Vec3(x*.58,.64,z*.58).normalize();pose.pushPose();pose.translate(x*.69,3.49,z*.69);pose.mulPose(new org.joml.Quaternionf().rotationTo(0,1,0,(float)direction.x,(float)direction.y,(float)direction.z));
        box(pose,buffers,Blocks.CUT_COPPER,-.17,0,-.17,.34,.2,.34,light,overlay);
        box(pose,buffers,Blocks.IRON_BLOCK,-.035,.13,-.035,.07,1.04,.07,light,overlay);
        for(int i=0;i<7;i++){double width=.34-i*.032;box(pose,buffers,Blocks.NETHERITE_BLOCK,-width/2,.2+i*.1,-width/2,width,.065,width,light,overlay);}
        box(pose,buffers,Blocks.IRON_BLOCK,-.07,1.16,-.07,.14,.14,.14,light,overlay);pose.popPose();
    }
    private static void box(PoseStack pose,MultiBufferSource buffers,Block block,double x,double y,double z,double w,double h,double d,int light,int overlay){pose.pushPose();pose.translate(x,y,z);pose.scale((float)w,(float)h,(float)d);Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(),pose,buffers,light,overlay);pose.popPose();}
}
