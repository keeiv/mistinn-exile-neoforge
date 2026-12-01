package life.shizune.mistinn.client.platform;

import java.util.List;
import life.shizune.mistinn.platform.Event;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** The lines under a thing's name, to add to. */
@FunctionalInterface
public interface ItemTooltipCallback {
	/** Its listeners. */
	Event<ItemTooltipCallback> EVENT = new Event<>();

	void getTooltip(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines);
}
