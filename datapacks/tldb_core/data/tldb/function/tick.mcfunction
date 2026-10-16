function tldb:hearts/tick
execute as @e[type=#tldb:infectable,tag=tldb.infected] at @s run function tldb:infected/tick
