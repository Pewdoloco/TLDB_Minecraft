# Уровень света предмета в руках (максимум из двух рук) → tldb.light
scoreboard players set @s tldb.light 0
execute at @s anchored eyes positioned ^ ^ ^ if predicate tldb:dynlight/underwater run return run function tldb:dynlight/underwater
execute if items entity @s weapon.mainhand #tldb:light_7 run scoreboard players set @s tldb.light 7
execute if items entity @s weapon.offhand #tldb:light_7 run scoreboard players set @s tldb.light 7
execute if items entity @s weapon.mainhand #tldb:light_8 run scoreboard players set @s tldb.light 8
execute if items entity @s weapon.offhand #tldb:light_8 run scoreboard players set @s tldb.light 8
execute if items entity @s weapon.mainhand #tldb:light_10 run scoreboard players set @s tldb.light 10
execute if items entity @s weapon.offhand #tldb:light_10 run scoreboard players set @s tldb.light 10
execute if items entity @s weapon.mainhand #tldb:light_14 run scoreboard players set @s tldb.light 14
execute if items entity @s weapon.offhand #tldb:light_14 run scoreboard players set @s tldb.light 14
execute if items entity @s weapon.mainhand #tldb:light_15 run scoreboard players set @s tldb.light 15
execute if items entity @s weapon.offhand #tldb:light_15 run scoreboard players set @s tldb.light 15
# Фиал звёздного света (уникальная находка) — как светокамень.
execute if score @s tldb.light matches ..13 if items entity @s weapon.* *[minecraft:custom_data~{tldb_unique:"phial"}] run scoreboard players set @s tldb.light 14
