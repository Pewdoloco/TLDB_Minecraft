scoreboard players set @s tldb.died 0
execute if score @s tldb.hp matches ..0 run return 0
scoreboard players remove @s tldb.hp 2
execute if score @s tldb.hp matches ..0 run return run function tldb:hearts/perish
function tldb:hearts/apply
tellraw @a [{"selector":"@s","color":"red"},{"text":" вернулся из тьмы, но оставил там часть себя. Сердец осталось: ","color":"gray"},{"score":{"name":"@s","objective":"tldb.hearts"},"color":"red"}]
execute if score @s tldb.hp matches 2 run title @s actionbar {"text":"Последнее сердце. Следующая смерть — окончательная.","color":"dark_red"}
playsound minecraft:block.glass.break player @s ~ ~ ~ 1 0.6
playsound minecraft:particle.soul_escape player @s ~ ~ ~ 1 0.6
