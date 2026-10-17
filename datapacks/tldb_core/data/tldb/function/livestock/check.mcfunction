# Домашний скот (детёныш, кормленый, на поводке, с именем, приручённый) — помечаем один раз, навсегда.
execute store result score #age tldb.tmp run data get entity @s Age
execute if score #age tldb.tmp matches ..-1 run return run function tldb:livestock/tame
execute if data entity @s leash run return run function tldb:livestock/tame
execute if data entity @s CustomName run return run function tldb:livestock/tame
execute if entity @s[nbt={Tame:1b}] run return run function tldb:livestock/tame
execute store result score #love tldb.tmp run data get entity @s InLove
execute if score #love tldb.tmp matches 1.. run function tldb:livestock/tame
