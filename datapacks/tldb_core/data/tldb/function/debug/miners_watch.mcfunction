# /function tldb:debug/miners_watch — вкл/выкл: сообщения в чат, когда шахтёр услышал тебя (бдительность 30 с) или учуял вплотную за стеной.
execute if entity @s[tag=tldb.dbg_miners] run return run function tldb:debug/miners_watch_off
tag @s add tldb.dbg_miners
tellraw @s {"text":"[отладка] слежка за шахтёрами: ВКЛ (повторить — выключить)","color":"gray"}
