package life.shizune.mistinn.platform;

import net.minecraft.server.level.ServerPlayer;

/** A player joining the server, leaving it, and coming back after death or the End. */
public final class ServerPlayerEvents {
	/** A player has joined, in the world. */
	public static final Event<Join> JOIN = new Event<>();
	/** A player is leaving. */
	public static final Event<Leave> LEAVE = new Event<>();
	/** A player has come back as a new body: the old one, the new, and whether the old was alive. */
	public static final Event<AfterRespawn> AFTER_RESPAWN = new Event<>();

	private ServerPlayerEvents() {
	}

	/** A listener: join. */
	@FunctionalInterface
	public interface Join {
		void onJoin(ServerPlayer player);
	}

	/** A listener: leave. */
	@FunctionalInterface
	public interface Leave {
		void onLeave(ServerPlayer player);
	}

	/** A listener: after respawn. */
	@FunctionalInterface
	public interface AfterRespawn {
		void afterRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive);
	}
}
