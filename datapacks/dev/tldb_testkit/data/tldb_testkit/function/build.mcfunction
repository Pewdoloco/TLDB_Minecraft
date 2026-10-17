# Полигон: платформа, барьеры, постройки, пульт. Запускать при загруженной области (forceload).
fill 1000 251 1000 1063 258 1063 minecraft:air
fill 1000 250 1000 1063 250 1063 minecraft:smooth_stone
fill 999 250 999 1064 255 999 minecraft:barrier
fill 999 250 1064 1064 255 1064 minecraft:barrier
fill 999 250 999 999 255 1064 minecraft:barrier
fill 1064 250 999 1064 255 1064 minecraft:barrier
function tldb_testkit:build_houses
setblock 1003 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/01",auto:0b,TrackOutput:0b}
setblock 1003 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1003 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Ночь\"", "\"\"", "\"\"", "\"\""]}}
setblock 1007 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/02",auto:0b,TrackOutput:0b}
setblock 1007 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1007 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"День\"", "\"\"", "\"\"", "\"\""]}}
setblock 1011 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/03",auto:0b,TrackOutput:0b}
setblock 1011 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1011 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Зомби x10\"", "\"\"", "\"\"", "\"\""]}}
setblock 1015 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/04",auto:0b,TrackOutput:0b}
setblock 1015 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1015 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Орда\"", "\"30 зомби\"", "\"\"", "\"\""]}}
setblock 1019 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/05",auto:0b,TrackOutput:0b}
setblock 1019 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1019 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Скелеты x5\"", "\"\"", "\"\"", "\"\""]}}
setblock 1023 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/06",auto:0b,TrackOutput:0b}
setblock 1023 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1023 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Пауки x5\"", "\"\"", "\"\"", "\"\""]}}
setblock 1027 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/07",auto:0b,TrackOutput:0b}
setblock 1027 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1027 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Криперы x5\"", "\"\"", "\"\"", "\"\""]}}
setblock 1031 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/08",auto:0b,TrackOutput:0b}
setblock 1031 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1031 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Ядерный\"", "\"крипер\"", "\"\"", "\"\""]}}
setblock 1035 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/09",auto:0b,TrackOutput:0b}
setblock 1035 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1035 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Корова\"", "\"с паразитом\"", "\"\"", "\"\""]}}
setblock 1039 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/10",auto:0b,TrackOutput:0b}
setblock 1039 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1039 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Дикие коровы\"", "\"x5 (шанс 1/20)\"", "\"\"", "\"\""]}}
setblock 1043 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/11",auto:0b,TrackOutput:0b}
setblock 1043 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1043 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Пещерный\"", "\"житель\"", "\"\"", "\"\""]}}
setblock 1047 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/12",auto:0b,TrackOutput:0b}
setblock 1047 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1047 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Шахтёры x3\"", "\"камен. кирка\"", "\"\"", "\"\""]}}
setblock 1051 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/13",auto:0b,TrackOutput:0b}
setblock 1051 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1051 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Убрать\"", "\"всех мобов\"", "\"\"", "\"\""]}}
setblock 1055 251 1004 minecraft:command_block[facing=up]{Command:"function tldb_testkit:p/14",auto:0b,TrackOutput:0b}
setblock 1055 252 1004 minecraft:stone_button[face=floor,facing=north]
setblock 1055 251 1003 minecraft:oak_wall_sign[facing=north]{front_text:{messages:["\"Починить\"", "\"постройки\"", "\"\"", "\"\""]}}
