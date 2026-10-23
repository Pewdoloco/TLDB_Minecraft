# Без оберега (или его спровоцировали): кирка — снова роет к цели; в полной темноте или в ярости — сильнее и быстрее.
execute unless items entity @s weapon.offhand minecraft:iron_pickaxe run item replace entity @s weapon.offhand with minecraft:iron_pickaxe
effect clear @s[tag=tldb.provoked] minecraft:weakness
execute if entity @s[tag=tldb.provoked] run function tldb:dweller/in_dark
execute unless entity @s[tag=tldb.provoked] if predicate tldb:dark_spot run function tldb:dweller/in_dark
