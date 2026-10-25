# Ядерный крипер: 3x здоровье, радиус взрыва 6 (ванильный 3, как у заряженного), «радиационное» облако после взрыва.
tag @s add tldb.nuke
attribute @s minecraft:generic.max_health base set 60
data merge entity @s {Health:60f,ExplosionRadius:6b}
function tldb:creepers/nuke_effects
