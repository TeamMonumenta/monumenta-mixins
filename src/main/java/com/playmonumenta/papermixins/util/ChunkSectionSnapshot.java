package com.playmonumenta.papermixins.util;

import com.destroystokyo.paper.antixray.ChunkPacketInfo;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.jetbrains.annotations.Nullable;

public record ChunkSectionSnapshot(
	short nonEmptyBlockCount,
	PalettedContainer<BlockState> states,
	PalettedContainerRO<Holder<Biome>> biomes
) {
	public static List<ChunkSectionSnapshot> of(LevelChunk chunk) {
		return Arrays.stream(chunk.getSections())
			.map(section -> new ChunkSectionSnapshot(section.nonEmptyBlockCount, section.states, section.getBiomes()))
			.toList();
	}

	public int serializedSize() {
		return 2 + states.getSerializedSize() + biomes.getSerializedSize();
	}

	public void write(FriendlyByteBuf buf, @Nullable ChunkPacketInfo<BlockState> chunkPacketInfo, int sectionIndex) {
		buf.writeShort(nonEmptyBlockCount);
		states.write(buf, chunkPacketInfo, sectionIndex);
		biomes.write(buf, null, sectionIndex);
	}

	public static byte[] writeExact(int size, Consumer<FriendlyByteBuf> writer) {
		byte[] out = new byte[size];
		ByteBuf buf = Unpooled.wrappedBuffer(out);
		buf.writerIndex(0);
		writer.accept(new FriendlyByteBuf(buf));
		return out;
	}
}
