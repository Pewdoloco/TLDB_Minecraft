# /function tldb:debug/creepers_watch — включить/выключить наблюдение за группами криперов (In Control, мод tldb_fixes).
# Раз в секунду над хотбаром: криперов в мире / лимит 30, всех врагов / лимит 160 (как считает In Control), из групп рядом,
# сколько групп появилось с включения и что сейчас мешает (лимит, высота, мир). В чат — каждая новая группа в 128 блоках.
# Группы подсвечены в 64 блоках. Ускорить броски — /function tldb:debug/creepers_fast.
execute if entity @s[tag=tldb.dbg_creepers] run return run function tldb:debug/creepers_watch_off
tag @s add tldb.dbg_creepers
tellraw @s {"text":"[отладка] Наблюдение за группами криперов включено. Выключить — та же команда.","color":"gold"}
