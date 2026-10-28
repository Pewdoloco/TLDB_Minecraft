# Сумма штук по всем кучкам предметов в каждой точке проверки.
scoreboard players set #egaHi tk_ega 0
execute in minecraft:overworld as @e[type=item,x=-2,y=97,z=-2,dx=4,dy=6,dz=4,nbt={Item:{id:"minecraft:enchanted_golden_apple"}}] store result score @s tk_ega run data get entity @s Item.count
execute in minecraft:overworld run scoreboard players operation #egaHi tk_ega += @e[type=item,x=-2,y=97,z=-2,dx=4,dy=6,dz=4,nbt={Item:{id:"minecraft:enchanted_golden_apple"}}] tk_ega
scoreboard players set #gaHi tk_ega 0
execute in minecraft:overworld as @e[type=item,x=-2,y=97,z=-2,dx=4,dy=6,dz=4,nbt={Item:{id:"minecraft:golden_apple"}}] store result score @s tk_ega run data get entity @s Item.count
execute in minecraft:overworld run scoreboard players operation #gaHi tk_ega += @e[type=item,x=-2,y=97,z=-2,dx=4,dy=6,dz=4,nbt={Item:{id:"minecraft:golden_apple"}}] tk_ega
scoreboard players set #egaLo tk_ega 0
execute in minecraft:overworld as @e[type=item,x=-2,y=-53,z=-2,dx=4,dy=6,dz=4,nbt={Item:{id:"minecraft:enchanted_golden_apple"}}] store result score @s tk_ega run data get entity @s Item.count
execute in minecraft:overworld run scoreboard players operation #egaLo tk_ega += @e[type=item,x=-2,y=-53,z=-2,dx=4,dy=6,dz=4,nbt={Item:{id:"minecraft:enchanted_golden_apple"}}] tk_ega
scoreboard players set #gaLo tk_ega 0
execute in minecraft:overworld as @e[type=item,x=-2,y=-53,z=-2,dx=4,dy=6,dz=4,nbt={Item:{id:"minecraft:golden_apple"}}] store result score @s tk_ega run data get entity @s Item.count
execute in minecraft:overworld run scoreboard players operation #gaLo tk_ega += @e[type=item,x=-2,y=-53,z=-2,dx=4,dy=6,dz=4,nbt={Item:{id:"minecraft:golden_apple"}}] tk_ega
scoreboard players set #egaN tk_ega 0
execute in minecraft:the_nether as @e[type=item,x=-2,y=60,z=-2,dx=4,dy=10,dz=4,nbt={Item:{id:"minecraft:enchanted_golden_apple"}}] store result score @s tk_ega run data get entity @s Item.count
execute in minecraft:the_nether run scoreboard players operation #egaN tk_ega += @e[type=item,x=-2,y=60,z=-2,dx=4,dy=10,dz=4,nbt={Item:{id:"minecraft:enchanted_golden_apple"}}] tk_ega
scoreboard players set #gaN tk_ega 0
execute in minecraft:the_nether as @e[type=item,x=-2,y=60,z=-2,dx=4,dy=10,dz=4,nbt={Item:{id:"minecraft:golden_apple"}}] store result score @s tk_ega run data get entity @s Item.count
execute in minecraft:the_nether run scoreboard players operation #gaN tk_ega += @e[type=item,x=-2,y=60,z=-2,dx=4,dy=10,dz=4,nbt={Item:{id:"minecraft:golden_apple"}}] tk_ega
