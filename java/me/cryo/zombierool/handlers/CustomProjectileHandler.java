package me.cryo.zombierool.handlers;

import me.cryo.zombierool.ZombieroolKeys;
import me.cryo.zombierool.gameplay.ExplosionControl;
import me.cryo.zombierool.core.manager.DamageManager;
import me.cryo.zombierool.network.packet.S2CDisplayHitmarkerPacket;
import me.cryo.zombierool.network.NetworkHandler;
import me.cryo.zombierool.network.packet.S2CWeaponVfxPacket;
import me.cryo.zombierool.scripting.LuaScriptManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;
import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber(modid = "zombierool", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CustomProjectileHandler {

    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGH)
    public static void passDefenses(ProjectileImpactEvent event) {
        if(!(event.getEntity() instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof net.minecraft.world.entity.player.Player)
                || arrow.getPersistentData().getBoolean(ZombieroolKeys.EXPLOSIVE)
                || !(event.getRayTraceResult() instanceof net.minecraft.world.phys.BlockHitResult hit))return;
        var state=arrow.level().getBlockState(hit.getBlockPos());
        if(state.getBlock() instanceof me.cryo.zombierool.block.system.DefenseDoorSystem.BaseDefenseDoor
                || state.getBlock() instanceof me.cryo.zombierool.block.system.ObstacleDoorSystem.ObstacleDoorBlock
                || me.cryo.zombierool.block.system.DefenseWallSystem.bulletsPass(state)) {
            if(!arrow.level().isClientSide)me.cryo.zombierool.block.system.GlassDefenseDoorBlock.damage(arrow.level(),hit.getBlockPos());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.level.isClientSide()) {
            Level level = event.level;
            for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, new AABB(BlockPos.ZERO).inflate(10000))) {
                CompoundTag tag = arrow.getPersistentData();
                if (!tag.getBoolean(ZombieroolKeys.CUSTOM_PROJECTILE)) continue;

                String trailVfx = tag.getString(ZombieroolKeys.TRAIL_VFX);
                boolean isPap = tag.getBoolean(ZombieroolKeys.PAP);

                if (level instanceof ServerLevel sl) {
                    if ("RPG".equals(trailVfx)) {
                        sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, arrow.getX(), arrow.getY(), arrow.getZ(), 2, 0.1, 0.1, 0.1, 0.02);
                    } else if ("RAYGUN".equals(trailVfx)) {
                        var end=arrow.position();
                        var start=end.subtract(arrow.getDeltaMovement());
                        me.cryo.zombierool.network.NetworkHandler.INSTANCE.send(
                            net.minecraftforge.network.PacketDistributor.TRACKING_CHUNK.with(()->sl.getChunkAt(arrow.blockPosition())),
                            new me.cryo.zombierool.network.packet.S2CWeaponVfxPacket("RAYGUN_TRAIL",start,end,isPap,false));
                    } else if ("FIREBALL".equals(trailVfx)) {
                        sl.sendParticles(ParticleTypes.FLAME, arrow.getX(), arrow.getY(), arrow.getZ(), 3, 0.1, 0.1, 0.1, 0.02);
                        sl.sendParticles(ParticleTypes.SMOKE, arrow.getX(), arrow.getY(), arrow.getZ(), 1, 0.05, 0.05, 0.05, 0.0);
                    } else if ("SHADOW".equals(trailVfx)) {
                        sl.sendParticles(ParticleTypes.WITCH, arrow.getX(), arrow.getY(), arrow.getZ(), 3, .04, .04, .04, 0);
                    } else if ("LIGHTNING".equals(trailVfx)) {
                        sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, arrow.getX(), arrow.getY(), arrow.getZ(), 2, 0.1, 0.1, 0.1, 0.0);
                        sl.sendParticles(new DustParticleOptions(new Vector3f(0.5f, 0.8f, 1.0f), 1.0f), arrow.getX(), arrow.getY(), arrow.getZ(), 1, 0,0,0,0);
                    }

                    if (tag.getBoolean(ZombieroolKeys.IS_NEEDLE)) {
                        Entity target = null;
                        if (tag.contains("zr_needle_target")) {
                            target = sl.getEntity(tag.getUUID("zr_needle_target"));
                        }
                        if (target == null || !target.isAlive() || target.distanceToSqr(arrow) > 9.0) {
                            AABB searchBox = arrow.getBoundingBox().inflate(3.0);
                            List<LivingEntity> potentialTargets = sl.getEntitiesOfClass(LivingEntity.class, searchBox, e ->
                                e.isAlive() && e != arrow.getOwner() &&
                                (e instanceof me.cryo.zombierool.entity.SpecialEnemyEntity || e instanceof me.cryo.zombierool.entity.ZombieEntity || e instanceof me.cryo.zombierool.entity.CrawlerEntity || e instanceof me.cryo.zombierool.entity.HellhoundEntity || e instanceof me.cryo.zombierool.entity.DummyEntity)
                            );
                            if (!potentialTargets.isEmpty()) {
                                potentialTargets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(arrow)));
                                target = potentialTargets.get(0);
                                tag.putUUID("zr_needle_target", target.getUUID());
                            } else {
                                tag.remove("zr_needle_target");
                            }
                        }

                        if (target != null) {
                            Vec3 targetPos = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.85, target.getZ());
                            Vec3 dir = targetPos.subtract(arrow.position()).normalize();
                            double speed = arrow.getDeltaMovement().length();
                            arrow.setDeltaMovement(dir.scale(speed));
                            arrow.hasImpulse = true;
                            arrow.setYRot((float)(Mth.atan2(dir.x, dir.z) * (double)(180F / (float)Math.PI)));
                            arrow.setXRot((float)(Mth.atan2(dir.y, dir.horizontalDistance()) * (double)(180F / (float)Math.PI)));
                        }

                        Vector3f color = isPap ? new Vector3f(1.0f, 0.2f, 0.6f) : new Vector3f(0.8f, 0.2f, 0.8f);
                        sl.sendParticles(new DustParticleOptions(color, 1.0f), arrow.getX(), arrow.getY(), arrow.getZ(), 1, 0, 0, 0, 0);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof AbstractArrow arrow) {
            CompoundTag tag = arrow.getPersistentData();
            if (tag.getBoolean(ZombieroolKeys.CUSTOM_PROJECTILE)) {
                if (arrow.getOwner() instanceof ServerPlayer sp) {
                    Vec3 hitPos = event.getRayTraceResult().getLocation();
                    LuaScriptManager.callEvent("OnProjectileHit", sp.getUUID().toString(), hitPos.x, hitPos.y, hitPos.z);
                }

                if (event.getRayTraceResult().getType() == HitResult.Type.ENTITY) {
                    EntityHitResult ehr = (EntityHitResult) event.getRayTraceResult();
                    if(ehr.getEntity() instanceof me.cryo.zombierool.entity.SpecialEnemyEntity special)special.recordShotImpact(ehr.getLocation(),arrow.getOwner());
                    if (ehr.getEntity() == arrow.getOwner()) {
                        event.setCanceled(true);
                        return;
                    }
                }

                if (tag.getBoolean(ZombieroolKeys.IS_NEEDLE)) {
                    if (event.getRayTraceResult().getType() == HitResult.Type.ENTITY) {
                        EntityHitResult entityHit = (EntityHitResult) event.getRayTraceResult();
                        Entity target = entityHit.getEntity();
                        if (target instanceof LivingEntity livingTarget && arrow.getOwner() instanceof ServerPlayer shooter) {
                            float damage = tag.getFloat(ZombieroolKeys.DAMAGE);
                            boolean isPap = tag.getBoolean(ZombieroolKeys.PAP);
                            boolean headshot = event.getRayTraceResult().getLocation().y > livingTarget.getY() + livingTarget.getBbHeight() * 0.85;

                            float finalDamage = DamageManager.calculateDamage(shooter, livingTarget, damage, headshot, shooter.getMainHandItem());

                            livingTarget.getPersistentData().putBoolean(DamageManager.GUN_DAMAGE_TAG, true);
                            if (headshot) livingTarget.getPersistentData().putBoolean(DamageManager.HEADSHOT_TAG, true);
                            else livingTarget.getPersistentData().remove(DamageManager.HEADSHOT_TAG);

                            if (DamageManager.applyDamage(livingTarget, shooter.damageSources().playerAttack(shooter), finalDamage)) {
                                livingTarget.level().playSound(null, livingTarget.getX(), livingTarget.getY(), livingTarget.getZ(),
                                        ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool:impact_flesh")),
                                        SoundSource.PLAYERS, 0.5f, 1.0f + (livingTarget.getRandom().nextFloat() * 0.2f));
                                NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> shooter), new S2CDisplayHitmarkerPacket());

                                CompoundTag targetData = livingTarget.getPersistentData();
                                int needles = targetData.getInt("zr_needles_stuck");
                                long lastNeedleTick = targetData.getLong("zr_last_needle_tick");
                                long currentTick = livingTarget.level().getGameTime();

                                if (currentTick - lastNeedleTick > 60) {
                                    needles = 0;
                                }

                                needles++;
                                int threshold = isPap ? 5 : 7;

                                if (needles >= threshold) {
                                    needles = 0;
                                    float radius = isPap ? 4.5f : 3.0f;
                                    float explosionDamage = isPap ? 400.0f : 200.0f;

                                    ExplosionControl.doCustomExplosion(
                                        livingTarget.level(), shooter, livingTarget.position().add(0, livingTarget.getBbHeight() / 2, 0),
                                        explosionDamage, radius, 1.0f, 0.0f, 0.0f, 0.2f, "EXPLOSION", "zombierool:needler_supercombine", isPap
                                    );
                                }

                                targetData.putInt("zr_needles_stuck", needles);
                                targetData.putLong("zr_last_needle_tick", currentTick);
                            }
                            arrow.discard();
                            event.setCanceled(true);
                            return;
                        }
                    } else if (event.getRayTraceResult().getType() == HitResult.Type.BLOCK) {
                        BlockPos hitPos = ((net.minecraft.world.phys.BlockHitResult) event.getRayTraceResult()).getBlockPos();
                        if (arrow.getOwner() instanceof ServerPlayer sp) {
                            LuaScriptManager.callEvent("OnBlockShot", sp.getUUID().toString(), hitPos.getX(), hitPos.getY(), hitPos.getZ());
                        }
                        arrow.discard();
                        event.setCanceled(true);
                        return;
                    }
                }

                if (tag.getBoolean(ZombieroolKeys.EXPLOSIVE)) {
                    if (!arrow.level().isClientSide) {
                        if (arrow.tickCount < 1 && !"RAYGUN_IMPACT".equals(tag.getString(ZombieroolKeys.EXP_VFX))) {
                            if (event.getRayTraceResult().getType() == HitResult.Type.ENTITY) {
                                Entity hitEntity = ((EntityHitResult) event.getRayTraceResult()).getEntity();
                                hitEntity.hurt(arrow.damageSources().thrown(arrow, arrow.getOwner()), 10.0f);
                            }
                            arrow.level().playSound(null, arrow.getX(), arrow.getY(), arrow.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 0.8f);
                            arrow.discard();
                            event.setCanceled(true);
                            return;
                        }

                        float radius = tag.getFloat(ZombieroolKeys.EXP_RADIUS);
                        float damage = tag.getFloat(ZombieroolKeys.DAMAGE);
                        float dmgMult = tag.getFloat(ZombieroolKeys.EXP_DMG_MULT);
                        float selfMult = tag.getFloat(ZombieroolKeys.EXP_SELF_MULT);
                        float selfCap = tag.getFloat(ZombieroolKeys.EXP_SELF_CAP);
                        float kb = tag.getFloat(ZombieroolKeys.EXP_KB);
                        String vfx = tag.getString(ZombieroolKeys.EXP_VFX);
                        String sound = tag.getString(ZombieroolKeys.EXP_SOUND);
                        boolean isPap = tag.getBoolean(ZombieroolKeys.PAP);

                        Vec3 pos = event.getRayTraceResult().getLocation();
                        if (event.getRayTraceResult().getType() == HitResult.Type.ENTITY) {
                            pos = new Vec3(pos.x, arrow.getY(), pos.z);
                        } else if (event.getRayTraceResult().getType() == HitResult.Type.BLOCK) {
                            BlockPos hitPos = ((net.minecraft.world.phys.BlockHitResult) event.getRayTraceResult()).getBlockPos();
                            if (arrow.getOwner() instanceof ServerPlayer sp) {
                                LuaScriptManager.callEvent("OnBlockShot", sp.getUUID().toString(), hitPos.getX(), hitPos.getY(), hitPos.getZ());
                            }
                        }

                        ExplosionControl.doCustomExplosion(
                            arrow.level(), arrow.getOwner(), pos, damage, radius,
                            dmgMult, selfMult, selfCap, kb, vfx, sound, isPap
                        );
                    }
                    arrow.discard();
                    event.setCanceled(true);
                    return;
                }

                if (tag.getBoolean("zombierool:plasma_impact")) {
                    if (!arrow.level().isClientSide && arrow.level() instanceof ServerLevel sl) {
                        Vec3 pos = event.getRayTraceResult().getLocation();
                        if (event.getRayTraceResult().getType() == HitResult.Type.ENTITY) {
                            pos = new Vec3(pos.x, arrow.getY(0.5), pos.z);
                        } else if (event.getRayTraceResult().getType() == HitResult.Type.BLOCK) {
                            pos = arrow.getBoundingBox().getCenter();
                            BlockPos hitPos = ((net.minecraft.world.phys.BlockHitResult) event.getRayTraceResult()).getBlockPos();
                            if (arrow.getOwner() instanceof ServerPlayer sp) {
                                LuaScriptManager.callEvent("OnBlockShot", sp.getUUID().toString(), hitPos.getX(), hitPos.getY(), hitPos.getZ());
                            }
                        }
                        boolean isPap = tag.getBoolean("zombierool:plasma_pap");
                        boolean overcharged = tag.getBoolean("zombierool:is_overcharged");
                        String vfxType = overcharged ? "PLASMA_IMPACT_OVERCHARGE" : "PLASMA_IMPACT";
                        final Vec3 finalPos = pos;
                        NetworkHandler.INSTANCE.send(PacketDistributor.TRACKING_CHUNK.with(() -> sl.getChunkAt(BlockPos.containing(finalPos))),
                                new S2CWeaponVfxPacket(vfxType, finalPos, finalPos, isPap, false));
                    }
                }

                if (event.getRayTraceResult().getType() == HitResult.Type.ENTITY) {
                    EntityHitResult entityHit = (EntityHitResult) event.getRayTraceResult();
                    Entity target = entityHit.getEntity();
                    if (target instanceof LivingEntity livingTarget && arrow.getOwner() instanceof ServerPlayer shooter) {
                        float damage = tag.getFloat(ZombieroolKeys.DAMAGE);
                        boolean headshot = false;

                        if (event.getRayTraceResult().getLocation().y > livingTarget.getY() + livingTarget.getBbHeight() * 0.85) {
                            headshot = true;
                        }

                        float finalDamage = DamageManager.calculateDamage(shooter, livingTarget, damage, headshot, shooter.getMainHandItem());

                        livingTarget.getPersistentData().putBoolean(DamageManager.GUN_DAMAGE_TAG, true);
                        if (headshot) {
                            livingTarget.getPersistentData().putBoolean(DamageManager.HEADSHOT_TAG, true);
                        } else {
                            livingTarget.getPersistentData().remove(DamageManager.HEADSHOT_TAG);
                        }

                        if (DamageManager.applyDamage(livingTarget, shooter.damageSources().playerAttack(shooter), finalDamage)) {
                            if(tag.getString("zr_fantasy_element").equals("FIREBALL"))livingTarget.setSecondsOnFire(2);
                            livingTarget.level().playSound(null, livingTarget.getX(), livingTarget.getY(), livingTarget.getZ(),
                                    ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("zombierool:impact_flesh")),
                                    SoundSource.PLAYERS, 0.5f, 1.0f + (livingTarget.getRandom().nextFloat() * 0.2f));
                            NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> shooter), new S2CDisplayHitmarkerPacket());
                        }

                        if (arrow.getPierceLevel() <= 0) {
                            arrow.discard();
                            event.setCanceled(true);
                        }
                    }
                } else if (event.getRayTraceResult().getType() == HitResult.Type.BLOCK) {
                    BlockPos hitPos = ((net.minecraft.world.phys.BlockHitResult) event.getRayTraceResult()).getBlockPos();
                    net.minecraft.world.level.block.state.BlockState state = arrow.level().getBlockState(hitPos);

                    boolean passThrough = false;
                    if (me.cryo.zombierool.block.system.DefenseWallSystem.bulletsPass(state)) {
                        passThrough = true;
                    } else if (state.getBlock() instanceof me.cryo.zombierool.block.AbstractTechnicalBlock) {
                        passThrough = true;
                    } else if (state.getBlock() instanceof me.cryo.zombierool.block.system.DefenseDoorSystem.BaseDefenseDoor || state.getBlock() instanceof me.cryo.zombierool.block.system.ObstacleDoorSystem.ObstacleDoorBlock) {
                        passThrough = true;
                    }

                    if (passThrough) {
                        event.setCanceled(true);
                        return;
                    }

                    if (arrow.getOwner() instanceof ServerPlayer sp) {
                        LuaScriptManager.callEvent("OnBlockShot", sp.getUUID().toString(), hitPos.getX(), hitPos.getY(), hitPos.getZ());
                    }
                    arrow.discard();
                    event.setCanceled(true);
                }
            }
        }
    }
}
