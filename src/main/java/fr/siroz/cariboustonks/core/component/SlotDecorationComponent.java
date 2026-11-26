package fr.siroz.cariboustonks.core.component;

import fr.siroz.cariboustonks.core.module.color.Color;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * {@code Component} to draw something on item slots (before the item is rendered).
 * Without a {@link MatcherTrait}, it applies everywhere. With one, only in the screens that match.
 * <p>
 * Two exclusive modes:
 * <ul>
 *   <li>{@link Builder#color(ColorProvider)}: the color is computed once per item instance and slot, then
 *   memoized by the system, which paints it (a filled square by default, or with {@link Builder#painter}).</li>
 *   <li>{@link Builder#decorator(SlotDecorator)}: free drawing, called on every frame, nothing memoized.</li>
 * </ul>
 */
public final class SlotDecorationComponent implements SlotComponent {
	private static final int SURFACE_COUNT = Surface.values().length;
	private static final int MIN_MEMO_SIZE = 64;

	private final @Nullable MatcherTrait trait;
	private final Set<Surface> surfaces;
	private final @Nullable SlotDecorator decorator;
	private final @Nullable ColorProvider colorProvider;
	private final @Nullable ColorPainter painter;
	private final ColorMemo[] memos = new ColorMemo[SURFACE_COUNT]; // Index = Surface.ordinal(), lazy, seulement color mode

	private SlotDecorationComponent(
			@Nullable MatcherTrait trait,
			Set<Surface> surfaces,
			@Nullable SlotDecorator decorator,
			@Nullable ColorProvider colorProvider,
			@Nullable ColorPainter painter
	) {
		this.trait = trait;
		this.surfaces = surfaces;
		this.decorator = decorator;
		this.colorProvider = colorProvider;
		this.painter = painter;
	}

	@Override
	@Nullable
	public MatcherTrait getTrait() {
		return trait;
	}

	@Override
	public boolean supports(@NonNull Surface surface) {
		return surfaces.contains(surface);
	}

	/**
	 * Free mode. The decorator, or {@code null} in color mode. Used by the system only.
	 */
	@Nullable
	public SlotDecorator decorator() {
		return decorator;
	}

	/**
	 * Color mode. The custom painter, or {@code null} for the default filled square. Used by the system only.
	 */
	@Nullable
	public ColorPainter painter() {
		return painter;
	}

	/**
	 * Color mode only, used by the system. Returns the ARGB color of the item ({@code 0} = nothing to draw),
	 * calling the provider only if the item in this slot is not the one seen last time.
	 */
	public int resolveColor(@NonNull Surface surface, @NonNull ItemStack stack, int slotIndex) {
		if (colorProvider == null) return 0;
		if (slotIndex < 0) return toArgb(colorProvider.colorFor(stack, slotIndex));

		ColorMemo memo = memos[surface.ordinal()];
		if (memo == null) {
			memo = new ColorMemo();
			memos[surface.ordinal()] = memo;
		}
		memo.ensureCapacity(slotIndex + 1);

		if (memo.stacks[slotIndex] == stack) {
			return memo.colors[slotIndex]; // 0 (donc rien) est mémorisé aussi
		}

		int argb = toArgb(colorProvider.colorFor(stack, slotIndex)); // Rien n'est gardé si ça throws
		memo.stacks[slotIndex] = stack;
		memo.colors[slotIndex] = argb;
		return argb;
	}

	public void reset() {
		Arrays.fill(memos, null);
	}

	private static int toArgb(@Nullable Color color) {
		return color == null ? 0 : color.asInt();
	}

	@NonNull
	public static Builder builder() {
		return new Builder();
	}

	@FunctionalInterface
	public interface SlotDecorator {
		void decorate(@NonNull GuiGraphicsExtractor graphics, int x, int y, @NonNull ItemStack stack, @NonNull Surface surface, int slotIndex);
	}

	@FunctionalInterface
	public interface ColorProvider {
		/**
		 * Called once per item instance in a given slot.
		 *
		 * @param stack     the ItemStack, never empty
		 * @param slotIndex the slot index in its surface (for CONTAINER: the menu slot index)
		 * @return the color, or {@code null} for no decoration on this item
		 */
		@Nullable Color colorFor(@NonNull ItemStack stack, int slotIndex);
	}

	@FunctionalInterface
	public interface ColorPainter {
		/**
		 * @param argb the memoized color, never 0
		 */
		void paint(@NonNull GuiGraphicsExtractor graphics, int x, int y, int argb);
	}

	private static final class ColorMemo {
		private ItemStack[] stacks = new ItemStack[MIN_MEMO_SIZE];
		private int[] colors = new int[MIN_MEMO_SIZE];

		private void ensureCapacity(int size) {
			if (size > stacks.length) {
				int newSize = Math.max(size, stacks.length * 2);
				stacks = Arrays.copyOf(stacks, newSize);
				colors = Arrays.copyOf(colors, newSize);
			}
		}
	}

	public static final class Builder {
		private MatcherTrait trait;
		private Set<Surface> surfaces = EnumSet.allOf(Surface.class);
		private SlotDecorator decorator;
		private ColorProvider colorProvider;
		private ColorPainter painter;

		/**
		 * Optional. Restricts to the screens that match
		 */
		public Builder trait(@Nullable MatcherTrait trait) {
			this.trait = trait;
			return this;
		}

		/**
		 * Optional. Restricts to some surfaces. Default: ALL
		 */
		public Builder surfaces(@NonNull Surface first, Surface... others) {
			this.surfaces = EnumSet.of(first);
			this.surfaces.addAll(Arrays.asList(others));
			return this;
		}

		/**
		 * Free mode. Called on every frame for every slot, nothing is memoized. Exclusive with {@link #color}
		 */
		public Builder decorator(@NonNull SlotDecorator decorator) {
			this.decorator = decorator;
			return this;
		}

		/**
		 * Memoized mode. The color is computed once per item instance and slot. Exclusive with {@link #decorator}
		 */
		public Builder color(@NonNull ColorProvider provider) {
			this.colorProvider = provider;
			return this;
		}

		/**
		 * Optional. Color mode only, how to paint the color. Default: a filled 16x16 square
		 */
		public Builder painter(@Nullable ColorPainter painter) {
			this.painter = painter;
			return this;
		}

		public @NonNull SlotDecorationComponent build() {
			if (decorator != null && colorProvider != null) {
				throw new IllegalStateException("decorator() and color() are mutually exclusive");
			}
			if (decorator == null && colorProvider == null) {
				throw new IllegalStateException("Either decorator() or color() must be set");
			}
			if (painter != null && colorProvider == null) {
				throw new IllegalStateException("painter() requires color()");
			}
			return new SlotDecorationComponent(trait, surfaces, decorator, colorProvider, painter);
		}
	}
}
