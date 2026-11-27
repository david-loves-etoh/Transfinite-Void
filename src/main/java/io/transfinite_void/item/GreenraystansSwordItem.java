package io.transfinite_void.item;

import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.registry.ModEffects;
import io.transfinite_void.util.ComboDamage;
import io.transfinite_void.util.GearTooltip;
import io.transfinite_void.util.TransfiniteDamage;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 绿晶剑 / Greenraystans Sword — unbreakable. 60 attack damage with the attack cooldown of a netherite sword divided by
 * five (4.0 + 4.0 = 8 attacks per second), 30 extra points of true damage, a 15% recursive double-damage combo, and on
 * every hit: Poison III / Wither III / Bleeding III for one minute, one tick of Instant Damage III, plus a permanent
 * -1 to the target's maximum health.
 */
public class GreenraystansSwordItem extends SwordItem {
	/** The weapon's listed attack damage, used as the base of the combo chain. */
	public static final float ATTACK_DAMAGE = 60.0F;
	public static final float TRUE_DAMAGE = 30.0F;
	public static final float COMBO_CHANCE = 0.15F;

	public static final int DEBUFF_DURATION = 1200;
	public static final int DEBUFF_AMPLIFIER = 2;
	/** Instant Damage III: one tick, i.e. 0.05 s. */
	public static final int INSTANT_DURATION = 1;

	/** Every hit lowers the target's maximum health by this much (no cap — 存在抹除 keeps erasing). */
	public static final double MAX_HEALTH_DRAIN = 1.0D;
	private static final String DRAIN_PREFIX = "greenraystans_drain_";

	public GreenraystansSwordItem(Tier tier, Item.Properties properties) {
		super(tier, properties);
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.postHurtEnemy(stack, target, attacker);

		if (!(attacker.level() instanceof ServerLevel serverLevel) || !target.isAlive()) {
			return;
		}

		target.hurt(TransfiniteDamage.trueDamage(serverLevel, attacker), TRUE_DAMAGE);
		applyDebuffs(target);
		drainMaxHealth(target);

		if (target.isAlive()) {
			ComboDamage.tryCombo(serverLevel, target, attacker, ATTACK_DAMAGE * 2.0F, 1, COMBO_CHANCE);
		}
	}

	private static void applyDebuffs(LivingEntity target) {
		target.addEffect(new MobEffectInstance(MobEffects.POISON, DEBUFF_DURATION, DEBUFF_AMPLIFIER, false, true, true));
		target.addEffect(new MobEffectInstance(MobEffects.WITHER, DEBUFF_DURATION, DEBUFF_AMPLIFIER, false, true, true));
		target.addEffect(new MobEffectInstance(ModEffects.BLEEDING, DEBUFF_DURATION, DEBUFF_AMPLIFIER, false, true, true));
		target.addEffect(new MobEffectInstance(MobEffects.HARM, INSTANT_DURATION, DEBUFF_AMPLIFIER, false, false, true));
	}

	private static void drainMaxHealth(LivingEntity target) {
		AttributeInstance maxHealth = target.getAttribute(Attributes.MAX_HEALTH);

		if (maxHealth == null) {
			return;
		}

		long applied = maxHealth.getModifiers().stream()
				.filter(modifier -> modifier.id().getNamespace().equals(TransfiniteVoid.MOD_ID)
						&& modifier.id().getPath().startsWith(DRAIN_PREFIX))
				.count();

		maxHealth.addTransientModifier(new AttributeModifier(
				TransfiniteVoid.id(DRAIN_PREFIX + applied), -MAX_HEALTH_DRAIN,
				AttributeModifier.Operation.ADD_VALUE));
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		GearTooltip.unbreakable(tooltip);
		GearTooltip.header(tooltip, "mainhand");
		GearTooltip.baseStat(tooltip, Attributes.ATTACK_DAMAGE, GearTooltip.attackDamage(stack));
		GearTooltip.customStat(tooltip, "stat.transfinite_void.true_damage", TRUE_DAMAGE);
		GearTooltip.special(tooltip, "tooltip.transfinite_void.existence_erasure",
				GearTooltip.quantity(MAX_HEALTH_DRAIN));
		GearTooltip.ability(tooltip, "tooltip.transfinite_void.combo_line",
				Math.round(COMBO_CHANCE * 100.0F), Math.round(COMBO_CHANCE * 100.0F));

		int minutes = DEBUFF_DURATION / 1200;

		GearTooltip.ability(tooltip, "tooltip.transfinite_void.greenraystans_hit", minutes, minutes, minutes);
		GearTooltip.baseStat(tooltip, Attributes.ATTACK_SPEED, GearTooltip.attackSpeed(stack));
		super.appendHoverText(stack, context, tooltip, flag);
	}
}
