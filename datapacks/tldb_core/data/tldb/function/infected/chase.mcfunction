# Горизонтальный рывок к ближайшему игроку: ~0.28 блока/тик (примерно бег игрока).
# Нормировка по max(|dx|,|dz|) вместо sqrt: по диагонали чуть быстрее, для «бега» не критично.
execute store result score @s tldb.dx run data get entity @p[gamemode=!spectator,gamemode=!creative] Pos[0] 100
execute store result score @s tldb.dz run data get entity @p[gamemode=!spectator,gamemode=!creative] Pos[2] 100
execute store result score #x tldb.tmp run data get entity @s Pos[0] 100
execute store result score #z tldb.tmp run data get entity @s Pos[2] 100
scoreboard players operation @s tldb.dx -= #x tldb.tmp
scoreboard players operation @s tldb.dz -= #z tldb.tmp
scoreboard players operation #ax tldb.tmp = @s tldb.dx
execute if score #ax tldb.tmp matches ..-1 run scoreboard players operation #ax tldb.tmp *= #-1 tldb.tmp
scoreboard players operation #az tldb.tmp = @s tldb.dz
execute if score #az tldb.tmp matches ..-1 run scoreboard players operation #az tldb.tmp *= #-1 tldb.tmp
scoreboard players operation #m tldb.tmp = #ax tldb.tmp
scoreboard players operation #m tldb.tmp > #az tldb.tmp
execute if score #m tldb.tmp matches ..0 run return 0
scoreboard players operation @s tldb.dx *= #280 tldb.tmp
scoreboard players operation @s tldb.dx /= #m tldb.tmp
scoreboard players operation @s tldb.dz *= #280 tldb.tmp
scoreboard players operation @s tldb.dz /= #m tldb.tmp
execute store result entity @s Motion[0] double 0.001 run scoreboard players get @s tldb.dx
execute store result entity @s Motion[2] double 0.001 run scoreboard players get @s tldb.dz
# Прыжок через ступеньку высотой в блок.
execute if predicate tldb:on_ground facing entity @p[gamemode=!spectator,gamemode=!creative] feet rotated ~ 0 positioned ^ ^ ^0.9 unless block ~ ~ ~ #minecraft:replaceable if block ~ ~1 ~ #minecraft:replaceable run data modify entity @s Motion[1] set value 0.42d
