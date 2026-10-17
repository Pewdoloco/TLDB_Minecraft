# Выполняется от лица хозяина (at @s). Крипер-паразит масштаба 1/16 верхом на хозяине.
tag @s add tldb.p_host
summon minecraft:creeper ~ ~ ~ {ExplosionRadius:3,Tags:["tldb.parasite","tldb.init","tldb.parasite_new"],attributes:[{id:"minecraft:generic.scale",base:0.0625d}],active_effects:[{id:"minecraft:invisibility",duration:-1,amplifier:0,show_particles:0b,show_icon:0b,ambient:1b}]}
ride @e[type=minecraft:creeper,tag=tldb.parasite_new,distance=..1,limit=1,sort=nearest] mount @s
# Enhanced AI: верхом крипер «не на земле» → считался падающим и не поджигался; и не ломать «транспорт».
execute as @e[type=minecraft:creeper,tag=tldb.parasite_new] run data modify entity @s NeoForgeData.insanelib.nbt_tags.enhancedai.disable_falling_swelling.disable_falling_swelling set value 0b
execute as @e[type=minecraft:creeper,tag=tldb.parasite_new] run data modify entity @s NeoForgeData.insanelib.nbt_tags.enhancedai.anti-cheese.break_vehicle set value 0b
# Ванильный поджиг: Enhanced AI не трогает паразита (сквозь стены, на ходу, по кругу, «злой», штурм).
# Радиус 3 вместо 4 из оригинала: «умный подрыв» Enhanced AI берёт дистанцию поджига от силы взрыва,
# при 3 она совпадает с ванильной — подходит вплотную и шипит.
execute as @e[type=minecraft:creeper,tag=tldb.parasite_new] run data merge entity @s {NeoForgeData:{insanelib:{nbt_tags:{enhancedai:{creeper_swell:{ignore_walls:0b,walking_fuse:0b,beta_strafe:0b,angry:0b,breach:0b}}}}}}
tag @e[type=minecraft:creeper,tag=tldb.parasite_new] remove tldb.parasite_new
