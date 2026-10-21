execute unless block ~ ~ ~ #minecraft:air run return 0
execute unless block ~ ~1 ~ #minecraft:air run return 0
execute unless predicate tldb:cave_spot run return 0
execute unless block ~2 ~ ~ #minecraft:air unless block ~-2 ~ ~ #minecraft:air run return 0
execute unless block ~ ~ ~2 #minecraft:air unless block ~ ~ ~-2 #minecraft:air run return 0
return 1
