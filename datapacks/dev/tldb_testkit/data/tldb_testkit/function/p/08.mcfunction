# Ядерный крипер
summon minecraft:creeper 1032 251 1022 {Tags:["tk.new","tldb.init"]}
execute as @e[tag=tk.new] run function tldb:creepers/make_nuke
spreadplayers 1032 1022 0 10 under 255 false @e[tag=tk.new]
tag @e[tag=tk.new] remove tk.new
