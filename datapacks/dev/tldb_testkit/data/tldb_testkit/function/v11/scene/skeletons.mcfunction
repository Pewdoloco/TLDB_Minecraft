function tldb_testkit:v11/scene/base
fill ~11 ~1 ~2 ~16 ~3 ~2 minecraft:stone_bricks
tp @s ~13.5 ~1 ~1.5 0 0
fill ~8 ~1 ~20 ~18 ~3 ~20 minecraft:glass
fill ~8 ~1 ~15 ~9 ~3 ~17 minecraft:stone
fill ~17 ~1 ~15 ~18 ~3 ~17 minecraft:stone
fill ~8 ~1 ~20 ~8 ~3 ~24 minecraft:glass
fill ~18 ~1 ~20 ~18 ~3 ~24 minecraft:glass
summon minecraft:skeleton ~12.5 ~1 ~18.5 {PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.skeleton_squad"],HandItems:[{id:"minecraft:bow",count:1},{}],HandDropChances:[0.0f,0.0f],ArmorItems:[{},{},{},{id:"minecraft:stone_button",count:1}],ArmorDropChances:[0.0f,0.0f,0.0f,0.0f]}
summon minecraft:skeleton ~13.5 ~1 ~18.5 {PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.skeleton_squad"],HandItems:[{id:"minecraft:bow",count:1},{}],HandDropChances:[0.0f,0.0f],ArmorItems:[{},{},{},{id:"minecraft:stone_button",count:1}],ArmorDropChances:[0.0f,0.0f,0.0f,0.0f]}
summon minecraft:skeleton ~14.5 ~1 ~18.5 {PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.skeleton_squad"],HandItems:[{id:"minecraft:bow",count:1},{}],HandDropChances:[0.0f,0.0f],ArmorItems:[{},{},{},{id:"minecraft:stone_button",count:1}],ArmorDropChances:[0.0f,0.0f,0.0f,0.0f]}
summon minecraft:skeleton ~15.5 ~1 ~18.5 {PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.skeleton_squad"],HandItems:[{id:"minecraft:bow",count:1},{}],HandDropChances:[0.0f,0.0f],ArmorItems:[{},{},{},{id:"minecraft:stone_button",count:1}],ArmorDropChances:[0.0f,0.0f,0.0f,0.0f]}
give @s minecraft:shield[minecraft:custom_data={tldb_test11:1b}] 1
tag @s add tldb.dbg_squads_arena
tellraw @s {"text":"В выживании выгляни из-за стены и оставайся у края: на короткой дистанции скелеты Enhanced AI отходят. Над хотбаром видно, сколько выбрали тебя целью. Стрелы этих четырёх скелетов не ранят игроков.","color":"gray"}
tellraw @s {"text":"Естественные отряды проверяй ночью на поверхности вдали от полигона. /function tldb_testkit:v11/squads включает наблюдение до squads_off.","color":"gray"}
