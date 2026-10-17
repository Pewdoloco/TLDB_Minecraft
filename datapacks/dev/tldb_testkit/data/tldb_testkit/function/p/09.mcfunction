# Корова с паразитом
summon minecraft:cow 1032 251 1022 {Tags:["tk.new","tldb.p_checked"]}
execute as @e[tag=tk.new] at @s run function tldb:parasites/attach
spreadplayers 1032 1022 0 10 under 255 false @e[type=minecraft:cow,tag=tk.new]
tag @e[tag=tk.new] remove tk.new
