# Шахтёры x3 камен. кирка
summon minecraft:zombie 1032 251 1022 {Tags:["tk.new"],HandItems:[{},{id:"minecraft:stone_pickaxe",count:1}],HandDropChances:[0.085f,0.0f],NeoForgeData:{insanelib:{nbt_tags:{enhancedai:{miner_mobs:{miner:1b,tool_requirement:"CORRECT_TOOL_FOR_REQUIRED"}}}}}}
summon minecraft:zombie 1032 251 1022 {Tags:["tk.new"],HandItems:[{},{id:"minecraft:stone_pickaxe",count:1}],HandDropChances:[0.085f,0.0f],NeoForgeData:{insanelib:{nbt_tags:{enhancedai:{miner_mobs:{miner:1b,tool_requirement:"CORRECT_TOOL_FOR_REQUIRED"}}}}}}
summon minecraft:zombie 1032 251 1022 {Tags:["tk.new"],HandItems:[{},{id:"minecraft:stone_pickaxe",count:1}],HandDropChances:[0.085f,0.0f],NeoForgeData:{insanelib:{nbt_tags:{enhancedai:{miner_mobs:{miner:1b,tool_requirement:"CORRECT_TOOL_FOR_REQUIRED"}}}}}}
tag @e[x=1032.5,y=251,z=1022.5,distance=..0.6,type=!minecraft:player] add tk.new
spreadplayers 1032 1022 0 10 under 255 false @e[tag=tk.new]
tag @e[tag=tk.new] remove tk.new
