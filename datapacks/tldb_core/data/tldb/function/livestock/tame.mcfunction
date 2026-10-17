# Enhanced AI хранит характер животного в данных (InsaneLib data keys, читаются на лету):
# neutral — даёт сдачи, hostile — нападает первым. Домашним — обнулить.
tag @s add tldb.domestic
data modify entity @s NeoForgeData.insanelib.nbt_tags.enhancedai.animal_scared_attack.neutral set value 0b
data modify entity @s NeoForgeData.insanelib.nbt_tags.enhancedai.animal_scared_attack.hostile set value 0b
