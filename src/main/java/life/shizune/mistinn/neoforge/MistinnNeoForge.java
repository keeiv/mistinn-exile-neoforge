package life.shizune.mistinn.neoforge;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import life.shizune.mistinn.Mistinn;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.GameData;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * The mod on NeoForge. The mod itself is the same as on Fabric: it sets itself up in {@link Mistinn#onInitialize()}
 * (and its client in {@code MistinnClient}), registering what it registers as its classes load and handing its
 * listeners to the platform layer. NeoForge only lets registries be written while it fires its register events, and
 * the game's and NeoForge's own entries (attributes a creature is made with, say) are only there once each has been
 * fired; every registry stays open until the last. So the whole setting up is done at the last of them, with every
 * class that registers as it loads loaded there too.
 * The bridges then hand NeoForge's events on to the platform's listeners.
 */
@Mod(Mistinn.MOD_ID)
public final class MistinnNeoForge {
	/** Whether the mod has set itself up, for the bridges to tell a hand-over that came too early. */
	private static volatile boolean setUp;
	private boolean set;

	public MistinnNeoForge(final IEventBus modBus, final Dist dist) {
		modBus.addListener(EventPriority.LOWEST, RegisterEvent.class, event -> {
			if (event.getRegistryKey().identifier().equals(last())) {
				this.setUp(dist);
			}
		});
		CommonBridge.register(modBus, NeoForge.EVENT_BUS);
		if (dist.isClient()) {
			ClientBridge.register(modBus, NeoForge.EVENT_BUS);
		}
	}

	private void setUp(final Dist dist) {
		if (this.set) {
			return;
		}
		this.set = true;
		// the mod's own order first; then whatever it would only have loaded later
		JsonObject preload = preload();
		// this build is the silver bell's edition, and speaks NeoForge's dialect beneath the mod's protocol
		life.shizune.mistinn.edition.Edition.declare(life.shizune.mistinn.edition.Edition.SILVER);
		life.shizune.mistinn.net.Mnp.declareDialect("neoforge");
		new Mistinn().onInitialize();
		load(preload.getAsJsonArray("common"));
		if (dist.isClient()) {
			ClientBridge.initialize();
			load(preload.getAsJsonArray("client"));
		}
		setUp = true;
	}

	/** Whether the mod has set itself up yet. */
	static boolean isSet() {
		return setUp;
	}

	/** The registry NeoForge fires its register event for last. */
	private static Identifier last() {
		Identifier last = null;
		for (Identifier registry : GameData.getRegistrationOrder()) {
			last = registry;
		}
		return last;
	}

	/** The classes that register something as they load, as the sync from the Fabric side listed them. */
	private static JsonObject preload() {
		try (InputStream in = MistinnNeoForge.class.getResourceAsStream("/mistinn-neoforge/preload.json")) {
			if (in == null) {
				throw new IllegalStateException("mistinn-neoforge/preload.json is missing: run scripts/sync_from_fabric.py");
			}
			return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (IOException e) {
			throw new IllegalStateException("mistinn-neoforge/preload.json could not be read", e);
		}
	}

	private static void load(final JsonArray names) {
		for (int i = 0; i < names.size(); i++) {
			String name = names.get(i).getAsString();
			try {
				Class.forName(name, true, MistinnNeoForge.class.getClassLoader());
			} catch (ClassNotFoundException e) {
				throw new IllegalStateException(name + " is listed to load early and is not there: run scripts/sync_from_fabric.py", e);
			}
		}
	}
}
