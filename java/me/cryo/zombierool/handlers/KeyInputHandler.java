package me.cryo.zombierool.handlers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.client.gui.Font;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Pose;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import me.cryo.zombierool.network.packet.C2SUnifiedInteractPacket;
import me.cryo.zombierool.network.packet.C2SRequestAmmoCrateInfoPacket;
import me.cryo.zombierool.network.packet.C2SReviveAttemptPacket;
import me.cryo.zombierool.network.InteractionType;
import me.cryo.zombierool.network.NetworkHandler;
import me.cryo.zombierool.network.packet.C2SUpdateLethalStatePacket;
import me.cryo.zombierool.network.packet.C2SThrowBackGrenadePacket;
import me.cryo.zombierool.init.KeyBindings;
import me.cryo.zombierool.block.system.PerksSystem.PerksAColaBlock;
import me.cryo.zombierool.block.system.PerksSystem.PerksAColaBlockEntity;
import me.cryo.zombierool.block.system.PerksSystem.PerksAColaDummyBlock;
import me.cryo.zombierool.block.system.PerksSystem.DummyPart;
import me.cryo.zombierool.block.system.MysteryBoxSystem.MysteryBoxBlock;
import me.cryo.zombierool.block.system.MysteryBoxSystem.MysteryBoxBlockEntity;
import me.cryo.zombierool.block.system.ObstacleDoorSystem.ObstacleDoorBlock;
import me.cryo.zombierool.block.system.BlindBuySystem.BlindBuyCabinetBlock;
import me.cryo.zombierool.block.system.BlindBuySystem.BlindBuyCabinetBlockEntity;
import me.cryo.zombierool.block.system.BuyWallWeaponSystem.BuyWallWeaponBlock;
import me.cryo.zombierool.block.system.BuyWallWeaponSystem.BuyWallWeaponBlockEntity;
import me.cryo.zombierool.block.DerWunderfizzBlock;
import me.cryo.zombierool.block.entity.DerWunderfizzBlockEntity;
import me.cryo.zombierool.block.AmmoCrateBlock;
import me.cryo.zombierool.block.system.PackAPunchSystem.PackAPunchBlock;
import me.cryo.zombierool.block.system.PackAPunchSystem.PackAPunchBlockEntity;
import me.cryo.zombierool.block.system.DefenseDoorSystem;
import me.cryo.zombierool.block.system.DefenseWallSystem;
import me.cryo.zombierool.block.system.MeteoriteEasterEgg;
import me.cryo.zombierool.gameplay.PerksManager;
import me.cryo.zombierool.item.IngotSaleItem;
import me.cryo.zombierool.client.ClientPlayerDownSoundManager;
import me.cryo.zombierool.client.ClientInteractableManager;
import me.cryo.zombierool.core.system.WeaponFacade;
import me.cryo.zombierool.core.system.WeaponSystem;
import me.cryo.zombierool.api.IReloadable;
import me.cryo.zombierool.init.ZombieroolModSounds;
import me.cryo.zombierool.init.ZombieroolModMobEffects;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;
@Mod.EventBusSubscriber(modid = "zombierool", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class KeyInputHandler {
    public static boolean isLocalPlayerDown = false;
    public static final Set<UUID> downPlayers = new HashSet<>();
    public static long reviveBarStartTime = 0;
    public static UUID revivingTargetUUID = null;
    private static int clientAmmoCratePrice = 2500;
    private static boolean clientCanPurchaseAmmo = true;
    private static int ammoCrateInfoRequestCooldown = 0;
    private static boolean keyWasDown = false;
    private static boolean wasLethalDown = false;
    private static boolean wasEquipmentDown, wasTacticalDown;
    public static int clientGrenadeCookTimer = 0;
    public static void clearTeleportInput(){wasLethalDown=wasEquipmentDown=wasTacticalDown=keyWasDown=false;clientGrenadeCookTimer=0;revivingTargetUUID=null;reviveBarStartTime=0;}
    private static final List<Component> activeHUDMessages = new ArrayList<>();
    public static BlockPos clientActiveWunderfizzPosition = null;
    private static long clientReviveDuration = 120;
    private static BlockPos targetInteractPos = null;
    private static InteractionType targetInteractType = null;
    private static String targetInteractCustomId = null;
    private static class InteractionCandidate {
        BlockPos pos;
        InteractionType type;
        Component message;
        String customId;
        InteractionCandidate(BlockPos pos, InteractionType type, Component message) {
            this.pos = pos;
            this.type = type;
            this.message = message;
        }
    }
    public static void updateAmmoCrateInfo(int price, boolean canPurchase, String hudMessage) {
        clientAmmoCratePrice = price;
        clientCanPurchaseAmmo = canPurchase;
    }
    public static void setClientReviveDuration(long duration) {
        clientReviveDuration = duration;
    }
    public static void setActiveWunderfizzPosition(BlockPos pos) {
        clientActiveWunderfizzPosition = pos;
    }
    public static BlockPos getActiveWunderfizzPosition() {
        return clientActiveWunderfizzPosition;
    }
    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        isLocalPlayerDown = false;
        downPlayers.clear();
        reviveBarStartTime = 0;
        revivingTargetUUID = null;
        clientActiveWunderfizzPosition = null;
        activeHUDMessages.clear();
        targetInteractPos = null;
        targetInteractType = null;
        targetInteractCustomId = null;
        ClientPlayerDownSoundManager.stopLastStandSound();
        clientGrenadeCookTimer = 0;
        wasLethalDown = false;
        wasEquipmentDown = wasTacticalDown = false;
        keyWasDown = false;
    }
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if((me.cryo.zombierool.gameplay.TeleporterPlayerLock.active(mc.player)||me.cryo.zombierool.gameplay.LunarEquipment.busy(mc.player)))return;
        if (mc.isPaused()) return;
        if (mc.screen != null) {
            me.cryo.zombierool.client.BrutusUnlockClient.cancel();
            me.cryo.zombierool.client.BuildableClient.cancelHold();
            if(wasEquipmentDown || wasTacticalDown) {
                NetworkHandler.INSTANCE.sendToServer(new me.cryo.zombierool.network.packet.C2SEquipmentStatePacket(0,0));
                wasEquipmentDown=wasTacticalDown=false;
            }
            if (wasLethalDown) {
                NetworkHandler.INSTANCE.sendToServer(new C2SUpdateLethalStatePacket(2));
                wasLethalDown = false;
                clientGrenadeCookTimer = 0;
            }
            keyWasDown = false;
            return;
        }
        LocalPlayer player = mc.player;
        boolean equipmentDown=KeyBindings.EQUIPMENT_KEY.isDown(), tacticalDown=KeyBindings.TACTICAL_GRENADE_KEY.isDown();
        if(equipmentDown!=wasEquipmentDown) NetworkHandler.INSTANCE.sendToServer(new me.cryo.zombierool.network.packet.C2SEquipmentStatePacket(1,equipmentDown?1:2));
        if(tacticalDown!=wasTacticalDown) NetworkHandler.INSTANCE.sendToServer(new me.cryo.zombierool.network.packet.C2SEquipmentStatePacket(2,tacticalDown?1:2));
        wasEquipmentDown=equipmentDown;wasTacticalDown=tacticalDown;
        boolean isLethalDown = KeyBindings.LETHAL_GRENADE_KEY.isDown();
        if (isLethalDown) {
            if (!wasLethalDown) {
                boolean foundGrenadeToPickup = false;
                Entity nearest = null;
                double nearestDist = 6.25D;
                Vec3 eye = mc.player.getEyePosition();
                Vec3 look = mc.player.getLookAngle();
                AABB searchBox = mc.player.getBoundingBox().inflate(2.5);
                for (Entity e : mc.level.getEntitiesOfClass(me.cryo.zombierool.item.throwable.ThrowableCore.BaseThrowableEntity.class, searchBox)) {
                    if (!e.isAlive()) continue;
                    double dist = mc.player.distanceToSqr(e);
                    if (dist > nearestDist) continue;
                    Vec3 toGrenade = e.position().subtract(eye);
                    double len = toGrenade.length();
                    if (len < 1.0E-4) continue;
                    double dot = look.dot(toGrenade.scale(1.0 / len));
                    if (dot < 0.35D && dist > 2.25D) continue;
                    nearest = e;
                    nearestDist = dist;
                }
                if (nearest != null) {
                    NetworkHandler.INSTANCE.sendToServer(new C2SThrowBackGrenadePacket(nearest.getId()));
                    foundGrenadeToPickup = true;
                }
                if (!foundGrenadeToPickup) {
                    NetworkHandler.INSTANCE.sendToServer(new C2SUpdateLethalStatePacket(1));
                    clientGrenadeCookTimer = 0;
                }
            } else {
                if (clientGrenadeCookTimer < 100) {
                    clientGrenadeCookTimer++;
                }
            }
        } else {
            if (wasLethalDown) {
                NetworkHandler.INSTANCE.sendToServer(new C2SUpdateLethalStatePacket(2));
            }
            clientGrenadeCookTimer = 0;
        }
        wasLethalDown = isLethalDown;
        if (isLocalPlayerDown) {
            me.cryo.zombierool.client.BrutusUnlockClient.cancel();
            me.cryo.zombierool.client.BuildableClient.cancelHold();
            keyWasDown = KeyBindings.REPAIR_AND_PURCHASE_KEY.isDown();
            reviveBarStartTime = 0;
            revivingTargetUUID = null;
            return;
        }
        boolean isFDown = KeyBindings.REPAIR_AND_PURCHASE_KEY.isDown();
        Player detectedReviveTarget = null;
        double minDistSq = 2.25;
        for (Player p : mc.level.players()) {
            if (p.getUUID().equals(player.getUUID())) continue;
            if (downPlayers.contains(p.getUUID()) && p.distanceToSqr(player) < minDistSq) {
                detectedReviveTarget = p;
                break;
            }
        }
        if (isFDown && detectedReviveTarget != null && !player.isSpectator()) {
            NetworkHandler.INSTANCE.sendToServer(new C2SReviveAttemptPacket(detectedReviveTarget.getUUID(), false));
        } else if (keyWasDown && revivingTargetUUID != null) {
            boolean shouldCancelClientSide = !isFDown || detectedReviveTarget == null || !detectedReviveTarget.getUUID().equals(revivingTargetUUID);
            if (shouldCancelClientSide) {
                player.displayClientMessage(Component.translatable("message.zombierool.down.cancel_invalid").withStyle(ChatFormatting.RED), true);
                NetworkHandler.INSTANCE.sendToServer(new C2SReviveAttemptPacket(revivingTargetUUID, true));
            }
        }
        scanForInteractions(player, mc);
        var heldRepair=me.cryo.zombierool.client.RepairLoopClient.selectTarget(isFDown&&detectedReviveTarget==null&&!player.isSpectator(),targetInteractType==InteractionType.REPAIR_BARRICADE?targetInteractPos:null);
        if(heldRepair!=null){targetInteractType=InteractionType.REPAIR_BARRICADE;targetInteractPos=heldRepair;}
        me.cryo.zombierool.client.RepairLoopClient.update(heldRepair);
        me.cryo.zombierool.client.BrutusUnlockClient.update(isFDown&&detectedReviveTarget==null,targetInteractType==InteractionType.BRUTUS_UNLOCK?targetInteractPos:null);
        me.cryo.zombierool.client.BuildableClient.updateHold(isFDown&&detectedReviveTarget==null&&!player.isSpectator(),targetInteractType==InteractionType.BUILDABLE?targetInteractPos:null);
        if (isFDown && !KeyInputHandler.isLocalPlayerDown && !player.isSpectator()) {
            if (targetInteractType == InteractionType.REPAIR_BARRICADE && targetInteractPos != null) {
                // The server owns repair cadence. Retrying while held prevents a slightly early
                // packet from costing another complete plank interval.
                NetworkHandler.INSTANCE.sendToServer(new C2SUnifiedInteractPacket(targetInteractPos, InteractionType.REPAIR_BARRICADE));
            }
        }
        if (isFDown && !keyWasDown && !player.isSpectator()) {
            if (revivingTargetUUID == null && detectedReviveTarget == null && me.cryo.zombierool.client.PortableEquipmentClient.contextHint()!=null) {
                me.cryo.zombierool.client.PortableEquipmentClient.contextAction();
            } else if (revivingTargetUUID == null && detectedReviveTarget == null) {
                if (targetInteractType != null && targetInteractType != InteractionType.REPAIR_BARRICADE && targetInteractType != InteractionType.BRUTUS_UNLOCK && targetInteractPos != null && !(targetInteractType==InteractionType.BUILDABLE&&me.cryo.zombierool.client.BuildableClient.requiresHold(targetInteractPos))) {
                    NetworkHandler.INSTANCE.sendToServer(new C2SUnifiedInteractPacket(targetInteractPos, targetInteractType));
                } else if (targetInteractCustomId != null) {
                    NetworkHandler.INSTANCE.sendToServer(new C2SUnifiedInteractPacket(player.blockPosition(), InteractionType.ACTION_KEY));
                } else if (targetInteractPos == null && targetInteractCustomId == null) {
                    NetworkHandler.INSTANCE.sendToServer(new C2SUnifiedInteractPacket(player.blockPosition(), InteractionType.ACTION_KEY));
                }
            }
        }
        keyWasDown = isFDown;
        if (ammoCrateInfoRequestCooldown > 0) {
            ammoCrateInfoRequestCooldown--;
        }
    }
    private static boolean isBlockedByWall(Level level, Vec3 start, Vec3 end, BlockPos targetPos) {
        net.minecraft.world.level.ClipContext context = new net.minecraft.world.level.ClipContext(
                start, end,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,
                Minecraft.getInstance().player
        );
        net.minecraft.world.phys.BlockHitResult result = level.clip(context);
        if (result.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            BlockPos hitPos = result.getBlockPos();
            if(targetPos!=null&&level.getBlockState(targetPos).getBlock() instanceof me.cryo.zombierool.block.system.TeleporterSystem.Platform&&level.getBlockState(hitPos).getBlock() instanceof me.cryo.zombierool.block.system.TeleporterSystem.Platform&&me.cryo.zombierool.block.system.TeleporterSystem.center(level.getBlockState(targetPos),targetPos).equals(me.cryo.zombierool.block.system.TeleporterSystem.center(level.getBlockState(hitPos),hitPos)))return false;
            if (targetPos != null && (hitPos.equals(targetPos)||DefenseDoorSystem.sameRepairDoor(level,targetPos,hitPos)||me.cryo.zombierool.gameplay.BrutusMachineLocks.machineRoot(level,hitPos).equals(me.cryo.zombierool.gameplay.BrutusMachineLocks.machineRoot(level,targetPos)))) {
                return false;
            }
            return true;
        }
        return false;
    }
    private static void scanForInteractions(LocalPlayer player, Minecraft mc) {
        activeHUDMessages.clear();
        targetInteractPos = null;
        targetInteractType = null;
        targetInteractCustomId = null;
        if (player.isSpectator()) return;
        var wardenHint=me.cryo.zombierool.client.PortableEquipmentClient.contextHint();
        if(wardenHint!=null){activeHUDMessages.add(wardenHint);return;}
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getViewVector(1.0f);
        String actionKey = KeyBindings.REPAIR_AND_PURCHASE_KEY.getTranslatedKeyMessage().getString().toUpperCase();
        double bestScore = Double.MAX_VALUE;
        InteractionCandidate bestCandidate = null;
        double maxDistSq = 7.5;
        if(!player.isCreative())for (me.cryo.zombierool.core.manager.InteractableManager.Interactable inter : ClientInteractableManager.getInteractables().values()) {
            double distSq = eyePos.distanceToSqr(inter.pos);
            if (distSq <= inter.radius * inter.radius) {
                Vec3 dir = inter.pos.subtract(eyePos).normalize();
                double dot = lookVec.dot(dir);
                if (distSq < 2.0 || dot > 0.4) {
                    if (isBlockedByWall(mc.level, eyePos, inter.pos, null)) continue;
                    double score = distSq - (dot * 10.0);
                    if (score < bestScore) {
                        bestScore = score;
                        String msg = Component.translatable(inter.langKey).getString().replace("%key%", actionKey);
                        bestCandidate = new InteractionCandidate(null, InteractionType.ACTION_KEY, Component.literal(msg).withStyle(ChatFormatting.YELLOW));
                        bestCandidate.customId = inter.id;
                    }
                }
            }
        }
        BlockPos pPos = player.blockPosition();
        for (BlockPos iterPos : BlockPos.betweenClosed(pPos.offset(-3, -3, -3), pPos.offset(3, 3, 3))) {
            BlockPos pos = iterPos.immutable();
            BlockState state = mc.level.getBlockState(pos);
            if (state.isAir()&&!me.cryo.zombierool.client.BuildableClient.hasTarget(pos)||player.isCreative()&&!(state.getBlock() instanceof me.cryo.zombierool.block.system.TeleporterSystem.Platform)) continue;
            if(me.cryo.zombierool.client.BuildableClient.isPickup(pos)&&!me.cryo.zombierool.client.BuildableClient.aimedPickup(player,pos))continue;
            Vec3 blockCenter = Vec3.atCenterOf(pos);
            double distSq = eyePos.distanceToSqr(blockCenter);
            if (distSq > maxDistSq) continue;
            Vec3 dirToBlock = blockCenter.subtract(eyePos).normalize();
            double dot = lookVec.dot(dirToBlock);
            if (distSq >= 2.0 && dot < 0.4) continue;
            boolean isMeteorite = state.getBlock() instanceof MeteoriteEasterEgg.MeteoriteBlock;
            if (!isMeteorite && isBlockedByWall(mc.level, eyePos, blockCenter, pos)) continue;
            double score = distSq - (dot * 10.0);
            if (score < bestScore) {
                InteractionCandidate cand = evaluateBlock(state, pos, player, mc.level, actionKey);
                if (cand != null) {
                    bestScore = score;
                    bestCandidate = cand;
                }
            }
        }
        if (bestCandidate != null) {
            targetInteractPos = bestCandidate.pos;
            targetInteractType = bestCandidate.type;
            targetInteractCustomId = bestCandidate.customId;
            if (bestCandidate.message != null && !bestCandidate.message.getString().isEmpty()) {
                activeHUDMessages.add(bestCandidate.message);
            }
        }
    }
    private static boolean canCutShare(Player player, Level level, java.util.UUID buyer) {
        return buyer != null && buyer.equals(player.getUUID()) && level.players().size() > 1;
    }

    private static InteractionCandidate evaluateBlock(BlockState state, BlockPos pos, LocalPlayer player, Level level, String actionKey) {
        Block block = state.getBlock();
        if(block instanceof me.cryo.zombierool.gameplay.MapArmor.Station station)return new InteractionCandidate(pos,InteractionType.ARMOR_STATION,me.cryo.zombierool.gameplay.MapArmor.hint(player,station.set,actionKey));
        var buildablePos=me.cryo.zombierool.block.system.BuildableBlocks.root(level,pos);
        var buildableHint = me.cryo.zombierool.client.BuildableClient.hint(buildablePos, actionKey);
        if (buildableHint != null) return new InteractionCandidate(buildablePos, InteractionType.BUILDABLE, buildableHint);
        if(block instanceof me.cryo.zombierool.block.system.LunarStation.StationBlock station)
            return new InteractionCandidate(pos,InteractionType.LUNAR_HELMET_STATION,me.cryo.zombierool.block.system.LunarStation.hint(player,station,actionKey));
        if(block instanceof me.cryo.zombierool.block.system.TraversalSystem.TraversalBlock routeBlock
                && routeBlock.kind==me.cryo.zombierool.block.system.TraversalSystem.Kind.ZIPLINE){
            pos=me.cryo.zombierool.block.system.TraversalSystem.lower(level,pos);
            var be=level.getBlockEntity(pos);
            if(be instanceof me.cryo.zombierool.block.system.TraversalSystem.Anchor marker){
                var root=me.cryo.zombierool.block.system.TraversalSystem.entry(level,marker.root);
                if(root!=null&&root.allowPlayers&&root.ready()&&(pos.equals(root.getBlockPos())||root.bidirectional&&pos.equals(root.exit)))
                    return new InteractionCandidate(pos,InteractionType.ZIPLINE,Component.translatable("message.zombierool.zipline.use",actionKey,root.cost));
            }
            return null;
        }
        if (block instanceof me.cryo.zombierool.block.system.TeleporterSystem.Platform
                || block instanceof me.cryo.zombierool.block.system.TeleporterSystem.ConditionSwitch) {
            var pad=me.cryo.zombierool.block.system.TeleporterSystem.pad(level,pos);
            if(pad!=null){
                if(pad.config.getBoolean("invisible")&&!player.isCreative()||pad.role().equals("RECEIVER")&&!pad.canConfirm&&!player.isCreative())return null;
                Component label=pad.interactionHint(player.isCreative(),actionKey);
                return new InteractionCandidate(pos,InteractionType.TELEPORTER,label.copy().withStyle(ChatFormatting.AQUA));
            }
        }
        if (level.getBlockEntity(pos) instanceof me.cryo.zombierool.block.system.MapDeviceSystem.Device device &&
                (device.kind() == me.cryo.zombierool.block.system.MapDeviceSystem.Kind.CONTROL || device.kind() == me.cryo.zombierool.block.system.MapDeviceSystem.Kind.TURRET)) {
            Component label;
            if(device.remaining>0 || device.linkedActive>0 || state.getValue(me.cryo.zombierool.block.system.MapDeviceSystem.DeviceBlock.ACTIVE)) label=Component.translatable("message.zombierool.trap.active");
            else if(device.cooldown>0 || device.linkedCooldown>0) label=Component.translatable("message.zombierool.trap.cooldown_seconds",(Math.max(device.cooldown,device.linkedCooldown)+19)/20);
            else if(!device.enabled) label=Component.translatable("message.zombierool.trap.unavailable");
            else if(!device.powerAvailable) label=Component.translatable("message.zombierool.trap.no_power");
            else label=Component.translatable("message.zombierool.trap.activate",actionKey,device.trapName(),device.cost);
            return new InteractionCandidate(pos, InteractionType.TRAP, label.copy().withStyle(ChatFormatting.WHITE));
        }
        if (block instanceof me.cryo.zombierool.block.PowerSwitchBlock) {
            if (!state.getValue(me.cryo.zombierool.block.PowerSwitchBlock.POWERED)) {
                return new InteractionCandidate(pos, InteractionType.POWER_SWITCH, Component.translatable("message.zombierool.power_switch.turn_on", actionKey).withStyle(ChatFormatting.YELLOW));
            }
            return null;
        }
        if (block instanceof PerksAColaDummyBlock) {
            BlockPos mainPos = state.getValue(PerksAColaDummyBlock.PART) == DummyPart.LOWER ? pos.above() : pos.below();
            BlockState mainState = level.getBlockState(mainPos);
            if (mainState.getBlock() instanceof PerksAColaBlock) {
                return evaluateBlock(mainState, mainPos, player, level, actionKey);
            }
            return null;
        }
        if (block instanceof PerksAColaBlock && me.cryo.zombierool.client.BrutusChains.locked(pos))return new InteractionCandidate(pos,InteractionType.BRUTUS_UNLOCK,Component.translatable("message.zombierool.brutus.unlock_prompt",actionKey,me.cryo.zombierool.client.BrutusChains.unlockCost).withStyle(ChatFormatting.GOLD));
        if (block instanceof PerksAColaBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof PerksAColaBlockEntity perksBE) {
                boolean powered = perksBE.isPowered() || (state.hasProperty(PerksAColaBlock.POWERED) && state.getValue(PerksAColaBlock.POWERED));
                String perkId = perksBE.getSavedPerkId();
                PerksManager.Perk perk = PerksManager.ALL_PERKS.get(perkId);
                if (perk != null) {
                    net.minecraft.world.effect.MobEffect effect = perk.getAssociatedEffect();
                    if (!powered) {
                        return new InteractionCandidate(pos, InteractionType.PERK, Component.translatable("message.zombierool.power_required").withStyle(ChatFormatting.RED));
                    } else if (PerksManager.getPerkCount(player) >= PerksManager.getMaxPerks(player) && (effect == null || !player.hasEffect(effect))) {
                        return new InteractionCandidate(pos, InteractionType.PERK, Component.translatable("message.zombierool.max_perks", PerksManager.getMaxPerks(player)).withStyle(ChatFormatting.RED));
                    } else if (effect != null && player.hasEffect(effect)) {
                        return new InteractionCandidate(pos, InteractionType.PERK, Component.translatable("message.zombierool.already_have_perk", perk.getName()).withStyle(ChatFormatting.GREEN));
                    } else {
                        int price = perksBE.getSavedPrice();
                        boolean hasIngot = hasIngot(player);
                        if (hasIngot) {
                            return new InteractionCandidate(pos, InteractionType.PERK, Component.translatable("message.zombierool.buy_perk_ingot", actionKey, perk.getName()).withStyle(ChatFormatting.WHITE));
                        } else {
                            return new InteractionCandidate(pos, InteractionType.PERK, Component.translatable("message.zombierool.buy_perk", actionKey, perk.getName(), price).withStyle(ChatFormatting.WHITE));
                        }
                    }
                }
            }
            return null;
        }
        if(block instanceof MysteryBoxBlock&&state.getValue(MysteryBoxBlock.PART)){
            var root=me.cryo.zombierool.gameplay.BrutusMachineLocks.machineRoot(level,pos);
            if(me.cryo.zombierool.client.BrutusChains.locked(root))return evaluateBlock(level.getBlockState(root),root,player,level,actionKey);
        }
        if (block instanceof MysteryBoxBlock && !state.getValue(MysteryBoxBlock.PART) && me.cryo.zombierool.client.BrutusChains.locked(pos))return new InteractionCandidate(pos,InteractionType.BRUTUS_UNLOCK,Component.translatable("message.zombierool.brutus.unlock_prompt",actionKey,me.cryo.zombierool.client.BrutusChains.unlockCost).withStyle(ChatFormatting.GOLD));
        if (block instanceof MysteryBoxBlock && !state.getValue(MysteryBoxBlock.PART)) {
            if (!state.getValue(MysteryBoxBlock.ACTIVE)) {
                return new InteractionCandidate(pos, InteractionType.MYSTERY_BOX, Component.translatable("message.zombierool.mystery_box.not_here").withStyle(ChatFormatting.GRAY));
            } else {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof MysteryBoxBlockEntity mysteryBox) {
                    if (mysteryBox.getBoxState() == 0) {
                        return new InteractionCandidate(pos, InteractionType.MYSTERY_BOX, Component.translatable("message.zombierool.mystery_box.buy", actionKey, mysteryBox.getConfiguredPrice()).withStyle(ChatFormatting.WHITE));
                    } else if (mysteryBox.getBoxState() == 1) {
                        return new InteractionCandidate(pos, InteractionType.MYSTERY_BOX, Component.translatable("message.zombierool.mystery_box.searching").withStyle(ChatFormatting.YELLOW));
                    } else if (mysteryBox.getBoxState() == 2 && !mysteryBox.isTeddy()) {
                        if (mysteryBox.isShared()) {
                            if (canCutShare(player, level, mysteryBox.getBuyerUUID())) {
                                return new InteractionCandidate(pos, InteractionType.MYSTERY_BOX, Component.translatable("message.zombierool.mystery_box.shared_waiting").withStyle(ChatFormatting.GOLD));
                            }
                            return new InteractionCandidate(pos, InteractionType.MYSTERY_BOX, Component.translatable("message.zombierool.mystery_box.take_shared", actionKey).withStyle(ChatFormatting.GREEN));
                        }
                        if (canCutShare(player, level, mysteryBox.getBuyerUUID())) {
                            return new InteractionCandidate(pos, InteractionType.MYSTERY_BOX, Component.translatable("message.zombierool.mystery_box.take_or_share", actionKey).withStyle(ChatFormatting.GREEN));
                        }
                        return new InteractionCandidate(pos, InteractionType.MYSTERY_BOX, Component.translatable("message.zombierool.mystery_box.take", actionKey).withStyle(ChatFormatting.GREEN));
                    }
                }
            }
            return null;
        }
        if (block instanceof DerWunderfizzBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof DerWunderfizzBlockEntity wunderfizz) {
                DerWunderfizzBlockEntity.WunderfizzState stateEnum = wunderfizz.getState();
                boolean isActivePosition = clientActiveWunderfizzPosition != null && clientActiveWunderfizzPosition.equals(pos);
                if (stateEnum == DerWunderfizzBlockEntity.WunderfizzState.IDLE) {
                    if (!isActivePosition) {
                        return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_BUY, Component.translatable("message.zombierool.wunderfizz.not_here").withStyle(ChatFormatting.RED));
                    } else if (!state.getValue(DerWunderfizzBlock.POWERED)) {
                        return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_BUY, Component.translatable("message.zombierool.power_required").withStyle(ChatFormatting.RED));
                    } else {
                        boolean hasIngot = hasIngot(player);
                        if (hasIngot) {
                            return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_BUY, Component.translatable("message.zombierool.wunderfizz.buy_ingot", actionKey).withStyle(ChatFormatting.WHITE));
                        } else {
                            return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_BUY, Component.translatable("message.zombierool.wunderfizz.buy", actionKey, 1500).withStyle(ChatFormatting.WHITE));
                        }
                    }
                } else {
                    if (wunderfizz.getState() == DerWunderfizzBlockEntity.WunderfizzState.READY && wunderfizz.getSelectedPerkId() != null) {
                        if (wunderfizz.isShared()) {
                            if (canCutShare(player, level, wunderfizz.getBuyerUUID())) {
                                return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_COLLECT, Component.translatable("message.zombierool.wunderfizz.shared_waiting").withStyle(ChatFormatting.GOLD));
                            }
                            return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_COLLECT, Component.translatable("message.zombierool.wunderfizz.take_shared", actionKey).withStyle(ChatFormatting.GREEN));
                        }
                        if (canCutShare(player, level, wunderfizz.getBuyerUUID())) {
                            return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_COLLECT, Component.translatable("message.zombierool.wunderfizz.take_or_share", actionKey).withStyle(ChatFormatting.GREEN));
                        }
                        return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_COLLECT, Component.translatable("message.zombierool.wunderfizz.collect", actionKey).withStyle(ChatFormatting.GREEN));
                    } else if (wunderfizz.getSelectedPerkId() != null) {
                        return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_COLLECT, Component.translatable("message.zombierool.wunderfizz.collect", actionKey).withStyle(ChatFormatting.GREEN));
                    } else {
                        return new InteractionCandidate(pos, InteractionType.WUNDERFIZZ_COLLECT, Component.translatable("message.zombierool.wunderfizz.preparing").withStyle(ChatFormatting.YELLOW));
                    }
                }
            }
            return null;
        }
        if (block instanceof BlindBuyCabinetBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof BlindBuyCabinetBlockEntity cabinet) {
                boolean isOpen = state.getValue(BlindBuyCabinetBlock.OPEN);
                int price = cabinet.getPrice();
                if (!isOpen) {
                    return new InteractionCandidate(pos, InteractionType.BLIND_BUY_CABINET, Component.translatable("message.zombierool.blind_buy.buy", actionKey, price).withStyle(ChatFormatting.WHITE));
                } else {
                    net.minecraft.world.item.ItemStack weapon = cabinet.getWeapon();
                    String wpnName = weapon.getHoverName().getString();
                    boolean isTacz = WeaponFacade.isTaczWeapon(weapon);
                    me.cryo.zombierool.core.system.WeaponSystem.Definition def = WeaponFacade.getDefinition(weapon);
                    net.minecraft.world.item.ItemStack existing = net.minecraft.world.item.ItemStack.EMPTY;
                    String wId = WeaponFacade.getWeaponId(weapon);
                    for (net.minecraft.world.item.ItemStack s : player.getInventory().items) {
                        if (isTacz && WeaponFacade.isTaczWeapon(s)) {
                            if (wId.equals(s.getOrCreateTag().getString("GunId"))) { existing = s; break; }
                        } else if (!isTacz && def != null && WeaponFacade.isWeapon(s)) {
                            me.cryo.zombierool.core.system.WeaponSystem.Definition d = WeaponFacade.getDefinition(s);
                            if (d != null && d.id.replace("zombierool:", "").equals(def.id.replace("zombierool:", ""))) { existing = s; break; }
                        } else if (!isTacz && def == null && s.getItem() == weapon.getItem()) {
                            existing = s; break;
                        }
                    }
                    if (!existing.isEmpty()) {
                        int ammoPrice = Math.max(1, price / 2);
                        if (WeaponFacade.isPackAPunched(existing)) ammoPrice += 5000;
                        return new InteractionCandidate(pos, InteractionType.BLIND_BUY_CABINET, Component.translatable("message.zombierool.blind_buy.refill", actionKey, wpnName, ammoPrice).withStyle(ChatFormatting.WHITE));
                    } else {
                        return new InteractionCandidate(pos, InteractionType.BLIND_BUY_CABINET, Component.translatable("message.zombierool.blind_buy.buy_revealed", actionKey, wpnName, price).withStyle(ChatFormatting.WHITE));
                    }
                }
            }
            return null;
        }
        if (block instanceof AmmoCrateBlock) {
            if (ammoCrateInfoRequestCooldown <= 0) {
                NetworkHandler.INSTANCE.sendToServer(new C2SRequestAmmoCrateInfoPacket());
                ammoCrateInfoRequestCooldown = 20;
            }
            if (clientCanPurchaseAmmo) {
                return new InteractionCandidate(pos, InteractionType.AMMO_CRATE, Component.translatable("message.zombierool.ammo_crate.hud_refill", actionKey, clientAmmoCratePrice).withStyle(ChatFormatting.WHITE));
            } else {
                return new InteractionCandidate(pos, InteractionType.AMMO_CRATE, Component.translatable("message.zombierool.ammo_crate.hud_already_purchased").withStyle(ChatFormatting.RED));
            }
        }
        if (block instanceof PackAPunchBlock) {
            BlockEntity te = level.getBlockEntity(pos);
            if (te instanceof PackAPunchBlockEntity be) {
                boolean powered = state.getValue(PackAPunchBlock.POWERED);
                boolean hasIngot = hasIngot(player);
                int price = be.getPrice();
                int beState = be.getState();
                Component text;
                if (!powered) {
                    text = Component.translatable("message.zombierool.power_required").withStyle(ChatFormatting.RED);
                } else if (beState == 2) {
                    text = Component.translatable("message.zombierool.packapunch.retrieve", actionKey).withStyle(ChatFormatting.GREEN);
                } else if (beState == 1) {
                    text = Component.translatable("message.zombierool.packapunch.upgrading").withStyle(ChatFormatting.YELLOW);
                } else {
                    if (hasIngot) {
                        text = Component.translatable("message.zombierool.packapunch.upgrade_ingot", actionKey).withStyle(ChatFormatting.WHITE);
                    } else {
                        text = Component.translatable("message.zombierool.packapunch.upgrade", actionKey, price).withStyle(ChatFormatting.WHITE);
                    }
                }
                return new InteractionCandidate(pos, InteractionType.PACK_A_PUNCH, text);
            }
            return null;
        }
        if (block instanceof me.cryo.zombierool.block.system.BuyWallWeaponSystem.BuyWallWeaponBlock) {
            BlockEntity te = level.getBlockEntity(pos);
            if (te instanceof me.cryo.zombierool.block.system.BuyWallWeaponSystem.BuyWallWeaponBlockEntity be) {
                Direction facing = state.getValue(me.cryo.zombierool.block.system.BuyWallWeaponSystem.BuyWallWeaponBlock.FACING);

            Vec3 blockCenter = Vec3.atCenterOf(pos);
                Vec3 faceNormal = new Vec3(facing.getStepX(), facing.getStepY(), facing.getStepZ());
                Vec3 dirFromPlayer = blockCenter.subtract(player.getEyePosition()).normalize();
                if (dirFromPlayer.dot(faceNormal) > -0.2) return null;
                int basePrice = be.getPrice();
                if (basePrice <= 0) return null;
                net.minecraft.world.item.ItemStack weaponOnWall = net.minecraft.world.item.ItemStack.EMPTY;
                var opt = be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, null).resolve();
                if (opt.isPresent()) {
                    weaponOnWall = opt.get().getStackInSlot(0);
                } else if (be.getItemToSell() != null) {
                    net.minecraft.world.item.Item item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(be.getItemToSell());
                    if (item != null && item != net.minecraft.world.item.Items.AIR) {
                        weaponOnWall = new net.minecraft.world.item.ItemStack(item);
                    }
                }
                if (weaponOnWall.isEmpty()) return null;
                boolean isTacz = WeaponFacade.isTaczWeapon(weaponOnWall);
                WeaponSystem.Definition def = WeaponFacade.getDefinition(weaponOnWall);
                boolean isReloadable = isTacz || def != null || weaponOnWall.getItem() instanceof IReloadable;
                boolean playerHasBaseItem = false;
                boolean playerHasUpgradedItem = false;
                if (isReloadable) {
                    for (net.minecraft.world.item.ItemStack s : player.getInventory().items) {
                        if (isTacz && WeaponFacade.isTaczWeapon(s)) {
                            String wallId = weaponOnWall.getOrCreateTag().getString("GunId");
                            String invId = s.getOrCreateTag().getString("GunId");
                            if (wallId.equals(invId)) {
                                if (WeaponFacade.isPackAPunched(s)) playerHasUpgradedItem = true;
                                else playerHasBaseItem = true;
                            }
                        } else if (!isTacz && def != null && WeaponFacade.isWeapon(s)) {
                            WeaponSystem.Definition d = WeaponFacade.getDefinition(s);
                            if (d != null && d.id.replace("zombierool:", "").equals(def.id.replace("zombierool:", ""))) {
                                if (WeaponFacade.isPackAPunched(s)) playerHasUpgradedItem = true;
                                else playerHasBaseItem = true;
                            }
                        } else if (!isTacz && def == null && s.getItem() == weaponOnWall.getItem()) {
                            if (WeaponFacade.isPackAPunched(s)) playerHasUpgradedItem = true;
                            else playerHasBaseItem = true;
                        }
                    }
                }
                String wpnName;
                if (def != null) {
                    if (def.name != null && (def.name.startsWith("weapon.") || def.name.startsWith("item.") || def.name.contains("zombierool."))) {
                        wpnName = Component.translatable(def.name).getString();
                    } else {
                        wpnName = def.name != null ? def.name : "Unknown Weapon";
                    }
                } else if (isTacz) {
                    String gunId = weaponOnWall.getOrCreateTag().getString("GunId");
                    if (!gunId.isEmpty()) {
                        ResourceLocation loc = new ResourceLocation(gunId);
                        String translatableKey = String.format("gun.%s.%s.name", loc.getNamespace(), loc.getPath());
                        Component translated = Component.translatable(translatableKey);
                        wpnName = translated.getString();
                        if (wpnName.equals(translatableKey)) {
                            wpnName = loc.getPath().replace("_", " ").toUpperCase();
                        }
                    } else {
                        wpnName = weaponOnWall.getHoverName().getString();
                    }
                } else {
                    wpnName = weaponOnWall.getHoverName().getString();
                }
                Component text;
                if (isReloadable) {
                    if (playerHasUpgradedItem) {
                        int rechargePrice = (basePrice / 2) + 5000;
                        text = Component.translatable("zombierool.hud.buy_wall_weapon.reload_pap", actionKey, wpnName, rechargePrice).withStyle(ChatFormatting.WHITE);
                    } else if (playerHasBaseItem) {
                        int rechargePrice = Math.max(1, basePrice / 2);
                        text = Component.translatable("zombierool.hud.buy_wall_weapon.reload", actionKey, wpnName, rechargePrice).withStyle(ChatFormatting.WHITE);
                    } else {
                        text = Component.translatable("zombierool.hud.buy_wall_weapon.buy", actionKey, wpnName, basePrice).withStyle(ChatFormatting.WHITE);
                    }
                } else {
                    text = Component.translatable("zombierool.hud.buy_wall_weapon.buy", actionKey, wpnName, basePrice).withStyle(ChatFormatting.WHITE);
                }
                return new InteractionCandidate(pos, InteractionType.WALL_WEAPON, text);
            }
            return null;
        }
        if (block instanceof MeteoriteEasterEgg.MeteoriteBlock && state.getValue(MeteoriteEasterEgg.MeteoriteBlock.ACTIVE)) {
            return new InteractionCandidate(pos, InteractionType.METEORITE, null);
        }
        if (block instanceof me.cryo.zombierool.block.system.ObstacleDoorSystem.ObstacleDoorBlock) {
            BlockEntity te = level.getBlockEntity(pos);
            if (te instanceof me.cryo.zombierool.block.system.ObstacleDoorSystem.ObstacleDoorBlockEntity be) {
                int prix = be.getPrix();
                if (prix > 0) {
                    Component text = Component.translatable("gui.zombierool.overlay.purchase", actionKey, prix).withStyle(ChatFormatting.WHITE);
                    return new InteractionCandidate(pos, InteractionType.OBSTACLE, text);
                }
            }
            return null;
        }
        if (block instanceof DefenseDoorSystem.DefenseDoorBlock) {
            if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > 7.5) return null;
            int stage = state.getValue(DefenseDoorSystem.DefenseDoorBlock.STAGE);
            boolean isPermOpen = state.getValue(DefenseDoorSystem.DefenseDoorBlock.PERMANENTLY_OPEN);
            if (((DefenseDoorSystem.DefenseDoorBlock)block).canRepair(state)) {
                Component text = Component.translatable("gui.zombierool.overlay.repair", actionKey, (5 - stage)).withStyle(ChatFormatting.YELLOW);
                return new InteractionCandidate(pos, InteractionType.REPAIR_BARRICADE, text);
            }
            return null;
        }
        if (block instanceof DefenseWallSystem.DefenseWallBlock || block instanceof DefenseWallSystem.DefenseWallDummyBlock) {
            if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) > 7.5) return null;
            BlockPos mainPos = (block instanceof DefenseWallSystem.DefenseWallDummyBlock dummy) ? dummy.getMainPos(pos, state) : pos;
            BlockState mainState = level.getBlockState(mainPos);
            if (mainState.getBlock() instanceof DefenseWallSystem.DefenseWallBlock) {
                int stage = mainState.getValue(DefenseWallSystem.DefenseWallBlock.STAGE);
                boolean isPermOpen = mainState.getValue(DefenseWallSystem.DefenseWallBlock.PERMANENTLY_OPEN);
                if (!isPermOpen && stage < 7) {
                    Component text = Component.translatable("gui.zombierool.overlay.repair", actionKey, (7 - stage)).withStyle(ChatFormatting.YELLOW);
                    return new InteractionCandidate(pos, InteractionType.REPAIR_BARRICADE, text);
                }
            }
            return null;
        }
        return null;
    }
    private static boolean hasIngot(LocalPlayer player) {
        return player.getInventory().items.stream().anyMatch(s -> s.getItem() instanceof IngotSaleItem);
    }
    @SubscribeEvent
    public static void onRenderUnifiedHints(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || player.isSpectator()) return;
        if (!activeHUDMessages.isEmpty()) {
            Font font = mc.font;
            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();
            int startY = (height / 2) + 15;
            for (Component msg : activeHUDMessages) {
                int x = (width - font.width(msg)) / 2;
                event.getGuiGraphics().drawString(font, msg, x, startY, 0xFFFFFF);
                startY += font.lineHeight + 2;
            }
        }
    }
    @SubscribeEvent
    public static void onRenderReviveBar(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || player.isCreative() || player.isSpectator()) return;
        Player nearbyDownPlayer = null;
        double minDistSq = 2.25;
        for (Player p : mc.level.players()) {
            if (p.getUUID().equals(player.getUUID())) continue;
            if (downPlayers.contains(p.getUUID()) && p.distanceToSqr(player) < minDistSq) {
                nearbyDownPlayer = p;
                break;
            }
        }
        String actionKey = KeyBindings.REPAIR_AND_PURCHASE_KEY.getTranslatedKeyMessage().getString().toUpperCase();
        if (revivingTargetUUID == null && nearbyDownPlayer != null) {
            Component text = Component.translatable("gui.zombierool.overlay.revive", actionKey, nearbyDownPlayer.getName().getString()).withStyle(ChatFormatting.YELLOW);
            Font font = mc.font;
            int width = event.getWindow().getGuiScaledWidth();
            int height = event.getWindow().getGuiScaledHeight();
            int x = (width - font.width(text)) / 2;
            int y = (height / 2) + 45;
            event.getGuiGraphics().drawString(font, text, x, y, 0xFFFFFF);
        }
        if (revivingTargetUUID != null && reviveBarStartTime > 0 && clientReviveDuration > 0) {
            long currentTime = mc.level.getGameTime();
            float progress = (float) (currentTime - reviveBarStartTime) / clientReviveDuration;
            if (progress >= 1.0f) {
                revivingTargetUUID = null;
                reviveBarStartTime = 0;
                return;
            }
            if (progress < 0) progress = 0;
            String targetName = Component.translatable("gui.zombierool.player").getString();
            Player targetPlayer = mc.level.getPlayerByUUID(revivingTargetUUID);
            if (targetPlayer != null) {
                targetName = targetPlayer.getName().getString();
            }
            Component text = Component.translatable("gui.zombierool.overlay.reviving_progress", targetName, (int)(progress * 100));
            Font font = mc.font;
            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();
            int barWidth = 150;
            int barHeight = 10;
            int barX = (width - barWidth) / 2;
            int barY = (height / 2) + 55;
            event.getGuiGraphics().fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF000000);
            int filledWidth = (int) (barWidth * progress);
            event.getGuiGraphics().fill(barX + 1, barY + 1, barX + filledWidth - 1, barY + barHeight - 1, 0xFF00FF00);
            int textX = (width - font.width(text)) / 2;
            int textY = barY - font.lineHeight - 2;
            event.getGuiGraphics().drawString(font, text, textX, textY, 0xFFFFFF);
        }
    }
}
