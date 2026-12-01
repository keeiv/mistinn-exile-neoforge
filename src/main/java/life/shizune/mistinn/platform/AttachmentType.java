package life.shizune.mistinn.platform;

import net.minecraft.resources.Identifier;

/**
 * One kind of data kept on a thing, a level, a chunk or a block entity: the mod's name for it, standing for NeoForge's
 * own attachment type, which does the keeping, the saving and the telling of clients.
 */
public final class AttachmentType<A> {
	private final Identifier identifier;
	private final net.neoforged.neoforge.attachment.AttachmentType<A> neo;
	private final boolean persistent;
	private final boolean copyOnDeath;

	AttachmentType(final Identifier identifier, final net.neoforged.neoforge.attachment.AttachmentType<A> neo, final boolean persistent,
		final boolean copyOnDeath) {
		this.identifier = identifier;
		this.neo = neo;
		this.persistent = persistent;
		this.copyOnDeath = copyOnDeath;
	}

	/** Its name. */
	public Identifier identifier() {
		return this.identifier;
	}

	/** Whether it is saved with what it is kept on. */
	public boolean isPersistent() {
		return this.persistent;
	}

	/** Whether a player's new body keeps it after death. */
	public boolean copiesOnDeath() {
		return this.copyOnDeath;
	}

	/** NeoForge's own type behind it. */
	public net.neoforged.neoforge.attachment.AttachmentType<A> neo() {
		return this.neo;
	}

	@Override
	public String toString() {
		return "AttachmentType[" + this.identifier + "]";
	}
}
