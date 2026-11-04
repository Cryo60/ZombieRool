package me.cryo.zombierool.block.system;

import java.util.List;
import java.util.Optional;
import me.cryo.zombierool.block.AbstractTechnicalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.*;

/** A map light whose block state stores and synchronizes its emitted light level. */
public final class AdjustableLight {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "zombierool");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "zombierool");
    public static final RegistryObject<Block> BLOCK = BLOCKS.register("adjustable_light", LightBlock::new);
    public static final RegistryObject<Item> ITEM = ITEMS.register("adjustable_light", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("zombierool", "adjustable_light"), () -> "1", "1"::equals, "1"::equals);
    private record Open(BlockPos pos, int brightness) {}
    private record Save(BlockPos pos, int brightness) {}

    private AdjustableLight() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        CHANNEL.registerMessage(0, Open.class,
            (m, b) -> { b.writeBlockPos(m.pos); b.writeVarInt(m.brightness); },
            b -> new Open(b.readBlockPos(), b.readVarInt()),
            (m, c) -> {
                c.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> me.cryo.zombierool.client.gui.AdjustableLightScreen.open(m.pos, m.brightness)));
                c.get().setPacketHandled(true);
            }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(1, Save.class,
            (m, b) -> { b.writeBlockPos(m.pos); b.writeVarInt(m.brightness); },
            b -> new Save(b.readBlockPos(), b.readVarInt()),
            (m, c) -> {
                var context = c.get();
                context.enqueueWork(() -> configure(context.getSender(), m.pos, m.brightness));
                context.setPacketHandled(true);
            }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void save(BlockPos pos, int brightness) {
        CHANNEL.sendToServer(new Save(pos, brightness));
    }

    public static boolean configure(ServerPlayer player, BlockPos pos, int brightness) {
        if (player == null || !player.isCreative() || brightness < 0 || brightness > 15
                || player.distanceToSqr(pos.getCenter()) > 64 || !player.serverLevel().hasChunkAt(pos)
                || !player.level().mayInteract(player, pos)) return false;
        BlockState state = player.level().getBlockState(pos);
        return state.is(BLOCK.get()) && player.level().setBlock(pos, state.setValue(BlockStateProperties.LEVEL, brightness), Block.UPDATE_ALL);
    }

    public static final class LightBlock extends AbstractTechnicalBlock {
        public LightBlock() {
            super(Properties.of().strength(-1, 3600000).noCollission().noOcclusion()
                .lightLevel(state -> state.getValue(BlockStateProperties.LEVEL)));
            registerDefaultState(defaultBlockState().setValue(BlockStateProperties.LEVEL, 15));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(BlockStateProperties.LEVEL);
        }

        @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return context instanceof EntityCollisionContext entity && entity.getEntity() instanceof Player player && !player.isCreative()
                ? Shapes.empty() : super.getShape(state, level, pos, context);
        }

        @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!player.isCreative()) return InteractionResult.PASS;
            if (player instanceof ServerPlayer server && level.mayInteract(player, pos)) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> server), new Open(pos, state.getValue(BlockStateProperties.LEVEL)));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override protected void addTechnicalTooltip(List<Component> tooltip) {
            tooltip.add(Component.translatable("tooltip.zombierool.adjustable_light"));
        }
    }
}
