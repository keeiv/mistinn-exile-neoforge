package life.shizune.mistinn.neoforge;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import life.shizune.mistinn.Mistinn;
import life.shizune.mistinn.client.platform.ClientPlayNetworking;
import life.shizune.mistinn.client.team.PingClient;
import life.shizune.mistinn.net.Synced;
import life.shizune.mistinn.team.PingService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.jspecify.annotations.Nullable;

/**
 * The cross-loader run ({@code -PcrossServer=host:port}): from the title screen this client joins a server of another
 * build that is already running (the Fabric build's, say), with its window hidden and its sound off. Once in, it checks
 * the mod's data on the hunter came across; that a message goes each way (a mark sent to the server comes back); and
 * that the data comes again after dying and coming back, and after going over to the Nether (the hunter must be an
 * operator there). Then it logs "cross: ok" and closes the game, or "cross: FAILED" with the reason, the server's own if
 * it turned the hunter away.
 */
final class Cross {
	/** How long to stay in the world before checking, how long any one step may take, in ticks. */
	private static final int STAY = 100;
	private static final int STEP = 400;
	private static final int PATIENCE = 2400;

	private enum Step {
		JOIN, DATA, PING, DIE, BACK, NETHER, DONE
	}

	private static boolean started;
	private static Step step = Step.JOIN;
	private static int ticks;
	private static int waited;

	private Cross() {
	}

	static void register(final IEventBus game, final String server) {
		game.addListener((ScreenEvent.Opening event) -> {
			if (started || !(event.getNewScreen() instanceof TitleScreen title)) {
				return;
			}
			started = true;
			Minecraft mc = Minecraft.getInstance();
			mc.execute(() -> ConnectScreen.startConnecting(title, mc, ServerAddress.parseString(server), new ServerData("cross", server, ServerData.Type.OTHER),
				false, null));
		});
		game.addListener((ClientTickEvent.Post event) -> tick(Minecraft.getInstance(), server));
	}

	private static void tick(final Minecraft mc, final String server) {
		if (step == Step.DONE) {
			return;
		}
		if (waited++ == 0) {
			quiet(mc);
		}
		if (mc.gui.screen() instanceof life.shizune.mistinn.client.title.ContentWarningScreen) {
			// a new version warns once before the title screen: answered here as a player would, then on to the title
			life.shizune.mistinn.client.title.ContentWarning.answer(life.shizune.mistinn.client.ContentLevel.NORMAL);
			mc.gui.setScreen(new life.shizune.mistinn.client.title.MistinnTitleScreen());
			return;
		}
		if (mc.gui.screen() instanceof DisconnectedScreen screen) {
			finish(mc, "at " + step + ", the server at " + server + " turned the hunter away: " + reason(screen));
			return;
		}
		if (step == Step.JOIN && (mc.level == null || mc.player == null)) {
			if (waited > PATIENCE) {
				finish(mc, "never got into the world at " + server + ", last on "
					+ (mc.gui.screen() == null ? "no screen" : mc.gui.screen().getClass().getName()));
			}
			return;
		}
		ticks++;
		if (ticks > STEP * 2) {
			finish(mc, "stuck at " + step);
			return;
		}
		switch (step) {
			case JOIN -> {
				if (ticks >= STAY) {
					next(Step.DATA);
				}
			}
			case DATA -> {
				if (data(mc, "on joining")) {
					ClientPlayNetworking.send(new PingService.PingPayload(mc.player.getEyePosition().add(mc.player.getLookAngle().scale(4.0)), -1));
					next(Step.PING);
				}
			}
			case PING -> {
				if (!PingClient.pings().isEmpty()) {
					Mistinn.LOGGER.info("[mistinn neoforge] cross: a mark sent to the server came back from it");
					mc.player.connection.sendCommand("kill @s");
					next(Step.DIE);
				} else if (ticks > STEP) {
					finish(mc, "a mark sent to the server never came back");
				}
			}
			case DIE -> {
				if (mc.player != null && mc.player.isDeadOrDying() && ticks > 40) {
					mc.player.respawn();
					next(Step.BACK);
				} else if (ticks > STEP) {
					finish(mc, "the hunter never died");
				}
			}
			case BACK -> {
				if (mc.player != null && mc.player.isAlive() && ticks > 40 && data(mc, "after coming back")) {
					mc.player.connection.sendCommand("execute in minecraft:the_nether run tp @s 0 120 0");
					next(Step.NETHER);
				}
			}
			case NETHER -> {
				if (mc.level != null && mc.level.dimension() == Level.NETHER && ticks > 40 && data(mc, "in the Nether")) {
					finish(mc, null);
				}
			}
			default -> {
			}
		}
	}

	/** Whether the mod's data on the hunter has come; a failure once a step has waited long enough. */
	private static boolean data(final Minecraft mc, final String when) {
		List<String> carried = new ArrayList<>();
		if (mc.player != null) {
			for (Synced.Kind<?> kind : Synced.kinds()) {
				if (mc.player.getAttached(kind.type()) != null) {
					carried.add(kind.type().identifier().getPath());
				}
			}
		}
		if (!carried.isEmpty()) {
			Mistinn.LOGGER.info("[mistinn neoforge] cross: the hunter's data came across {}: {}", when, String.join(", ", carried));
			return true;
		}
		if (ticks > STEP) {
			finish(mc, "none of the mod's data on the hunter came across " + when);
		}
		return false;
	}

	/** A run nobody watches: no window in the way, no sound, and no pausing because nobody is looking. */
	static void quiet(final Minecraft mc) {
		try {
			// LWJGL is there when the game runs, though not when this is built
			Class.forName("org.lwjgl.sdl.SDLVideo", true, com.mojang.blaze3d.platform.Window.class.getClassLoader()).getMethod("SDL_HideWindow", long.class)
				.invoke(null, mc.getWindow().handle());
		} catch (ReflectiveOperationException | LinkageError e) {
			Mistinn.LOGGER.info("[mistinn neoforge] cross: the window could not be hidden ({})", e.toString());
		}
		mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);
		mc.options.pauseOnLostFocus = false;
	}

	private static void next(final Step now) {
		step = now;
		ticks = 0;
	}

	private static void finish(final Minecraft mc, final @Nullable String failed) {
		step = Step.DONE;
		if (failed == null) {
			Mistinn.LOGGER.info("[mistinn neoforge] cross: ok, joined a server of another build, sent and got messages, died and came back, and went to the Nether");
		} else {
			Mistinn.LOGGER.error("[mistinn neoforge] cross: FAILED: {}", failed);
		}
		mc.stop();
	}

	static String reason(final DisconnectedScreen screen) {
		try {
			Field field = DisconnectedScreen.class.getDeclaredField("details");
			field.setAccessible(true);
			return ((DisconnectionDetails) field.get(screen)).reason().getString();
		} catch (ReflectiveOperationException e) {
			return screen.getNarrationMessage().getString();
		}
	}
}
