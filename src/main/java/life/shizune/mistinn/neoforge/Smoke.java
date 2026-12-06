package life.shizune.mistinn.neoforge;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import life.shizune.mistinn.Mistinn;
import life.shizune.mistinn.achievement.ApostleService;
import life.shizune.mistinn.body.BodyService;
import life.shizune.mistinn.client.compat.ShaderIds;
import life.shizune.mistinn.edition.Edition;
import life.shizune.mistinn.client.platform.BlockColorRegistry;
import life.shizune.mistinn.client.platform.EntityRendererRegistry;
import life.shizune.mistinn.client.platform.HudElementRegistry;
import life.shizune.mistinn.client.platform.KeyMappingHelper;
import life.shizune.mistinn.client.platform.MenuScreens;
import life.shizune.mistinn.client.platform.ModelLayerRegistry;
import life.shizune.mistinn.platform.FabricDefaultAttributeRegistry;
import life.shizune.mistinn.platform.PayloadTypeRegistry;
import life.shizune.mistinn.registry.MistinnAttachments;
import life.shizune.mistinn.registry.MistinnBlocks;
import life.shizune.mistinn.story.WorldMode;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.jspecify.annotations.Nullable;

/**
 * The smoke run ({@code -Psmoke}): the mod played a little on NeoForge, not only started. From the title screen a new
 * free-roaming world is made; once in it, the things the platform hands NeoForge late (keys, the screen's pieces, how
 * things are drawn, models, tints, menus, messages, creature attributes) are checked to have been handed over; a beach
 * is checked to carry the mod's features; the hunter is hurt and their limbs take it; the hunter dies and leaves
 * residue, and comes back with what death keeps; then the world is saved, left and opened again, and what was saved is
 * still there. It logs "smoke: ok" and closes the game, or "smoke: FAILED" with every check that failed. Every hand-over
 * also says, as it runs, whether the mod had set itself up by then.
 */
final class Smoke {
	/** Ticks between the steps, and how long a step may wait for what it waits on. */
	private static final int SETTLE = 40;
	private static final int PATIENCE = 1200;
	/** How often the run says where it is while it waits for a world. */
	private static final int WAIT_REPORT = 200;

	private enum Step {
		MAKE, CHECK, HURT, KILL, RESPAWN, LEAVE, REOPEN, RELOADED, DONE
	}

	private static Step step = Step.MAKE;
	private static int ticks;
	private static int waited;
	private static @Nullable String world;
	private static @Nullable CompletableFuture<String> pending;
	/** The last blow struck, whether it hurt; how many have been struck; and how many at most. */
	private static @Nullable CompletableFuture<Boolean> hurt;
	private static int blows;
	private static final int BLOWS = 10;
	private static boolean finished;
	private static boolean quieted;
	private static final List<String> FAILED = new ArrayList<>();

	private Smoke() {
	}

	static void register(final IEventBus game) {
		game.addListener((ScreenEvent.Opening event) -> {
			if (!(event.getNewScreen() instanceof TitleScreen title)) {
				return;
			}
			Minecraft mc = Minecraft.getInstance();
			if (step == Step.MAKE && world == null) {
				world = "smoke-" + System.currentTimeMillis();
				WorldMode.choose(WorldMode.FREE);
				mc.execute(() -> mc.createWorldOpenFlows().createFreshLevel(world,
					new LevelSettings("Smoke", GameType.SURVIVAL, LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT),
					WorldOptions.defaultWithRandomSeed(), WorldPresets::createNormalWorldDimensions, title));
			}
		});
		game.addListener((ClientTickEvent.Post event) -> tick(Minecraft.getInstance()));
	}

	private static void tick(final Minecraft mc) {
		if (!quieted) {
			quieted = true;
			if (System.getenv("CI") == null) {
				// at somebody's own computer the run stays out of sight and makes no sound; CI has no screen to be seen on
				Cross.quiet(mc);
			}
		}
		boolean inWorld = mc.level != null && mc.player != null;
		if (mc.gui.screen() instanceof net.minecraft.client.gui.screens.BackupConfirmScreen asked) {
			// the mod's own dimensions are stable: opening its world must not ask about backing it up
			fail("opening the world asked: " + asked.getTitle().getString());
			finish(mc);
			return;
		}
		if (mc.gui.screen() instanceof life.shizune.mistinn.client.title.ContentWarningScreen) {
			// a new version warns once before the title screen: answered here as a player would, then on to the title
			life.shizune.mistinn.client.title.ContentWarning.answer(life.shizune.mistinn.client.ContentLevel.NORMAL);
			mc.gui.setScreen(new life.shizune.mistinn.client.title.MistinnTitleScreen());
			return;
		}
		if (!inWorld && step != Step.RESPAWN) {
			if (++waited % WAIT_REPORT == 0) {
				Mistinn.LOGGER.info("[mistinn neoforge] smoke: still waiting after {} ticks at {}, on {}", waited, step,
					mc.gui.screen() == null ? "no screen" : mc.gui.screen().getClass().getName() + " (" + mc.gui.screen().getTitle().getString() + ")");
			}
			if (waited > PATIENCE * 4) {
				fail("never got into the world at " + step);
				finish(mc);
			}
			return;
		}
		ticks++;
		switch (step) {
			case MAKE -> next(Step.CHECK);
			case CHECK -> {
				if (ticks == SETTLE) {
					handedOver(mc);
					shaders();
					ask(server -> {
						player(server).setAttached(ApostleService.APOSTLE, true);
						WorldMode mode = WorldMode.of(server);
						if (mode != WorldMode.FREE) {
							// a practice ground's data pack in a world that never asked for it makes it that ground's
							return "a new free-roaming world came out in mode " + mode.id;
						}
						for (String pack : List.of(life.shizune.mistinn.training.TrainingGround.PACK_ID, life.shizune.mistinn.duel.DuelGround.PACK_ID)) {
							// offered under the name the mod's own worlds ask for, and left out of a world that did not ask
							if (!server.getPackRepository().getAvailableIds().contains(pack)) {
								return "the data pack " + pack + " is not on offer";
							}
							if (server.getPackRepository().getSelectedIds().contains(pack)) {
								return "the data pack " + pack + " got into a world that never asked for it";
							}
						}
						return features(server);
					});
					next(Step.HURT);
				}
			}
			case HURT -> {
				// a hunter just come into the world is spared for a while (the game's moment, the mod's landing); on a slow
				// machine that outlasts any fixed wait, so the blow is struck again until it lands, a few times at most
				if (ticks % SETTLE == 0 && check()) {
					if (hurt != null && hurt.isDone()) {
						if (Boolean.TRUE.equals(hurt.join())) {
							next(Step.KILL);
							return;
						}
						if (++blows >= BLOWS) {
							fail("a blow left the hunter's limbs as they were, " + BLOWS + " times over");
							next(Step.KILL);
							return;
						}
					}
					MinecraftServer server = mc.getSingleplayerServer();
					if (server != null) {
						hurt = CompletableFuture.supplyAsync(() -> {
							ServerPlayer player = player(server);
							float before = BodyService.get(player).total();
							player.setInvulnerableTime(0);
							player.hurtServer((ServerLevel) player.level(), player.level().damageSources().generic(), 4.0F);
							return BodyService.get(player).total() < before;
						}, server);
					}
				}
			}
			case KILL -> {
				if (ticks == SETTLE && check()) {
					ask(server -> {
						ServerPlayer player = player(server);
						player.hurtServer((ServerLevel) player.level(), player.level().damageSources().genericKill(), Float.MAX_VALUE);
						return player.isDeadOrDying() ? null : "the hunter did not die";
					});
					next(Step.RESPAWN);
				}
			}
			case RESPAWN -> {
				if (mc.player != null && mc.player.isDeadOrDying()) {
					if (ticks % 20 == 0) {
						mc.player.respawn();
					}
				} else if (mc.player != null && ticks > SETTLE && check()) {
					ask(server -> {
						ServerPlayer player = player(server);
						if (player.isDeadOrDying()) {
							return null;
						}
						List<String> missing = new ArrayList<>();
						if (player.getAttached(MistinnAttachments.DEATH_MARK) == null) {
							missing.add("no residue was left where the hunter died");
						}
						if (!Boolean.TRUE.equals(player.getAttached(ApostleService.APOSTLE))) {
							missing.add("what death keeps (unsaved) did not come back with the hunter");
						}
						return missing.isEmpty() ? null : String.join("; ", missing);
					});
					next(Step.LEAVE);
				}
			}
			case LEAVE -> {
				if (ticks == SETTLE && check()) {
					next(Step.REOPEN);
					// saved and left as the pause menu leaves, then straight back into the same world
					mc.disconnectWithSavingScreen();
					String name = world;
					mc.execute(() -> mc.createWorldOpenFlows().openWorld(name, () -> fail("the saved world could not be opened again")));
				}
			}
			case REOPEN -> next(Step.RELOADED);
			case RELOADED -> {
				if (ticks == SETTLE) {
					ask(server -> player(server).getAttached(MistinnAttachments.DEATH_MARK) != null ? null
						: "the residue's mark was gone once the world was opened again");
					next(Step.DONE);
				}
			}
			case DONE -> {
				if (ticks == SETTLE && check()) {
					finish(mc);
				}
			}
			default -> throw new IllegalStateException("unknown step " + step);
		}
	}

	/** Whether every list the platform hands NeoForge late was handed over, and handed over after the mod set itself up. */
	private static void handedOver(final Minecraft mc) {
		for (KeyMapping key : KeyMappingHelper.keys()) {
			boolean known = false;
			for (KeyMapping option : mc.options.keyMappings) {
				known |= option == key;
			}
			if (!known) {
				fail("key " + key.getName() + " is not in the controls");
			}
		}
		compare("keys", KeyMappingHelper.keys().size(), ClientBridge.handed("keys"));
		compare("pieces of the screen", HudElementRegistry.entries().size(), ClientBridge.handed("hud"));
		compare("renderers", EntityRendererRegistry.entries().size(), ClientBridge.handed("renderers"));
		compare("models", ModelLayerRegistry.layers().size(), ClientBridge.handed("models"));
		compare("tints", BlockColorRegistry.entries().size(), ClientBridge.handed("tints"));
		compare("menu screens", MenuScreens.entries().size(), ClientBridge.handed("menus"));
		compare("messages", PayloadTypeRegistry.clientboundPlay().entries().size() + PayloadTypeRegistry.serverboundPlay().entries().size(),
			CommonBridge.handed("payloads"));
		compare("creature attributes", FabricDefaultAttributeRegistry.all().size(), CommonBridge.handed("attributes"));
		for (String late : ClientBridge.late()) {
			fail(late + " were handed to NeoForge before the mod had set itself up");
		}
		for (String late : CommonBridge.late()) {
			fail(late + " were handed to NeoForge before the mod had set itself up");
		}
	}

	/**
	 * Where Iris runs with a shader pack (a run with {@code -Piris} and a pack chosen), the mod's blocks are told to it
	 * as the vanilla blocks they are like: the crystal clusters as glowing in a Complementary pack, the mist pine leaves as
	 * spruce leaves in any. Left out where Iris or a pack is not there.
	 */
	private static void shaders() {
		if (!ModList.get().isLoaded("iris")) {
			return;
		}
		try {
			Class<?> settings = Class.forName("net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings");
			Object instance = settings.getField("INSTANCE").get(null);
			@SuppressWarnings("unchecked")
			Object2IntMap<BlockState> held = (Object2IntMap<BlockState>) settings.getMethod("getBlockStateIds").invoke(instance);
			if (held == null) {
				Mistinn.LOGGER.info("[mistinn neoforge] smoke: Iris is here with no shader pack: its ids are not checked");
				return;
			}
			int leaves = held.getInt(MistinnBlocks.MIST_PINE_LEAVES.defaultBlockState());
			if (leaves != held.getInt(Blocks.SPRUCE_LEAVES.defaultBlockState())) {
				fail("Iris holds the mist pine leaves at " + leaves + ", not as spruce leaves");
			}
			if (ShaderIds.complementary(held)) {
				int cluster = held.getInt(MistinnBlocks.TERRA_CRYSTAL_CLUSTER.defaultBlockState());
				if (cluster != ShaderIds.GLOW) {
					fail("Iris holds the crystal clusters at " + cluster + ", not at Complementary's glow");
				}
			}
			Mistinn.LOGGER.info("[mistinn neoforge] smoke: Iris holds the mod's blocks: mist pine leaves {}, crystal clusters {}", leaves,
				held.getInt(MistinnBlocks.TERRA_CRYSTAL_CLUSTER.defaultBlockState()));
		} catch (ReflectiveOperationException | ClassCastException e) {
			fail("Iris's block ids could not be read: " + e);
		}
	}

	private static void compare(final String what, final int noted, final int handed) {
		if (noted == 0 || handed < noted) {
			fail(what + ": " + noted + " noted, " + handed + " handed to NeoForge");
		}
	}

	/**
	 * Whether a beach carries the mod's features (its wrecks and cairns), the frostsilver edition's second round of
	 * fog-bell stations among them; and whether the world is of this build's edition, frostsilver, with no golden bell in
	 * the drop station at its spawn.
	 */
	private static @Nullable String features(final MinecraftServer server) {
		if (Edition.of(server) != Edition.SILVER) {
			return "a world this build made is " + Edition.of(server) + ", not frostsilver";
		}
		Holder<Biome> beach = server.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.BEACH);
		boolean ours = false;
		boolean frost = false;
		for (HolderSet<PlacedFeature> stage : beach.value().getGenerationSettings().features()) {
			for (Holder<PlacedFeature> feature : stage) {
				ours |= feature.unwrapKey().map(key -> key.identifier().getNamespace().equals(Mistinn.MOD_ID)).orElse(false);
				frost |= feature.unwrapKey().map(key -> key.identifier().equals(Mistinn.id("bell_tower_frost"))).orElse(false);
			}
		}
		if (!ours) {
			return "no feature of the mod's is on a beach";
		}
		if (!frost) {
			return "the frostsilver fog-bell stations are not on a beach";
		}
		ServerLevel level = server.overworld();
		BlockPos spawn = level.getRespawnData().pos();
		int frostBells = 0;
		for (BlockPos at : BlockPos.betweenClosed(spawn.offset(-12, -8, -12), spawn.offset(12, 8, 12))) {
			BlockState state = level.getBlockState(at);
			if (state.is(MistinnBlocks.GOLDEN_BELL)) {
				return "a golden bell stands at a frostsilver world's spawn, at " + at.immutable();
			}
			frostBells += state.is(MistinnBlocks.FROST_BELL) ? 1 : 0;
		}
		Mistinn.LOGGER.info("[mistinn neoforge] smoke: a frostsilver world; {} frostsilver bell(s) at its spawn", frostBells);
		return null;
	}

	/** Runs a check on the server's thread; a returned text is a failure. */
	private static void ask(final Function<MinecraftServer, @Nullable String> check) {
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		if (server == null) {
			fail("no server to ask at " + step);
			return;
		}
		pending = CompletableFuture.supplyAsync(() -> check.apply(server), server);
	}

	/** Whether the last check has come back (noting it if it failed); true lets the next step go. */
	private static boolean check() {
		CompletableFuture<String> last = pending;
		if (last == null) {
			return true;
		}
		if (!last.isDone()) {
			ticks--;
			return false;
		}
		pending = null;
		try {
			String failed = last.join();
			if (failed != null) {
				fail(failed);
			}
		} catch (RuntimeException e) {
			fail("a check threw " + e);
		}
		return true;
	}

	private static ServerPlayer player(final MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static void next(final Step to) {
		step = to;
		ticks = 0;
	}

	private static void fail(final String what) {
		FAILED.add(what);
		Mistinn.LOGGER.error("[mistinn neoforge] smoke: {}", what);
	}

	private static void finish(final Minecraft mc) {
		if (finished) {
			return;
		}
		finished = true;
		next(Step.DONE);
		if (FAILED.isEmpty()) {
			Mistinn.LOGGER.info("[mistinn neoforge] smoke: ok, the mod played in a world, died, came back, and was saved and opened again");
		} else {
			Mistinn.LOGGER.error("[mistinn neoforge] smoke: FAILED: {}", String.join(" | ", FAILED));
		}
		mc.stop();
	}
}
