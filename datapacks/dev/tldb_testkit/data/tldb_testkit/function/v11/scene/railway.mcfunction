function tldb_testkit:v11/scene/base
fill ~5 ~1 ~8 ~90 ~1 ~8 minecraft:rail[shape=east_west]
fill ~3 ~1 ~16 ~94 ~1 ~16 minecraft:rail[shape=east_west]
fill ~24 ~1 ~15 ~44 ~2 ~15 minecraft:deepslate_bricks
fill ~24 ~1 ~17 ~44 ~2 ~17 minecraft:deepslate_bricks
fill ~8 ~1 ~8 ~14 ~1 ~8 minecraft:powered_rail[shape=east_west]
fill ~37 ~1 ~8 ~41 ~1 ~8 minecraft:powered_rail[shape=east_west]
fill ~64 ~1 ~8 ~68 ~1 ~8 minecraft:powered_rail[shape=east_west]
fill ~37 ~ ~8 ~41 ~ ~8 minecraft:redstone_block
fill ~64 ~ ~8 ~68 ~ ~8 minecraft:redstone_block
fill ~85 ~1 ~8 ~90 ~1 ~8 minecraft:powered_rail[shape=east_west,powered=false]
fill ~84 ~1 ~16 ~85 ~1 ~16 minecraft:powered_rail[shape=east_west,powered=false]
fill ~89 ~1 ~16 ~94 ~1 ~16 minecraft:powered_rail[shape=east_west,powered=false]
setblock ~84 ~1 ~17 minecraft:lever[face=floor,facing=west,powered=false]
setblock ~7 ~1 ~8 minecraft:stone
summon minecraft:minecart ~8.5 ~1.1 ~8.5 {Tags:["tldb.test11","tldb.test11.passenger"]}
function tldb_testkit:v11/scene/railway_train
tag @e[type=minecraft:furnace_minecart,tag=tldb.test11.engine,distance=..25,limit=1] add tldb.test11.railway_straight
give @s minecraft:iron_block[minecraft:custom_data={tldb_test11:1b}] 1
give @s minecraft:shears[minecraft:custom_data={tldb_test11:1b}] 1
tellraw @s {"text":"Одиночная вагонетка на соседнем пути нужна для /function tldb_testkit:v11/depart. Для управления локомотивом садись в обычную вагонетку за сундуком в сцепленном составе.","color":"gray"}
tellraw @s {"text":"Держи цепь и присядь. Нажми ПКМ по печи, затем по сундуку. Повтори для пар сундук → пассажирская и пассажирская → воронка. Повторный выбор пары отцепляет её.","color":"gray"}
tellraw @s {"text":"Заправь печь на стоянке. ПКМ пустой рукой снимает или ставит тормоз, присед + ПКМ показывает статус. Со сцепкой поезд трогается от хвоста. На станции рычаг выпускает поезд, если ручной тормоз снят.","color":"gray"}
tellraw @s {"text":"На первой станции (1284 237 1216) проверь рычаг с включённым и выключенным ручным тормозом. На конечной проверь груз и тишину. Для проверки сохранения сцепок оставь поезд на ручном тормозе и перезапусти сервер.","color":"gray"}
tellraw @s {"text":"Выбор пары и результат сцепки тоже появляются над хотбаром. Подсказки о сцепке и топливе отображаются отдельно.","color":"gray"}
tellraw @s {"text":"[Оставить 35 секунд топлива для проверки предупреждения]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/railway_low_fuel"}}
tellraw @s {"text":"Полигон выдал блок железа и ножницы. Возьми блок в основную руку и нажми присед + ПКМ по печи на ручном тормозе. Дождись «Броня установлена» и статуса «Бронелокомотив». Вызови мобов перед отправлением. На стоянке броня снимается тем же действием с ножницами.","color":"gray"}
tellraw @s {"text":"Сидя в составе, нажимай J с предметом в основной руке. Уголь или древесный уголь заправляет печь. Пустая рука управляет тормозом. Блок железа ставит броню, ножницы снимают её на ручном тормозе. Для проверки возврата блока установи броню в выживании.","color":"gray"}
tellraw @s [{"text":"[Кадавр между вагонами]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/railway_mob"}},{"text":"  "},{"text":"[Кадавр перед локомотивом]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/railway_mob_ahead"}},{"text":"  "},{"text":"[Убрать тестовых мобов]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/railway_mob_clear"}}]
tellraw @s {"text":"[Кадавр в узком тоннеле — проверить сдавливание]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/railway_mob_tunnel"}}
tellraw @s {"text":"[Группа крепких кадавров в тоннеле — проверить толчок и повторный урон]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/railway_mob_tunnel_group"}}
tellraw @s {"text":"[Уклон и тесные повороты — сменить сцену]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/railway_turns"}}
