package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;

/** A chunk the client has been sent. */
public final class ClientChunkEvents {
	/** A chunk is loaded on the client. */
	public static final Event<Load> CHUNK_LOAD = new Event<>();

	private ClientChunkEvents() {
	}

	/** A listener: load. */
	@FunctionalInterface
	public interface Load {
		void onChunkLoad(ClientLevel level, LevelChunk chunk);
	}
}
