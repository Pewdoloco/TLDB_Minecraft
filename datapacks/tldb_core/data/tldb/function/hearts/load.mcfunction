# Расколотые сердца: каждая смерть навсегда отнимает сердце, на последнем — окончательная смерть.
# tldb.hp — макс. здоровье игрока в половинках сердца (20 = 10 сердец, 0 = пал окончательно).
scoreboard objectives add tldb.died deathCount
scoreboard objectives add tldb.hp dummy
scoreboard objectives add tldb.hearts dummy "❤"
scoreboard objectives add tldb.tmp dummy
scoreboard objectives setdisplay list tldb.hearts
scoreboard players set #2 tldb.tmp 2
