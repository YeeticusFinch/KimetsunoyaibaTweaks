package com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique;

import com.lerdorf.kimetsunoyaibamultiplayer.Config;
import com.lerdorf.kimetsunoyaibamultiplayer.Damager;
import com.lerdorf.kimetsunoyaibamultiplayer.KimetsunoyaibaMultiplayer;
import com.lerdorf.kimetsunoyaibamultiplayer.Log;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.BreathingSlayerEntity;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.LoveSwordSlashesSpawner;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.LoveTornadoSpawner;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.AbilityScheduler;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.AnimationHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.BreathingFormVariation;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.DamageCalculator;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.GuardStateHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.MovementHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.ParticleHelper;
import com.lerdorf.kimetsunoyaibamultiplayer.breathingtechnique.VariationRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.client.models.SwordSlashModelRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.client.particles.BonePositionTracker;
import com.lerdorf.kimetsunoyaibamultiplayer.particles.ModParticles;
import com.lerdorf.kimetsunoyaibamultiplayer.sounds.ModSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import org.joml.Vector3f;

/**
 * Enhanced Love Breathing variations (22000s range).
 * These variations are for the Enhanced Love Breathing forms added by Kimetsunoyaiba-Tweaks.
 */
public class LoveVariations {

    private static void playEntityAnimation(LivingEntity entity, String animationName) {
        if (entity instanceof Player player) {
            AnimationHelper.playAnimation(player, animationName);
        } else if (entity instanceof BreathingSlayerEntity slayer) {
            slayer.playGeckoAnimation(animationName, 20);
        } else {
            AnimationHelper.playAnimation(entity, animationName);
        }
    }

    private static void setCancelAttackSwing(LivingEntity entity, boolean value) {
        if (!(entity instanceof Player player)) {
            return;
        }

        player.getCapability(KimetsunoyaibaMultiplayer.SWORD_WIELDER_DATA).ifPresent(data -> {
            data.setCancelAttackSwing(value);
        });

        if (player instanceof ServerPlayer serverPlayer) {
            com.lerdorf.kimetsunoyaibamultiplayer.network.ModNetworking.sendToPlayer(
                    new com.lerdorf.kimetsunoyaibamultiplayer.network.packets.SwordWielderSyncPacket(player.getUUID(), value),
                    serverPlayer);
        }
    }

    public static void register() {
        Log.info("Registering Love Breathing variations from Tweaks...");

        registerFirstFormVariation();
		registerThirdFormVariation();
 		registerFourthFormVariation();
		registerFifthFormVariation();
		registerSixthFormVariation();

        Log.info("Finished registering Love Breathing variations from Tweaks");
    }

    /**
     * Love Breathing First Form: Shivers of First Love, Entwined
     * Enhanced Love First Form (22001)
     */
    private static void registerFirstFormVariation() {
        BreathingFormVariation variation = new BreathingFormVariation(
            "First Form: Shivers of First Love, Entwined",
            "Attack the targets continuously, launching them into the air, and then pounce on them",
            14,
            (entity, level, formId) -> {
                 final ServerLevel serverLevel = level instanceof ServerLevel ? ((ServerLevel)level) : null;
                 final boolean isDemon = Damager.isDemon(entity);

                // Set guard state (formId auto-injected as 22001)
                GuardStateHelper.setGuardState(entity, 8.0, formId);
                
                // Use default player step height (0.6f) for reset
				final float originalStepHeight = 0.6f;

				MovementHelper.setStepHeight(entity, 3);

                // Prevent normal attack swing
                setCancelAttackSwing(entity, true);
                
                final int firstFormStart = 80; // 4 seconds

                final int totalDuration = 90 + firstFormStart; // 4.5 seconds + first form start
                final int[] currentTick = {0};
                final int interval = 1;
                

                

                final ArrayList<LivingEntity> targets = new ArrayList<>();
                // Use DamageCalculator for proper scaling with strength potions and attributes
                // (same as Enhanced Mist Breathing)

                final Vec3[] vectors = new Vec3[2];
                // Get initial forward and right vectors using yaw (handles looking up/down)
                float yawRad = (float) Math.toRadians(-com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.yaw(entity));
                vectors[0] = new Vec3(Math.sin(yawRad), 0, Math.cos(yawRad)).normalize();
                // Rotate 90 degrees counter-clockwise for RIGHT direction: (x, 0, z) -> (-z, 0, x)
                vectors[1] = new Vec3(-vectors[0].z, 0, vectors[0].x);

                // Give player strong slowness to immobilize
        		//if (currentTick[0] == 0) {
        			entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 10, false, false));
        		//}
        			
        		float [][][] particlePointsFirstForm = ParticlePositions.first_form.get("point_a");
        		float [][][] particlePointsSwordLeft = ParticlePositions.sword_to_left.get("point_a");
        		float [][][] particlePointsSwordRight = ParticlePositions.sword_to_right.get("point_a");
        		
        		// Find target - check for entity within 12 blocks on crosshair
				Vec3 lookVec = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.look(entity);
				Vec3 startPos = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.eye(entity);
				Vec3 endPos = startPos.add(lookVec.scale(12.0));

				// Raycast to find entity
				AABB searchBox = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(
					new AABB(startPos, endPos).inflate(1.0));
				List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, searchBox,
						e -> e != entity && e.isAlive());

				// Determine circle center - either targeted entity or default position
				Vec3 targetPos;
				LivingEntity targetEntity = null;

				if (!nearbyEntities.isEmpty()) {
					nearbyEntities
						.sort(Comparator.comparingDouble(e -> com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
							.local(e.position()).distanceToSqr(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity))));
					targetEntity = nearbyEntities.get(0);
					targetPos = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.local(targetEntity.position());
				} else {
					targetPos = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity).add(lookVec.scale(10.0));
				}

				// entity.setNoGravity(true);

				final Vec3 finalTargetPos = targetPos;
				final LivingEntity finalTargetEntity = targetEntity;
				final double ogCircleRadius = 10.0;
				final int totalTicks = 80; // 4 seconds
				final int attackInterval = 5; // ~4 attacks per second
				final double angularVelocity = (Math.PI * 2) / totalTicks; // Radians per tick

				// Store player's starting angle
				Vec3 toPlayer = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity).subtract(finalTargetPos);
				final double startAngle = Math.atan2(toPlayer.z, toPlayer.x);
                
                AbilityScheduler.scheduleRepeating(entity, () -> {

                	
                	
                	if (currentTick[0] % 4 == 0) {
                		// Use yaw rotation to get forward direction (works even when looking up/down)
						float yaw = (float) Math.toRadians(-com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.yaw(entity));
                		vectors[0] = new Vec3(Math.sin(yaw), 0, Math.cos(yaw)).normalize();
                		// Rotate 90 degrees counter-clockwise for RIGHT direction: (x, 0, z) -> (-z, 0, x)
                		vectors[1] = new Vec3(-vectors[0].z, 0, vectors[0].x);
                	}
                	
                	float[][][] particlePoints = null;
                	int particlePointsOffset = 0;
                	
                	boolean leftSwing = (currentTick[0]/10) % 2 == 0; // is it a swing to the left or a swing to the right (alternate every 10 ticks)
                	
                	if (currentTick[0] >= firstFormStart) { // Play the particles from the og first form
                		particlePoints = particlePointsFirstForm;
                		particlePointsOffset = -firstFormStart;
                	}
                	else if (leftSwing) { // Left Swing 
                		particlePoints = particlePointsSwordLeft;
                		particlePointsOffset = -((int)(currentTick[0]/10))*10; // start it at the nearest 10
                	}
                	else { // Right Swing
                		particlePoints = particlePointsSwordRight;
                		particlePointsOffset = -((int)(currentTick[0]/10))*10; // start it at the nearest 10
                	}
                	
                 	int pointFrame = currentTick[0] + particlePointsOffset;
                 	if (serverLevel != null && particlePoints != null
                 		&& pointFrame >= 0 && pointFrame < particlePoints.length) {
                 		EnhancedLoveForms.renderLovePointFrame(serverLevel, entity,
                 			com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity),
                 			particlePoints, pointFrame, vectors[0], vectors[1], new Vec3(0, 1, 0),
                 			isDemon, 1.2F, 1.0F, true);
                 	}
                	
                	// START OF CIRCLING
                	if (currentTick[0] < firstFormStart) {
                		// Circle around the target and continuously do some sword slashes
                		if (currentTick[0] % 10 == 0) {
	                		if (leftSwing) {
	                			playEntityAnimation(entity, "sword_to_left");
	                			EnhancedLoveForms.triggerWhipAnimation(entity, "sword_to_left", 1.0);
	                		}
	                		else {
	                			playEntityAnimation(entity, "sword_to_right");
	                			EnhancedLoveForms.triggerWhipAnimation(entity, "sword_to_right", 1.0);
	                		}
                		}
                		
                		
                		double circleRadius = Math.min(Math.max(ogCircleRadius + (currentTick[0] / 20), 3.5),
								ogCircleRadius);

						// Calculate current target angle (3x faster rotation)
						double currentAngle = startAngle + (currentTick[0] * angularVelocity * 3.0);

						// Get current center position (follow target entity if available)
						Vec3 currentCenter = finalTargetEntity != null
							? com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.local(finalTargetEntity.position())
							: finalTargetPos;

						// Calculate where entity SHOULD be on the circle
						Vec3 targetPosition = MovementHelper.calculateCirclePosition(currentCenter, circleRadius,
								currentAngle);

						// Calculate next position (slightly ahead for smoother motion)
						double nextAngle = currentAngle + (angularVelocity * 3.0);
						Vec3 nextPosition = MovementHelper.calculateCirclePosition(currentCenter, circleRadius,
								nextAngle);

						// Calculate velocity to move from current position towards next position
						Vec3 playerPos = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity);
						Vec3 toNextPosition = nextPosition.subtract(playerPos);

						// Also add correction to pull player towards the circle if they're off-path
						Vec3 toTargetPosition = targetPosition.subtract(playerPos);

						// Weighted combination: 70% forward motion, 30% position correction
						Vec3 forwardVelocity = toNextPosition.scale(0.4); // Move towards next position
						Vec3 correctionVelocity = toTargetPosition.scale(0.3); // Correct towards current position
						Vec3 combinedVelocity = forwardVelocity.add(correctionVelocity);

						// Preserve some Y velocity for terrain following, but dampen falling
						double yVelocity = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.velocity(entity).y;
						if (yVelocity < 0) {
							yVelocity = Math.max(yVelocity, -0.2); // Limit falling speed
						}

						// Set velocity with synchronization
						MovementHelper.setVelocity(entity, combinedVelocity.x, yVelocity, combinedVelocity.z);

						// Make entity look at circle center
						MovementHelper.lookAt(entity, currentCenter);

						// Spawn tornado-like particles
						if (serverLevel != null) {
							// Spiral pattern around entity
							int particleCount = 8;
							for (int i = 0; i < particleCount; i++) {
								double particleAngle = (currentTick[0] * 0.5 + i * (Math.PI * 2 / particleCount))
										% (Math.PI * 2);
								double particleRadius = 1.0 + Math.sin(currentTick[0] * 0.3) * 0.5;
								double px = entity.getX() + Math.cos(particleAngle) * particleRadius;
								double pz = entity.getZ() + Math.sin(particleAngle) * particleRadius;
								double py = entity.getY() + 0.5 + (currentTick[0] % 20) * 0.1;

                             serverLevel.sendParticles( EnhancedLoveForms.createLoveParticleOptions(
                		                new Vector3f(1.0f, 0.4f, 0.7f), // PINK
                		                1.2f                           // scale
                		            ), px, py, pz, 1, 0, 0.1, 0, 0.02);
							}

							// Sweep attack particles
							if (currentTick[0] % 3 == 0) {
								serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
										(entity.getX() + currentCenter.x) / 2 + 3 * (Math.random() - 0.5),
										(entity.getY() + currentCenter.y) / 2 + 1 + 3 * (Math.random() - 0.5),
										(entity.getZ() + currentCenter.z) / 2 + 3 * (Math.random() - 0.5), 1, 0, 0, 0,
										0);
							}

							// Circular path particles
							for (int i = 0; i < 12; i++) {
								double pathAngle = currentAngle + (i * Math.PI / 6);
								double pathX = currentCenter.x + Math.cos(pathAngle) * circleRadius;
								double pathZ = currentCenter.z + Math.sin(pathAngle) * circleRadius;
                             serverLevel.sendParticles( EnhancedLoveForms.createLoveParticleOptions(
                		                new Vector3f(1.0f, 0.4f, 0.7f), // PINK
                		                1.2f                           // scale
                		            ), pathX, currentCenter.y + 0.5, pathZ,
										1, 0, 0.05, 0, 0.01);
							}
						}

						if (currentTick[0] % 3 == 0) {
							level.playSound(null, entity.blockPosition(), SoundEvents.BAMBOO_WOOD_STEP, SoundSource.PLAYERS, 1.0F,
									0.9F);
						}

						// Attack every attackInterval ticks
						if (currentTick[0] % attackInterval == 0 && currentTick[0] > attackInterval) {
							try {
								// Set attack state for this specific attack
								GuardStateHelper.setAttackState(entity, 3.0);

								MovementHelper.stepUp(entity, combinedVelocity.x, yVelocity, combinedVelocity.z);
								

								AABB attackBox = AABB.of(BoundingBox.fromCorners(
										new Vec3i((int) (currentCenter.x - circleRadius),
												(int) (currentCenter.y - circleRadius),
												(int) (currentCenter.z - circleRadius)),
										new Vec3i((int) (currentCenter.x + circleRadius),
												(int) (currentCenter.y + circleRadius),
												(int) (currentCenter.z + circleRadius))));
								// AABB attackBox = entity.getBoundingBox().inflate(3.0);
								List<LivingEntity> circleTargets = entity.level().getEntitiesOfClass(LivingEntity.class,
										attackBox, e -> e != entity && e.isAlive());

								float damage = (3.0F);
								
								for (LivingEntity target : circleTargets) {
									boolean success = Damager.hurt(entity, target, damage);
									if (success) { // Knock the target into the air
								float targetY = (float)com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity).y() + 10 + (((float)currentTick[0])/(float)(firstFormStart));
								Vec3 curVel = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.velocity(target);
								if (com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.local(target.position()).y() < targetY)
											MovementHelper.setVelocity(target, curVel.add(0, Math.min(Math.max(targetY-target.position().y(), 0.7), 1.1), 0));
									}
								}

								level.playSound(null, entity.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
										SoundSource.PLAYERS, 1.1F, 1.2F);

								// Clear attack flag after attack completes, but keep defense active
								GuardStateHelper.clearAttackFlag(entity);
								GuardStateHelper.enableContinuousDefense(entity);
							} catch (Exception e) {
								Log.error("Love Breathing First Form attack error: " + e.getMessage());
								e.printStackTrace();
							}
						}
                		
                		
                	} // END OF CIRCLING
                	
                	if (currentTick[0] == firstFormStart) { // Start the original first form

                        // Play player animation
                        playEntityAnimation(entity, "love_first_form");
                        
                        // Trigger whip animation (client-side)
                        EnhancedLoveForms.triggerWhipAnimation(entity, "love_first_form", 1.0);
                	}

                	if (currentTick[0]-firstFormStart < 26) { // Preparing for the pounce (1.31 seconds)
                		if (currentTick[0] % 5 == 0 && currentTick[0]-firstFormStart < 10) {
                			level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                				    ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("kimetsunoyaiba", "sword_sweep")),
                				    SoundSource.PLAYERS, 1.0f, 1.5f);
                		}
                	}
                	else if (currentTick[0]-firstFormStart < 52) { // Sprinting fast (2.6 seconds)
                		if (currentTick[0]-firstFormStart < 27) {
                			level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                				    SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, 1.0f, 2.0f);
                			level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                				    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.7f);
                		}
                		if (currentTick[0]-firstFormStart < 31 && serverLevel != null) {
                			serverLevel.sendParticles(
            						ModParticles.LOVE_IMPACT.get(),
            						entity.getX(), entity.getY(), entity.getZ(),
            						3, 0.3, 0.3, 0.3, 0
            					);
                		}
						if ((currentTick[0] - firstFormStart) % 2 == 0) {
                  			level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                                            SoundEvents.HORSE_STEP, SoundSource.PLAYERS, 1.0f, 2.0f);
                		}
                		// Make the player zoom forward
                		Vec3 forward = vectors[0].scale(1.4); // Speed boost
                		MovementHelper.setVelocity(entity, new Vec3(forward.x, entity.getDeltaMovement().y, forward.z));
                		//entity.setDeltaMovement(forward.x, entity.getDeltaMovement().y, forward.z);

                		
                	}
                	else if (currentTick[0]-firstFormStart < 55) { // Floating and spinning (2.75 seconds)
                		// Give the player slow falling
                		if (currentTick[0]-firstFormStart == 52) {
                			entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, false, false));
                		}
                	}
                	else if (currentTick[0]-firstFormStart > 55 && currentTick[0] % 2 == 1 && currentTick[0]-firstFormStart < 80) { // Sword swing - damage all targets

                		if (currentTick[0] % 3 == 0) {
                			level.playSound(null, entity.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                        			SoundSource.PLAYERS, 1.5F, 1.3F);
                		}

                	}
                	
                	if (currentTick[0]-firstFormStart >= 27 && currentTick[0]-firstFormStart < 70) {
                		// Collect targets within 6 blocks that are targetable
                		
                			AABB searchBox2 = entity.getBoundingBox().inflate(7.0);
                			List<LivingEntity> nearby = level.getEntitiesOfClass(
                				LivingEntity.class, searchBox2,
                				e -> e != entity && e.isAlive() && EnhancedLoveForms.isTargetable(entity, e)
                			);

                			for (LivingEntity target : nearby) {
                				if (!targets.contains(target)) {
                					targets.add(target);
                					// Spawn love_slash particles on newly added target
                					double particleY = target.getY() + target.getBbHeight() * 0.5;
                					if (serverLevel != null) {
                					serverLevel.sendParticles(
                						ModParticles.LOVE_SLASH.get(),
                						target.getX(), particleY, target.getZ(),
                						3, 0.3, 0.3, 0.3, 0
                					);
                					level.playSound(null, target.getX(), target.getY(), target.getZ(),
                        				    ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("kimetsunoyaiba", "sword_sweep")),
                        				    SoundSource.PLAYERS, 1.0f, 1.5f);
                				}
                			}
                		}
                	}
                	if (currentTick[0]-firstFormStart > 50 && currentTick[0]-firstFormStart < 80 && currentTick[0] % 2 == 0) {
                		if (Config.logDebug)
                			Log.debugEvery("love-variation-damage:" + entity.getUUID(), 1000,
                			    "Damaging {} targets on tick {}", targets.size(), currentTick[0]);
                		for (LivingEntity target : targets) {
                			if (Math.random() < 0.4) {
	                			//System.out.println("Trying to damage " + target.getName().getString());
	                			float damage = (8.0F);
	                			boolean damaged = Damager.hurt(entity, target, damage);
	                			//System.out.println("Damaging " + target.getName().getString() + " " + damaged);
	                			if (serverLevel != null) {
	                				double targetHeight = target.getEyeHeight();
	                				double offsetX = (Math.random() - 0.5) * 0.8;
	        						double offsetY = Math.random() * targetHeight;
	        						double offsetZ = (Math.random() - 0.5) * 0.8;
	        						serverLevel.sendParticles(
	        							ModParticles.LOVE_IMPACT.get(),
	        							target.getX() + offsetX,
	        							target.getY() + offsetY,
	        							target.getZ() + offsetZ,
	        							1, 0, 0, 0, 0
	        						);
	
	        						serverLevel.sendParticles(
	            							ParticleTypes.FLASH,
	            							target.getX() - offsetX,
	            							target.getY() - offsetY,
	            							target.getZ() - offsetZ,
	            							1, 0, 0, 0, 0
	            						);
	                			}
	
//	    						level.playSound(null, target.getX(), target.getY(), target.getZ(),
//	                				    ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("kimetsunoyaiba", "punch1")),
//	                				    SoundSource.PLAYERS, 1.0f, 1.5f);
	
	    						level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
	                				    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 0.7f);
	
	    						level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
	                				    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 2f);
                			}
                		}
                	}

	            	currentTick[0] += interval;
	            }, interval, totalDuration);
                
               
                // Schedule cleanup
                AbilityScheduler.scheduleOnce(entity, () -> {
                    GuardStateHelper.clearGuardState(entity);
                    setCancelAttackSwing(entity, false);
                    
                    MovementHelper.setStepHeight(entity, originalStepHeight);
                }, totalDuration+2);
            },
            Collections.emptySet()  // Applies to all Love Breathing swords
        );

        VariationRegistry.register(22001, variation);
        Log.debug("DEBUG: Registered '" + variation.getName() + "' for form ID 22001");
    }

    /**
     * Love Breathing Fourth Form: The Heartbreak of Unrequited Love, Whipped.
     * This preserves the current Fourth Form implementation while the base form
     * is held for a future redesign.
     */
    private static void registerFourthFormVariation() {
        BreathingFormVariation variation = new BreathingFormVariation(
            "The Heartbreak of Unrequited Love, Whipped",
            "Catch incoming targets with the whip-blade, toss them aside, and open them for a counterattack",
            6,
            (entity, level, formId) -> {
                ServerLevel serverLevel = level instanceof ServerLevel ? (ServerLevel) level : null;
                float[][][] particlePoints = ParticlePositions.fourth_form.get("point_a");
                float damage = 24.0F;
                boolean isDemon = Damager.isDemon(entity);

                GuardStateHelper.setGuardState(entity, damage, formId);

                if (entity instanceof Player player) {
                    AnimationHelper.playAnimationOnLayer(player, "love_fourth_form", -1, 1.0F, 3000);
                } else {
                    playEntityAnimation(entity, "love_fourth_form");
                }
                EnhancedLoveForms.triggerWhipAnimation(entity, "love_fourth_form", 1.0);
                AnimationHelper.triggerKanrojiSwordAnimation(entity, "love_fourth_form");
                setCancelAttackSwing(entity, true);

                final int totalDuration = 60;
                final int[] currentTick = {0};
                final List<LivingEntity> targets = new ArrayList<>();
                final Vec3[] vectors = new Vec3[4];
                float yawStart = (float) Math.toRadians(-entity.getYRot());

                vectors[0] = entity.position();
                vectors[1] = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity);
                vectors[2] = new Vec3(Math.sin(yawStart + Math.PI / 2.0D), 0,
                    Math.cos(yawStart + Math.PI / 2.0D)).normalize();
                vectors[3] = vectors[2].cross(vectors[1]).normalize();

                AbilityScheduler.scheduleRepeating(entity, () -> {
                    if (currentTick[0] == 38 || (currentTick[0] < 38 && currentTick[0] % 3 == 0)) {
                        float yaw = (float) Math.toRadians(-entity.getYRot());
                        vectors[0] = entity.position();
                        vectors[1] = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity);
                        if (vectors[1].y > 0) {
                            vectors[1] = new Vec3(vectors[1].x, 0, vectors[1].z);
                        }
                        vectors[2] = new Vec3(Math.sin(yaw + Math.PI / 2.0D), 0,
                            Math.cos(yaw + Math.PI / 2.0D)).normalize();
                        vectors[3] = vectors[2].cross(vectors[1]).scale(-1).normalize();
                    }

                    if (currentTick[0] <= 15 && currentTick[0] % 2 == 0) {
                        int radius = 4;
                        AABB rayBox = new AABB(vectors[0].subtract(radius, radius, radius),
                            vectors[0].add(radius, radius, radius));
                        List<LivingEntity> nearby = level.getEntitiesOfClass(
                            LivingEntity.class, rayBox,
                            target -> target != entity && target.isAlive()
                                && EnhancedLoveForms.isTargetable(entity, target)
                                && !targets.contains(target));
                        targets.addAll(nearby);

                        rayBox = new AABB(vectors[0].add(vectors[1].scale(5)).subtract(radius, radius, radius),
                            vectors[0].add(vectors[1].scale(5)).add(radius, radius, radius));
                        nearby = level.getEntitiesOfClass(
                            LivingEntity.class, rayBox,
                            target -> target != entity && target.isAlive()
                                && EnhancedLoveForms.isTargetable(entity, target)
                                && !targets.contains(target));
                        targets.addAll(nearby);

                        for (LivingEntity target : nearby) {
                            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                                SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 1.0F, 1.2F);
                            MovementHelper.setVelocity(target, new Vec3(0, 0.8F, 0));

                            if (serverLevel != null) {
                                for (float angle = 0; angle < Math.PI * 2.0F; angle += 0.2F) {
                                    Vec3 position = target.position().add(1.5F * Math.sin(angle), 1, 1.5F * Math.cos(angle));
                                    serverLevel.sendParticles(
                                        EnhancedLoveForms.createLoveParticleOptions(
                                            isDemon ? new Vector3f(0.8196F, 0, 0.286F)
                                                : new Vector3f(1.0F, 0.4F, 0.7F), 1.8F),
                                        position.x, position.y, position.z, 2,
                                        0.05, 0.05, 0.05, 0);
                                }
                            }
                        }
                    } else if (currentTick[0] < 35) {
                        Vec3 point = vectors[0].add(vectors[1].scale(7)).add(0, 5, 0);
                        for (LivingEntity target : targets) {
                            MovementHelper.setVelocity(target, point.subtract(target.position()));
                        }
                    } else if (currentTick[0] < 38) {
                        Vec3 point = vectors[0].add(vectors[1].scale(6)).add(0, 7, 0)
                            .add(vectors[2].scale(-8));
                        for (LivingEntity target : targets) {
                            MovementHelper.setVelocity(target, point.subtract(target.position()));
                        }
                    } else if (currentTick[0] < 41) {
                        if (currentTick[0] == 39) {
                            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.5F, 0.8F);
                            for (LivingEntity target : targets) {
                                Damager.hurt(entity, target, damage);
                            }
                        }
                        for (LivingEntity target : targets) {
                            MovementHelper.setVelocity(target, vectors[1].scale(1.5F).add(0, 0.8F, 0));
                        }
                    }

                    EnhancedLoveForms.renderLovePointFrame(serverLevel, entity, particlePoints, currentTick[0],
                        vectors[1], vectors[2], vectors[3], isDemon, 1.8F, 1.5F);
                    currentTick[0]++;
                }, 1, totalDuration);

                AbilityScheduler.scheduleOnce(entity, () -> {
                    EnhancedLoveForms.clearLovePointFrame(entity);
                    GuardStateHelper.clearGuardState(entity);
                    setCancelAttackSwing(entity, false);
                }, totalDuration + 2);
            },
            Collections.emptySet()
        );

        VariationRegistry.register(22004, variation);
        Log.debug("DEBUG: Registered '" + variation.getName() + "' for form ID 22004");
    }
    
    /**
     * Fifth Form: Swaying Love, Wildclaw, Everlasting Beauty
     * Enhanced Love Fifth Form (22005)
     */
	private static void registerFifthFormVariation() {
		BreathingFormVariation variation = new BreathingFormVariation(
				"Fifth Form: Swaying Love, Wildclaw, Everlasting Beauty",
				"Whip the target and do a spin to knock them back, and then hit them with the love tornado",
				16,
				(entity, level, formId) -> {
					final int fifthFormStart = 30; // Start the og fifth form 3 seconds later

					ServerLevel serverLevel = (level instanceof ServerLevel ? (ServerLevel) level : null);
					boolean isDemon = Damager.isDemon(entity);
					float[][][] particlePointsFifthForm = ParticlePositions.fifth_form.get("point_a");
					float[][][] particlePointsSwingLeft = ParticlePositions.sword_to_left.get("point_a");
					float[][][] particlePointsSwingRight = ParticlePositions.sword_to_right.get("point_a");
					float[][][] particlePointsRotate = ParticlePositions.sword_rotate.get("point_a");

					float damage = (10.0F);
					// Set guard state (formId auto-injected as 22005)
					GuardStateHelper.setGuardState(entity, damage * 0.75f, formId);

					// Prevent normal attack swing
					setCancelAttackSwing(entity, true);

					final int totalDuration = 96 + fifthFormStart; // 5.8 seconds
					final int[] currentTick = { 0 };
					final int interval = 1;

					final Vec3[] vecs = new Vec3[5]; // 0=position, 1=forward, 2=right, 3=up, 4=target
					float yawStart = (float) Math.toRadians(
							-com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.yaw(entity));

					// Build orthonormal basis (forward, right, up)
					vecs[0] = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity);
					vecs[1] = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.look(entity); // Forward vector
					vecs[2] = new Vec3(Math.sin(yawStart + Math.PI / 2), 0, Math.cos(yawStart + Math.PI / 2))
							.normalize(); // Right vector (90° from forward on horizontal plane)
					vecs[3] = vecs[2].cross(vecs[1]).normalize(); // Up vector (right × forward, perpendicular to both)

					final float[] yawPitch = { 0, 0 };

					final int range = 60;

					AbilityScheduler.scheduleRepeating(entity, () -> {

						if (currentTick[0] == fifthFormStart) {
							// Play player animation
							playEntityAnimation(entity, "love_fifth_form");

							// Trigger whip animation (client-side)
							EnhancedLoveForms.triggerWhipAnimation(entity, "love_fifth_form", 1.0);
						}

						if (currentTick[0] - fifthFormStart == 25
								|| (currentTick[0] - fifthFormStart < 25 && currentTick[0] % 4 == 0)) {
							float yaw = (float) Math.toRadians(
									-com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.yaw(entity));

							// Build orthonormal basis (forward, right, up)
							vecs[0] = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
									.position(entity);
							vecs[1] = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.look(entity); // Forward vector
							if (vecs[1].y > 0)
								vecs[1] = new Vec3(vecs[1].x, 0, vecs[1].z);
							vecs[2] = new Vec3(Math.sin(yaw + Math.PI / 2), 0, Math.cos(yaw + Math.PI / 2)).normalize(); // Right vector (90° from forward on horizontal plane)
							vecs[3] = vecs[2].cross(vecs[1]).scale(-1).normalize(); // Up vector (right × forward, perpendicular to both)
							if (currentTick[0] - fifthFormStart == 25) {
								yawPitch[0] = (float) Math.toDegrees(Math.atan2(-vecs[1].x, vecs[1].z));
								yawPitch[1] = (float) Math.toDegrees(Math.atan2(-vecs[1].y,
										Math.sqrt(vecs[1].x * vecs[1].x + vecs[1].z * vecs[1].z)));

								Vec3 eyePos = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
										.eye(entity);
								// Find the target block
								for (int i = 1; i < range; i++) {
									Vec3 vec = eyePos.add(vecs[1].scale(i));

									vecs[4] = vec; // Set the target position

									// Check block collision
									BlockPos blockPos = BlockPos.containing(
											com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
													.world(vec));
									if (!level.getBlockState(blockPos).isAir()) {

										break; // Stop at first block hit
									}
								}
							}
						}

						float[][][] particlePoints = null;
						int particlePointsOffset = 0;

						if (currentTick[0] >= fifthFormStart) {
							particlePoints = particlePointsFifthForm;
							particlePointsOffset = -fifthFormStart;
						} else if (currentTick[0] < fifthFormStart / 3) { // right
							particlePoints = particlePointsSwingRight;
							particlePointsOffset = 0;
							if (currentTick[0] == 0) {
								// Play player animation
								playEntityAnimation(entity, "sword_to_right");

								// Trigger whip animation (client-side)
								EnhancedLoveForms.triggerWhipAnimation(entity, "sword_to_right", 1.0);

								// Hit all the targets in front of you forward (big sweep with knockback)

								AABB hitBox = new AABB(
										entity.position().add(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(9)).add(-9, -4, -9),
										entity.position().add(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(5).add(9, 4, 9)));
								List<Entity> targets = entity.level().getEntities(entity, hitBox, e -> e != entity);

								for (Entity target : targets) {
									if (target instanceof LivingEntity le
											&& EnhancedLoveForms.isTargetable(entity, le)) {
										MovementHelper.setVelocity(le, le.getDeltaMovement().add(
												(le.position().subtract(entity.position())).normalize().scale(1.5f)));
										Damager.hurt(entity, le, damage * 0.4f);
										if (serverLevel != null)
											serverLevel.sendParticles(
													ModParticles.LOVE_IMPACT.get(),
													le.position().x, le.position().y, le.position().z,
													1, 0.3, 0.3, 0.3, 0);
									}
								}
							}
						} else if (currentTick[0] < fifthFormStart * 2 / 3) { // left
							particlePoints = particlePointsSwingLeft;
							particlePointsOffset = fifthFormStart / 3;
							if (currentTick[0] == fifthFormStart / 3) {
								// Play player animation
								playEntityAnimation(entity, "sword_to_left");

								// Trigger whip animation (client-side)
								EnhancedLoveForms.triggerWhipAnimation(entity, "sword_to_left", 1.0);

								// Hit all the targets in front of you forward (big sweep with knockback)

								AABB hitBox = new AABB(
										entity.position().add(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(9)).add(-9, -4, -9),
										entity.position().add(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(5).add(9, 4, 9)));
								List<Entity> targets = entity.level().getEntities(entity, hitBox, e -> e != entity);

								for (Entity target : targets) {
									if (target instanceof LivingEntity le
											&& EnhancedLoveForms.isTargetable(entity, le)) {
										MovementHelper.setVelocity(le, le.getDeltaMovement().add(
												(le.position().subtract(entity.position())).normalize().scale(1.5f)));
										Damager.hurt(entity, le, damage * 0.9f);
										if (serverLevel != null)
											serverLevel.sendParticles(
													ModParticles.LOVE_IMPACT.get(),
													le.position().x, le.position().y, le.position().z,
													1, 0.3, 0.3, 0.3, 0);
									}
								}
							}
						} else if (currentTick[0] < fifthFormStart) { // rotate
							particlePoints = particlePointsRotate;
							particlePointsOffset = fifthFormStart * 2 / 3;
							if (currentTick[0] == fifthFormStart * 2 / 3) {
								// Play player animation
								playEntityAnimation(entity, "sword_rotate");

								// Trigger whip animation (client-side)
								EnhancedLoveForms.triggerWhipAnimation(entity, "sword_rotate", 1.0);

								// Hit all the targets around you forward (big sweep with knockback)

								AABB hitBox = entity.getBoundingBox().inflate(12.0);
								List<Entity> targets = entity.level().getEntities(entity, hitBox, e -> e != entity);

								for (Entity target : targets) {
									if (target instanceof LivingEntity le
											&& EnhancedLoveForms.isTargetable(entity, le)) {
										MovementHelper.setVelocity(le, le.getDeltaMovement().add(
												(le.position().subtract(entity.position())).normalize().scale(1.5f)));
										Damager.hurt(entity, le, damage * 0.4f);
										if (serverLevel != null)
											serverLevel.sendParticles(
													ModParticles.LOVE_IMPACT.get(),
													le.position().x, le.position().y, le.position().z,
													1, 0.3, 0.3, 0.3, 0);
									}
								}
							}
						}

						int pointFrame = currentTick[0] + particlePointsOffset;
						if (serverLevel != null && particlePoints != null
								&& pointFrame >= 0 && pointFrame < particlePoints.length) {
							EnhancedLoveForms.renderLovePointFrame(serverLevel, entity,
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity),
									particlePoints, pointFrame, vecs[1], vecs[2], vecs[3],
									isDemon, 1.8F, 1.5F, true);
						}

						if (currentTick[0] >= fifthFormStart && currentTick[0] - fifthFormStart < 14) {
							// Jump upwards and backwards (do the backflip)
							MovementHelper.lookAtTarget(entity);
							MovementHelper.setVelocity(entity,
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).normalize().scale(-0.65).add(0, 1.5f, 0));
						} else if (currentTick[0] >= fifthFormStart && currentTick[0] - fifthFormStart < 25) {
							// Hover and aim
							MovementHelper.setVelocity(entity, entity.getDeltaMovement().multiply(1, 0, 1));
							MovementHelper.lookAtTarget(entity);
						} else if (currentTick[0] >= fifthFormStart && currentTick[0] - fifthFormStart == 26) {
							// Start the sword slashes and tornado
							LoveTornadoSpawner.spawnLoveTornado(
									level,
									vecs[4],
									yawPitch[0] + 180,
									yawPitch[1],
									"love_fifth_form",
									85);
							LoveSwordSlashesSpawner.spawnLoveSwordSlashes(
									level,
									vecs[4],
									yawPitch[0] + 180,
									yawPitch[1],
									"love_fifth_form",
									85);
							entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,
									totalDuration + 2 - currentTick[0] - fifthFormStart, 3)); // To stop the fall damage
						} else if (currentTick[0] >= fifthFormStart && currentTick[0] - fifthFormStart < 31) {
							// Tornado is starting in the thin phase
							// Launch in the direction
							MovementHelper.setRotation(entity, yawPitch[0], yawPitch[1]);
							float percent = (float) (currentTick[0] - fifthFormStart - 25f) / (31f - 25f);
							Vec3 targetPos = vecs[0].scale(1 - percent).add(vecs[4].scale(percent)); // Go from position vecs[0] to position vecs[4]
							MovementHelper.setVelocity(entity, targetPos.subtract(entity.position())); // Set the velocity to the difference in position to target position

							int r = 6;
							AABB rayBox = new AABB(targetPos.subtract(r, r, r), targetPos.add(r, r, r));
							List<LivingEntity> entitiesInRay = level.getEntitiesOfClass(
									LivingEntity.class, rayBox,
									e -> e != entity && e.isAlive() && EnhancedLoveForms.isTargetable(entity, e));
							for (LivingEntity le : entitiesInRay) {
								float x = (float) (le.position().x + (Math.random() - 0.5) * le.getEyeHeight());
								float y = (float) (le.position().y + (Math.random() - 0.5) * le.getEyeHeight());
								float z = (float) (le.position().z + (Math.random() - 0.5) * le.getEyeHeight());
								serverLevel.sendParticles(
										ModParticles.LOVE_IMPACT.get(),
										x, y, z,
										1, 0.3, 0.3, 0.3, 0);

								level.playSound(null, x, y, z,
										SoundEvents.PLAYER_ATTACK_STRONG,
										SoundSource.PLAYERS, 1.0f, 1f);
								Damager.hurt(entity, le, damage * 0.5f, true);
							}
						} else if (currentTick[0] > fifthFormStart && currentTick[0] - fifthFormStart < 41) {
							// Landed on the ground
							MovementHelper.setVelocity(entity, vecs[4].subtract(entity.position())); // entity is supposed to be at vecs[4] position
						} else if (currentTick[0] > fifthFormStart && currentTick[0] - fifthFormStart < 45) {
							// Big cloud of slashes at the end of the tornado
							MovementHelper.setVelocity(entity, vecs[4].subtract(entity.position())); // entity is supposed to be at vecs[4] position
							if (serverLevel != null) {
								for (int i = 0; i < 5; i++) {
									// Spawn a cloud of sword slashes at the target point
									float x = (float) (vecs[4].x + (Math.random() - 0.5) * 15);
									float y = (float) (vecs[4].y + (Math.random() - 0.5) * 15);
									float z = (float) (vecs[4].z + (Math.random() - 0.5) * 15);
									serverLevel.sendParticles(
											ModParticles.LOVE_SLASH.get(),
											x, y, z,
											3, 0.3, 0.3, 0.3, 0);

									level.playSound(null, x, y, z,
											ForgeRegistries.SOUND_EVENTS
													.getValue(new ResourceLocation("kimetsunoyaiba", "sword_sweep")),
											SoundSource.PLAYERS, 1.0f, 1.5f);
								}
							}
							if (currentTick[0] > fifthFormStart && currentTick[0] % 2 == 0) {
								int r = (10 + currentTick[0] - fifthFormStart - 41);
								AABB rayBox = new AABB(vecs[4].subtract(r, r, r), vecs[4].add(r, r, r));
								List<LivingEntity> entitiesInRay = level.getEntitiesOfClass(
										LivingEntity.class, rayBox,
										e -> e != entity && e.isAlive() && EnhancedLoveForms.isTargetable(entity, e));
								for (LivingEntity le : entitiesInRay) {
									if (Math.random() > 0.5)
										continue;
									float x = (float) (le.position().x + (Math.random() - 0.5) * le.getEyeHeight());
									float y = (float) (le.position().y + (Math.random() - 0.5) * le.getEyeHeight());
									float z = (float) (le.position().z + (Math.random() - 0.5) * le.getEyeHeight());
									serverLevel.sendParticles(
											ModParticles.LOVE_IMPACT.get(),
											x, y, z,
											1, 0.3, 0.3, 0.3, 0);

									level.playSound(null, x, y, z,
											SoundEvents.PLAYER_ATTACK_STRONG,
											SoundSource.PLAYERS, 1.0f, 1f);
									Damager.hurt(entity, le, damage * 0.5f, true);
								}
							}
						} else if (currentTick[0] > fifthFormStart && currentTick[0] - fifthFormStart < 55) {
							// Expanding Bezier rings replace the old explosion cloud.
							MovementHelper.setVelocity(entity, vecs[4].subtract(entity.position())); // entity is supposed to be at vecs[4] position
							EnhancedLoveForms.renderLoveRingFrame(serverLevel, entity,
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(vecs[4]),
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(vecs[1]).normalize(),
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(vecs[2]).normalize(),
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(vecs[3]).normalize(),
									currentTick[0], isDemon);

							if (currentTick[0] % 2 == 0) {
								int r = (10 + currentTick[0] - fifthFormStart - 45);
								AABB rayBox = new AABB(vecs[4].subtract(r, r, r), vecs[4].add(r, r, r));
								List<LivingEntity> entitiesInRay = level.getEntitiesOfClass(
										LivingEntity.class, rayBox,
										e -> e != entity && e.isAlive() && EnhancedLoveForms.isTargetable(entity, e));
								for (LivingEntity le : entitiesInRay) {
									float x = (float) (le.position().x + (Math.random() - 0.5) * le.getEyeHeight());
									float y = (float) (le.position().y + (Math.random() - 0.5) * le.getEyeHeight());
									float z = (float) (le.position().z + (Math.random() - 0.5) * le.getEyeHeight());
									serverLevel.sendParticles(
											ModParticles.LOVE_IMPACT.get(),
											x, y, z,
											1, 0.3, 0.3, 0.3, 0);

									level.playSound(null, x, y, z,
											SoundEvents.PLAYER_ATTACK_STRONG,
											SoundSource.PLAYERS, 1.0f, 1f);
									Damager.hurt(entity, le, damage);
								}
							}

						} else if (currentTick[0] > fifthFormStart && currentTick[0] - fifthFormStart < 75) {
							// Post explosion rings
							EnhancedLoveForms.renderLoveRingFrame(serverLevel, entity,
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(vecs[4]),
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(vecs[1]).normalize(),
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(vecs[2]).normalize(),
									com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.world(vecs[3]).normalize(),
									currentTick[0], isDemon);

						}

						currentTick[0] += interval;
					}, interval, totalDuration);

					// Schedule cleanup
					AbilityScheduler.scheduleOnce(entity, () -> {
						GuardStateHelper.clearGuardState(entity);
						setCancelAttackSwing(entity, false);
					}, totalDuration + 2); // 3.2 seconds
				},
				Collections.emptySet() // Applies to all Love Breathing swords
		);

		VariationRegistry.register(22005, variation);
		Log.debug("DEBUG: Registered '" + variation.getName() + "' for form ID 22005");
	}

    /**
     * Love Breathing Third Form variation: Catlove Shower.
     */
    private static void registerThirdFormVariation() {
        BreathingFormVariation variation = new BreathingFormVariation(
            "Third Form: Catlove Shower",
            "Overhead rain of whip slashes",
            4,
            (entity, level, formId) -> {
            	 // Set guard state (formId auto-injected as 22003)
                GuardStateHelper.setGuardState(entity, 8.0, formId);

                // Play player animation
                playEntityAnimation(entity, "love_third_form");

                // Trigger whip animation (client-side)
                EnhancedLoveForms.triggerWhipAnimation(entity, "love_third_form", 1.0);

					boolean isDemon = Damager.isDemon(entity);

                // Prevent normal attack swing
                setCancelAttackSwing(entity, true);

                // Spawn love sword slashes visual effect
                Vec3 spawnPos = entity.position().add(0, entity.getEyeHeight(), 0); // Eye level
                Vec3 lookVec = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity);

                final ServerLevel serverLevel = level instanceof ServerLevel ? (ServerLevel)level : null;
                final String modelKey = "love";
                final String[] slashAnimations = {
                    "sword_to_left", "sword_to_right", "sword_to_upper", "sword_to_left_reverse", "sword_to_right_reverse"
                };

                
                boolean[] spawnedLoveSlashes = {false};

                final int totalDuration = 40; // 2 seconds
                final int[] currentTick = {0};
                final int interval = 1;

                final Vec3[] vectors = new Vec3[3];
                // Get initial forward and right vectors using yaw (handles looking up/down)
                float yawRad = (float) Math.toRadians(-entity.getYRot());
                vectors[0] = new Vec3(Math.sin(yawRad), 0, Math.cos(yawRad)).normalize();
                // Rotate 90 degrees counter-clockwise for RIGHT direction: (x, 0, z) -> (-z, 0, x)
                vectors[1] = new Vec3(-vectors[0].z, 0, vectors[0].x);
                
                float [][][] particlePoints = ParticlePositions.third_form.get("point_a");
                
                double ogY = entity.position().y; // TODO: Measure the delta Y and add that to the Y position of the love sword slashes
                
                MovementHelper.setVelocity(entity, new Vec3(0, 0.75f, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 5, 10, false, false));
                entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, totalDuration+10, 10, false, false));
                
                HashMap<Integer, List<LivingEntity>> targets = new HashMap<Integer, List<LivingEntity>>();
                ArrayList<LivingEntity> hitTargets = new ArrayList<LivingEntity>();
                
                //LoveSwordSlashesEntity[] swordSlashes = {null};
                
                int range = 30;
                
                 AbilityScheduler.scheduleRepeating(entity, () -> {

                    if (currentTick[0] == 0) {
                        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                            ModSounds.LOVE_LAUNCH.get(), SoundSource.PLAYERS, 1.0F, 1.4F);
                    }

                  	if (currentTick[0] % 4 == 0) {
                		// Use yaw rotation to get forward direction (works even when looking up/down)
                		float yaw = (float) Math.toRadians(-entity.getYRot());
                		vectors[0] = new Vec3(Math.sin(yaw), 0, Math.cos(yaw)).normalize();
                		// Rotate 90 degrees counter-clockwise for RIGHT direction: (x, 0, z) -> (-z, 0, x)
                		vectors[1] = new Vec3(-vectors[0].z, 0, vectors[0].x);
                		
                		// Raycast to find collision point (block or entity)
                		Vec3 eyePos = entity.getEyePosition();
                		Vec3 lookAngle = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity);
                		vectors[2] = eyePos.add(lookAngle.scale(range)); // Default to max range
                		
                		MovementHelper.lookAtTarget(entity);

                		for (int i = 1; i < range; i++) {
                			Vec3 vec = eyePos.add(lookAngle.scale(i));

                			// Check block collision
                			BlockPos blockPos = new BlockPos((int)Math.floor(vec.x), (int)Math.floor(vec.y), (int)Math.floor(vec.z));
                			if (!level.getBlockState(blockPos).isAir()) {
                				vectors[2] = vec;
                				int r = 15;
                    			// Check entity collision for the giant cloud at the bottom
                    			AABB rayBox = new AABB(vec.subtract(r, r, r), vec.add(r, r, r));
                    			List<LivingEntity> entitiesInRay = level.getEntitiesOfClass(
                    				LivingEntity.class, rayBox,
                    						e -> e != entity && e.isAlive() && EnhancedLoveForms.isTargetable(entity, e)
                    			);
                    			targets.put(i, entitiesInRay);
                    			for (LivingEntity le : entitiesInRay) {
                    				float x = (float)(le.position().x + (Math.random()-0.5)*le.getEyeHeight());
    	                			float y = (float)(le.position().y + (Math.random()-0.5)*le.getEyeHeight());
    	                			float z = (float)(le.position().z + (Math.random()-0.5)*le.getEyeHeight());
    	                			if (serverLevel != null) {
	    		                		serverLevel.sendParticles(
	    		        						ModParticles.LOVE_IMPACT.get(),
	    		        						x, y, z,
	    		        						3, 0.3, 0.3, 0.3, 0
	    		        					);
    	                			}
    		                		
    		        				level.playSound(null, x, y, z,
    		                				   SoundEvents.PLAYER_ATTACK_STRONG,
    		                				    SoundSource.PLAYERS, 1.0f, 1f);
    		        				float damage = (8.0F);
                    				Damager.hurt(entity, le, damage);
                    			}
                				break; // Stop at first block hit
                			}
                			
                			int r = 5;
                			// Check entity collision
                			AABB rayBox = new AABB(vec.subtract(r, r, r), vec.add(r, r, r));
                			List<LivingEntity> entitiesInRay = level.getEntitiesOfClass(
                				LivingEntity.class, rayBox,
                    							e -> e != entity && e.isAlive() && EnhancedLoveForms.isTargetable(entity, e)
                			);
                			targets.put(i, entitiesInRay);
                			/*
                			if (!entitiesInRay.isEmpty()) {
                				vectors[2] = vec;
                				break; // Stop at first entity hit
                			}
                		*/
                			
                		}
                	}

                	
                 	if (serverLevel != null && particlePoints != null
                 		&& currentTick[0] >= 0 && currentTick[0] < particlePoints.length) {
                 		EnhancedLoveForms.renderLovePointFrame(serverLevel, entity,
                 			com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.position(entity),
                 			particlePoints, currentTick[0], vectors[0], vectors[1], new Vec3(0, 1, 0),
                 			isDemon, 1.2F, 1.0F, true);
                 	}
                	
                  	if (currentTick[0] > 15 && currentTick[0] < 35) {
                        if (currentTick[0] == 16) {
                            level.playSound(null, vectors[2].x, vectors[2].y, vectors[2].z,
                                ModSounds.LOVE_CATS_AND_CUTS.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                                ModSounds.LOVE_CATS_AND_CUTS.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                        }
                  		MovementHelper.lookAtTarget(entity);
                        Vec3 localVelocity = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.velocity(entity);
                        MovementHelper.setVelocity(entity, localVelocity.x, Math.max(localVelocity.y, 0), localVelocity.z);
                		if (serverLevel != null) {
                			for (int i = 0; i < 5; i++) {
                				String slashAnim = slashAnimations[(int) (Math.random() * slashAnimations.length)];
	                			// Spawn a cloud of sword slashes at the target point
	                			float x = (float)(vectors[2].x + (Math.random()-0.5)*15);
	                			float y = (float)(vectors[2].y + (Math.random()-0.5)*15);
	                			float z = (float)(vectors[2].z + (Math.random()-0.5)*15);
                                EnhancedLoveForms.spawnLoveFairyDust(serverLevel, new Vec3(x, y, z));
		                		
		                		
		                		
		        				level.playSound(null, x, y, z,
		                				    ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("kimetsunoyaiba", "sword_sweep")),
		                				    SoundSource.PLAYERS, 1.0f, 1.5f);

                                double slashAngle = (Math.random() - 0.5) * 12.0;
                                int arcLength = (int) (100 + Math.random() * 80);
                                Vec3 posOffset = new Vec3(
                                    (Math.random() - 0.5) * 1.2,
                                    0.6 + Math.random() * 1.6,
                                    (Math.random() - 0.5) * 1.2
                                );
                                if (Math.random() > 0.5) {
                                    BonePositionTracker.sendRawHorizontalSlashToClients(
                                        level,
                                        posOffset.add(0, -1, 0),
                                        modelKey,
                                        (float) slashAngle,
                                        Math.random() > 0.5,
                                        arcLength,
                                        100,
                                        0,
                                        0,
                                        (float) slashAngle * 10,
                                        1.5f,
                                        2.1f,
                                        15,
                                        entity.getUUID(),
                                        slashAnim
                                    );
                                } else {
                                    BonePositionTracker.sendRawVerticalSlashToClients(
                                        level,
                                        posOffset.add(0, -1, 0),
                                        modelKey,
                                        (float) slashAngle,
                                        false,
                                        arcLength,
                                        100,
                                        0,
                                        0,
                                        (float) slashAngle * 10,
                                        1.5f,
                                        2.1f,
                                        0,
                                        entity.getUUID(),
                                        slashAnim
                                    );
                                }
		        				
		        				x = (float)(vectors[2].x + (Math.random()-0.5)*15);
	                			y = (float)(vectors[2].y + (Math.random()-0.5)*15);
	                			z = (float)(vectors[2].z + (Math.random()-0.5)*15);
                                EnhancedLoveForms.spawnLoveFairyDust(serverLevel, new Vec3(x, y, z));
		                		
		                		x = (float)(vectors[2].x + (Math.random()-0.5)*15);
	                			y = (float)(vectors[2].y + (Math.random()-0.5)*15);
	                			z = (float)(vectors[2].z + (Math.random()-0.5)*15);
                                EnhancedLoveForms.spawnLoveFairyDust(serverLevel, new Vec3(x, y, z));
                			}
                		}
                	}
                	if (currentTick[0] >= 30) {
                		MovementHelper.lookAtTarget(entity);
                		MovementHelper.setVelocity(entity, entity.getDeltaMovement().x, Math.max(entity.getDeltaMovement().y, 0), entity.getDeltaMovement().z);
                		// Launch the sword slashes forward
                		if (spawnedLoveSlashes[0] == false) {
                			spawnedLoveSlashes[0] = true;

                			// Calculate direction vector from eye position to target
                            Vec3 direction = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.local(
                                vectors[2].subtract(entity.getEyePosition())).normalize();

                			// Calculate yaw from direction (Minecraft uses -Z as north, rotation is counterclockwise from south)
                			// atan2(x, z) gives angle from north axis
                            float yawSlashRot = (float) Math.toDegrees(Math.atan2(direction.x, -direction.z));

                            // Calculate pitch from normalized direction (negative because Minecraft pitch is inverted)
                            float pitchSlashRot = (float) -Math.toDegrees(Math.asin(direction.y));

                            // Spawn the love sword slashes entity
                            LoveSwordSlashesSpawner.spawnLoveSwordSlashes(
                                level, com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.eye(entity),
                                yawSlashRot, pitchSlashRot, "love_third_form", 40
                            );
                		}
                		if (serverLevel != null) {
                			// Hit them in reverse order, starting from furthest and then coming to the closest
                			int totalHits = totalDuration - 30;
                			int currentHit = currentTick[0] - 30;
                			int windowSize = targets.size() / totalHits;
                			for (int i = targets.size()-1-currentHit * windowSize; i >= targets.size()-1-(currentHit+1) * windowSize; i--)
                    			for (LivingEntity le : targets.get(i)) {
                    				//if (!hitTargets.contains(le)) {
                    				//	hitTargets.add(le);
	                    				float x = (float)(le.position().x + (Math.random()-0.5)*le.getEyeHeight());
	    	                			float y = (float)(le.position().y + (Math.random()-0.5)*le.getEyeHeight());
	    	                			float z = (float)(le.position().z + (Math.random()-0.5)*le.getEyeHeight());
	    		                		serverLevel.sendParticles(
	    		        						ModParticles.LOVE_IMPACT.get(),
	    		        						x, y, z,
	    		        						3, 0.3, 0.3, 0.3, 0
	    		        					);
	    		                		
	    		                		
	    		        				level.playSound(null, x, y, z,
	    		                				   SoundEvents.PLAYER_ATTACK_STRONG,
	    		                				    SoundSource.PLAYERS, 1.0f, 1f);
	    		        				float damage = (8.0F);
	                    				Damager.hurt(entity, le, damage);
                    				//}
                    			}
                		}
                	}

	            	currentTick[0] += interval;
	            }, interval, totalDuration);


                // Schedule cleanup
                AbilityScheduler.scheduleOnce(entity, () -> {
                    GuardStateHelper.clearGuardState(entity);
                    setCancelAttackSwing(entity, false);
                }, totalDuration+2); // 3.2 seconds
            },
            Collections.emptySet()
        );

        VariationRegistry.register(22003, variation);
        Log.debug("DEBUG: Registered '" + variation.getName() + "' for form ID 22003");
    }
    

	/**
	 * Love Breathing Sixth Form variation. This keeps the longer opening sequence
	 * while the base Sixth Form uses the shortened animation.
	 */
	private static void registerSixthFormVariation() {
		BreathingFormVariation variation = new BreathingFormVariation(
            "Sixth Form: Cat-Legged Winds of Love, Feral Fury",
            "Spinning tornado whip attack",
            5,
            (entity, level, formId) -> {
				boolean isDemon = Damager.isDemon(entity);
            	float damage = (10.0F);
            	ServerLevel serverLevel = (level instanceof ServerLevel ? (ServerLevel)level : null);
            	float [][][] particlePoints = ParticlePositions.sixth_form.get("point_a");
            	 // Set guard state (formId auto-injected as 22006)
                GuardStateHelper.setGuardState(entity, damage*1.75f, formId); // extra protection

                // Play player animation
                 playEntityAnimation(entity, "love_sixth_form");
                
                // Trigger whip animation (client-side)
                 // The variation starts with two separate whip attacks before the tornado.

                // Prevent normal attack swing
                setCancelAttackSwing(entity, true);

                final int totalDuration = 90; // 4.5 seconds
                final int[] currentTick = {0};
                final int interval = 1;
                
                final Vec3[] vectors = new Vec3[3];
                // Get initial forward and right vectors using yaw (handles looking up/down)
                float yawRad = (float) Math.toRadians(-entity.getYRot());
                vectors[0] = new Vec3(Math.sin(yawRad), 0, Math.cos(yawRad)).normalize();
                // Rotate 90 degrees counter-clockwise for RIGHT direction: (x, 0, z) -> (-z, 0, x)
                vectors[1] = new Vec3(-vectors[0].z, 0, vectors[0].x);
                
                AbilityScheduler.scheduleRepeating(entity, () -> {
            	
                	if (currentTick[0] == 0) {
						EnhancedLoveForms.triggerWhipAnimation(entity, "sword_to_right", 1.0);
                		MovementHelper.setVelocity(entity, com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(0.9f));
                	}
                	else if (currentTick[0] == 10) {
						EnhancedLoveForms.triggerWhipAnimation(entity, "sword_to_left", 1.0);
                		MovementHelper.setVelocity(entity, com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(0.9f));
                	}
                  else if (currentTick[0] == 20) {
                   		EnhancedLoveForms.triggerWhipAnimation(entity, "love_sixth_form", 1.0);
                  		level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                  				ModSounds.LOVE_BIG_SLASH_MEOW.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                   		MovementHelper.setVelocity(entity, com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(0.5f).add(0, 1, 0));
                		entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 3));
                	}
                	
                	if (currentTick[0] == 2 || currentTick[0] == 12 || currentTick[0] == 32) {
                		// Damage the idiots in front of you
                		if (serverLevel != null) {
                			Vec3 centerPos = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.eye(entity).add(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(6));
                			AABB searchBox = new AABB(centerPos, centerPos).inflate(6.0);
                			List<LivingEntity> nearby = level.getEntitiesOfClass(
                				LivingEntity.class, searchBox,
								e -> e != entity && e.isAlive() && EnhancedLoveForms.isTargetable(entity, e)
                			);

                			for (LivingEntity target : nearby) {
                				//if (Math.random() < 0.8) {
                					Damager.hurt(entity, target, damage, true, false, true);
                					// Spawn love_slash particles on newly added target
                					double particleY = target.getY() + target.getBbHeight() * 0.5;
                					serverLevel.sendParticles(
                						ModParticles.LOVE_SLASH.get(),
                						target.getX(), particleY, target.getZ(),
                						3, 0.3, 0.3, 0.3, 0
                					);
                					level.playSound(null, target.getX(), target.getY(), target.getZ(),
                        				    ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("kimetsunoyaiba", "sword_sweep")),
                        				    SoundSource.PLAYERS, 1.0f, 1.5f);
                				//}

                			}
                		}
                	}
                	
                	if (currentTick[0] % 4 == 0) {
                		// Use yaw rotation to get forward direction (works even when looking up/down)
                		float yaw = (float) Math.toRadians(-entity.getYRot());
                		vectors[0] = new Vec3(Math.sin(yaw), 0, Math.cos(yaw)).normalize();
                		// Rotate 90 degrees counter-clockwise for RIGHT direction: (x, 0, z) -> (-z, 0, x)
                		vectors[1] = new Vec3(-vectors[0].z, 0, vectors[0].x);
                	}
                	
                	if (currentTick[0] > 30 && currentTick[0] % 2 == 0) {
                 		Vec3 hitBoxCenter = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.eye(entity).add(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.lookDirection(entity).scale(6));
                		AABB hitBox = new AABB(hitBoxCenter, hitBoxCenter).inflate(6.0);
                        List<Entity> targets = entity.level().getEntities(entity, hitBox, e -> e != entity);

                        for (Entity target : targets) {
                        	/*if (target instanceof LivingEntity livingTarget) {
    	                        Damager.hurt(entity, livingTarget, damage/2);
    	
    	                        // Brief confusion
    	                        //livingTarget.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
                        	}*/
                        	// Knockback away from center
                            Vec3 knockbackDir = com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame
                                .local(target.position()).subtract(com.lerdorf.kimetsunoyaibamultiplayer.gravity.api.CombatGravityFrame.eye(entity));
                            if (knockbackDir.lengthSqr() > 1.0E-4D && target instanceof LivingEntity livingTarget) {
                                MovementHelper.addVelocity(livingTarget, knockbackDir.normalize());
                            }
                        }
                	}
                	
                 	if (currentTick[0] >= 20) { // Particles from particle positions (starting at tick 20
                         EnhancedLoveForms.renderLovePointFrame(serverLevel, entity, particlePoints, currentTick[0] - 20,
                            vectors[0], vectors[1], new Vec3(0, 1, 0), isDemon, 1.2f, 1.0f);
                    }
            	
	            	currentTick[0] += interval;
	            }, interval, totalDuration);
                
               
               
                
                // Schedule cleanup
                 AbilityScheduler.scheduleOnce(entity, () -> {
                     EnhancedLoveForms.clearLovePointFrame(entity);
                     GuardStateHelper.clearGuardState(entity);
                     setCancelAttackSwing(entity, false);
                 }, totalDuration+2);
             },
             Collections.emptySet()
         );

         VariationRegistry.register(22006, variation);
         Log.debug("DEBUG: Registered '" + variation.getName() + "' for form ID 22006");
     }
    

}
