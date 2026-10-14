execute store result storage tldb:hearts hp int 1 run scoreboard players get @s tldb.hp
function tldb:hearts/apply_m with storage tldb:hearts
scoreboard players operation @s tldb.hearts = @s tldb.hp
scoreboard players operation @s tldb.hearts /= #2 tldb.tmp
