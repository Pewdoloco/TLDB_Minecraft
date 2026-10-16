# Взрыв как у обычного крипера (радиус 3, уважает mobGriefing): невидимый крипер с нулевым фитилём.
summon minecraft:creeper ~ ~0.3 ~ {Fuse:0s,ignited:1b,ExplosionRadius:3b,Silent:1b,PersistenceRequired:1b,Tags:["tldb.init","tldb.blast"],active_effects:[{id:"minecraft:invisibility",duration:40,amplifier:0,show_particles:0b}]}
tag @s remove tldb.infected
kill @s
