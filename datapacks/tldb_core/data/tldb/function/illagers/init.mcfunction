# Усиление иллагеров (один раз при появлении). Поверх Enhanced AI (точная стрельба) и роста сложности Improved Mobs.
tag @s add tldb.init_ill
execute if entity @s[type=minecraft:pillager] run function tldb:illagers/pillager
execute if entity @s[type=minecraft:vindicator] run function tldb:illagers/vindicator
execute if entity @s[type=minecraft:evoker] run function tldb:illagers/hp {hp:32}
execute if entity @s[type=minecraft:illusioner] run function tldb:illagers/hp {hp:32}
execute if entity @s[type=minecraft:ravager] run function tldb:illagers/hp {hp:130}
