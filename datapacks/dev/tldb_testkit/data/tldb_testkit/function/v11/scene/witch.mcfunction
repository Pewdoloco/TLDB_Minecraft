function tldb_testkit:v11/scene/base
tp @s ~11.5 ~1 ~10.5 0 0
summon minecraft:witch ~11.5 ~1 ~17.5 {NoAI:1b,PersistenceRequired:1b,DeathLootTable:"minecraft:empty",Tags:["tldb.test11","tldb.test11.witch"]}
tellraw @s {"text": "Ведьма на сцене служит источником бутылок. Встань на пол и выполни /function tldb_testkit:v11/witch_splash.", "color": "gray"}
tellraw @s {"text": "Для облаков: /function tldb_testkit:v11/witch_cloud. Одна серия — 16 бутылок слабости. Повтори, если «Тьма» не появилась.", "color": "gray"}
