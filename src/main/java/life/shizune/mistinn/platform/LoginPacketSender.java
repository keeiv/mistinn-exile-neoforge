package life.shizune.mistinn.platform;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

/** Where a question can be sent to a client still logging in: a channel and its bytes. */
@FunctionalInterface
public interface LoginPacketSender {
	/** Asks the client, on a channel. */
	void sendPacket(Identifier channel, FriendlyByteBuf buf);
}
