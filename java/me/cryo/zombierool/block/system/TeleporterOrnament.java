package me.cryo.zombierool.block.system;

import java.util.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;

/** Shared physical frame, floor anchor and moving shutter for the rendered ornament. */
public final class TeleporterOrnament {
    public static final double FLOOR=0, BOTTOM=.13, DOOR_HEIGHT=2.15;
    private TeleporterOrnament(){}
    public static boolean active(TeleporterSystem.Pad p){return p.config.getBoolean("ornament")&&!p.config.getBoolean("invisible")&&!p.role().equals("SWITCH")&&p.getBlockState().is(TeleporterSystem.PLATFORM.get());}
    public static double scale(TeleporterSystem.Pad p){return p.config.getDouble("ornamentScale");}
    public static double anchor(TeleporterSystem.Pad p){return FLOOR-BOTTOM*scale(p);}
    public static double desired(TeleporterSystem.Pad p){
        if(!p.hasPower())return 0;
        return p.config.getString("mode").equals("DER_RIESE")&&p.config.getInt("papLinks")>0&&p.getLevel() instanceof net.minecraft.server.level.ServerLevel level?TeleporterRegistry.get(level).packProgress(p.config.getInt("papLinks")):1;
    }
    public static double opening(TeleporterSystem.Pad p,float partial){
        if(p.getLevel()==null)return p.ornamentDoorTarget;
        double distance=Math.abs(p.ornamentDoorTarget-p.ornamentDoorFrom),elapsed=p.getLevel().getGameTime()+partial-p.ornamentDoorStarted;
        double t=Math.max(0,Math.min(1,elapsed/Math.max(1,40*distance)));
        return p.ornamentDoorFrom+(p.ornamentDoorTarget-p.ornamentDoorFrom)*t;
    }
    public static void updateDoor(TeleporterSystem.Pad p){
        if(!active(p)||!(p.getLevel() instanceof net.minecraft.server.level.ServerLevel level))return;
        double target=desired(p),current=opening(p,0);
        // Hold the shutter for occupants, including travelers arriving inside a closed frame.
        boolean occupied=target<1&&!level.getEntitiesOfClass(LivingEntity.class,worldBox(p,new AABB(-1.02,BOTTOM,-.9,1.02,2.28,.7)),e->{var local=localPosition(p,e);return e.isAlive()&&!e.isSpectator()&&Math.abs(local.x)<1.02&&local.z>-.9&&local.z<.7&&local.y>=BOTTOM-.1&&local.y<2.28;}).isEmpty();
        if(occupied)target=1;
        else if(current>target&&!level.getEntitiesOfClass(LivingEntity.class,worldBox(p,new AABB(-1.05,BOTTOM,.8,1.05,2.28,1.0)),e->e.isAlive()&&!e.isSpectator()).isEmpty())target=current;
        if(!p.ornamentDoorInitialized){p.ornamentDoorFrom=target;p.ornamentDoorTarget=target;p.ornamentDoorInitialized=true;p.ornamentDoorStarted=level.getGameTime();p.sync();}
        else if(Math.abs(target-p.ornamentDoorTarget)>1.0e-6){p.ornamentDoorFrom=current;p.ornamentDoorTarget=target;p.ornamentDoorStarted=level.getGameTime();p.sync();}
    }
    private static net.minecraft.world.phys.Vec3 localPosition(TeleporterSystem.Pad p,Entity e){
        double x=e.getX()-p.getBlockPos().getX()-.5,z=e.getZ()-p.getBlockPos().getZ()-.5,a=Math.toRadians(p.config.getDouble("ornamentYaw")),size=scale(p);
        return new net.minecraft.world.phys.Vec3((x*Math.cos(a)+z*Math.sin(a))/size,(e.getY()-p.getBlockPos().getY()-anchor(p))/size,(-x*Math.sin(a)+z*Math.cos(a))/size);
    }
    public static Iterable<VoxelShape> collisions(Level level,Entity entity,AABB query,Iterable<VoxelShape> original){
        if(entity!=null&&entity.noPhysics)return original;
        List<VoxelShape> extra=new ArrayList<>();
        for(var p:TeleporterSystem.loaded(level)){
            if(p.isRemoved()||!active(p)||!p.getRenderBoundingBox().intersects(query))continue;
            for(AABB box:frame(p))if(box.intersects(query))extra.add(Shapes.create(box));
            double height=DOOR_HEIGHT*(1-opening(p,0));
            if(height>1.0e-5)for(AABB box:pieces(p,new AABB(-1.02,BOTTOM,.83,1.02,BOTTOM+height,.95)))if(box.intersects(query))extra.add(Shapes.create(box));
        }
        return extra.isEmpty()?original:com.google.common.collect.Iterables.concat(original,extra);
    }
    public static List<AABB> frame(TeleporterSystem.Pad p){
        double yaw=p.config.getDouble("ornamentYaw"),size=scale(p);
        if(p.ornamentCollisionBoxes!=null&&p.ornamentCollisionYaw==yaw&&p.ornamentCollisionScale==size)return p.ornamentCollisionBoxes;
        var boxes=new ArrayList<AABB>();
        for(AABB local:List.of(new AABB(-1.2,BOTTOM,-1.15,1.2,2.21,-.93),new AABB(-1.26,BOTTOM,-1.05,-1.02,2.33,.8),new AABB(1.02,BOTTOM,-1.05,1.26,2.33,.8),new AABB(-1.2,2.28,-1.2,1.2,3.44,1.2),new AABB(-.43,5.42,-.43,.43,6.26,.43),new AABB(-.18,3.44,-.18,.18,5.19,.18)))boxes.addAll(pieces(p,local));
        for(int x:new int[]{-1,1})for(int z:new int[]{-1,1})for(int i=0;i<12;i++){
            double t=(i+.5)/12.0,c=.8+(.34-.8)*t,y=3.45+2.03*i/12;
            boxes.addAll(pieces(p,new AABB(x*c-.09,y,z*c-.09,x*c+.09,y+2.03/12+.02,z*c+.09)));
        }
        p.ornamentCollisionYaw=yaw;p.ornamentCollisionScale=size;p.ornamentCollisionBoxes=List.copyOf(boxes);return p.ornamentCollisionBoxes;
    }
    private static List<AABB> pieces(TeleporterSystem.Pad p,AABB local){
        // Thin stair-stepped voxels retain a hollow entrance at arbitrary rotations.
        boolean cardinal=Math.abs(Math.IEEEremainder(p.config.getDouble("ornamentYaw"),90))<1.0e-6;
        int nx=cardinal?1:Math.max(1,(int)Math.ceil(local.getXsize()/.125)),nz=cardinal?1:Math.max(1,(int)Math.ceil(local.getZsize()/.125));
        var result=new ArrayList<AABB>(nx*nz);
        for(int x=0;x<nx;x++)for(int z=0;z<nz;z++)result.add(worldBox(p,new AABB(local.minX+local.getXsize()*x/nx,local.minY,local.minZ+local.getZsize()*z/nz,local.minX+local.getXsize()*(x+1)/nx,local.maxY,local.minZ+local.getZsize()*(z+1)/nz)));
        return result;
    }
    public static AABB worldBox(TeleporterSystem.Pad p,AABB local){
        double a=Math.toRadians(p.config.getDouble("ornamentYaw")),c=Math.cos(a),s=Math.sin(a),size=scale(p),x0=Double.POSITIVE_INFINITY,z0=x0,x1=Double.NEGATIVE_INFINITY,z1=x1;
        for(double x:new double[]{local.minX,local.maxX})for(double z:new double[]{local.minZ,local.maxZ}){double rx=(x*c-z*s)*size,rz=(x*s+z*c)*size;x0=Math.min(x0,rx);x1=Math.max(x1,rx);z0=Math.min(z0,rz);z1=Math.max(z1,rz);}
        var pos=p.getBlockPos();return new AABB(pos.getX()+.5+x0,pos.getY()+anchor(p)+local.minY*size,pos.getZ()+.5+z0,pos.getX()+.5+x1,pos.getY()+anchor(p)+local.maxY*size,pos.getZ()+.5+z1);
    }
}
