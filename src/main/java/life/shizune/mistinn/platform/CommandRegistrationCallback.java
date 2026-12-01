package life.shizune.mistinn.platform;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** The server's commands being put together. */
@FunctionalInterface
public interface CommandRegistrationCallback {
	/** Its listeners. */
	Event<CommandRegistrationCallback> EVENT = new Event<>();

	void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, Commands.CommandSelection selection);
}
