package me.cryo.zombierool.integration;

import me.cryo.zombierool.init.ZombieroolModMobEffects;
import me.cryo.zombierool.init.ZombieroolModSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class TacZImpl {

    public static void init() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(TacZEventHandlers.class);
    }

    public static class TacZEventHandlers {
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void repairLegacyPapNames(net.minecraftforge.event.TickEvent.PlayerTickEvent event){
            if(event.phase!=net.minecraftforge.event.TickEvent.Phase.END||event.player.level().isClientSide||event.player.tickCount%20!=0)return;
            for(var stack:event.player.getInventory().items){
                if(stack.getItem() instanceof com.tacz.guns.api.item.IGun gun)com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).ifPresent(index->{var data=index.getGunData();if(data.getScript()!=null&&data.getScript().getPath().contains("dual_wield")&&!data.getFireModeSet().stream().anyMatch(mode->mode.name().equals(stack.getOrCreateTag().getString("GunFireMode"))))applyUnmappedTaczProperties(stack,gun.getGunId(stack));});
                if(stack.isEmpty()||!(stack.getItem() instanceof com.tacz.guns.api.item.IGun)||!me.cryo.zombierool.core.system.WeaponFacade.isPackAPunched(stack)||!stack.hasCustomHoverName())continue;
                var def=me.cryo.zombierool.core.system.WeaponFacade.getDefinition(stack);if(def==null||def.pap.name==null||def.pap.name.isBlank())continue;
                String stored=stack.getHoverName().getString();if(stored.equals(def.pap.name)||stored.equals("§d"+def.pap.name))stack.setHoverName(net.minecraft.network.chat.Component.translatable(def.pap.name).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
            }
        }
        private static void playLayeredFire(net.minecraft.server.level.ServerPlayer player, me.cryo.zombierool.core.system.WeaponSystem.Definition definition, boolean pap) {
            boolean wonder=java.util.Set.of("zombierool:raygun","zombierool:raygunmarkii","zombierool:wunderwaffedg2").contains(definition.id);
            java.util.LinkedHashSet<String> tracks=new java.util.LinkedHashSet<>();
            if(wonder)tracks.add(pap&&definition.sounds.fire_pap!=null&&!definition.sounds.fire_pap.isBlank()?definition.sounds.fire_pap:definition.sounds.fire);
            else{tracks.add(definition.sounds.fire);if(pap)tracks.add(definition.sounds.fire_pap);}
            for(String id:tracks){if(id==null||id.isBlank())continue;var sound=net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(new net.minecraft.resources.ResourceLocation(id));if(sound!=null)player.level().playSound(null,player.getX(),player.getY(),player.getZ(),sound,net.minecraft.sounds.SoundSource.PLAYERS,wonder?1.1f:5.0f,1.0f);}
        }
        private static final java.util.Set<String> OVERRIDE_SOUND_WEAPONS = java.util.Set.of(
            "m40a3", "deagle", "kar98k", "barret", "fg42", "ppsh41", "intervention", "usp45", "m14", "m1garand", "gewehr43"
        );

        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void onAmmoHitBlock(com.tacz.guns.api.event.server.AmmoHitBlockEvent event) {
            if (event.getState().getBlock() instanceof me.cryo.zombierool.block.RestrictBlock) {event.setCanceled(true);return;}
            net.minecraft.world.level.block.state.BlockState hitState = event.getState();
            if (!event.getAmmo().level().isClientSide) me.cryo.zombierool.block.system.GlassDefenseDoorBlock.damage(event.getAmmo().level(), event.getHitResult().getBlockPos());
            if (hitState.getBlock() instanceof me.cryo.zombierool.block.AbstractTechnicalBlock
                    || hitState.getBlock() instanceof me.cryo.zombierool.block.system.DefenseDoorSystem.BaseDefenseDoor
                        && (!(hitState.getBlock() instanceof me.cryo.zombierool.block.system.GlassDefenseDoorBlock)
                            || hitState.getValue(me.cryo.zombierool.block.system.GlassDefenseDoorBlock.BREACHED))
                    || me.cryo.zombierool.block.system.DefenseWallSystem.bulletsPass(hitState)) {
                event.setCanceled(true);
                return;
            }
            net.minecraft.world.entity.Entity shooter = event.getAmmo().getOwner();
            if (shooter instanceof net.minecraft.server.level.ServerPlayer sp) {
                net.minecraft.world.phys.BlockHitResult hit = event.getHitResult();
                net.minecraft.core.BlockPos pos = hit.getBlockPos();
                me.cryo.zombierool.scripting.LuaScriptManager.callEvent("OnBlockShot", sp.getUUID().toString(), pos.getX(), pos.getY(), pos.getZ());
            }
        }

        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void onGunReload(com.tacz.guns.api.event.common.GunReloadEvent event) {
            if((me.cryo.zombierool.gameplay.TeleporterPlayerLock.active(event.getEntity())||(me.cryo.zombierool.gameplay.LunarEquipment.busy(event.getEntity())||me.cryo.zombierool.gameplay.BuildableSystem.busy(event.getEntity())))){event.setCanceled(true);return;}
            if (event.getLogicalSide().isServer() && event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                me.cryo.zombierool.gameplay.CherryDischarge.trigger(player);
            }
        }

        @net.minecraftforge.eventbus.api.SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void onEntityHurtByGunPre(com.tacz.guns.api.event.common.EntityHurtByGunEvent.Pre event) {
            if (event.getLogicalSide().isClient()) return;

            net.minecraft.world.entity.Entity target = event.getHurtEntity();
            if(target instanceof me.cryo.zombierool.entity.MapActorEntity actor&&me.cryo.zombierool.gameplay.MapExplosiveProps.active(actor)){me.cryo.zombierool.gameplay.MapExplosiveProps.hit(actor,event.getBullet(),event.getAttacker());event.setCanceled(true);return;}
            if (target instanceof me.cryo.zombierool.entity.CrawlerCorpse || (target instanceof me.cryo.zombierool.entity.CrawlerEntity crawler && !crawler.isAlive())) { if (event.isCancelable()) event.setCanceled(true); return; }
            net.minecraft.world.entity.LivingEntity attacker = event.getAttacker();

            if (target instanceof net.minecraft.world.entity.player.Player && attacker instanceof net.minecraft.world.entity.player.Player && target != attacker) {
                if (event.isCancelable()) {
                    event.setCanceled(true);
                }
                return;
            }

            boolean headshot = event.isHeadShot();
            if(target instanceof me.cryo.zombierool.entity.SpecialEnemyEntity special&&special.isBoss()){
                headshot=false;event.setHeadshotMultiplier(1f);
            }
            if (!(attacker instanceof net.minecraft.server.level.ServerPlayer sp)) return;
            if (!(target instanceof net.minecraft.world.entity.LivingEntity living)) return;

            net.minecraft.world.item.ItemStack gunStack = sp.getMainHandItem();
            if (!me.cryo.zombierool.core.system.WeaponFacade.isTaczWeapon(gunStack)) return;

            me.cryo.zombierool.core.system.WeaponSystem.Definition def = me.cryo.zombierool.core.system.WeaponFacade.getDefinition(gunStack);
            boolean isPap = me.cryo.zombierool.core.system.WeaponFacade.isPackAPunched(gunStack);

            if(def!=null && def.id.equals("zombierool:raygunmarkii"))
                me.cryo.zombierool.gameplay.RayGunShots.impact(sp,living.getBoundingBox().getCenter(),isPap);

            float baseDamage = event.getBaseAmount();
            int pelletCount = 1;
            float headshotFlatBonus = 0f;
            boolean canExplodeHead = true;
            float headshotExplosionChance = 0.3f;

            if (def != null) {
                baseDamage = def.stats.damage;
                if (isPap) baseDamage += def.pap.damage_bonus;

                pelletCount = def.ballistics.count;
                if (isPap && def.pap.pellet_count_override > 0) {
                    pelletCount = def.pap.pellet_count_override;
                }

                headshotFlatBonus = def.headshot.base_bonus_damage;
                if (isPap) {
                    headshotFlatBonus += def.headshot.pap_bonus_damage;
                }
                canExplodeHead = def.headshot.can_explode_head;
                headshotExplosionChance = def.headshot.head_explosion_chance;
            }

            if (me.cryo.zombierool.bonuses.BonusManager.isInstaKillActive(sp) && !me.cryo.zombierool.gameplay.EquipmentEffects.instantKillImmune(living)) {
                baseDamage = 100000f;
            }
            if (sp.hasEffect(ZombieroolModMobEffects.PERKS_EFFECT_DOUBLE_TAP.get())) {
                baseDamage *= 2.0f;
            }

            float totalDamage = baseDamage;

            if (headshot) {
                float globalMultiplier = (def != null && "SNIPER".equalsIgnoreCase(def.type)) ? 3.0f : 2.0f;
                float adjustedFlatBonus = headshotFlatBonus / Math.max(1, pelletCount);
                totalDamage = (baseDamage + adjustedFlatBonus) * globalMultiplier;
            }

            if(!me.cryo.zombierool.bonuses.BonusManager.isInstaKillActive(sp)||me.cryo.zombierool.gameplay.EquipmentEffects.instantKillImmune(living))
                totalDamage *= me.cryo.zombierool.gameplay.ShotgunBalance.multiplier(def,sp.distanceTo(living));

            if (def != null && def.id.contains("percepteur")) {
                if (living.getHealth() / living.getMaxHealth() <= 0.05f) {
                    totalDamage += living.getHealth() + 10;
                    int pts = isPap ? 75 : 50;
                    me.cryo.zombierool.gameplay.PointManager.awardEnemyPoints(sp, living, pts);
                    ((net.minecraft.server.level.ServerLevel)sp.level()).sendParticles(
                        net.minecraft.core.particles.ParticleTypes.SOUL,
                        living.getX(), living.getY() + 1, living.getZ(),
                        10, 0.2, 0.5, 0.2, 0.1
                    );
                    sp.level().playSound(
                        null, living.blockPosition(),
                        net.minecraft.sounds.SoundEvents.SOUL_ESCAPE,
                        net.minecraft.sounds.SoundSource.PLAYERS,
                        1f, 1f
                    );
                }
            }

            event.setBaseAmount(totalDamage);
            if (headshot) {
                event.setHeadshotMultiplier(1.0f);
            }

            if (def != null && isPap && (def.id.contains("scarh") || def.id.contains("wunderwaffedg2"))) {
                int maxChains = def.id.contains("wunderwaffedg2") ? 24 : Math.max(1,Math.min(8,def.stats.penetration + def.pap.penetration_bonus > 0 ? def.stats.penetration + def.pap.penetration_bonus : 3));
                double chainRange = 8.0;

                java.util.Set<net.minecraft.world.entity.LivingEntity> hitTargets = new java.util.HashSet<>();
                net.minecraft.world.entity.LivingEntity currentTarget = living;
                net.minecraft.world.phys.Vec3 lastPos = sp.getEyePosition();

                for (int i = 0; i < maxChains; i++) {
                    if (currentTarget == null || !currentTarget.isAlive()) break;
                    hitTargets.add(currentTarget);

                    net.minecraft.world.phys.Vec3 targetCenter = currentTarget.position().add(0, currentTarget.getBbHeight() / 2.0, 0);

                    me.cryo.zombierool.network.packet.S2CWeaponVfxPacket packet = new me.cryo.zombierool.network.packet.S2CWeaponVfxPacket(def.id.contains("scarh") ? "SCAR_CHAIN" : "WUNDERWAFFE", lastPos, targetCenter, isPap, false);
                    me.cryo.zombierool.network.NetworkHandler.INSTANCE.send(
                        net.minecraftforge.network.PacketDistributor.NEAR.with(() -> new net.minecraftforge.network.PacketDistributor.TargetPoint(targetCenter.x,targetCenter.y,targetCenter.z,96,sp.level().dimension())),packet);

                    lastPos = targetCenter;

                    if (i > 0) {
                        me.cryo.zombierool.core.manager.DamageManager.applyDamage(currentTarget, sp.damageSources().playerAttack(sp), totalDamage);
                        sp.level().playSound(null, currentTarget.getX(), currentTarget.getY(), currentTarget.getZ(),
                            net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(new net.minecraft.resources.ResourceLocation("zombierool:impact_flesh")),
                            net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, 1.0f + (sp.level().random.nextFloat() * 0.2f));
                    }

                    if (def.id.contains("wunderwaffedg2")) {
                        me.cryo.zombierool.gameplay.ElectricStun.apply(currentTarget);
                    }

                    net.minecraft.world.phys.AABB searchBox = currentTarget.getBoundingBox().inflate(chainRange);
                    java.util.List<net.minecraft.world.entity.LivingEntity> potentialNext = sp.level().getEntitiesOfClass(
                        net.minecraft.world.entity.LivingEntity.class, searchBox, e ->
                            e != sp && e.isAlive() && !hitTargets.contains(e) &&
                            (e instanceof me.cryo.zombierool.entity.SpecialEnemyEntity || e instanceof me.cryo.zombierool.entity.ZombieEntity || e instanceof me.cryo.zombierool.entity.CrawlerEntity || e instanceof me.cryo.zombierool.entity.HellhoundEntity || e instanceof me.cryo.zombierool.entity.DummyEntity)
                    );

                    if (potentialNext.isEmpty()) break;

                    final net.minecraft.world.entity.LivingEntity refTarget = currentTarget;
                    currentTarget = potentialNext.stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(refTarget))).orElse(null);
                }
            }

            living.getPersistentData().putBoolean(me.cryo.zombierool.core.manager.DamageManager.GUN_DAMAGE_TAG, true);
            if (headshot) {
                living.getPersistentData().putBoolean(me.cryo.zombierool.core.manager.DamageManager.HEADSHOT_TAG, true);
            } else {
                living.getPersistentData().remove(me.cryo.zombierool.core.manager.DamageManager.HEADSHOT_TAG);
            }

            sp.level().playSound(null, living.getX(), living.getY(), living.getZ(),
                net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(new net.minecraft.resources.ResourceLocation("zombierool:impact_flesh")),
                net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, 1.0f + (sp.level().random.nextFloat() * 0.2f));

            me.cryo.zombierool.network.NetworkHandler.INSTANCE.send(
                net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> sp),
                new me.cryo.zombierool.network.packet.S2CDisplayHitmarkerPacket()
            );

            if (def != null && def.pap.incendiary && isPap) {
                living.setSecondsOnFire(5);
            }

            boolean willDie = living.getHealth() - totalDamage <= 0;
            if (willDie && me.cryo.zombierool.core.manager.GoreManager.canDismember(def)) {
                if (headshot && canExplodeHead && living.getRandom().nextFloat() <= headshotExplosionChance) {
                    me.cryo.zombierool.core.manager.GoreManager.triggerHeadExplosion(living);
                } else if (!headshot && me.cryo.zombierool.core.manager.GoreManager.canDismember(def)) {
                    me.cryo.zombierool.core.manager.GoreManager.tryDismemberLimb(living, totalDamage);
                }
            } else if (!headshot && me.cryo.zombierool.core.manager.GoreManager.canDismember(def)) {
                me.cryo.zombierool.core.manager.GoreManager.tryDismemberLimb(living, totalDamage);
            }

            if (def != null && def.explosion != null && def.explosion.radius > 0 && (!def.explosion.pap_only || isPap)) {
                float radius = def.explosion.radius + (isPap ? def.pap.explosion_radius_bonus : 0);
                me.cryo.zombierool.gameplay.ExplosionControl.doCustomExplosion(
                    sp.level(), sp, living.position(), totalDamage, radius,
                    def.explosion.damage_multiplier, def.explosion.self_damage_multiplier,
                    def.explosion.self_damage_cap, def.explosion.knockback,
                    def.explosion.vfx_type, def.explosion.sound, isPap
                );
            }
        }

        @net.minecraftforge.eventbus.api.SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void onGunShoot(com.tacz.guns.api.event.common.GunShootEvent event) {
            if(event.getShooter() instanceof Player p&&me.cryo.zombierool.gameplay.PortableEquipment.inHands(p)){event.setCanceled(true);return;}
            if((me.cryo.zombierool.gameplay.TeleporterPlayerLock.active(event.getShooter())||(me.cryo.zombierool.gameplay.LunarEquipment.busy(event.getShooter())||me.cryo.zombierool.gameplay.BuildableSystem.busy(event.getShooter())))){event.setCanceled(true);return;}
            if (event.getShooter() instanceof Player player && me.cryo.zombierool.handlers.LethalWeaponManager.isCooking(player.getUUID())) {
                if (event.isCancelable()) {
                    event.setCanceled(true);
                }
                return;
            }

            if (event.getLogicalSide().isServer()) {
                net.minecraft.world.item.ItemStack stack = event.getGunItemStack();
                me.cryo.zombierool.core.system.WeaponSystem.Definition def = me.cryo.zombierool.core.system.WeaponFacade.getDefinition(stack);

                if (def != null) {
                    boolean isPap = me.cryo.zombierool.core.system.WeaponFacade.isPackAPunched(stack);
                    net.minecraft.server.level.ServerPlayer sp = (net.minecraft.server.level.ServerPlayer)event.getShooter();
                    // These use GunFireEvent per real round, after TaCZ accepts the shot.
                    if(java.util.Set.of("zombierool:raygun","zombierool:raygunmarkii","zombierool:wunderwaffedg2").contains(def.id))return;
                    long now = sp.level().getGameTime();
                    long lastFire = stack.getOrCreateTag().getLong("zombierool:LastFire");

                    int fireRate = def.stats.fire_rate;
                    if (sp.hasEffect(me.cryo.zombierool.init.ZombieroolModMobEffects.PERKS_EFFECT_DOUBLE_TAP.get())) {
                        fireRate = (int)(fireRate * 0.75f);
                    }

                    boolean isCustomProjectile = "RAYGUN".equalsIgnoreCase(def.ballistics.type) ||
                                                 "ROCKET".equalsIgnoreCase(def.ballistics.type) ||
                                                 "PROJECTILE".equalsIgnoreCase(def.ballistics.type) ||
                                                 def.id.contains("thundergun");

                    if (isCustomProjectile) {
                        if (now - lastFire < Math.max(1, fireRate) - 1) {
                            if (event.isCancelable()) event.setCanceled(true);
                            return;
                        }
                        stack.getOrCreateTag().putLong("zombierool:LastFire", now);

                        com.tacz.guns.api.item.IGun iGun = com.tacz.guns.api.item.IGun.getIGunOrNull(stack);
                        if (iGun != null) {
                            if (iGun.getCurrentAmmoCount(stack) <= 0) { if(event.isCancelable())event.setCanceled(true);return; }
                            if (!sp.isCreative()) iGun.reduceCurrentAmmoCount(stack);
                        }

                        playLayeredFire(sp, def, isPap);

                        float pitchRecoil = def.recoil.pitch;
                        float yawRecoil = def.recoil.yaw;
                        if (isPap) {
                            pitchRecoil *= def.pap.recoil_mult;
                            yawRecoil *= def.pap.recoil_mult;
                        }
                        float yawOffset = (sp.getRandom().nextBoolean() ? 1 : -1) * yawRecoil;
                        me.cryo.zombierool.network.NetworkHandler.INSTANCE.send(
                            net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> sp),
                            new me.cryo.zombierool.network.packet.S2CRecoilPacket(pitchRecoil, yawOffset)
                        );

                        if (def.id.contains("thundergun")) {
                            float damage = def.stats.damage;
                            if (isPap) damage += def.pap.damage_bonus;
                            double range = def.stats.range > 0 ? def.stats.range : 15.0;

                            net.minecraft.world.phys.Vec3 eyePos = sp.getEyePosition(1.0f);
                            net.minecraft.world.phys.Vec3 lookVec = sp.getViewVector(1.0f);

                            me.cryo.zombierool.network.packet.S2CWeaponVfxPacket packet = new me.cryo.zombierool.network.packet.S2CWeaponVfxPacket(
                                "THUNDERGUN", eyePos, eyePos.add(lookVec.scale(range)), isPap, false
                            );
                            me.cryo.zombierool.network.NetworkHandler.INSTANCE.send(
                                net.minecraftforge.network.PacketDistributor.TRACKING_CHUNK.with(() -> sp.level().getChunkAt(sp.blockPosition())),
                                packet
                            );
                            me.cryo.zombierool.network.NetworkHandler.INSTANCE.send(
                                net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> sp),
                                packet
                            );

                            net.minecraft.world.phys.AABB box = sp.getBoundingBox().inflate(range);
                            java.util.List<net.minecraft.world.entity.LivingEntity> targets = sp.level().getEntitiesOfClass(
                                net.minecraft.world.entity.LivingEntity.class, box, e ->
                                    e != sp && e.isAlive() &&
                                    (e instanceof me.cryo.zombierool.entity.SpecialEnemyEntity || e instanceof me.cryo.zombierool.entity.ZombieEntity || e instanceof me.cryo.zombierool.entity.CrawlerEntity || e instanceof me.cryo.zombierool.entity.HellhoundEntity || e instanceof me.cryo.zombierool.entity.DummyEntity)
                            );

                            for (net.minecraft.world.entity.LivingEntity target : targets) {
                                net.minecraft.world.phys.Vec3 toTarget = target.position().subtract(sp.position());
                                if (toTarget.length() > range) continue;

                                if (lookVec.dot(toTarget.normalize()) > 0.5) {
                                    me.cryo.zombierool.core.manager.DamageManager.applyDamage(target, sp.damageSources().playerAttack(sp), damage);
                                    double kbStrength = isPap ? 3.5 : 2.5;
                                    if(!(me.cryo.zombierool.gameplay.MapActors.owns(target)&&target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)>=1))target.setDeltaMovement(lookVec.x * kbStrength, isPap ? 1.5 : 1.0, lookVec.z * kbStrength);
                                    target.hurtMarked = true;
                                }
                            }
                        } else {
                            me.cryo.zombierool.core.system.WeaponFacade.shootCustomTaczProjectile(sp, stack, def);
                        }

                        if (event.isCancelable()) {
                            event.setCanceled(true);
                        }
                    }
                    else {
                        if (OVERRIDE_SOUND_WEAPONS.contains(def.id.replace("zombierool:", ""))) {
                            playLayeredFire(sp, def, isPap);
                        }
                    }
                }
            }
        }
        private static final java.util.Map<net.minecraft.server.level.ServerPlayer,PendingWonder> PENDING_WONDER=new java.util.WeakHashMap<>();
        private static final class PendingWonder {
            final net.minecraft.world.item.ItemStack stack;final me.cryo.zombierool.core.system.WeaponSystem.Definition def;final boolean pap;boolean fired;
            PendingWonder(net.minecraft.world.item.ItemStack stack,me.cryo.zombierool.core.system.WeaponSystem.Definition def,boolean pap){this.stack=stack;this.def=def;this.pap=pap;}
        }
        @net.minecraftforge.eventbus.api.SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void replaceWonderBullet(net.minecraftforge.event.entity.EntityJoinLevelEvent event){
            if(event.getLevel().isClientSide||!(event.getEntity() instanceof com.tacz.guns.entity.EntityKineticBullet bullet)||!(bullet.getOwner() instanceof net.minecraft.server.level.ServerPlayer player))return;
            var shot=PENDING_WONDER.get(player);if(shot==null||TacZMappings.forGun(shot.def,bullet.getGunId().toString())==null)return;
            event.setCanceled(true);if(shot.fired)return;shot.fired=true;
            playLayeredFire(player,shot.def,shot.pap);
            if(shot.def.id.equals("zombierool:wunderwaffedg2"))me.cryo.zombierool.item.WunderwaffeItem.fire(player,shot.def,shot.pap,shot.def.stats.damage+(shot.pap?shot.def.pap.damage_bonus:0),player.getEyePosition().add(player.getLookAngle().scale(.5)));
            else me.cryo.zombierool.core.system.WeaponFacade.shootCustomTaczProjectile(player,shot.stack,shot.def);
            float factor=shot.pap?shot.def.pap.recoil_mult:1;
            me.cryo.zombierool.network.NetworkHandler.INSTANCE.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->player),new me.cryo.zombierool.network.packet.S2CRecoilPacket(shot.def.recoil.pitch*factor,(player.getRandom().nextBoolean()?1:-1)*shot.def.recoil.yaw*factor));
        }
        /** GunShootEvent is before animation/cooldown finalization; GunFireEvent is per actual burst round. */
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void onWonderFire(com.tacz.guns.api.event.common.GunFireEvent event){
            if(!event.getLogicalSide().isServer() || !(event.getShooter() instanceof net.minecraft.server.level.ServerPlayer player))return;
            var stack=event.getGunItemStack();var def=me.cryo.zombierool.core.system.WeaponFacade.getDefinition(stack);
            if(def==null||!java.util.Set.of("zombierool:raygun","zombierool:raygunmarkii","zombierool:wunderwaffedg2").contains(def.id))return;
            boolean pap=me.cryo.zombierool.core.system.WeaponFacade.isPackAPunched(stack);
            if(def.id.equals("zombierool:raygunmarkii")){
                me.cryo.zombierool.gameplay.RayGunShots.markIIFired(player,def,pap);
            }else{
                // Book the round without canceling GunFireEvent: TaCZ consumes ammo
                // after this event. Replace the actual bullet only after that succeeds.
                PENDING_WONDER.put(player,new PendingWonder(stack,def,pap));
                return;
            }
            float factor=pap?def.pap.recoil_mult:1;
            me.cryo.zombierool.network.NetworkHandler.INSTANCE.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->player),
                new me.cryo.zombierool.network.packet.S2CRecoilPacket(def.recoil.pitch*factor,(player.getRandom().nextBoolean()?1:-1)*def.recoil.yaw*factor));
        }

        @net.minecraftforge.eventbus.api.SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void onTeleporterMelee(com.tacz.guns.api.event.common.GunMeleeEvent event){if((me.cryo.zombierool.gameplay.TeleporterPlayerLock.active(event.getShooter())||(me.cryo.zombierool.gameplay.LunarEquipment.busy(event.getShooter())||me.cryo.zombierool.gameplay.BuildableSystem.busy(event.getShooter()))))event.setCanceled(true);}
        @net.minecraftforge.eventbus.api.SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void onTeleporterFireSelect(com.tacz.guns.api.event.common.GunFireSelectEvent event){if((me.cryo.zombierool.gameplay.TeleporterPlayerLock.active(event.getShooter())||(me.cryo.zombierool.gameplay.LunarEquipment.busy(event.getShooter())||me.cryo.zombierool.gameplay.BuildableSystem.busy(event.getShooter()))))event.setCanceled(true);}
        @net.minecraftforge.eventbus.api.SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
        public static void onTeleporterFire(com.tacz.guns.api.event.common.GunFireEvent event){if((me.cryo.zombierool.gameplay.TeleporterPlayerLock.active(event.getShooter())||(me.cryo.zombierool.gameplay.LunarEquipment.busy(event.getShooter())||me.cryo.zombierool.gameplay.BuildableSystem.busy(event.getShooter()))))event.setCanceled(true);}

        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void onExplosionDetonate(net.minecraftforge.event.level.ExplosionEvent.Detonate event) {
            net.minecraft.world.entity.Entity exploder = event.getExplosion().getExploder();
            if (exploder != null && exploder.getClass().getName().startsWith("com.tacz.guns.")) {
                event.getAffectedBlocks().clear();
                if (exploder instanceof net.minecraft.world.entity.projectile.Projectile proj) {
                    if (proj.getOwner() instanceof net.minecraft.world.entity.player.Player p) {
                        net.minecraft.world.item.ItemStack held = p.getMainHandItem();
                        me.cryo.zombierool.core.system.WeaponSystem.Definition def = me.cryo.zombierool.core.system.WeaponFacade.getDefinition(held);
                        if (def != null && def.explosion != null && def.explosion.radius <= 0.0f) {
                            event.getAffectedEntities().clear();
                        } else if (def != null && def.id.contains("wunderwaffedg2")) {
                            event.getAffectedEntities().clear();
                        }
                    }
                }
            }
        }
    }

    public static void applyTaczPap(net.minecraft.world.item.ItemStack stack, me.cryo.zombierool.core.system.WeaponSystem.Definition def) {
        net.minecraft.nbt.CompoundTag tag = stack.getOrCreateTag();
        var mapping = TacZMappings.forStack(def, stack);
        tag.putBoolean("zombierool:pap", true);

        if (def != null && def.pap.name != null && !def.pap.name.isEmpty()) {
            stack.setHoverName(net.minecraft.network.chat.Component.translatable(def.pap.name).withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
        } else if (def != null) {
            stack.setHoverName(net.minecraft.network.chat.Component.translatable(def.name).append(" (PAP)").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
        }

        if (mapping != null && mapping.pap_gun_id != null && !mapping.pap_gun_id.isEmpty()
                && TacZIntegration.isTaczGunAvailable(mapping.pap_gun_id)) {
            tag.putString("GunId", mapping.pap_gun_id);
        }

        net.minecraft.resources.ResourceLocation gunId = new net.minecraft.resources.ResourceLocation(tag.getString("GunId"));
        applyUnmappedTaczProperties(stack,gunId);
        String validMag = findValidExtendedMag(gunId);
        if (validMag != null && def==null) {
            net.minecraft.nbt.CompoundTag attTag = new net.minecraft.nbt.CompoundTag();
            attTag.putString("id", "tacz:attachment");
            attTag.putByte("Count", (byte)1);
            net.minecraft.nbt.CompoundTag attData = new net.minecraft.nbt.CompoundTag();
            attData.putString("AttachmentId", validMag);
            attTag.put("tag", attData);
            tag.put("AttachmentEXTENDED_MAG", attTag);
        }

        if (mapping != null && mapping.pap_attachments != null) {
            for (java.util.Map.Entry<String, String> entry : mapping.pap_attachments.entrySet()) {
                String type = entry.getKey().toUpperCase();
                String attId = entry.getValue();

                if (com.tacz.guns.util.AllowAttachmentTagMatcher.match(gunId, new net.minecraft.resources.ResourceLocation(attId))) {
                    net.minecraft.nbt.CompoundTag attTag = new net.minecraft.nbt.CompoundTag();
                    attTag.putString("id", "tacz:attachment");
                    attTag.putByte("Count", (byte)1);
                    net.minecraft.nbt.CompoundTag attData = new net.minecraft.nbt.CompoundTag();
                    attData.putString("AttachmentId", attId);
                    attTag.put("tag", attData);
                    tag.put("Attachment" + type, attTag);
                }
            }
        }

        int nativeMax = getTacZWeaponMaxAmmo(stack, def);
        fillMagazineAndChamber(stack);

        if (def != null) {
            me.cryo.zombierool.core.system.WeaponFacade.setReserve(stack, getTacZWeaponMaxReserve(stack,def));
        } else {
            me.cryo.zombierool.core.system.WeaponFacade.setReserve(stack, getTacZWeaponMaxReserve(stack,null));
        }
    }

    public static boolean equipWallAttachment(Player player, net.minecraft.world.item.ItemStack purchase) {
        var held=player.getMainHandItem();
        var gun=com.tacz.guns.api.item.IGun.getIGunOrNull(held);
        var attachment=com.tacz.guns.api.item.IAttachment.getIAttachmentOrNull(purchase);
        if(gun==null || attachment==null || purchase.isEmpty() || gun.hasAttachmentLock(held) || !gun.allowAttachment(held,purchase))return false;
        var type=attachment.getType(purchase);
        if(!gun.allowAttachmentType(held,type))return false;
        var previous=gun.getAttachment(held,type).copy();
        int oldReserve=me.cryo.zombierool.core.system.WeaponFacade.getReserve(held),oldMaxReserve=me.cryo.zombierool.core.system.WeaponFacade.getMaxReserve(held);
        var installed=purchase.copy();installed.setCount(1);gun.installAttachment(held,installed);purchase.shrink(1);
        if(type==com.tacz.guns.api.item.attachment.AttachmentType.EXTENDED_MAG){fillMagazineAndChamber(held);int max=me.cryo.zombierool.core.system.WeaponFacade.getMaxReserve(held);me.cryo.zombierool.core.system.WeaponFacade.setReserve(held,Math.min(max,oldReserve+Math.max(0,max-oldMaxReserve)));}
        com.tacz.guns.resource.modifier.AttachmentPropertyManager.postChangeEvent(player,held);
        if(!previous.isEmpty() && !player.getInventory().add(previous))player.drop(previous,false);
        if(!purchase.isEmpty() && !player.getInventory().add(purchase))player.drop(purchase,false);
        player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();
        return true;
    }
    public static boolean hasEquippedAttachment(net.minecraft.world.item.ItemStack weapon,net.minecraft.world.item.ItemStack attachmentStack) {
        var gun=com.tacz.guns.api.item.IGun.getIGunOrNull(weapon);
        var attachment=com.tacz.guns.api.item.IAttachment.getIAttachmentOrNull(attachmentStack);
        if(gun==null || attachment==null || attachmentStack.isEmpty())return false;
        var installed=gun.getAttachment(weapon,attachment.getType(attachmentStack));
        var installedAttachment=com.tacz.guns.api.item.IAttachment.getIAttachmentOrNull(installed);
        return installedAttachment!=null && attachment.getAttachmentId(attachmentStack).equals(installedAttachment.getAttachmentId(installed));
    }
    public static void compensatePause(net.minecraft.world.entity.LivingEntity entity,long millis) {
        var d=com.tacz.guns.api.entity.IGunOperator.fromLivingEntity(entity).getDataHolder();
        long resumedAt=System.currentTimeMillis();
        d.reloadTimestamp=TacZPauseClock.compensateTimestamp(d.reloadTimestamp,millis,resumedAt);
        d.boltTimestamp=TacZPauseClock.compensateTimestamp(d.boltTimestamp,millis,resumedAt);
        d.drawTimestamp=TacZPauseClock.compensateTimestamp(d.drawTimestamp,millis,resumedAt);
        // Shoot times are relative to TacZ's synchronized base; other action
        // clocks are absolute. Convert before measuring the pause overlap.
        if(d.shootTimestamp!=-1)d.shootTimestamp=TacZPauseClock.compensateTimestamp(d.baseTimestamp+d.shootTimestamp,millis,resumedAt)-d.baseTimestamp;
        if(d.lastShootTimestamp!=-1)d.lastShootTimestamp=TacZPauseClock.compensateTimestamp(d.baseTimestamp+d.lastShootTimestamp,millis,resumedAt)-d.baseTimestamp;
        d.aimingTimestamp=TacZPauseClock.compensateTimestamp(d.aimingTimestamp,millis,resumedAt);
        d.meleeTimestamp=TacZPauseClock.compensateTimestamp(d.meleeTimestamp,millis,resumedAt);
        d.sprintTimestamp=TacZPauseClock.compensateTimestamp(d.sprintTimestamp,millis,resumedAt);
        d.heatTimestamp=TacZPauseClock.compensateTimestamp(d.heatTimestamp,millis,resumedAt);
    }
    public static void fillMagazineAndChamber(net.minecraft.world.item.ItemStack stack) {
        var gun=com.tacz.guns.api.item.IGun.getIGunOrNull(stack);if(gun==null)return;
        com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).ifPresent(index->{
            gun.setCurrentAmmoCount(stack,Math.max(0,com.tacz.guns.util.AttachmentDataUtils.getAmmoCountWithAttachment(stack,index.getGunData())-(index.getGunData().getBolt()==com.tacz.guns.resource.pojo.data.gun.Bolt.MANUAL_ACTION?1:0)));
            gun.setBulletInBarrel(stack,index.getGunData().getBolt()!=com.tacz.guns.resource.pojo.data.gun.Bolt.OPEN_BOLT);
        });
    }
    public static void applyDefaultAttachments(net.minecraft.world.item.ItemStack stack, me.cryo.zombierool.core.system.WeaponSystem.Definition def) {
        var mapping = TacZMappings.forStack(def, stack);
        if (mapping != null && mapping.attachments != null) {
            net.minecraft.nbt.CompoundTag tag = stack.getOrCreateTag();
            var gunId = ResourceLocation.tryParse(tag.getString("GunId"));
            for (Map.Entry<String, String> entry : mapping.attachments.entrySet()) {
                String type = entry.getKey().toUpperCase();
                String attId = entry.getValue();
                var attachmentId = ResourceLocation.tryParse(attId);
                if (gunId == null || attachmentId == null || !com.tacz.guns.util.AllowAttachmentTagMatcher.match(gunId, attachmentId)) continue;

                net.minecraft.nbt.CompoundTag attTag = new net.minecraft.nbt.CompoundTag();
                attTag.putString("id", "tacz:attachment");
                attTag.putByte("Count", (byte)1);
                net.minecraft.nbt.CompoundTag attData = new net.minecraft.nbt.CompoundTag();
                attData.putString("AttachmentId", attId);
                attTag.put("tag", attData);
                tag.put("Attachment" + type, attTag);
            }
        }
    }

    private static String findValidExtendedMag(ResourceLocation gunId) {
        for (java.util.Map.Entry<ResourceLocation, com.tacz.guns.resource.index.CommonAttachmentIndex> entry : com.tacz.guns.api.TimelessAPI.getAllCommonAttachmentIndex()) {
            if (entry.getValue().getType() == com.tacz.guns.api.item.attachment.AttachmentType.EXTENDED_MAG) {
                if (com.tacz.guns.util.AllowAttachmentTagMatcher.match(gunId, entry.getKey())) {
                    return entry.getKey().toString();
                }
            }
        }
        return null;
    }

    public static int getTacZWeaponMaxAmmo(net.minecraft.world.item.ItemStack stack, me.cryo.zombierool.core.system.WeaponSystem.Definition def) {
        if (stack.getItem() instanceof com.tacz.guns.api.item.IGun iGun) {
            ResourceLocation gunId = iGun.getGunId(stack);
            var indexOpt = com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gunId);
            if (indexOpt.isPresent()) {
                var data=indexOpt.get().getGunData();return com.tacz.guns.util.AttachmentDataUtils.getAmmoCountWithAttachment(stack,data)+(data.getBolt()==com.tacz.guns.resource.pojo.data.gun.Bolt.CLOSED_BOLT?1:0);
            }
        }
        if (def != null) {
            int maxAmmo = def.ammo.clip_size;
            if (me.cryo.zombierool.core.system.WeaponFacade.isPackAPunched(stack)) {
                maxAmmo += def.pap.clip_bonus;
            }
            return maxAmmo;
        }
        return 30;
    }

    public static int getTacZWeaponMaxReserve(net.minecraft.world.item.ItemStack stack, me.cryo.zombierool.core.system.WeaponSystem.Definition def) {
        int baseReserve = def != null ? def.ammo.max_reserve : 120;
        if(baseReserve<0)return baseReserve;
        boolean pap=me.cryo.zombierool.core.system.WeaponFacade.isPackAPunched(stack);
        if(def!=null&&pap)baseReserve+=def.pap.reserve_bonus;
        int baseline=def!=null?def.ammo.clip_size+(pap?def.pap.clip_bonus:0):30;
        var gun=com.tacz.guns.api.item.IGun.getIGunOrNull(stack);
        if(gun!=null&&def==null){var index=com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gun.getGunId(stack));if(index.isPresent()){baseline=index.get().getGunData().getAmmoAmount()*(pap?2:1);baseReserve=baseline*4;}}
        int current=getTacZWeaponMaxAmmo(stack,def);
        int totalReserve=(int)Math.ceil(baseReserve*(double)Math.max(1,current)/Math.max(1,baseline));

        return me.cryo.zombierool.gameplay.WeaponReserves.doubled(totalReserve);
    }

    public static List<ResourceLocation> getAllTacZGunIds() {
        List<ResourceLocation> list = new ArrayList<>();
        java.util.Set<java.util.Map.Entry<ResourceLocation, com.tacz.guns.resource.index.CommonGunIndex>> guns = com.tacz.guns.api.TimelessAPI.getAllCommonGunIndex();
        for (java.util.Map.Entry<ResourceLocation, com.tacz.guns.resource.index.CommonGunIndex> entry : guns) {
            list.add(entry.getKey());
        }
        return list;
    }

    public static int getTacZWeaponBaseAmmo(net.minecraft.world.item.ItemStack stack) {
        int maxAmmo = 30;
        int attachmentBonus = 0;

        if (stack.getItem() instanceof com.tacz.guns.api.item.IGun iGun) {
            ResourceLocation gunId = iGun.getGunId(stack);
            var indexOpt = com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gunId);
            if (indexOpt.isPresent()) {
                maxAmmo = indexOpt.get().getGunData().getAmmoAmount();
            }

            ResourceLocation magId = iGun.getAttachmentId(stack, com.tacz.guns.api.item.attachment.AttachmentType.EXTENDED_MAG);
            if (!com.tacz.guns.api.DefaultAssets.isEmptyAttachmentId(magId)) {
                var magIndex = com.tacz.guns.api.TimelessAPI.getCommonAttachmentIndex(magId);
                if (magIndex.isPresent() && magIndex.get().getData() != null) {
                    attachmentBonus = magIndex.get().getData().getExtendedMagLevel();
                }
            }
        }

        return maxAmmo + attachmentBonus;
    }

    public static Item getAmmoItemForGun(net.minecraft.world.item.ItemStack stack) {
        if (stack.getItem() instanceof com.tacz.guns.api.item.IGun iGun) {
            ResourceLocation gunId = iGun.getGunId(stack);
            return com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gunId)
                    .map(index -> {
                        ResourceLocation ammoId = index.getGunData().getAmmoId();
                        return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(ammoId);
                    })
                    .orElse(null);
        }
        return null;
    }

    public static void applyUnmappedTaczProperties(net.minecraft.world.item.ItemStack stack, ResourceLocation gunId) {
        com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gunId).ifPresent(index -> {
            List<com.tacz.guns.api.item.gun.FireMode> fireModes = index.getGunData().getFireModeSet();
            if (fireModes != null && !fireModes.isEmpty()) {
                stack.getOrCreateTag().putString("GunFireMode", fireModes.get(0).name());
            } else {
                stack.getOrCreateTag().putString("GunFireMode", "SEMI");
            }
        });
    }

    public static ResourceLocation getGunIcon(ResourceLocation gunId) {
        try {
            var indexOpt = com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gunId);
            if (indexOpt.isPresent()) {
                Object index = indexOpt.get();
                java.lang.reflect.Method getGunDisplay = index.getClass().getMethod("getGunDisplay");
                Object display = getGunDisplay.invoke(index);
                if (display != null) {
                    java.lang.reflect.Method method = null;
                    try { method = display.getClass().getMethod("getGunIcon"); } catch (Exception e) {}
                    if (method == null) {
                        try { method = display.getClass().getMethod("getIcon"); } catch (Exception e) {}
                    }
                    if (method != null) {
                        ResourceLocation icon = (ResourceLocation) method.invoke(display);
                        if (icon != null) return icon;
                    }
                }
            }
        } catch (Exception e) {}
        return new ResourceLocation(gunId.getNamespace(), "gun/icon/" + gunId.getPath());
    }

    public static void generateMappingTemplate(ResourceLocation taczId, me.cryo.zombierool.core.system.WeaponSystem.Definition def) {
        com.tacz.guns.api.TimelessAPI.getCommonGunIndex(taczId).ifPresent(index -> {
            com.tacz.guns.resource.pojo.data.gun.GunData gunData = index.getGunData();
            if (gunData != null) {
                if (gunData.getBulletData() != null) {
                    def.stats.damage = gunData.getBulletData().getDamageAmount();
                }
                def.stats.fire_rate = Math.max(1, 1200 / Math.max(1, gunData.getRoundsPerMinute()));
                def.ammo.clip_size = gunData.getAmmoAmount();
                def.ammo.max_reserve = gunData.getAmmoAmount() * 4;
                def.ammo.reload_time = 40;

                if (gunData.getBurstData() != null && gunData.getBurstData().getCount() > 1) {
                    def.burst.count = gunData.getBurstData().getCount();
                    def.burst.delay = Math.max(1, 1200 / Math.max(1, gunData.getBurstData().getBpm()));
                    def.type = "RIFLE";
                } else if (gunData.getFireModeSet() != null && gunData.getFireModeSet().contains(com.tacz.guns.api.item.gun.FireMode.AUTO)) {
                    def.type = "RIFLE";
                } else {
                    def.type = "PISTOL";
                }

                def.pap.name = def.name + " (PAP)";
                def.pap.damage_bonus = def.stats.damage;
                def.pap.clip_bonus = def.ammo.clip_size;
                def.pap.reserve_bonus = def.ammo.max_reserve;
            }
        });
    }

    public static void syncTaczGunData() {
        try {
            java.util.Set<java.util.Map.Entry<ResourceLocation, com.tacz.guns.resource.index.CommonGunIndex>> guns = com.tacz.guns.api.TimelessAPI.getAllCommonGunIndex();
            for (java.util.Map.Entry<ResourceLocation, com.tacz.guns.resource.index.CommonGunIndex> entry : guns) {
                ResourceLocation taczId = entry.getKey();
                com.tacz.guns.resource.index.CommonGunIndex index = entry.getValue();

                me.cryo.zombierool.core.system.WeaponSystem.Definition match = null;
                for (me.cryo.zombierool.core.system.WeaponSystem.Definition def : me.cryo.zombierool.core.system.WeaponSystem.Loader.LOADED_DEFINITIONS.values()) {
                    if (TacZMappings.matchesBase(def, taczId.toString())) {
                        match = def;
                        break;
                    }
                }

                if (match != null) {
                    com.tacz.guns.resource.pojo.data.gun.GunData gunData = index.getGunData();

                    int targetRpm = 1200 / Math.max(1, match.stats.fire_rate);
                    if (gunData.getBolt() == com.tacz.guns.resource.pojo.data.gun.Bolt.MANUAL_ACTION) {
                        targetRpm = 1200;
                    }
                    setFieldValue(gunData, "roundsPerMinute", targetRpm);

                    setFieldValue(gunData, "ammoAmount", match.ammo.clip_size);

                    List<com.tacz.guns.api.item.gun.FireMode> newFireModes = new ArrayList<>();
                    if (match.burst != null && match.burst.count > 1) {
                        newFireModes.add(com.tacz.guns.api.item.gun.FireMode.BURST);
                        com.tacz.guns.resource.pojo.data.gun.BurstData burstData = gunData.getBurstData();
                        if (burstData == null) {
                            try {
                                burstData = com.tacz.guns.resource.pojo.data.gun.BurstData.class.getDeclaredConstructor().newInstance();
                                setFieldValue(gunData, "burstData", burstData);
                            } catch (Exception e) {}
                        }
                        if (burstData != null) {
                            setFieldValue(burstData, "count", match.burst.count);
                            int burstRpm = 1200 / Math.max(1, match.burst.delay);
                            setFieldValue(burstData, "bpm", burstRpm);
                            if(match.id.equals("zombierool:raygunmarkii"))setFieldValue(burstData,"minInterval",match.stats.fire_rate/20.0);
                        }
                    } else if ((match.stats.fire_rate <= 5 || match.id.equals("zombierool:raygun")) && !match.tags.contains("semi_auto") && !match.tags.contains("bolt_action")) {
                        newFireModes.add(com.tacz.guns.api.item.gun.FireMode.AUTO);
                    } else {
                        newFireModes.add(com.tacz.guns.api.item.gun.FireMode.SEMI);
                    }
                    // Scripted dual-wield packs dispatch only the modes declared by their script.
                    if(gunData.getScript()==null||!gunData.getScript().getPath().contains("dual_wield"))setFieldValue(gunData, "fireModeSet", newFireModes);

                    com.tacz.guns.resource.pojo.data.gun.BulletData bulletData = gunData.getBulletData();
                    if (bulletData != null) {
                        setFieldValue(bulletData, "damageAmount", match.stats.damage);
                        setFieldValue(bulletData, "extraDamage", null);
                        if (java.util.Set.of("zombierool:raygun","zombierool:raygunmarkii","zombierool:wunderwaffedg2").contains(match.id))
                            {
                            setFieldValue(bulletData,"explosionData",null);
                            setFieldValue(bulletData,"ignite",new com.tacz.guns.resource.pojo.data.gun.Ignite(false,false));
                            if(match.id.equals("zombierool:raygunmarkii")){
                                setFieldValue(bulletData,"pierce",match.stats.penetration);
                                setFieldValue(bulletData,"gravity",0f);
                                setFieldValue(bulletData,"friction",0f);
                                setFieldValue(bulletData,"speed",160f);
                            }
                        }
                    }

                    setFieldValue(gunData, "weight", 0.0f);

                    com.tacz.guns.resource.pojo.data.gun.MoveSpeed moveSpeed = gunData.getMoveSpeed();
                    if (moveSpeed != null) {
                        float mobilityOffset = match.stats.mobility - 1.0f;
                        setFieldValue(moveSpeed, "baseMultiplier", mobilityOffset);
                        setFieldValue(moveSpeed, "aimMultiplier", mobilityOffset - 0.2f);
                        setFieldValue(moveSpeed, "reloadMultiplier", mobilityOffset - 0.1f);
                    }
                }
            }
        } catch (Exception e) {
            me.cryo.zombierool.ZombieroolMod.LOGGER.error("[ZR] Failed to sync TacZ GunData via Reflection", e);
        }
    }

    private static void setFieldValue(Object obj, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = getFieldInHierarchy(obj.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                field.set(obj, value);
            }
        } catch (Exception ignored) {}
    }

    private static java.lang.reflect.Field getFieldInHierarchy(Class<?> clazz, String fieldName) {
        while (clazz != null && clazz != Object.class) {
            try {
                return clazz.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        return null;
    }
}
