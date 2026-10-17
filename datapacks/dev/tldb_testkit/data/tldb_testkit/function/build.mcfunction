# Полигон: платформа, барьеры, постройки, пульт. Запускать при загруженной области (forceload).
fill 1000 251 1000 1063 258 1063 minecraft:air
fill 1000 250 1000 1063 250 1063 minecraft:smooth_stone
fill 999 250 999 1064 255 999 minecraft:barrier
fill 999 250 1064 1064 255 1064 minecraft:barrier
fill 999 250 999 999 255 1064 minecraft:barrier
fill 1064 250 999 1064 255 1064 minecraft:barrier
function tldb_testkit:build_houses
setblock 1004 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/01",auto:0b,TrackOutput:0b}
setblock 1004 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1004 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Ночь\"", "\"\"", "\"\"", "\"\""]}}
setblock 1008 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/02",auto:0b,TrackOutput:0b}
setblock 1008 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1008 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"День\"", "\"\"", "\"\"", "\"\""]}}
setblock 1012 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/03",auto:0b,TrackOutput:0b}
setblock 1012 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1012 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Зомби x10\"", "\"\"", "\"\"", "\"\""]}}
setblock 1016 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/04",auto:0b,TrackOutput:0b}
setblock 1016 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1016 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Орда\"", "\"30 зомби\"", "\"\"", "\"\""]}}
setblock 1020 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/05",auto:0b,TrackOutput:0b}
setblock 1020 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1020 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Скелеты x5\"", "\"\"", "\"\"", "\"\""]}}
setblock 1024 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/06",auto:0b,TrackOutput:0b}
setblock 1024 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1024 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Пауки x5\"", "\"\"", "\"\"", "\"\""]}}
setblock 1028 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/07",auto:0b,TrackOutput:0b}
setblock 1028 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1028 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Криперы x5\"", "\"\"", "\"\"", "\"\""]}}
setblock 1032 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/08",auto:0b,TrackOutput:0b}
setblock 1032 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1032 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Ядерный\"", "\"крипер\"", "\"\"", "\"\""]}}
setblock 1036 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/09",auto:0b,TrackOutput:0b}
setblock 1036 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1036 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Корова\"", "\"с паразитом\"", "\"\"", "\"\""]}}
setblock 1040 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/10",auto:0b,TrackOutput:0b}
setblock 1040 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1040 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Дикие коровы\"", "\"x5 (шанс 1/20)\"", "\"\"", "\"\""]}}
setblock 1044 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/11",auto:0b,TrackOutput:0b}
setblock 1044 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1044 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Пещерный\"", "\"житель\"", "\"\"", "\"\""]}}
setblock 1048 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/12",auto:0b,TrackOutput:0b}
setblock 1048 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1048 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Убрать\"", "\"всех мобов\"", "\"\"", "\"\""]}}
setblock 1053 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/13",auto:0b,TrackOutput:0b}
setblock 1053 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1053 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Починить\"", "\"постройки\"", "\"\"", "\"\""]}}
