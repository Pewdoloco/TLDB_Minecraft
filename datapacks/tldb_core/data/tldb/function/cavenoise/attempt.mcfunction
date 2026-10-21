# Следующая попытка через 4–6 минут (как у самого Cave Dweller), удачная или нет.
execute store result score @s tldb.cnoise run random value 240..360
# Только глубже Y 40 и не под водой (голова не в воде).
execute unless entity @s[y=-64,dy=103] run return 0
execute if block ~ ~1.5 ~ minecraft:water run return 0
# До 24 случайных точек в 10–22 блоках вокруг; звучит из первой подходящей.
scoreboard players set @s tldb.cn_try 24
function tldb:cavenoise/search
