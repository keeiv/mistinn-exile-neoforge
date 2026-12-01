package life.shizune.mistinn.platform;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** The players who can see a thing: whose clients the server keeps told of it. */
public final class PlayerLookup {
	private PlayerLookup() {
	}

	/** Every player whose client is told of this thing, the thing itself (if a player) left out. */
	public static Collection<ServerPlayer> tracking(final Entity entity) {
		if (!(entity.level() instanceof ServerLevel level)) {
			return List.of();
		}
		List<ServerPlayer> watching = new ArrayList<>();
		for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false)) {
			if (player != entity && entity.broadcastToPlayer(player)) {
				watching.add(player);
			}
		}
		return watching;
	}
}
