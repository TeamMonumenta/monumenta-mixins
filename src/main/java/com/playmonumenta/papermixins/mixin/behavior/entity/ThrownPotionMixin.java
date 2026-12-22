package com.playmonumenta.papermixins.mixin.behavior.entity;

import net.minecraft.world.entity.projectile.ThrownPotion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ThrownPotion.class)
public class ThrownPotionMixin {
    @Redirect(method = "applySplash", at = @At(value = "INVOKE", target = "Ljava/lang/Math;sqrt(D)D"))
    public double alwaysGiveFullPotionDuration(double a) {
        // real code: entityliving == entity ? 1 : 1 - Math.sqrt(d0) / 4.0;
        return 0;
    }
}
