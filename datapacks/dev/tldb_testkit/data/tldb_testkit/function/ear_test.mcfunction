# /function tldb_testkit:ear_test — проверка «Уха глубин» (DeepEar). Стой в выживании в камне (в закрытой комнате).
# В 12 блоках к востоку вырезается ниша и в ней появляется шахтёр (зомби с киркой, флаг Enhanced AI), который чует
# тебя сквозь стены (тег tldb.dig_target) и копает к тебе. Ухо в руке — слышишь удары; над хотбаром — расстояние.
# Повтор — убрать шахтёра и выключить отладку.
execute if entity @s[tag=tldb.dbg_ear] run return run function tldb_testkit:ear_test_off
tag @s add tldb.dbg_ear
tag @s add tldb.dig_target
execute positioned ~12 ~ ~ run fill ~-1 ~ ~-1 ~1 ~1 ~1 air
summon minecraft:zombie ~12 ~ ~ {PersistenceRequired:1b,Tags:["tldb.dig_log","tldb.ear_test"],HandItems:[{},{id:"minecraft:iron_pickaxe",count:1}],NeoForgeData:{insanelib:{nbt_tags:{enhancedai:{miner_mobs:{miner:1b}}}}},active_effects:[{id:"minecraft:glowing",duration:12000,show_particles:0b}]}
loot give @s loot tldb:unique/deep_ear
tellraw @s {"text":"[отладка] Ухо глубин: шахтёр в 12 бл. к востоку копает к тебе (подсвечен). Возьми Ухо в руку. Повтор — убрать.","color":"gold"}
