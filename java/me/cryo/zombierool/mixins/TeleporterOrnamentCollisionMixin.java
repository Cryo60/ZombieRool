package me.cryo.zombierool.mixins;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import java.util.*;

@Mixin(Entity.class)
public abstract class TeleporterOrnamentCollisionMixin {
    @ModifyVariable(method="collideBoundingBox",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private static List<VoxelShape> zr$ornamentCollisions(List<VoxelShape> original,Entity entity,Vec3 movement,AABB box,Level level,List<VoxelShape> ignored){
        List<VoxelShape> combined=null;
        for(var shape:me.cryo.zombierool.block.system.TeleporterOrnament.collisions(level,entity,box.expandTowards(movement),List.of())){
            if(combined==null)combined=new ArrayList<>(original);combined.add(shape);
        }
        return combined==null?original:combined;
    }
}
