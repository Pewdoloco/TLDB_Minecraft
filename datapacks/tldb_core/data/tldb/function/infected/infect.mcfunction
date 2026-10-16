tag @s add tldb.infected
data merge entity @s {PersistenceRequired:1b}
playsound minecraft:entity.creeper.hurt hostile @a[distance=..16] ~ ~ ~ 0.6 0.6
particle minecraft:dust{color:[0.25,0.75,0.2],scale:1.2} ~ ~0.8 ~ 0.3 0.4 0.3 0 20
