package life.shizune.mistinn.platform;

/** The mod's start on both sides: what it registers and listens for. */
@FunctionalInterface
public interface ModInitializer {
	/** Sets the mod up. */
	void onInitialize();
}
