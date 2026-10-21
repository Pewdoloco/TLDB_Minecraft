# Проверка: /function tldb:cavenoise/test — попытка прямо сейчас с отчётом в чат.
execute unless entity @s[y=-64,dy=103] run return run tellraw @s {"text":"[шумы] вы выше Y 40 — шумов нет","color":"yellow"}
execute if block ~ ~1.5 ~ minecraft:water run return run tellraw @s {"text":"[шумы] голова под водой — шумов нет","color":"yellow"}
scoreboard players set @s tldb.cn_try 24
function tldb:cavenoise/search
execute if score @s tldb.cn_try matches -1 run return run tellraw @s {"text":"[шумы] звук из полости рядом","color":"green"}
tellraw @s {"text":"[шумы] в 10–22 блоках не нашлось тёмной открытой полости (вокруг порода, вода или свет)","color":"yellow"}
