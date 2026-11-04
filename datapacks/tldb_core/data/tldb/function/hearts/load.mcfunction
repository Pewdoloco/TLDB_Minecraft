# Расколотые сердца: каждая смерть навсегда отнимает сердце, на последнем — окончательная смерть.
# tldb.hp — макс. здоровье игрока в половинках сердца (20 = 10 сердец, 0 = пал окончательно).
scoreboard objectives add tldb.died deathCount
scoreboard objectives add tldb.hp dummy
# Память горы о спасениях Сердцем горы (игровые секунды двух последних спасений) — MountainHeart.
scoreboard objectives add tldb.hs1 dummy
scoreboard objectives add tldb.hs2 dummy
scoreboard objectives add tldb.hearts dummy "❤"
scoreboard objectives add tldb.tmp dummy
scoreboard objectives setdisplay list tldb.hearts
scoreboard players set #2 tldb.tmp 2
# Общие счётчики модулей mobs/creepers/infected.
scoreboard objectives add tldb.fuse dummy
scoreboard objectives add tldb.dx dummy
scoreboard objectives add tldb.dz dummy
scoreboard players set #-1 tldb.tmp -1
scoreboard players set #280 tldb.tmp 280
scoreboard objectives add tldb.light dummy
# Выключатели игровых модулей (1 — вкл, 0 — выкл; по умолчанию вкл). Модули читают их в моде tldb_fixes.
scoreboard objectives add tldb.modules dummy
execute unless score #heart_detonation tldb.modules = #heart_detonation tldb.modules run scoreboard players set #heart_detonation tldb.modules 1
