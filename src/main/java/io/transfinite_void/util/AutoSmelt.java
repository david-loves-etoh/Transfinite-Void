package io.transfinite_void.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * 绿晶镐的自动烧炼 / auto-smelt.
 * <p>
 * {@code Item#mineBlock} runs before the block's loot table is rolled, so the pickaxe raises a pending flag; the
 * {@code BlockMixin} then swaps every dropped stack for its furnace result while the flag is set. The flag lives in a
 * thread-local and is cleared by the mixin, by the next swing and at the end of each server tick, so a break that
 * drops nothing cannot leak it into an unrelated drop event.
 */
public final class AutoSmelt {
	private static final ThreadLocal<Boolean> PENDING = ThreadLocal.withInitial(() -> Boolean.FALSE);

	private AutoSmelt() {
	}

	public static void begin(Level level) {
		if (level instanceof ServerLevel) {
			PENDING.set(Boolean.TRUE);
		}
	}

	public static boolean isPending() {
		return PENDING.get();
	}

	public static void clear() {
		PENDING.set(Boolean.FALSE);
	}

	/**
	 * @return the furnace result for {@code stack} (scaled to the stack size), or the very same stack when there is no
	 * smelting recipe for it.
	 */
	public static ItemStack smelt(ServerLevel level, ItemStack stack) {
		if (stack.isEmpty()) {
			return stack;
		}

		SingleRecipeInput input = new SingleRecipeInput(stack.copyWithCount(1));
		Optional<RecipeHolder<SmeltingRecipe>> recipe =
				level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level);

		if (recipe.isEmpty()) {
			return stack;
		}

		HolderLookup.Provider registries = level.registryAccess();
		ItemStack result = recipe.get().value().getResultItem(registries);

		if (result.isEmpty()) {
			return stack;
		}

		return result.copyWithCount(result.getCount() * stack.getCount());
	}
}
