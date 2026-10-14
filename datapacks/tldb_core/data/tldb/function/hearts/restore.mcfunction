# Награда за съеденное зачарованное золотое яблоко: +1 сердце, не выше ванильных 10.
advancement revoke @s only tldb:hearts/notch_apple
execute if score @s tldb.hp matches ..0 run return 0
execute if score @s tldb.hp matches 20.. run return run tellraw @s {"text":"Сердце и так цело — сила яблока ушла впустую.","color":"gray","italic":true}
scoreboard players add @s tldb.hp 2
function tldb:hearts/apply
tellraw @a [{"selector":"@s","color":"gold"},{"text":" вернул себе утраченное сердце. Сердец: ","color":"gray"},{"score":{"name":"@s","objective":"tldb.hearts"},"color":"gold"}]
playsound minecraft:block.beacon.power_select player @s ~ ~ ~ 0.6 1.4
