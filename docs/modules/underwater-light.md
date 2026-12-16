# Подводный ручной свет — TASK-0028 / TEST-0035

План принят пользователем 15 декабря 2026; выполнение разрешено. Область: QA установленной Development66db, без изменения механик/баланса/версий/основного мира/Release. Требования: OBS-0014, COMP-0007, BUG-0002, INV-0001/0002/0003/0006/0008/0009. Исторический TEST-0006: native57PASS, клиентская часть открыта. Новые runtime/снимок нужны для текущей интеграционной проверки, старые успешные игровые матрицы и TEST-0023 не повторяются.

## Проверенные исходные факты

UnderwaterHandLight.submerged читает FluidTags.WATER в BlockPos позиции глаз. Серверный dynlight/level использует anchored eyes и тот же fluid predicate, waterlogged light остаётся водой. Синхронизируемый underwater_hand_lights содержит vanilla lantern/soul_lantern и Hardcore Torches lit_lantern/lit_soul_lantern. Сервер и клиентский Lamb-фильтр берут максимум двух разрешённых рук; Iris фильтрует каждую руку до объединения, включая applyOldHandLighting. На суше исходная логика сохраняется. Native57 проверяет свойства24состояний блоков,30пар dry/wet,2фиала и1waterlogged; не проверяет изображение и реальный цикл постановки света.

Текущий iris.properties: enableShaders=false, shaderPack=LowWater.zip; Lamb mode=fancy/self=true/water_sensitive_check=true. Это установленная конфигурация, не принятый новый графический профиль. Шейдерный запуск допустим как временная QA-проверка существующего файла, с возвратом настроек; невозможность компиляции или отсутствие файла фиксируются явно. Новые шейдеры не скачивать.

Существенное уточнение измерителя: dynlight/place устанавливает физический блок на3уровня ниже score (15→12,10→7, минимум1). Это существующая ступенчатая серверная подсветка, смягчённая более ярким клиентским светом; сравнивать blockstate с15/10 было бы ошибкой QA. Светлый кадр подтверждает совместный эффект native+client, не отдельно Lamb15.

**Доопытный статус (результат заменён итогом BUG-0024 ниже).** Независимый static review обнаружил транзитивный ATS-путь: установленный StealthDetectionEvents.getRealisticStealthDetectionRange дополнительно читает BlockItem emission обеих рук без submerged/allowed. Это потенциальное противоречие для подводного факела/светокамня, runtime-влияние пока неизвестно. Проверять существующим tldb.dbg_stealth/MithrilSet.debug: он вызывает реальный ATS range API и показывает число в actionbar; controlled API результат отдельно от естественного захвата цели. Нового игрового наблюдателя/JAR не требуется.

## Матрица и критерии

| Группа | Сценарии | Ожидание/доказательство |
| --- | --- | --- |
| N native | underwater_light_verify | 57cases/0fail; отдельный результат |
| S live server | Пустые руки, torch/soul_torch/redstone/Hardcore lit+smoldering, glowstone, phial, четыре горящих и потухшие фонари | Dry/wet, каждая рука и смешанные пары; score и фактический waterlogged light/marker после стабилизации |
| B граница | Глаза сухие/в воде при мокрых ногах; переход туда/обратно; waterlogged light | Согласованный fluid predicate, стабильность не менее100тиков, удаление прежнего света |
| V клиент | Темнота/факел/фиал/обычный фонарь/душевный/смешанные пары | Парные наблюдения и F2 без шейдера, затем текущий установленный шейдер; визуальная оценка не заменяется серверным score |
| A обнаружение | Тёмный контроль и обычный/душевный фонарь, запрещённый факел; свежий моб/тихий неподвижный игрок/одинаковая геометрия | Реальный playerLight и цели/ATS состояние; конфаундеры слуха/LOS/памяти отделены, отсутствие достаточного наблюдателя даёт I |

Конечные строки/числа результатов фиксируются перед исполнением в pack-proof/матрице. Без доказательства текущей отрисовки или корректных условий AI PASS не присваивается. Клиентские точные уровни15/10 из картинки не выводятся.

Stable pack:93файла,75серверных строк (15предметов×dry/wet×main/off=60,8смешанных,7границ). Обычные строки60тиков, mixed/boundary100; кадр каждые5тиков. Перед каждой строкой обе рукиair и3тика штатной уборки dynlight до замены воды/предметов. Slot0 — предусловие, отсутствие посторонних сущностей/loadedcorner перед init — guard. Вода в закрытом стеклянном бассейне, камера x1180..1220/z1198..1222/y235..246. Временный forceload12чанков с записью priorforced; end снимает только добавленные, exactrestore возвращает мир полностью.

Отклонённые draft01/02 сохранены локально: reviewer выявил stale-marker после заполнения air при одинаковом score и отсутствие loaded guard; до runtime исправлены. Дополнительно замкнут бассейн, чтобы растёкшаяся вода не возвращалась в сухую сцену. Ошибки оснастки не выдаются за игровые дефекты. Preflight sandbox не смог открыть внешний world/session.lock; повтор в разрешённом Windows-контексте успешен, Java0/runner0/freephysical18.99GiB. Client_guard backup8файлов выполнен до первого запуска, входы48SHA сохранены.

## Сохранность и жизненный цикл

Новый runroot scratch/qa/underwater-light; setup.py адаптирует существующий проверенный enderman-natural wrapper с новыми ID/путями, используя cats-regressions/world_guard.py и cats-deploy/deploy.py. Снимок только существующего smoke_skel; preserve7permanent/mainSHA+metadata/serverconfig/properties/historybackup. Клиентские iris/Lamb/options и shaderoptions сохраняются отдельно перед запуском; временные QA-настройки возвращаются только при доказанном отсутствии чужой правки, исходные bytes архивируются.

Координатор — единственный writer/runtime owner. Независимый Reviewer получает стабильные QA-файлы/матрицу и финальные raw/cleanup, без прав записи/runtime/UI/commit. Runtime запускать после preflight/снимка/допуска, затем штатно остановить, сохранить world_after и выполнить exact restore; завершённые manifests повторно не использовать. Новые зависимости/сборка не нужны.

## Фактическое исполнение — промежуточное состояние

Runtime01 стартовал19:19, clean parser, native57PASS19:19:41. Клиент CurseForge вошёл Atass/UUID8f6d6e26-52a3-4de7-8f6e-1bb8e6d869de, slot0 выбран UI и подтверждён сервером. Первый init штатно отказал до playerSnapshot/build: в старом объёме два исторических iron_door item, UUID/NBT в логе19:21:28; их не удаляли/не перемещали. PRE_CAMERA.nbt/log frozen. Сняты12временных старых tickets, query подтвердил исходные5 [0,0],[84,74],[85,74],[84,75],[85,75]; старыеchunks сохраненыoldChunks.

После независимого допуска камера перенесена поXна256: x1436..1476, player1466.5/237/1210.5, chunks89..92×74..76. Это заменяет приведённые выше координаты первоначального плана; generator.SHIFT=256, raworiginal-camera/uninstalled128 сохранены. Guarded revise_camera.py меняет только8QAфайлов/75строк из allowlist93, сохраняет journal/propertiessemantics/protectedbeforeafter и proof. Reload чистый; all12loaded/init подтверждены19:24:58. Матрица75 стартовала19:25:10, кадры5t; PROGRESS1/2 сохранены только как промежуточные данные, missingrows не означают итоговые I.

Три предварительных несовпадения в PROGRESS2: drymain Hardcore lit_torch/lit_soul_torch/smoldering ужеunlit_torch вtick5, wetpredicate0/score0; offdry проходит. Причина ещё не установлена, cachedwater при equip одновременно с удалением воды — гипотеза. После серии нужны только3адресных контрольных опыта после drysettle, исторический provisionalFAIL анализ не удалять. Не объявлять дефектом подводного фильтра до проверки фактически удерживаемого предмета.

ClientF3 в процессе показал9sky/0block при запрещённом подводном redstone. Singlepointroof/all4walls/floorobsidian подтверждены, но полного отсутствия фонового skylight пока нет. Перед visual/ATS нужна отдельная стабилизация тёмного контроля; текущие кадры не доказывают подводную светимость.

## Принятые результаты до завершения naturalAI/очистки

Native57 PASS в текущем runtime. Основная live-серия75:72PASS и3INCONCLUSIVE по предусловию горящего drymainHT предмета; первоначальный автоматический отчёт72P/3FAIL сохранён в SERVER_FINAL.analysis.json и не переписан. RETRIES.nbt содержит dryempty12кадров и три адресных повторных12кадров: реальные lit_torch/lit_soul_torch/smoldering,score14/10/8,physical11/7/5,marker1,selected0/неизменнаяпозиция. Reviewer независимо принял3PASS. HT PlayerTickEvent.Pre читает cached Player.isUnderWater; одновременная смена воды/экипировка допускает старый флаг, но точная причинная трасса первого тика не измерена. WetHT с ужеunlit доказывает отсутствие света после гашения, не отдельно фильтр всё ещё горящего stack.

После midnight/fixedweather получены стабильные парные тёмные контроли; CombatAudit для QA-dummy подтвердил playerLight0/0. Визуально проверены12сцен без шейдера и13с текущим LowWater,25F2 сSHA/исходнымиименами: запрещённые предметы выглядят как empty, горящие фонари дают свет, soul слабееordinary, mixedперестановка сохраняет soul-light, сухой факел светит. Это scopedPASS совместного native/client эффекта, не отдельное численное измерение Lamb15/10. LowWater реально включён19:34:55/pipeline/enableShaders=true и затем выключен; WARNlegacydeferred/novertex и FadingDepthspatchmissing сохранены, патч не применялся. Другие shaders/oldHandLight/LAN/performance не проверены. Источник наблюдений — scratch/qa/underwater-light/client-observations.json и screenshots; VISUAL_BASE/VISUAL_SHADER frozen, последний включает104server-строки:101PASS/3I по score/fluid/physical/position, это не104независимых визуальных приёмки.

BUG-0024: ATS range API под водой показывает31.5блока для stone/phial,41.7дляtorch в любой руке и42.5дляglowstone приscore0/одинаковой тёмной картине; occupied-hand penalty отделён empty28.6. Sourcebytecode читает native BlockItem emission без подводного фильтра. V-кадры показываютdistance20 к исходному QA-dummy; позже на крыше появились2неQAскелета, и ранние W-range нельзя приписывать dummy. Только QA-dummy перемещён в5блоков; matchedWstone/torch повторили31.5/41.7 приdistance5, подтвердив результат независимо от скелетов. Посторонних мобов не удаляли/не меняли. Это подтверждённая ошибка согласованности расчётной дальности; naturaltarget acquisition оценивается отдельно. Игровое исправление не входит в QA.

**Историческая подготовка naturalAI; выполнение и очистка описаны ниже.** Для naturalAI независимо допущены4добавочныеQAфункции (97SHA, базовые93неизменны): коридор1430..1437 внутриloadedchunk89, открытыwestwall/glass, источник воды у глаз сохраняется, возможное растекание учитывается. На каждую из5строк создаётся свежий silentZombie1432.5/237/1210.5 (distance34,faceeast), без прямого setTarget/сменыrange/ИИ; initialNBT/UUID/атрибуты и fullmobNBT каждые20тиков, playerкаждые5,400тиковокно. Следующая строка только после AI_CAPTURE_FINISHED (~421тик), не одного#active0. CombatAudit видит цели в24блоках: отсутствие лога при34не доказывает отсутствие цели; движение может привести моба в радиус. Неподвижный API-контроль и естественный подход не подменяют друг друга. Передend очистить ai_tick; финальная очистка ещё впереди.

## Итог naturalAI и границы вывода

Пять разных UUID, по 400 тиков/80 кадров игрока и 21 полному кадру моба; NoAI=false во всех кадрах. Игрок оставался 1466.5/237/1210.5, обе руки/score/fluid/physical подтверждены. Фактические характеристики не нормализовались. Таблица описывает только окно конкретной сцены, без переноса более поздних событий назад.

| Сцена | Итоговый follow_range | Смещение моба за окно | Наблюдение |
| --- | --- | --- | --- |
| A_stone | 33 | 24.48 блока | В окне наблюдались player-target и ZombieAttackGoal после входа в область watcher24 |
| A_torch | 44 | 28.62 блока | В окне наблюдались player-target и ZombieAttackGoal при playerLight0/0 |
| A_phial | 44 | 8.23 блока | INCONCLUSIVE захвата: моб оставался за пределами watcher24; отсутствие лога не доказывает отсутствие цели |
| A_lantern | 37 | 0.99 блока | INCONCLUSIVE захвата: положительный контроль в этом окне не получен; последующее преследование за пределами окна не засчитывается |
| A_empty | 46 | 15.02 блока | В окне наблюдались player-target и ZombieAttackGoal при playerLight0/0 |

Это три scoped наблюдения работающего преследования и два I. **Причинный порог естественного обнаружения не изолирован во всех пяти строках**: разные fresh-mob follow_range/IM/EAI, движение/поворот и возможный слух не контролировались до уровня matched API. Поэтому разница в естественном захвате именно из-за скрытого подводного света не заявляется. A_phial получил modifier tldb:miner_health +8 и HP60→68 в окне, leader=false; эта фактическая композиция сохранена, не объявлена ошибкой лечения и не нормализована. Старый убитый NoAI dummy6244/HP0 в первом окне исключён из анализа свежего AI-моба. Логи и позиции сопоставляются с full NBT, не только именем Zombie.

FINAL.nbt содержит 109 строк наблюдения score/fluid/physical/положения:106PASS/3I по предусловию HT. Это включает 75 основных +4 drysettle/retry +25 визуальных сопровождений +5 AI-сопровождений; не является109независимыми визуальными/поведенческими PASS. Отдельная проверка согласованности с ATS — **FAIL BUG-0024** по bytecode и matched range API, независимо от bounded naturalAI ограничений. FINAL и END заморожены после общего финального end/save, оба ended=1; они не обозначают разные состояния до/после end.

## Завершённая остановка и восстановление

Runtime01 остановлен штатным stop19:47:44, exit0/forcedfalse, runner success=true/errors=[]/properties_restored=true/primary_world_unchanged=true. Это успешный lifecycle, не игровой PASS. Клиент штатно закрыт через главное меню; Java0/runner0, port25565 свободен, recovery/staged/QA-pack отсутствуют. Исходные пять forceload tickets подтверждены query до stop. ai_tick явно очищен, пять AI_CAPTURE_FINISHED сохранены.

Exact restore вернул все570файлов smoke_skel; world_after668 оставлен локально. Сверены7постоянных файлов66db,6779main SHA+metadata,177серверных конфигов/properties/historybackup,235клиентских конфигов,8выбранных settings/shaderoptions и48исходных inputSHA. Инвентарь игрока восстановлен offline exact restore; end восстанавливал место/режим/время/погоду и убирал QA-эффекты/теги, но не заявлял возврат инвентаря в живом runtime.

Неудачный подход client_guard: backup8не включал Indigo properties, который Java переписала при старте. После возврата8 единственное расхождение дерева config было fabric/indigo-renderer.properties. Все свойства совпали, изменился только timestamp-комментарий. recover_indigo.py перебрал только дату15Dec2026/комментарий и получил **точный исходный SHA**, соответствующий18:36:15; исходные bytes восстановлены только после SHA/currentbyte guards и Java0. Afterbytes/record сохранены. Конечный аудит подтвердил всё дерево235поSHA, а не только семантическое равенство; исходные настройки не угадывались. При следующем QA лучше архивировать весь client config до старта, вместо восстановления пропущенного timestamp по SHA.

final-cleanup-audit.json и receipt.json сохранены в scratch/qa/underwater-light. Финальная независимая проверка принята без блокеров:118SHA, мир/защищённые файлы/235клиентских конфигов/109строк/5AIокон и ключевые F2 проверены. TASK-0028 done как QA-задача; TEST-0035 fail/BUG-0024 investigating. Reviewer не повторял полныйCIM всехrunnerPID и опирался на сохранённый аудит координатора; свой Get-ProcessJava/javaw/python и закрытый порт подтвердил. Владение и назначения закрыты. Игровые исходники/JAR/версии/баланс/основной мир/Release/AGENTS/Git index не менялись; commit/push не выполнялись. Следующий шаг — отдельный план исправления BUG-0024; прежние завершённые snapshots/runtime/матрицы повторно не использовать.

Команды этого исполнения: `python -I -B scratch/qa/underwater-light/setup.py backup|install|restore|audit`, `python -I -B scripts/server_smoke.py --interactive --timeout 180 --shutdown-timeout 90 --log scratch/qa/underwater-light/runtime01/server.log` (tty=true, штатный watchdog), `capture.py LABEL TEST0035_MARKER`, `compose.py FINAL`, `client_guard.py backup|restore`, `final_audit.py`. Это одноразовые QA-обёртки существующих guards, не установленный новый Dev Kit; повтор требует нового runroot/снимка и проверки актуальных входов. Server Java Oracle21.0.12; клиент F3 показал21.0.13.1 из CurseForge runtime, установки/смены JVM инструментами QA не выполнялись.

Финальные статические проверки: working CheckProject468/errors0, DOCS52/records154/errors0, git diff --check чистый. Штатный `check_project.ps1 -Hook`/pre-commit Passed на неизменённом индексе; это не проверка новых unstaged документов вместо working DOCS. Полные69/bootstrap/TEST-0023 не повторялись. Git main/HEAD9ec88f3 и пустой index сохранены; итоговый diff только10документальных путей, ignoredraw/worlds/backups не staged и не включены в Git.
