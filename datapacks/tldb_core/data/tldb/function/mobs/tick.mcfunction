# Раз в секунду: обработать новых мобов (один раз на моба, по тегу tldb.init).
execute as @e[type=#tldb:door_breakers,tag=!tldb.init] run function tldb:mobs/init_zombie
schedule function tldb:mobs/tick 20t replace
