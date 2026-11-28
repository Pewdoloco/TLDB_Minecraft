function tldb_testkit:v11/scene/clear
clear @s *[minecraft:custom_data~{tldb_test11:1b}]
tellraw @s {"text":"Тестовые сущности и помеченные расходники убраны. Вернуться можно через /tp. Режим игры и переключатели меняются отдельно.","color":"gray"}
