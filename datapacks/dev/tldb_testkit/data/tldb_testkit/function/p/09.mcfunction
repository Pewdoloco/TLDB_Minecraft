# Корова с паразитом
summon minecraft:cow 1032 251 1022 {Tags:["tk.new","tldb.p_checked","tldb.p_host"]}
execute as @e[tag=tk.new] at @s run summon minecraft:creeper ~ ~ ~ {ExplosionRadius:4,Tags:["tldb.parasite","tldb.init"],attributes:[{id:"minecraft:generic.scale",base:0.0625d}]}
execute as @e[tag=tk.new] at @s run ride @e[type=minecraft:creeper,tag=tldb.parasite,distance=..1,limit=1,sort=nearest] mount @s
spreadplayers 1032 1022 0 10 under 255 false @e[tag=tk.new]
tag @e[tag=tk.new] remove tk.new
