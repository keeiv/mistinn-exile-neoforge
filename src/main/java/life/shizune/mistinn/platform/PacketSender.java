package life.shizune.mistinn.platform;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Where a message can be sent back to: the other end of one connection. */
public interface PacketSender {
	/** Sends a message to the other end. */
	void sendPacket(CustomPacketPayload payload);

	/** Closes the connection, telling the other end why. */
	void disconnect(Component reason);
}
