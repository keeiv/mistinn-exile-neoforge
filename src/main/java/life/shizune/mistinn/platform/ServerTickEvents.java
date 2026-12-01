package life.shizune.mistinn.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/** The server's tick, before and after, and each level's after. */
public final class ServerTickEvents {
	/** Before the server's tick. */
	public static final Event<StartTick> START_SERVER_TICK = new Event<>();
	/** After the server's tick. */
	public static final Event<EndTick> END_SERVER_TICK = new Event<>();
	/** After one level's tick. */
	public static final Event<EndLevelTick> END_LEVEL_TICK = new Event<>();

	private ServerTickEvents() {
	}

	/** A listener: start tick. */
	@FunctionalInterface
	public interface StartTick {
		void onStartTick(MinecraftServer server);
	}

	/** A listener: end tick. */
	@FunctionalInterface
	public interface EndTick {
		void onEndTick(MinecraftServer server);
	}

	/** A listener: end level tick. */
	@FunctionalInterface
	public interface EndLevelTick {
		void onEndTick(ServerLevel level);
	}
}
