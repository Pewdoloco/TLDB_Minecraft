# /function tldb:debug/touch_watch — вкл/выкл: сообщение в чат, когда моб почуял тебя вплотную («осязание», мод tldb_fixes):
# враждебный моб без цели в 2,5 блока (по высоте 1,5), между вами нет сплошного блока (стекло — тоже стена) — берёт тебя в цель.
execute if entity @s[tag=tldb.dbg_touch] run return run function tldb:debug/touch_watch_off
tag @s add tldb.dbg_touch
tellraw @s {"text":"[отладка] Наблюдение за «осязанием» включено. Выключить — та же команда.","color":"gold"}
