package me.cryo.zombierool.mixins;

import com.mojang.blaze3d.vertex.*;
import me.cryo.zombierool.client.DefenseProximityTransparency;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRenderDispatcher.class)
public abstract class DefenseFadeMixin {
    @Inject(method="renderBatched(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;Lnet/minecraftforge/client/model/data/ModelData;Lnet/minecraft/client/renderer/RenderType;)V",at=@At("HEAD"),cancellable=true,remap=false)
    private void zr$hideFadedDefense(BlockState state,BlockPos pos,BlockAndTintGetter level,PoseStack pose,VertexConsumer vertices,boolean sides,RandomSource random,ModelData data,RenderType type,CallbackInfo callback){if(DefenseProximityTransparency.hidden(pos))callback.cancel();}
}
