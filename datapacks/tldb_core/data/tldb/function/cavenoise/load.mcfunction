# Пещерные шумы: звуки Cave Dweller из настоящей пещерной полости рядом, а не «в голове» игрока.
scoreboard objectives add tldb.cnoise dummy
scoreboard objectives add tldb.cn_try dummy
schedule function tldb:cavenoise/tick 1s replace
