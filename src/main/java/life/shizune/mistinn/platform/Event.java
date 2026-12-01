package life.shizune.mistinn.platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;

/**
 * A list of listeners for one happening, in phases: the mod's code adds listeners as it always has, and the NeoForge
 * side calls them in order when the happening comes. A phase put before another has all its listeners called first;
 * listeners added without a phase share {@link #DEFAULT_PHASE}.
 *
 * <p>Listeners are added while the game starts and read every time the happening comes, so reading takes a snapshot
 * and never a lock.
 */
public final class Event<T> {
	/** The phase of every listener added without one. */
	public static final Identifier DEFAULT_PHASE = Identifier.fromNamespaceAndPath("mistinn", "default");

	private final Map<Identifier, List<T>> phases = new LinkedHashMap<>();
	private final Map<Identifier, List<Identifier>> after = new HashMap<>();
	private volatile List<T> ordered = List.of();

	public Event() {
		this.phases.put(DEFAULT_PHASE, new ArrayList<>());
	}

	/** Adds a listener in the default phase. */
	public void register(final T listener) {
		this.register(DEFAULT_PHASE, listener);
	}

	/** Adds a listener in a phase. */
	public synchronized void register(final Identifier phase, final T listener) {
		this.phases.computeIfAbsent(phase, key -> new ArrayList<>()).add(listener);
		this.reorder();
	}

	/** Has every listener of the first phase called before any of the second. */
	public synchronized void addPhaseOrdering(final Identifier first, final Identifier second) {
		this.phases.computeIfAbsent(first, key -> new ArrayList<>());
		this.phases.computeIfAbsent(second, key -> new ArrayList<>());
		this.after.computeIfAbsent(second, key -> new ArrayList<>()).add(first);
		this.reorder();
	}

	/** Every listener, in the order they are to be called. */
	public List<T> listeners() {
		return this.ordered;
	}

	/** Whether nobody listens, so the caller can skip the work of building what listeners are given. */
	public boolean isEmpty() {
		return this.ordered.isEmpty();
	}

	private void reorder() {
		List<Identifier> order = new ArrayList<>();
		for (Identifier phase : this.phases.keySet()) {
			this.visit(phase, order, new ArrayList<>());
		}
		List<T> all = new ArrayList<>();
		for (Identifier phase : order) {
			all.addAll(this.phases.get(phase));
		}
		this.ordered = List.copyOf(all);
	}

	private void visit(final Identifier phase, final List<Identifier> order, final List<Identifier> path) {
		if (order.contains(phase) || path.contains(phase)) {
			return;
		}
		path.add(phase);
		for (Identifier before : this.after.getOrDefault(phase, List.of())) {
			this.visit(before, order, path);
		}
		order.add(phase);
	}
}
