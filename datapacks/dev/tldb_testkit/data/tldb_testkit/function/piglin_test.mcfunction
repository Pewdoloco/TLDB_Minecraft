# Своё не трогают: золотая руда и позолоченный чернокамень, разбитые золотой киркой, не злят пиглинов; железной — злят.
# Проверять в выживании (творческого игрока пиглины не трогают). Надень золотой шлем — иначе пиглины враждебны и так.
# В 4 бл. к востоку: 4 незерской золотой руды, 4 позолоченного чернокамня и сундук; в 6 бл. к западу — 2 пиглина
# (не превращаются в зомби в Верхнем мире). Убрать пиглинов: /kill @e[tag=tldb.piglin_test]
give @s minecraft:golden_helmet
give @s minecraft:golden_pickaxe
give @s minecraft:iron_pickaxe
fill ~4 ~ ~-2 ~4 ~1 ~-1 minecraft:nether_gold_ore
fill ~4 ~ ~1 ~4 ~1 ~2 minecraft:gilded_blackstone
setblock ~4 ~ ~ minecraft:chest
summon minecraft:piglin ~-6 ~ ~ {IsImmuneToZombification:1b,PersistenceRequired:1b,Tags:["tldb.piglin_test"]}
summon minecraft:piglin ~-6 ~ ~2 {IsImmuneToZombification:1b,PersistenceRequired:1b,Tags:["tldb.piglin_test"]}
