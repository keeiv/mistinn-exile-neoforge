package life.shizune.mistinn.platform;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

/**
 * Makes and registers the kinds of data kept on things, levels and chunks. Each is registered as it is declared, so
 * every class that declares one is loaded while the game registers (see {@code life.shizune.mistinn.neoforge}).
 */
public final class AttachmentRegistry {
	/** Every kind made. */
	private static final List<AttachmentType<?>> ALL = new CopyOnWriteArrayList<>();

	private AttachmentRegistry() {
	}

	/** Every kind made. */
	public static List<AttachmentType<?>> all() {
		return ALL;
	}

	/** A builder for one kind. */
	public static <A> Builder<A> builder() {
		return new Builder<>();
	}

	/** A kind made as the consumer sets up its builder, and registered under a name. */
	public static <A> AttachmentType<A> create(final Identifier id, final Consumer<Builder<A>> setup) {
		Builder<A> builder = new Builder<>();
		setup.accept(builder);
		return builder.buildAndRegister(id);
	}

	/** A kind neither saved nor told to anyone, registered under a name. */
	public static <A> AttachmentType<A> create(final Identifier id) {
		return AttachmentRegistry.<A>builder().buildAndRegister(id);
	}

	/** A kind saved with what it is kept on, told to nobody. */
	public static <A> AttachmentType<A> createPersistent(final Identifier id, final Codec<A> codec) {
		return AttachmentRegistry.<A>builder().persistent(codec).buildAndRegister(id);
	}

	/** How a kind is kept: saved or not, told to whom, carried over death, and what it starts as. */
	public static final class Builder<A> {
		private @Nullable Codec<A> codec;
		private @Nullable StreamCodec<? super RegistryFriendlyByteBuf, A> sync;
		private @Nullable AttachmentSyncPredicate syncTo;
		private boolean copyOnDeath;
		private @Nullable Supplier<A> initializer;

		private Builder() {
		}

		/** Saved with what it is kept on. */
		public Builder<A> persistent(final Codec<A> codec) {
			this.codec = codec;
			return this;
		}

		/** Carried over to a player's new body after death. */
		public Builder<A> copyOnDeath() {
			this.copyOnDeath = true;
			return this;
		}

		/** What it starts as, where something asks for it to be made. */
		public Builder<A> initializer(final Supplier<A> initializer) {
			this.initializer = initializer;
			return this;
		}

		/** Told to the players the predicate lets through, as the codec writes it. */
		public Builder<A> syncWith(final StreamCodec<? super RegistryFriendlyByteBuf, A> codec, final AttachmentSyncPredicate to) {
			this.sync = codec;
			this.syncTo = to;
			return this;
		}

		/** Makes it, and registers it under a name. */
		public AttachmentType<A> buildAndRegister(final Identifier id) {
			Supplier<A> start = this.initializer;
			net.neoforged.neoforge.attachment.AttachmentType.Builder<A> neo =
				net.neoforged.neoforge.attachment.AttachmentType.builder(() -> start == null ? null : start.get());
			if (this.codec != null) {
				neo.serialize(this.codec.fieldOf("value"));
			}
			// NeoForge carries over death only what it can save; what it cannot is carried by hand (see the platform's bridge)
			if (this.copyOnDeath && this.codec != null) {
				neo.copyOnDeath();
			}
			if (this.sync != null && this.syncTo != null) {
				neo.sync(this.syncTo.test(), this.sync);
			}
			net.neoforged.neoforge.attachment.AttachmentType<A> built = neo.build();
			Registry.register(NeoForgeRegistries.ATTACHMENT_TYPES, id, built);
			AttachmentType<A> type = new AttachmentType<>(id, built, this.codec != null, this.copyOnDeath);
			ALL.add(type);
			return type;
		}
	}
}
