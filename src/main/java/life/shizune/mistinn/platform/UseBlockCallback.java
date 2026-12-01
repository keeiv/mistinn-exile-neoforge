package life.shizune.mistinn.platform;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/** A player using a block: anything but PASS settles it. */
@FunctionalInterface
public interface UseBlockCallback {
	/** Its listeners. */
	Event<UseBlockCallback> EVENT = new Event<>();

	InteractionResult interact(Player player, Level level, InteractionHand hand, BlockHitResult hit);
}
