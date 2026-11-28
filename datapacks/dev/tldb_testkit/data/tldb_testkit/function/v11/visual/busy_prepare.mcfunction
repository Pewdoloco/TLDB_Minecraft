# Fixed geometry after delayed mod equipment. Explicitly test-only tags.
execute in minecraft:overworld run item replace entity @e[tag=tk.visual_busy] armor.head with minecraft:iron_helmet
execute in minecraft:overworld run item replace entity @e[tag=tk.visual_busy] armor.chest with minecraft:iron_chestplate
execute in minecraft:overworld run item replace entity @e[tag=tk.visual_busy] armor.legs with minecraft:iron_leggings
execute in minecraft:overworld run item replace entity @e[tag=tk.visual_busy] armor.feet with minecraft:iron_boots
execute in minecraft:overworld run item replace entity @e[tag=tk.visual_busy] weapon.mainhand with minecraft:iron_sword
execute in minecraft:overworld run item replace entity @e[tag=tk.visual_busy] weapon.offhand with minecraft:air
execute in minecraft:overworld as @e[tag=tk.visual_busy] run data merge entity @s {IsBaby:0b,Rotation:[0f,0f]}
execute in minecraft:overworld run tag @e[tag=tk.visual_busy] add tk.visual_ready
