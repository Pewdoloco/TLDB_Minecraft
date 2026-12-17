# Ошибки и диагностика

### BUG-0028

- Status: verified
- Source: Исходный акустический FAIL TASK-0037 / TEST-0043, OBS-0044; затем прямое поручение пользователя исправить initial-play HUSH, 16 декабря 2026.
- Components: DeepEarHushMixin; SoundEngine.play/calculateVolume overloads; клиентский обычный звук
- Related: TASK-0037, TEST-0043, OBS-0044, OBS-0012, COMP-0010, DEC-0015, INV-0009
- Symptom: Исходный MAIN Ухо уменьшал продолжающийся фон, но новые одиночные BLOCKS sounds обходили×0.15. Этот FAIL сохранён; последующая адресная регрессия нового кандидата PASS.
- Cause: До исправления hook стоял только на calculateVolume(SoundInstance). Установленный SoundEngine.play вызывает непосредственно calculateVolume(float,SoundSource); SoundInstance overload при обновлении делегирует ему. Исходные stable bell pulses не приглушались, хотя фон уменьшался; bytecode локализовал пропущенный initial-play путь.
- Fix: DEC-0015: один Inject RETURN/require1 на общем float/SoundSource overload, старый SoundInstance hook удалён. Сохранены MAIN-only/custom_data, VOICE/MASTER/нет игрока/пустой предмет и масштабирование уже postclamp return×0.15, без двойного коэффициента. Изменён только клиентский HUSH; AI/сеть/сохранения/конфиги не менялись. Fixed относится к source/QA-кандидату31c6832d…f1843; постоянно установленный C восстановлен и пока содержит старую реализацию.
- Regression: Compile PASS, component12961 checks/10categories/8freshupdates (настоящий callback с явнымиMC/itemstubs и installedcallgraph), независимый codegate PASS. Реальный клиент: PRE/POST послеF3T по24cues, native inventory/поза, MAINBLOCKS matched500–5000Hz gain0.150021/0.149625, VOICE/MASTER/OFF/none≈1. Продолжающийся фон реагирует, отдельный возврат34.508с подтверждён; первая2.717с попытка I сохранена. PRE unfilteredcorrelation qualityFAIL не скрыт, posthoc band-анализ обоснован спектром/одинаковым фильтром без ослабления допусков. Новый QA570/settings241/C3/protected exactrestored/Java0. Исходный FAIL и непроверенное восприятие/все частоты/два игрока/LAN/Release сохранены в [полной матрице](modules/audio-and-hearing.md#исправление-bug-0028--адресная-регрессия). Дополнение17декабря2026: TASK-0038/TEST-0044 устанавливает этот31c6 постоянно во всех3Developmentместах; адресный FiiO smoke PRE/POST+HRTF+exactcleanup выполнен, finalreview scopedPASS. Исторические ограничения выше сохранены.

### BUG-0027

- Status: verified
- Source: Исторические FiiO requested=true/actual=false логи20ноября2026; TASK-0037 / TEST-0043 native диагностика16декабря2026.
- Components: Minecraft Library.init/setHrtf; OpenAL Soft1.23.1/LWJGL3.3.3; FiiO/Realtek/HyperX; Sound Physics Remastered
- Related: TASK-0037, TEST-0043, OBS-0043, DEC-0014, INV-0009
- Symptom: directionalAudio запрошен, но фактический OpenAL HRTF после инициализации выключен; слуховое A/B недостоверно.
- Cause: Library.init вызывает setHrtf/resetDevice до первого alcCreateContext. Новый контекст передаёт только OUTPUT_LIMITER1 (SPR добавляет aux4), без HRTF; на установленной библиотеке это сбрасывает успешно включённый HRTF. ExactnativeV2/V4 воспроизводят на FiiO и двух контролях; SPR не необходим для проявления. Исторический путь соответствует текущему воспроизведению; SHA реально загруженного DLL обоих игровых процессов совпал с nativeprobe.
- Fix: Sourcefix ModifyArgs передаёт пользовательский HRTF в контекст, сохраняя остальные пары/буферную позицию; unsupported/NUM0/неизвестный буфер сохраняют исходный вызов. Поддержка кешируется послеvanillasetHrtf доcalloc/SPR; callback сначала heapcopy, затем activeMemoryStack output. Postcontextreset отклонён поlimiter1→0; первыйqueryguard доheapcopy отклонён поJavaMissingtermination. Текущийcandidate-context-v2 проверен в реальномклиенте и затем удалён изruntime точнымвозвратомC; permanentC остаётсястарым, fixed относится к исходникам/QAкандидату. [Детали](modules/audio-and-hearing.md).
- Regression: V4 explicitSPR true/false actual1/0, limiter1/aux4/freq/mono/stereo сохранены3devices. Javaactualcallbacks187checks/18contexts/обаorders/aliastrue9PASS; liveCtrue/false противcandidate true/true→false/false→true/true, loadedDLL SHAтотже. Sourcefix не нуждается вDevKit/мире дляинициализации. Все241settings/C восстановлены; полного слуха/голоса/unsupportedhardware/LAN/Release и permanentrollout пока нет. Не переносить scopedHRTFрезультат на полнуюприёмку TEST-0043. Дополнение17декабря2026: TASK-0038/TEST-0044 устанавливает этот31c6 постоянно во всех3Developmentместах; адресный FiiO smoke PRE/POST+HRTF+exactcleanup выполнен, finalreview scopedPASS. Исторические ограничения выше сохранены.

### BUG-0026

- Status: reported
- Source: TASK-0034 / TEST-0041; уникальный attachment NBT среди6905шаблонов74JAR, native BlockAttachedEntity/StructureTemplate bytecode и фактический jigsaw piece/рамка в архивном world_after TASK-0033.
- Components: Philips Ruins2.0 walkway3; Minecraft1.21.1 StructureTemplate.placeEntities / BlockAttachedEntity.readAdditionalSaveData
- Related: TASK-0034, TEST-0041, TEST-0040, OBS-0040, OBS-0041, INV-0001, INV-0002, INV-0006, TASK-0035
- Symptom: Один ERROR Block-attached entity at invalid position [7,-56,83] при генерации TEST-0040; общий runtime01runnerfalse.
- Cause: Philips Ruins data/philipsruins/structure/walkway3.nbt содержит item_frame с clock и сохранёнными абсолютными Tile[7,-56,83]. При размещении StructureTemplate переписывает Pos в мировые координаты и удаляет UUID, но сохраняет Tile. Native load отвергает attachment дальше16блоков от blockPosition. В фактическом lost_soul_dungeon найден этот же walkway3 с origin[22331,-28,29177]/CLOCKWISE_90; расчёт даёт Pos[22318.03125,-23.5,29200.5]. Источник ошибки установлен, Realm к этой строке не относится.
- Fix: Не реализован. Архивная рамка существует с clock count1, корректными Tile[22318,-24,29200] и Facing5; данная ветка логирует/возвращает, не удаляет сущность. Это не доказательство корректного рендера всех рамок. Возможная совместимость требует нормализации attachment в рабочей копии entity NBT по преобразованному blockPos до создания сущности; это пока предложение, не утверждённое решение. Удаление рамки, подавление ERROR и простое удаление/перевод Tile в локальные координаты не решают контракт loader и не допущены как исправление.
- Оценка TASK-0035: некритический в наблюдённом случае дефект совместимости/журнала; рамка и clock сохранены, краш/порча сохранения/потеря предмета не подтверждены. Обязательного исправления сейчас нет. Оставить reported как известный технический долг, не подавлять ERROR и не считать проверенной работу всех шаблонов; исправление перед финальной QA/Release можно рассмотреть отдельно.
- Regression: TEST-0041 static/offlinePASS для источника/пути/сохранённого результата. Нового runtime/fixQA не было; будущая проверка должна сохранять рамку/clock/поворот, проверить зеркала/повороты и обычную загрузку сохранённых сущностей без ослабления vanilla16block guard. [Полная цепочка и ограничения](modules/realm-natural.md#адресная-диагностика-task-0034--test-0041).

### BUG-0025

- Status: reported
- Source: TASK-0033 / TEST-0040 enclosure[11125,-20,12271], уточнение TASK-0034 / TEST-0041 по сохранённому объёму7×7×7, ресурсам и bytecode.
- Components: Realm cave/deep_cave configured/placed features; DungeonCrawlerSkeletonBlock; кальцитово-аметистовая полость
- Related: TASK-0034, TEST-0041, TEST-0040, OBS-0040, OBS-0041, OBS-0015, INV-0001, INV-0007, TASK-0035
- Symptom: dungeon_crawler_skeleton со всех шести сторон закрыт:5calcite+1amethyst_block; без разрушения окружения не виден. Это сообщённое подозрение на нежелательное размещение, а не новый инвариант доступности всех останков.
- Cause: Подтверждён допускающий класс условий: оба источника данного блока (cave/deep_cave) требуют воздух только в целевой ячейке, sturdy top снизу и отсутствие запрещённого пола (в эффективном теге только bedrock). EnvironmentScan также проверяет эту одну ячейку. canSurvive у блока не переопределён, базовый возвращает true; проверки бокового просвета/связности воздуха нет. Точный feature/random draw и временной порядок соседней геоды в исходном чанке не записаны, поэтому историческая причинная цепочка не объявляется полностью доказанной.
- Fix: Не реализован. Новое требование об открытой боковой грани/видимости сначала нуждается в игровом обосновании; изменение повлияет на частоту/низкие ниши/водные варианты. Простое требование воздуха сверху не обосновано: коллизия DungeonCrawler имеет высоту8/16блока и помещается в одну ячейку. Запрет calcite/geodes целиком не предложен как необходимый.
- Оценка TASK-0035: некритическое локальное размещение скрытой находки; поломки игры/сохранений не подтверждены. Обязательность видимости каждого останка не утверждена, поэтому изменение генерации/плотности ради этого случая сейчас не обосновано. Оставить reported с текущими ограничениями; это не принятие всех размещений и не закрытие TEST-0040.
- Regression: TEST-0041: архивные шесть соседей подтверждены,5JSON-model casesPASS, static predicate/native bytecode сверены. Это не нативный replay генератора; original-order trace и QA исправления остаются непроведёнными. [Диагностика и границы](modules/realm-natural.md#адресная-диагностика-task-0034--test-0041).

### BUG-0024

- Status: fixed
- Source: TASK-0028/TEST-0035, installed soundattract6.3.8d bytecode и matched live ATS range API/F2,15декабря2026.
- Components: ATS StealthDetectionEvents.getRealisticStealthDetectionRange; подводный ручной свет; INV-0003/0008
- Related: TASK-0028, TASK-0029, TASK-0030, TEST-0035, TEST-0036, TEST-0037, DEC-0013, OBS-0014, COMP-0007, COMP-0006, INV-0003, INV-0008
- Symptom: Подводные vanilla torch/glowstone не создают серверного/видимого света, но увеличивают расчётную дальность ATS относительно несветящегося предмета при тех же руках/положении/воде.
- Cause: Установленный ATS дополнительно берёт native emission BlockItem обеих рук без submerged/underwater_hand_lights (javap1050–1153). Occupied-hand penalty отделён контролем stone/phial:31.5блока против torch41.7/glowstone42.5 при score0; empty28.6. Это реальный range API, не пока доказательство естественного захвата цели.
- Fix: TASK-0029/DEC-0013: SoundAttractUnderwaterLightMixin фильтрует только запрещённый hand-emission под водой у глаз; dry/allowed делегирует original. Source/C проверены TEST-0036; TASK-0030 постоянно установил C aa858968…58f7e в mods_local/client/server, TEST-0037 scoped22PASS. Canonical Development теперь C; возврат66db после TASK-0029 — исторический этап, raw66db сохранён для отдельного отката установки.

План TASK-0029 принят и реализован; TEST-0036 scoped PASS:7исправленных wetH,99samebits,3стабильных измерения в106условиях, реальный клиент/Dev=false и границы воды проверены.8weather-условий не активировали погоду и остаются I; исторический TEST-0035 fail не переписывается. [Исполнение, ограничения и восстановление](modules/underwater-ats-fix.md).
- Regression: TEST-0036 source/candidate и TEST-0037 installed22PASS; source176/ATS/config/helper/tag прежние. Прежняя трактовка shallow×1.3 исправлена OBS-0038 без изменения raw или кода. TEST-0035 historicalFAIL не переписывается; полные natural threshold/weather/LAN/Release не подтверждены.

### BUG-0023

- Status: verified
- Source: TASK-0026 / TEST-0034 runtime01,15декабря2026; server.log и parser-correction01/server-before.log в scratch/qa/enderman-natural.
- Components: QA-only qa0034_enderman command selector/parser
- Related: TASK-0026, TEST-0034, INV-0001
- Symptom: Четыре start-функции не загрузились: Option type isn't applicable here; первоначальная загрузка и лишний reload дали8ERROR строк, сцены ещё не запускались.
- Cause: Селектор @a уже ограничен игроками и не принимает дополнительную type-проверку. Static command-shape review пропустило ограничение, actual parser выявил его.
- Fix: Только4QAстроки заменены на @e[type=#enhancedai:mobs/teleport_anti_cheese/cant_be_teleported,name=Atass,limit=1] через guarded patch_qa.py; source/installed proof/архивы/manifest и ownership проверены, генератор синхронизирован. Игровые механики/конфиги/JAR не менялись.
- Regression: Последний reload18:40:03 без parsererrors, все4функции реально исполнены и независимо приняты4scopedPASS. Временная оснастка удалена exactrestore570. Исторический runner success=false/errors сохранён; его нельзя называть cleanPASS.

### BUG-0022

- Status: verified
- Source: TASK-0025 / TEST-0033 runtime02 console,5декабря2026.
- Components: QA-only transport commandfiles→Minecraft console
- Related: TASK-0025, TEST-0033, INV-0001
- Symptom: Послекаждого Pcommandbatch логсодержал Unknown or incomplete command с пустымкурсорнымконтекстом. Общийrunner02 нельзя объявитьcleanPASS.
- Cause: `Get-Content -Raw` добавлял к ужеимеющейсяконечнойновойстроке ещёодну; передачаoutputбезtrim отправлялапустуюMinecraftкоманду.
- Fix: Передавать только `output.trimEnd()+"\n"` или явнособранныйсписоккоманд сединственнойконечнойновойстрокой. Игровыеисходники/конфиги не менялись.
- Regression: Новые diagnostic/ticket batches без добавочной пустой команды приняты без новых Unknown. Runtime03 с исправленным transport завершился success=true/errors=[]/exit0/forcedfalse после actual P disk-restart. Прежние строки/overall runtime02 failure сохранены; A72 не повторялись.

### BUG-0021

- Status: verified
- Source: TASK-0024 / TEST-0032 runtime02, 4 декабря 2026; scratch/qa/cats-deploy/runtime02/server.log.
- Components: Временная QA-only qa0032_observe; datapack command syntax
- Related: TASK-0024, TEST-0032, INV-0001
- Symptom: При reload оснастки Failed to load function/Incorrect argument; runtime02 success=false из-за parse ERROR, игровых сцен ещё не было.
- Cause: Функция использовала `storage test0032:smoke.clients` вместо отдельных storage ID и NBT path (`storage test0032:smoke clients`), аналогично в остальных полях. Первичная гипотеза о permission3 команды list не объясняла позицию parse ERROR; замена list не устранила ошибку, runtime03 это опроверг. Код игровой сборки и принятый кандидат не являются причиной.
- Fix: Только в QA разделены storage ID/field во всех строках; проверка клиента использует `execute if entity @a[name=Atass]`. Обе невалидные версии и runtime02/03 сохранены; оба сервера штатно остановлены до игровых сцен. Новая чистая загрузка проверяет исправленную оснастку.
- Regression: Runtime04 чисто загрузил и исполнил исправленную функцию; fresh client join/UUID-boundsmoke подтверждены, normalstop success=true/errors=[]/exit0. Runtime01 startup-only normalstop/success=true и runtime02/03FAIL сохранены отдельно. Полная оснастка удалена exactrestore570.

### BUG-0020

- Status: verified
- Source: TEST-0031 H03,4декабря2026: пользователь отозвал раннее ручное подтверждение KO2 и сообщил FAIL KO2/KO3 — «убила мгновенно без анимации и захвата, звука»; raw QA0031_FLUSH_C03_KO3_REPORTED_FAIL.nbt SHA270fa0ad877fda5da8d54b9f50f8dbaabe2f83fe41367281c3bdad68496d47c3.
- Components: QA-only KO-during-GRAB fixture; клиентская наблюдаемость CatFear
- Related: TEST-0031, TASK-0022, BUG-0019, INV-0001
- Symptom: Native/head/input сканер даёт PASS, но пользователь не наблюдает требуемый видимый GRAB до контролируемого KO; ручной FAIL не маскируется nativePASS. Первая положительная реплика KO2 сохранена как позднее уточнённая отрицательной. Это дефект постановки клиентского испытания, игровой instakill данными не подтверждён.
- Cause: tick каждые5t вызывал head_knockout при первом реальном grip_seat. KO2: phase3/gripped1/seat t65, KO1/alive1/HP1/release t70; KO3: grip t70→KO/release75. Команда стенда прерывает видимый GRAB через≤5t, пакет/анимация могут не успеть наблюдаться. По primary CatFear GRAB=36t; hurt/crack/torn sound относятся кphase4(t2/t16+/t28), поэтому в корректно прерванной phase3 эти звуки не ожидаются. Отсутствие звука разрыва не равно сбою звука полного цикла; критерий «звуки предусмотренной ветки» не менялся.
- Fix: Применён только QA-only delay20t с fresh phase3/gripped1/torn0/alive/same cat+seat guards и failclosed I. Guarded live allowlist6/backup2/hash/journal/reload/preflight проверены; после испытаний функции удалены exact world restore. Source/JAR/механики/дрожь камеры не менялись.
- Regression: Только KO2/KO3 адресно повторены: оба native/input1400 PASS + отдельные manual PASS видимого GRAB и нормального восстановления. Ранние manual FAIL/native PASS/raw сохранены раздельно. Независимое review принято; [Итог и границы доказательств](modules/cats-and-creepers.md#закрытие-test-0031-4-декабря-2026).

### BUG-0019

- Status: verified
- Source: TEST-0030 head_full, runtime03/server.log22:18:44–22:18:58; QA0030_FLUSH_FINAL.nbt; первичный bytecode-анализ TASK-0022 от2декабря2026.
- Components: Why Creepers Fear Cats player torn; Hardcore Revival; смерть/нокаут
- Related: TEST-0030, TASK-0022, TEST-0031, COMP-0006, INV-0001, DEC-0012
- Symptom: Полный захват вызвал torn, нокаут и затем ERROR HardcoreRevival: non-alive player in knocked out state; мод сбросил knockout state. Runner03 success=false с ошибкой Server emitted ERROR/FATAL, exit0 и штатным восстановлением. Чистая совместимость полного сценария не принята.
- Cause: TASK-0022 локализовал несовместимую трактовку alive: первый torn переводит игрока в HR KO, но тот остаётся alive; tearPlayer вслед за этим пытается fallbackkill (в записанной попытке id9 отклонён, точная причина отказа неизвестна). wearsHead/preyValid не исключают KO и выбирают того же игрока повторно. torn входит в bypasses_invulnerability, а HR пропускает такие damage/death для ужеKO, поэтому второй torn id10 HP1→0 вызывает non-alive+KO ERROR на следующем HR tick. CombatAudit.finalDamage изначально Float.NaN и обновляется лишь damage events: id9 NaN — sentinel отсутствующего этапа измерения, не доказанный NaN-урон. Обе torn сохранены; поздний ERROR не приписывается одному первому вызову. [Точные primary-методы и границы](modules/cats-and-creepers.md#подтверждённая-причина-bug-0019).
- Fix: Согласованный DEC-0012: три CatFearRevivalCompatMixin WrapOperation для wearsHead/preyValid/tearPlayer с HR-KO guards, прежними nonKO original вызовами и post-torn cleanup. HR-конфиги/damage tags/силу/таймеры/clientreset не меняли. Кандидат66db проверен временно и откачен; sourcefix локален; клиентская приёмка завершена TEST-0031.
- Regression: TEST-0031: full/revive по3набора samecat, по1torn/0genericKill/0HRERROR;3alreadyKO безатаки,3KOвоGRAB releaseбезtorn;3correctlogout realpretornkick/offline/rejoin/cleanup.45serverPASS independently replayed. Финальный адресный клиентский прогон подтвердил camera/input и fullaudio-render в полных окнах; verified относится только к испытанному кандидату66db и согласованному объёму. Старый TEST-0030FAIL/3invalidattempts сохранены.


Проверенная версия: кандидат66db, TEST-0031 PASS4декабря2026; исходный установленный ce13 восстановлен, постоянного rollout нет. [Итог и границы доказательств](modules/cats-and-creepers.md#закрытие-test-0031-4-декабря-2026).

### BUG-0018

- Status: verified
- Source: TEST-0030 eligibility_tamed_cat; QA0030_FLUSH_INTERRUPTS_DONE.nbt; parasites/check.mcfunction; TASK-0022 native TamableAnimal/AbstractHorse bytecode.
- Components: Parasite eligibility; приручённая Cat; vanilla NBT
- Related: TEST-0030, TASK-0022, TEST-0031, COMP-0006, INV-0001, DEC-0012
- Symptom: Приручённая взрослая кошка с Owner, без CustomName/leash/InLove, дошла до RNG: rng_result=18 вместо раннего отказа. Заражения в этой попытке не было, поскольку выпало не1.
- Cause: check проверяет только Tame:1b, тогда как TamableAnimal (Cat/Parrot) сохраняет Owner/Sitting, а при чтении Owner устанавливает tame-state. AbstractHorse отдельно сохраняет Tame и Owner: прежний Tame guard нужен и не должен заменяться одним Owner. В before реальной Cat Owner есть, Tame нет, RNG18 подтверждает пропуск защиты. Остальные4guards остановили RNG, adult получил1 и tldb.p_host. [Причины/предложение](modules/cats-and-creepers.md#подтверждённые-причины-bug-0016-и-bug-0018).
- Fix: Ранний Owner guard добавлен перед сохранённым Tame guard, прочими защитами и одним RNG1..20 (DEC-0012). Синтетический Tame кошке не добавлялся; существующая инфекция автоматически не снимается. Код проверен в candidate66db, внешний стенд возвращён к исходным JAR/core.
- Regression: TEST-0031 eligibility48 independently PASS:30protected возвращаются до RNG сp_checked/безPassenger,18wild выполняют один RNG1..20. Cat/Parrot сOwner/nativeTame1 безTame, Horse/Donkey/Llama сnativeTame и отдельныйTame-onlyhorse, Name/Age/leash/InLove сохранены. Естественная5%частота этим не проверена; старый TEST-0030FAIL сохранён.


Проверенная версия: кандидат66db, TEST-0031 PASS4декабря2026; исходный установленный ce13 восстановлен, постоянного rollout нет. [Итог и границы доказательств](modules/cats-and-creepers.md#закрытие-test-0031-4-декабря-2026).

### BUG-0017

- Status: verified
- Source: TEST-0030 follow-check1-verifier-v1.json и независимая проверка native Minecraft1.21.1 FollowOwnerGoal/Cat.
- Components: Одноразовый scratch QA analyze.py; критерий следования кошки
- Related: TEST-0030, INV-0001
- Symptom: Не утверждённый планом порог Euclidean≤3 дал3сигнала FAIL на min3.035/3.537/4.242, хотя они совместимы с ванильным следованием. Это результат ошибочного измерителя, не установленный игровой дефект.
- Cause: Cat.registerGoals создаёт FollowOwnerGoal(cat,1.0,10.0f,5.0f), priority6: запуск distance²≥100, остановка при distance²≤25 либо завершённой navigation. Teleport при distance²≥144 выбирает dx/dz=-3..3,dy=-1..1 и центр блока; CatFear возвращает прежний goal/priority и не меняет пороги. Следовательно, Euclidean3 не является действующим требованием.
- Fix: В локальном анализаторе проверяется фактическая дистанция перед переносом и native start10/stop5; недостаточная дистанция — INCONCLUSIVE, не игровой FAIL. Семантическое требование сохранённого следования не ослаблено. Игровой код/JAR не менялись; исходный verifier-v1/source/raw сохранены, новый анализ только воспроизводит измерение из тех же NBT.
- Regression: Независимая обработка CHECK1 даёт5PASS/1INCONCLUSIVE по native-порогам; полный replay12follow даёт11PASS/1I/0игровыхFAIL. Значения native start/stop, фактические d_start/min_after и диагональная teleport-точка nuke3 сверены, v1/исходные3сигналаFAIL/raw сохранены отдельно. У ordinary2 d_start7.157 не выполняет предпосылку10; она не превращена в PASS. Игровое повторение успешных сцен не проводилось, исправлена только диагностика; полная визуальная/звуковая приёмка остаётся отдельной.

### BUG-0016

- Status: verified
- Source: TEST-0030, runtime01 parasite_wild_1 NBT и независимый bytecode-review точных установленных Enhanced AI4.2.4.0/InsaneLib2.4.33.1.
- Components: parasites/attach.mcfunction; Enhanced AI per-entity overrides; InsaneLib ModNBTData
- Related: TEST-0030, TASK-0022, TEST-0031, COMP-0006, INV-0001, DEC-0012
- Symptom: Предусмотренные attach исключения EAI сохраняются в старой ветке NBT, но активные disable_falling_swelling/break_vehicle/breach/ignore_walls остаются1. В parasite_wild_1 это подтверждено во всех16кадрах крипера; кошка при этом завершила захват, носитель сохранился.
- Cause: attach пишет NeoForgeData.insanelib.nbt_tags.enhancedai ПОСЛЕ summon; текущий ModNBTData читает корневую NeoForgeData.enhancedai. К этому моменту EAI join уже назначил признаки. EAIData.apply/applyIfAbsent/changed вызывают onChange; поздняя NBT-запись не обновляет cached walkingFuse/betaStrafe или Angry side effects (Fuse/radius/sound/force). Namespace ранее независимо подтверждён; TASK-0022 дополнительно установил порядок NORMAL join/callbacks и lazy explosionSize в canUse. [Первичные методы и предложение](modules/cats-and-creepers.md#подтверждённые-причины-bug-0016-и-bug-0018).
- Fix: Правильные семь root effective EAI false-ключей заданы доsummon, HIGHEST ParasiteEaiCompat подготавливает только server tldb.parasite перед NORMAL callback (DEC-0012). Global/everytick reset не введён; unrelated/legacyNBT сохраняется. Кандидат66db прошёл адресные серверные проверки, внешний оригинальный стенд восстановлен.
- Regression: TEST-0031: freshparasite4условия×3,3contact/orphan, nativeflags7false/goalwalking0/beta0/radius3,3раненыхlegacy×2реальныхload сUUID/ride/scale/effects/HP4/6/legacybranch сохранены иFuse30/R3.9nonparasitecontrols иnarrownoDevflags/gate отдельноP; noDevaggregateFAILfreshHP4→60 сохранён как ошибочная предпосылка initialIMhealth, не healed-savePASS. Адресная клиентская звуковая/визуальная приёмка завершена; естественная/LAN/Release совместимость вне текущего объёма; DisableFallingSwelling относится кcauseFallDamage, не общему запрету фитиля верхом.


Проверенная версия: кандидат66db, TEST-0031 PASS4декабря2026; исходный установленный ce13 восстановлен, постоянного rollout нет. [Итог и границы доказательств](modules/cats-and-creepers.md#закрытие-test-0031-4-декабря-2026).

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

TEST-0034 / TASK-0026: естественный автоматический EAI перенос настоящего игрока подтверждён из низкого укрытия и воды, отрицательные спокойный/доступный контроли приняты. [Условия/доказательства/границы](modules/enderman-natural.md). Исторический reported сохранён: исходные условия прежнего эпизода неизвестны, причина не установлена; обычные частицы не гарантируют перенос.
