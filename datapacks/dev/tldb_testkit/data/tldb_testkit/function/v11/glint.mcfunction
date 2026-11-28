# Used by the client compare only after the server has saved the player state.
execute unless entity @s[type=minecraft:player,tag=tldb.visual_owner] run return 0
tldb dev visual_clear
function tldb_testkit:v11/visual/busy_cave
execute in minecraft:overworld run summon minecraft:armor_stand 1416.5 236 1209.5 {Tags:["tk.visual","tk.glint_control"],NoGravity:1b,Invulnerable:1b,NoBasePlate:1b,ShowArms:1b,Rotation:[180f,0f]}
schedule function tldb_testkit:v11/visual/glint_prepare 3s replace
