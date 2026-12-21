package com.playmonumenta.papermixins.mixin.misc.debug;

import io.netty.util.ResourceLeakDetector;
import net.minecraft.SharedConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Keep the Netty leak detection level given by -Dio.netty.leakDetection.level instead of disabling it.
 */
@Mixin(SharedConstants.class)
public class SharedConstantsMixin {
	@Redirect(
		method = "<clinit>",
		at = @At(
			value = "INVOKE",
			target = "Lio/netty/util/ResourceLeakDetector;setLevel(Lio/netty/util/ResourceLeakDetector$Level;)V"
		)
	)
	private static void keepConfiguredLeakDetection(ResourceLeakDetector.Level level) {
		if (System.getProperty("io.netty.leakDetection.level") == null) {
			ResourceLeakDetector.setLevel(level);
		}
	}
}
