package com.playmonumenta.papermixins.mixin.behavior.bugfix;

import com.playmonumenta.papermixins.ConfigManager;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * @author U5B
 * Remove minecraft's buggy and stupid symlink validation
 */
@Mixin(DirectoryValidator.class)
public class DirectoryValidatorMixin {
	@Inject(method = "validateSymlink(Ljava/nio/file/Path;Ljava/util/List;)V", at = @At("HEAD"), cancellable = true)
	private void removeSymlinkValidation(Path path, List<ForbiddenSymlinkInfo> results, CallbackInfo ci) {
		if (ConfigManager.getConfig().disableSymlinkValidation) {
			ci.cancel();
		}
	}

	@Inject(method = "validateDirectory(Ljava/nio/file/Path;Z)Ljava/util/List;", at = @At("HEAD"), cancellable = true)
	private void removeValidateDirectory(Path path, boolean resolveSymlink, CallbackInfoReturnable<List<ForbiddenSymlinkInfo>> ci) {
		if (ConfigManager.getConfig().disableSymlinkValidation) {
			ci.setReturnValue(new ArrayList<>());
		}
	}

	// usb: prevent unnecessary disk usage by walking entire datapack folder
	@Inject(method = "validateKnownDirectory(Ljava/nio/file/Path;Ljava/util/List;)V", at = @At("HEAD"), cancellable = true)
	private void validateKnownDirectory(Path path, List<ForbiddenSymlinkInfo> list, CallbackInfo ci) {
		if (ConfigManager.getConfig().disableSymlinkValidation) {
			ci.cancel();
		}
	}
}
