# /function tldb:debug/creepers_fast — включить/выключить ускоренные группы криперов: правило бросается каждую секунду
# вместо раза в ~минуту (лимиты 30 криперов и 160 врагов, глубина и тёмное место — те же). Только для проверки!
execute if entity @s[tag=tldb.dbg_creepers_fast] run return run function tldb:debug/creepers_fast_off
tag @s add tldb.dbg_creepers_fast
execute unless entity @s[tag=tldb.dbg_creepers] run function tldb:debug/creepers_watch
tellraw @s {"text":"[отладка] Группы криперов ускорены (бросок каждую секунду). Выключить — та же команда.","color":"gold"}
