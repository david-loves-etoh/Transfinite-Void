package io.transfinite_void.item;

import io.transfinite_void.TransfiniteVoid;
import io.transfinite_void.registry.ModEffects;
import io.transfinite_void.util.GearTooltip;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.List;
import java.util.function.Function;

/**
 * 绿晶甲 / Greenraystans armour — unbreakable, carrying per-piece armour / toughness / max-health modifiers plus the
 * mod's own "魔法，真实防御" value ({@link MagicDefenseItem}).
 */
public class GreenraystansArmorItem extends ArmorItem implements WornEffectsItem, MagicDefenseItem {
	private final Stats stats;
	private final List<WornEffect> wornEffects;
	private final ItemAttributeModifiers modifiers;

	public GreenraystansArmorItem(Holder<ArmorMaterial> material, ArmorItem.Type type, Stats stats,
			List<WornEffect> wornEffects, Item.Properties properties) {
		super(material, type, properties.attributes(buildModifiers(type, stats)));
		this.stats = stats;
		this.wornEffects = List.copyOf(wornEffects);
		this.modifiers = buildModifiers(type, stats);
	}

	@Override
	public ItemAttributeModifiers getDefaultAttributeModifiers() {
		return this.modifiers;
	}

	@Override
	public List<WornEffect> wornEffects() {
		return this.wornEffects;
	}

	@Override
	public int magicDefense() {
		return this.stats.magicDefense();
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		GearTooltip.unbreakable(tooltip);
		GearTooltip.armorHeader(tooltip, this.getType());
		GearTooltip.attribute(tooltip, Attributes.ARMOR, this.stats.armor());
		GearTooltip.attribute(tooltip, Attributes.ARMOR_TOUGHNESS, this.stats.toughness());
		GearTooltip.attribute(tooltip, Attributes.MAX_HEALTH, this.stats.maxHealth());
		GearTooltip.customBonus(tooltip, "stat.transfinite_void.magic_defense", this.stats.magicDefense());
		GearTooltip.effects(tooltip, this.wornEffects);
		super.appendHoverText(stack, context, tooltip, flag);
	}

	private static ItemAttributeModifiers buildModifiers(ArmorItem.Type type, Stats stats) {
		EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(type.getSlot());
		ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();

		add(builder, slot, type, Attributes.ARMOR, "armor", stats.armor());
		add(builder, slot, type, Attributes.ARMOR_TOUGHNESS, "toughness", stats.toughness());
		add(builder, slot, type, Attributes.MAX_HEALTH, "health", stats.maxHealth());

		return builder.build().withTooltip(false);
	}

	private static void add(ItemAttributeModifiers.Builder builder, EquipmentSlotGroup slot, ArmorItem.Type type,
			Holder<Attribute> attribute, String suffix, float amount) {
		if (amount == 0.0F) {
			return;
		}

		builder.add(attribute,
				new AttributeModifier(TransfiniteVoid.id("greenraystans_" + type.getName() + "_" + suffix), amount,
						AttributeModifier.Operation.ADD_VALUE),
				slot);
	}

	/** armour, toughness, max health, magic / true defence. */
	public record Stats(float armor, float toughness, float maxHealth, int magicDefense) {
	}

	/** 绿晶头盔: +50 armour, +10 toughness, +10 max health, +10 magic defence, 水下呼吸 V + 急迫 V. */
	public static Function<Item.Properties, GreenraystansArmorItem> helmet(Holder<ArmorMaterial> material) {
		return properties -> new GreenraystansArmorItem(material, ArmorItem.Type.HELMET,
				new Stats(50.0F, 10.0F, 10.0F, 10),
				List.of(new WornEffect(MobEffects.WATER_BREATHING, 5), new WornEffect(MobEffects.DIG_SPEED, 5)),
				properties);
	}

	/** 绿晶胸甲: +88 armour, +16 toughness, +18 max health, +24 magic defence, 村庄英雄 III + 飞升 X + 生命提升 X + 生命恢复 V. */
	public static Function<Item.Properties, GreenraystansArmorItem> chestplate(Holder<ArmorMaterial> material) {
		return properties -> new GreenraystansArmorItem(material, ArmorItem.Type.CHESTPLATE,
				new Stats(88.0F, 16.0F, 18.0F, 24),
				List.of(new WornEffect(MobEffects.HERO_OF_THE_VILLAGE, 3), new WornEffect(ModEffects.ASCENSION, 10),
						new WornEffect(MobEffects.HEALTH_BOOST, 10), new WornEffect(MobEffects.REGENERATION, 5)),
				properties);
	}

	/** 绿晶护腿: +60 armour, +6 toughness, +8 max health, +4 magic defence, 跳跃提升 IV + 缓降. */
	public static Function<Item.Properties, GreenraystansArmorItem> leggings(Holder<ArmorMaterial> material) {
		return properties -> new GreenraystansArmorItem(material, ArmorItem.Type.LEGGINGS,
				new Stats(60.0F, 6.0F, 8.0F, 4),
				List.of(new WornEffect(MobEffects.JUMP, 4), new WornEffect(MobEffects.SLOW_FALLING, 1)),
				properties);
	}

	/** 绿晶靴子: +30 armour, +10 toughness, +30 max health, +4 magic defence, 速度 V. */
	public static Function<Item.Properties, GreenraystansArmorItem> boots(Holder<ArmorMaterial> material) {
		return properties -> new GreenraystansArmorItem(material, ArmorItem.Type.BOOTS,
				new Stats(30.0F, 10.0F, 30.0F, 4),
				List.of(new WornEffect(MobEffects.MOVEMENT_SPEED, 5)),
				properties);
	}
}
