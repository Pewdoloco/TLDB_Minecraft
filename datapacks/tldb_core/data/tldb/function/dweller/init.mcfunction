# Кирка в левой руке (не выпадает): по ней Attract to Sound и Enhanced AI дают копать к звуку и к цели.
# Укреплённые блоки (enhancedai:miner_blacklist) ему не по зубам.
tag @s add tldb.dw
item replace entity @s weapon.offhand with minecraft:iron_pickaxe
data merge entity @s {HandDropChances:[0.0f,0.0f],NeoForgeData:{insanelib:{nbt_tags:{enhancedai:{miner_mobs:{miner:1b}}}}}}
