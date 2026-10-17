tag @s add tldb.p_checked

#not on nametaged mobs
execute if data entity @s CustomName run return 0
#not on baby mobs
execute store result score #age tldb.tmp run data get entity @s Age
execute if score #age tldb.tmp matches ..-1 run return 0
# The Long Dark Below: домашний скот не заражается (поводок, кормление, приручение)
execute if data entity @s leash run return 0
execute store result score #love tldb.tmp run data get entity @s InLove
execute if score #love tldb.tmp matches 1.. run return 0
execute if entity @s[nbt={Tame:1b}] run return 0

execute store result score #result tldb.tmp run random value 1..20
execute unless score #result tldb.tmp matches 1 run return 0

tag @s add tldb.p_host

# tldb.init — чтобы наш модуль криперов не сделал паразита ядерным
execute at @s run summon minecraft:creeper ~ ~ ~ {ExplosionRadius:4,Tags:["tldb.parasite","tldb.init"],attributes:[{id:"minecraft:generic.scale",base:0.0625d}]}
ride @e[type=minecraft:creeper,tag=tldb.parasite,distance=..1,limit=1,sort=nearest] mount @s
