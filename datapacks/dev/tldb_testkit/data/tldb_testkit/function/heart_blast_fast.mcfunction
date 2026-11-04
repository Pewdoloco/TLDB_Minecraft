# /function tldb_testkit:heart_blast_fast — нагнетание детонации скоплений Сердец в 10 раз быстрее (~12 с вместо 2 мин)
# и без 5-минутной тишины после взрыва.
# Повтор — выключить. Модуль целиком: /scoreboard players set #heart_detonation tldb.modules 0 (выкл) / 1 (вкл).
execute if entity @s[tag=tldb.dbg_heart_blast_fast] run return run function tldb_testkit:heart_blast_fast_off
tag @s add tldb.dbg_heart_blast_fast
tellraw @s {"text":"[отладка] Детонация Сердец: ускорение x10 включено. Выключить — та же команда.","color":"gold"}
