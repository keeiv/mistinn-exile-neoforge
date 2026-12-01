package life.shizune.mistinn.client.platform;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

/** The name of one piece of the mod's own data carried on a render state, as NeoForge's render data keys. */
public final class RenderStateDataKey<T> {
	private static final AtomicInteger COUNT = new AtomicInteger();

	private final ContextKey<T> key;
	private final Supplier<String> name;

	private RenderStateDataKey(final Supplier<String> name) {
		this.name = name;
		this.key = new ContextKey<>(Identifier.fromNamespaceAndPath("mistinn", "render_data_" + COUNT.incrementAndGet()));
	}

	/** A key, named for debugging. */
	public static <T> RenderStateDataKey<T> create(final Supplier<String> name) {
		return new RenderStateDataKey<>(name);
	}

	/** A key. */
	public static <T> RenderStateDataKey<T> create() {
		return new RenderStateDataKey<>(() -> "unnamed");
	}

	/** NeoForge's key behind it. */
	public ContextKey<T> key() {
		return this.key;
	}

	@Override
	public String toString() {
		return "RenderStateDataKey[" + this.name.get() + "]";
	}
}
