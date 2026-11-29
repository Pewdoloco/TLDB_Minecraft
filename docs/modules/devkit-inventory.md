# Инвентарь Dev Kits

137 функций; это статические прямые эффекты, вызываемые функции читать транзитивно. Отсутствие команды в строке не доказывает безопасность вызова. Полигон разрешён только в существующем dev-мире; очистка сущностей не откатывает блоки. Массовые fill/setblock считать разрушительными. Паспорт восстановления — [контракты](contracts-and-devkits.md). Изоляция в Release ещё не проверена.

| Файл | Прямые изменения | Вызовы |
| --- | --- | --- |
| [bard_test](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/bard_test.mcfunction) | give, summon, scoreboard | нет |
| [bard_test_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/bard_test_off.mcfunction) | kill | нет |
| [build](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/build.mcfunction) | fill, setblock | tldb_testkit:build_houses, tldb_testkit:p/01",auto:0b,TrackOutput:0b}, tldb_testkit:p/02",auto:0b,TrackOutput:0b}, tldb_testkit:p/03",auto:0b,TrackOutput:0b}, tldb_testkit:p/04",auto:0b,TrackOutput:0b}, tldb_testkit:p/05",auto:0b,TrackOutput:0b}, tldb_testkit:p/06",auto:0b,TrackOutput:0b}, tldb_testkit:p/07",auto:0b,TrackOutput:0b}, tldb_testkit:p/08",auto:0b,TrackOutput:0b}, tldb_testkit:p/09",auto:0b,TrackOutput:0b}, tldb_testkit:p/10",auto:0b,TrackOutput:0b}, tldb_testkit:p/11",auto:0b,TrackOutput:0b}, tldb_testkit:p/12",auto:0b,TrackOutput:0b}, tldb_testkit:p/13",auto:0b,TrackOutput:0b}, tldb_testkit:p/14",auto:0b,TrackOutput:0b} |
| [build_houses](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/build_houses.mcfunction) | fill, setblock, kill | нет |
| [count_skeletons](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/count_skeletons.mcfunction) | fill, forceload, scoreboard | нет |
| [debug_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/debug_off.mcfunction) | scoreboard | нет |
| [ear_test](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/ear_test.mcfunction) | fill, give, summon | tldb_testkit:ear_test, tldb_testkit:ear_test_off |
| [ear_test_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/ear_test_off.mcfunction) | kill | нет |
| [enchant_cap](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/enchant_cap.mcfunction) | give | нет |
| [goto](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/goto.mcfunction) | kill, tp | tldb_testkit:v11/menu"}} |
| [heart_blast_fast](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/heart_blast_fast.mcfunction) | scoreboard | tldb_testkit:heart_blast_fast, tldb_testkit:heart_blast_fast_off |
| [heart_blast_fast_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/heart_blast_fast_off.mcfunction) | нет прямых команд из перечня | нет |
| [heart_call](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/heart_call.mcfunction) | нет прямых команд из перечня | tldb_testkit:heart_call |
| [hunger](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/hunger.mcfunction) | scoreboard | нет |
| [lembas_personal](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/lembas_personal.mcfunction) | give, scoreboard | нет |
| [01](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/01.mcfunction) | time | нет |
| [02](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/02.mcfunction) | time | нет |
| [03](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/03.mcfunction) | summon | нет |
| [04](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/04.mcfunction) | summon | нет |
| [05](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/05.mcfunction) | summon | нет |
| [06](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/06.mcfunction) | summon | нет |
| [07](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/07.mcfunction) | summon | нет |
| [08](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/08.mcfunction) | summon | tldb:creepers/make_nuke |
| [09](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/09.mcfunction) | summon | tldb:parasites/attach |
| [10](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/10.mcfunction) | summon | нет |
| [11](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/11.mcfunction) | summon | нет |
| [12](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/12.mcfunction) | summon | нет |
| [13](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/13.mcfunction) | kill | нет |
| [14](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/p/14.mcfunction) | нет прямых команд из перечня | tldb_testkit:reset |
| [piglin_test](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/piglin_test.mcfunction) | fill, setblock, kill, give, summon | нет |
| [reset](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/reset.mcfunction) | fill, kill | tldb_testkit:build |
| [rock_test](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/rock_test.mcfunction) | give, scoreboard | tldb_testkit:rock_test_off |
| [rock_test_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/rock_test_off.mcfunction) | нет прямых команд из перечня | нет |
| [rune_codex](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/rune_codex.mcfunction) | give | нет |
| [silver_sets](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/silver_sets.mcfunction) | give, scoreboard | нет |
| [stealth_test](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/stealth_test.mcfunction) | summon | нет |
| [stealth_test_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/stealth_test_off.mcfunction) | kill | нет |
| [test_deep_apple](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/test_deep_apple.mcfunction) | fill, setblock, kill, forceload, scoreboard | нет |
| [test_deep_apple_count](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/test_deep_apple_count.mcfunction) | scoreboard, data | нет |
| [test_miner_depth](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/test_miner_depth.mcfunction) | kill, forceload, summon, scoreboard | tldb_testkit:test_miner_depth |
| [test_uniques](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/test_uniques.mcfunction) | fill, kill, forceload, scoreboard | нет |
| [test_uniques_b](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/test_uniques_b.mcfunction) | kill, scoreboard | нет |
| [test_uniques_c](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/test_uniques_c.mcfunction) | fill, kill, scoreboard | нет |
| [tier_test](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tier_test.mcfunction) | give | tldb_testkit:tier_test_off |
| [tier_test_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tier_test_off.mcfunction) | нет прямых команд из перечня | нет |
| [gk_frostbloom_bastion](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/gk_frostbloom_bastion.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [gk_frozen_onion_fort](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/gk_frozen_onion_fort.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [gk_glacierfall_keep](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/gk_glacierfall_keep.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [gk_high_spur_tower](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/gk_high_spur_tower.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [gk_shardspire_castle](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/gk_shardspire_castle.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [list](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/list.mcfunction) | нет прямых команд из перечня | tldb_testkit:tp/<имя>","color":"gray"} |
| [wda_foundry](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/wda_foundry.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [wda_illager_fort](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/wda_illager_fort.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [wda_monastery](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/wda_monastery.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [wda_plague_asylum](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/tp/wda_plague_asylum.mcfunction) | нет прямых команд из перечня | tldb_testkit:goto","color":"gray"} |
| [ai_watch](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/ai_watch.mcfunction) | нет прямых команд из перечня | нет |
| [ai_watch_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/ai_watch_off.mcfunction) | нет прямых команд из перечня | нет |
| [attributes_verify](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/attributes_verify.mcfunction) | нет прямых команд из перечня | нет |
| [audio](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/audio.mcfunction) | нет прямых команд из перечня | нет |
| [bard_verify](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/bard_verify.mcfunction) | нет прямых команд из перечня | нет |
| [camp](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/camp.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/camp, tldb_testkit:v11/prepare |
| [clean](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/clean.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/clean, tldb_testkit:v11/prepare |
| [combat_verify](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/combat_verify.mcfunction) | нет прямых команд из перечня | нет |
| [depart](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/depart.mcfunction) | fill | нет |
| [depth](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/depth.mcfunction) | forceload, tp | tldb_testkit:v11/scene/depth, tldb_testkit:v11/depth_unload","color":"aqua"} |
| [depth_unload](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/depth_unload.mcfunction) | kill, forceload | нет |
| [diving](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/diving.mcfunction) | нет прямых команд из перечня | нет |
| [diving_clean](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/diving_clean.mcfunction) | нет прямых команд из перечня | нет |
| [diving_verify](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/diving_verify.mcfunction) | нет прямых команд из перечня | нет |
| [elytra](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/elytra.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/elytra, tldb_testkit:v11/prepare |
| [enderman_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/enderman_off.mcfunction) | нет прямых команд из перечня | нет |
| [enderman_verify](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/enderman_verify.mcfunction) | нет прямых команд из перечня | нет |
| [enderman_watch](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/enderman_watch.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/enderman_off","color":"aqua"} |
| [equipment](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/equipment.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/equipment_off. |
| [equipment_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/equipment_off.mcfunction) | clear | нет |
| [glint](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/glint.mcfunction) | summon | tldb_testkit:v11/visual/busy_cave, tldb_testkit:v11/visual/glint_prepare |
| [health](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/health.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/health |
| [load](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/load.mcfunction) | scoreboard, data | нет |
| [menu](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/menu.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/prepare"}}, tldb_testkit:v11/potions"}}, tldb_testkit:v11/witch"}}, tldb_testkit:v11/skeletons"}}, tldb_testkit:v11/squads"}}, tldb_testkit:v11/railway"}}, tldb_testkit:v11/camp"}}, tldb_testkit:v11/elytra"}}, tldb_testkit:v11/equipment"}}, tldb_testkit:v11/combat_verify"}}, tldb_testkit:v11/attributes_verify"}}, tldb_testkit:v11/ai_watch"}}, tldb_testkit:v11/clean"}}, tldb_testkit:v11/verify"}}, tldb_testkit:v11/depth"}}, tldb_testkit:v11/terrain"}}, tldb_testkit:v11/enderman_watch"}}, tldb_testkit:v11/visuals"}}, tldb_testkit:v11/audio"}}, tldb_testkit:v11/diving_verify"}}, tldb_testkit:v11/diving"}}, tldb_testkit:v11/underwater_light_verify"}}, tldb_testkit:v11/realm_verify"}} |
| [potions](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/potions.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/potions, tldb_testkit:v11/prepare |
| [potions_hit](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/potions_hit.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/potions_hit |
| [potions_stacked](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/potions_stacked.mcfunction) | give | нет |
| [prepare](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/prepare.mcfunction) | forceload | tldb_testkit:v11/menu.","color":"gray"} |
| [railway](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/railway.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/railway, tldb_testkit:v11/prepare |
| [railway_low_fuel](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/railway_low_fuel.mcfunction) | data | нет |
| [railway_mob](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/railway_mob.mcfunction) | summon | нет |
| [railway_mob_ahead](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/railway_mob_ahead.mcfunction) | summon | нет |
| [railway_mob_clear](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/railway_mob_clear.mcfunction) | kill | нет |
| [railway_mob_tunnel](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/railway_mob_tunnel.mcfunction) | summon | нет |
| [railway_mob_tunnel_group](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/railway_mob_tunnel_group.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/railway_tunnel_group |
| [railway_turns](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/railway_turns.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/railway_turns, tldb_testkit:v11/prepare.","color":"yellow"} |
| [realm_verify](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/realm_verify.mcfunction) | нет прямых команд из перечня | нет |
| [base](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/base.mcfunction) | fill, clear | tldb_testkit:v11/scene/clear |
| [camp](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/camp.mcfunction) | tp | tldb_testkit:v11/scene/base |
| [clean](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/clean.mcfunction) | clear | tldb_testkit:v11/scene/clear |
| [clear](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/clear.mcfunction) | kill | нет |
| [depth](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/depth.mcfunction) | fill | нет |
| [elytra](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/elytra.mcfunction) | fill, tp, give | tldb_testkit:v11/scene/base |
| [health](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/health.mcfunction) | нет прямых команд из перечня | нет |
| [potions](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/potions.mcfunction) | tp, give, summon, data | tldb_testkit:v11/scene/base, tldb_testkit:v11/potions_hit"}}, tldb_testkit:v11/potions_stacked"}} |
| [potions_hit](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/potions_hit.mcfunction) | summon, data | нет |
| [railway](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/railway.mcfunction) | fill, setblock, give, summon | tldb_testkit:v11/scene/base, tldb_testkit:v11/scene/railway_train, tldb_testkit:v11/depart., tldb_testkit:v11/railway_low_fuel"}}, tldb_testkit:v11/railway_mob"}},{"text":", tldb_testkit:v11/railway_mob_ahead"}},{"text":", tldb_testkit:v11/railway_mob_clear"}}], tldb_testkit:v11/railway_mob_tunnel"}}, tldb_testkit:v11/railway_mob_tunnel_group"}}, tldb_testkit:v11/railway_turns"}} |
| [railway_train](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/railway_train.mcfunction) | tp, give, summon | нет |
| [railway_tunnel_group](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/railway_tunnel_group.mcfunction) | summon | нет |
| [railway_turns](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/railway_turns.mcfunction) | fill, setblock | tldb_testkit:v11/scene/base, tldb_testkit:v11/scene/railway_train, tldb_testkit:v11/railway"}} |
| [skeletons](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/skeletons.mcfunction) | fill, tp, give, summon | tldb_testkit:v11/scene/base, tldb_testkit:v11/squads |
| [throw_cloud](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/throw_cloud.mcfunction) | data | нет |
| [throw_splash](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/throw_splash.mcfunction) | data | нет |
| [witch](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/witch.mcfunction) | tp, summon | tldb_testkit:v11/scene/base, tldb_testkit:v11/witch_splash.",, tldb_testkit:v11/witch_cloud. |
| [witch_cloud](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/witch_cloud.mcfunction) | summon | tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud, tldb_testkit:v11/scene/throw_cloud |
| [witch_splash](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/scene/witch_splash.mcfunction) | summon | tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash, tldb_testkit:v11/scene/throw_splash |
| [skeletons](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/skeletons.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/skeletons, tldb_testkit:v11/prepare |
| [squads](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/squads.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/squads_fast., tldb_testkit:v11/squads_off.","color":"gray"} |
| [squads_fast](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/squads_fast.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/squads_off.","color":"yellow"} |
| [squads_off](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/squads_off.mcfunction) | нет прямых команд из перечня | нет |
| [terrain](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/terrain.mcfunction) | нет прямых команд из перечня | нет |
| [underwater_light_verify](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/underwater_light_verify.mcfunction) | нет прямых команд из перечня | нет |
| [unload](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/unload.mcfunction) | forceload | нет |
| [verify](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/verify.mcfunction) | нет прямых команд из перечня | нет |
| [build](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/build.mcfunction) | fill, setblock, clear, tp, summon | нет |
| [busy_cave](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/busy_cave.mcfunction) | summon | tldb_testkit:v11/visual/cave_torch, tldb_testkit:v11/visual/busy_clean, tldb_testkit:v11/visual/busy_prepare |
| [busy_clean](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/busy_clean.mcfunction) | clear | нет |
| [busy_prepare](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/busy_prepare.mcfunction) | data | нет |
| [cave_dark](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/cave_dark.mcfunction) | setblock, clear, time, tp | нет |
| [cave_torch](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/cave_torch.mcfunction) | setblock | tldb_testkit:v11/visual/cave_dark |
| [darkness](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/darkness.mcfunction) | give | tldb_testkit:v11/visual/cave_torch |
| [glint_prepare](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/glint_prepare.mcfunction) | нет прямых команд из перечня | нет |
| [moon_full](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/moon_full.mcfunction) | clear, time, tp | нет |
| [moon_new](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/moon_new.mcfunction) | time | tldb_testkit:v11/visual/moon_full |
| [night_vision](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/night_vision.mcfunction) | give | tldb_testkit:v11/visual/cave_dark |
| [unload](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/unload.mcfunction) | clear, forceload | нет |
| [water_below](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/water_below.mcfunction) | tp | tldb_testkit:v11/visual/water_shore |
| [water_shore](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visual/water_shore.mcfunction) | clear, time, tp | нет |
| [visuals](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/visuals.mcfunction) | forceload | tldb_testkit:v11/visual/build, tldb_testkit:v11/visual/unload","color":"aqua"} |
| [witch](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/witch.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/witch, tldb_testkit:v11/prepare |
| [witch_cloud](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/witch_cloud.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/witch_cloud |
| [witch_splash](../../datapacks/dev/tldb_testkit/data/tldb_testkit/function/v11/witch_splash.mcfunction) | нет прямых команд из перечня | tldb_testkit:v11/scene/witch_splash |
