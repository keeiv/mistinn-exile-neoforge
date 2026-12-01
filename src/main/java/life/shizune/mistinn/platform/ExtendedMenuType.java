package life.shizune.mistinn.platform;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.IContainerFactory;

/** A menu that opens on the client with data from the server, read as the codec writes it. */
public class ExtendedMenuType<T extends AbstractContainerMenu, D> extends MenuType<T> {
	private final StreamCodec<? super RegistryFriendlyByteBuf, D> codec;

	public ExtendedMenuType(final ExtendedFactory<T, D> factory, final StreamCodec<? super RegistryFriendlyByteBuf, D> codec) {
		super((IContainerFactory<T>) (id, inventory, buf) -> factory.create(id, inventory, codec.decode(buf)), FeatureFlags.VANILLA_SET);
		this.codec = codec;
	}

	/** How its data is written. */
	public StreamCodec<? super RegistryFriendlyByteBuf, D> getStreamCodec() {
		return this.codec;
	}

	/** Makes the menu from its data. */
	@FunctionalInterface
	public interface ExtendedFactory<T extends AbstractContainerMenu, D> {
		T create(int id, Inventory inventory, D data);
	}
}
