package life.shizune.mistinn.platform;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

/** A chunk of a server level loaded, and whether it was made just now. */
public final class ServerChunkEvents {
	/** A chunk is loaded. */
	public static final Event<Load> CHUNK_LOAD = new Event<>();

	private ServerChunkEvents() {
	}

	/** A listener: load. */
	@FunctionalInterface
	public interface Load {
		void onChunkLoad(ServerLevel level, LevelChunk chunk, boolean generated);
	}
}
