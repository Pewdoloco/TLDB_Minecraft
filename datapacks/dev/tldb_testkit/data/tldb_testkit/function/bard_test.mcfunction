# Лук Барда: лук, чёрные стрелы (2–4), 16 обычных и зомби без ИИ в 12 бл. к востоку как мишень.
# Повторно лук не выдаётся (уникальный) — сброс: /scoreboard players reset * tldb.unique
loot give @s loot tldb:unique/bard_bow
loot give @s loot tldb:finds/black_arrow
loot give @s loot tldb:finds/black_arrow
give @s minecraft:arrow 16
summon minecraft:zombie ~12 ~ ~ {NoAI:1b,PersistenceRequired:1b,Tags:["tldb.bard_dummy"],attributes:[{id:"minecraft:generic.max_health",base:200d}],Health:200f}
