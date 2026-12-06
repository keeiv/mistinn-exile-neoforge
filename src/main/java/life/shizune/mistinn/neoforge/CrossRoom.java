package life.shizune.mistinn.neoforge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import life.shizune.mistinn.Mistinn;
import life.shizune.mistinn.client.multiplayer.Invites;
import life.shizune.mistinn.client.multiplayer.RoomHosting;
import life.shizune.mistinn.client.platform.ClientPlayNetworking;
import life.shizune.mistinn.client.team.PingClient;
import life.shizune.mistinn.net.Mnp;
import life.shizune.mistinn.net.Synced;
import life.shizune.mistinn.room.Invite;
import life.shizune.mistinn.story.WorldMode;
import life.shizune.mistinn.team.PingService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * The cross-loader room run, the way friends play: one build opens its world as a room and hands out the invite, the
 * other comes in with it. This build takes one side, hidden and silent; the other side is another build's run (the
 * Fabric build's, say) on the same computer.
 *
 * <p>With {@code -PcrossHost=<file>} it hosts: a new world from the title screen, opened as a room on a fixed port, the
 * invite written to the file; then it waits for a guest to come in, stay and leave by themselves. With
 * {@code -PcrossInvite=<file>} it is the guest: it waits for the file, comes in with the invite in it, checks the
 * mod's data came across and that a mark sent to the host comes back, and closes. It logs "room: ok" or
 * "room: FAILED" with the reason, the other side's own if it turned the hunter away.
 */
final class CrossRoom {
	/** The port the room listens on. */
	private static final int PORT = 25572;
	/** How long the whole run may take, how long a guest must stay, and how long any one answer may take, in ticks. */
	private static final int PATIENCE = 9600;
	private static final int STAY = 100;
	private static final int STEP = 400;

	private enum Step {
		TITLE, WORLD, GUEST, STAYED, JOIN, DATA, PING, DONE
	}

	private static Step step = Step.TITLE;
	private static int ticks;
	private static int waited;

	private CrossRoom() {
	}

	static void register(final IEventBus game, final @Nullable String hostFile, final @Nullable String inviteFile) {
		game.addListener((ClientTickEvent.Post event) -> tick(Minecraft.getInstance(), hostFile, inviteFile));
	}

	private static void tick(final Minecraft mc, final @Nullable String hostFile, final @Nullable String inviteFile) {
		if (step == Step.DONE) {
			return;
		}
		if (waited++ == 0) {
			Cross.quiet(mc);
		}
		if (waited > PATIENCE) {
			finish(mc, "took too long, at " + step + " on " + (mc.gui.screen() == null ? "no screen" : mc.gui.screen().getClass().getName()));
			return;
		}
		if (mc.gui.screen() instanceof life.shizune.mistinn.client.title.ContentWarningScreen) {
			// a new version warns once before the title screen: answered here as a player would, then on to the title
			life.shizune.mistinn.client.title.ContentWarning.answer(life.shizune.mistinn.client.ContentLevel.NORMAL);
			mc.gui.setScreen(new life.shizune.mistinn.client.title.MistinnTitleScreen());
			return;
		}
		if (mc.gui.screen() instanceof DisconnectedScreen screen) {
			finish(mc, "at " + step + ", turned away: " + Cross.reason(screen));
			return;
		}
		ticks++;
		IntegratedServer server = mc.getSingleplayerServer();
		switch (step) {
			case TITLE -> {
				if (mc.gui.screen() instanceof TitleScreen title) {
					if (hostFile != null) {
						WorldMode.choose(WorldMode.FREE);
						mc.createWorldOpenFlows().createFreshLevel("room-" + System.currentTimeMillis(),
							new LevelSettings("Room", GameType.SURVIVAL, LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT),
							WorldOptions.defaultWithRandomSeed(), WorldPresets::createNormalWorldDimensions, title);
						next(Step.WORLD);
					} else if (inviteFile != null && Files.exists(Path.of(inviteFile))) {
						join(mc, title, Path.of(inviteFile));
					}
				}
			}
			case WORLD -> {
				if (server != null && mc.level != null && mc.player != null && ticks > STAY) {
					open(mc, server, Path.of(hostFile));
				}
			}
			case GUEST -> {
				if (server != null && server.getPlayerCount() >= 2) {
					Mistinn.LOGGER.info("[mistinn neoforge] room: a guest came in: {}", guestOf(server));
					next(Step.STAYED);
				}
			}
			case STAYED -> {
				if (server != null && server.getPlayerCount() < 2) {
					finish(mc, ticks < STAY ? "the guest was gone again after " + ticks + " ticks" : null);
				}
			}
			case JOIN -> {
				if (mc.level != null && mc.player != null) {
					Mistinn.LOGGER.info("[mistinn neoforge] room: came into the room with its invite");
					next(Step.DATA);
				}
			}
			case DATA -> {
				if (ticks >= STAY && mc.player != null) {
					List<String> carried = new ArrayList<>();
					for (Synced.Kind<?> kind : Synced.kinds()) {
						if (mc.player.getAttached(kind.type()) != null) {
							carried.add(kind.type().identifier().getPath());
						}
					}
					if (!carried.isEmpty()) {
						Mistinn.LOGGER.info("[mistinn neoforge] room: still there, and the hunter's data came across: {}", String.join(", ", carried));
						ClientPlayNetworking.send(new PingService.PingPayload(mc.player.getEyePosition().add(mc.player.getLookAngle().scale(4.0)), -1));
						next(Step.PING);
					} else if (ticks > STAY + STEP) {
						finish(mc, "none of the mod's data on the hunter came across");
					}
				}
			}
			case PING -> {
				if (!PingClient.pings().isEmpty()) {
					Mistinn.LOGGER.info("[mistinn neoforge] room: a mark sent to the host came back from it");
					finish(mc, null);
				} else if (ticks > STEP) {
					finish(mc, "a mark sent to the host never came back");
				}
			}
			default -> {
			}
		}
	}

	private static void join(final Minecraft mc, final TitleScreen title, final Path file) {
		Invite invite;
		try {
			invite = Invite.parse(Files.readString(file, StandardCharsets.UTF_8).strip());
		} catch (IOException e) {
			finish(mc, "could not read the invite at " + file + " (" + e + ")");
			return;
		}
		if (invite == null) {
			finish(mc, "what is in " + file + " is not an invite");
			return;
		}
		Invites.remember(invite);
		String address = invite.address();
		ConnectScreen.startConnecting(title, mc, ServerAddress.parseString(address), new ServerData("room", address, ServerData.Type.OTHER), false, null);
		next(Step.JOIN);
	}

	private static void open(final Minecraft mc, final IntegratedServer server, final Path file) {
		RoomHosting room = (RoomHosting) server;
		if (!room.mistinn$publishRoom(PORT)) {
			finish(mc, "the room would not open on port " + PORT);
			return;
		}
		Invite invite = new Invite("127.0.0.1", PORT, room.mistinn$roomKey(), Invites.modVersion());
		try {
			Files.writeString(file, invite.code(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			finish(mc, "could not write the invite to " + file + " (" + e + ")");
			return;
		}
		Mistinn.LOGGER.info("[mistinn neoforge] room: the room is open, its invite written to {}", file);
		next(Step.GUEST);
	}

	/** The guest in the host's world, with what the host learnt of their copy of the mod at login. */
	private static String guestOf(final IntegratedServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!server.isSingleplayerOwner(player.nameAndId())) {
				Mnp.Peer peer = Mnp.peer(player);
				return player.getGameProfile().name() + (peer == null ? ", never asked"
					: ", " + peer.dialect() + " " + peer.version() + " " + peer.edition().key());
			}
		}
		return "nobody";
	}

	private static void next(final Step now) {
		step = now;
		ticks = 0;
	}

	private static void finish(final Minecraft mc, final @Nullable String failed) {
		step = Step.DONE;
		if (failed == null) {
			Mistinn.LOGGER.info("[mistinn neoforge] room: ok");
		} else {
			Mistinn.LOGGER.error("[mistinn neoforge] room: FAILED: {}", failed);
		}
		mc.stop();
	}
}
