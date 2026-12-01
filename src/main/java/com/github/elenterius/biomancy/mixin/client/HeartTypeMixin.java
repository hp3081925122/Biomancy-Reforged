package com.github.elenterius.biomancy.mixin.client;

import com.github.elenterius.biomancy.init.ModMobEffects;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Hud.HeartType.class)
public abstract class HeartTypeMixin {

	@Inject(method = "forPlayer", at = @At("HEAD"), cancellable = true)
	private static void onForPlayer(Player player, CallbackInfoReturnable<Hud.HeartType> cir) {
		if (player.hasEffect(ModMobEffects.WITHDRAWAL) || player.hasEffect(ModMobEffects.TOXIN)) {
			cir.setReturnValue(Hud.HeartType.POISIONED);
		}
	}

}