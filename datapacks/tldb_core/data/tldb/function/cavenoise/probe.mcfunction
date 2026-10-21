# Точка звука — открытая тёмная полость: воздух (с запасом вверх и вширь — не узкий прокопанный ход), без вида на небо.
# Толща породы, вода и поверхность не подходят.
$execute positioned ~$(dx) ~$(dy) ~$(dz) if function tldb:cavenoise/is_cave run function tldb:cavenoise/play {n:$(n)}
