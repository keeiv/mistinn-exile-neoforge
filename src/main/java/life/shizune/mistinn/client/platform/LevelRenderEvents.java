package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;

/** The level being drawn. */
public final class LevelRenderEvents {
	/** While the drawing is collected, to hand the mod's own in. */
	public static final Event<CollectSubmits> COLLECT_SUBMITS = new Event<>();

	private LevelRenderEvents() {
	}

	/** A listener: collect submits. */
	@FunctionalInterface
	public interface CollectSubmits {
		void collectSubmits(LevelRenderContext context);
	}
}
