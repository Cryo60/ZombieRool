package me.cryo.zombierool.handlers;
import me.cryo.zombierool.block.system.BlindBuySystem.BlindBuyCabinetBlock;
import me.cryo.zombierool.block.system.BlindBuySystem.BlindBuyCabinetBlockEntity;
import me.cryo.zombierool.block.system.BuyWallWeaponSystem.BuyWallWeaponBlockEntity;
import me.cryo.zombierool.block.system.DefenseDoorSystem;
import me.cryo.zombierool.block.system.DefenseWallSystem;
import me.cryo.zombierool.block.system.MeteoriteEasterEgg;
import me.cryo.zombierool.block.system.MysteryBoxSystem.MysteryBoxBlock;
import me.cryo.zombierool.block.system.MysteryBoxSystem.MysteryBoxBlockEntity;
import me.cryo.zombierool.block.system.PerksSystem.PerksAColaBlockEntity;
import me.cryo.zombierool.block.entity.DerWunderfizzBlockEntity;
import me.cryo.zombierool.network.InteractionType;
import me.cryo.zombierool.network.NetworkHandler;
import me.cryo.zombierool.network.packet.S2CNotifyPurchasePacket;
import me.cryo.zombierool.network.packet.S2CStartWunderfizzDrinkAnimationPacket;
import me.cryo.zombierool.network.packet.S2CSyncThirdPersonAnimPacket;
import me.cryo.zombierool.core.system.WeaponFacade;
import me.cryo.zombierool.core.system.WeaponSystem;
import me.cryo.zombierool.api.IReloadable;
import me.cryo.zombierool.gameplay.PointManager;
import me.cryo.zombierool.gameplay.PerksManager;
import me.cryo.zombierool.gameplay.PerkDrinkTiming;
import me.cryo.zombierool.gameplay.WaveManager;
import me.cryo.zombierool.config.WorldConfig;
import me.cryo.zombierool.gameplay.MysteryBoxManager;
import me.cryo.zombierool.block.system.PackAPunchSystem;
import me.cryo.zombierool.gameplay.AmmoCrateManager;
import me.cryo.zombierool.item.IngotSaleItem;
import me.cryo.zombierool.init.ZombieroolModSounds;
import me.cryo.zombierool.init.ZombieroolModMobEffects;
import me.cryo.zombierool.scripting.LuaScriptManager;
import me.cryo.zombierool.util.PlayerVoiceManager;
import me.cryo.zombierool.career.CareerManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import java.util.*;
public class ServerInteractionHandler {
    private static final long REPAIR_COOLDOWN = 25; // ticks: 1.25 seconds at normal server speed
    private static final double SPEED_COLA_REPAIR_MULTIPLIER = 0.5;
    private static final Map<ServerPlayer, Long> lastRepairTimes = new WeakHashMap<>();
    private static final Map<UUID, Long> activeDrinkAnimations = new HashMap<>();
    public static void resetAll() {
        lastRepairTimes.clear();
        activeDrinkAnimations.clear();
    }
    private static boolean sameMachine(ServerLevel level, BlockPos target, BlockPos hit) {
        if(DefenseDoorSystem.sameRepairDoor(level,target,hit))return true;
        if(level.getBlockState(target).getBlock() instanceof me.cryo.zombierool.block.system.BuildableBlocks.Workbench)return me.cryo.zombierool.block.system.BuildableBlocks.root(level,target).equals(me.cryo.zombierool.block.system.BuildableBlocks.root(level,hit));
        if (level.getBlockState(target).getBlock() instanceof me.cryo.zombierool.block.system.TeleporterSystem.Platform
                && level.getBlockState(hit).getBlock() instanceof me.cryo.zombierool.block.system.TeleporterSystem.Platform) {
            return me.cryo.zombierool.block.system.TeleporterSystem.center(level.getBlockState(target),target)
                    .equals(me.cryo.zombierool.block.system.TeleporterSystem.center(level.getBlockState(hit),hit));
        }
        return level.getBlockState(target).getBlock() instanceof MysteryBoxBlock
                && level.getBlockState(hit).getBlock() instanceof MysteryBoxBlock;
    }
    public static void handleInteraction(ServerPlayer player, BlockPos pos, InteractionType type) {
        if (player == null || player.level().isClientSide || player.isSpectator()) return;
        if(type==InteractionType.BUILDABLE_CANCEL){me.cryo.zombierool.gameplay.BuildableSystem.holdAction(player,pos,false);return;}
        if(type==InteractionType.BUILDABLE_HOLD){me.cryo.zombierool.gameplay.BuildableSystem.holdAction(player,pos,true);return;}
        if((me.cryo.zombierool.gameplay.TeleporterPlayerLock.active(player)||(me.cryo.zombierool.gameplay.LunarEquipment.busy(player)||me.cryo.zombierool.gameplay.BuildableSystem.busy(player))))return;
        ServerLevel level = (ServerLevel) player.level();
        if(type==InteractionType.BRUTUS_UNLOCK_CANCEL){me.cryo.zombierool.gameplay.BrutusMachineLocks.cancelUnlock(player);return;}
        if(type==InteractionType.BRUTUS_UNLOCK){me.cryo.zombierool.gameplay.BrutusMachineLocks.holdUnlock(player,pos);return;}
        if (type != InteractionType.ACTION_KEY && type != InteractionType.METEORITE) {
            Vec3 targetCenter = me.cryo.zombierool.block.system.BuildableBlocks.center(level,pos);
            if (player.getEyePosition().distanceToSqr(targetCenter) > 9.0) {
                return;
            }
            Vec3 eyePos = player.getEyePosition();
            net.minecraft.world.level.ClipContext ctx = new net.minecraft.world.level.ClipContext(
                eyePos, targetCenter,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,
                player
            );
            net.minecraft.world.phys.BlockHitResult hit = level.clip(ctx);
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK && !hit.getBlockPos().equals(pos)
                    && !sameMachine(level, pos, hit.getBlockPos())) {
                return;
            }
        } else if (type == InteractionType.METEORITE) {
            Vec3 targetCenter = me.cryo.zombierool.block.system.BuildableBlocks.center(level,pos);
            if (player.getEyePosition().distanceToSqr(targetCenter) > 16.0) {
                return;
            }
        }
        if((type==InteractionType.PERK||type==InteractionType.MYSTERY_BOX)&&me.cryo.zombierool.gameplay.BrutusMachineLocks.locked(level,pos))return;
        if(type!=InteractionType.ACTION_KEY&&me.cryo.zombierool.gameplay.WardenLocks.intercept(player,pos))return;
        switch (type) {
            case ARMOR_STATION -> {if(level.getBlockState(pos).getBlock() instanceof me.cryo.zombierool.gameplay.MapArmor.Station station)me.cryo.zombierool.gameplay.MapArmor.interact(player,station.set);}
            case BUILDABLE -> me.cryo.zombierool.gameplay.BuildableSystem.interact(player, pos);
            case LUNAR_HELMET_STATION -> {if(level.getBlockState(pos).getBlock() instanceof me.cryo.zombierool.block.system.LunarStation.StationBlock station)me.cryo.zombierool.block.system.LunarStation.interact(player,station.style);}
            case ZIPLINE -> me.cryo.zombierool.block.system.ZiplineInteraction.use(player,pos);
            case TELEPORTER -> me.cryo.zombierool.block.system.TeleporterSystem.interact(player,pos);
            case TRAP -> {
                if(level.getBlockEntity(pos) instanceof me.cryo.zombierool.block.system.MapDeviceSystem.Device d) {
                    String error=d.activate(player,true);
                    if(!error.isEmpty())player.displayClientMessage(Component.translatable(error),true);
                }
            }
            case WALL_WEAPON -> handleWallWeapon(player, level, pos);
            case OBSTACLE -> handleObstacle(player, level, pos);
            case MYSTERY_BOX -> handleMysteryBox(player, level, pos);
            case PERK -> handlePerk(player, level, pos);
            case WUNDERFIZZ_BUY -> handleWunderfizzBuy(player, level, pos);
            case WUNDERFIZZ_COLLECT -> handleWunderfizzCollect(player, level, pos);
            case PACK_A_PUNCH -> handlePackAPunch(player, level, pos);
            case AMMO_CRATE -> handleAmmoCrate(player, level, pos);
            case REPAIR_BARRICADE -> handleRepairBarricade(player, level, pos);
            case METEORITE -> handleMeteorite(player, level, pos);
            case BLIND_BUY_CABINET -> handleBlindBuy(player, level, pos);
            case POWER_SWITCH -> handlePowerSwitch(player, level, pos);
            case ACTION_KEY -> {
                LuaScriptManager.callEvent("OnActionKeyPressed", player.getUUID().toString());
                Vec3 eyePos = player.getEyePosition();
                for (me.cryo.zombierool.core.manager.InteractableManager.Interactable inter : me.cryo.zombierool.core.manager.InteractableManager.getInteractables().values()) {
                    if (eyePos.distanceToSqr(inter.pos) <= inter.radius * inter.radius) {
                        LuaScriptManager.callEvent("OnCustomInteract", player.getUUID().toString(), inter.id);
                    }
                }
            }
        }
    }
    private static void handlePowerSwitch(ServerPlayer player, ServerLevel level, BlockPos pos) {
        me.cryo.zombierool.block.PowerSwitchBlock.togglePower(level, pos, player);
    }
    private static void handleBlindBuy(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BlindBuyCabinetBlock) || !(level.getBlockEntity(pos) instanceof BlindBuyCabinetBlockEntity be)) return;
        boolean isOpen = state.getValue(BlindBuyCabinetBlock.OPEN);
        int price = be.getPrice();
        ItemStack weaponToSell = be.getWeapon();
        if (weaponToSell.isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.zombierool.blind_buy.empty").withStyle(ChatFormatting.RED));
            return;
        }
        int balance = PointManager.getScore(player);
        boolean hasIngot = hasIngot(player);
        if (!isOpen) {
            if (!hasIngot && balance < price) {
                player.sendSystemMessage(Component.translatable("message.zombierool.ammo_crate.not_enough_points", price).withStyle(ChatFormatting.RED));
                PlayerVoiceManager.playNoMoneySound(player, level);
                return;
            }
            if (hasIngot) consumeIngot(player);
            else PointManager.modifyScore(player, -price);
            be.triggerPurchase();
            level.setBlock(pos, state.setValue(BlindBuyCabinetBlock.OPEN, true), 3);
            level.playSound(null, pos, ZombieroolModSounds.CABINET_OPEN.get(), SoundSource.BLOCKS, 1f, 1f);
            level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "buy")), SoundSource.PLAYERS, 1f, 1f);
            WeaponFacade.grantWeaponToPlayer(player, weaponToSell);
        } else {
            boolean isTacz = WeaponFacade.isTaczWeapon(weaponToSell);
            WeaponSystem.Definition def = WeaponFacade.getDefinition(weaponToSell);
            ItemStack existing = ItemStack.EMPTY;
            String wId = WeaponFacade.getWeaponId(weaponToSell);
            for (ItemStack s : player.getInventory().items) {
                if (isTacz && WeaponFacade.isTaczWeapon(s)) {
                    if (wId.equals(s.getOrCreateTag().getString("GunId"))) { existing = s; break; }
                } else if (!isTacz && def != null && WeaponFacade.isWeapon(s)) {
                    WeaponSystem.Definition d = WeaponFacade.getDefinition(s);
                    if (d != null && d.id.replace("zombierool:", "").equals(def.id.replace("zombierool:", ""))) { existing = s; break; }
                } else if (!isTacz && def == null && s.getItem() == weaponToSell.getItem()) {
                    existing = s; break;
                }
            }
            if (!existing.isEmpty() && (def != null || isTacz || weaponToSell.getItem() instanceof IReloadable)) {
                int halfPrice = Math.max(1, price / 2);
                if (WeaponFacade.isPackAPunched(existing)) halfPrice += 5000;
                if (!hasIngot && balance < halfPrice) {
                    player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.cannot_afford_reload", halfPrice).withStyle(ChatFormatting.RED));
                    PlayerVoiceManager.playNoMoneySound(player, level);
                    return;
                }
                if (hasIngot) consumeIngot(player);
                else PointManager.modifyScore(player, -halfPrice);
                be.triggerPurchase();
                WeaponFacade.setAmmo(existing, WeaponFacade.getMaxAmmo(existing));
                WeaponFacade.setReserve(existing, WeaponFacade.getMaxReserve(existing));
                if (isTacz) WeaponFacade.refillHeldTaczAmmo(player, existing);
                level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "buy")), SoundSource.PLAYERS, 1f, 1f);
                player.inventoryMenu.broadcastChanges();
            } else {
                if (!hasIngot && balance < price) {
                    player.sendSystemMessage(Component.translatable("message.zombierool.ammo_crate.not_enough_points", price).withStyle(ChatFormatting.RED));
                    PlayerVoiceManager.playNoMoneySound(player, level);
                    return;
                }
                if (hasIngot) consumeIngot(player);
                else PointManager.modifyScore(player, -price);
                be.triggerPurchase();
                level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "buy")), SoundSource.PLAYERS, 1f, 1f);
                WeaponFacade.grantWeaponToPlayer(player, weaponToSell);
            }
        }
    }
    private static void handleMeteorite(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof MeteoriteEasterEgg.MeteoriteBlock && state.getValue(MeteoriteEasterEgg.MeteoriteBlock.ACTIVE)) {
            level.setBlock(pos, state.setValue(MeteoriteEasterEgg.MeteoriteBlock.ACTIVE, false), 3);
            MeteoriteEasterEgg.onMeteoriteFound(level, player, pos);
        }
    }
    private static void handleWallWeapon(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockEntity te = level.getBlockEntity(pos);
        if (!(te instanceof BuyWallWeaponBlockEntity be)) return;
        int basePrice = be.getPrice();
        if (basePrice <= 0) return;
        ItemStack weaponToSell = ItemStack.EMPTY;
        var optional = be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, null).resolve();
        if (optional.isPresent()) {
            weaponToSell = optional.get().getStackInSlot(0);
        }
        if (weaponToSell.isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.empty").withStyle(ChatFormatting.RED));
            return;
        }
        if (WeaponFacade.isWeapon(weaponToSell)) weaponToSell = WeaponFacade.resolveGrantedWeapon(weaponToSell, player);
        boolean isTacz = WeaponFacade.isTaczWeapon(weaponToSell);
        WeaponSystem.Definition def = WeaponFacade.getDefinition(weaponToSell);
        int balance = PointManager.getScore(player);
        boolean hasIngot = hasIngot(player);
        boolean isReloadable = def != null || isTacz || weaponToSell.getItem() instanceof IReloadable;
        boolean isThrowable = weaponToSell.getItem() instanceof me.cryo.zombierool.item.throwable.ThrowableCore.BaseThrowableItem
                || weaponToSell.getItem() instanceof me.cryo.zombierool.gameplay.EquipmentSystem.LoadoutItem;
        if(weaponToSell.getItem() instanceof me.cryo.zombierool.gameplay.EquipmentSystem.LoadoutItem selector
                && me.cryo.zombierool.gameplay.EquipmentSystem.equipped(player,selector.kind())){
            player.sendSystemMessage(Component.translatable("message.zombierool.equipment_already_equipped").withStyle(ChatFormatting.RED));return;
        }
        boolean isBowie = weaponToSell.getItem() == me.cryo.zombierool.core.registry.ZRRegistry.BOWIE_KNIFE;
        if (weaponToSell.getItem() instanceof me.cryo.zombierool.item.BulletVestTier1Item.Chestplate) {
            ItemStack equipped = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            if (equipped.getItem() == weaponToSell.getItem() && equipped.getOrCreateTag().getInt("BulletVestArmorPoints") == 4) {
                player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.already_have_vest").withStyle(ChatFormatting.RED));
                return;
            }
            if (hasIngot) consumeIngot(player);
            else if (balance < basePrice) {
                player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.cannot_afford", balance, basePrice).withStyle(ChatFormatting.RED));
                PlayerVoiceManager.playNoMoneySound(player, level);
                return;
            } else PointManager.modifyScore(player, -basePrice);
            be.triggerPurchase();
            ItemStack newVest = weaponToSell.copy();
            newVest.getOrCreateTag().putInt("BulletVestArmorPoints", 4);
            newVest.getOrCreateTag().putBoolean("BulletVestInitialized", true);
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, newVest);
            level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "buy")), SoundSource.PLAYERS, 1f, 1f);
            player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.vest_bought").withStyle(ChatFormatting.GREEN));
            return;
        }
        ItemStack existing = ItemStack.EMPTY;
        String wId = WeaponFacade.getWeaponId(weaponToSell);
        if (isReloadable) {
            for (ItemStack s : player.getInventory().items) {
                if (isTacz && WeaponFacade.isTaczWeapon(s)) {
                    String sGunId = s.getOrCreateTag().getString("GunId");
                    if (wId.equals(sGunId)) {
                        existing = s; break;
                    }
                } else if (!isTacz && def != null && WeaponFacade.isWeapon(s)) {
                    WeaponSystem.Definition d = WeaponFacade.getDefinition(s);
                    if (d != null && d.id.replace("zombierool:", "").equals(def.id.replace("zombierool:", ""))) {
                        existing = s; break;
                    }
                } else if (!isTacz && def == null && s.getItem() == weaponToSell.getItem()) {
                    existing = s; break;
                }
            }
        }
        if (!existing.isEmpty() && isReloadable) {
            int halfPrice = Math.max(1, basePrice / 2);
            if (WeaponFacade.isPackAPunched(existing)) {
                halfPrice += 5000;
            }
            if (hasIngot) {
                consumeIngot(player);
            } else if (balance < halfPrice) {
                player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.cannot_afford_reload", balance, halfPrice).withStyle(ChatFormatting.RED));
                PlayerVoiceManager.playNoMoneySound(player, level);
                return;
            } else {
                PointManager.modifyScore(player, -halfPrice);
            }
            be.triggerPurchase();
            WeaponFacade.setAmmo(existing, WeaponFacade.getMaxAmmo(existing));
            WeaponFacade.setReserve(existing, WeaponFacade.getMaxReserve(existing));
            if (existing.getItem() instanceof WeaponSystem.BaseGunItem gun && gun.hasDurability()) {
                gun.setDurability(existing, gun.getMaxDurability(existing));
            }
            if (isTacz) WeaponFacade.refillHeldTaczAmmo(player, existing);
            level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "buy")), SoundSource.PLAYERS, 1f, 1f);
            if (hasIngot) {
                player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.reloaded_ingot", existing.getHoverName().getString()).withStyle(ChatFormatting.GREEN));
            } else {
                player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.reloaded", existing.getHoverName().getString(), halfPrice).withStyle(ChatFormatting.GREEN));
            }
            player.inventoryMenu.broadcastChanges();
        } else {
            if (hasIngot) {
                consumeIngot(player);
            } else if (balance < basePrice) {
                player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.cannot_afford", balance, basePrice).withStyle(ChatFormatting.RED));
                PlayerVoiceManager.playNoMoneySound(player, level);
                return;
            } else {
                PointManager.modifyScore(player, -basePrice);
            }
            be.triggerPurchase();
            if (isReloadable || isThrowable || isBowie) {
                WeaponFacade.grantWeaponToPlayer(player, weaponToSell);
            } else {
                ItemStack copy = weaponToSell.copy();
                if (!me.cryo.zombierool.integration.TacZIntegration.equipWallAttachment(player,copy) && !player.getInventory().add(copy)) {
                    player.drop(copy, false);
                }
            }
            NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player),new S2CNotifyPurchasePacket(WeaponFacade.getWallPurchaseId(weaponToSell)));
            level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "buy")), SoundSource.PLAYERS, 1f, 1f);
            level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "weapon")), SoundSource.PLAYERS, 1f, 1f);
            if (hasIngot) {
                player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.purchased_ingot", weaponToSell.getHoverName().getString()).withStyle(ChatFormatting.GREEN));
            } else {
                player.sendSystemMessage(Component.translatable("message.zombierool.wall_weapon.purchased", weaponToSell.getHoverName().getString(), basePrice).withStyle(ChatFormatting.GREEN));
            }
        }
    }
    private static void handleObstacle(ServerPlayer player, ServerLevel level, BlockPos pos) {
        me.cryo.zombierool.handlers.ObstaclePurchaseHandler.tryPurchase(player, pos);
    }
    private static void handleMysteryBox(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        MysteryBoxManager manager = MysteryBoxManager.get(level);
        if (!(state.getBlock() instanceof MysteryBoxBlock)) {
            return;
        }
        if (state.getValue(MysteryBoxBlock.PART)) {
            pos = MysteryBoxManager.getOppositeOtherPartPos(pos, state.getValue(MysteryBoxBlock.FACING));
            state = level.getBlockState(pos);
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof MysteryBoxBlockEntity mysteryBox)) return;
        if (mysteryBox.getBoxState() == 1) {
            player.sendSystemMessage(Component.translatable("message.zombierool.mystery_box.already_preparing").withStyle(ChatFormatting.YELLOW));
            return;
        }
        if (mysteryBox.getBoxState() == 2 && mysteryBox.isTeddy()) {
            player.sendSystemMessage(Component.translatable("message.zombierool.mystery_box.moving").withStyle(ChatFormatting.RED));
            return;
        }
        if (mysteryBox.getBoxState() == 0) {
            if (!manager.hasAvailableWeapons(player, level)) {
                player.sendSystemMessage(Component.translatable("message.zombierool.mystery_box.all_weapons_owned").withStyle(ChatFormatting.RED));
                return;
            }
            int cost = mysteryBox.getConfiguredPrice();
            boolean hasIngot = hasIngot(player);
            if (!hasIngot && PointManager.getScore(player) < cost) {
                player.sendSystemMessage(Component.translatable("message.zombierool.ammo_crate.not_enough_points", cost).withStyle(ChatFormatting.RED));
                PlayerVoiceManager.playNoMoneySound(player, level);
                return;
            }
            boolean moveBox = false;
            if (!manager.isLocked && manager.getRegisteredLocationsCount() > 1 && manager.currentActiveMysteryBoxPair != null && manager.currentActiveMysteryBoxPair.usesSinceLastMove >= manager.currentActiveMysteryBoxPair.moveThreshold) {
                moveBox = true;
            }
            ItemStack weaponToGive = ItemStack.EMPTY;
            if (!moveBox) {
                weaponToGive = manager.getRandomWeapon(player, level);
                if (weaponToGive.isEmpty()) {
                    weaponToGive = WeaponFacade.createWeaponStack("m1911", false, player);
                    if (weaponToGive.isEmpty()) weaponToGive = new ItemStack(net.minecraft.world.item.Items.WOODEN_SWORD);
                }
            }
            if (hasIngot) consumeIngot(player);
            else PointManager.modifyScore(player, -cost);
            mysteryBox.startCycling(player, weaponToGive, moveBox, hasIngot, cost);
            if (manager.currentActiveMysteryBoxPair != null) {
                manager.currentActiveMysteryBoxPair.usesSinceLastMove++;
                manager.setDirty();
            }
            if (!WaveManager.areCheatsUsed()) {
                CareerManager.progressChallenge(player, CareerManager.ChallengeType.MYSTERY_BOX_USED, 1);
            }
        } else if (mysteryBox.getBoxState() == 2 && !mysteryBox.isTeddy()) {
            mysteryBox.collectWeapon(player);
        }
    }
    private static void handlePerk(ServerPlayer player, ServerLevel level, BlockPos pos) {
        long now = level.getGameTime();
        if (now < activeDrinkAnimations.getOrDefault(player.getUUID(), 0L)) {
            player.displayClientMessage(Component.translatable("message.zombierool.already_drinking").withStyle(ChatFormatting.RED), true);
            return;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof PerksAColaBlockEntity perksBE)) return;
        BlockState state = level.getBlockState(pos);
        if (!me.cryo.zombierool.gameplay.MapPower.syncPerk(level, pos)) {
            player.displayClientMessage(Component.translatable("message.zombierool.power_required").withStyle(ChatFormatting.RED), true);
            return;
        }
        String perkId = perksBE.getSavedPerkId();
        PerksManager.Perk perkToPurchase = PerksManager.ALL_PERKS.get(perkId);
        if (perkToPurchase == null) {
            player.displayClientMessage(Component.translatable("message.zombierool.invalid_perk").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (perkToPurchase.getAssociatedEffect() != null && player.hasEffect(perkToPurchase.getAssociatedEffect())) {
            player.displayClientMessage(Component.translatable("message.zombierool.already_have_perk", perkToPurchase.getNameComponent()).withStyle(ChatFormatting.RED), true);
            return;
        }
        int currentPerkCount = PerksManager.getPerkCount(player);
        if (currentPerkCount >= PerksManager.getMaxPerks(player)) {
            player.displayClientMessage(Component.translatable("message.zombierool.max_perks", PerksManager.getMaxPerks(player)).withStyle(ChatFormatting.RED), true);
            return;
        }
        if (PerksManager.isPerkLimited(perkId, player)) {
            int currentPerkPurchases = PerksManager.getCurrentPerkPurchases(perkId, player);
            int perkLimit = PerksManager.getPerkLimit(perkId, player);
            if (currentPerkPurchases >= perkLimit) {
                Component perkName = perkToPurchase.getNameComponent();
                player.displayClientMessage(Component.translatable("message.zombierool.perk_limit_reached", perkLimit, perkName).withStyle(ChatFormatting.RED), true);
                return;
            }
        }
        int price = perksBE.getSavedPrice();
        int balance = PointManager.getScore(player);
        boolean hasIngot = hasIngot(player);
        if (!hasIngot && balance < price) {
            player.displayClientMessage(Component.translatable("message.zombierool.not_enough_points_perk").withStyle(ChatFormatting.RED), true);
            PlayerVoiceManager.playNoMoneySound(player, level);
            return;
        }
        Component paymentMessage;
        if (hasIngot) {
            consumeIngot(player);
            paymentMessage = Component.translatable("message.zombierool.payment_ingot");
        } else {
            PointManager.modifyScore(player, -price);
            paymentMessage = Component.translatable("message.zombierool.payment_points", price);
        }
        activeDrinkAnimations.put(player.getUUID(), now + PerkDrinkTiming.DURATION_TICKS);
        NetworkHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new S2CSyncThirdPersonAnimPacket(player.getUUID(), "drink_perk", PerkDrinkTiming.DURATION_TICKS));
        NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new S2CStartWunderfizzDrinkAnimationPacket(perkId));
        level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool:buy")), SoundSource.BLOCKS, 1f, 1f);
        level.getServer().execute(() -> {
            level.getServer().tell(new net.minecraft.server.TickTask(
                level.getServer().getTickCount() + PerkDrinkTiming.DURATION_TICKS,
                () -> {
                    if (player.isAlive()) {
                        perkToPurchase.applyEffect(player);
                        PerksManager.incrementPerkPurchases(perkId, player);
                        MutableComponent finalMessage = Component.translatable("message.zombierool.perk_activated", perkToPurchase.getNameComponent()).withStyle(ChatFormatting.GREEN).append(paymentMessage);
                        player.displayClientMessage(finalMessage, true);
                        PlayerVoiceManager.playTookPerk(player, level);
                        LuaScriptManager.callEvent("OnPerkBought", player.getUUID().toString(), perkToPurchase.getId());
                        if (!WaveManager.areCheatsUsed()) {
                            CareerManager.progressChallenge(player, CareerManager.ChallengeType.PERK_BOUGHT, 1);
                        }
                    }
                }
            ));
        });
    }
    private static void handleWunderfizzBuy(ServerPlayer player, ServerLevel level, BlockPos pos) {
        WorldConfig config = WorldConfig.get(level);
        BlockPos activePos = config.getActiveWunderfizzPosition();
        if (activePos == null || !activePos.equals(pos)) {
            player.displayClientMessage(Component.translatable("message.zombierool.wunderfizz.not_here").withStyle(ChatFormatting.RED), true);
            return;
        }
        me.cryo.zombierool.gameplay.MapPower.syncFlag(level, pos, me.cryo.zombierool.block.DerWunderfizzBlock.POWERED);
        if (!me.cryo.zombierool.block.DerWunderfizzBlock.isPowered(level, pos)) {
            player.displayClientMessage(Component.translatable("message.zombierool.power_required").withStyle(ChatFormatting.RED), true);
            return;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof DerWunderfizzBlockEntity wunderfizz)) return;
        if (wunderfizz.getState() != DerWunderfizzBlockEntity.WunderfizzState.IDLE) return;
        int currentPerkCount = PerksManager.getPerkCount(player);
        if (currentPerkCount >= PerksManager.getMaxPerks(player)) {
            player.displayClientMessage(Component.translatable("message.zombierool.max_perks", PerksManager.getMaxPerks(player)).withStyle(ChatFormatting.RED), true);
            return;
        }
        long availablePerksCount = PerksManager.ALL_PERKS.keySet().stream()
            .filter(perkId -> {
                var effect = PerksManager.getEffectInstance(perkId);
                return effect != null && !player.hasEffect(effect) && !config.isRandomPerkDisabled(perkId);
            })
            .count();
        if (availablePerksCount == 0) {
            player.displayClientMessage(Component.translatable("message.zombierool.wunderfizz.all_perks_owned").withStyle(ChatFormatting.RED), true);
            return;
        }
        int cost = 1500;
        boolean hasIngot = hasIngot(player);
        if (hasIngot) {
            consumeIngot(player);
        } else {
            if (PointManager.getScore(player) < cost) {
                player.displayClientMessage(Component.translatable("message.zombierool.ammo_crate.not_enough_points", cost).withStyle(ChatFormatting.RED), true);
                PlayerVoiceManager.playNoMoneySound(player, level);
                return;
            }
            PointManager.modifyScore(player, -cost);
        }
        level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool:buy")), SoundSource.BLOCKS, 1.0F, 1.0F);
        wunderfizz.startAnimation(player);
        level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool:wunderfizz_start")), SoundSource.BLOCKS, 0.35F, 1.0F);
    }
    private static void handleWunderfizzCollect(ServerPlayer player, ServerLevel level, BlockPos pos) {
        long now = level.getGameTime();
        if (now < activeDrinkAnimations.getOrDefault(player.getUUID(), 0L)) {
            player.displayClientMessage(Component.translatable("message.zombierool.already_drinking").withStyle(ChatFormatting.RED), true);
            return;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof DerWunderfizzBlockEntity wunderfizz)) return;
        if (wunderfizz.getState() != DerWunderfizzBlockEntity.WunderfizzState.READY) return;
        String perkId = wunderfizz.getSelectedPerkId();
        if (perkId == null) return;
        if (!wunderfizz.collectDrink(player)) return;
        PerksManager.Perk perk = PerksManager.ALL_PERKS.get(perkId);
        if (perk == null) return;
        int currentPerkCount = PerksManager.getPerkCount(player);
        if (currentPerkCount >= PerksManager.getMaxPerks(player)) {
            player.displayClientMessage(Component.translatable("message.zombierool.max_perks", PerksManager.getMaxPerks(player)).withStyle(ChatFormatting.RED), true);
            return;
        }
        var effect = PerksManager.getEffectInstance(perkId);
        if (effect != null && player.hasEffect(effect)) {
            player.displayClientMessage(Component.translatable("message.zombierool.already_have_perk", perk.getNameComponent()).withStyle(ChatFormatting.RED), true);
            if (!wunderfizz.isShared()) {
                wunderfizz.resetAfterCollect();
            }
            return;
        }
        if (PerksManager.isPerkLimited(perkId, player)) {
            int limit = PerksManager.getPerkLimit(perkId, player);
            int purchases = PerksManager.getCurrentPerkPurchases(perkId, player);
            if (purchases >= limit) {
                player.displayClientMessage(Component.translatable("message.zombierool.perk_limit_reached", limit, perk.getNameComponent()).withStyle(ChatFormatting.RED), true);
                return;
            }
        }
        activeDrinkAnimations.put(player.getUUID(), now + PerkDrinkTiming.DURATION_TICKS);
        NetworkHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new S2CSyncThirdPersonAnimPacket(player.getUUID(), "drink_perk", PerkDrinkTiming.DURATION_TICKS));
        NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new S2CStartWunderfizzDrinkAnimationPacket(perkId));
        final String finalPerkId = perkId;
        level.getServer().execute(() -> {
            level.getServer().tell(new net.minecraft.server.TickTask(
                level.getServer().getTickCount() + PerkDrinkTiming.DURATION_TICKS,
                () -> {
                    if (player.isAlive()) {
                        perk.applyEffect(player);
                        PerksManager.incrementPerkPurchases(finalPerkId, player);
                        player.displayClientMessage(Component.translatable("message.zombierool.wunderfizz.obtained", perk.getNameComponent()).withStyle(ChatFormatting.GREEN), true);
                        PlayerVoiceManager.playTookPerk(player, level);
                        LuaScriptManager.callEvent("OnPerkBought", player.getUUID().toString(), perkId);
                        if (!WaveManager.areCheatsUsed()) {
                            CareerManager.progressChallenge(player, CareerManager.ChallengeType.PERK_BOUGHT, 1);
                        }
                    }
                }
            ));
        });
        if (wunderfizz.isShared()) {
            wunderfizz.markClaimed(player);
        } else {
            wunderfizz.resetAfterCollect();
        }
    }
    private static void handlePackAPunch(ServerPlayer player, ServerLevel level, BlockPos pos) {
        PackAPunchSystem.Manager.tryUsePack(player, level, pos);
    }
    private static void handleAmmoCrate(ServerPlayer player, ServerLevel level, BlockPos pos) {
        AmmoCrateManager manager = AmmoCrateManager.get(level);
        int currentWave = WaveManager.getCurrentWave();
        boolean purchaseSuccessful = manager.tryPurchaseAmmo(player, level, currentWave);
        if (purchaseSuccessful) {
            manager.sendPriceInfoToClient(player, currentWave);
        }
    }
    private static void handleRepairBarricade(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > 9.0) return;
        long now = player.tickCount;
        boolean hasSpeedCola = player.hasEffect(ZombieroolModMobEffects.PERKS_EFFECT_SPEED_COLA.get());
        long effectiveCooldown = hasSpeedCola ? (long)Math.ceil(REPAIR_COOLDOWN * SPEED_COLA_REPAIR_MULTIPLIER) : REPAIR_COOLDOWN;
        Long lastTime = lastRepairTimes.get(player);
        if (lastTime != null && now >= lastTime && now - lastTime < effectiveCooldown) return;
        boolean repaired = false;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof DefenseDoorSystem.DefenseDoorBlock door) {
            pos=DefenseDoorSystem.repairRoot(level,pos);
            state=level.getBlockState(pos);
            if(state.getBlock()!=door)return;
            int stage = state.getValue(DefenseDoorSystem.DefenseDoorBlock.STAGE);
            if (door.canRepair(state)) {
                door.updateStage(level, pos, stage + 1);
                repaired = true;
                Random rand = new Random();
                int soundIndex = rand.nextInt(3);
                String soundFile = "board_slam_0" + soundIndex;
                level.playSound(null, pos, SoundEvent.createVariableRangeEvent(new ResourceLocation("zombierool", soundFile)), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        } else if (state.getBlock() instanceof DefenseWallSystem.DefenseWallBlock wall) {
            int stage = state.getValue(DefenseWallSystem.DefenseWallBlock.STAGE);
            if (stage < 7) {
                wall.updateStage(level, pos, stage + 1);
                repaired = true;
                level.playSound(null, pos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "rock_slam")), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        } else if (state.getBlock() instanceof DefenseWallSystem.DefenseWallDummyBlock dummy) {
            BlockPos mainPos = dummy.getMainPos(pos, state);
            BlockState mainState = level.getBlockState(mainPos);
            if (mainState.getBlock() instanceof DefenseWallSystem.DefenseWallBlock wall) {
                int stage = mainState.getValue(DefenseWallSystem.DefenseWallBlock.STAGE);
                if (stage < 7) {
                    wall.updateStage(level, mainPos, stage + 1);
                repaired = true;
                    level.playSound(null, mainPos, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool", "rock_slam")), SoundSource.BLOCKS, 1.0f, 1.0f);
                }
            }
        }
        if(repaired)lastRepairTimes.put(player,now);
    }
    private static boolean hasIngot(ServerPlayer player) {
        return player.getInventory().items.stream()
            .anyMatch(s -> s.getItem() instanceof IngotSaleItem);
    }
    private static void consumeIngot(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof IngotSaleItem) {
                stack.shrink(1);
                break;
            }
        }
    }
    private static boolean blockVanillaInteraction(Player player, Block block) {
        if (!isMatchInteractionLocked(player)) return false;
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        if (id == null || !"minecraft".equals(id.getNamespace())) return false;
        String path = id.getPath();
        return path.contains("door") || path.contains("fence_gate")
                || path.contains("note_block") || path.contains("jukebox")
                || path.contains("crafting_table") || path.contains("anvil") || path.contains("enchanting")
                || path.contains("brewing") || path.contains("beacon") || path.contains("lectern")
                || path.contains("bed") || path.contains("respawn_anchor") || path.contains("sign")
                || path.contains("campfire") || path.contains("composter") || path.contains("bookshelf")
                || path.contains("decorated_pot") || path.contains("flower_pot")
                || path.contains("grindstone") || path.contains("stonecutter") || path.contains("loom")
                || path.contains("smithing") || path.contains("cartography");
    }
    private static boolean isMatchInteractionLocked(Player player) {
        return WaveManager.isGameRunning() && !player.isCreative() && !player.isSpectator();
    }
}
