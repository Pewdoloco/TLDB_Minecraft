# TASK-0009 / TEST-0027. Does not build, summon or change player state; explicit prepare is required.
tellraw @s {"text":"Cave Dweller: только smoke_skel, один игрок Survival. Сначала прочитай docs/modules/dweller-pilot.md. Снимок/восстановление — отдельная команда, общий clean не подходит.","color":"gold"}
tellraw @s {"text":"[Статус пилота]","color":"aqua","clickEvent":{"action":"run_command","value":"/tldb dev dweller_pilot"}}
tellraw @s {"text":"[Подготовить снимок]","color":"aqua","clickEvent":{"action":"run_command","value":"/tldb dev dweller_pilot prepare"}}
tellraw @s {"text":"[Свободный контроль]","color":"aqua","clickEvent":{"action":"run_command","value":"/tldb dev dweller_pilot start free"}}
tellraw @s {"text":"[Завершить и восстановить]","color":"yellow","clickEvent":{"action":"run_command","value":"/tldb dev dweller_pilot end"}}
tellraw @s {"text":"Результат записывается вручную: /tldb dev dweller_pilot mark PASS|FAIL|INCONCLUSIVE <причина>. Наблюдение не означает PASS.","color":"gray"}
