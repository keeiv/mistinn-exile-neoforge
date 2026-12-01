package life.shizune.mistinn.platform;

import net.minecraft.server.MinecraftServer;

/** The server started, stopping and stopped. */
public final class ServerLifecycleEvents {
	/** Once the server has started. */
	public static final Event<ServerStarted> SERVER_STARTED = new Event<>();
	/** As the server begins to stop. */
	public static final Event<ServerStopping> SERVER_STOPPING = new Event<>();
	/** Once the server has stopped. */
	public static final Event<ServerStopped> SERVER_STOPPED = new Event<>();

	private ServerLifecycleEvents() {
	}

	/** A listener: server started. */
	@FunctionalInterface
	public interface ServerStarted {
		void onServerStarted(MinecraftServer server);
	}

	/** A listener: server stopping. */
	@FunctionalInterface
	public interface ServerStopping {
		void onServerStopping(MinecraftServer server);
	}

	/** A listener: server stopped. */
	@FunctionalInterface
	public interface ServerStopped {
		void onServerStopped(MinecraftServer server);
	}
}
