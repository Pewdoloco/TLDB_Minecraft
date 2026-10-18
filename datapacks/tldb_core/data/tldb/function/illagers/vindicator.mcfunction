function tldb:illagers/hp {hp:32}
execute if items entity @s weapon.mainhand #minecraft:axes if predicate tldb:chance_30 run data modify entity @s HandItems[0].components."minecraft:enchantments".levels."minecraft:sharpness" set value 1
