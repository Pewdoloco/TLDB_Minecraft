# Повторная проверка «домашности» в момент контакта: поводок/имя/корм могли появиться позже.
function tldb:infected/check_domestic
execute if entity @s[tag=tldb.domestic] run return 0
execute if predicate tldb:chance_infect run function tldb:infected/infect
