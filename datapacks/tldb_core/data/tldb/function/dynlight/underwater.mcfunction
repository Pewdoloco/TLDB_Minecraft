# Под водой светят только горящие фонари. Учитываются обе руки, максимум остаётся прежним.
execute if items entity @s weapon.mainhand #tldb:underwater_hand_lights if items entity @s weapon.mainhand #tldb:light_10 run scoreboard players set @s tldb.light 10
execute if items entity @s weapon.offhand #tldb:underwater_hand_lights if items entity @s weapon.offhand #tldb:light_10 run scoreboard players set @s tldb.light 10
execute if items entity @s weapon.mainhand #tldb:underwater_hand_lights if items entity @s weapon.mainhand #tldb:light_15 run scoreboard players set @s tldb.light 15
execute if items entity @s weapon.offhand #tldb:underwater_hand_lights if items entity @s weapon.offhand #tldb:light_15 run scoreboard players set @s tldb.light 15
