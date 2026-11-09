# Крепкая порода: Кирка мастера глубин, каменная, железная, алмазная и незеритовая кирки; над хотбаром —
# Y блока под прицелом, порода ли он и множитель скорости (на дне Y −64 — меньше всего).
# Сравни копание на Y ~60 и на Y −60. Выключить строку: /function tldb_testkit:rock_test_off
# Повторно кирка мастера не выдаётся (уникальная) — сброс: /scoreboard players reset * tldb.unique
loot give @s loot tldb:unique/depth_pick
give @s minecraft:stone_pickaxe
give @s minecraft:iron_pickaxe
give @s minecraft:diamond_pickaxe
give @s minecraft:netherite_pickaxe
tag @s add tldb.dbg_rock
