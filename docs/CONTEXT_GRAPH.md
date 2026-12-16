# Выборочная загрузка контекста

Сначала AGENTS и четыре оперативных документа. Затем выбрать строку таблицы, читать карточки по ID, а не целиком все файлы, выполнить конечное замыкание Related с множеством visited, найти названные классы/методы/конфиги и проверить новые влияния. Обнаруженная зависимость расширяет маршрут и фиксируется здесь. Достаточность ниже проверена для указанной области, не для любого будущего изменения.

## Семантическое назначение ссылок

| Назначение | Где хранится | Правило загрузки |
| --- | --- | --- |
| Обязательные требования | INV в Related и маршруте | Читать Statement/Source; INV — конечная вершина, потребителей обратно не разворачивать |
| Функциональные зависимости | OBS/COMP/BUG в Related | Обход с visited до замыкания; проверять транзитивное влияние в коде |
| Затрагиваемые компоненты | Components и паспорт исходников | Искать обе стороны, классы/теги/параметры, а не идти по истории миграции |
| Тесты | TEST в Related | Читать процедуру/ограничения; результаты других этапов не переносить |
| Историческое происхождение | Source, исторические абзацы, HISTORY_* | Читать при споре/смене решения, не включать транзитивно во все задачи |
| Дополнительные сведения | обычные ссылки и исторические связи | Расширять по вопросу; не обходить автоматически |

Новых полей схемы не введено. Related содержит необходимые связи контекста; источник не теряется при удалении исторического ребра из Related. Валидатор проверяет существование ID/полей/ссылок, но не семантическую полноту этого графа. Изменение формата для машинной типизации требует отдельного разрешения и тестов валидатора; сейчас не выполняется.

## Маршруты

| Задача | Старт | Обязательные требования | Код и контракты | Границы |
| --- | --- | --- | --- | --- |
| Git/GitHub checkpoint подводного света | TASK-0031, TEST-0038, TASK-0028, TASK-0029, TASK-0030 | INV-0002, INV-0006 | CHECKPOINT.md (TASK31); WORKFLOW; Git/hooks/allowlist18; C/proof176, TEST35/36/37/OBS38 | C164b1b34 exact18 committed/pushed/lsremoteequal, restore974/18filters/working/nativehooksPASS, C2sixdocsubsetвapproved18 актуализируетпамять; финальныйC1/C2sixgatePASS, ownC2SHA/finalremote изGit/локальногоreceipt; currentC3/source176/protected974 прежние, rawQA/миры локальны |
| Постоянная Development-установка ATS fix | TASK-0030, TEST-0037, TASK-0029, TEST-0036, BUG-0024 | INV-0001, INV-0002, INV-0003, INV-0006, INV-0008, INV-0009 | modules/underwater-ats-fix.md (план TASK-0030); candidate-C/proof176; existing deploy/world_guard/server_smoke; DEC-0013/0004, COMP-0006/0007 | 3JAR C постоянно установлены/3raw66dbbackups, guard03/rehearsal26, TEST37scoped22PASS/Devfalse489, exactQA570/after571/client241/main6781/process0; финальноеreviewPASS/назначениязакрыты, OBS-0038, Release/commit/push отдельно |
| План исправления ATS под водой | TASK-0029, DEC-0013, TEST-0036, BUG-0024 | INV-0002, INV-0003, INV-0006, INV-0008, INV-0009 | modules/underwater-ats-fix.md; ATS Player-range overload/единственный getLightEmission call-site и Local stack; UnderwaterHandLight; SoundAttractMithril/ForcedTarget/Parasite; COMP-0006/0007, OBS-0010/0014, DEC-0004 | Реализован узкий common mixin; TEST36scopedPASS B0/C106×3,99samebits/7wetHcorrected,8weatherI; Devfalse/boundary/clientPASS, exactrestore570×2/241settings/process0; на завершении TASK29 canonical66db возвращена; последующий TASK30 установил currentC/TEST37PASS, Release/commit/push отдельно |
| Естественный перенос эндерменом | TASK-0026, TEST-0034, OBS-0037, BUG-0008, BUG-0023, OBS-0010 | INV-0001, INV-0002, INV-0006, INV-0009 | modules/enderman-natural.md; TeleportAntiCheeseGoal; EndermanTeleportWatchMixin; CombatAudit; COMP-0006 | TASK26done/TEST34scopedPASS4/cleanup570/main6779/config177/process0; finalreviewпринят; BUG8reported/историческаяпричина/event46-render/audio/frequency/LAN/Releaseоткрыты; overallrunnerfalse8QAparserERROR сохранён |
| Итоговая матрица ИИ и урона | TASK-0025, TEST-0033, TASK-0009, OBS-0034, OBS-0035, OBS-0036, BUG-0007 | INV-0001, INV-0002, INV-0005, INV-0006 | modules/combat-matrix.md; modules/combat-matrix-results.json; COMP-0006 | 142строки=141P/1I; cleanup570/main6779/config177/QAremoved/process0; TASK-0025done/финальнаяприёмкапринята, TEST-0033blocked/BUG-0007reported, LAN/Releaseоткрыты |
| Кошки и разновидности криперов | TASK-0009, TASK-0022, TASK-0024, DEC-0012, TEST-0030, TEST-0031, TEST-0032, BUG-0016, BUG-0017, BUG-0018, BUG-0019, OBS-0032 | INV-0001, INV-0002, INV-0006, INV-0009 | modules/cats-and-creepers.md; ParasiteEaiCompat; CatFearRevivalCompatMixin; parasites functions; COMP-0006 | TASK-0022 done; TEST-0031 PASS45server/компоненты+15client в полных окнах. BUG16/18/19 verified; BUG20 QA verified. TASK-0023 сохранилsource/docs вGitHub; TASK-0024 установил permanent66db/attach/check, TEST-0032smokePASS/cleanup570/177config/process0, rolloutпринят/TASK-0024done. TEST-0030FAIL сохранён; TASK-0009/LAN/Release открыты |
| Подводный ручной свет | TASK-0028, TEST-0035, OBS-0014, BUG-0024 | INV-0001, INV-0002, INV-0003, INV-0006, INV-0008, INV-0009 | modules/underwater-light.md; UnderwaterHandLight/Checks, dynlight, Lamb/Iris; ATS StealthDetectionEvents/MithrilSet.debug; COMP-0007/0006, OBS-0010 | TEST35FAIL: rawBlockItemEmission ATS, matchedstone31.5/torch41.7 приwet0light; native57/render25scopedPASS отдельно, naturalпорогнеизолирован; exactrestore570/client235/process0/finalreviewпринят; TASK28done |
| Шахтёры и глубина | OBS-0010 | INV-0001, INV-0002, INV-0005, INV-0007, INV-0008, INV-0009 | MinerDepthChanceMixin, MinerTool, MinerSenses, MountainDepth; COMP-0006 | Не включать шейдерный кэш/поезд без соответствующего влияния |
| Cave Dweller и преграды | OBS-0010, TEST-0027, BUG-0013, BUG-0015, TASK-0020, TEST-0028 | INV-0001, INV-0002, INV-0006, INV-0007, INV-0009 | DwellerPosture/PostureMixin; CaveDwellerBrain/BypassMixin; EaiMinerMemoryMixin; DwellerPilot; COMP-0006; modules/dweller-pilot.md | Итоговые TEST-0027/0028 и TASK-0020: причины подтверждены runtime, posture patch/30+4 PASS; TASK-0021/TEST-0029: permanent Development JAR синхронизированы ce13a6cf…, smoke3+19 PASS. Историю подготовки читать только по вопросу; INCONCLUSIVE люков не доказывает защиту/взлом |
| Поезд и HUD | OBS-0011 | INV-0001, INV-0002, INV-0006, INV-0009 | RailwayControlPayload, RailwayLinks, RailwayArmor, HUD; COMP-0008 | При изменении столкновений/целей включить OBS-0010; шейдеры не нужны для строки топлива |
| Шейдерная темнота | OBS-0016 | INV-0001, INV-0002, INV-0003, INV-0008, INV-0009 | ShaderDarknessBridge, IrisHeldItemVertices, кэш; COMP-0009 | При смене серверного света включить OBS-0014/0010 |
| Release | OBS-0017, TASK-0013 | INV-0001, INV-0002, INV-0006 | DEC-0007; паспорт контрактов/Dev и checkpoint | Обязателен полный набор профиля, не только игровая карточка |

INV-0001 и INV-0002 — общие требования для любого маршрута; добавляются до замыкания. Все остальные INV из столбца проверяются как обязательный результат, а не как предположение об их достижимости. [Контракты](modules/contracts-and-devkits.md), [источники](SOURCES.md), [свидетельства](EVIDENCE.md). Проверенные замыкания и отрицательные проверки нерелевантных подсистем сохранены в отчёте TASK-0016.


## Обратные указатели

Это дополнительные потребители, а не обязательные рёбра из INV: INV-0001 → TASK-0003/0004/0005; INV-0002 → TASK-0005, TEST-0011; INV-0003 → BUG-0002, TEST-0006; INV-0004 → TEST-0004; INV-0005 → TEST-0007; INV-0006 → TASK-0002/0004; INV-0007 → OBS-0012/0015/0016, TASK-0012/0014; INV-0008 → INV-0003, OBS-0014/0016, TASK-0010/0011; INV-0009 → OBS-0011/0012/0014, TASK-0014. Историческое включение TEST-0016 в TEST-0014 сохранено как происхождение, не зависимость от всех тестов suite.
