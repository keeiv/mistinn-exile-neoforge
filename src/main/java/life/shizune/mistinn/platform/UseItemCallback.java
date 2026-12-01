package life.shizune.mistinn.platform;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A player using what they hold: anything but PASS settles it. */
@FunctionalInterface
public interface UseItemCallback {
	/** Its listeners. */
	Event<UseItemCallback> EVENT = new Event<>();

	InteractionResult interact(Player player, Level level, InteractionHand hand);
}
