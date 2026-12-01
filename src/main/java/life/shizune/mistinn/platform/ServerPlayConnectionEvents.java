package life.shizune.mistinn.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

/** A player's connection ready for play, and gone. */
public final class ServerPlayConnectionEvents {
	/** A connection is ready for play. */
	public static final Event<Join> JOIN = new Event<>();
	/** A connection has gone. */
	public static final Event<Disconnect> DISCONNECT = new Event<>();

	private ServerPlayConnectionEvents() {
	}

	/** A listener: join. */
	@FunctionalInterface
	public interface Join {
		void onPlayReady(ServerGamePacketListenerImpl handler, PacketSender sender, MinecraftServer server);
	}

	/** A listener: disconnect. */
	@FunctionalInterface
	public interface Disconnect {
		void onPlayDisconnect(ServerGamePacketListenerImpl handler, MinecraftServer server);
	}
}
