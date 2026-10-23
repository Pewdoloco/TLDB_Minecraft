# Обычный фонарь: не пробивается к свету (без кирки не копает) и не нападает первым; бродит вокруг.
# Если его ударить — 15 с оберег не действует (tldb.provoked), он дерётся в полную силу.
item replace entity @s weapon.offhand with minecraft:air
effect give @s minecraft:weakness 2 127 true
effect clear @s minecraft:strength
effect clear @s minecraft:speed
