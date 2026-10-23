# /function tldb:debug/miners — подсветить на 60 с всех шахтёров (кирка в левой руке) в 64 блоках и посчитать их.
tag @e[tag=tldb.dbg_miner] remove tldb.dbg_miner
execute as @e[type=!player,distance=..64] if items entity @s weapon.offhand #minecraft:pickaxes run tag @s add tldb.dbg_miner
effect give @e[tag=tldb.dbg_miner] minecraft:glowing 60 0 true
execute store result score #miners tldb.cn_try if entity @e[tag=tldb.dbg_miner]
tellraw @s [{"text":"[отладка] шахтёров в 64 блоках (подсвечены на минуту): ","color":"gray"},{"score":{"name":"#miners","objective":"tldb.cn_try"},"color":"gold"}]
