package life.shizune.mistinn.platform;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

/**
 * The attributes each of the mod's creatures is made with. Only noted here; NeoForge is told them when it asks
 * ({@code EntityAttributeCreationEvent}).
 */
public final class FabricDefaultAttributeRegistry {
	/** Built when asked for, not when noted: NeoForge's own attributes, which every creature has, are only there by then. */
	private static final Map<EntityType<? extends LivingEntity>, Supplier<AttributeSupplier>> ATTRIBUTES = new LinkedHashMap<>();

	private FabricDefaultAttributeRegistry() {
	}

	/** A creature's attributes, from a builder. */
	public static synchronized void register(final EntityType<? extends LivingEntity> type, final AttributeSupplier.Builder builder) {
		ATTRIBUTES.put(type, builder::build);
	}

	/** A creature's attributes. */
	public static synchronized void register(final EntityType<? extends LivingEntity> type, final AttributeSupplier attributes) {
		ATTRIBUTES.put(type, () -> attributes);
	}

	/** Every creature's attributes noted. */
	public static synchronized Map<EntityType<? extends LivingEntity>, AttributeSupplier> all() {
		Map<EntityType<? extends LivingEntity>, AttributeSupplier> built = new LinkedHashMap<>();
		ATTRIBUTES.forEach((type, attributes) -> built.put(type, attributes.get()));
		return built;
	}
}
