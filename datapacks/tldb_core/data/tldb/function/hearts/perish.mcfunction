scoreboard players set @s tldb.hp 0
scoreboard players set @s tldb.hearts 0
gamemode spectator @s
title @s title {"text":"Тьма забрала тебя","color":"dark_red"}
title @s subtitle {"text":"Твоя история окончена","color":"gray"}
tellraw @a [{"selector":"@s","color":"dark_red"},{"text":" пал окончательно. Его история окончена.","color":"gray"}]
execute as @a at @s run playsound minecraft:entity.warden.death ambient @s ~ ~ ~ 0.6 0.5
