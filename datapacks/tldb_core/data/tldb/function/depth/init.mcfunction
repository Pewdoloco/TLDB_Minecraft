# Опасность растёт с глубиной (по высоте появления, один раз). Зоны ГДД:
#   выше 0 — без изменений; 0…-40 — +40% здоровья, +20% урона; ниже -40 — +80% здоровья, +40% урона.
tag @s add tldb.init_d
execute if entity @s[y=-40,dy=40] run return run function tldb:depth/buff {hp:0.4,dmg:0.2}
execute if entity @s[y=-200,dy=160] run function tldb:depth/buff {hp:0.8,dmg:0.4}
