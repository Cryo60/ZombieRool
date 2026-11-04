package me.cryo.zombierool.client;

import me.cryo.zombierool.ZombieroolMod;
import me.cryo.zombierool.block.system.UniversalSpawnerSystem;
import me.cryo.zombierool.core.registry.ZRBlocks;
import me.cryo.zombierool.core.registry.ZRRegistry;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.nbt.CompoundTag;

@Mod.EventBusSubscriber(modid = ZombieroolMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ZRClientSetup {

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
	    ThirdPersonAnimHandler.registerFactory(event);
        net.minecraftforge.fml.ModLoadingContext.get().registerExtensionPoint(
                net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory(
                        (minecraft, parent) -> new me.cryo.zombierool.client.gui.ZRConfigScreen(parent)));
	    event.enqueueWork(() -> {
            if(net.minecraftforge.fml.ModList.get().isLoaded("embeddium"))DefenseFadeEmbeddium.register();
	        for (RegistryObject<Block> blockRegistryObject : ZRBlocks.CUTOUT_BLOCKS) {
	            ItemBlockRenderTypes.setRenderLayer(blockRegistryObject.get(), RenderType.cutout());
	        }
	        ItemBlockRenderTypes.setRenderLayer(ZRBlocks.DEFENSE_DOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ZRBlocks.IRON_DEFENSE_DOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ZRBlocks.GLASS_DEFENSE_DOOR.get(), RenderType.translucent());

	        for (Item item : ZRRegistry.GUN_ITEMS) {
	            ItemProperties.register(item, new ResourceLocation("zombierool:empty"), (stack, level, entity, seed) -> {
	                if (stack.getItem() instanceof me.cryo.zombierool.api.IReloadable reloadable) {
	                    return reloadable.getAmmo(stack) <= 0 ? 1.0F : 0.0F;
	                }
	                return 0.0F;
	            });

	            ItemProperties.register(item, new ResourceLocation("zombierool:ammo_stage"), (stack, level, entity, seed) -> {
                if (stack.getItem() instanceof me.cryo.zombierool.api.IReloadable reloadable) {
                    return WeaponTextureState.depletedStage(reloadable.getAmmo(stack), reloadable.getMaxAmmo(stack)) / 4.0F;
                }
                return 0.0F;
            });

            ItemProperties.register(item, new ResourceLocation("zombierool:is_pap"), (stack, level, entity, seed) -> {
	                if (stack.getItem() instanceof me.cryo.zombierool.api.IPackAPunchable pap) {
	                    return pap.isPackAPunched(stack) ? 1.0F : 0.0F;
	                }
	                return 0.0F;
	            });

	            // Suppression de la boucle pour zr_skin_* car le modèle personnalisé gère la texture désormais.
	        }

            ItemProperties.register(UniversalSpawnerSystem.UNIVERSAL_SPAWNER_ITEM.get(), new ResourceLocation("zombierool:spawner_type"), (stack, level, entity, seed) -> {
                CompoundTag tag = stack.getTag();
                if (tag != null && tag.contains("BlockStateTag")) {
                    String type = tag.getCompound("BlockStateTag").getString("mob_type");
                    return switch (type) {
                        case "crawler" -> 0.1f;
                        case "hellhound" -> 0.2f;
                        case "player" -> 0.3f;
                        case "panzer" -> 0.4f;
                        case "brutus" -> 0.5f;
                        case "napalm_minion" -> 0.6f;
                        case "skeleton_minion" -> 0.7f;
                        default -> 0.0f;
                    };
                }
                return 0.0f;
            });
	    });
	}
}
