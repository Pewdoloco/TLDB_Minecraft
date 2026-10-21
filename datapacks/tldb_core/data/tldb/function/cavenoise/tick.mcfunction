# Раз в секунду: таймер у каждого игрока в Верхнем мире; при нуле — попытка шума.
execute as @a[gamemode=!spectator,gamemode=!creative] at @s if dimension minecraft:overworld run function tldb:cavenoise/player
schedule function tldb:cavenoise/tick 1s replace
