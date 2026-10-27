# /function tldb:debug/creepers — подсветить на 60 с криперов в 64 блоках и посчитать: всего и из групп (In Control, тег tldb.creeper_squad).
effect give @e[type=minecraft:creeper,distance=..64,tag=!tldb.parasite] minecraft:glowing 60 0 true
execute store result score #all tldb.cn_try if entity @e[type=minecraft:creeper,distance=..64,tag=!tldb.parasite]
execute store result score #squad tldb.cn_try if entity @e[type=minecraft:creeper,distance=..64,tag=tldb.creeper_squad]
tellraw @s [{"text":"[отладка] криперов в 64 блоках: ","color":"gray"},{"score":{"name":"#all","objective":"tldb.cn_try"},"color":"gold"},{"text":", из групп: ","color":"gray"},{"score":{"name":"#squad","objective":"tldb.cn_try"},"color":"gold"}]
