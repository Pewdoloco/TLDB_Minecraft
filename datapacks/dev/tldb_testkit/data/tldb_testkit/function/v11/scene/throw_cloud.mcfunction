data merge entity @s {Tags:["tldb.test11"],Motion:[0.0d,-0.35d,0.0d],Item:{id:"minecraft:lingering_potion",count:1,components:{"minecraft:potion_contents":{potion:"minecraft:weakness"}}}}
data modify entity @s Owner set from entity @e[tag=tldb.test11.witch,limit=1,sort=nearest] UUID
