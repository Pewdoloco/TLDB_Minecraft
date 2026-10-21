# Cave Dweller (раз в секунду, из mobs/tick): копает, боится света, свирепеет в темноте.
execute as @e[type=cave_dweller:cave_dweller,tag=!tldb.dw2] run function tldb:dweller/init
execute as @e[type=cave_dweller:cave_dweller] at @s if predicate tldb:lit_spot run function tldb:dweller/in_light
execute as @e[type=cave_dweller:cave_dweller] at @s if predicate tldb:dark_spot run function tldb:dweller/in_dark
