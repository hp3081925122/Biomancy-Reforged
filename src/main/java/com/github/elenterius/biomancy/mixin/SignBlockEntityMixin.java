package com.github.elenterius.biomancy.mixin;

import com.github.elenterius.biomancy.init.ModMobEffects;
import com.github.elenterius.biomancy.styles.Fonts;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;
import java.util.function.UnaryOperator;

@Mixin(SignBlockEntity.class)
public abstract class SignBlockEntityMixin {

	// 26.3 将 SignBlockEntity.setMessages 重构为静态 updateMessages，此处在 updateSignText 中包装 updateText 回调以保留原初符文字体逻辑
	@ModifyArg(
			method = "updateSignText",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/SignBlockEntity;updateText(Ljava/util/function/UnaryOperator;Lnet/minecraft/world/level/block/entity/SignTextSlot;)Z"),
			index = 0
	)
	private UnaryOperator<SignText> onUpdateSignText(UnaryOperator<SignText> originalUpdater, @Local(argsOnly = true) Player player) {
		return text -> {
			SignText updated = originalUpdater.apply(text);
			boolean infested = player.hasEffect(ModMobEffects.PRIMORDIAL_INFESTATION);
			List<Component> rawMessages = updated.getMessages(false).stream()
					.map(line -> biomancy$applyPrimordialFont(line, infested))
					.toList();
			List<Component> filteredMessages = updated.getMessages(true).stream()
					.map(line -> biomancy$applyPrimordialFont(line, infested))
					.toList();
			return new SignText(rawMessages, filteredMessages, updated.getColor(), updated.hasGlowingText());
		};
	}

	@Unique
	private static Component biomancy$applyPrimordialFont(Component line, boolean infested) {
		Style originalStyle = line.getStyle();
		if (infested) {
			return line.copy().setStyle(originalStyle.withFont(Fonts.PrimordialRunes.getId()));
		}

		if (originalStyle.getFont().equals(Fonts.PrimordialRunes.getId())) {
			return line.copy().setStyle(originalStyle.withFont(null));
		}

		return line;
	}

}
