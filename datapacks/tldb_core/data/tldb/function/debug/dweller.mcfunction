# /function tldb:debug/dweller — подсветить на минуту всех Cave Dweller в 128 блоках и показать их состояние.
# Свечение видно сквозь стены, на поведение не влияет.
tag @s add tldb.dbg_viewer
execute store result score #dwellers tldb.cn_try if entity @e[type=cave_dweller:cave_dweller,distance=..128]
tellraw @s [{"text":"[отладка] Cave Dweller в 128 блоках: ","color":"gray"},{"score":{"name":"#dwellers","objective":"tldb.cn_try"},"color":"gold"}]
execute as @e[type=cave_dweller:cave_dweller,distance=..128] run function tldb:debug/dweller_one
tag @s remove tldb.dbg_viewer
