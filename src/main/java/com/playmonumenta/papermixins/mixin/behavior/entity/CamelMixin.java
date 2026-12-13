package com.playmonumenta.papermixins.mixin.behavior.entity;

import net.minecraft.world.entity.animal.camel.Camel;
import org.bukkit.craftbukkit.v1_20_R3.event.CraftEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camel.class)
public class CamelMixin {
	@Inject(method = "handleStartJump(I)V", at = @At("HEAD"), cancellable = true)
	public void callHorseJumpEvent(int height, CallbackInfo ci) {
		float power;
		if (height >= 90) {
			power = 1.0F;
		} else {
			power = 0.4F + 0.4F * (float) height / 90.0F;
		}
		CraftEventFactory.callHorseJumpEvent((Camel) (Object) this, power);
	}
}
