package com.playmonumenta.papermixins.mixin.behavior.bugfix.fawe;

import com.destroystokyo.paper.antixray.ChunkPacketInfo;
import com.playmonumenta.papermixins.util.ChunkSectionSnapshot;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientboundLevelChunkPacketData.class)
public class ClientboundLevelChunkPacketDataMixin {
	@Shadow
	@Final
	@Mutable
	private byte[] buffer;

	@Redirect(
		method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunk;Lcom/destroystokyo/paper/antixray/ChunkPacketInfo;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/ClientboundLevelChunkPacketData;calculateChunkSize(Lnet/minecraft/world/level/chunk/LevelChunk;)I"
		)
	)
	private int skipSizePass(LevelChunk chunk) {
		return 0;
	}

	@Redirect(
		method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunk;Lcom/destroystokyo/paper/antixray/ChunkPacketInfo;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/protocol/game/ClientboundLevelChunkPacketData;extractChunkData(Lnet/minecraft/network/FriendlyByteBuf;Lnet/minecraft/world/level/chunk/LevelChunk;Lcom/destroystokyo/paper/antixray/ChunkPacketInfo;)V"
		)
	)
	private void extractFromSnapshot(
		FriendlyByteBuf emptyBuf, LevelChunk chunk, @Nullable ChunkPacketInfo<BlockState> chunkPacketInfo
	) {
		List<ChunkSectionSnapshot> sections = ChunkSectionSnapshot.of(chunk);
		int size = sections.stream().mapToInt(ChunkSectionSnapshot::serializedSize).sum();
		buffer = ChunkSectionSnapshot.writeExact(size, buf -> {
			for (int i = 0; i < sections.size(); i++) {
				sections.get(i).write(buf, chunkPacketInfo, i);
			}
		});
		if (chunkPacketInfo != null) {
			chunkPacketInfo.setBuffer(buffer);
		}
	}
}
