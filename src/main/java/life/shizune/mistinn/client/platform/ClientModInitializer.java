package life.shizune.mistinn.client.platform;

/** The mod's start on the client: what it draws and listens for there. */
@FunctionalInterface
public interface ClientModInitializer {
	/** Sets the mod's client up. */
	void onInitializeClient();
}
