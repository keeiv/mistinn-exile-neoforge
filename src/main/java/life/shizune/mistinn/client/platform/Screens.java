package life.shizune.mistinn.client.platform;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/**
 * A screen's widgets, while it is being set up: changing one changes it on the screen, and adding one adds it there.
 * The setting up in hand (NeoForge's {@code ScreenEvent.Init.Post}) is held while {@link ScreenEvents#AFTER_INIT} runs.
 */
public final class Screens {
	private static @Nullable Screen screen;
	private static @Nullable List<GuiEventListener> listeners;
	private static @Nullable Consumer<GuiEventListener> add;

	private Screens() {
	}

	/** Holds the screen being set up, its widgets and how to add one; null lets it go. */
	public static void setUp(final @Nullable Screen current, final @Nullable List<GuiEventListener> all, final @Nullable Consumer<GuiEventListener> adder) {
		screen = current;
		listeners = all;
		add = adder;
	}

	/** The screen's widgets. */
	public static List<AbstractWidget> getWidgets(final Screen of) {
		List<AbstractWidget> widgets = new ArrayList<>();
		if (of == screen && listeners != null) {
			for (GuiEventListener listener : listeners) {
				if (listener instanceof AbstractWidget widget) {
					widgets.add(widget);
				}
			}
		}
		Consumer<GuiEventListener> adder = of == screen ? add : null;
		return new AbstractList<>() {
			@Override
			public AbstractWidget get(final int index) {
				return widgets.get(index);
			}

			@Override
			public int size() {
				return widgets.size();
			}

			@Override
			public void add(final int index, final AbstractWidget widget) {
				if (adder == null) {
					throw new IllegalStateException("widgets can only be added while the screen is set up");
				}
				adder.accept(widget);
				widgets.add(index, widget);
			}
		};
	}
}
