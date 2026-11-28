tp @s 1032 251 1001 0 0
tellraw @s {"text":"Полигон: пульт перед тобой, постройки в конце платформы. Вернуться: /spawnpoint не меняется — /kill или /tp.","color":"gray"}
tellraw @s {"text":"[Тесты 1.1]","color":"aqua","clickEvent":{"action":"run_command","value":"/function tldb_testkit:v11/menu"}}
