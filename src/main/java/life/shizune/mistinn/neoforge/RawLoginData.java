package life.shizune.mistinn.neoforge;

import io.netty.buffer.Unpooled;
import life.shizune.mistinn.platform.PacketSender;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;
import net.minecraft.network.protocol.login.custom.CustomQueryPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;

/**
 * A question put to a client while it logs in, and its answer, as plain bytes on a channel. The game reads such data
 * only for the channels it knows and drops the rest; these keep the mod's (see the login mixins).
 */
public final class RawLoginData {
	/** The mod's questions are numbered from here, so their answers can be told from anyone else's. */
	public static final int FIRST_ID = 0x4D49;
	/** How many numbers the mod's questions may take. */
	public static final int IDS = 1024;

	private RawLoginData() {
	}

	/** Whether a question's number is one of the mod's. */
	public static boolean ours(final int transactionId) {
		return transactionId >= FIRST_ID && transactionId < FIRST_ID + IDS;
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

	/** The way back to a client logging in: it can be turned away, not sent play messages. */
	public static PacketSender sender(final ServerLoginPacketListenerImpl login) {
		return new PacketSender() {
			@Override
			public void sendPacket(final CustomPacketPayload payload) {
				throw new UnsupportedOperationException("a client logging in can be asked, not sent play messages");
			}

			@Override
			public void disconnect(final Component reason) {
				login.disconnect(reason);
			}
		};
	}

	/** Bytes as a buffer to read. */
	public static FriendlyByteBuf buffer(final byte[] data) {
		return new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
	}
}
