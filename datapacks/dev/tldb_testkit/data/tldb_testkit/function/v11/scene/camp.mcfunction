function tldb_testkit:v11/scene/base
place template tldb:cave_camp ~12 ~1 ~12
tp @s ~14.5 ~1 ~9.5 0 0
tellraw @s {"text": "Осмотри стоянку: крепь, печь, кровать, сундук с припасами и рельсы до завала.", "color": "gray"}
tellraw @s {"text": "Команда размещает шаблон. Естественная генерация проверяется в новых пещерных чанках.", "color": "gray"}
