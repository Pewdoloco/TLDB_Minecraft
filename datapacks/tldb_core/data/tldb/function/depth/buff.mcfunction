$attribute @s minecraft:generic.max_health modifier add tldb:depth_hp $(hp) add_multiplied_base
$attribute @s minecraft:generic.attack_damage modifier add tldb:depth_dmg $(dmg) add_multiplied_base
execute store result entity @s Health float 1 run attribute @s minecraft:generic.max_health get
