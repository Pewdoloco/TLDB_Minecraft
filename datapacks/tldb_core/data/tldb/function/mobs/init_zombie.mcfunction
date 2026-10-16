# Ванильная ломка дверей: в ваниле шанс = региональная сложность × 10%, и в молодом мире он ≈ 0.
# Даём флаг сразу части зомби — ломают деревянные двери ванильной анимацией (работает только на Hard).
tag @s add tldb.init
execute if predicate tldb:chance_door_breaker run data merge entity @s {CanBreakDoors:1b}
