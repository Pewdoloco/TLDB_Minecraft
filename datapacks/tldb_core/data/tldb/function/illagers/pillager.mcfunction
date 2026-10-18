function tldb:illagers/hp {hp:32}
execute unless items entity @s weapon.mainhand minecraft:crossbow run return 0
execute if predicate tldb:chance_40 run data modify entity @s HandItems[0].components."minecraft:enchantments".levels."minecraft:quick_charge" set value 1
execute if predicate tldb:chance_20 run data modify entity @s HandItems[0].components."minecraft:enchantments".levels."minecraft:multishot" set value 1
execute unless data entity @s HandItems[0].components."minecraft:enchantments".levels."minecraft:multishot" if predicate tldb:chance_15 run data modify entity @s HandItems[0].components."minecraft:enchantments".levels."minecraft:piercing" set value 1
