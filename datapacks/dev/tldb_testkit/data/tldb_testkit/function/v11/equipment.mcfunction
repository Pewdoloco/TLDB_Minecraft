# Four tagged ordinary items, no overwriting of the player's gear, no world changes.
execute unless entity @s[type=minecraft:player] run return fail
execute if entity @s[nbt={Inventory:[{Slot:0b}]}] run return run tellraw @s {"text":"Для проверки экипировки освободи первые четыре слота хотбара. Вещи не заменялись.","color":"yellow"}
execute if entity @s[nbt={Inventory:[{Slot:1b}]}] run return run tellraw @s {"text":"Для проверки экипировки освободи первые четыре слота хотбара. Вещи не заменялись.","color":"yellow"}
execute if entity @s[nbt={Inventory:[{Slot:2b}]}] run return run tellraw @s {"text":"Для проверки экипировки освободи первые четыре слота хотбара. Вещи не заменялись.","color":"yellow"}
execute if entity @s[nbt={Inventory:[{Slot:3b}]}] run return run tellraw @s {"text":"Для проверки экипировки освободи первые четыре слота хотбара. Вещи не заменялись.","color":"yellow"}
item replace entity @s hotbar.0 with minecraft:iron_sword[minecraft:custom_data={tldb_equipment_test:1b,tldb_test11:1b}]
item replace entity @s hotbar.1 with minecraft:iron_pickaxe[minecraft:custom_data={tldb_equipment_test:1b,tldb_test11:1b}]
item replace entity @s hotbar.2 with minecraft:bow[minecraft:custom_data={tldb_equipment_test:1b,tldb_test11:1b}]
item replace entity @s hotbar.3 with minecraft:shield[minecraft:custom_data={tldb_equipment_test:1b,tldb_test11:1b}]
tellraw @s {"text":"Экипировка подготовлена. F5: выбери пустую руку, затем каждый тестовый предмет. Взятый предмет должен исчезать с тела. Проверь ходьбу, приседание и бег.","color":"aqua"}
tellraw @s {"text":"Переложи тестовый щит во вторую руку: он должен остаться в руке, а при блокировании подниматься. Проверь с мечом и с пустой основной рукой.","color":"aqua"}
tellraw @s {"text":"Для сетевой проверки пусть второй игрок посмотрит на тебя. Очистка только тестовых предметов: /function tldb_testkit:v11/equipment_off. Редактор: настройки управления → Enhanced Equipment Display; клавиша пока не назначена, чтобы не конфликтовать с Iris.","color":"gray"}
