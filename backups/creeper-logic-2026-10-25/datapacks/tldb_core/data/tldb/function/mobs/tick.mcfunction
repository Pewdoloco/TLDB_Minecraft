# Раз в секунду: обработать новых мобов (один раз на моба, по тегу tldb.init).
execute as @e[type=#tldb:door_breakers,tag=!tldb.init] run function tldb:mobs/init_zombie
execute as @e[type=minecraft:creeper,tag=!tldb.init] run function tldb:creepers/init
# Ядерные криперы: обновить «радиационные» эффекты (их же получит облако после взрыва).
execute as @e[type=minecraft:creeper,tag=tldb.nuke] run function tldb:creepers/nuke_effects
execute as @e[type=#tldb:livestock,tag=!tldb.domestic] run function tldb:livestock/check
execute as @e[type=#tldb:illagers,tag=!tldb.init_ill] run function tldb:illagers/init
execute as @e[type=#tldb:hostiles,tag=!tldb.init_d] at @s run function tldb:depth/init
function tldb:dweller/tick
schedule function tldb:mobs/tick 20t replace
