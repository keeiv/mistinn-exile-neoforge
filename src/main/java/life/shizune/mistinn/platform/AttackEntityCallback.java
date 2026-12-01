package life.shizune.mistinn.platform;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;

/** A player striking a thing: anything but PASS stops the blow. */
@FunctionalInterface
public interface AttackEntityCallback {
	/** Its listeners. */
	Event<AttackEntityCallback> EVENT = new Event<>();

	InteractionResult interact(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hit);
}
