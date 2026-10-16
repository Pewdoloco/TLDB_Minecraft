# Фитиль 30 тиков, как у крипера. Убежал дальше 5 блоков — фитиль гаснет.
scoreboard players add @s tldb.fuse 1
particle minecraft:smoke ~ ~1 ~ 0.2 0.2 0.2 0.02 2
execute unless entity @p[distance=..5,gamemode=!spectator,gamemode=!creative] run return run scoreboard players set @s tldb.fuse 0
execute if score @s tldb.fuse matches 30.. run function tldb:infected/explode
