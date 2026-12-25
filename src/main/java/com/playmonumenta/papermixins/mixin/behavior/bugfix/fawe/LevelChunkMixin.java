package com.playmonumenta.papermixins.mixin.behavior.bugfix.fawe;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
	@Shadow
	@Final
	@Mutable
	private Map<BlockPos, ?> tickersInLevel;

	@Inject(
		method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/chunk/UpgradeData;Lnet/minecraft/world/ticks/LevelChunkTicks;Lnet/minecraft/world/ticks/LevelChunkTicks;J[Lnet/minecraft/world/level/chunk/LevelChunkSection;Lnet/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor;Lnet/minecraft/world/level/levelgen/blending/BlendingData;)V",
		at = @At("RETURN")
	)
	private void makeTickersConcurrent(CallbackInfo ci) {
		tickersInLevel = new ConcurrentHashMap<>();
	}

	@Unique
	private static void monumenta$runOnMainThread(Runnable task) {
		MinecraftServer server = MinecraftServer.getServer();
		if (server.isSameThread()) {
			task.run();
		} else {
			server.execute(task);
		}
	}

	@WrapMethod(method = "removeGameEventListener")
	private void removeGameEventListenerOnMainThread(BlockEntity blockEntity, ServerLevel world, Operation<Void> original) {
		monumenta$runOnMainThread(() -> original.call(blockEntity, world));
	}

	@WrapMethod(method = "addGameEventListener")
	private void addGameEventListenerOnMainThread(BlockEntity blockEntity, ServerLevel world, Operation<Void> original) {
		monumenta$runOnMainThread(() -> {
			if (!blockEntity.isRemoved()) {
				original.call(blockEntity, world);
			}
		});
	}

	@WrapMethod(method = "updateBlockEntityTicker")
	private void updateBlockEntityTickerOnMainThread(BlockEntity blockEntity, Operation<Void> original) {
		monumenta$runOnMainThread(() -> {
			if (!blockEntity.isRemoved()) {
				original.call(blockEntity);
			}
		});
	}
}
