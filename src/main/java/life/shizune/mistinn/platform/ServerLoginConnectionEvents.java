package life.shizune.mistinn.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;

/** A client logging in, when the server may put its questions to it before letting it in. */
public final class ServerLoginConnectionEvents {
	/** The questions may be asked now. */
	public static final Event<QueryStart> QUERY_START = new Event<>();

	private ServerLoginConnectionEvents() {
	}

	/** A listener: the questions may be asked. */
	@FunctionalInterface
	public interface QueryStart {
		void onLoginStart(ServerLoginPacketListenerImpl handler, MinecraftServer server, LoginPacketSender sender, ServerLoginNetworking.LoginSynchronizer synchronizer);
	}
}
