package life.shizune.mistinn.client.platform;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/** How each of the mod's things is drawn. Only noted here; NeoForge is told when it asks ({@code RegisterRenderers}). */
public final class EntityRendererRegistry {
	/** One thing and how it is drawn. */
	public record Entry<E extends Entity>(EntityType<? extends E> type, EntityRendererProvider<E> provider) {
	}

	private static final List<Entry<?>> ENTRIES = new ArrayList<>();

	private EntityRendererRegistry() {
	}

	/** How a thing is drawn. */
	public static synchronized <E extends Entity> void register(final EntityType<? extends E> type, final EntityRendererProvider<E> provider) {
		ENTRIES.add(new Entry<>(type, provider));
	}

	/** Every thing noted. */
	public static synchronized List<Entry<?>> entries() {
		return List.copyOf(ENTRIES);
	}
}
