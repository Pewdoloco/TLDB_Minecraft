function tldb_testkit:v11/scene/base
fill ~3 ~1 ~16 ~15 ~1 ~16 minecraft:rail[shape=east_west]
fill ~17 ~1 ~16 ~40 ~1 ~27 minecraft:smooth_stone
fill ~17 ~2 ~16 ~39 ~2 ~16 minecraft:rail[shape=east_west]
fill ~40 ~2 ~17 ~40 ~2 ~26 minecraft:rail[shape=north_south]
fill ~41 ~1 ~27 ~41 ~1 ~30 minecraft:smooth_stone
fill ~41 ~2 ~28 ~41 ~2 ~30 minecraft:rail[shape=north_south]
setblock ~16 ~1 ~16 minecraft:rail[shape=ascending_east]
setblock ~40 ~2 ~16 minecraft:rail[shape=south_west]
setblock ~40 ~2 ~27 minecraft:rail[shape=north_east]
setblock ~41 ~2 ~27 minecraft:rail[shape=south_west]
function tldb_testkit:v11/scene/railway_train
tellraw @s {"text":"Сцепи печную вагонетку с сундуком, заправь и сними тормоз. Поезд должен пройти подъём и одиночный поворот, затем остановиться на двух соседних поворотах (1240 238 1227), сохранив цепь.","color":"gray"}
tellraw @s {"text":"Присед + ПКМ пустой рукой покажет причину остановки. Перед перестройкой пути поставь ручной тормоз.","color":"gray"}
tellraw @s {"text":"[Вернуться к станционному тесту]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/railway"}}
