package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;

/** The level's drawing being prepared. */
public final class LevelExtractionEvents {
	/** Once the game has prepared its own, to add the mod's. */
	public static final Event<EndExtraction> END_EXTRACTION = new Event<>();

	private LevelExtractionEvents() {
	}

	/** A listener: end extraction. */
	@FunctionalInterface
	public interface EndExtraction {
		void endExtraction(LevelExtractionContext context);
	}
}
