execute store result storage tldb:dynlight level int 1 run scoreboard players get @s tldb.light
execute if block ~ ~ ~ #minecraft:air run return run function tldb:dynlight/place_air with storage tldb:dynlight
execute if block ~ ~ ~ minecraft:water[level=0] run function tldb:dynlight/place_water with storage tldb:dynlight
