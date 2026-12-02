package com.github.elenterius.biomancy.statuseffect;

import com.github.elenterius.biomancy.mixin.accessor.AbstractHorseAccessor;
import net.minecraft.world.entity.ConversionParams;
import com.github.elenterius.biomancy.init.ModParticleTypes;
import com.github.elenterius.biomancy.init.tags.ModDamageTypeTags;
import com.github.elenterius.biomancy.util.CombatUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.block.LevelEvent;
import net.neoforged.neoforge.event.EventHooks;

import java.util.UUID;

public class CorrosiveEffect extends StatusEffect {

	public CorrosiveEffect(MobEffectCategory category, int color) {
		super(category, color, false);
	}

	@Override
	public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity livingEntity, int amplifier) {
		int effectLevel = amplifier + 1;
		boolean isWet = livingEntity.isInWaterOrRain();
		float conversionProbability = 0.1f + 0.05f * effectLevel + (isWet ? 0.15f : 0);

		if (livingEntity.level().getRandom().nextFloat() < conversionProbability) {
			DamageSource lastDamageSource = livingEntity.getLastDamageSource();
			if (lastDamageSource != null && lastDamageSource.is(ModDamageTypeTags.C_IS_ACID)) {
				convertZombieToSkeleton(serverLevel, livingEntity);
			}
		}

		if (!livingEntity.isAlive()) return true;

		float damage = 2 * effectLevel + (isWet ? 0.5f : 0);
		CombatUtil.hurtWithAcid(livingEntity, damage);

		if (livingEntity.level().getRandom().nextFloat() < 0.85f) {
			float xz = livingEntity.getBbWidth() * 0.25f;
			float y = livingEntity.getBbHeight() * 0.25f;
			serverLevel.sendParticles(ModParticleTypes.FALLING_ACID.get(), livingEntity.getX(), livingEntity.getY(0.5f), livingEntity.getZ(), 4, xz, y, xz, 0);
		}

		return true;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return (duration + 1) % 8 == 0;
	}

	private boolean convertZombieToSkeleton(ServerLevel level, LivingEntity livingEntity) {
		if (livingEntity instanceof Zombie zombie && EventHooks.canLivingConvert(zombie, EntityTypes.SKELETON, timer -> {})) {
			Skeleton skeleton = zombie.convertTo(EntityTypes.SKELETON, ConversionParams.single(zombie, true, true), converted -> {});
			if (skeleton != null) {
				skeleton.setInvulnerableTime(60);
				EventHooks.onLivingConvert(zombie, skeleton);
				if (!zombie.isSilent()) {
					level.levelEvent(null, LevelEvent.SOUND_ZOMBIE_INFECTED, zombie.blockPosition(), 0);
				}
				return true;
			}
		}
		else if (livingEntity instanceof ZombieHorse zombieHorse && EventHooks.canLivingConvert(zombieHorse, EntityTypes.SKELETON_HORSE, timer -> {})) {
			SkeletonHorse horse = zombieHorse.convertTo(EntityTypes.SKELETON_HORSE, ConversionParams.single(zombieHorse, true, true), converted -> {});
			if (horse != null) {
				horse.setInvulnerableTime(60);
				((AbstractHorseAccessor) horse).biomancy$setOwnerReference(zombieHorse.getOwnerReference());
				horse.setTamed(zombieHorse.isTamed());
				EventHooks.onLivingConvert(zombieHorse, horse);
				if (!zombieHorse.isSilent()) {
					level.levelEvent(null, LevelEvent.SOUND_ZOMBIE_INFECTED, zombieHorse.blockPosition(), 0);
				}
				return true;
			}
		}

		return false;
	}

}
