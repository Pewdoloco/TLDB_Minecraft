execute if entity @e[tag=tldb.test11.creeper,distance=..35,limit=1] run tellraw @s [{"text":"Крипер: "},{"nbt":"Health","entity":"@e[tag=tldb.test11.creeper,distance=..35,limit=1]"},{"text":" HP"}]
execute unless entity @e[tag=tldb.test11.creeper,distance=..35,limit=1] run tellraw @s {"text":"Крипер отсутствует."}
execute if entity @e[tag=tldb.test11.zombie,distance=..35,limit=1] run tellraw @s [{"text":"Зомби: "},{"nbt":"Health","entity":"@e[tag=tldb.test11.zombie,distance=..35,limit=1]"},{"text":" HP"}]
execute unless entity @e[tag=tldb.test11.zombie,distance=..35,limit=1] run tellraw @s {"text":"Зомби отсутствует."}
execute if entity @e[tag=tldb.test11.cow,distance=..35,limit=1] run tellraw @s [{"text":"Корова: "},{"nbt":"Health","entity":"@e[tag=tldb.test11.cow,distance=..35,limit=1]"},{"text":" HP"}]
execute unless entity @e[tag=tldb.test11.cow,distance=..35,limit=1] run tellraw @s {"text":"Корова отсутствует."}
execute if entity @e[tag=tldb.test11.potion_leader,distance=..35,limit=1] run tellraw @s [{"text":"Зомби-лидер: "},{"nbt":"Health","entity":"@e[tag=tldb.test11.potion_leader,distance=..35,limit=1]"},{"text":" HP"}]
execute unless entity @e[tag=tldb.test11.potion_leader,distance=..35,limit=1] run tellraw @s {"text":"Зомби-лидер отсутствует."}
