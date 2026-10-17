execute as @e[type=#tldb:parasite_hosts,distance=..100,tag=!tldb.p_checked] at @s run function tldb:parasites/check
execute as @e[type=minecraft:creeper,tag=tldb.parasite] at @s run function tldb:parasites/check_riding
