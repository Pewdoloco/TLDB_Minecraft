function tldb_testkit:v11/scene/base
tp @s ~10.5 ~1 ~10.5 0 0
summon minecraft:creeper ~9.5 ~1 ~14.5 {NoAI:1b,PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.test11.creeper","tldb.test11.potion_target"]}
summon minecraft:zombie ~15.5 ~1 ~14.5 {NoAI:1b,PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.test11.zombie","tldb.test11.potion_target"],CustomName:'{"text":"Обычный зомби"}',ArmorItems:[{},{},{},{id:"minecraft:stone_button",count:1}],ArmorDropChances:[0.0f,0.0f,0.0f,0.0f]}
summon minecraft:cow ~21.5 ~1 ~14.5 {NoAI:1b,PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.test11.cow","tldb.test11.potion_target"]}
summon minecraft:zombie ~27.5 ~1 ~14.5 {NoAI:1b,PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.test11.potion_leader","tldb.test11.potion_target"],CustomName:'{"text":"Зомби-лидер"}',ArmorItems:[{},{},{},{id:"minecraft:stone_button",count:1}],ArmorDropChances:[0.0f,0.0f,0.0f,0.0f]}
execute as @e[tag=tldb.test11.potion_target,distance=..35] run data merge entity @s {Health:1024.0f}
give @s minecraft:splash_potion[minecraft:custom_data={tldb_test11:1b},minecraft:potion_contents={potion:"minecraft:strong_harming"}] 6
give @s minecraft:lingering_potion[minecraft:custom_data={tldb_test11:1b},minecraft:potion_contents={potion:"minecraft:strong_harming"}] 3
give @s minecraft:splash_potion[minecraft:custom_data={tldb_test11:1b},minecraft:potion_contents={potion:"minecraft:strong_healing"}] 3
tellraw @s {"text":"Слева направо: крипер, обычный зомби, корова и зомби-лидер. Сравни воздействие «Мгновенного урона II» на цели с текущими модификаторами сборки.","color":"gray"}
tellraw @s {"text":"Каждое попадание мгновенным уроном пишет HP до и после, максимум и силу всплеска. Сравни усиление, запустив сцену снова после смены #combat_potions.","color":"gray"}
tellraw @s {"text":"[Контрольное попадание по ближайшей цели]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/potions_hit"}}
tellraw @s {"text":"[Пробный стек из 4 бутылок]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/potions_stacked"}}
