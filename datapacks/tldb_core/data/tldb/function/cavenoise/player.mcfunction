# Первый раз — случайная пауза, чтобы шум не звучал сразу при входе.
execute unless score @s tldb.cnoise matches -2147483648.. store result score @s tldb.cnoise run random value 120..360
# Cave Dweller где-то рядом (64 блока) — шумы чаще: следующая попытка не позже чем через 30–90 с.
execute if entity @e[type=cave_dweller:cave_dweller,distance=..64] if score @s tldb.cnoise matches 91.. store result score @s tldb.cnoise run random value 30..90
scoreboard players remove @s tldb.cnoise 1
execute if score @s tldb.cnoise matches ..0 run function tldb:cavenoise/attempt
