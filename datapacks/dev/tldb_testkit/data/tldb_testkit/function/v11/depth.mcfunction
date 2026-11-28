# Контролируемый горный массив, два пещерных этажа, поверхность и тонкая крыша.
execute in minecraft:overworld run forceload add 1344 1184 1375 1215
schedule function tldb_testkit:v11/scene/depth 3s replace
tellraw @s {"text":"Готовится горный тест. Через 3 секунды проверки выполнятся автоматически, результат попадёт в журнал. Осмотр — /tp 1360 270 1200, затем /tldb depth inspect. Освободить чанки — /function tldb_testkit:v11/depth_unload","color":"aqua"}
