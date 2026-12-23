package com.playmonumenta.papermixins.mixin.behavior.bugfix;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Plugin message payloads were copied into pooled buffers that were never released. Copy them into heap buffers, which the
 * garbage collector frees.
 */
@Mixin(ServerboundCustomPayloadPacket.class)
public class ServerboundCustomPayloadPacketMixin {
	@Redirect(
		method = "readUnknownPayload",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/network/FriendlyByteBuf;readBytes(I)Lio/netty/buffer/ByteBuf;"
		)
	)
	private static ByteBuf readPayloadToHeap(FriendlyByteBuf buf, int length) {
		byte[] data = new byte[length];
		buf.readBytes(data);
		return Unpooled.wrappedBuffer(data);
	}
}
