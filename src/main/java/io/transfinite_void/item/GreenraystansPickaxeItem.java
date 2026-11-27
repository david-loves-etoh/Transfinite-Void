package io.transfinite_void.item;

import io.transfinite_void.util.AutoSmelt;
import io.transfinite_void.util.EnchantBaking;
import io.transfinite_void.util.GearTooltip;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 绿晶镐 / Greenraystans Pickaxe — unbreakable, mining level 8, three times the stardust pickaxe's speed
 * (54.0 -&gt; 162.0), with a built-in Fortune V that applies to every block including netherite-tier ores, plus
 * auto-smelting of everything it breaks.
 */
public class GreenraystansPickaxeItem extends PickaxeItem {
	public static final int BUILT_IN_FORTUNE = 5;
	public static final int MINING_LEVEL = 8;

	public GreenraystansPickaxeItem(Tier tier, Item.Properties properties) {
		super(tier, properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot,
			boolean selected) {
		EnchantBaking.apply(stack, level, Enchantments.FORTUNE, BUILT_IN_FORTUNE);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		// Runs before the loot table is rolled, so both Fortune V and the auto-smelt flag are in place for this block.
		EnchantBaking.apply(stack, level, Enchantments.FORTUNE, BUILT_IN_FORTUNE);
		AutoSmelt.begin(level);

		return super.mineBlock(stack, level, state, pos, entity);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		GearTooltip.enchantment(tooltip, Enchantments.FORTUNE, BUILT_IN_FORTUNE);
		GearTooltip.unbreakable(tooltip);
		GearTooltip.header(tooltip, "mainhand");
		GearTooltip.baseStat(tooltip, Attributes.ATTACK_DAMAGE, GearTooltip.attackDamage(stack));
		GearTooltip.ability(tooltip, "tooltip.transfinite_void.auto_smelt");
		GearTooltip.baseStat(tooltip, Attributes.ATTACK_SPEED, GearTooltip.attackSpeed(stack));
		super.appendHoverText(stack, context, tooltip, flag);
	}
}
