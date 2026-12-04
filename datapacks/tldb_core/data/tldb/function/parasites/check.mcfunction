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
# TASK-0022 / BUG-0018: Cat/Parrot save taming as Owner; retain Tame for the horse family.
execute if data entity @s Owner run return 0
execute if entity @s[nbt={Tame:1b}] run return 0

execute store result score #result tldb.tmp run random value 1..20
execute unless score #result tldb.tmp matches 1 run return 0

# невидимый паразит + совместимость с Enhanced AI — в attach
execute at @s run function tldb:parasites/attach
