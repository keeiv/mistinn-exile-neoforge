package life.shizune.mistinn.client.platform;

import life.shizune.mistinn.platform.Event;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Just before the player's attack goes out: a listener that answers true has taken the attack over, and the game's own
 * attack and swing do not happen. The click count is 1 on the tick the attack key goes down and 0 while it is held.
 */
@FunctionalInterface
public interface ClientPreAttackCallback {
	/** Its listeners. */
	Event<ClientPreAttackCallback> EVENT = new Event<>();

	boolean onClientPlayerPreAttack(Minecraft client, LocalPlayer player, int clickCount);
}
