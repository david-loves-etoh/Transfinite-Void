package io.transfinite_void.item;

/**
 * Armour that carries the mod's own "魔法，真实防御" value: a flat reduction applied to magic damage and to
 * {@code transfinite_void:true_damage} (see {@code LivingEntityMixin}).
 */
public interface MagicDefenseItem {
	int magicDefense();
}
