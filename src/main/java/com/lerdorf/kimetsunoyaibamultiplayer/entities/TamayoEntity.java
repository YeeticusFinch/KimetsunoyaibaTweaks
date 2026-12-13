package com.lerdorf.kimetsunoyaibamultiplayer.entities;

import com.lerdorf.kimetsunoyaibamultiplayer.api.BloodDemonArtRegistry;
import com.lerdorf.kimetsunoyaibamultiplayer.blooddemonarts.BloodBewitchment;
import com.lerdorf.kimetsunoyaibamultiplayer.entities.ai.RangedDistanceGoal;
import com.lerdorf.kimetsunoyaibamultiplayer.items.ModItems;
import com.lerdorf.kimetsunoyaibamultiplayer.util.EntityTagHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Tamayo: a sunlight-sensitive demon allied with the Demon Slayer Corps. */
public class TamayoEntity extends AbstractDemonEntity {
    public static final String BLOOD_DEMON_ART_ID = BloodBewitchment.ART_ID;

    public TamayoEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.getPersistentData().putBoolean("oni", false);
        this.getPersistentData().putBoolean("kisatsutai", true);
        this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
            new ItemStack(ModItems.BLOOD_BEWITCHMENT.get()));
        this.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractDemonEntity.createDemonAttributes()
            .add(Attributes.MAX_HEALTH, 60.0D)
            .add(Attributes.ATTACK_DAMAGE, 3.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.30D)
            .add(Attributes.ARMOR, 4.0D)
            .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    public static void registerBloodDemonArt() {
        BloodBewitchment.register();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RestrictSunGoal(this));
        this.goalSelector.addGoal(2, new FloatGoal(this));
        this.goalSelector.addGoal(3, new RangedDistanceGoal(this, 1.0D, 15.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
            this, LivingEntity.class, 10, true, false,
            target -> target != this && DemonSlayerAggroHandler.isDemonTarget(target)
        ));
    }

    @Override
    protected boolean canTargetNonDemonVictim(LivingEntity target) {
        return false;
    }

    @Override
    protected BloodDemonArtRegistry.RegisteredBloodDemonArt getBloodDemonArt() {
        return BloodDemonArtRegistry.getArt(BLOOD_DEMON_ART_ID);
    }

    @Override
    protected double getBloodDemonArtRange() {
        return 40.0D;
    }

    @Override
    protected float getBloodDemonArtUseChance() {
        return 0.08F;
    }

    @Override
    protected String resolveWalkAnimation() {
        return "walk_female";
    }

    @Override
    protected String resolveSprintAnimation() {
        return "walk_female";
    }

    @Override
    protected double getSprintEnterSpeed(boolean currentlySprintingAnim) {
        return Double.MAX_VALUE;
    }

    @Override
    public void setSprinting(boolean sprinting) {
        super.setSprinting(false);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        if (other == this) {
            return true;
        }
        if (other instanceof LivingEntity living) {
            if (living instanceof TamayoEntity) {
                return true;
            }
            if (EntityTagHelper.isDemonSlayer(living)
                || EntityTagHelper.isCivilian(living)
                || living instanceof Villager
                || (living instanceof Player player && !player.getPersistentData().getBoolean("oni"))) {
                return true;
            }
            return false;
        }
        return super.isAlliedTo(other);
    }
}
