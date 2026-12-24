package com.playmonumenta.papermixins.mixin.behavior.bugfix;

import com.destroystokyo.paper.profile.PaperMinecraftSessionService;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Signed profile lookups from the session server: a lookup that returned nothing is not retried for
 * PROFILE_RETRY_DELAY_SECONDS, and concurrent lookups of the same profile share one request.
 * Skull blocks use the GameProfile overload, which calls the superclass directly, so both paths are wrapped.
 */
@Mixin(PaperMinecraftSessionService.class)
public abstract class PaperMinecraftSessionServiceMixin {
	@Unique
	private static final long PROFILE_RETRY_DELAY_SECONDS = 60;

	@Unique
	private final Cache<UUID, Boolean> monumenta$failedLookups = CacheBuilder.newBuilder()
		.expireAfterWrite(PROFILE_RETRY_DELAY_SECONDS, TimeUnit.SECONDS)
		.build();

	@Unique
	private final ConcurrentHashMap<UUID, CompletableFuture<@Nullable ProfileResult>> monumenta$inFlightLookups = new ConcurrentHashMap<>();

	@WrapMethod(method = "fetchProfile(Ljava/util/UUID;Z)Lcom/mojang/authlib/yggdrasil/ProfileResult;")
	private @Nullable ProfileResult fetchProfileById(UUID profileId, boolean requireSecure, Operation<ProfileResult> original) {
		return monumenta$fetch(profileId, requireSecure, () -> original.call(profileId, requireSecure));
	}

	@WrapOperation(
		method = "fetchProfile(Lcom/mojang/authlib/GameProfile;Z)Lcom/mojang/authlib/yggdrasil/ProfileResult;",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/authlib/yggdrasil/YggdrasilMinecraftSessionService;fetchProfile(Ljava/util/UUID;Z)Lcom/mojang/authlib/yggdrasil/ProfileResult;"
		)
	)
	private @Nullable ProfileResult fetchProfileForGameProfile(PaperMinecraftSessionService instance, UUID profileId, boolean requireSecure, Operation<ProfileResult> original, GameProfile profile, boolean requireSecureArg) {
		return monumenta$fetch(profileId, requireSecure, () -> original.call(instance, profileId, requireSecure));
	}

	@Unique
	private @Nullable ProfileResult monumenta$fetch(@Nullable UUID profileId, boolean requireSecure, Supplier<@Nullable ProfileResult> lookup) {
		// Unsigned lookups are cached by authlib itself
		if (!requireSecure || profileId == null) {
			return lookup.get();
		}
		if (monumenta$failedLookups.getIfPresent(profileId) != null) {
			return null;
		}

		CompletableFuture<@Nullable ProfileResult> future = new CompletableFuture<>();
		CompletableFuture<@Nullable ProfileResult> existing = monumenta$inFlightLookups.putIfAbsent(profileId, future);
		if (existing != null) {
			return existing.join();
		}

		try {
			ProfileResult result = lookup.get();
			if (result == null) {
				monumenta$failedLookups.put(profileId, Boolean.TRUE);
			}
			future.complete(result);
			return result;
		} catch (Throwable ex) {
			future.completeExceptionally(ex);
			throw ex;
		} finally {
			monumenta$inFlightLookups.remove(profileId, future);
		}
	}
}
