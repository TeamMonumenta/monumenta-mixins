package com.playmonumenta.papermixins.mixin.behavior.bugfix.fawe;

import com.playmonumenta.papermixins.util.ChunkSectionSnapshot;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundChunksBiomesPacket;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientboundChunksBiomesPacket.ChunkBiomeData.class)
public class ChunkBiomeDataMixin {
	@Shadow
	@Final
	@Mutable
	private byte[] buffer;

	@Redirect(
		method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunk;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/ClientboundChunksBiomesPacket$ChunkBiomeData;calculateChunkSize(Lnet/minecraft/world/level/chunk/LevelChunk;)I"
		)
	)
	private static int skipSizePass(LevelChunk chunk) {
		return 0;
	}

	@Redirect(
		method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunk;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/ClientboundChunksBiomesPacket$ChunkBiomeData;extractChunkData(Lnet/minecraft/network/FriendlyByteBuf;Lnet/minecraft/world/level/chunk/LevelChunk;)V"
		)
	)
	private void extractFromSnapshot(FriendlyByteBuf emptyBuf, LevelChunk chunk) {
		List<PalettedContainerRO<Holder<Biome>>> biomes = ChunkSectionSnapshot.of(chunk).stream()
			.map(ChunkSectionSnapshot::biomes)
			.toList();
		int size = biomes.stream().mapToInt(PalettedContainerRO::getSerializedSize).sum();
		buffer = ChunkSectionSnapshot.writeExact(size, buf -> {
			for (int i = 0; i < biomes.size(); i++) {
				biomes.get(i).write(buf, null, i);
			}
		});
	}
}
