# Сброс полигона в исходное состояние (кнопка пульта)
kill @e[x=1000,y=246,z=1000,dx=64,dy=44,dz=64,type=!minecraft:player]
fill 1000 251 1000 1063 258 1063 minecraft:air
fill 1000 259 1000 1063 266 1063 minecraft:air
fill 1000 267 1000 1063 274 1063 minecraft:air
fill 1000 275 1000 1063 282 1063 minecraft:air
fill 1000 283 1000 1063 290 1063 minecraft:air
fill 1000 247 1000 1063 249 1063 minecraft:air
function tldb_testkit:build
kill @e[x=1000,y=246,z=1000,dx=64,dy=44,dz=64,type=minecraft:item]
tellraw @a[distance=..96] {"text":"Полигон сброшен в исходное состояние.","color":"gray"}
