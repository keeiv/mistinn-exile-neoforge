package life.shizune.mistinn.platform;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Opens a menu of an {@link ExtendedMenuType} with its data: NeoForge asks the provider to write what the client needs,
 * and this writes the data the menu type reads. Opened through the player's usual {@code openMenu}, which a mixin sends
 * down NeoForge's way for these.
 */
public interface ExtendedMenuProvider<D> extends MenuProvider {
	/** The data the client's menu is opened with. */
	D getScreenOpeningData(ServerPlayer player);

	@Override
	@SuppressWarnings("unchecked")
	default void writeClientSideData(final ServerPlayer player, final AbstractContainerMenu menu, final RegistryFriendlyByteBuf buffer) {
		if (menu.getType() instanceof ExtendedMenuType<?, ?> type) {
			((ExtendedMenuType<?, D>) type).getStreamCodec().encode(buffer, this.getScreenOpeningData(player));
		}
	}
}
