execute if data entity @s leash run tag @s add tldb.domestic
execute if data entity @s CustomName run tag @s add tldb.domestic
execute if entity @s[nbt={Tame:1b}] run tag @s add tldb.domestic
execute store result score @s tldb.tmp run data get entity @s InLove
execute if score @s tldb.tmp matches 1.. run tag @s add tldb.domestic
