# Паразит (порт механики Creeper Parasites by phyrex, MIT): крошечный крипер верхом на животном.
# Крипер — управляющий наездник, поэтому животное идёт к игроку его ИИ (настоящий поиск пути),
# а вблизи шипит и взрывается ванильным взрывом крипера.
tag @s add tldb.infected
summon minecraft:creeper ~ ~ ~ {ExplosionRadius:3b,PersistenceRequired:1b,Tags:["tldb.init","tldb.parasite","tldb.parasite_new"],attributes:[{id:"minecraft:generic.scale",base:0.0625d}]}
ride @e[type=minecraft:creeper,tag=tldb.parasite_new,distance=..2,limit=1,sort=nearest] mount @s
tag @e[type=minecraft:creeper,tag=tldb.parasite_new] remove tldb.parasite_new
