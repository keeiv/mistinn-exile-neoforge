package life.shizune.mistinn.platform;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** A player gone from one level to another. */
public final class ServerEntityLevelChangeEvents {
	/** After a player changed level. */
	public static final Event<AfterPlayerChange> AFTER_PLAYER_CHANGE_LEVEL = new Event<>();

	private ServerEntityLevelChangeEvents() {
	}

	/** A listener: after player change. */
	@FunctionalInterface
	public interface AfterPlayerChange {
		void afterChangeLevel(ServerPlayer player, ServerLevel origin, ServerLevel destination);
	}
}
