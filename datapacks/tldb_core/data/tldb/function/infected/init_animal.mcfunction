# Домашние (не заражаются): детёныши (рождённые разведением), кормленые, на поводке, с именем, приручённые.
tag @s add tldb.init
execute store result score @s tldb.tmp run data get entity @s Age
execute if score @s tldb.tmp matches ..-1 run tag @s add tldb.domestic
function tldb:infected/check_domestic
# Естественное заражение: малая доля диких взрослых животных уже носит паразита.
execute unless entity @s[tag=tldb.domestic] if predicate tldb:chance_parasite_natural run function tldb:infected/infect
