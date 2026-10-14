# Новый игрок (или первый заход после установки пака).
execute as @a unless score @s tldb.hp matches 0.. run function tldb:hearts/init
# @e[type=player] не видит мёртвых — потеря сердца применяется после респавна (или после подъёма Hardcore Revival не применяется вовсе: смерти не было).
execute as @e[type=player,scores={tldb.died=1..}] run function tldb:hearts/on_respawn
# Страховка: если базовое здоровье разошлось со счётом (респавн, другой мод), вернуть.
execute as @e[type=player,scores={tldb.hp=1..}] store result score @s tldb.tmp run attribute @s minecraft:generic.max_health base get
execute as @e[type=player,scores={tldb.hp=1..}] unless score @s tldb.tmp = @s tldb.hp run function tldb:hearts/apply
