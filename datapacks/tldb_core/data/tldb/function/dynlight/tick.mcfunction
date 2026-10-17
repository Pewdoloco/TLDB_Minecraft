# Динамический свет на сервере: невидимый блок света у головы игрока с горящим источником в руке.
# Его видят все игроки, мобы и Attract to Sound (скрытность считает свет вокруг игрока).
execute as @a[gamemode=!spectator] run function tldb:dynlight/level
execute as @e[type=minecraft:marker,tag=tldb.dl] at @s run function tldb:dynlight/check_marker
execute as @a[gamemode=!spectator,scores={tldb.light=1..}] at @s anchored eyes positioned ^ ^ ^ align xyz positioned ~0.5 ~0.5 ~0.5 unless entity @e[type=minecraft:marker,tag=tldb.dl,distance=..0.3] run function tldb:dynlight/place
