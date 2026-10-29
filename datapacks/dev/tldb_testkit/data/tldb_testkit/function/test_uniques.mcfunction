# Проверка находок пункта 8. Площадка у 0 −50 0 (глубина) и 0 100 0. Сначала сброс учёта уникальных.
scoreboard objectives add tk_u dummy
scoreboard players reset * tldb.unique
forceload add 0 0
fill -2 -51 -2 2 -51 2 minecraft:barrier
fill -2 -50 -2 2 -46 2 minecraft:air
kill @e[type=item]
# 1) топор дважды — второй не должен выпасть
execute positioned 0 -50 0 run loot spawn 0 -50 0 loot tldb:unique/king_axe
execute positioned 0 -50 0 run loot spawn 0 -50 0 loot tldb:unique/king_axe
# 2) летопись и карта
execute positioned 0 -50 0 run loot spawn 0 -50 0 loot tldb:finds/chronicle
execute positioned 0 -50 0 run loot spawn 0 -50 0 loot tldb:finds/gate_map
