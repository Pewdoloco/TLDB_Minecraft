function tldb_testkit:v11/scene/base
fill ~7 ~1 ~7 ~15 ~1 ~22 minecraft:water
fill ~7 ~13 ~7 ~15 ~13 ~12 minecraft:smooth_stone
tp @s ~11.5 ~14 ~10.5 0 0
give @s minecraft:elytra[minecraft:custom_data={tldb_test11:1b}] 1
give @s minecraft:firework_rocket[minecraft:custom_data={tldb_test11:1b},minecraft:fireworks={flight_duration:1}] 3
give @s minecraft:phantom_membrane[minecraft:custom_data={tldb_test11:1b}] 1
give @s minecraft:string[minecraft:custom_data={tldb_test11:1b}] 4
give @s minecraft:crafting_table[minecraft:custom_data={tldb_test11:1b}] 1
tellraw @s {"text": "Надень элитры и спрыгни с площадки в воду. В выживании нажми прыжок в падении. При #decorative_elytra = 1 полёт не начинается.", "color": "gray"}
tellraw @s {"text": "Для сравнения поставь #decorative_elytra = 0 и повтори. Мембрана + 4 нити по схеме поводка дают два поводка.", "color": "gray"}
