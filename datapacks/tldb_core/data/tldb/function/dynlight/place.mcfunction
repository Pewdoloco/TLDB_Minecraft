# Серверный свет на 3 уровня слабее: плавный клиентский свет всегда ярче и скрывает «ступеньки».
scoreboard players operation #lvl tldb.tmp = @s tldb.light
scoreboard players remove #lvl tldb.tmp 3
execute if score #lvl tldb.tmp matches ..0 run scoreboard players set #lvl tldb.tmp 1
execute store result storage tldb:dynlight level int 1 run scoreboard players get #lvl tldb.tmp
execute if block ~ ~ ~ #minecraft:air run return run function tldb:dynlight/place_air with storage tldb:dynlight
execute if block ~ ~ ~ minecraft:water[level=0] run function tldb:dynlight/place_water with storage tldb:dynlight
