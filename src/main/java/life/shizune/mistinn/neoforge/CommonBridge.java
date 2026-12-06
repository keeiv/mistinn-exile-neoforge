package life.shizune.mistinn.neoforge;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import life.shizune.mistinn.Mistinn;
import life.shizune.mistinn.platform.AttachmentRegistry;
import life.shizune.mistinn.platform.AttachmentType;
import life.shizune.mistinn.platform.AttackBlockCallback;
import life.shizune.mistinn.platform.AttackEntityCallback;
import life.shizune.mistinn.platform.CommandRegistrationCallback;
import life.shizune.mistinn.platform.FabricBlockEntityType;
import life.shizune.mistinn.platform.FabricDefaultAttributeRegistry;
import life.shizune.mistinn.platform.PacketSender;
import life.shizune.mistinn.platform.PayloadTypeRegistry;
import life.shizune.mistinn.platform.PlayerBlockBreakEvents;
import life.shizune.mistinn.platform.ResourceLoader;
import life.shizune.mistinn.platform.ServerChunkEvents;
import life.shizune.mistinn.platform.ServerEntityEvents;
import life.shizune.mistinn.platform.ServerEntityLevelChangeEvents;
import life.shizune.mistinn.platform.ServerLifecycleEvents;
import life.shizune.mistinn.platform.ServerLivingEntityEvents;
import life.shizune.mistinn.platform.ServerPlayConnectionEvents;
import life.shizune.mistinn.platform.ServerPlayNetworking;
import life.shizune.mistinn.platform.ServerPlayerEvents;
import life.shizune.mistinn.platform.ServerTickEvents;
import life.shizune.mistinn.platform.UseBlockCallback;
import life.shizune.mistinn.platform.UseEntityCallback;
import life.shizune.mistinn.platform.UseItemCallback;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.resource.JarContentsPackResources;
import net.neoforged.neoforgespi.language.IModInfo;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/**
 * Hands NeoForge's events on to the platform's listeners on both sides: ticks, the server's life, things coming and
 * going, players joining, hurt and dying, using and striking, and the mod's messages; and tells NeoForge, when it asks,
 * what the mod noted at its setting up (creature attributes, packs, blocks for block entity types, messages).
 */
public final class CommonBridge {
	/** How many of each list were handed to NeoForge, and which were handed before the mod had set itself up. */
	private static final java.util.Map<String, Integer> HANDED = new java.util.concurrent.ConcurrentHashMap<>();
	private static final java.util.Set<String> LATE = java.util.concurrent.ConcurrentHashMap.newKeySet();

	/** The client's handler for messages from the server, set on the client only. */
	static volatile @Nullable BiConsumer<CustomPacketPayload, IPayloadContext> clientReceiver;
	/** Each player's old body, from the moment it is copied until the new one is back in the world. */
	private static final Map<ServerPlayer, ServerPlayer> OLD = new WeakHashMap<>();

	private CommonBridge() {
	}

	static void register(final IEventBus modBus, final IEventBus game) {
		modBus.addListener(CommonBridge::payloads);
		modBus.addListener(CommonBridge::attributes);
		modBus.addListener(CommonBridge::packs);
		modBus.addListener(CommonBridge::blockEntityBlocks);
		modBus.addListener(CommonBridge::serializers);

		game.addListener((ServerTickEvent.Pre event) -> ServerTickEvents.START_SERVER_TICK.listeners().forEach(l -> l.onStartTick(event.getServer())));
		game.addListener((ServerTickEvent.Post event) -> ServerTickEvents.END_SERVER_TICK.listeners().forEach(l -> l.onEndTick(event.getServer())));
		game.addListener((LevelTickEvent.Post event) -> {
			if (event.getLevel() instanceof ServerLevel level) {
				ServerTickEvents.END_LEVEL_TICK.listeners().forEach(l -> l.onEndTick(level));
			}
		});
		game.addListener((ServerStartedEvent event) -> ServerLifecycleEvents.SERVER_STARTED.listeners().forEach(l -> l.onServerStarted(event.getServer())));
		if (Boolean.getBoolean("mistinn.neoforge.files")) {
			// -Dmistinn.neoforge.files=true: whether the mod finds its own files where it is installed (inside its jar, say)
			game.addListener((ServerStartedEvent event) -> Mistinn.LOGGER.info("[mistinn neoforge] files: the recipes are {}",
				life.shizune.mistinn.platform.FabricLoader.getInstance().getModContainer(Mistinn.MOD_ID)
					.flatMap(mod -> mod.findPath("data/" + Mistinn.MOD_ID + "/recipe")).map(Object::toString).orElse("NOT FOUND")));
		}
		game.addListener((ServerStoppingEvent event) -> ServerLifecycleEvents.SERVER_STOPPING.listeners().forEach(l -> l.onServerStopping(event.getServer())));
		game.addListener((ServerStoppedEvent event) -> ServerLifecycleEvents.SERVER_STOPPED.listeners().forEach(l -> l.onServerStopped(event.getServer())));

		game.addListener(EventPriority.LOWEST, (EntityJoinLevelEvent event) -> {
			if (!event.isCanceled() && event.getLevel() instanceof ServerLevel level) {
				ServerEntityEvents.ENTITY_LOAD.listeners().forEach(l -> l.onLoad(event.getEntity(), level));
			}
		});
		game.addListener((EntityLeaveLevelEvent event) -> {
			if (event.getLevel() instanceof ServerLevel level) {
				ServerEntityEvents.ENTITY_UNLOAD.listeners().forEach(l -> l.onUnload(event.getEntity(), level));
			}
		});
		game.addListener((ChunkEvent.Load event) -> {
			if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) {
				ServerChunkEvents.CHUNK_LOAD.listeners().forEach(l -> l.onChunkLoad(level, chunk, event.isNewChunk()));
			}
		});

		game.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
			if (event.getEntity() instanceof ServerPlayer player) {
				ServerPlayerEvents.JOIN.listeners().forEach(l -> l.onJoin(player));
				MinecraftServer server = player.level().getServer();
				PacketSender sender = ServerPlayNetworking.context(player).responseSender();
				ServerPlayConnectionEvents.JOIN.listeners().forEach(l -> l.onPlayReady(player.connection, sender, server));
			}
		});
		game.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
			if (event.getEntity() instanceof ServerPlayer player) {
				ServerPlayerEvents.LEAVE.listeners().forEach(l -> l.onLeave(player));
				MinecraftServer server = player.level().getServer();
				ServerPlayConnectionEvents.DISCONNECT.listeners().forEach(l -> l.onPlayDisconnect(player.connection, server));
			}
		});
		game.addListener((PlayerEvent.Clone event) -> {
			if (event.getEntity() instanceof ServerPlayer now && event.getOriginal() instanceof ServerPlayer old) {
				synchronized (OLD) {
					OLD.put(now, old);
				}
				carryOver(old, now, event.isWasDeath());
			}
		});
		game.addListener((PlayerEvent.PlayerRespawnEvent event) -> {
			if (event.getEntity() instanceof ServerPlayer now) {
				ServerPlayer old;
				synchronized (OLD) {
					old = OLD.remove(now);
				}
				ServerPlayer before = old == null ? now : old;
				ServerPlayerEvents.AFTER_RESPAWN.listeners().forEach(l -> l.afterRespawn(before, now, event.isEndConquered()));
			}
		});
		game.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
			if (event.getEntity() instanceof ServerPlayer player) {
				MinecraftServer server = player.level().getServer();
				ServerLevel from = server.getLevel(event.getFrom());
				ServerLevel to = server.getLevel(event.getTo());
				if (from != null && to != null) {
					ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.listeners().forEach(l -> l.afterChangeLevel(player, from, to));
				}
			}
		});

		game.addListener((LivingIncomingDamageEvent event) -> {
			for (ServerLivingEntityEvents.AllowDamage listener : ServerLivingEntityEvents.ALLOW_DAMAGE.listeners()) {
				if (!listener.allowDamage(event.getEntity(), event.getSource(), event.getAmount())) {
					event.setCanceled(true);
					return;
				}
			}
		});
		game.addListener((LivingDamageEvent.Post event) -> ServerLivingEntityEvents.AFTER_DAMAGE.listeners().forEach(l -> l.afterDamage(event.getEntity(),
			event.getSource(), event.getOriginalDamage(), event.getInflictedDamage(), event.getBlockedDamage() > 0.0F)));
		game.addListener(EventPriority.HIGH, (LivingDeathEvent event) -> {
			if (event.getEntity().level().isClientSide()) {
				return;
			}
			for (ServerLivingEntityEvents.AllowDeath listener : ServerLivingEntityEvents.ALLOW_DEATH.listeners()) {
				if (!listener.allowDeath(event.getEntity(), event.getSource(), 0.0F)) {
					event.setCanceled(true);
					return;
				}
			}
		});
		game.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> {
			if (!event.isCanceled() && !event.getEntity().level().isClientSide()) {
				ServerLivingEntityEvents.AFTER_DEATH.listeners().forEach(l -> l.afterDeath(event.getEntity(), event.getSource()));
			}
		});

		game.addListener((PlayerInteractEvent.RightClickBlock event) -> {
			for (UseBlockCallback listener : UseBlockCallback.EVENT.listeners()) {
				InteractionResult result = listener.interact(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
				if (result != InteractionResult.PASS) {
					event.setCanceled(true);
					event.setCancellationResult(result);
					return;
				}
			}
		});
		game.addListener((PlayerInteractEvent.RightClickItem event) -> {
			for (UseItemCallback listener : UseItemCallback.EVENT.listeners()) {
				InteractionResult result = listener.interact(event.getEntity(), event.getLevel(), event.getHand());
				if (result != InteractionResult.PASS) {
					event.setCanceled(true);
					event.setCancellationResult(result);
					return;
				}
			}
		});
		game.addListener((PlayerInteractEvent.EntityInteract event) -> {
			for (UseEntityCallback listener : UseEntityCallback.EVENT.listeners()) {
				InteractionResult result = listener.interact(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget(), null);
				if (result != InteractionResult.PASS) {
					event.setCanceled(true);
					event.setCancellationResult(result);
					return;
				}
			}
		});
		game.addListener((AttackEntityEvent event) -> {
			for (AttackEntityCallback listener : AttackEntityCallback.EVENT.listeners()) {
				if (listener.interact(event.getEntity(), event.getEntity().level(), InteractionHand.MAIN_HAND, event.getTarget(), null) != InteractionResult.PASS) {
					event.setCanceled(true);
					return;
				}
			}
		});
		game.addListener((PlayerInteractEvent.LeftClickBlock event) -> {
			if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
				return;
			}
			for (AttackBlockCallback listener : AttackBlockCallback.EVENT.listeners()) {
				if (listener.interact(event.getEntity(), event.getLevel(), event.getHand(), event.getPos(), event.getFace()) != InteractionResult.PASS) {
					event.setCanceled(true);
					return;
				}
			}
		});
		game.addListener((BreakBlockEvent event) -> {
			if (!(event.getLevel() instanceof net.minecraft.world.level.Level level)) {
				return;
			}
			for (PlayerBlockBreakEvents.Before listener : PlayerBlockBreakEvents.BEFORE.listeners()) {
				if (!listener.beforeBlockBreak(level, event.getPlayer(), event.getPos(), event.getState(), level.getBlockEntity(event.getPos()))) {
					event.setCanceled(true);
					return;
				}
			}
		});
		game.addListener((RegisterCommandsEvent event) -> CommandRegistrationCallback.EVENT.listeners()
			.forEach(l -> l.register(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection())));
	}

	/**
	 * Carries the kept data NeoForge cannot save over to a player's new body: after death what is marked to carry over,
	 * and back from the End everything, as Fabric carries it. NeoForge carries what it can save itself.
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void carryOver(final ServerPlayer old, final ServerPlayer now, final boolean death) {
		for (AttachmentType type : AttachmentRegistry.all()) {
			if (type.isPersistent() || death && !type.copiesOnDeath()) {
				continue;
			}
			Object kept = old.getAttached(type);
			if (kept != null) {
				now.setAttached(type, kept);
			}
		}
	}

	/** Every message the mod noted, with handlers that hand each to the receiver the mod set for it. */
	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void payloads(final RegisterPayloadHandlersEvent event) {
		hand("payloads", PayloadTypeRegistry.clientboundPlay().entries().size() + PayloadTypeRegistry.serverboundPlay().entries().size());
		// optional: a peer on another loader that speaks the mod's protocol has every one of them too, and says so over the
		// common channel registration; whether it may stay is the mod's handshake's call, not NeoForge's (mnp)
		PayloadRegistrar registrar = event.registrar("1").optional();
		List<PayloadTypeRegistry.Entry<?, ?>> toClient = (List) PayloadTypeRegistry.clientboundPlay().entries();
		List<PayloadTypeRegistry.Entry<?, ?>> toServer = (List) PayloadTypeRegistry.serverboundPlay().entries();
		for (PayloadTypeRegistry.Entry entry : toClient) {
			boolean both = toServer.stream().anyMatch(other -> other.type().equals(entry.type()));
			if (both) {
				registrar.playBidirectional(entry.type(), entry.codec(), CommonBridge::fromClient, CommonBridge::fromServer);
			} else {
				registrar.playToClient(entry.type(), entry.codec(), CommonBridge::fromServer);
			}
		}
		for (PayloadTypeRegistry.Entry entry : toServer) {
			if (toClient.stream().noneMatch(other -> other.type().equals(entry.type()))) {
				registrar.playToServer(entry.type(), entry.codec(), CommonBridge::fromClient);
			}
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void fromClient(final CustomPacketPayload payload, final IPayloadContext context) {
		ServerPlayNetworking.PlayPayloadHandler receiver = ServerPlayNetworking.receiver(payload.type());
		if (receiver != null && context.player() instanceof ServerPlayer player) {
			receiver.receive(payload, ServerPlayNetworking.context(player));
		}
	}

	private static void fromServer(final CustomPacketPayload payload, final IPayloadContext context) {
		BiConsumer<CustomPacketPayload, IPayloadContext> receiver = clientReceiver;
		if (receiver != null) {
			receiver.accept(payload, context);
		}
	}

	/** Where the mod's built-in packs come from: shown as built in, and never switched on without being asked for. */
	private static final PackSource OFFERED = PackSource.create(name -> Component.translatable("pack.nameAndSource", name, Component.translatable("pack.source.builtin")), false);

	private static void attributes(final EntityAttributeCreationEvent event) {
		hand("attributes", FabricDefaultAttributeRegistry.all().size());
		FabricDefaultAttributeRegistry.all().forEach(event::put);
	}

	/**
	 * The mod's built-in packs (the practice grounds' data), offered under the names the mod asks for them by. They are
	 * made here rather than with the event's own helper: that names a pack {@code mod/<location>}, which the mod's worlds
	 * do not ask for, and the game's built-in source puts a pack into every new world, which made every new world a
	 * practice ground. No known-pack mark either, so a client of another loader is sent the pack's data like any other.
	 */
	private static void packs(final AddPackFindersEvent event) {
		IModInfo mod = ModList.get().getModContainerById(Mistinn.MOD_ID).orElseThrow().getModInfo();
		for (ResourceLoader.BuiltinPack pack : ResourceLoader.packs()) {
			Pack made = Pack.readMetaAndCreate(new PackLocationInfo(pack.id().toString(), pack.title(), OFFERED, Optional.empty()),
				new JarContentsPackResources.JarContentsResourcesSupplier(mod.getOwningFile().getFile().getContents(), "resourcepacks/" + pack.id().getPath()),
				event.getPackType(), new PackSelectionConfig(false, Pack.Position.TOP, false));
			if (made != null) {
				event.addRepositorySource(packs -> packs.accept(made));
			}
		}
	}

	private static void blockEntityBlocks(final BlockEntityTypeAddBlocksEvent event) {
		synchronized (FabricBlockEntityType.PENDING) {
			for (Map.Entry<BlockEntityType<?>, List<Block>> entry : FabricBlockEntityType.PENDING.entrySet()) {
				event.modify(entry.getKey(), entry.getValue().toArray(Block[]::new));
			}
			FabricBlockEntityType.PENDING.clear();
		}
	}

	/** The mod's loot modifier and biome modifier, which hand NeoForge's on to what the mod noted. */
	private static void serializers(final RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Mistinn.id("drops"), () -> DropsModifier.CODEC);
		event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Mistinn.id("features"), () -> FeaturesModifier.CODEC);
	}

	/** Notes a list handed to NeoForge, and whether the mod had set itself up by then. */
	private static void hand(final String what, final int count) {
		HANDED.merge(what, count, Integer::sum);
		if (!MistinnNeoForge.isSet()) {
			LATE.add(what);
		}
	}

	/** How many of a list were handed to NeoForge (for the smoke run). */
	static int handed(final String what) {
		return HANDED.getOrDefault(what, 0);
	}

	/** The lists handed to NeoForge before the mod had set itself up, which were then empty (for the smoke run). */
	static java.util.Set<String> late() {
		return java.util.Set.copyOf(LATE);
	}
}
