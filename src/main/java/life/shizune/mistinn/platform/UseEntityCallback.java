package life.shizune.mistinn.platform;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;

/** A player using a thing: anything but PASS settles it. */
@FunctionalInterface
public interface UseEntityCallback {
	/** Its listeners. */
	Event<UseEntityCallback> EVENT = new Event<>();

	InteractionResult interact(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hit);
}
