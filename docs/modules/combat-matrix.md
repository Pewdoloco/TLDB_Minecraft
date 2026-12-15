# Итоговая матрица ИИ и урона

## Объём TASK-0025 / TEST-0033

Пользователь поручил продолжить соответствующую часть TASK-0009. Это QA текущей установленной Development66db, а не новый баланс/переписывание ИИ. Зависимости: OBS-0009/0010, COMP-0006, BUG-0007, TEST-0007/0016; обязательны INV-0001/0002/0005/0006/0009. Постоянная установка TASK-0024 и её незакоммиченные11путей сохраняются. LAN/Release, естественная телепортация эндерменом BUG-0008 и отдельные train/light/content-задачи остаются в BACKLOG.

Существующий MobAttributeChecks (исторический87PASS) проверяет синтетические IM0/125/250, leader, postedjoin и in-memoryNBTload, а CombatChecks — FakePlayer200HP/прямойhurt/engineрасчёт взрыва и navigationidentity. Эти результаты не выдаются за новую фактическую игру. DevelopmentChecks.verify отдельно содержит boundary−40/−41/cover31/32/80; MobAttributeChecks сам эти границы не покрывает. Здесь новые реальные joined/save-reload/стрелы/взрывы/AIслучаи, предыдущие компоненты используются с исторической датой/границами.

## Итог 15 декабря 2026

Конечная матрица завершена: **141 PASS, 0 FAIL, 1 INCONCLUSIVE из 142**. Классификации всех строк и неизменность источников независимо проверены. [Построчный индекс с SHA](combat-matrix-results.json). TASK-0025 завершена: независимая проверка данных, очистки и документации принята без блокеров. TEST-0033 имеет status blocked из-за одной неподтверждённой строки; общего PASS нет.

| Группа | PASS | INCONCLUSIVE |
| --- | ---: | ---: |
| A: композиция | 72 | 0 |
| P: сохранение/restart | 3 | 0 |
| B: защита | 10 | 0 |
| C: щит/iframe/grace | 12 | 0 |
| D: взрывы/HR | 29 | 0 |
| E: естественные решения ИИ в стенде | 15 | 1 |

Последние два повтора C подтверждены точными игровыми отметками. Front: first=2412250, fire=2412270, hurt=2412272 — щит удерживался непрерывно22 тика до попадания, shield=true, HP16→16, износ7. Raising: first=fire=2413073, hurt=2413075 — непрерывное использование в течение2 тиков, blocking=false, shield=false, HP16→4, finalDamage12. Обе сцены завершены при after=fire+60; login558, UUID игрока, UUID источников, Owner стрел и native/NBT согласованы. Пользователь удерживал ПКМ после явного сигнала; вводов через UI во время сцен не было. Использованы прежние start_0/start_2 с задержками600/1200t, без нового пакета, JAR или обхода защит.

C_RETRY_FINAL rawSHA `b212a99beedce8f80f515011c1f77dc1825422e8a311b24246558448911dcf80`, native logSHA `d8e6db740031fc600cfd841c142b6c51e002b09dc96855776e07c6acab4b60eb`. C_RETRY_COMBINED exact05parent+06prepared+08actual (разделителиLF), SHA `365402ef155bb05bd1609a1a1fade759d2bb4e5e10432f0562351c6ae7d798b0`; proof связывает raw/logreceipts и exactold10/архивold2. HurtID дедуплицируется пофактическойJVMepoch05/08, не глобально между перезапусками. Исходные C_FINAL8P4I/C_FIRST_QUALIFIED10P2I и обе невалидныестарыеarrowстроки сохранены, не переписаны.

Единственный итоговый I — E_rider_avoid1shoot1_post: контрольный player_attack с raw1 вернул success0/result0, HP не изменилось. Наблюдались щит во второй руке, изменения HurtTime/HurtByTimestamp и последующие lastAttacker/стрелы, но повреждение от провокации не подтверждено. E_QUALIFIED15P1I сохраняется; этот I не доказывает дефект игры и не считается PASS. BUG-0007 остаётся reported: историческое неизмеренное нулевое повреждение не закрывается этой матрицей.

Runtime08 запущен пользователем через run.bat/GUI после исчезновения управляемого07. Наблюдались штатный GUI stop в18:08:26, сохранение всех трёх измерений, Discarded service и завершение процесса. Клиент записал Stopping! в18:08:52, вспомогательный CrashAssistant завершился сам. Код выхода08 неизвестен, отчёт runner отсутствует; код0 и success=true не заявляются. Runtime01/04/05/06/07 сохраняют INCONCLUSIVE по завершению, runtime02false/BUG-0022 также сохранён; чистый runtime03 подтверждает P с реальным перезапуском. Исходные свойства из старого журнала07 возвращены штатным recover после завершения всех JVM, исторический backup сохранён.

Очистка: smoke_skel восстановлен точно к исходным570 файлам с постоянной66db; world_after архивирует1033 файла после QA. Проверены7 постоянных файлов, SHA и метаданные6779 файлов основного мира,177 конфигов, исходные properties, исторический backup, соседние моды и исходники. Все373 QA-файла отсутствуют, журнал установки QA и3 журнала расширений закрыты. Java, runner, слушающий порт и pending отсутствуют. Raw, журналы, backup, world_after и полный audit находятся локально в ignored `scratch/qa/combat-matrix`; индекс SHA в docs не заменяет эти байты и не означает их отправку в GitHub.

Границы: композиция A, сохранение P, контролируемые источники и окна естественных решений ИИ разделены. NoAI-контроли, периодическое лечение раз в20 тиков и наблюдение раз в20 тиков в радиусе24м не подтверждают вероятности событий, непрерывную видимость цели, отсутствие выстрелов или одновременность действий. LAN/Release/BUG-0008 и прежние кошки/Cave/TEST-0023 не повторялись. Новых игровых правок, версий, изменений heap/ОС или глобальных инструментов нет; коммит/push не разрешены.


## Историческая точка 15 декабря перед двумя повторами

Независимо приняты139/142: A72/P3/B10/D29/Cauto6/Cmanual4/E15. C_FIRST_QUALIFIED10P2I и E_QUALIFIED15P1I приняты; два C I требуют только standardstart0/2 из-за actualusing_item gaps, один E I остаётся из-за неподтверждённого damageprovocation. Старые FAIL/I/raw сохранены; BUG-0007 reported не закрыт. Runtime06 после паузы отсутствует, exit/report неизвестны (INCONCLUSIVE), diskstorage точно=C_RETRY_PREPARED94f59ec2…8ccdc; resume-recovery06 вернул properties/историческийbackup при неизменных protectedbaseline/QAмире. Два shieldretry НЕ запускались; shield01 preparation УЖЕ применена, повторно rearm не выполнять. После освобожденияпамяти preflightPASS; узкий independentgate принят. Runtime07 READY, resumedverifyPASS: весьQAstorage точно=prepared94f59ec…8ccdc, повторногоrearmнет. Клиентещёожидается; start0/2не отправлены. Трёхисточниковая композиция05+06+07 принята как измеритель, actualretry/cleanup ещё не проверены; syntheticmixed7/state11pass не являются игровым PASS. Snapshot570 backed_up/373QAфайлаinstalled; полная cleanup впереди. Точное продолжение — [HANDOFF](../HANDOFF.md). Commit/push не разрешены.

Оперативные сведения ниже с прежними subtotal/runtime относятся к датированным этапам; на той точке139 были приняты независимо, повторно их не запускать.

## Конечная матрица

| Группа | Строки и условия | Доказательства/ожидания |
| --- | --- | --- |
| A: композиция | 24геометрии/типа×IM0/125/250 =72: OW zombie/skeleton leader0/1 и pillager наY300/−20/−50 (15), Netherwitherskeleton/Endenderman наY80/−50 (4), действительная существующая mountainfixture zombie202/270/307/314 и leader270 (5) | Реальный join/production mobs tick, actual attribute get/NBT/modifiers/fullinitialHP. Surface0 взята наY300: кровля мира≤320 не даёт32блока относительнойглубины; Y80 мог бы случайно попастьпод естественнуюгору. NoAI/NoGravity/Invulnerable только уA-диагностическихсущностей защищаютотпадения/горения, не меняют HP/броню/IMмодификаторы. IM задаётся только для QAигрока штатной командой мода в резервированном мире, значения/близость игрока измеряются; конфиги не меняются. Точные boundaries остаются отдельным компонентным/статическим знанием. NonOWожидание определяется productiondispatcher, а не helperzone. |
| P: сохранение | 3представителя A: wounded7/reinit/moveout→реальныйsave/serverstop/restart/load | Те жеUUID, HP7 и максимум/модификаторы; ни исцеления, ни удвоения. |
| B: защита | meleecontrolledraw4 и реальнаяarrow×none/iron/ProtectionIV/ResistanceI/AbsorptionI =10 | Actualequipment/effects/source/difficulty/HP/absorption/finalDamage; сравнение matchedraw, безлетальногоHRclamp. Controlledraw не объявляется настоящим meleeAIударом. |
| C: защитные состояния | Щитfront/rear/raising дляarrow/blast (6), iframefirst/equal/stronger/expired (4), freshjoinspawnGrace/expired (2) =12 | РеальныеblockingBefore/износ/направление, iframeBefore/spawnGrace изCombatAudit, отсутствиеповреждения объясняется конкретнымпутём. Щит требует ручного удержания; вопрос о готовности пользователю отправлен. |
| D: взрывы/HR | ordinary/charged/Angry/Breach/nuke/parasite×open/iron/ResistanceI/AbsorptionI (24), covered/outside (2), lethalordinary/nuke/parasite→KO/revive (3) =29 | Реальные source/radius/position/distance/exposure/affectedlist/hurt/HP+absorption/HR. Matchedmitigation строки размещаются у краярадиуса и обязаны остатьсябезKO; отдельныйKO не подменяет mitigation. Breachflag damage не доказывает всюAI-логику взлома. |
| E: AI | foot/riderSkeleton×avoid0/avoid1shoot0/avoid1shoot1 (6сцен), zombieactualmelee surface и leaderdepth2 (2сцены); укаждой prehit/postcontrolledprovocation окна≤600t =16окон | NoAI0/actualflags/bow/navigation/LOS/light/target/arrowowner→hit или melee; target не назначается вручную. Отсутствиестрелы при stochasticavoid безпротиворечия не автоматическийFAIL. |

Всего142строки/окна. Это конечная представительная матрица с явными связями и компонентными границами, а не полный Cartesian всех модов, биомов и уровней зачарований. У каждого результата P/F/I/unrun и конкретные предпосылки. Неподтверждённое не превращается в PASS. ЗаданныеQAIM/leader/flags — тестовые входы, не измерение природных вероятностей; реальные AIрешения/попадания наблюдаются отдельно.

## Наблюдатели и ограничения

CombatAudit.watch действует2400t, снимает изменившееся AIсостояние раз20t, только ближайшие8mob в24блоках, targetevents rate-limit20t. Одновременныеgoals в одномснимке не доказывают непрерывное действие/все стрелы между снимками; не делать выводы об отсутствии редких событий за пределами окна. Damageobserver сохраняет попыткиhurt и стадии shield/incoming/Pre/Post; finalDamageNaN — sentinel отсутствия соответствующегоevent, не NaN-урон. HP-delta0 отдельно проверяется на absorption/shield/grace/iframe/geometry/HR.

Старый BUG-0007 не имеет первичных условий/лога исходного эпизода. Его нельзя закрыть успешной матрицей или повторным объяснением других взрывов5.49/exposure0 и9.83/outside. Новый unexplained0 при валидныхпредпосылках сохраняется отдельно для диагностики; менять игровые механики можно только после установленной причины и согласованного объёма.

## Состояние и воспроизводимость

Runtime05: Cauto6 независимо приняты (C_AUTO_QUALIFIED same raw8ae687ea…b13370ac/logb0a574c5…b310b14,6P; первоначальные5P1I сохраняются). Точная iframeпоследовательность t,t,t/+21 и gracefresh→+80/newlogin809 подтверждены. Pending instant_health4 duration1 в freshснимке не успел примениться: HP11.5 неизменно в одномтике, spawnGrace59/incomingfalse/resultfalse/NaN, остальные защиты исключены. Это не ослабление проверки произвольных эффектов. Итого120/142 независимо приняты; manualshield6 ожидают актуального ответа пользователя на отправленный вопрос.

E16 в runtime05 фактически завершены/explicitflush E_FINAL. Raw9c8b8def…4bbec40d/log9f395c89…ade95fe2 сохраняются; initial10P6I не переписаны. E_QUALIFIED same raw/log даёт15P1I после точного применения OBS-0036/исправления AIactorfilter и усиления defense/finitehurt guards; независимая приёмка впереди. ЕдинственныйI — E_rider_avoid1shoot1_post: контрольный raw1 player_attack вернулsuccess0/result0, HP40 неизменно. У моба был щит вoffhand; HurtTime0→10/HurtByTimestamp0→660 и AIlastAttackerAtass после команды наблюдались, но это не заменяет требуемое подтверждение повреждения. Не объявлять строку PASS по одним последующим стрелам/цели. Целенаправленное повторение пока не проводилось.

### OBS-0036

- Status: confirmed
- Source: Установленный Entity.saveWithoutId bytecode (NeoForge21.1.259-server.jar), TEST-0033 E_FINAL rider snapshots,6декабря2026.
- Components: Native QA; NBT сериализация наездника; AI observer
- Related: TASK-0025, TEST-0033, INV-0001
- Fact: Если entity.vehicle!=null, Entity.saveWithoutId сохраняет Pos как [vehicle.getX(), self.getY(), vehicle.getZ()]. Поэтому полное NBT наездника и его фактическая native позиция могут различаться по X/Z в одном тике без stale snapshot. Нельзя расширять общий позиционный tolerance для всех сущностей: требуется точный UUID носителя/тот же gametime, NBT X/Z=carrier native X/Z и Y=self native Y. Для provocationbefore/after в том же тике используется последний preframe с полными/native данными носителя. Самостоятельная native позиция остаётся отдельным измерением. Также AI-строки выбирать по точному полю mob и playerUUID; упоминание skeleton в controller паука не делает строку наблюдением скелета.
- Evidence: scratch/qa/combat-matrix/Entity-save-bytecode.txt, методsaveWithoutId offsets0–49; E_FINAL initial10P6I/raw и E_QUALIFIED same raw после строгой carrier-ветки. Это особенность формата, не изменение игровой механики или новый инвариант.

6декабря2026 после второго лимита: B10+D29 полностью закончены в runtime04; saved stopped BD_UNCLEAN содержит39rows/finished1/32framesкаждая, логALL_DONE. Без явного последнего flush и без доказанного normalstop: runtime04 INCONCLUSIVE lifecycle, исходный raw659507a9…0d786080/logbd28b7b9…8c9234a сохранены. Recovery04 вернул properties/историческийbackup при Java0/порте0; worldhashes/protectedbaseline сохранены. Первый analyzer36P3F, все3F=revive_failed; фактическая независимая приёмка впереди. Установленный1.21.1 ExplosionDamageCalculator возвращает float без floor; raw1.4284(R3,5.88)/1.8568(R6,11.76)/1.5712(R4,7.84), поэтому старое fixedraw1 ожидание сохранено как отклонённое QAпредположение. IM множитель применяется послеarmor/magic на Pre и доabsorption (actual patchedPlayer bytecode). Synthetic18/18 проверяетизмеритель, неигру.

Диагностика KO: native после20t revive=alive1/KO0/HP1 во всех3. `revive Atass true` — skipEffects=true; command инвертирует флаг при вызове wakeup, который пропускает и setHealth, и potion effects. СтрогоеHP>1 не было утверждённым требованием и противоречит этому controlled input. Старый36P3F не изменён; qualified пересчёт требует independent review primary/raw. СнятиеKO не доказывает multiplayer rescue/LAN или heal при обычном revive.

Независимая квалификация принята6декабря2026: BD_QUALIFIED raw/log побайтно те же, facts deep-equal,39P0F0I/allfinished1; только3KO переклассифицированы, finite/NaN/coherence guards сохранены. Отдельно проверены39UUID/38hurtID/29start+detonateпар/1248кадров и unrounded pipeline; covered HP0 объяснёнabsorption, outside9.83/listedfalse/нетhurt. Это итогB/D, не признание runtime04 normalexit и не финальныйcleanup. ВместеA/P принято114/142; оставшиесяC12/E16 ещё не проводились.

C12 addon_v1 не применялся: Reviewer выявил EAI join angry=false→Fuse30 вопреки summonFuse1. V2 задаёт QA Fuse1 послеjoin до snapshot и ignition; это только fixture protective-state timing, не новая игровая механика. Стандартный using_item advancement сохраняет first/continuous native use ticks без нового JAR; admission/Cфактические проверки ещё впереди. E16 unrun.

5декабря2026, фактическоеAзавершение: A_FINAL initial62P10F/raw e20c3f6f…32df65ecb4 сохранены. НезависимыйReviewer подтвердил6Endожиданий поOBS-0034 и4новыхполныхснимкапослеticking потемжеUUID (OBS-0035). A_QUALIFIED raw `c4df0456180f48cc2b91342ae08ac9cb8019110277267c70a6e493503b50830a`,72P0F; остальные68строк побайтно/структурнотеже, исходные4 точноархивированы вa_supplement иoldraw. Ни gear/HP/IM, ни исходникиигры не нормализовались. ScopedгруппаAпринятабезблокеров; generalruntime/P/B–E этимнепринимаются. Runtime02 overallfalse из-заBUG-0022 (2пустыекоманды), штатноостановлен/exit0. P3wounded7/reinit/moveoutbefore-save записаны, новыйruntime03 проводитactualdiskrestart; начальныеOW2unloadedPснимкаI/первыйGEAR_DIAGI сохранены, адресноповторенылишьотсутствовавшиепредпосылки. NetherPнеранилсяповторно.

Продолжение после перезапуска: P_AFTER.p-verdict.json даёт3P, независимо принято combat_reviewer. P_QUALIFIED_BEFORE raw f7e96e11…9e2a1f1b → P_AFTER raw eb80e211…bf6f31bb3: те же UUID, HP7, maxima136/108.8/60, теги/экипировка/модификаторы/IMFlags.Attributes сохранены. Разные JVM/runtime подтверждены, оба штатно остановлены; runtime03 success=true/errors=[]/exit0/forcedfalse, properties/main сохранены. Старые невалидные OW2/GEAR и runtime02 false не переоценены. На текущей точке75 из142 приняты, B–E unrun; сервер остановлен/клиент открыт. Новый локальный B/D addon ещё не установлен, новый backup не нужен.

### OBS-0035

- Status: confirmed
- Source: TEST-0033 A_FINAL/GEAR_DIAG/GEAR_LOADED,5декабря2026; native forceloadquery ипоздниеactualattributeget техжеUUID.
- Components: QA tick-readiness; экипировка/временныеатрибуты; interruptedruntime continuation
- Related: TASK-0025, TEST-0033, OBS-0034, INV-0001
- Fact: После прерванногоruntime01 storage.setup_ready1 сохранился, а2временныхOWflatforceloadtickets отсутствовали (вOW былилишь5исходных). A72клиентскиеволны завершились принахожденииигрокарядом. Упервых15OW/IM0снимков отсутствовалиэффективныебонусыэкипировки; только4содержалипредметы сненулевымбонусом. Ихinitialactualarmor/attack расходилисьсформулой. Позднеепослеявноговосстановленияtickets иреальнойзагрузки теже4UUID/неизменныепредметы дали armor5/7/13 иattack7.7, совпадающиесформулой. Точнаяпричинапервоначальногоотсутствиябонусов не измеренапрямо; недостаточныйentity-ticking — гипотеза, NoAI еёнеобъясняет (equipmentupdate идётдоAI). Успехновогозамера не переписываетисходныеFAIL. setup_ready неможетзаменитьактуальнуюпроверкуtickets/загрузкипослеuncleanrestart.
- Evidence: A_FINAL initial62P/10F, неизменныйraw e20c3f6f…32df65ecb4; GEAR_DIAG не содержалentities (unloaded), сохранён; GEAR_LOADED raw9b151e62…22d872dc7/diagnostic JSON содержит sameUUID/gear_same/hand_same true. ДляитоговойAприёмки требуются4полныхадресныхснимкапослеticking, анеобнулениеожидаемойброни.

Возобновление5декабря2026: runtime01 подготовилполигон, но прерван лимитом до A/join, exit/normalstop неизвестны (INCONCLUSIVE). Свойства восстановлены штатным recover с сохранением историческогоbackup/protectedbaseline; resume-recovery01. Новыйruntime02 READY, native storage подтверждает setup_ready1 и отсутствие Arows, повторload/build не нужен. A72 ещё ожидают клиентскогоjoin. Новый ignored runroot `scratch/qa/combat-matrix`, новый exactworldsnapshot создаётся перед установкой QAфункций. Используются существующие world_guard/server_smoke/CombatAudit/CatsChecks, без новогоJAR. Штатные команды IM прочитаны из установленного ImprovedMobsCommand bytecode, источник сохранён в runroot. Snapshot включает playerIMdifficultydata, поэтому тестовые изменения сложности игрока возвращаются exactrestore; основной мир/конфиги не запускаются и не меняются.

Координатор владеет docs/fixtures/runtime. Reviewer сначала оценивает стабильнуюматрицу/оснастку, затем фактическиеraw/verdict/cleanup. До начала каждого runtime — процессы/порт/память/locks; исходные8GiB неизменны. Normalstop, архивworld_after и exactrestore исходного66db-состояния обязательны. Старые завершённые manifests TASK-0024/TEST-0031 не переиспользуются; ихдоказательства не меняются.
