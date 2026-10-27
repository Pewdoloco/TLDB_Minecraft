# Подсчёт останков Fallen Adventurers в пещерах: 64 чанка у (1600,1600), сначала forceload add 1600 1600 1727 1727.
# #deep / #mid — обычные пещерные (Y −62…0 / 1…55), #rdeep / #rmid — богатые. Подсчёт стирает останки (только временный мир).
scoreboard objectives add tk_sk dummy
scoreboard players set #deep tk_sk 0
scoreboard players set #mid tk_sk 0
scoreboard players set #rdeep tk_sk 0
scoreboard players set #rmid tk_sk 0
execute store result score #n tk_sk run fill 1600 -62 1600 1615 0 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1600 1615 0 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1600 1615 55 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1600 1615 55 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1616 1615 0 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1616 1615 0 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1616 1615 55 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1616 1615 55 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1632 1615 0 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1632 1615 0 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1632 1615 55 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1632 1615 55 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1648 1615 0 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1648 1615 0 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1648 1615 55 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1648 1615 55 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1664 1615 0 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1664 1615 0 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1664 1615 55 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1664 1615 55 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1680 1615 0 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1680 1615 0 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1680 1615 55 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1680 1615 55 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1696 1615 0 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1696 1615 0 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1696 1615 55 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1696 1615 55 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1712 1615 0 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 -62 1712 1615 0 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1712 1615 55 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1600 1 1712 1615 55 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1600 1631 0 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1600 1631 0 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1600 1631 55 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1600 1631 55 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1616 1631 0 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1616 1631 0 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1616 1631 55 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1616 1631 55 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1632 1631 0 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1632 1631 0 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1632 1631 55 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1632 1631 55 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1648 1631 0 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1648 1631 0 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1648 1631 55 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1648 1631 55 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1664 1631 0 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1664 1631 0 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1664 1631 55 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1664 1631 55 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1680 1631 0 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1680 1631 0 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1680 1631 55 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1680 1631 55 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1696 1631 0 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1696 1631 0 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1696 1631 55 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1696 1631 55 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1712 1631 0 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 -62 1712 1631 0 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1712 1631 55 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1616 1 1712 1631 55 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1600 1647 0 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1600 1647 0 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1600 1647 55 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1600 1647 55 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1616 1647 0 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1616 1647 0 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1616 1647 55 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1616 1647 55 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1632 1647 0 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1632 1647 0 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1632 1647 55 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1632 1647 55 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1648 1647 0 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1648 1647 0 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1648 1647 55 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1648 1647 55 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1664 1647 0 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1664 1647 0 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1664 1647 55 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1664 1647 55 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1680 1647 0 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1680 1647 0 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1680 1647 55 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1680 1647 55 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1696 1647 0 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1696 1647 0 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1696 1647 55 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1696 1647 55 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1712 1647 0 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 -62 1712 1647 0 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1712 1647 55 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1632 1 1712 1647 55 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1600 1663 0 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1600 1663 0 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1600 1663 55 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1600 1663 55 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1616 1663 0 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1616 1663 0 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1616 1663 55 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1616 1663 55 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1632 1663 0 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1632 1663 0 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1632 1663 55 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1632 1663 55 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1648 1663 0 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1648 1663 0 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1648 1663 55 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1648 1663 55 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1664 1663 0 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1664 1663 0 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1664 1663 55 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1664 1663 55 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1680 1663 0 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1680 1663 0 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1680 1663 55 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1680 1663 55 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1696 1663 0 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1696 1663 0 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1696 1663 55 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1696 1663 55 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1712 1663 0 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 -62 1712 1663 0 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1712 1663 55 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1648 1 1712 1663 55 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1600 1679 0 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1600 1679 0 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1600 1679 55 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1600 1679 55 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1616 1679 0 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1616 1679 0 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1616 1679 55 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1616 1679 55 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1632 1679 0 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1632 1679 0 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1632 1679 55 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1632 1679 55 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1648 1679 0 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1648 1679 0 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1648 1679 55 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1648 1679 55 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1664 1679 0 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1664 1679 0 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1664 1679 55 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1664 1679 55 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1680 1679 0 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1680 1679 0 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1680 1679 55 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1680 1679 55 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1696 1679 0 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1696 1679 0 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1696 1679 55 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1696 1679 55 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1712 1679 0 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 -62 1712 1679 0 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1712 1679 55 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1664 1 1712 1679 55 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1600 1695 0 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1600 1695 0 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1600 1695 55 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1600 1695 55 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1616 1695 0 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1616 1695 0 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1616 1695 55 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1616 1695 55 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1632 1695 0 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1632 1695 0 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1632 1695 55 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1632 1695 55 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1648 1695 0 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1648 1695 0 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1648 1695 55 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1648 1695 55 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1664 1695 0 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1664 1695 0 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1664 1695 55 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1664 1695 55 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1680 1695 0 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1680 1695 0 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1680 1695 55 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1680 1695 55 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1696 1695 0 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1696 1695 0 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1696 1695 55 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1696 1695 55 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1712 1695 0 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 -62 1712 1695 0 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1712 1695 55 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1680 1 1712 1695 55 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1600 1711 0 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1600 1711 0 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1600 1711 55 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1600 1711 55 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1616 1711 0 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1616 1711 0 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1616 1711 55 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1616 1711 55 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1632 1711 0 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1632 1711 0 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1632 1711 55 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1632 1711 55 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1648 1711 0 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1648 1711 0 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1648 1711 55 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1648 1711 55 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1664 1711 0 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1664 1711 0 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1664 1711 55 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1664 1711 55 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1680 1711 0 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1680 1711 0 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1680 1711 55 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1680 1711 55 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1696 1711 0 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1696 1711 0 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1696 1711 55 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1696 1711 55 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1712 1711 0 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 -62 1712 1711 0 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1712 1711 55 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1696 1 1712 1711 55 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1600 1727 0 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1600 1727 0 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1600 1727 55 1615 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1600 1727 55 1615 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1616 1727 0 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1616 1727 0 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1616 1727 55 1631 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1616 1727 55 1631 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1632 1727 0 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1632 1727 0 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1632 1727 55 1647 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1632 1727 55 1647 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1648 1727 0 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1648 1727 0 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1648 1727 55 1663 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1648 1727 55 1663 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1664 1727 0 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1664 1727 0 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1664 1727 55 1679 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1664 1727 55 1679 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1680 1727 0 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1680 1727 0 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1680 1727 55 1695 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1680 1727 55 1695 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1696 1727 0 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1696 1727 0 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1696 1727 55 1711 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1696 1727 55 1711 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1712 1727 0 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rdeep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 -62 1712 1727 0 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #deep tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1712 1727 55 1727 minecraft:air replace #tldb_testkit:rich_skeletons
scoreboard players operation #rmid tk_sk += #n tk_sk
execute store result score #n tk_sk run fill 1712 1 1712 1727 55 1727 minecraft:air replace #tldb_testkit:cave_skeletons
scoreboard players operation #mid tk_sk += #n tk_sk
