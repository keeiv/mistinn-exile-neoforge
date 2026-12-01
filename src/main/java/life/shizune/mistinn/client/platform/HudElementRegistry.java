package life.shizune.mistinn.client.platform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * The mod's pieces of the screen, where each goes among the game's own, and the game's own it wraps. Only noted here;
 * NeoForge is told when it asks ({@code RegisterGuiLayersEvent}).
 */
public final class HudElementRegistry {
	/** How a piece is placed: over everything, under everything, beside a piece, or wrapped round one. */
	public enum Place {
		FIRST, LAST, BEFORE, AFTER, REPLACE
	}

	/** One piece placed. */
	public record Entry(Place place, @Nullable Identifier beside, Identifier id, @Nullable HudElement element,
		@Nullable Function<HudElement, HudElement> wrap) {
	}

	private static final List<Entry> ENTRIES = new ArrayList<>();

	private HudElementRegistry() {
	}

	/** Under every other piece. */
	public static synchronized void addFirst(final Identifier id, final HudElement element) {
		ENTRIES.add(new Entry(Place.FIRST, null, id, element, null));
	}

	/** Over every other piece. */
	public static synchronized void addLast(final Identifier id, final HudElement element) {
		ENTRIES.add(new Entry(Place.LAST, null, id, element, null));
	}

	/** Just under one of the game's pieces. */
	public static synchronized void attachElementBefore(final Identifier beside, final Identifier id, final HudElement element) {
		ENTRIES.add(new Entry(Place.BEFORE, beside, id, element, null));
	}

	/** Just over one of the game's pieces. */
	public static synchronized void attachElementAfter(final Identifier beside, final Identifier id, final HudElement element) {
		ENTRIES.add(new Entry(Place.AFTER, beside, id, element, null));
	}

	/** In place of one of the game's pieces, made from it. */
	public static synchronized void replaceElement(final Identifier id, final Function<HudElement, HudElement> wrap) {
		ENTRIES.add(new Entry(Place.REPLACE, null, id, null, wrap));
	}

	/** Every piece noted. */
	public static synchronized List<Entry> entries() {
		return List.copyOf(ENTRIES);
	}
}
