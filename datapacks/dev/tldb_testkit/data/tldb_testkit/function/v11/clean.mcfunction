execute if entity @s[type=minecraft:player] in minecraft:overworld positioned 1200 236 1200 if loaded ~ ~ ~ if loaded ~99 ~ ~31 run function tldb_testkit:v11/scene/clean
execute if entity @s[type=minecraft:player] in minecraft:overworld positioned 1200 236 1200 unless loaded ~ ~ ~ run tellraw @s {"text":"Сначала выполни /function tldb_testkit:v11/prepare и дождись загрузки полигона.","color":"yellow"}
execute if entity @s[type=minecraft:player] in minecraft:overworld positioned 1200 236 1200 if loaded ~ ~ ~ unless loaded ~99 ~ ~31 run tellraw @s {"text":"Подожди, пока загрузятся все чанки полигона.","color":"yellow"}
tag @s remove tldb.dbg_squads_arena
