package life.shizune.mistinn.platform;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/** A thing coming into or leaving a server level, whether new or loaded with its ground. */
public final class ServerEntityEvents {
	/** A thing comes into a level. */
	public static final Event<Load> ENTITY_LOAD = new Event<>();
	/** A thing leaves a level. */
	public static final Event<Unload> ENTITY_UNLOAD = new Event<>();

	private ServerEntityEvents() {
	}

	/** A listener: load. */
	@FunctionalInterface
	public interface Load {
		void onLoad(Entity entity, ServerLevel level);
	}

	/** A listener: unload. */
	@FunctionalInterface
	public interface Unload {
		void onUnload(Entity entity, ServerLevel level);
	}
}
