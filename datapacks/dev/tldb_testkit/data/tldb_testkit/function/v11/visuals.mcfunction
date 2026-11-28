execute in minecraft:overworld run forceload add 1392 1184 1487 1343
schedule function tldb_testkit:v11/visual/build 3s replace
tellraw @s {"text":"Готовятся одинаковые сцены для шейдеров и воды. Автопрогон — /tldb_visual start baseline или /tldb_visual start имя_шейдера.zip. Остановка — /tldb_visual stop. Чанки — /function tldb_testkit:v11/visual/unload","color":"aqua"}
