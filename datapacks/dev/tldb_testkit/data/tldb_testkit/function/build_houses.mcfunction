# Постройки + пол и барьеры (вызывается и кнопкой «Починить постройки»)
fill 1000 250 1000 1063 250 1063 minecraft:smooth_stone
fill 1000 247 1000 1063 249 1063 minecraft:air
fill 999 250 999 1064 255 999 minecraft:barrier
fill 999 250 1064 1064 255 1064 minecraft:barrier
fill 999 250 999 999 255 1064 minecraft:barrier
fill 1064 250 999 1064 255 1064 minecraft:barrier
kill @e[x=1000,y=246,z=1000,dx=64,dy=44,dz=64,type=minecraft:item]
fill 1006 251 1040 1014 255 1048 minecraft:air
fill 1006 251 1040 1014 254 1048 minecraft:oak_planks hollow
fill 1006 255 1040 1014 255 1048 minecraft:oak_planks
fill 1007 251 1041 1013 254 1047 minecraft:air
setblock 1008 252 1040 minecraft:glass_pane
setblock 1012 252 1040 minecraft:glass_pane
setblock 1006 252 1044 minecraft:glass_pane
setblock 1014 252 1044 minecraft:glass_pane
setblock 1010 251 1040 minecraft:oak_door[half=lower,facing=north,hinge=left,open=false]
setblock 1010 252 1040 minecraft:oak_door[half=upper,facing=north,hinge=left,open=false]
fill 1024 251 1040 1032 255 1048 minecraft:air
fill 1024 251 1040 1032 254 1048 minecraft:stone_bricks hollow
fill 1024 255 1040 1032 255 1048 minecraft:stone_bricks
fill 1025 251 1041 1031 254 1047 minecraft:air
setblock 1026 252 1040 minecraft:glass_pane
setblock 1030 252 1040 minecraft:glass_pane
setblock 1024 252 1044 minecraft:glass_pane
setblock 1032 252 1044 minecraft:glass_pane
setblock 1028 251 1040 minecraft:iron_door[half=lower,facing=north,hinge=left,open=false]
setblock 1028 252 1040 minecraft:iron_door[half=upper,facing=north,hinge=left,open=false]
setblock 1029 252 1039 minecraft:stone_button[face=wall,facing=north]
setblock 1029 252 1041 minecraft:stone_button[face=wall,facing=south]
fill 1042 251 1040 1050 255 1048 minecraft:air
fill 1042 251 1040 1050 254 1048 minecraft:deepslate_bricks hollow
fill 1042 255 1040 1050 255 1048 minecraft:deepslate_bricks
fill 1043 251 1041 1049 254 1047 minecraft:air
setblock 1044 252 1040 minecraft:iron_bars
setblock 1048 252 1040 minecraft:iron_bars
setblock 1042 252 1044 minecraft:iron_bars
setblock 1050 252 1044 minecraft:iron_bars
setblock 1046 251 1040 minecraft:iron_door[half=lower,facing=north,hinge=left,open=false]
setblock 1046 252 1040 minecraft:iron_door[half=upper,facing=north,hinge=left,open=false]
setblock 1047 252 1039 minecraft:stone_button[face=wall,facing=north]
setblock 1047 252 1041 minecraft:stone_button[face=wall,facing=south]
fill 1054 251 1040 1062 251 1048 minecraft:oak_fence hollow
fill 1055 251 1041 1061 251 1047 minecraft:air
setblock 1058 251 1040 minecraft:oak_fence_gate[facing=north,open=false]
