package life.shizune.mistinn.neoforge;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;
import net.minecraft.network.protocol.login.custom.CustomQueryPayload;
import net.minecraft.resources.Identifier;

/**
 * A question put to a client while it logs in, and its answer, as plain bytes on a channel. The game reads such data
 * only for the channels it knows and drops the rest; these keep the mod's (see the login mixins).
 */
public final class RawLoginData {
	private RawLoginData() {
	}

	/** A question on a channel. */
	public record Query(Identifier id, byte[] data) implements CustomQueryPayload {
		@Override
		public void write(final FriendlyByteBuf buf) {
			buf.writeBytes(this.data);
		}
	}

	/** An answer. */
	public record Answer(byte[] data) implements CustomQueryAnswerPayload {
		@Override
		public void write(final FriendlyByteBuf buf) {
			buf.writeBytes(this.data);
		}
	}

	/** What is left of a buffer, as bytes. */
	public static byte[] rest(final FriendlyByteBuf buf) {
		byte[] bytes = new byte[buf.readableBytes()];
		buf.readBytes(bytes);
		return bytes;
	}

	/** Bytes as a buffer to read. */
	public static FriendlyByteBuf buffer(final byte[] data) {
		return new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
	}
}
