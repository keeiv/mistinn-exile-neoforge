package life.shizune.mistinn.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import life.shizune.mistinn.Mistinn;
import life.shizune.mistinn.client.MistinnClient;
import life.shizune.mistinn.client.platform.BlockColorRegistry;
import life.shizune.mistinn.client.platform.ClientChunkEvents;
import life.shizune.mistinn.client.platform.ClientLifecycleEvents;
import life.shizune.mistinn.client.platform.ClientPlayConnectionEvents;
import life.shizune.mistinn.client.platform.ClientPlayNetworking;
import life.shizune.mistinn.client.platform.ClientTickEvents;
import life.shizune.mistinn.client.platform.EntityRendererRegistry;
import life.shizune.mistinn.client.platform.HudElement;
import life.shizune.mistinn.client.platform.HudElementRegistry;
import life.shizune.mistinn.client.platform.ItemTooltipCallback;
import life.shizune.mistinn.client.platform.KeyMappingHelper;
import life.shizune.mistinn.client.platform.LevelExtractionContext;
import life.shizune.mistinn.client.platform.LevelExtractionEvents;
import life.shizune.mistinn.client.platform.LevelRenderContext;
import life.shizune.mistinn.client.platform.LevelRenderEvents;
import life.shizune.mistinn.client.platform.LivingEntityRenderLayerRegistrationCallback;
import life.shizune.mistinn.client.platform.ModelLayerRegistry;
import life.shizune.mistinn.client.platform.ScreenEvents;
import life.shizune.mistinn.client.platform.Screens;
import life.shizune.mistinn.platform.PacketSender;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Hands NeoForge's client events on to the platform's listeners: ticks, the connection, chunks, screens, tooltips, and
 * the level's drawing; and tells NeoForge, when it asks, how the mod's things are drawn and with which models and
 * layers, its pieces of the screen, its keys and its tints. Loaded on the client only.
 */
public final class ClientBridge {
	/** How long the smoke run plays in its world before closing, in ticks. */
	private static final int SMOKE_TICKS = 200;
	/** How often the smoke run says where it is while it is not yet in its world, in ticks. */
	private static final int SMOKE_WAIT = 200;

	private ClientBridge() {
	}

	/** Sets the mod's client up, and takes the server's messages from here on. */
	static void initialize() {
		new MistinnClient().onInitializeClient();
		CommonBridge.clientReceiver = ClientBridge::fromServer;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void fromServer(final CustomPacketPayload payload, final IPayloadContext context) {
		ClientPlayNetworking.PlayPayloadHandler receiver = ClientPlayNetworking.receiver(payload.type());
		if (receiver != null) {
			receiver.receive(payload, ClientPlayNetworking.context());
		}
	}

	static void register(final IEventBus modBus, final IEventBus game) {
		modBus.addListener(ClientBridge::renderers);
		modBus.addListener(ClientBridge::layerDefinitions);
		modBus.addListener(ClientBridge::layers);
		modBus.addListener(ClientBridge::guiLayers);
		modBus.addListener(ClientBridge::keys);
		modBus.addListener(ClientBridge::tints);
		modBus.addListener(ClientBridge::menuScreens);

		if (Boolean.getBoolean("mistinn.neoforge.trace")) {
			// -PtraceScreens: each screen the game opens is logged, to see where a run without a picture has got to
			game.addListener((ScreenEvent.Opening event) -> Mistinn.LOGGER.info("[mistinn neoforge] screen: {}",
				event.getNewScreen() == null ? "none" : event.getNewScreen().getClass().getName()));
		}
		if (Boolean.getBoolean("mistinn.neoforge.smoke")) {
			// -Psmoke: a new flat world as soon as the title screen shows, a moment of play in it, then the game closes
			// itself and says it got there
			boolean[] started = new boolean[1];
			game.addListener((ScreenEvent.Opening event) -> {
				if (event.getNewScreen() instanceof TitleScreen title && !started[0]) {
					started[0] = true;
					Minecraft mc = Minecraft.getInstance();
					mc.execute(() -> mc.createWorldOpenFlows().createFreshLevel("smoke-" + System.currentTimeMillis(),
						new LevelSettings("Smoke", GameType.CREATIVE, LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT),
						WorldOptions.testWorldWithRandomSeed(), WorldPresets::createTestWorldDimensions, title));
				}
			});
			int[] played = new int[1];
			int[] waited = new int[1];
			game.addListener((ClientTickEvent.Post event) -> {
				Minecraft mc = Minecraft.getInstance();
				if ((mc.level == null || mc.player == null) && ++waited[0] % SMOKE_WAIT == 0) {
					// not in the world yet: say where the game is, so a run that never gets there shows why
					Mistinn.LOGGER.info("[mistinn neoforge] smoke: still waiting after {} ticks, on {}", waited[0],
						mc.gui.screen() == null ? "no screen" : mc.gui.screen().getClass().getName());
				}
				if (mc.level != null && mc.player != null && ++played[0] == SMOKE_TICKS) {
					Mistinn.LOGGER.info("[mistinn neoforge] smoke: ok, {} ticks in {}", SMOKE_TICKS, mc.level.dimension().identifier());
					mc.stop();
				}
			});
		}
		game.addListener((ClientTickEvent.Pre event) -> ClientTickEvents.START_CLIENT_TICK.listeners().forEach(l -> l.onStartTick(Minecraft.getInstance())));
		game.addListener((ClientTickEvent.Post event) -> ClientTickEvents.END_CLIENT_TICK.listeners().forEach(l -> l.onEndTick(Minecraft.getInstance())));
		game.addListener((GameShuttingDownEvent event) -> ClientLifecycleEvents.CLIENT_STOPPING.listeners().forEach(l -> l.onClientStopping(Minecraft.getInstance())));
		game.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> {
			Minecraft mc = Minecraft.getInstance();
			PacketSender sender = ClientPlayNetworking.context().responseSender();
			ClientPlayConnectionEvents.JOIN.listeners().forEach(l -> l.onPlayReady(mc.getConnection(), sender, mc));
		});
		game.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
			Minecraft mc = Minecraft.getInstance();
			ClientPlayConnectionEvents.DISCONNECT.listeners().forEach(l -> l.onPlayDisconnect(mc.getConnection(), mc));
		});
		game.addListener((ChunkEvent.Load event) -> {
			if (event.getLevel() instanceof ClientLevel level && event.getChunk() instanceof LevelChunk chunk) {
				ClientChunkEvents.CHUNK_LOAD.listeners().forEach(l -> l.onChunkLoad(level, chunk));
			}
		});
		game.addListener((ScreenEvent.Init.Post event) -> {
			Screens.setUp(event.getScreen(), event.getListenersList(), event::addListener);
			try {
				Minecraft mc = Minecraft.getInstance();
				ScreenEvents.AFTER_INIT.listeners().forEach(l -> l.afterInit(mc, event.getScreen(), event.getScreen().width, event.getScreen().height));
			} finally {
				Screens.setUp(null, null, null);
			}
		});
		game.addListener((ItemTooltipEvent event) -> ItemTooltipCallback.EVENT.listeners()
			.forEach(l -> l.getTooltip(event.getItemStack(), event.getContext(), event.getFlags(), event.getToolTip())));
		game.addListener((ExtractLevelRenderStateEvent event) -> {
			LevelExtractionContext context = new LevelExtractionContext() {
				@Override
				public ClientLevel level() {
					return event.getLevel();
				}

				@Override
				public Camera camera() {
					return event.getCamera();
				}

				@Override
				public DeltaTracker deltaTracker() {
					return event.getDeltaTracker();
				}

				@Override
				public LevelRenderState levelState() {
					return event.getRenderState();
				}
			};
			LevelExtractionEvents.END_EXTRACTION.listeners().forEach(l -> l.endExtraction(context));
		});
		game.addListener((SubmitCustomGeometryEvent event) -> {
			LevelRenderContext context = new LevelRenderContext() {
				@Override
				public LevelRenderState levelState() {
					return event.getLevelRenderState();
				}

				@Override
				public SubmitNodeCollector submitNodeCollector() {
					return event.getSubmitNodeCollector();
				}

				@Override
				public PoseStack poseStack() {
					return event.getPoseStack();
				}
			};
			LevelRenderEvents.COLLECT_SUBMITS.listeners().forEach(l -> l.collectSubmits(context));
		});
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void renderers(final EntityRenderersEvent.RegisterRenderers event) {
		for (EntityRendererRegistry.Entry entry : EntityRendererRegistry.entries()) {
			event.registerEntityRenderer((EntityType<? extends Entity>) entry.type(), (EntityRendererProvider<Entity>) entry.provider());
		}
	}

	private static void layerDefinitions(final EntityRenderersEvent.RegisterLayerDefinitions event) {
		ModelLayerRegistry.layers().forEach((layer, provider) -> event.registerLayerDefinition(layer, provider::createLayerDefinition));
	}

	/** Every living thing's renderer, and every player skin's, for the mod's listeners to add layers to. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void layers(final EntityRenderersEvent.AddLayers event) {
		List<LivingEntityRenderLayerRegistrationCallback> listeners = LivingEntityRenderLayerRegistrationCallback.EVENT.listeners();
		if (listeners.isEmpty()) {
			return;
		}
		EntityRendererProvider.Context context = event.getContext();
		for (EntityType<?> type : event.getEntityTypes()) {
			EntityRenderer<?, ?> renderer = event.getRenderer((EntityType) type);
			if (renderer instanceof LivingEntityRenderer<?, ?, ?> living) {
				offer(listeners, (EntityType<? extends LivingEntity>) type, living, context);
			}
		}
		for (PlayerModelType skin : event.getSkins()) {
			EntityRenderer<?, ?> renderer = event.getPlayerRenderer(skin);
			if (renderer instanceof LivingEntityRenderer<?, ?, ?> living) {
				offer(listeners, null, living, context);
			}
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void offer(final List<LivingEntityRenderLayerRegistrationCallback> listeners, final EntityType<? extends LivingEntity> type,
		final LivingEntityRenderer<?, ?, ?> renderer, final EntityRendererProvider.Context context) {
		LivingEntityRenderLayerRegistrationCallback.RegistrationHelper helper = new LivingEntityRenderLayerRegistrationCallback.RegistrationHelper() {
			@Override
			public <T extends EntityRenderState> void register(final RenderLayer<T, ? extends EntityModel<T>> layer) {
				((LivingEntityRenderer) renderer).addLayer(layer);
			}
		};
		listeners.forEach(l -> l.registerLayers(type, renderer, helper, context));
	}

	private static void guiLayers(final RegisterGuiLayersEvent event) {
		for (HudElementRegistry.Entry entry : HudElementRegistry.entries()) {
			switch (entry.place()) {
				case FIRST -> event.registerBelowAll(entry.id(), layer(entry.element()));
				case LAST -> event.registerAboveAll(entry.id(), layer(entry.element()));
				case BEFORE -> event.registerBelow(entry.beside(), entry.id(), layer(entry.element()));
				case AFTER -> event.registerAbove(entry.beside(), entry.id(), layer(entry.element()));
				case REPLACE -> event.wrapLayer(entry.id(), vanilla -> layer(entry.wrap().apply(vanilla::render)));
				default -> throw new IllegalStateException("unknown place " + entry.place());
			}
		}
	}

	private static GuiLayer layer(final HudElement element) {
		return element::extractRenderState;
	}

	private static void keys(final RegisterKeyMappingsEvent event) {
		KeyMappingHelper.keys().forEach(event::register);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void menuScreens(final RegisterMenuScreensEvent event) {
		for (life.shizune.mistinn.client.platform.MenuScreens.Entry entry : life.shizune.mistinn.client.platform.MenuScreens.entries()) {
			event.register(entry.type(), entry.screen());
		}
	}

	private static void tints(final RegisterColorHandlersEvent.BlockTintSources event) {
		for (BlockColorRegistry.Entry entry : BlockColorRegistry.entries()) {
			event.register(entry.sources(), entry.blocks().toArray(net.minecraft.world.level.block.Block[]::new));
		}
	}
}
