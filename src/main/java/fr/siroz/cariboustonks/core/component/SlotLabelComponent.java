package fr.siroz.cariboustonks.core.component;

import fr.siroz.cariboustonks.core.module.gui.SlotLabel;
import fr.siroz.cariboustonks.core.module.gui.MatcherTrait;
import fr.siroz.cariboustonks.core.module.gui.Surface;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * {@code Component} to display a short text ({@link SlotLabel}) on items. One label maximum per item.
 * Without a {@link MatcherTrait}, it applies everywhere, with one, only in the screens that match.
 * <p>
 * The provider is a pure function of the item, it is called once per {@code ItemStack} instance,
 * not on every frame.
 */
public final class SlotLabelComponent implements SlotComponent {
	private static final int SURFACE_COUNT = Surface.values().length;
	private static final int MIN_MEMO_SIZE = 64;

	private final @Nullable MatcherTrait trait;
	private final Set<Surface> surfaces;
	private final SlotLabelProvider provider;
	private final SlotMemo[] memos = new SlotMemo[SURFACE_COUNT]; // Index = Surface.ordinal(), lazy

	private SlotLabelComponent(
			@Nullable MatcherTrait trait,
			Set<Surface> surfaces,
			SlotLabelProvider provider
	) {
		this.trait = trait;
		this.surfaces = surfaces;
		this.provider = provider;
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

	public void reset() {
		Arrays.fill(memos, null);
	}

	/**
	 * Used by the system only. Returns the label of the item, calling the provider
	 * only if the item in this slot is not the one seen last time.
	 */
	@Nullable
	public SlotLabel resolve(@NonNull Surface surface, @NonNull ItemStack stack, int slotIndex) {
		if (slotIndex < 0) return provider.labelFor(stack, slotIndex);

		SlotMemo memo = memos[surface.ordinal()];
		if (memo == null) {
			memo = new SlotMemo();
			memos[surface.ordinal()] = memo;
		}
		memo.ensureCapacity(slotIndex + 1);

		if (memo.stacks[slotIndex] == stack) {
			return memo.labels[slotIndex]; // Peut-être null, "no label" est mémorisé aussi
		}

		SlotLabel label = provider.labelFor(stack, slotIndex); // Rien n'est gardé si ça throws
		memo.stacks[slotIndex] = stack;
		memo.labels[slotIndex] = label;
		return label;
	}

	@NonNull
	public static Builder builder() {
		return new Builder();
	}

	@FunctionalInterface
	public interface SlotLabelProvider {
		/**
		 * Called once per item instance in a given slot, never for an empty item.
		 *
		 * @param stack     the ItemStack, never empty
		 * @param slotIndex the slot index in its surface (for CONTAINER: the menu slot index)
		 * @return the label, or {@code null} for no label on this item
		 */
		@Nullable SlotLabel labelFor(@NonNull ItemStack stack, int slotIndex);
	}

	private static final class SlotMemo {
		private ItemStack[] stacks = new ItemStack[MIN_MEMO_SIZE];
		private SlotLabel[] labels = new SlotLabel[MIN_MEMO_SIZE];

		private void ensureCapacity(int size) {
			if (size > stacks.length) {
				int newSize = Math.max(size, stacks.length * 2);
				stacks = Arrays.copyOf(stacks, newSize);
				labels = Arrays.copyOf(labels, newSize);
			}
		}
	}

	public static final class Builder {
		private MatcherTrait trait;
		private Set<Surface> surfaces = EnumSet.allOf(Surface.class);
		private SlotLabelProvider provider;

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

		public Builder provider(@NonNull SlotLabelProvider provider) {
			this.provider = provider;
			return this;
		}

		public @NonNull SlotLabelComponent build() {
			Objects.requireNonNull(provider, "Provider must be set");
			return new SlotLabelComponent(trait, surfaces, provider);
		}
	}
}
