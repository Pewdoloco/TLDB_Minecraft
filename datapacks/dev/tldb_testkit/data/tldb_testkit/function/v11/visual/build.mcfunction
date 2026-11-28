schedule clear tldb_testkit:v11/visual/glint_prepare
schedule clear tldb_testkit:v11/visual/busy_prepare
tldb dev visual_clear
execute in minecraft:overworld run fill 1400 235 1200 1431 247 1231 minecraft:stone_bricks hollow
execute in minecraft:overworld run fill 1401 236 1201 1430 246 1230 minecraft:air
execute in minecraft:overworld run fill 1448 235 1200 1479 235 1327 minecraft:stone
execute in minecraft:overworld run fill 1448 236 1200 1479 240 1327 minecraft:water
execute in minecraft:overworld run fill 1448 241 1200 1479 248 1327 minecraft:air
execute in minecraft:overworld run fill 1460 236 1270 1468 239 1274 minecraft:stone_bricks hollow
execute in minecraft:overworld run setblock 1465 236 1240 minecraft:seagrass
execute in minecraft:overworld run setblock 1462 236 1250 minecraft:seagrass
execute in minecraft:overworld run summon minecraft:zombie 1416.5 236 1224.5 {Tags:["tk.visual"],NoAI:1b,PersistenceRequired:1b,Silent:1b}
execute in minecraft:overworld run summon minecraft:husk 1464.5 236 1290.5 {Tags:["tk.visual"],NoAI:1b,PersistenceRequired:1b,Silent:1b}
execute as @a[tag=tldb.visual_owner] in minecraft:overworld run tp @s 1416.5 236 1204.5 0 0
