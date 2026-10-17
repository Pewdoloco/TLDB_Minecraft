# Свет остаётся, только если рядом игрок с тем же уровнем света в руке.
scoreboard players operation #m tldb.tmp = @s tldb.light
scoreboard players set #keep tldb.tmp 0
execute as @a[distance=..1,gamemode=!spectator] if score @s tldb.light = #m tldb.tmp run scoreboard players set #keep tldb.tmp 1
execute if score #keep tldb.tmp matches 1 run return 0
execute if block ~ ~ ~ minecraft:light[waterlogged=true] run setblock ~ ~ ~ minecraft:water
execute if block ~ ~ ~ minecraft:light run setblock ~ ~ ~ minecraft:air
kill @s
