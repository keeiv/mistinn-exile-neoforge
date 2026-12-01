package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;
import life.shizune.mistinn.platform.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

/** The client's connection ready for play, and gone. */
public final class ClientPlayConnectionEvents {
	/** The connection is ready for play. */
	public static final Event<Join> JOIN = new Event<>();
	/** The connection has gone. */
	public static final Event<Disconnect> DISCONNECT = new Event<>();

	private ClientPlayConnectionEvents() {
	}

	/** A listener: join. */
	@FunctionalInterface
	public interface Join {
		void onPlayReady(ClientPacketListener handler, PacketSender sender, Minecraft client);
	}

	/** A listener: disconnect. */
	@FunctionalInterface
	public interface Disconnect {
		void onPlayDisconnect(ClientPacketListener handler, Minecraft client);
	}
}
