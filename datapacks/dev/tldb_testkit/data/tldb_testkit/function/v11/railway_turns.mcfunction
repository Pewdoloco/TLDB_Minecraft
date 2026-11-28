execute if entity @s[type=minecraft:player] in minecraft:overworld positioned 1200.0 236 1200.0 if loaded ~ ~ ~ if loaded ~99 ~ ~31 run function tldb_testkit:v11/scene/railway_turns
execute if entity @s[type=minecraft:player] in minecraft:overworld positioned 1200 236 1200 unless loaded ~ ~ ~ run tellraw @s {"text":"Сначала запусти /function tldb_testkit:v11/prepare.","color":"yellow"}
execute if entity @s[type=minecraft:player] in minecraft:overworld positioned 1200 236 1200 if loaded ~ ~ ~ unless loaded ~99 ~ ~31 run tellraw @s {"text":"Подожди, пока загрузится полигон.","color":"yellow"}
