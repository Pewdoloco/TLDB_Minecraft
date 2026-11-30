# Ошибки и диагностика

### BUG-0013

- Status: verified
- Source: TEST-0027 runtime07, JSONL9af84ce7-dbaf-486a-9ce2-2a5ece194d57, попытки11–13.
- Components: Cave Dweller; открытые двери; crawling/navigation
- Related: TEST-0027, TEST-0028, TASK-0020, OBS-0010, COMP-0006, DEC-0009
- Symptom: Открытая железная дверь в контролируемом проходе не преодолевается: 3/3 раза моб стоит X1208.75 с bbox0.5×2.7×0.5, затем obstacle-triggered FLEE наtick321; дверь остаётся открытой/целой, changes=[].
- Cause: TASK-0020 статически установил дефект upstream pose selector: любая непустая shape в ногах даёт gap0, который updateMovementPosture преобразует в STANDING вместо проверки доступного подпространства. Это объясняет высоту2.7 перед проёмом2 и последующий штатный obstacle-FLEE; материал железа сам не меняет vanilla DOOR_OPEN. Path nodes/gap старых попыток не записывались; согласованный TEST-0028 baseline6dde3170… попытка3 теперь подтвердил runtime: достижимый DOOR_OPEN node, gap0, повторный запрос STANDING из updateMovementPosture и FLEE321. Причина подтверждена; последующий fixed-прогон приведён в Regression. [Первичные методы, доказанность и границы](modules/dweller-pilot.md#диагностика-и-предложение-task-0020-30-ноября-2026).
- Fix: DwellerPosture + CaveDwellerPostureMixin: физический выбор существующей позы только Cave Dweller, центральная защита расширения/transient reset. Код скомпилирован, статически принят независимым Reviewer; TEST-0028 в игре успешен. Критерии TEST-0027 не ослаблены; независимый Reviewer принял фактические данные/cleanup, verified в проверенном стенде. Постоянный deploy не выполнялся.
- Regression: Первоначальные3 FAIL321 и baseline FAIL321 сохранены. Fixed TEST-0028:3 PASS23/25/23 через прежнюю открытую железную дверь без разрушения/FLEE/overlap, crouch1.7 и возврат роста; весь набор30+4 PASS. Обычная естественная подземная сцена/LAN/Release этим не проверены.

### BUG-0014

- Status: verified
- Source: TEST-0027 runtime07, oak_gate_closed попытка14; javap закреплённого neoforge-21.1.259-server.jar и Cave Dweller STEP_HEIGHT1.6.
- Components: DwellerPilot; step-up collision probe
- Related: TEST-0027, BUG-0011
- Symptom: Линейный sweep объявляет пересечение при переходе (1209.0809987,301)→(1209.3143723,302.5); полный конечный bbox0.5³ свободен над закрытой калиткой. Итог INCONCLUSIVE, не баг ИИ.
- Cause: Minecraft разрешает движение по Y, затем X/Z в зависимости от горизонтальных величин, а не по диагональному отрезку. Подъём1.5 соответствует верху калитки и укладывается в шаг1.6; runtime08 подтвердил полный native replay этого типа шага.
- Fix: Независимо принят и реально проверен nativeGateStep (SHA92DCBA16…B3C24C805): только закрытая дубовая калитка, previousOnGround, положительный фактический deltaY≤maxUpStep, совпадение с верхом калитки, горизонтальное ограничение и native Entity.collideBoundingBox(delta)==delta. Полный текущий bbox, endpoint и solid guards сохранены.
- Regression: Runtime08 30ноября, сессия d70543fa-a330-497d-889f-13c8509e5fc8, B:2: native_axis_replay accepted=true, grounded=true, подъём1.5≤1.6, support_top302.5, resolved==delta; проход38тиков, gate/соседи целы. Два прежних прохода через разрушение129/129 и этот step дают три PASS конфигурации; старый диагностический INCONCLUSIVE сохранён дополнительно. Replay доказывает совместимость со штатным resolver, не перехват исходного move-запроса.

### BUG-0015

- Status: verified
- Source: TEST-0027 runtime07, JSONL9af84ce7-dbaf-486a-9ce2-2a5ece194d57, четыре состояния люков ×3.
- Components: Cave Dweller; поза/хитбокс; люки; низкий проход
- Related: TEST-0027, TEST-0028, TASK-0020, OBS-0010, COMP-0006
- Symptom: Во всех12 попытках перед люком bbox увеличивается0.5→2.7 блока по высоте под сплошной крышейY302 при ногахY301, X≈1208.42…1208.65. Полный текущий bbox пересекает блоки крыши, guard завершает наtick17…20, блоки/люки прежние. Взлом/проход люков не подтверждены.
- Cause: TASK-0020 нашёл тот же ошибочный gap0→STANDING у частичной shape люка и отсутствие collision guard в setMovementState/refreshDimensions. Это объясняет реальный рост тела под крышей после успешного раннего уменьшения; конкретный вызов в старой серии не трассировался. TEST-0028 baseline6dde3170… попытка4 теперь подтвердил gap1→0 и запрос STANDING именно из updateMovementPosture при current_block_fits толькоcrawl. Дополнительный опасный writer ChaseGoal.stop тоже запрашивает STANDING, но не являлся источником этого раннего роста. Это не ретроспективный sweep BUG-0011; пустой matched crawl-control проходит. [Доказательства и предложение](modules/dweller-pilot.md#диагностика-и-предложение-task-0020-30-ноября-2026).
- Fix: Shape-aware selector и центральный guard с transient pending reset реализованы; independent static review принят. TEST-0028:19 native checks и12/12 игровых попыток люков PASS без overlap; текущий observer не ослаблен. Независимый Reviewer принял фактический результат/cleanup, verified в проверенном стенде; постоянный deploy не выполнялся.
- Regression: Первоначальные12 INCONCLUSIVE и baseline I17 сохранены. Fixed: oak closed55/55/48 —crawl/intact; oak open206/206/283 —обычное разрушение; iron closed73/54/73 —crawl/intact; iron open600/600/600 —intact/no crossing/FLEE. Native checks:actual stop/null-path safety, рост после освобождения, stale request replacement/SPOTTED сохранены. Все полные bbox/соседи проверены, естественные сцены не заявляются.

### BUG-0011

- Status: verified
- Source: Runtime04/05 TEST-0027, JSONL af7c991d-7653-481e-bc57-b4a8bf97a828 и 161ed53f-378e-4eaf-ae48-393a53e7e7c3.
- Components: DwellerPilot; swept collision probe; crawling pose
- Related: TEST-0027
- Symptom: Низкий свободный контроль получил INCONCLUSIVE51 при обратной проекции стоячего bbox на часть пути, пройденную ползком.
- Cause: Старый probe применял текущую высоту к предыдущей позиции. Новая телеметрия подтвердила переход 2.7→0.5 перед входом (x1207.7932179979898) и 0.5→2.7 после выхода (x1211.4645617186184); полный текущий bbox уже не пересекает крышу с краем X1211.
- Fix: Для прошлой траектории используется общий объём двух поз; полный CURRENT bbox дополнительно проверяется по всем block collisions. Реальное endpoint-пересечение даёт INCONCLUSIVE/problem и запрещает PASS; размеры/положение записываются. Геометрия и линия не менялись ради успеха.
- Regression: После исправления и независимой приёмки EF5D2B04…F4C74AC7 crawl PASS52, changes=[], полный bbox/траектория чистые. Solid сохранил укрепление и FLEE, bypass прошёл без изменений двери. Игровой код позы/ИИ не менялся.

### BUG-0012

- Status: verified
- Source: Runtime05 TEST-0027; первый oak_door_closed; javap установленного enhancedai-4.2.4.0.jar.
- Components: DwellerPilot; Enhanced AI direct ItemEntity drops; точная очистка
- Related: TEST-0027, COMP-0006
- Symptom: После удаления обеих половин дубовой двери попытка остановлена как INCONCLUSIVE foreign entity: собственный oak_door count1 не получил session-tag.
- Cause: Runtime07 подтвердил каскадный дроп нижнего блока двери с breaker=null; привязки только к мобу/маркеру было недостаточно. Первоначальное объяснение direct EAI было неполным: этот отдельный путь реально существует (onEntityDestroyBlock → destroyBlock(false) → getDrops → ItemEntity), но не описывает весь каскад двери. Точная последовательность прежних запусков без трассировки не восстановлена.
- Fix: BlockDropsEvent учитывает владение по точным поставленным клеткам/типу деревянной преграды, включая null-breaker; явный чужой actor запрещает PASS. Отдельный direct EAI канал требует Living marker нашего моба, тот же тик/место/тип/count1/фактическое разрушение и собственный one-direct-drop бюджет; обычный BlockDropsEvent его не расходует. Общей радиусной очистки нет.
- Regression: Runtime07: шесть деревянных дверей прошли без чужого дропа, обе половины корректно удаляются; логи закрытой калитки отдельно подтвердили causal EAI drop. Ранние INCONCLUSIVE и точечная очистка подтверждённых UUID a71641b9-a3f1-4e21-bf6e-64a53f4632f1 /174e7c62-bb6a-4f31-9e69-896d423a5700 сохранены. Normal end вернул1368блоков/игрока; логи — TEST-0027.

### BUG-0010

- Status: verified
- Source: Runtime03 TEST-0027, JSONL 48adb0e7-f3f9-4466-a51d-af78ffb12d83 и server log.
- Components: DwellerPilot; диагностический тег CaveDwellerBrainMixin
- Related: TEST-0027
- Symptom: Вторая свободная попытка оборвалась на session tick20 с target diagnostic absent; raw цель/CHASE прошли предшествующий guard. Итог INCONCLUSIVE, не игровой FAIL.
- Cause: Runtime04 подтвердил разницу фаз: session tick20 соответствовал entity_tick19, Brain обновляет теги только при mob.tickCount %20==0. Точная фаза прежней записи без entity_tick не измерялась; новая запись подтверждает воспроизводимый механизм ложного отказа.
- Fix: Проверка отложена до mob.tickCount>=20; entity_tick добавлен в sample/observed. Компиляция и узкое независимое review успешны.
- Regression: Runtime04 free прошёл за23тика, включая session tick20/entity_tick19, с действующей целью/CHASE/киркой; guard дождался тика моба. Normal end и ранее logout восстановили1368блоков/игрока, pendingнет. Низкий контроль отдельно INCONCLUSIVE по коллизии/позе, не регрессия этой правки.

### BUG-0009

- Status: verified
- Source: Первый runtime пилота 2026-11-29, scratch/qa/dweller-pilot/runtime/server.log/server.json.
- Components: DwellerPilot; NeoForge event registration; dev fixture
- Related: TEST-0027, INV-0006
- Symptom: Dedicated server не дошёл до Done при регистрации нового тестового подписчика.
- Cause: NeoForge 21.1.259 запрещает @SubscribeEvent на абстрактный PlayerInteractEvent (IllegalArgumentException); javac и статическое review этого не обнаружили.
- Fix: Подписка заменена на конкретные RightClickBlock/RightClickItem/LeftClickBlock/EntityInteract/EntityInteractSpecific; независимая проверка по установленному JAR и компиляция успешны. Игровые mixins не менялись.
- Regression: Первый отчёт success=false сохранён; properties_restored=true, primary_world_unchanged=true, серверный JAR тогда возвращён по исходному SHA256. Повторный runtime02 дошёл до Done, команда dweller_pilot зарегистрирована и вернула статус smoke_skel; ERROR/FATAL при старте не обнаружены. Это приёмка регистрации, не игровых сценариев/восстановления пилота.

Начальный реестр релевантных регрессий. Fixed ниже означает исторически исправлено, а не новый игровой прогон. Полная прежняя история сохраняется в [STATUS](STATUS.md); не все старые эпизоды уже получили отдельные карточки.

### BUG-0001

- Status: fixed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: tldb_fixes и интеграция модов
- Related: BUG-0004, TEST-0005, TEST-0010
- Symptom: Краш творческого инвентаря.
- Cause: Изменение read-only коллекций BuildCreativeModeTabContentsEvent.
- Fix: Историческое исправление 1.43.14: snapshot и event.remove.
- Regression: TEST-0005, TEST-0010; новых игровых запусков в QA-этапе нет.

#### Исторические материалы до внедрения

- Статус: fixed, исторически; нового воспроизведения в аудите нет.
- Симптом/причина: краш творческого инвентаря при попытке менять read-only коллекции BuildCreativeModeTabContentsEvent.
- Источник: STATUS 1.43.14; DivingGearCreative/DivingGearChecks. Исправление: snapshot и event.remove.
- Связи: TEST-0005, TEST-0010. Не смешивать с BUG-0004.

### BUG-0002

- Status: fixed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: tldb_fixes и интеграция модов
- Related: INV-0003, TEST-0006
- Symptom: Ошибки ручного подводного света, waterlogged light и яркости фонаря душ.
- Cause: Несогласованные фильтры/состояния и native emission Hardcore Torches.
- Fix: Исторически 1.43.15–1.43.16; точечный mixin и согласованный фильтр.
- Regression: TEST-0006; визуальное подтверждение отдельно от native emission.

#### Исторические материалы до внедрения

- Статус: fixed, исторически; новый полный игровой прогон не выполнялся.
- Симптом: некорректный ручной свет под водой/нестабильный waterlogged light и яркость lit_soul_lantern 15 вместо 10.
- Источник: STATUS 1.43.15–1.43.16, UnderwaterLightChecks и точечный mixin Hardcore Torches.
- Связи: INV-0003, TEST-0006. Клиентская визуальная часть проверяется отдельно от native light emission.

### BUG-0003

- Status: fixed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: tldb_fixes и интеграция модов
- Related: TEST-0008
- Symptom: Авторские условия генерации Realm RPG не находили теги.
- Cause: Старый путь tags/blocks вместо tags/block в 1.21.1.
- Fix: 1.43.17: перенос 17 авторских тегов с сохранением данных.
- Regression: TEST-0008; 2880 исторических контрольных trials не равны природной плотности.

#### Исторические материалы до внедрения

- Статус: fixed, исторически.
- Симптом/причина: 17 тегов Realm RPG в устаревшем пути tags/blocks для Minecraft 1.21.1; это мешало авторским условиям генерации.
- Источник: STATUS 1.43.17; RealmGenerationChecks. Исторический результат REALM COMPLETE tags=17 trials=2880 failures=0 world-writes=0.
- Связи: TEST-0008. Контрольные размещения не доказывают природную плотность структур.

### BUG-0004

- Status: fixed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: tldb_fixes и интеграция модов
- Related: TEST-0010
- Symptom: Зависание клиента при открытии инвентаря.
- Cause: Исторический deadlock LibJF 3.17.4 / Mixin, подтверждённый thread dumps.
- Fix: Официальная LibJF 3.17.5 уже установлена ранее; повторно не обновлять.
- Regression: TEST-0010; длительная стабильность требует наблюдения.

#### Исторические материалы до внедрения

- Статус: fixed, исторически; долговременная стабильность не доказана одним запуском.
- Симптом: зависание при открытии инвентаря, диагностированное thread dump; отдельная проблема LibJF 3.17.4, последующая версия уже установлена ранее.
- Источник: STATUS/PLAYTEST_1.1 разделы диагностики 21 ноября; capture_client_hang.ps1.
- Связи: TEST-0010. Не обновлять библиотеку повторно в рамках QA-аудита.


### BUG-0005

- Status: verified
- Source: Реальные server.log из TEST-0014; тот же ERROR есть в прежних smoke_14316_lantern_light.log и smoke_14312_resource_load.log.
- Components: Attract to Sound soundattract-6.3.8d.jar; dedicated server
- Related: TEST-0014, TEST-0016

Исторические связи происхождения (не обязательные зависимости): TEST-0014, TEST-0016, TASK-0007.
- Symptom: До исправления при старте ERROR RuntimeDistCleaner: HumanoidArmorLayer for invalid dist DEDICATED_SERVER. Сервер продолжал работу, нативные проверки проходили, но чистый QA-старт тогда не подтверждался; последующее исправление и Regression ниже имеют приоритет.
- Cause: Установленный soundattract.mixins.json перечисляет ItemInHandLayerMixin/HumanoidArmorLayerMixin/NativeImageAccessor в общих mixins; отдельного client списка нет. Конфигурация прочитана из JAR, не предположение о пользовательских главах.
- Fix: TASK-0007: шесть клиентских миксинов перенесены из mixins в client; изменён только soundattract.mixins.json в локальном override. Все классы/368 остальных записей и общий AI-код побайтно сохранены, мод не обновлён/не отключён.
- Regression: TEST-0017 проверяет payload и эффективный порядок клиентских регистраций; повторный TEST-0014: success=true, 0 ERROR/FATAL, 6 native PASS. В TEST-0018 подтверждён запуск рабочего клиента до главного меню и загрузка всех шести затронутых классов без ошибок Attract to Sound; отдельная сцена экипировки/звуков внутри мира ещё не проведена.

### BUG-0006

- Status: verified
- Source: Первая редакция защищённого server_smoke TASK-0004; реальный прогон 20261128T125654.560158Z.
- Components: scripts/server_smoke.py; server.properties restore
- Related: TEST-0014, TEST-0015

Исторические связи происхождения (не обязательные зависимости): TASK-0004, TEST-0014, TEST-0015.
- Symptom: После штатного stop настройка level-name осталась временной: защитник принял перезапись файла самим Minecraft за внешнюю правку и оставил recovery journal.
- Cause: Minecraft меняет дату/порядок/переводы строк server.properties при сохранении. Первые fixtures не воспроизводили эту нормализацию; сравнение только байтов неверно классифицировало её.
- Fix: После Ready фиксируется снимок штатной нормализации при равенстве всех значений; после остановки возвращаются исходные байты. Guarded --recover проверяет хеш изменения, значения, порт/lock; чужие изменения не затираются. Тесты расширены.
- Regression: TEST-0015: нативная нормализация/guarded recovery/чужие значения; TEST-0014 повторно: properties_restored=true, исходный SHA256 e446a27763818cc0219f2d35ce460ffa4d102a625eeab5401872cc0ba70a4c1c, journal отсутствует.


### BUG-0007

- Status: reported
- Source: Ранее сохранённый OBS-0010 и TASK-0009; адресация симптома в TASK-0016, не новый игровой баг.
- Components: AI; урон; естественные игровые сцены
- Related: INV-0001, TEST-0016
- Symptom: Редкий эпизод нулевого урона особого взрыва остаётся необъяснённым.
- Cause: Не установлена. Exposure/дальность/поглощение объяснили отдельные случаи, но не исходный эпизод.
- Fix: Не выполнено; текущая задача только документация.
- Regression: Отдельная сцена TASK-0009: сохранить условия/версию/модули, реальное поведение и очистку; общего native PASS недостаточно.


### BUG-0008

- Status: reported
- Source: Ранее сохранённый OBS-0010 и TASK-0009; адресация симптома в TASK-0016, не новый игровой баг.
- Components: AI; урон; естественные игровые сцены
- Related: INV-0001
- Symptom: Естественная телепортация игрока эндерменом не подтверждена; управляемый enderman_verify не является природным событием.
- Cause: Не установлена. Нужны условия anti-cheese, цель, частицы и журналы; не менять принцип по одному симптому.
- Fix: Не выполнено; текущая задача только документация.
- Regression: Отдельная сцена TASK-0009: сохранить условия/версию/модули, реальное поведение и очистку; общего native PASS недостаточно.
