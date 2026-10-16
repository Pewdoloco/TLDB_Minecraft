# Каждый тик, только для заражённых.
particle minecraft:dust{color:[0.25,0.75,0.2],scale:0.8} ~ ~0.7 ~ 0.25 0.3 0.25 0 1
execute unless entity @p[distance=..16,gamemode=!spectator,gamemode=!creative] run return run scoreboard players set @s tldb.fuse 0
execute if score @s tldb.fuse matches 1.. run return run function tldb:infected/fuse
execute if entity @p[distance=..2.5,gamemode=!spectator,gamemode=!creative] run return run function tldb:infected/ignite
function tldb:infected/chase
