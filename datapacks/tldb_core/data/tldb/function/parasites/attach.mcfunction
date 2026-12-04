# Выполняется от лица хозяина (at @s). Крипер-паразит масштаба 1/16 верхом на хозяине.
tag @s add tldb.p_host
# TASK-0022 / BUG-0016: seed effective EAI keys before join callbacks initialise the goal.
summon minecraft:creeper ~ ~ ~ {ExplosionRadius:3,Tags:["tldb.parasite","tldb.init","tldb.parasite_new"],NeoForgeData:{enhancedai:{disable_falling_swelling:{disable_falling_swelling:0b},"anti-cheese":{break_vehicle:0b},creeper_swell:{ignore_walls:0b,walking_fuse:0b,beta_strafe:0b,angry:0b,breach:0b}}},attributes:[{id:"minecraft:generic.scale",base:0.0625d}],active_effects:[{id:"minecraft:invisibility",duration:-1,amplifier:0,show_particles:0b,show_icon:0b,ambient:1b}]}
ride @e[type=minecraft:creeper,tag=tldb.parasite_new,distance=..1,limit=1,sort=nearest] mount @s
# Исключения EAI заданы в summon; сохранённые паразиты подготавливаются ParasiteEaiCompat при join.
# DisableFallingSwelling управляет causeFallDamage, а не общим запретом поджига верхом.
# Радиус 3 вместо 4 из оригинала: «умный подрыв» Enhanced AI берёт дистанцию поджига от силы взрыва,
# при 3 она совпадает с ванильной — подходит вплотную и шипит.
tag @e[type=minecraft:creeper,tag=tldb.parasite_new] remove tldb.parasite_new
