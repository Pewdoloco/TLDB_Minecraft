summon minecraft:furnace_minecart ~11.5 ~1.1 ~16.5 {Tags:["tldb.test11","tldb.test11.engine"]}
summon minecraft:chest_minecart ~9.5 ~1.1 ~16.5 {Tags:["tldb.test11","tldb.test11.cargo"],Items:[{Slot:0b,id:"minecraft:cobblestone",count:32}]}
summon minecraft:minecart ~7.5 ~1.1 ~16.5 {Tags:["tldb.test11"]}
summon minecraft:hopper_minecart ~5.5 ~1.1 ~16.5 {Tags:["tldb.test11"]}
give @s minecraft:chain[minecraft:custom_data={tldb_test11:1b}] 1
give @s minecraft:coal[minecraft:custom_data={tldb_test11:1b}] 4
tp @s ~9.5 ~1 ~11.5 -90 0
