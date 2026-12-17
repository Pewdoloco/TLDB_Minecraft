# Окружение и аудит контроля качества

TASK-0038 / TEST-0044: новый `scratch/qa/audio-deploy`, существующие deployment/world/settings/WASAPI/analyzer переиспользованы без установки инструментов. Python запускается `python -X utf8 -I -B` (начальная CP1251 read_text ошибка setup сохранена, до мутаций); процессные/systemenv не меняются. `guard.py backup` уже выполнен сfresh570/241; `deploy.py prepare|stage|audit|rollback` — exact3JAR transaction сC→31c6. `scene.py` временно установилQApack и2options, теперь `finish.py restore|audit` уже выполнены: **restore/backup повторно неисполнять**. `server_smoke.py --interactive --level smoke_skel --log scratch/qa/audio-deploy/runtime01/server.log --timeout 7200` требовалPTY, теперь завершён. `capture_wasapi.py LABEL SECONDS`, `observe_stop.py LABEL MARKER COUNT`, `export.py LABEL`, `analyze.py LABEL EXPORT LOG band`, `quality.py background` и `background_analysis.py` фиксируют адресные условия; исходныйcapture имеетlegacyTASK37metadata. Новыеpermanent3JAR31c6/3rawCbackup; полныйRelease не проверен. [Результаты/ограничения](modules/audio-and-hearing.md#постоянная-development-установка--текущий-этап).

OBS-0047: новый `scratch/qa/audio-closure` переиспользовал guards с собственными fresh570/241, клиент31c6/serverC. `python -I -B scripts/server_smoke.py --interactive --level smoke_skel --log scratch/qa/audio-closure/runtime01/server.log --timeout 7200` с явнымPTY. QA namespace close43, `export.py LABEL` после save-all flush, `analyze.py` сверяет19nativecases/58frozenSHA; analyzer-v1 defaultfalse NoAI KeyError сохранён. Физическое удержание ПКМ выполнял пользователь; штатный sky API не заменялся скрытым SendInput. `finish.py inspect|restore|audit` уже выполнен с exact QA570/settings241/C3/Java0/world_after600: **не повторять**. Полный CIM потребовал обычного Windows-контекста после sandbox-denied; новых инструментов/globalsettings нет. [Условия/отклонённые попытки/границы](modules/audio-and-hearing.md#obs-0047).

OBS-0046: liveслуховой стенд потребовал замены nativeNoteBlock/RECORDS (SPR bypass приupdate_moving_sounds=false) наimpulsecommandblock сplaysound bell block/volume3/pitch1 втомжецентре. Использован прежний40tickclock; пак/reload/настройки/source/JAR не менялись. Локальные javap установленногоNoteBlock/SPR и spr-source-diagnosis.json сохраняют причину. ambient-debug — runtimeвизуальныйиндикатор, конфигнепишет. Полныйотчёт/результаты — [OBS-0046](modules/audio-and-hearing.md#obs-0046).

TASK-0037 / OBS-0045: новый `scratch/qa/audio-listening` переиспользует прежние guards с отдельными fresh570/241 и неизменным source. `guard.py prepare` установил толькоclient31c6; `server_smoke.py --interactive --level smoke_skel --log scratch/qa/audio-listening/runtime01/server.log --timeout 7200` запущен с явнымPTY. Это описание первоначальнойподготовки; теперь runtime завершён, restore/audit выполнены точно. `export.py LABEL` читает SavedData после save-all flush; `analyze_ats.py` проверяет выбранные native cases и сохраняет frozen logs/SHA; v1/v2 failures оставлены. Временная UI attack=F7 вернулась кЛКМ. `active_audit.py` сверяет protected с явнымcandidate/level-name исключением, нормализацию properties проверяет семантически и поrecovery originalSHA; v1rawSHA ожидание сохранено. `finish.py inspect|restore|audit` относится только кновомуrunroot; после личной оценки выполнен, повторнонеисполнять. world_after615 сохранён. Новых зависимостей/globalsettings нет; [результаты и ограничения](modules/audio-and-hearing.md#obs-0045), активные команды — HANDOFF.

BUG-0028 / TASK-0037: новый `scratch/qa/ear-hush-fix` использует прежние world/client guards с fresh570/241 и явным exception только согласованного HUSH sourcehash. Существующий `python -I -B scripts/build_fixes.py fixes --output scratch/qa/ear-hush-fix/candidate` вызван с task-local процессным TEMP после отказа sandbox TEMP; system/global настроек не меняли. JDK21, Python3.14/NumPy2.4.1 прежние. `component.py` компилирует реальные candidate callbacks и явные MC/itemstubs, проверяет12961 условий и installedcallgraph; это не standaloneMixintransform. `capture_wasapi.py` — точная копия прежнего измерителя SHAebb93125…43fc, без микрофона/setters. `analyze.py LABEL EXPORT LOG band` сохраняет отдельно500–5000Hz matched-gain, исходная unfiltered qualityFAIL сохранена; `background_analysis.py`/`return_verify.py` разделяют короткоеI и достаточное окно. Native observer хранится во временном hush43 QA datapack. `finish.py restore|audit` относится только к этому свежему runroot, теперьrestored; повторнонеисполнять. Нормальные интерактивные QA запуски требуют явного PTY: runtime01 штатно завершился по закрытомуinputдо сцен, runtime02 — рабочий; обаreport/JVMexit различены. [Подробности и границы](modules/audio-and-hearing.md#исправление-bug-0028--адресная-регрессия).

TASK-0037 / TEST-0043, акустический этап OBS-0044: существующие Python3.14/NumPy2.4.1 и Windows WASAPI, без установки пакетов. Task-local `scratch/qa/audio-scenes/capture_wasapi.py LABEL SECONDS` (1..300, ранняя штатная остановка файлом audio/LABEL/stop) пишет явно выбранный FiiO eRender shared loopback в rawfloat32/PCM16WAV с packet/QPC/UTC/SHA. Микрофон, default endpoint и системная громкость не меняются. Текущая модель не поддерживает audio input: субъективное слышание не проверяется. Предустановленный VLC3.0.24 не дал рабочей калибровки, установка/обновление не предпринимались. `export.py LABEL` читает native SavedData после save-all flush; `analyze_audio.py LABEL [analysis-qpc.json]` проверяет непрерывность и HRTF-окна, `analyze_cases.py LABEL EXPORT LOG` сопоставляет игровой case и raw audio. У HRTF первоначальные окна смещены относительно первого QPC на≈20ms; corrected analysis-qpc.json учитывает это (в раннем hrtf_full только оценка arrival, free-air имеет perf/QPC). Это не sample-accurate измерение физической задержки наушников. Новые `guard.py`/`finish.py` переиспользуют прежние world/client guards с отдельными свежими манифестами; старые restored manifests не исполняются. [Условия/неудачные подходы/границы](modules/audio-and-hearing.md#obs-0044).

### OBS-0043

- Status: confirmed
- Source: TASK-0037 / TEST-0043; локальный native-probe-v2/v3/v4, Library/SPR javap,16декабря2026.
- Components: OpenAL HRTF context attributes; FiiO Q series; Realtek; HyperX playback
- Related: TASK-0037, TEST-0043, BUG-0027, DEC-0014, INV-0001, INV-0002, INV-0006, INV-0009
- Fact: FiiO доступен и в текущей native-enumeration является default; latestgame log ранее16декабря был Realtek/off, это другой момент. На всех3playbackdevices ALC_SOFT_HRTF/одинdataset доступны. Resettrue даётhrtf1, createContext безHRTF сбрасывает0; explicitHRTFtrue/false в SPRcontext сохраняет limiter1/aux4/freq/каналы. Postcontext reset включаетHRTF, но выключает limiter — отвергнутый подход. Nativeпробы бесшумны, sources/capture0; все24V4handlesclosed/errors0. Факт включения не является проверкой восприятия в наушниках.
- Evidence: scratch/qa/audio-and-hearing/native-probe-v2.json (15exact), v3.json (18/limiterрегрессия), v4.json (24/explicitSPR), Library.javap.txt/SoundPhysics.javap.txt; java-harness.txt187/18/обаorders/aliastrue9, failedv1 сохранён. Live-baseline-C.json/client-C-baseline-true.log: FiiOrequestedtrueactualfalse; live-candidate-on.json/client-candidate-final.log: true/true→false/false→true/true. Обаactualloaded OpenAL.dll SHA2560630aa42492f78126da1c4d99769632e03c55b2e63b050efe7e3005e07e3e6fc совпали с извлечённым3.3.3DLL, ALSOFT1.23.1; jcmduser.dir подтвердилпрофиль. V1ошибочно MONO4112 вместо LIMITER6554, сохранён и не используется как окончательное доказательство. SandboxCIM отказал/Get-Process не видел desktopJava, fullCIM/moduleaudit выполнен в разрешённомобычномWindowsконтексте; finalJava0, settings241/protectedSHA exact, новыхинструментов/системныхизмененийнет. [Отчёт/команды/границы](modules/audio-and-hearing.md).

TASK-0036 / TEST-0042: существующие Python3.14/JDK21/server_smoke, CurseForge и computer-use skill/@oai/sky; установок/сборки/deploy/обновления версий нет. Локальные ignored helpers scratch/qa/railway-journey: guard.py переиспользует прежние world_guard/client_guard с новым manifest; options_guard.py prepare|restore разрешает ровно временные toggleCrouch=true и key_key.use=U; export.py LABEL читает raw native SavedData/NBT после save-all flush; report.py и report.py receipt проверяют native snapshots/ручные UI-оговорки и фиксируют SHA. Фазы завершены, backup/restore/сцены не повторять. Два запуска: `python -I -B scripts/server_smoke.py --interactive --level smoke_skel --timeout 10800 --shutdown-timeout 90 --log scratch/qa/railway-journey/runtime01/server.log`, затем runtime02/server.log для normal restart, tty=true. Native console fixture-команды и tick freeze применялись только в QA-мире; protect-переключатели не менялись. Первая остановленная guard-попытка с живым завершающимся клиентом сохранена; final processes/listener0 допущен к exact restore. [Компоненты, результаты и ограничения](modules/railway-journey.md), OBS-0042.

TASK-0034 / TEST-0041: только существующие Python3.14/JDK21 javap/zipfile/NBT и архив world_after TASK-0033; новых инструментов/установок/runtime нет. Одноразовые `python -I -B scratch/qa/realm-diagnostics/inspect_sources.py` (immutable sources/80receiptSHA/скан6905NBT74JAR), `analyze_cases.py` (архивныеentity/chunks и5JSON-modelcases), native `javap -p -c -classpath <local-server-srg-or-mod-JAR> <class>` сохраняют данные только в ignored runroot. Completedscan/receipts не перезаписывать. protection.json подтверждает archive666/QA570/main6781 и прочие protected SHA; мирами/seed/профилями не управляет. Нативного replay/рендера исправления этим не выполнено. [Результаты/причины/ограничения](modules/realm-natural.md#адресная-диагностика-task-0034--test-0041).


TASK-0033 / TEST-0040: прежние Python3.14/JDK21/server_smoke и CurseForge через computer-use skill/@oai/sky; новых зависимостей/сборки/версий/heap/ОС-настроек нет. Одноразовые helpers только в ignored scratch/qa/realm-natural: guard.py переиспользует существующие world_guard/client_guard с новым manifest; survey.py/nbt.py/details.py/belt.py читают Anvil/NBT/палитры и сопоставляют шаблоны, localreader6checksPASS. Команды: `python -I -B scripts/server_smoke.py --interactive --level smoke_skel --timeout 10800 --shutdown-timeout 90 --log scratch/qa/realm-natural/runtime01`, второй запуск с timeout7200/runtime02; `python -I -B scratch/qa/realm-natural/survey.py scan <stopped-world> <new-label>`, `details.py <stopped-world> sample`, guard.py backup|restore|audit|f2 LABEL. Завершённые backup/restore/сцены не повторять; архивworld_after666 иbefore570 сохранены. Native `/locate biome` → frozen6окон → forceload256первый/64дальше → save/normalstop/offlinescan → отдельныйvisualruntime. Runtime01false поERROR/02true; clienttimeout первойгенерации и методические ограничения не скрыты. [Результаты/границы/очистка](modules/realm-natural.md).


TASK-0032 / TEST-0039: существующие Python/JDK/server_smoke, CurseForge и computer-use skill/@oai/sky; новых установок/сборки/версий/ОС-настроек нет. Одноразовый `python -I -B scratch/qa/vanilla-chests/guard.py inspect|backup|restore|audit|f2 LABEL` переиспользует world_guard/client_guard с новым manifest; `report.py` фиксирует 87 SHA/37 F2 и 10 native checks. Завершённые inspect/backup/restore/report не повторять. Runtime: `python -I -B scripts/server_smoke.py --interactive --level smoke_skel --timeout 7200 --log scratch/qa/vanilla-chests/runtime01` (tty=true). Здесь runtime01 — файл лога без расширения, report runtime01.json; properties backup в runroot. Normalstop/close, exact570/post571/client241, protected SHA и CIM process/port0 подтверждены. Ограничения оснастки/first-person контроля и audit-v1 false positive — [отчёт](modules/vanilla-chests.md).


TASK-0030/TEST-0037,16декабря2026: новых инструментов/зависимостей/сборки/heap/ОС/volume не меняли. Постоянно установлен ранее проверенный C SHAaa858968…58f7e (версия1.43.17), source/client/server одинаковы. Одноразовые `python -I -B scratch/qa/underwater-ats-deploy/deploy.py prepare|stage|audit|rollback`, `world.py backup|restore|audit`, `client_guard.py backup|restore` используют existing file_lock/atomic_write/preflight/world_guard и новые manifests; завершённые prepare/stage/restore не повторять. Три raw66dbbackups и deployment=deployed остаются, world=restored570/after571/client241. Guard03/rehearsal03/26cases/SHA допущены Reviewer; actualOSsymlink не создавался, predicate-модель отдельно. RealCIM/port/sessionlocks/stopped-per-replace фактически прошли при prepare/stage/audit.

Runtime: `python -I -B scripts/server_smoke.py --level smoke_skel --interactive --timeout 180 --shutdown-timeout 90 --cmd "datapack list enabled" --cmd "forceload query" --cmd "say TEST0037_READY" --expect "TEST0037_READY" --wait 1 --log scratch/qa/underwater-ats-deploy/runtime01/server.log` (tty=true). Отдельно существующий CF-профиль через computer-use skill/@oai/sky,22nativeF2, меню Quit; jcmd `VM.system_properties` вывел толькоuser.dir уclient6040/helper24868 и подтвердилinstance. Секреты запуска не выводились. Root полныйCIMjava0/runner0/portfree,normalexit0/propertiesrestore и clientbaseline3ERROR сохранены. Широкие106/native57/render25/TEST-0023 не повторялись. [Факты и границы](modules/underwater-ats-fix.md#исполнение-task-0030--test-0037-16-декабря-2026).

TASK-0029/TEST-0036 использует прежние Python3.14/JDK21/MixinExtras0.5.5 и scripts/build_fixes.py/server_smoke.py, без установки инструментов/зависимостей. Build с task-local TEMP/TMP=scratch/qa/underwater-ats-fix/temp и --output в candidate-B0/C; команды/версии — [отчёт](modules/underwater-ats-fix.md). Диагностика `tldb dev underwater_ats_verify <label>` scheduled/Dev-only, production-mixin Dev не использует. Временный B0 server-only/C server+client, независимые snapshots570 и fullclientsettings241; guards/capture/analyze/scene_results/final_audit локальны в ignored scratch/qa/underwater-ats-fix. Обе фазы восстановлены, final-cleanup-audit/receipt сохранены. Computer-use @oai/sky управлял согласованным окном/F2/штатным закрытием; новых системных настроек/heap/volume нет. CrashAssistant предупредил о памяти при старте клиента, startup/join успешны; performance этим не принимается.

TASK-0028/TEST-0035 использует существующие Python/JDK21/server_smoke, dev underwater_light_verify и MithrilSet.debug (tag tldb.dbg_stealth), без установки зависимостей/сборки/новых JAR. Одноразовые snapshot/setup/capture/analysis/clientguard/QA-only pack расположены в ignored scratch/qa/underwater-light; runtime через server_smoke --interactive, только smoke_skel. Computer-use @oai/sky использован для CurseForge/клиента/F2, systemvolume не менялся. Возврат Indigo timestamp восстановлен по точному исходному SHA, все235клиентских конфигов совпали со снимком; это не guessed property edit. [Полные команды, сохранность и результаты](modules/underwater-light.md).

TASK-0026 / TEST-0034,15декабря2026: новые инструменты/зависимости/heap/ОС не менялись. Existing Python3.14/JDK21 javap и zipfile читали локальные EAI/native JAR, exact world_guard/cats-deploy protection/server_smoke переиспользованы с новым runroot scratch/qa/enderman-natural. Команды: `python.exe -I -B scratch/qa/enderman-natural/setup.py backup|install|restore|audit`; `scripts/server_smoke.py --level smoke_skel --interactive --no-watchdog --log scratch/qa/enderman-natural/runtime01/server.log` (tty=true, безsuite). Локальные capture.py/analyze.py/final_audit.py сохраняют frozenNBT/log/SHA и scoped4P, не маскируют overall runnerfalse8QAparserERROR. Backup570→world_after584→exactrestore570/audit успешны. Подробности и неудачные подходы — [модуль](modules/enderman-natural.md), BUG-0023. Воспроизведение требует нового runroot/снимка; завершённые manifests не переиспользовать.

Computer-use skill26.1212.32238 полностью прочитан вместе с guidance/api/confirmations; @oai/sky через node_repl фактически запустил выбранный CF-профиль, подключил localhost и сохранил3nativeF2, затем штатно закрыл клиент. МинимизированныйCF восстановлен через activate/get_window; новых helper/install не было. CIM в sandbox отказал, разрешённая Windows-инвентаризация успешна. Sandbox jcmd attach отказал; nativeuser.dir в этом прогоне не заявляется. [Клиентские ограничения](modules/enderman-natural.md). Финальный Java/runner/port/pending0 подтверждён разрешённым audit.

TASK-0025 / TEST-0033, итог 15 декабря: матрица содержит 141 PASS и 1 INCONCLUSIVE. После исчезновения управляемого runtime07 пользователь запустил runtime08 через run.bat с GUI; две последние сцены поставлены штатными `schedule function test0033:c/start_0 600t` и `start_2 1200t` до ручного удержания щита. Штатный GUI stop и выход клиента наблюдались; код выхода JVM неизвестен, отчёта runner08 нет. Затем выполнены `recover_after_manual08.py`, `setup.py restore` и `final_cleanup_audit.py` из локального ignored `scratch/qa/combat-matrix`: мир570 восстановлен, world_after1033 сохранён, QA удалена, процессы/порт/pending отсутствуют. Все команды используют прежний Python3.14/JDK21; новых зависимостей, изменений heap/ОС нет. Не переиспользовать завершённые manifests и снимок для нового теста. [Результаты, команды и ограничения](modules/combat-matrix.md). Следующая запись описывает этап подготовки до ручного запуска08.

TASK-0025 / TEST-0033,15декабря2026: новые инструменты/зависимости не устанавливались. Python3.14/JDK21/server_smoke и изолированный smoke_skel прежние, heap8GiB/ОС неизменны. Игровое продолжение07 запускается `scripts/server_smoke.py --level smoke_skel --interactive --no-watchdog --log scratch/qa/combat-matrix/runtime07/server.log` (tty=true, безsuite). Локальные `capture.py`, `verify_shield_retry_resumed.py`, `compose_c_retry_log.py`, `analyze_states.py` связывают immutable05+prepared06+actual07 поSHA; это временные QAизмерители, не Releaseзависимости. Computer-use skill26.1212.32238 прочитан полностьюсguidance/api/confirmations, @oai/sky черезnode_repl: list_windows/get_window_state работает, activationCF дважды failed to activate captured window; UIввод прекращён, ручнойзапускклиента запрошен. [Точное состояние и команды](HANDOFF.md), [матрица и ограничения](modules/combat-matrix.md).

TASK-0024 / TEST-0032,4декабря2026: постоянный Development rollout66db выполнен без установки инструментов/изменения версий, heap или ОС. Точный7fileallowlist/backups/guards/5rehearsal/адресныйsmoke/историческиеFAIL/очистка — [отчёт](modules/cats-and-creepers.md#постоянное-development-развёртывание-task-0024--test-0032). Runtime04 normalstop success=true/errors=[]/exit0; world570 восстановлен к ПОСЛЕустановочному снимку,7постоянныхфайлов сохранены. Ниже ce13rollback описывает историю TEST-0031.

Команды этого этапа: существующий Python3.14.6 `C:/Users/wleow/AppData/Local/Programs/Python/Python314/python.exe -I -B scratch/qa/cats-deploy/deploy.py prepare|stage|audit|rollback`; новый снимок `world.py backup|restore` оборачивает прежний exact world_guard; `scripts/server_smoke.py --interactive --log scratch/qa/cats-deploy/runtime04/server.log` с tty=true (без tty stdin закрывается после READY). `install_probe.py` пишет3временные функции только в резервированный testkit, после exactrestore ихнет. `analyze.py`/`final_audit.py`/receipt — локальные одноразовые доказательства. Sandbox CIM недоступен; эти команды исполнялись в разрешённом Windows-контексте. Воспроизводимая проверка/повторная установка требует нового runroot/снимка; завершённый manifest не переиспользовать. `deploy.py rollback` только с остановленными Java/server и допустимыми targetSHA; сначала учитывать фазу worldguard. Release комплект не формировался.

TEST-0031 H03 закрыт4декабря2026: normalstop success=true/errors=[]/exit0/forced=false; исходный мир570/570SHA восстановлен, затем после закрытия Minecraft возвращены исходные JAR/core. Config176/properties/mainmetadata сохранены; Java/ownserver/порт/pending0. Временная QA-only задержка20t для BUG-0020 удалена восстановлением; кандидат66db не установлен постоянно. Новых зависимостей/глобальных настроек нет. [Итог и границы доказательств](modules/cats-and-creepers.md#закрытие-test-0031-4-декабря-2026). Следующие записи о H01/H02 описывают историю.

TEST-0031 client-H02 завершён остановкойComputerUse: runtime01 normalstop success=true/exit0/forcedfalse; exactrestore570 затем JAR/core rollback, config176/properties/mainmetadata/историческийbackup сохранены, Java/ownserver/port/pending0. Кандидат/source66db прежние, постоянного rollout нет. CLI в этом сеансе использовал явно установленный `C:/Users/wleow/AppData/Local/Programs/Python/Python314/python.exe` и `C:/Windows/System32/WindowsPowerShell/v1.0/powershell.exe`: имя python/настроенный default shell в sandbox не разрешались; никаких установок/PATH/global settings не меняли. Локальный API ComputerUse не содержит настройки клавиши остановки; публичная документация общих Keyboard Shortcuts не доказывает перенос аварийногоEscape. Окно после сигнала остановки не использовалось, клиент штатно закрыт пользователем.

### OBS-0033

- Status: hypothesis
- Source: Прямое наблюдение пользователя TEST-0031: упавшие останки крипера двигаются «как будто дышит»; независимый static-анализ cats_cause_architect3декабря2026.
- Components: CatFear CreeperPieceRenderer; Entity Model Features; Fresh Animations/All Extensions
- Related: TEST-0031, TASK-0022, OBS-0016, COMP-0009
- Fact: Подтверждён static-путь наследования CEM-анимации останками: CatFear использует глобальный bakeLayer(CREEPER), EMF внедряет анимируемые ModelPart, Fresh содержит непрерывное дыхание при нулевой скорости. Runtime-привязка этого пути к наблюдавшемуся кадру пока гипотеза; собственная held-shake не объясняет длительное дыхание лежащих частей. Требование полностью неподвижных останков отдельно не вводилось.
- Evidence: CreeperPieceRenderer constructor/render; EMF MixinEntityModelLoader/EMFManager/EMFModelPartWithState; Fresh creeper_animations.jpm и активные configs. [Точные границы, SHA и минимальное предложение](modules/cats-and-creepers.md#дыхание-останков-obs-0033).

Финал TEST-0031,3декабря2026: runtime06/07 успешно исполнены с исходным8GiB после освобождения памяти, прежнийruntime05FAIL сохранён. Затем normalstop/Alt+F4 клиента; только проверенный orphanCrashAssistant1928 закрытогоgame46876 завершён отдельно. World restore570 выполнен перед JAR rollback, все3fixesJARsource/client/server вновьce13, config176/properties/mainmetadata сохранены, Java/порт/pendingнет. Свои3F2PNG иhs_err2112 перемещены вscratch; receipt37 сохраняетSHA. Sourcecandidate66db не установлен постоянно. [Канонический итог и ограничения](modules/cats-and-creepers.md#финальный-результат-test-0031-3-декабря-2026). Низлежащие сведения о нехватке памяти описывают неуспешную попытку, а не текущее состояние.

TEST-0031, 3 декабря 2026: штатный сервер использует неизменённые `-Xms8G -Xmx8G` и `AlwaysPreTouch`. Runtime05 остановился до загрузки мира: JVM1455/G1 не выделил8GiB при freevirtual~1,8GiB; настройки heap/pagefile/ОС не менялись. Диагностика existing JDK21: `jcmd.exe 46876 VM.flags` и `jcmd.exe 46876 GC.heap_info` фактически отработали read-only, клиентский heap total~1,55GiB/used~1,04GiB (initial256MiB/max~9,84GiB). GC.run/heap dump/установка инструментов не выполнялись. Обновлённый computer-use26.1123.101703/@oai/sky работает через node_repl (list_windows/get_window/get_window_state), в отличие от прежнего Transportclosed; профиль/версии Minecraft не менялись. Для recovery используется штатный `server_smoke.py --recover`; он пишет `.tldb-smoke-properties-before-recovery`, поэтому существующий исторический backup предварительно архивирован/возвращён, новый backup сохранён в scratch/qa/cats-regressions/recovery-20261203. [Текущее состояние и ограничения](modules/cats-and-creepers.md#состояние-3-декабря-2026).

TASK-0022,2декабря2026: первичное исследование трёх ошибок выполнено существующим JDK21 javap и zipfile Python, без сборки/игры/новых зависимостей. Неизменные входы поSHA — scratch/qa/cats-causes/coordinator/inputs.json; disassembly и note BUG-0019 — cats-causes/{coordinator,architect}. Native классы берутся из NeoForge21.1.259 server overlay, недостающие непатченные родители — из существующего Minecraft1.21.1 SRG JAR, как в classpath build_fixes. Source/JAR/runtime до пользовательского согласования не менять; [reviewed proposal и TEST-0031](modules/cats-and-creepers.md#диагностика-и-предложение-task-0022).

TEST-0030 завершён30ноября, аудит1декабря2026: [итог, локальные команды и точные ограничения](modules/cats-and-creepers.md#доказательства-и-завершённая-очистка). Использованы существующие Python/JDK21/server_smoke и временный серверный datapack только в smoke_skel; новых зависимостей/сборки/JAR/глобальных настроек нет. Одноразовые make_*/analyze.py/inspect_remaining.py/finalize_results.py/world_guard.py/final_audit.py расположены в ignored scratch/qa/cats-creepers-resume02 и не являются новым постоянным Dev Kit. Фактические команды восстановления/запусков сохранены в журнале модуля; повторять уже завершённый restore не нужно. Общий runner03 false из-за HardcoreRevival ERROR, штатное восстановление570файлов/свойств успешно. Неполные UI-наблюдения через fallback mcp__cua_repl не приравнены к audio/render приёмке; исходный sky/node_repl дважды вернул Transport closed.

### OBS-0032

- Status: confirmed
- Source: TEST-0030 Breach geometry3, native explosion traces, FortifiedTooltipMixin и текущий tldb:fortified.
- Components: укреплённые материалы; взрывы; Enhanced AI Breach
- Related: TEST-0030, COMP-0006
- Fact: Тег fortified в текущей реализации не является общей гарантией невзрываемости. Tooltip определяет защиту от шахтёров и Cave Dweller; прямой обработчик fortified для взрывов в собственных Java-классах не найден. В третьем контроле Breach radius3 из87обычных блоков стены разрушены8, из30polished_deepslate (#fortified подтверждён до подрыва) разрушены2. Первые2подрыва стену не повредили; не принимать их за доказательство защиты.
- Evidence: QA0030_FLUSH_GEOMETRY.nbt SHA4ef848bc…5164dcc1, geometry_stone87→79 и geometry_guard30→28 в breach_none_3_geometry, native start/detonate source1444 radius3/не отменён. Намерение сделать все fortified невзрываемыми ранее утверждёнными требованиями этого маршрута не подтверждено; это наблюдение, а не автоматически введённый инвариант или выполненное исправление. Полная сцена/ограничения — modules/cats-and-creepers.md.

TEST-0030 использует существующие JDK21/Python/server_smoke и одноразовые scripts/пакеты только в ignored scratch/qa/cats-creepers и cats-creepers-resume02; зависимостей не устанавливалось. `world_guard.py backup|restore|finish-transition` делает offline exact-hash backup и staged restore только smoke_skel, сохраняя world_after; исполнять при остановленном своём сервере, штатных properties и свободных locks/порте. `read_probe.py`/`analyze.py` читают локальный NBT, `wait_flush.py <unique-marker>` дожидается завершённого vanilla save. Временный qa0030_probe устанавливается только в этом Dev-мире и удаляется exact restore. Это одноразовая QA-оснастка, не новая инфраструктура/игровой мод и не Release. [Порядок, версии/хеши, границы и результаты](modules/cats-and-creepers.md).

TASK-0021: выполнено точечное approved Development-развёртывание одинакового проверенного JAR в mods_local/client/server без общего modsync. Одноразовый scratch/qa/dweller-deploy/deploy.py stage|rollback хранит backup/manifest, сверяет SHA/соседние файлы/properties и использует existing smoke lock/atomic_write; запуск только при остановленных Minecraft-клиенте/сервере. Инструменты/версии не устанавливались, глобальные настройки не менялись. [Порядок и исполнение](modules/dweller-pilot.md#подготовка-постоянной-development-сборки-task-0021), TEST-0029 отражает фактический допуск новой пары, не переобъявляет непроведённые natural/LAN/Release/recovery проверки.

TASK-0020 / TEST-0028: согласованное продолжение пилота. Reader расширен до12 локальных тестов для posture_gap/request (не дают PASS). Opt-in `/tldb dev dweller_pilot verify_posture` доступен только в подготовленной неактивной сессии smoke_skel:19 native проверок исходных размеров, реальных shapes, injected setter/stop/reset/no-path/SPOTTED, результат в data/tldb_dweller_pilot/posture-checks-<session>.json;19/19 реально прошли. Диагностический TraceMixin работает только для active fixture mob с Dev.on, отказ записи откладывает abort до ServerTickEvent.Post. Игровой DwellerPosture/PostureMixin не зависит от dev/testkit, использует прежний synced state. Сборка/временный server-only swap/runner прежние; scratch/qa/dweller-posture хранит baseline/fixed runtime и manifests, JDK21/зависимости/клиент/mods_local не обновлялись. Текущие результаты/cleanup — [исполнение](modules/dweller-pilot.md#исполнение-test-0028); полная игра/LAN/Release этим не подтверждаются.

TASK-0009 / TEST-0027: dev-команда `/tldb dev dweller_pilot`, локальный reader `python -I -B scripts/dweller_pilot_report.py <jsonl>` и его отдельные 10 тестов `python -I -B scripts/test_dweller_pilot_report.py` (TEMP/TMP в существующий scratch/qa/dweller-pilot/temp). Зависимости/JDK/глобальные настройки не менялись. Сборка только через существующий build_fixes.py с --output в scratch; защищённый запуск существующего smoke_skel через server_smoke --interactive. Временный server-only кандидат не равен обновлению mods_local/клиента/Release; точные swap/rollback, команды и ограничения — [паспорт пилота](modules/dweller-pilot.md). Эти 10 тестов запускаются отдельно, прежний общий набор остаётся 69; новый bootstrap не выполняется.

Актуальный вход 2026-11-29: TASK-0019 завершена, TEST-0026 pass: свежие 11 wheels с официального PyPI установлены с SHA256 в независимую .venv отдельного Git checkout; 49/49 и 69/69, ноль skips/errors/failures. Основная .venv и защищённые входы сохранены. [Команды](WORKFLOW.md), [версии, хеши, доказательства и границы](QA_READINESS.md#исполнение-test-0026). Это QA bootstrap на текущей машине, не установка всей игры на новом компьютере.

Прямые syntax/docs проверки не требуют pip-пакетов; базовые 49 тестов требуют Windows/Git/pre-commit, полный 69 дополнительно требует оригиналов Soundattract/Spark и JDK21. Minecraft/deploy не запускались. Основную .venv не переустанавливать ради таких проверок. MSYS-зависимые прогоны требуют разрешённого обычного Windows-контекста; sandbox-отказы сохранены в отчёте. Испытанные версии Python/pip/pre-commit не изменились, новые постоянные инструменты не устанавливались.

Исторический контекст TASK-0008, 2026-11-29: запрос был ограничен документацией, установок и запуска Minecraft в нём не было. Датированные материалы ниже сохраняются; актуальные уточнения имеют приоритет. Серия Spark завершилась, BUG-0005 устранена, клиентский мир/новый Release ещё не проверены. Рабочие пути и артефакты — [authoring-and-release](modules/authoring-and-release.md), ограничения истории — [CONTEXT_AUDIT](CONTEXT_AUDIT.md).

Дата проверки: 2026-11-28. Задача: [TASK-0001](PROGRESS.md#task-0001).
План внедрения: [QA_PLAN.md](QA_PLAN.md). Продолжение: [HANDOFF.md](HANDOFF.md).

Первоначальный аудит сохранён ниже с исторической привязкой. После утверждения пользователем выполнен этап TASK-0002/TASK-0003: актуальное состояние локальных QA-инструментов описано в конце документа. Игровые механики, зависимости игры и настройки клиента/сервера не менялись.

## Расположение проекта

### OBS-0001

- Status: confirmed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: окружение проекта
- Related: DEC-0001, OBS-0006
- Fact: При первоначальном указании TheLongDarkBelow_TLDB_project содержала только AGENTS; рабочая база выбрана отдельно.
- Evidence: Файлы, команды версий, Git, логи и сравнения первоначального аудита; временная привязка сохранена.

#### Исторические материалы до внедрения

- Статус: подтверждено.
- Факт: первоначально указанная папка `D:\Modding\Codex Workspace\TheLongDarkBelow_TLDB_project` содержала только AGENTS.md; Git, исходников и docs в ней не было.
- Решение о рабочем корне: [DEC-0001](DECISIONS.md#dec-0001).

| Назначение | Подтверждённый путь |
| --- | --- |
| Единственный рабочий репозиторий | `D:\Modding\Codex Workspace\The Long Dark Below` |
| Рабочий сервер | `D:\Modding\Codex Workspace\Server\NeoForge\The Long Dark Below` |
| Клиент CurseForge | `D:\Games\curseforge\Instances\The Long Dark Below` |
| Существующий мир серверных проверок | `D:\Modding\Codex Workspace\Server\NeoForge\The Long Dark Below\smoke_skel` |
| Выпуск, не изменять при аудите | `D:\Modding\Codex Workspace\Realease` |
| Защищённая прежняя папка, не изменять | `D:\Modding\Claude Workspace\The Long Dark Below` |

Новые копии сборки/миров не создавались. При первоначальном аудите AGENTS.md перенесён в рабочий корень копированием без изменения содержимого; SHA256 исходника и копии на тот момент: `B258C22EA11C0902618565B12AC5CD143406B49F937D5EC8D14F401054823052`. Исходный файл сохранён. При дальнейшей работе применяется AGENTS.md рабочего репозитория. Последующее дополнение пользователем проверено отдельно в [OBS-0006](#obs-0006).

Git перед изменением документации: ветка `main`, HEAD `ccb97ba`, рабочее дерево чистое. Последние этапы: `cce29f0` инструменты, `8dbc3d3` исключения, `c2ae3fe` сборка, `ccb97ba` документация. `origin` указывает на `https://github.com/Pewdoloco/TLDB_Minecraft.git`. В этом аудите fetch, push и коммиты не выполнялись; состояние удалённой ветки не проверено.

## Инструменты

### OBS-0002

- Status: confirmed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: окружение проекта
- Related: none
- Fact: В первоначальном аудите установлены версии Git/Python/Java и отсутствие pre-commit в базовом Python.
- Evidence: Файлы, команды версий, Git, логи и сравнения первоначального аудита; временная привязка сохранена.

#### Исторические материалы до внедрения

- Статус: подтверждено.
- Основание: поиск исполняемых файлов и запуск команд версий; проверка модулей Python через importlib.

| Инструмент | Обнаружено | Применение и ограничения |
| --- | --- | --- |
| Git | 2.55.0.windows.2, `D:\Program Files\Git\cmd\git.exe` | Локальный репозиторий и hook уже используются |
| Python | 3.14.6, `C:\Users\wleow\AppData\Local\Programs\Python\Python314\python.exe` | Существующие скрипты требуют 3.11+; pip есть; pre_commit и pytest в проверенном интерпретаторе отсутствуют |
| Java/Javac в PATH | Temurin 17.0.19 | Не подходит как замена Java 21 для этой сборки |
| JDK проекта | Oracle 21.0.12, `C:\Program Files\Java\jdk-21.0.12\bin` | java/javac проверены; jcmd/jfr доступны; `jfr --version` = 21.0.12 |
| PowerShell | 7.6.9 в текущей сессии | Hook использует Windows `powershell.exe`, а не обязательно эту версию |
| ripgrep | 15.2.0 | Поиск файлов/кода |
| Gradle | Не найден в PATH; wrapper/build.gradle/settings.gradle не найдены в изученном проекте | Проект уже собирается без него |
| JUnit | Конфигурации/тесты в исходниках и JAR в серверных libraries не обнаружены | Это не поиск по всему компьютеру |
| pre-commit framework | Не найден в PATH и проверенном Python | Не путать с уже существующим Git hook с таким именем |
| GitHub CLI | Не найден в PATH | Для локальных проверок не требуется |

Ничего не устанавливалось глобально или локально. PATH/JAVA_HOME не изменялись. `python3` в PATH указывает на WindowsApps; его работоспособность не проверялась. Отсутствие команды в PATH не доказывает отсутствия инструмента на всех дисках.

## Состав и существующие механизмы

### OBS-0003

- Status: confirmed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: окружение проекта
- Related: none
- Fact: Обнаружены существующие скрипты синтаксического, серверного, визуального контроля и диагностики.
- Evidence: Файлы, команды версий, Git, логи и сравнения первоначального аудита; временная привязка сохранена.

#### Исторические материалы до внедрения

- Статус: подтверждено чтением файлов; фактические запуски отдельно ниже.
- Источники: [modpack.json](../modpack.json), [WORKFLOW.md](WORKFLOW.md), [CURRENT.md](CURRENT.md), scripts и исходники Java.

Minecraft 1.21.1, NeoForge 21.1.259, `dev: true`. Собственные проекты: fixes (163 Java-файла, tldb_fixes 1.43.17) и telepoint (3 Java-файла, 1.0.0).

| Механизм | Что уже делает | Существенные особенности |
| --- | --- | --- |
| `scripts/check_project.py` + `.ps1`, `Check Project.cmd` | JSON/MCMeta/TOML/Python; отдельный режим индекса Git | Ручной режим видит все учитываемые Git рабочие файлы, hook — подготовленные версии; Markdown/ID/ссылки не проверяются. Для Tectonic разрешены комментарии только в его конфигурации |
| `scripts/test_check_project.py` | 4 unittest: различия индекса и рабочих файлов, Tectonic, запрет архивов | Временные маленькие Git-репозитории; индекс рабочего проекта не затрагивается |
| `.githooks/pre-commit` | Запускает `.ps1 -Staged` | Уже настроено `core.hooksPath=.githooks`; второй hook не нужен |
| `scripts/build_fixes.py` | javac 21, упаковка fixes/telepoint | Использует реальные libraries сервера, mods и клиентские библиотеки; без Gradle. По умолчанию пишет в mods_local и удаляет старые JAR своего modId в выходной папке; для проверки нужен `--output scratch/...` |
| `scripts/server_smoke.py` | Старт NeoForge, команды, ожидание маркеров, stop, лог/код возврата | `--level` временно меняет server.properties и копирует датапаки в выбранный мир. Это не read-only. При сбое запуска до блока finally восстановление не гарантировано; перед расширением нужен защитный preflight и более широкий finally |
| `DevelopmentChecks` и `*Checks.java` | Нативные dev-команды: bard/combat/attributes/diving/underwater_light/realm/fixture/enderman | Используют реальную логику игры, не JUnit. Ряд проверок требует включённого `file/tldb_testkit`; условия смотреть в каждом обработчике |
| `datapacks/dev/tldb_testkit` | Сцены, игровые проверки, очистка | Использовать существующую инфраструктуру. Некоторые сцены оставляют блоки; не запускать произвольно в основном сохранении |
| `scripts/visual_audit.py --models` | Эффективные модели, текстуры и атлас | Зависит от установленного клиента и пишет отчёт в scratch; статическая проверка не доказывает рендер |
| `FrameChecks`, `VisualChecks` | Время кадра/percentile/1% low, визуальные сцены и отчёты | Нужен запущенный клиент; это уже имеющаяся основа измерения плавности |
| `scripts/capture_client_hang.ps1` | Три JVM thread dump, логи и локальный отчёт при зависании | Не заменяет функциональные тесты; не запускался в этом аудите |
| `scripts/modsync.py`, `mods.lock.json` | Состав/точные версии/хеши, развёртывание | fetch/deploy меняют файлы; в этом аудите не запускались |
| `scripts/i18n_scan.py`, `i18n_merge.py`, `release.py` | Русификация и упаковка | Сохранять существующие инструменты; повторные реализации не нужны |

## Spark и возможность интеграции

### OBS-0004

- Status: confirmed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: окружение проекта
- Related: none
- Fact: Spark 1.10.124 уже установлен; нативные API GameTest есть, но production launch их отключает.
- Evidence: Файлы, команды версий, Git, логи и сравнения первоначального аудита; временная привязка сохранена.

#### Исторические материалы до внедрения

- Статус: подтверждено наличие и прежняя серверная загрузка; новый сеанс профилирования не запускался.
- Источники: JAR/его META-INF, bytecode API, текущие локальные логи и официальные ссылки ниже.

Одинаковый `spark-1.10.124-neoforge.jar` есть в source, server и CurseForge; SHA256 всех трёх: `647e8a81afbe414dba1df4ba15fd06c5d32d4cb544e68828405e8e074c2e16db`. META-INF объявляет NeoForge `[20,)`, BOTH. В серверном latest.log от 28 ноября есть запуск фонового профилировщика и сообщение: async-profiler не поддерживается на windows11/amd64, используется встроенный Java engine. Это сильнее одной декларации совместимости, но не является новым сравнением производительности.

В серверном `config/spark/config.json` установлено `backgroundProfiler: true`; значение не менялось. Поддержка `save-to-file`, `force-java-sampler`, `stop`, `cancel`, `timeout` подтверждена в установленном SamplerModule. Для локального чтения данных в этом JAR уже есть `SparkSamplerProtos$SamplerData.parseFrom(InputStream)`, metadata и список потоков. Полный цикл сохранение → чтение ещё не проверен.

Обычные stop/health/open и автоматическое завершение с timeout могут приводить к внешней отправке/просмотру. Проект запрещает отправку без разрешения: в предлагаемом сценарии только явный `stop --save-to-file`, без timeout/open/upload; при ошибке — cancel. Точная команда запуска свежей записи при активном background profiler должна быть проверена на установленной версии в dev-сеансе. Существующую конфигурацию ради аудита не отключать.

Уточнение после начала TASK-0005: короткий реальный цикл записи и офлайн-чтения уже прошёл; см. [протокол и свидетельства](modules/performance.md). Исходный запрет внешней отправки сохраняется. В конкретном 1.10.124 health show не поддерживается, а обычный health по байткоду выводит текст локально, сеть — только с --upload; в новой автоматизации health не вызывается. Регулярное выражение имени потока вместо кавычек подтверждено фактической непустой записью Server thread. Версия Spark/конфигурация/JDK не менялись, новые пакеты не устанавливались.

GameTest API присутствует в NeoForge JAR: `RegisterGameTestsEvent`, `GameTestHolder`, `GameTestHooks`. Дизассемблирование именно 21.1.259 показало: `isGametestEnabled` и `isGametestServer` возвращают false при `FMLLoader.isProduction()`. Поэтому включить стандартные GameTest на текущем production-запуске одним JVM-флагом нельзя. Нужна проверенная dev-конфигурация запуска; интеграция сейчас не выполнена.

JUnit можно запускать отдельным ConsoleLauncher без Gradle, но он не загружает NeoForge/mixin/реестры автоматически. Изученные PointStore и UnderwaterHandLight прямо зависят от Minecraft; полезный изолированный тест этих механик пока не обоснован. Перевод всей сборки на Gradle или переписывание проверок ради JUnit не предлагается.

## Документация и идентификаторы

### OBS-0005

- Status: confirmed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: окружение проекта
- Related: none
- Fact: До инициализации отсутствовали новые реестры и постоянные ID; исходная история сохранена.
- Evidence: Файлы, команды версий, Git, логи и сравнения первоначального аудита; временная привязка сохранена.

#### Исторические материалы до внедрения

- Статус: подтверждено поиском до добавления документов аудита.
- Факт: в рабочем репозитории были CURRENT, STATUS, WORKFLOW, GDD, GUIDE, MODLIST, AI_FEATURES, PLAYTEST_1.1; не было PROJECT, PROGRESS, INVARIANTS, HANDOFF, DECISIONS, BUGS, COMPATIBILITY, TESTING, ENVIRONMENT.
- Факт: определения/ссылки формата категорий AGENTS.md `PREFIX-NNNN` в изученных docs/scripts/исходниках не обнаружены. `validate_docs.py` и `.pre-commit-config.yaml` отсутствуют.

Это разрыв между новой конституцией и прежним форматом памяти. Нельзя объявить структурный контроль готовым, создав пустые реестры или исключив STATUS из проверки. План предлагает небольшую начальную миграцию действующих требований и релевантных регрессий с сохранением истории. Первые постоянные ID заведены в документах этого аудита; при последующем распределении карточек ID сохранять, определения не дублировать.

### OBS-0006

- Status: confirmed
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже.
- Components: окружение проекта
- Related: none

Исторические связи происхождения (не обязательные зависимости): TASK-0002, TASK-0003, TASK-0006.
- Fact: Ранее проверены пользовательские разделы 16/17 AGENTS; результат относится к редакции до раздела 18.
- Evidence: Файлы, команды версий, Git, логи и сравнения первоначального аудита; временная привязка сохранена.

#### Исторические материалы до внедрения

- Статус: подтверждено; повторная проверка 2026-11-28 по просьбе пользователя, [TASK-0006](PROGRESS.md#task-0006).
- Факт: пользователь пронумеровал раздел контекста как 15, добавил раздел 16 о целевой структуре и раздел 17 о первичной инициализации. При сравнении с первоначальной версией разделы 1–14 и содержательная часть раздела контекста сохранены.
- Проверка: при последней сверке AGENTS.md в рабочем корне и в TheLongDarkBelow_TLDB_project совпадают; SHA256 обоих `8ACA2519B44735F13F20D0882A79F0F65541F9EA4D99D18E6E190D8D99782211`. Агент конституцию не изменял и копии при повторной проверке не перезаписывал.
- Следствие раздела 16: целевое дерево не требует переносить исходники или дублировать существующие средства; расположение тестов определяется архитектурой. Текущие Python-тесты рядом со скриптами можно сохранить, не создавая параллельный tests только ради схемы.
- Следствие раздела 17: отсутствие PROJECT/PROGRESS/INVARIANTS и других обязательных документов — зафиксированная незавершённость первичной инициализации, а не препятствие для их создания. Строгий контроль полноты включается после наполнения и проверки реестров. Пустые заглушки и скрытые исключения не заменяют инициализацию.
- План актуализирован в TASK-0002/TASK-0003; установка инструментов и внедрение по-прежнему ожидают утверждения. Недостающие документы и исторические источники ещё предстоит последовательно проработать; повторная сверка конституции не закрывает эту работу.

## Проверки, выполненные в этом аудите

Результат: [TEST-0001](TESTING.md#test-0001).

Результат: [TEST-0002](TESTING.md#test-0002).

## Официальные источники проверки возможностей

- [pre-commit: конфигурация и ручной запуск](https://pre-commit.com/) — local hooks, always_run и pass_filenames позволяют задавать полный охват.
- [pre-commit 4.7.0 на PyPI](https://pypi.org/project/pre-commit/4.7.0/) — опубликован, требует Python 3.11+; локальная установка/совместимость с нашим запуском ещё не испытана.
- [Исходник установщика pre-commit 4.7.0](https://github.com/pre-commit/pre-commit/blob/v4.7.0/pre_commit/commands/install_uninstall.py) — install отказывается при установленном core.hooksPath. Сохраняем один существующий hook, планируем явный вызов runner, без pre-commit install.
- [JUnit 5.11.4 ConsoleLauncher](https://docs.junit.org/5.11.4/user-guide/#running-tests-console-launcher) — standalone без Gradle возможен; библиотека не устанавливалась и версия для проекта не зафиксирована.
- [NeoForge GameTest для 1.21.1](https://docs.neoforged.net/docs/1.21.1/misc/gametest/) — регистрация тестов и отдельный dev/gameTestServer run. Описанный gradlew runGameTestServer сейчас отсутствует в проекте.
- [Spark: команды](https://spark.lucko.me/docs/Command-Usage) — save-to-file, health show, cancel; [конфигурация](https://spark.lucko.me/docs/Configuration) — фоновая запись; [формат данных](https://spark.lucko.me/docs/misc/Raw-spark-data) — protobuf, не обычный JSON.

Чтение публичной документации не сопровождалось отправкой файлов проекта или локальных отчётов.

### OBS-0007

- Status: confirmed
- Source: Сообщение пользователя 2026-11-28 и текущий AGENTS.md.
- Components: документация; инфраструктура QA
- Related: DEC-0002, INV-0006

Исторические связи происхождения (не обязательные зависимости): DEC-0002, INV-0006, TASK-0002, TASK-0003.
- Fact: Обновлённые правила прочитаны; первый этап утверждён. Добавлены проверка изменения AGENTS перед самостоятельной задачей и раздел 18 Development/Release.
- Evidence: SHA256 прочитанного рабочего AGENTS.md: 2e808867222f90cb1d08d5e614a83a52ccb84e32511a6ea5592a7a3323e627a3. Старая папка содержит предыдущую редакцию, не синхронизировать её поверх рабочего корня.



## Development и Release — фактическое устройство

Общая кодовая база сохраняется. В modpack.json сейчас dev=true. modsync.py добавляет config_dev поверх config и datapacks/dev в существующий серверный мир. Dev.on проверяет выбранный file/tldb_testkit (кэш до 200 тиков); отключение dev-флага в исходном JSON само по себе не является уже применённым изменением активного мира.

release.py выбирает основные datapacks и vendor ZIP, исключает datapacks/dev, удаляет известные dev-паки из целевой папки. Config-файлы из config_dev заменяются соответствующими config или убираются. Это вывод чтения кода, не новый запуск Release. Скрипт принимает явный --output; пример процедуры после отдельной проверки состава: `python -I -B scripts/release.py all --output <согласованная папка релиза>`.

Dev-команды/часть диагностики пока физически остаются внутри общего tldb_fixes JAR с runtime-gating. Наличие Dev.on не доказывает изоляцию каждого обработчика и работоспособность Release без testkit. Такой аудит/прогон обоих профилей остаётся отдельной игровой работой TASK-0004; в этом этапе Java/JAR/упаковка не меняются. Новые Python QA-файлы и .venv не входят в существующие списки упаковки release.py.

## Локальные QA-инструменты после утверждения первого этапа

Рабочая `.venv` создана имеющимся Python 3.14.6. В ней установлены pre-commit 4.7.0 и 10 обязательных транзитивных пакетов, точные версии/хеши — в [requirements-dev.lock](../requirements-dev.lock). Артефакты получены с официального PyPI, затем установлены локально из wheels с --require-hashes. Базовый Python/глобальные пакеты/Java/PATH не менялись. `nodeenv` является зависимостью framework, но Node и сторонние hook-репозитории этим конфигом не устанавливаются.

Core.hooksPath остаётся .githooks. Git hook вызывает check_project.ps1 -Hook, тот — pre_commit из .venv; local hook вызывает -Staged без рекурсии. Вручную Check Project.cmd вызывает ту же PowerShell-обёртку без -Staged. Синтаксический checker сохранён; добавлен полный validate_docs.py. Команды и воспроизводимая локальная установка — [WORKFLOW](WORKFLOW.md).

Новые одноразовые ограничения окружения: первоначальный ensurepip в виртуальной temp Codex не завершился; повтор с процессными TEMP/TMP внутри scratch/qa-temp создал .venv. Первый доступ к PyPI из ограниченной среды не разрешил DNS; повтор разрешённой загрузки в обычном окружении успешен. Настоящий Git hook в ограниченной среде не стартовал из-за MSYS NtCreateDirectoryObject; те же два теста в обычном окружении прошли. Это ограничения исполнения, не изменения проверяемых правил. Фикстура удаления файла сначала не была закоммичена и git rm закономерно отказал; исправлена подготовка тестового репозитория, сценарий проверки сохранён.

Все новые проверки работают без Minecraft и не отправляют локальную документацию наружу. Полный индекс настоящего проекта будет проверен при подготовке файлов к коммиту; сейчас новые документы не индексировались. Индексная логика и сохранность неподготовленных правок проверяются на временных репозиториях, без изменения настоящего индекса. Новая сборка/Release и игровые прогоны не выполнялись.

Итоговая сверка этапа: все 33 ранее выделенных ID сохранены, текущий реестр содержит 42 записи. Полный прогон — 452 синтаксических файла, 22 Markdown-документа, 28 тестов (4 прежних, 22 валидатора, 2 настоящего hook), без ошибок/пропусков. После фиксации результатов повторён полный валидатор документации: ошибок нет. Содержимое прежних STATUS/GDD/GUIDE/PLAYTEST/MODLIST/AI_FEATURES/datapacks README сверено с HEAD и сохранено. Рабочий AGENTS не изменён агентом; базовый Python по-прежнему не содержит pre_commit, core.hooksPath остаётся .githooks. Настоящий индекс и прежние коммиты не менялись.

## Серверные регрессии после разрешения следующего этапа

TASK-0004/DEC-0003: server_smoke.py теперь по умолчанию использует существующий smoke_skel, отказывается от основного/нового мира, занятого порта, world-lock, рассинхронизированных основных датапаков/JAR и незавершённого recovery journal. Больше не копирует датапаки из world автоматически. Старое описание копирования в OBS-0003 относится к версии до этого этапа. Подробный порядок и ограничения: [серверные регрессии](modules/server-regressions.md).

Реальный прогон TEST-0014 дал шесть native PASS: bard, combat, attributes (87 случаев), diving (9 сравнений), underwater_light (57), realm (2880 trials, world-writes=0). Последний отчёт scratch/qa/20261128T130056.262596Z/server.json: JVM exit 0, forced_shutdown=false, properties_restored=true, primary_world_unchanged=true по метаданным. До/после server.properties SHA256 e446a27763818cc0219f2d35ce460ffa4d102a625eeab5401872cc0ba70a4c1c; основной level-name=world восстановлен, recovery journal отсутствует. Исходный и установленный tldb_fixes-1.43.17.jar совпали, SHA256 8b86d126abd621f4adb2173d61d9981949b10d940ead8abf5beceada050e332b.

Общий результат намеренно fail: старый ERROR из soundattract-6.3.8d.jar (BUG-0005), подтверждён также прежними логами. Ошибка и предупреждения сохранены, исключения/фильтр для зелёного результата не добавлялись. Никакой установки/обновления/удаления игровых модов, изменения Java-исходников или упаковки Release не выполнялось. Сервер штатно остановлен.

Первый реальный запуск обнаружил BUG-0006 в нашем контроле восстановления; первоначальный отчёт сохранён. Нормализация server.properties Minecraft исследована, добавлены fixtures и guarded recovery; проверенное восстановление выполнено до повторного запуска. Это не скрытая правка механик и не потеря пользовательских значений.

Завершающий локальный контроль нового этапа через pre-commit manual: Passed, exit 0; 453 синтаксических файла, 23 Markdown-документа/49 записей, все 49 тестов инструментов (4+22+2+21) OK без skips. TEST-0015 содержит свежий результат. Игровой health-результат TEST-0014 остаётся fail из-за BUG-0005; успех тестов инструмента его не отменяет.

## Исправление Attract to Sound — TASK-0007

Пользователь разрешил устранить BUG-0005. Минимальная правка DEC-0004: client-only список в одном soundattract.mixins.json, без изменения класса/настроек мода. [Подробности, воспроизводимость и откат](modules/soundattract-sidefix.md). Оригинал в mods и mods.lock не изменены; новый одноимённый mods_local override и sidefix-манифест используются существующим modsync/release. Release-папка не развёртывалась.

На остановленном сервере и в D:\Games\curseforge\Instances\The Long Dark Below заменён только soundattract-6.3.8d.jar. Исправленный SHA512 6facd039b715c38cd2e53a542412fe6144d821e0544834534ffa09f5f43e3a74e9378a8e5e05165bff32e4a05722fff5a704c0ce281268fe035960d71e4a71a9. Одинаковые runtime-артефакты и исходный кэш проверены. Серверный TEST-0014 от 2026-11-28 теперь полностью pass: scratch/qa/20261128T131419.597089Z/server.json, ERROR/FATAL=0, 6 native PASS, штатный stop и точное восстановление server.properties; метаданные основного мира не изменились. Ошибка не замаскирована фильтром.

Полный локальный контроль: 456 синтаксических файлов, 24 Markdown/53 записи, 55 тестов инструментов OK; TEST-0017. Внешние сервисы не получали код/логи, чтение официальной документации Mixin/NeoForge использовано для подтверждения разделения сторон.

Первоначальная неоднозначность одноимённых профилей CurseForge разрешена ответом пользователя: верхний The Long Dark Below с подписью 1.21.1. Рабочий клиент запущен; user.dir соответствует D:\Games\curseforge\Instances\The Long Dark Below. Существующая Java CurseForge — 21.0.13.1; системная Java/зависимости не обновлялись. Клиент дошёл до главного меню, все шесть target-классов загружены; исправленный JAR сохранён после запуска. TEST-0018 выполнен частично: мир, экипировка и звук в игровой сцене не перепроверялись. Подробные свидетельства и ограничения — в [модуле](modules/soundattract-sidefix.md). Minecraft Launcher не использовался, новые профили не создавались, пути/учётные записи лаунчера не менялись.


## Уточнения TASK-0016

Release без testkit принадлежит TASK-0013 по DEC-0007; исходный TASK-0004 частично выполнен. build_fixes.py использует жёсткий JDK-путь 21.0.12, а не читает Java-путь modpack.json; runtime runner читает конфигурацию. [Контракты и паспорт входов](modules/contracts-and-devkits.md), [свидетельства](EVIDENCE.md). Чистый bootstrap не выполнен, воспроизводимость на новой машине не объявляется проверенной.


## Подготовка Git checkpoint TASK-0018

Подготовка Git checkpoint TASK-0018 использовала только существующие Git/Python/pre-commit. Временные index/object store и исходные tree-export находятся в ignored scratch/checkpoint-preview-v2; команды/allowlist/воспроизводимый committed restore — [CHECKPOINT](CHECKPOINT.md), результат TEST-0024. Новых зависимостей/глобальных настроек нет; непосредственный .githooks bootstrap после clone не подменяется переносом исходной .venv. Preview-helper — одноразовая ignored диагностика, не новый обязательный инструмент проекта.

## Проектные Subagents TASK-0017

Созданы .codex/config.toml и шесть agents/*.toml; модели/права наследуются. Семь TOML прошли повторную независимую статическую проверку, хеши прежние. [Фактическая матрица и продолжение](SUBAGENTS_VERIFICATION.md). Исторический untrusted-блокер устранён отдельным разрешённым изменением с backup, подробности в отчёте.

Итог ролевого runtime: TEST-0023 pass, TASK-0017 done в разрешённом проверенном объёме после независимого review; ноль running детей. Это не проверка полной загрузки config.toml и не закрытие игровых Development/Release-критериев.


Текущий чат 01a22781-d715-7061-8ee6-e8011cead5ab: cwd TLDB; codex-cli 0.171.0-alpha.13.2, multi_agent_version=v2. Все шесть agent_type исполнены с fork_turns=none; в прямых rollout найдены общие/специфичные инструкции выбранных профилей. Родитель/дети используют gpt-6.1-sol/high без overrides. Четвёртый spawn при трёх running отклонён, вторая волна вытеснила completed, followup_task восстановил вытесненного Architect с прежним ID/context. close_agent не требуется; хранение исторических rollout не равно занятому слоту. Схема/команда локального фильтрования доказательств: `.venv/Scripts/python.exe scratch/probe_role_runtime.py`, ignored результат scratch/subagents-role-runtime-proof.json; helper читает только текущий parent и его детей, app-server не запускает. Инструкция координатора из .codex/config.toml отсутствует в зарегистрированных исходных system/developer-инструкциях родителя; её автоматическая загрузка и происхождение runtime limit остаются неизвестными. Пользователь отдельно разрешил продолжение проб без этого предварительного доказательства; координатор руководствуется AGENTS/SUBAGENTS непосредственно с диска. Версии/.codex/глобальные настройки/безопасность не менялись. Прежний config/read helper сохранён исторически, повторять его для имитации effective config текущего чата не требуется. Полные доказательства и итог приёмки — SUBAGENTS_VERIFICATION.md.
