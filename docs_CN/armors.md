# 盔甲 / Armour

材料见 [ores.md](ores.md)。每一件都遵循项目统一的[词缀格式](../README_CN.md)，HUD 血条/护甲条见
[README](../README_CN.md) 中的对应小节。

## 钛 Titanium

| 内容 | 说明 |
|---|---|
| 钛头盔 `titanium_helmet` | +12 护甲值，+2 盔甲韧性，114514 耐久，穿戴时水下呼吸 I + 生命提升 II。 |
| 钛胸甲 `titanium_chestplate` | +15 护甲值，+3 盔甲韧性，214719 耐久，穿戴时生命恢复 II + 抗性提升 II + 饱和 I。 |
| 钛护腿 `titanium_leggings` | +13 护甲值，+2.5 盔甲韧性，188888 耐久，穿戴时飞升 I + 跳跃提升 II。 |
| 钛靴子 `titanium_boots` | +11 护甲值，+1.5 盔甲韧性，99999 耐久（设计未指定），穿戴时速度 II。 |

## 蓝曜石 Cyanisidian

| 内容 | 说明 |
|---|---|
| 蓝曜头盔 `cyanisidian_helmet` | +15 护甲值，+2 盔甲韧性，+1 击退抗性，+1 最大生命值，1,000,000 耐久，自带耐久 V。 |
| 蓝曜胸甲 `cyanisidian_chestplate` | +20 护甲值，+3 盔甲韧性，+1.5 击退抗性，+2 最大生命值，2,000,000 耐久，自带耐久 V，穿戴时飞升 III + 生命提升 III。 |
| 蓝曜护腿 `cyanisidian_leggings` | +17 护甲值，+2.5 盔甲韧性，+1.2 击退抗性，+1 最大生命值，1,000,000 耐久，自带耐久 V。 |
| 蓝曜靴子 `cyanisidian_boots` | +10 护甲值，+2 盔甲韧性，+1 击退抗性，+0.4 移动速度，+0.2 跳跃高度，1,000,000 耐久，自带耐久 V。 |

## 星陨 Stardust

| 内容 | 说明 |
|---|---|
| 星陨头盔 `stardust_helmet` | 无法破坏。+25 护甲值，+5 盔甲韧性，+5 最大生命值，+3 魔法/真实伤害减免。穿戴：水下呼吸 III、急迫 III。 |
| 星陨胸甲 `stardust_chestplate` | 无法破坏。+50 护甲值，+9 盔甲韧性，+10 最大生命值，+6 魔法/真实伤害减免。穿戴：村庄英雄 III、飞升 V、生命提升 III、生命恢复 III。 |
| 星陨护腿 `stardust_leggings` | 无法破坏。+30 护甲值，+6 盔甲韧性，+8 最大生命值，+4 魔法/真实伤害减免。穿戴：跳跃提升 IV、缓降。 |
| 星陨靴子 `stardust_boots` | 无法破坏。+20 护甲值，+4 盔甲韧性，+15 最大生命值，+1 魔法/真实伤害减免。穿戴：速度 V。 |

## 绿晶 Greenraystans

| 内容 | 说明 |
|---|---|
| 绿晶头盔 `greenraystans_helmet` | 无法破坏。+50 护甲值，+10 盔甲韧性，+10 最大生命值，+10 魔法/真实伤害减免。穿戴：水下呼吸 V、急迫 V。 |
| 绿晶胸甲 `greenraystans_chestplate` | 无法破坏。+88 护甲值，+16 盔甲韧性，+18 最大生命值，+24 魔法/真实伤害减免。穿戴：村庄英雄 III、飞升 X、生命提升 X、生命恢复 V。 |
| 绿晶护腿 `greenraystans_leggings` | 无法破坏。+60 护甲值，+6 盔甲韧性，+8 最大生命值，+4 魔法/真实伤害减免。穿戴：跳跃提升 IV、缓降。 |
| 绿晶靴子 `greenraystans_boots` | 无法破坏。+30 护甲值，+10 盔甲韧性，+30 最大生命值，+4 魔法/真实伤害减免。穿戴：速度 V。 |

## 实现笔记

* **无法破坏** 的部件使用 `unbreakable` 组件，并显式 `stacksTo(1)` —— 没有 `MAX_DAMAGE` 组件的物品否则会堆叠到 64。
* **穿戴效果** 挂在物品自身（`WornEffectsItem`），由唯一的 `GearEffectHandler` 服务端 tick 读取，因此词缀与实际行为
  不会不一致。从 tick 施加也意味着发射器 / `/item` 装备同样生效。
* **魔法，真实防御** 是本模组自己的数值，不是原版属性：穿戴的部件实现 `MagicDefenseItem`，其数值被求和后，在
  `LivingEntityMixin` 中从魔法伤害（`#minecraft:witch_resistant_to`）与 `transfinite_void:true_damage` 中扣除
  （用 thread-local 守卫以削减后的数值重入一次 `hurt`）。星陨套与绿晶套共用该接口，混穿时数值相加。
* **属性上限** —— 原版把护甲压到 30、韧性压到 20，而后期的套装远超这个值。`AttributeCaps.widen()`（两个入口点都会调用，
  通过 `RangedAttributeAccessor` mixin 改写私有的 `maxValue`）把护甲 / 韧性提到 1024、最大生命提到 100000（水晶骑士这一
  BOSS 单独就有 6666 点生命）。原版伤害公式
  仍然把**减伤**限制在 20 点护甲当量，所以更高数值属于显示/属性值。
* 蓝曜套的**自带耐久 V** 是真实的 `enchantments` 组件，由 `inventoryTick` 烘焙。
