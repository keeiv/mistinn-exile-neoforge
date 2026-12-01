package life.shizune.mistinn.platform;

import java.util.function.BiPredicate;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.IAttachmentHolder;

/** Which players are told a kept piece of data: everyone who can see what it is kept on, or only that player. */
public final class AttachmentSyncPredicate {
	private final BiPredicate<IAttachmentHolder, ServerPlayer> test;

	private AttachmentSyncPredicate(final BiPredicate<IAttachmentHolder, ServerPlayer> test) {
		this.test = test;
	}

	/** Everyone who can see it. */
	public static AttachmentSyncPredicate all() {
		return new AttachmentSyncPredicate((holder, player) -> true);
	}

	/** Only the player it is kept on. */
	public static AttachmentSyncPredicate targetOnly() {
		return new AttachmentSyncPredicate((holder, player) -> holder == player);
	}

	/** Everyone who can see it but the player it is kept on. */
	public static AttachmentSyncPredicate allButTarget() {
		return new AttachmentSyncPredicate((holder, player) -> holder != player);
	}

	/** Whoever a test lets through. */
	public static AttachmentSyncPredicate custom(final BiPredicate<AttachmentTarget, ServerPlayer> test) {
		return new AttachmentSyncPredicate((holder, player) -> holder instanceof AttachmentTarget target && test.test(target, player));
	}

	BiPredicate<IAttachmentHolder, ServerPlayer> test() {
		return this.test;
	}
}
