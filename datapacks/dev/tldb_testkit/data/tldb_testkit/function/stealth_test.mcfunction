# Скрытность и сет серебра: зомби без ИИ в 16 бл. к востоку; над хотбаром — с какого расстояния он заметит тебя
# сейчас (и без сета). Стой на месте, надевай и снимай части — число меняется. Убрать: stealth_test_off.
tag @s add tldb.dbg_stealth
summon minecraft:zombie ~16 ~ ~ {NoAI:1b,PersistenceRequired:1b,Silent:1b,Tags:["tldb.stealth_dummy"]}
