# Без фонаря: кирка возвращается — снова роет; в полной темноте сильнее и быстрее.
execute unless items entity @s weapon.offhand minecraft:iron_pickaxe run item replace entity @s weapon.offhand with minecraft:iron_pickaxe
execute if predicate tldb:dark_spot run function tldb:dweller/in_dark
