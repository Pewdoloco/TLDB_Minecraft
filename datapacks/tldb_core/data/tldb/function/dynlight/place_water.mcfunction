$setblock ~ ~ ~ minecraft:light[level=$(level),waterlogged=true]
$summon minecraft:marker ~ ~ ~ {Tags:["tldb.dl"],data:{level:$(level)}}
scoreboard players operation @e[type=minecraft:marker,tag=tldb.dl,distance=..0.3,limit=1] tldb.light = @s tldb.light
