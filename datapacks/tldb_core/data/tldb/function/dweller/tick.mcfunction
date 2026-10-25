# Cave Dweller (раз в секунду, из mobs/tick). Теги ставит мод tldb_fixes (CaveDwellerBrainMixin):
#  tldb.ward2 — фонарь душ в 8 блоках, tldb.ward1 — обычный фонарь в 8 блоках, tldb.provoked — его ударили (15 с).
# Факел оберегом не считается.
execute as @e[type=cave_dweller:cave_dweller,tag=!tldb.dw2] run function tldb:dweller/init
execute as @e[type=cave_dweller:cave_dweller,tag=tldb.ward2] run function tldb:dweller/ward_soul
execute as @e[type=cave_dweller:cave_dweller,tag=tldb.ward1,tag=!tldb.ward2,tag=!tldb.provoked] run function tldb:dweller/ward_light
execute as @e[type=cave_dweller:cave_dweller,tag=!tldb.ward2] unless entity @s[tag=tldb.ward1,tag=!tldb.provoked] at @s run function tldb:dweller/free
# Отладка: пока у кого-то включено наблюдение (tldb:debug/dweller_watch) — подсвечивать всех Cave Dweller в 128 блоках от него.
execute as @a[tag=tldb.dw_watch] at @s run effect give @e[type=cave_dweller:cave_dweller,distance=..128] minecraft:glowing 3 0 true
