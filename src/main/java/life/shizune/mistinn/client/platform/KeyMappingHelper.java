package life.shizune.mistinn.client.platform;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;

/** The mod's keys. Only noted here; NeoForge puts them in the controls when it asks ({@code RegisterKeyMappingsEvent}). */
public final class KeyMappingHelper {
	private static final List<KeyMapping> KEYS = new ArrayList<>();

	private KeyMappingHelper() {
	}

	/** A key, given back to be read. */
	public static synchronized KeyMapping registerKeyMapping(final KeyMapping key) {
		KEYS.add(key);
		return key;
	}

	/** Every key noted. */
	public static synchronized List<KeyMapping> keys() {
		return List.copyOf(KEYS);
	}
}
