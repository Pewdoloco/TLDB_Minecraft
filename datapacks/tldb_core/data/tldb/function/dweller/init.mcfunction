# Кирка в левой руке (не выпадает; модель Cave Dweller предметы в руках не рисует — её не видно):
# по ней Attract to Sound и Enhanced AI дают копать к звуку и к цели. Укреплённые блоки (enhancedai:miner_blacklist) ему не по зубам.
tag @s add tldb.dw2
item replace entity @s weapon.offhand with minecraft:iron_pickaxe
item replace entity @s weapon.mainhand with minecraft:air
data merge entity @s {CanPickUpLoot:0b,HandDropChances:[0.0f,0.0f],NeoForgeData:{insanelib:{nbt_tags:{enhancedai:{miner_mobs:{miner:1b}}}}}}
