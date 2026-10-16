# Паразит без носителя (носитель убит/исчез) — убрать без дропа.
scoreboard players set @s tldb.tmp 0
execute on vehicle on passengers if entity @s[tag=tldb.parasite] run scoreboard players set @s tldb.tmp 1
execute if score @s tldb.tmp matches 0 run tp @s ~ -1000 ~
