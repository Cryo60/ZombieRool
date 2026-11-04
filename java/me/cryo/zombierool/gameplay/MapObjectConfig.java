package me.cryo.zombierool.gameplay;

import java.util.Optional;
import java.util.function.Supplier;
import me.cryo.zombierool.block.system.*;
import me.cryo.zombierool.network.NetworkHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

/** Shared authoring options. IDs are stable, automatic and unique within a dimension. */
@Mod.EventBusSubscriber(modid="zombierool")
public final class MapObjectConfig {
    public static BlockPos root(Level level,BlockPos pos) {
        var state=level.getBlockState(pos);
        if(state.getBlock() instanceof DefenseWallSystem.DefenseWallDummyBlock dummy)return dummy.getMainPos(pos,state);
        if(state.getBlock() instanceof MysteryBoxSystem.MysteryBoxBlock && state.getValue(MysteryBoxSystem.MysteryBoxBlock.PART))
            return MysteryBoxManager.getOppositeOtherPartPos(pos,state.getValue(MysteryBoxSystem.MysteryBoxBlock.FACING));
        if(state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF)
                && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)pos=pos.below();
        return BlockPowerSettings.root(level,pos);
    }
    public static String id(Level level,BlockPos pos) {
        pos=root(level,pos);
        String type=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos).getBlock()).getPath();
        return type+"_"+pos.getX()+"_"+pos.getY()+"_"+pos.getZ();
    }
    public static boolean supported(Level level,BlockPos pos) {
        var be=level.getBlockEntity(root(level,pos));
        return be instanceof MysteryBoxSystem.MysteryBoxBlockEntity || be instanceof PackAPunchSystem.PackAPunchBlockEntity
            || be instanceof PerksSystem.PerksAColaBlockEntity || be instanceof ObstacleDoorSystem.ObstacleDoorBlockEntity
            || be instanceof MapDeviceSystem.Device || be instanceof DefenseDoorSystem.DefenseDoorBlockEntity
            || be instanceof DefenseWallSystem.DefenseWallBlockEntity || be instanceof DefenseWallSystem.DefenseWallDummyBlockEntity;
    }
    private static boolean allowed(ServerPlayer player,BlockPos pos) {
        return player!=null && player.isCreative() && player.hasPermissions(2) && player.serverLevel().hasChunkAt(pos)
            && player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos))<=64 && supported(player.level(),pos);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void interact(PlayerInteractEvent.RightClickBlock event) {
        if(!event.getEntity().isCreative() || event.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND)return;
        var block=event.getLevel().getBlockState(event.getPos()).getBlock();
        if(!(block instanceof MysteryBoxSystem.MysteryBoxBlock || block instanceof PackAPunchSystem.PackAPunchBlock)
                && !(event.getEntity().isShiftKeyDown() && supported(event.getLevel(),event.getPos())))return;
        event.setCanceled(true);event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        if(event.getEntity() instanceof ServerPlayer player && allowed(player,event.getPos()))open(player,event.getPos());
    }
    public static void request(BlockPos pos) { NetworkHandler.INSTANCE.sendToServer(new Request(pos)); }
    public static void open(ServerPlayer player,BlockPos pos) {
        pos=root(player.level(),pos);BlockEntity be=player.level().getBlockEntity(pos);var n=new CompoundTag();
        n.putString("id",id(player.level(),pos));
        if(be instanceof MysteryBoxSystem.MysteryBoxBlockEntity box){n.putInt("price",box.getConfiguredPrice());n.putBoolean("box",true);n.putBoolean("first",pos.equals(MysteryBoxManager.get(player.serverLevel()).firstLocation));n.putBoolean("excludedFirst",MysteryBoxManager.get(player.serverLevel()).isFirstLocationExcluded(pos));}
        else if(be instanceof PackAPunchSystem.PackAPunchBlockEntity pap)n.putInt("price",pap.getPrice());
        else if(be instanceof PerksSystem.PerksAColaBlockEntity perk)n.putInt("price",perk.getSavedPrice());
        // Obstacles keep their grouped price/channel editor; traps keep their timing editor.
        n.putBoolean("power",BlockPowerSettings.configurable(player.level(),pos));
        NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(()->player),new Open(pos,n));
    }
    public record Request(BlockPos pos) {
        public static void encode(Request m,FriendlyByteBuf b){b.writeBlockPos(m.pos);}
        public static Request decode(FriendlyByteBuf b){return new Request(b.readBlockPos());}
        public static void handle(Request m,Supplier<NetworkEvent.Context> c){c.get().enqueueWork(()->{var p=c.get().getSender();if(allowed(p,m.pos))open(p,m.pos);});c.get().setPacketHandled(true);}
    }
    public record Open(BlockPos pos,CompoundTag data) {
        public static void encode(Open m,FriendlyByteBuf b){b.writeBlockPos(m.pos);b.writeNbt(m.data);}
        public static Open decode(FriendlyByteBuf b){return new Open(b.readBlockPos(),b.readNbt());}
        public static void handle(Open m,Supplier<NetworkEvent.Context> c){c.get().enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->me.cryo.zombierool.client.gui.MapObjectScreen.open(m)));c.get().setPacketHandled(true);}
    }
    public record Save(BlockPos pos,int price,boolean first,boolean excludedFirst) {
        public static void encode(Save m,FriendlyByteBuf b){b.writeBlockPos(m.pos);b.writeInt(m.price);b.writeBoolean(m.first);b.writeBoolean(m.excludedFirst);}
        public static Save decode(FriendlyByteBuf b){return new Save(b.readBlockPos(),b.readInt(),b.readBoolean(),b.readBoolean());}
        public static void handle(Save m,Supplier<NetworkEvent.Context> c){c.get().enqueueWork(()->{
            var p=c.get().getSender();if(!allowed(p,m.pos)||m.price < -1||m.price>10000000)return;
            BlockPos pos=root(p.level(),m.pos);var be=p.level().getBlockEntity(pos);
            if(be instanceof MysteryBoxSystem.MysteryBoxBlockEntity box){
                if(m.price>=0)box.setConfiguredPrice(m.price);var manager=MysteryBoxManager.get(p.serverLevel());
                manager.setFirstLocationExcluded(pos,m.excludedFirst);
                if(m.first&&!m.excludedFirst)manager.firstLocation=pos.immutable();else if(pos.equals(manager.firstLocation))manager.firstLocation=null;
                manager.setDirty();
            }else if(be instanceof PackAPunchSystem.PackAPunchBlockEntity pap && m.price>=0)pap.setPrice(m.price);
            else if(be instanceof PerksSystem.PerksAColaBlockEntity perk && m.price>=0)perk.setSavedPrice(m.price);
            be.setChanged();var state=be.getBlockState();p.level().sendBlockUpdated(pos,state,state,3);
        });c.get().setPacketHandled(true);}
    }
    public static void register(SimpleChannel channel,int id) {
        channel.registerMessage(id,Request.class,Request::encode,Request::decode,Request::handle,Optional.of(NetworkDirection.PLAY_TO_SERVER));
        channel.registerMessage(id+1,Open.class,Open::encode,Open::decode,Open::handle,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        channel.registerMessage(id+2,Save.class,Save::encode,Save::decode,Save::handle,Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
