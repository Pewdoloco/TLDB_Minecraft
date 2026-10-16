# Раз в секунду: обработать новых мобов (один раз на моба, по тегу tldb.init).
execute as @e[type=#tldb:door_breakers,tag=!tldb.init] run function tldb:mobs/init_zombie
execute as @e[type=minecraft:creeper,tag=!tldb.init] run function tldb:creepers/init
execute as @e[type=#tldb:infectable,tag=!tldb.init] run function tldb:infected/init_animal
# Ядерные криперы: обновить «радиационные» эффекты (их же получит облако после взрыва).
execute as @e[type=minecraft:creeper,tag=tldb.nuke] run function tldb:creepers/nuke_effects
# Заражение: криперы рядом с дикими животными.
execute as @e[type=minecraft:creeper,tag=!tldb.parasite] at @s as @e[type=#tldb:infectable,distance=..2.5,tag=!tldb.domestic,tag=!tldb.infected] run function tldb:infected/try_infect
execute as @e[type=minecraft:creeper,tag=tldb.parasite] at @s run function tldb:infected/cleanup
schedule function tldb:mobs/tick 20t replace
