execute unless entity @s[type=minecraft:player] run return fail
clear @s *[minecraft:custom_data~{tldb_equipment_test:1b}]
tellraw @s {"text":"Тестовая экипировка удалена из твоего инвентаря и рук. Выброшенные вещи можно подобрать и повторить эту команду. Личные вещи сохранены.","color":"gray"}
