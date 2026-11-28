$attribute @s minecraft:generic.max_health base set $(hp)
execute store result entity @s Health float 0.001 run attribute @s minecraft:generic.max_health get 1000
