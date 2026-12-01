package life.shizune.mistinn.platform;

import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.jspecify.annotations.Nullable;

/**
 * Something that keeps data: every thing, level, chunk and block entity, as NeoForge already makes them. The mod's code
 * asks for what is kept as it always has; this hands the asking on to NeoForge's holder underneath. Added to those
 * classes by interface injection at build time and by a mixin at run time.
 */
public interface AttachmentTarget {
	private IAttachmentHolder holder() {
		return (IAttachmentHolder) this;
	}

	/** What is kept of this kind, or null if nothing is. */
	default <A> @Nullable A getAttached(final AttachmentType<A> type) {
		return this.holder().getExistingDataOrNull(type.neo());
	}

	/** What is kept of this kind; there must be something. */
	default <A> A getAttachedOrThrow(final AttachmentType<A> type) {
		return Objects.requireNonNull(this.getAttached(type), () -> "nothing kept of " + type.identifier());
	}

	/** What is kept of this kind, or a stand-in if nothing is. */
	default <A> A getAttachedOrElse(final AttachmentType<A> type, final A otherwise) {
		A kept = this.getAttached(type);
		return kept == null ? otherwise : kept;
	}

	/** What is kept of this kind, or what a supplier gives if nothing is. */
	default <A> A getAttachedOrGet(final AttachmentType<A> type, final Supplier<A> otherwise) {
		A kept = this.getAttached(type);
		return kept == null ? otherwise.get() : kept;
	}

	/** What is kept of this kind, keeping a value first if nothing is. */
	default <A> A getAttachedOrSet(final AttachmentType<A> type, final A value) {
		A kept = this.getAttached(type);
		if (kept != null) {
			return kept;
		}
		this.setAttached(type, value);
		return value;
	}

	/** What is kept of this kind, keeping what a supplier gives first if nothing is. */
	default <A> A getAttachedOrCreate(final AttachmentType<A> type, final Supplier<A> create) {
		A kept = this.getAttached(type);
		return kept != null ? kept : this.getAttachedOrSet(type, create.get());
	}

	/** Keeps a value of this kind (null keeps none), giving back what was kept before. */
	default <A> @Nullable A setAttached(final AttachmentType<A> type, final @Nullable A value) {
		if (value == null) {
			return this.removeAttached(type);
		}
		return this.holder().setData(type.neo(), value);
	}

	/** Whether anything of this kind is kept. */
	default boolean hasAttached(final AttachmentType<?> type) {
		return this.holder().hasData(type.neo());
	}

	/** Keeps nothing of this kind any more, giving back what was. */
	default <A> @Nullable A removeAttached(final AttachmentType<A> type) {
		return this.holder().removeData(type.neo());
	}

	/** Changes what is kept of this kind by a function (given null if nothing is; null back keeps none). */
	default <A> @Nullable A modifyAttached(final AttachmentType<A> type, final UnaryOperator<@Nullable A> change) {
		A changed = change.apply(this.getAttached(type));
		this.setAttached(type, changed);
		return changed;
	}
}
