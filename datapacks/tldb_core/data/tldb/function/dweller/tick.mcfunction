# Cave Dweller (раз в секунду, из mobs/tick). Тег tldb.warded ставит мод tldb_fixes:
# горящий фонарь в 8 блоках или фонарь в руке игрока в 12 блоках. Факел защитой не считается.
execute as @e[type=cave_dweller:cave_dweller,tag=!tldb.dw2] run function tldb:dweller/init
execute as @e[type=cave_dweller:cave_dweller,tag=tldb.warded] run function tldb:dweller/warded
execute as @e[type=cave_dweller:cave_dweller,tag=!tldb.warded] at @s run function tldb:dweller/free
