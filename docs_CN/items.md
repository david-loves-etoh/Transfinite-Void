# 物品 / Items

## 万神殿 `pantheon`

对着祭坛方块右键，召唤其主宰：铁块 → 铁傀儡（飞升 X，10:00）、凋灵骷髅头 → 凋灵（飞升 V，10:00）、龙首 → 末影龙
（飞升 VI，6:06）、钛块 → 机械巨人、蓝曜块 → 水晶战马（连带水晶骑士）—— 后两个非原版 BOSS **不附带飞升**。默认不消耗
（`PantheonItem.CONSUME_ON_USE`）。

## 高维怀表 `pocket_watch`

无法破坏。右键暂停时间 —— 服务器上所有非玩家实体停止 tick，同时关闭昼夜循环 —— 再次右键恢复。持有者死亡或掉线时
也会自动恢复。无配方，仅创造模式获取。

实现：`TimeStop` 保存所有者与之前的 `daylightCycle` 游戏规则值，`ServerLevelMixin` 在生效期间跳过该维度所有非玩家实体的
tick（`tickNonPassenger` / `tickPassenger`）。只在 `Entity#tick` 上冻结是不够的：`LivingEntity#tick` 是先跑 AI 再调用
`super.tick()`，而且每个实体类都重写了 `tick()`。

## 新的开始 / A New Beginning

当玩家的背包（含盔甲槽）里集齐全部钛制部件时获得一次。

## 创造菜单

`transfinite_void:materials`（超限虚空-材料）包含全部矿石 / 锭 / 块 / 板 / 棍 / 核心 / 粒 / 碎片。

`transfinite_void:equipment`（超限虚空-装备）以两件手持道具开头（万神殿、高维怀表），随后列出所有工具、武器与盔甲部件。

药水不在上述任一菜单 —— 原版的「食物与饮品」会根据药水注册表自动生成（见 [potions.md](potions.md)）。矿域传送门方块
完全没有物品形态（见 [dimensions.md](dimensions.md)）。
