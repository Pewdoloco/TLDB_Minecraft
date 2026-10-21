scoreboard players remove @s tldb.cn_try 1
execute store result storage tldb:cavenoise dx int 1 run random value 10..22
execute store result storage tldb:cavenoise dz int 1 run random value 10..22
execute store result storage tldb:cavenoise dy int 1 run random value -10..6
execute if predicate tldb:chance_50 store result storage tldb:cavenoise dx int -1 run data get storage tldb:cavenoise dx
execute if predicate tldb:chance_50 store result storage tldb:cavenoise dz int -1 run data get storage tldb:cavenoise dz
execute store result storage tldb:cavenoise n int 1 run random value 1..4
function tldb:cavenoise/probe with storage tldb:cavenoise
execute if score @s tldb.cn_try matches 1.. run function tldb:cavenoise/search
