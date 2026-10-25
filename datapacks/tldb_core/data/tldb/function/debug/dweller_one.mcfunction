effect give @s minecraft:glowing 60 0 true
tellraw @a[tag=tldb.dbg_viewer] [{"text":" • ","color":"gray"},{"nbt":"Pos","entity":"@s","color":"white"},{"text":"  здоровье: ","color":"gray"},{"nbt":"Health","entity":"@s","color":"white"}]
execute if entity @s[tag=tldb.roll_chase] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   режим: ПОГОНЯ","color":"red"}
execute if entity @s[tag=tldb.roll_stare] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   режим: СМОТРИТ (по задумке мода стоит и наблюдает)","color":"gold"}
execute if entity @s[tag=tldb.roll_flee] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   режим: БЕГСТВО (уходит и исчезнет)","color":"aqua"}
execute if entity @s[tag=tldb.roll_stroll] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   режим: ПРОГУЛКА (бродит)","color":"green"}
execute if entity @s[tag=tldb.has_target] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   цель: есть","color":"gray"}
execute unless entity @s[tag=tldb.has_target] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   цель: нет","color":"gray"}
execute if entity @s[tag=tldb.ward2] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   оберег: фонарь душ (не копает, не ранит; ударишь — исчезнет)","color":"aqua"}
execute if entity @s[tag=tldb.ward1,tag=!tldb.ward2] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   оберег: обычный фонарь (не лезет к свету, первым не нападает)","color":"yellow"}
execute if entity @s[tag=tldb.provoked] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   спровоцирован ударом (15 с без оберега, в ярости)","color":"red"}
execute unless entity @s[tag=tldb.ward1] unless entity @s[tag=tldb.ward2] unless entity @s[tag=tldb.provoked] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   оберега нет","color":"gray"}
execute if items entity @s weapon.offhand minecraft:iron_pickaxe run tellraw @a[tag=tldb.dbg_viewer] {"text":"   кирка есть — может копать","color":"gray"}
execute unless items entity @s weapon.offhand minecraft:iron_pickaxe run tellraw @a[tag=tldb.dbg_viewer] {"text":"   кирки нет — копать не может","color":"gray"}
execute if entity @s[tag=tldb.miner_goal] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   умение копать к цели (Enhanced AI): есть","color":"gray"}
execute unless entity @s[tag=tldb.miner_goal] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   умение копать к цели (Enhanced AI): НЕТ","color":"red"}
execute if entity @s[tag=tldb.bp_moving] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   обход: идёт к цели","color":"gray"}
execute if entity @s[tag=tldb.bp_waiting] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   обход: не приближается — ждёт (3 с, при наличии пути 6 с)","color":"yellow"}
execute if entity @s[tag=tldb.bp_digging] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   обход: ломает блок рядом с препятствием","color":"gold"}
execute if entity @s[tag=tldb.bp_nothing] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   обход: застрял, рядом нечего ломать (вокруг укреплённое) — через 10 с уйдёт","color":"red"}
execute if entity @s[tag=tldb.bp_fleeing] run tellraw @a[tag=tldb.dbg_viewer] {"text":"   обход: убежище устояло — уходит","color":"aqua"}
