# Первый раз — случайная пауза, чтобы шум не звучал сразу при входе.
execute unless score @s tldb.cnoise matches -2147483648.. store result score @s tldb.cnoise run random value 120..360
scoreboard players remove @s tldb.cnoise 1
execute if score @s tldb.cnoise matches ..0 run function tldb:cavenoise/attempt
