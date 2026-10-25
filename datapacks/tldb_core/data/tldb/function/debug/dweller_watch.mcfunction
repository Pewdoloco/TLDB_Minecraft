# /function tldb:debug/dweller_watch — включить/выключить наблюдение за появлением Cave Dweller (мод tldb_fixes):
# строка над хотбаром раз в секунду (таймер, «жертва» ли ты и почему нет, сколько их в мире), таймер проматывается сам,
# каждая попытка появления — в чат. Стой в пещере глубже Y 40 в выживании.
execute if entity @s[tag=tldb.dw_watch] run return run function tldb:debug/dweller_watch_off
tag @s add tldb.dw_watch
tellraw @s {"text":"[отладка] Наблюдение за Cave Dweller включено. Выключить — та же команда.","color":"gold"}
