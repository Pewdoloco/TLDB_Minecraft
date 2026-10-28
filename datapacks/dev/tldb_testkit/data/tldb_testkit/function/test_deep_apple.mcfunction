# Проверка правила «зачарованное яблоко только в глубине» (DeepAppleLootMixin). Таблица test/ega_always даёт 3 + 1 яблока.
# Счёт: #egaHi/#gaHi — Y 100; #egaLo/#gaLo — Y −50; #egaN/#gaN — Незер. Ждём: Y 100 — 0 и 4; Y −50 — 1 и 0; Незер — 0 и 4.
scoreboard objectives add tk_ega dummy
forceload add 0 0
setblock 0 99 0 minecraft:barrier
setblock 0 -51 0 minecraft:barrier
fill -1 -50 -1 1 -48 1 minecraft:air
kill @e[type=item]
execute positioned 0 100 0 run loot spawn 0 100 0 loot tldb_testkit:test/ega_always
execute positioned 0 -50 0 run loot spawn 0 -50 0 loot tldb_testkit:test/ega_always
execute in minecraft:the_nether run forceload add 0 0
execute in minecraft:the_nether run setblock 0 63 0 minecraft:barrier
execute in minecraft:the_nether run fill -1 64 -1 1 66 1 minecraft:air
execute in minecraft:the_nether positioned 0 64 0 run loot spawn 0 64 0 loot tldb_testkit:test/ega_always
