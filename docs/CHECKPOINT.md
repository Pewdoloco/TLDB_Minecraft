# План Git checkpoint после формирования памяти

TASK-0018 / TEST-0024, 29 ноября 2026. **План C1–C4 и уточнение с чистым локальным checkout утверждены пользователем; исполнение возобновлено. OBS-0018 остаётся открытой до фактического committed restore и записи результата в C4.** Разрешены ветка codex/checkpoint-execution, обычные commits со штатными hooks каждой версии, существующая .venv без установки, только fast-forward в исходную ветку с сохранением файлов/backup и возможностью восстановления, затем clone/restore/C4. Push/публикация/переписывание истории/глобальные изменения запрещены. AGENTS не изменяется; TASK-0017/TEST-0023 не повторяются.

## Исторический блокер исполнения после первого утверждения

Входная сверка подтвердила точное совпадение 16/4/62 путей с утверждёнными списками и всех 66 добавляемых/изменяемых файлов с последним проверенным candidate. Исходный HEAD и настоящий пустой индекс прежние. Расхождение относится к способу исполнения: обычный Git запускает hook и runner **из рабочего дерева**, где уже находятся изменения C3, а не их старые версии из дерева C1/C2.

Фактический `.githooks/pre-commit` вызывает check_project.ps1 -Hook → local pre_commit → -Staged → полный validate_docs. В C1 нет AGENTS и новых реестров, которые должны появиться только в C3. Поэтому проверка корректно отклоняет C1. Предварительные PASS C1/C2 ниже проверяли версии скриптов из их экспортированных деревьев; они не доказывали совместимость с реальным рабочим hook. Это пропущенная при подготовке зависимость, а не дефект валидатора или основание ослабить правила.

Один ограниченный прогон **существующей** hook-pipeline с изолированным C1 index/object store: exit 1, QUICK 0/0, DOCS 9 документов/0 записей/18 ошибок (required documents/registries отсутствуют). Доказательство без raw-диалогов — ignored scratch/checkpoint-execution/C1-hook-preflight.json. Настоящий индекс побайтно прежний, HEAD прежний, все 16 backup-файлов на диске сохранены. Настоящий git add/rm/commit/push не выполнялся. C2/C3 зависят от C1, C4 — от реального C3 restore; их выполнение остановлено. Нельзя выдавать этот прогон за фактический committed restore или прежний TEST-0023.

Основание остановки — прямое условие пользователя: «При обнаружении существенных расхождений с утверждённым планом останови соответствующий этап и сообщи о проблеме». Пропуск hook, SKIP/no-verify, временное ослабление validator и самовольное объединение/перестановка коммитов не применяются.

### Утверждённое уточнение исполнения

Сохранить C1/C2/C3 и их точные allowlist, но создавать их в отдельном чистом локальном Git checkout на ветке codex/checkpoint-execution. Там каждый обычный Git commit запускает штатные hook/runner своей версии: C1/C2 — исходные, C3 — новые со всей документацией. Существующая исходная .venv подключается локальным directory junction в тестовом checkout; новые зависимости не устанавливаются. hooksPath=.githooks задаётся только локально в тестовых checkout. Никаких hooksPath=/dev/null, no-verify, новых пакетов или глобальных настроек.

После проверок перенести ровно три новых последовательных коммита в исходный репозиторий и выполнить только fast-forward от исходного HEAD. Перед обновлением ветки проверить ancestry/ожидаемый старый SHA, пустой исходный индекс и все рабочие файлы. Сохранить исходные bytes/индекс/статус и локальный recovery bundle; сначала воспроизвести перенос в отдельном rehearsal checkout с тем же исходным содержимым. Только если rehearsal сохраняет все bytes и 16 backups, подготовить индекс целевого C3 без изменения файлов и выполнить обычный git merge --ff-only --no-autostash. Если безопасный путь не подтверждён, остановиться до изменения исходной ветки. Никаких reset --hard/force-push/amend/rebase/принудительного update-ref, история сохраняется. Затем clone/restore C3 и C4. Разрешение на установку зависимостей из этого уточнения не выводится.

Альтернатива — отдельно согласовать один атомарный C1+C2+C3: весь комплект удовлетворит текущему hook, но объединит прежний sidefix с памятью/инструментами и изменит утверждённое разделение. Самостоятельно такой вариант не выбран. Предпочтительно уточнение с чистым checkout, сохраняющее логические коммиты и проверки.

## Исходное состояние Git

Ветка main, HEAD `ccb97ba5bcd6bfe0c1c54344d370a3dd84394be3`. Настоящий индекс пуст. На начало TASK-0018: 914 tracked, 10 modified, 56 untracked, всего 970 учитываемых файлов. Игнорируемых файлов 4142: .venv — 1667, backups — 2, mods — 105, resourcepacks_dl — 4, scratch — 1601, scripts/__pycache__ — 2, server — 761. Счётчики scratch далее растут из-за локальных проверок и не определяют состав коммитов.

Снимок SHA256 всех 970 файлов и настоящего index, HEAD/ветки/пустого staged diff — ignored scratch/checkpoint-preparation-baseline.json. Полный перечень путей/ignored-групп — scratch/checkpoint-preparation-inventory.json. Предлагаются три основных коммита и заключительный документальный C4 после проверки фактического восстановления. Нового игрового кода в этой задаче нет; C2 отделяет уже накопленный результат TASK-0007, C3 — память и связанную QA-инфраструктуру.

## Предлагаемые коммиты и зависимости

| Порядок | Предлагаемая тема | Состав и основание |
| --- | --- | --- |
| C1 | chore(git): stop tracking legacy creeper backup snapshot | Удалить из будущего индекса 16 уже tracked путей backups/creeper-logic-2026-10-25; сохранить файлы на диске и историю Git. Нынешний ignore не снимает tracking. Никакого удаления рабочего backup или переписывания истории |
| C2 | fix(soundattract): preserve existing client mixin sidefix — TASK-0007 | Четыре уже существующих untracked файла: override JAR, sidefix-манифест, воспроизводимый patcher и его fixture-тест. Это прежнее изменение runtime-артефакта; не смешивать с настройкой памяти и не трактовать как новую игровую правку TASK-0018 |
| C3 | chore(project): checkpoint memory, QA infrastructure and Subagents — TASK-0018 | 62 существующих новых/изменённых пути: актуальный AGENTS, все новые docs/modules и правки точек входа/исторических уточнений, семь .codex TOML, hook/pre-commit/lock, validator/test fixtures, server_smoke и локальный profile reader/Java helper. Включает результаты независимого аудита, TASK-0016 и TEST-0023 с их ограничениями |
| C4 после committed restore C3 | docs(checkpoint): record committed restore and resolve OBS-0018 | Только пять уже сохранённых документов с фактическим SHA C3, командами/результатами clone/restore и устранением причины OBS-0018. Текст формируется после реальной проверки; неизвестные SHA/результаты заранее не выдумываются. Этот коммит сохраняет post-commit свидетельство в Git без amend/self-reference |

Память и инфраструктура объединены в C3 сознательно: новый check_project.ps1 вызывает validate_docs, которому нужны все реестры; документы ссылаются на инструменты, Subagents и sidefix-манифест. Разделение «сначала только validator» либо «сначала только docs» создаёт неполное промежуточное состояние. C2 предшествует C3: в modules/soundattract-sidefix.md есть ссылка на манифест, а -Tests вызывает test_patch_soundattract.py. Готовность текущего C3 без C2 не заявляется. При решении отложить C2 необходимо заново согласовать состав/ссылки, а не молча выкинуть зависимость.

Ниже точные path-манифесты; при будущем разрешённом staging использовать их как allowlist, не `git add .`. Изменение входных хешей после этого плана требует проверки diff перед применением.

### C1: backup tracking

```text
backups/creeper-logic-2026-10-25/README.md
backups/creeper-logic-2026-10-25/config/enhancedai/common.toml
backups/creeper-logic-2026-10-25/config/incontrol/spawner.json
backups/creeper-logic-2026-10-25/config/soundattract/general.toml
backups/creeper-logic-2026-10-25/config/soundattract/integration.toml
backups/creeper-logic-2026-10-25/config/soundattract/stealth.toml
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/creepers/init.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/creepers/make_nuke.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/creepers/nuke_effects.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/mobs/tick.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/parasites/attach.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/parasites/check.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/parasites/check_riding.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/parasites/player.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/function/parasites/scan.mcfunction
backups/creeper-logic-2026-10-25/datapacks/tldb_core/data/tldb/tags/entity_type/hostiles.json
```

### C2: existing sidefix

```text
mods_local/soundattract-6.3.8d.jar
mods_local/soundattract-sidefix.json
scripts/patch_soundattract.py
scripts/test_patch_soundattract.py
```

### C3: memory, tools and Subagents

```text
.codex/agents/architect.toml
.codex/agents/developer.toml
.codex/agents/knowledge_manager.toml
.codex/agents/qa_engineer.toml
.codex/agents/release_engineer.toml
.codex/agents/reviewer.toml
.codex/config.toml
.githooks/pre-commit
.pre-commit-config.yaml
AGENTS.md
datapacks/README.md
docs/BACKLOG.md
docs/BUGS.md
docs/CHECKPOINT.md
docs/COMPATIBILITY.md
docs/CONTEXT_AUDIT.md
docs/CONTEXT_GRAPH.md
docs/CURRENT.md
docs/DECISIONS.md
docs/DELEGATION.md
docs/DOCUMENTATION_SCHEMA.md
docs/ENVIRONMENT.md
docs/EVIDENCE.md
docs/GUIDE.md
docs/HANDOFF.md
docs/HISTORY_HANDOFF_2026-11-29.md
docs/HISTORY_QA_PLANS.md
docs/HISTORY_TASKS.md
docs/INDEPENDENT_AUDIT_2026-11-29.md
docs/INVARIANTS.md
docs/MEMORY_REPAIR_2026-11-29.md
docs/MODLIST.md
docs/PLAYTEST_1.1.md
docs/PROGRESS.md
docs/PROJECT.md
docs/QA_PLAN.md
docs/SOURCES.md
docs/STATUS.md
docs/SUBAGENTS.md
docs/SUBAGENTS_PLAN.md
docs/SUBAGENTS_VERIFICATION.md
docs/TESTING.md
docs/WORKFLOW.md
docs/modules/authoring-and-release.md
docs/modules/contracts-and-devkits.md
docs/modules/devkit-inventory.md
docs/modules/gameplay-core.md
docs/modules/performance.md
docs/modules/server-regressions.md
docs/modules/soundattract-sidefix.md
docs/modules/source-index.md
docs/modules/visuals-and-compatibility.md
requirements-dev.lock
scripts/check_project.ps1
scripts/java/SparkSummary.java
scripts/profile_report.py
scripts/server_smoke.py
scripts/test_profile_report.py
scripts/test_project_hook.py
scripts/test_server_smoke.py
scripts/test_validate_docs.py
scripts/validate_docs.py
```


### C4: post-restore evidence

Условие выполнения: отдельно разрешены создание C1/C2/C3 и проверка клона; реальный committed restore успешно завершён. Предполагаемый allowlist только для записи фактов:

```text
docs/CHECKPOINT.md
docs/HANDOFF.md
docs/INDEPENDENT_AUDIT_2026-11-29.md
docs/PROGRESS.md
docs/TESTING.md
```

C4 ещё не имеет фактического payload/индекса, поскольку commit C3 запрещён этим запросом. Его структурная проверка выполняется существующим полным validate_docs/hook после записи реальных фактов, до C4. Нынешние PASS C1–C3 не выдаются за проверку C4; если committed restore не пройдёт, OBS-0018 не закрывается. Никаких новых игровых файлов или raw-артефактов в C4.

## Исключённые данные и конфиденциальность

- Не добавлять .venv, scratch (в том числе raw runtime/QA-логи, временные индексы, кэши, схемы, экспортированные тестовые деревья), mods/download caches, resourcepacks_dl и содержимое server кроме уже tracked launch/config-файлов. Миры, level.dat, region, playerdata, логи, session.lock и новые игровые fixtures в allowlist не входят.
- Локальные codex_clean.jsonl, архивы Claude/Codex, PNG/TXT-консоли и пользовательские .codex sessions/config/auth/SQLite остаются вне коммитов. В docs сохраняются необходимые паспорта/хеши/ограничения источников, без копирования raw-диалогов. Архивы повторно не анализировались.
- C1 исключает из будущего дерева 16 tracked backup-файлов; два уже ignored backup-файла также не добавляются. Историческая ссылка STATUS на старый путь остаётся исторической и доступна через прежнюю историю/тег, а не обещанием наличия backup в новом checkout.
- Пять mods_local JAR — намеренные проектные артефакты, не архивы диалогов. Четыре уже есть в HEAD; новый soundattract относится только к C2. Состав/лицензии и известные игровые ограничения не переобъявляются проверенными.

Локальная проверка 970 путей: 925 UTF-8 текстовых файлов, 45 бинарных; совпадений с выбранными шаблонами private keys/provider tokens/credential URLs/webhooks/hardcoded credentials нет. Чувствительных/генерируемых имён в учитываемом наборе не найдено. В пяти JAR проверены имена ZIP-entries: имён credentials/.env/auth/raw-диалогов/миров не обнаружено. Бинарные payload не проверялись как текст; это ограниченный локальный pattern scan, не гарантия отсутствия любых секретов и не аудит всей истории Git. gitleaks/trufflehog не обнаружены и не устанавливались. Отчёт без значений совпадений — scratch/checkpoint-secret-scan.json.

Документация намеренно содержит локальные пути, имя Windows-пользователя, технические thread ID и метаданные происхождения. Это не токены доступа, но их публикация раскрывает локальную организацию работы. План не включает push; перед будущей публикацией учесть эту область видимости отдельно. Глобальные настройки/trust/auth в allowlist отсутствуют.

## Предварительная проверка состава

Проверяется каждый накопительный candidate C1→C2→C3 с отдельным GIT_INDEX_FILE и отдельным GIT_OBJECT_DIRECTORY внутри ignored scratch. Основные .git/index/objects/refs не записываются; используются только чтение HEAD и alternate object store. Коммиты даже во временном репозитории не создаются. write-tree — временный объект дерева, не commit и не устранение OBS-0018.

Каждый tree экспортируется в изолированный исходный checkout-like каталог без мод-кэшей/миров/сырой памяти; это обоснованная проверка восстановления Git-состава, не новая копия установленной сборки. Сравниваются пути и канонические Git-хеши всех восстановленных файлов через `git hash-object --stdin-paths` с учётом действующих per-path фильтров LF/CRLF; физические CRLF не выдаются за несовпадение содержимого blob. C1/C2 проверяются штатной версией check_project из соответствующего дерева; они ещё не содержат новой системы памяти. C3 проверяется восстановленными check_project -Staged/validate_docs --staged на всём временном индексе и рабочим общим контролем. Затем существующий pre-commit stage запускается из экспортированного C3 с уже установленным локальным Python/pre-commit; никаких установок или глобальных изменений.

Промежуточные деревья/allowlist/хеши и результаты сохраняются в ignored scratch/checkpoint-preview-v2. Это предварительный снимок предложенного состава; он не подменяет будущую проверку реально одобренного индекса и не доказывает чистый bootstrap нового компьютера. Проверки механик, Release/LAN, архивов и TEST-0023 не повторяются.

### Результаты TEST-0024

| Candidate | Файлов в восстановленном дереве | Существующие проверки | Результат |
| --- | --- | --- | --- |
| C1 | 898 | Восстановленный check_project.ps1 -Staged из версии HEAD, QUICK 449/0; канонические хеши всех файлов | PASS |
| C2 после C1 | 902 | Та же штатная версия checker, QUICK 452/0; канонические хеши всех файлов | PASS |
| C3 после C1/C2 | 954 | Восстановленный новый -Staged: QUICK 465/0, DOCS 45/108/0; рабочий общий контроль 465/0 и 45/108/0; канонические хеши всех файлов | PASS |
| Полный candidate index относительно настоящего HEAD | 954 | check_project.py --staged: 17/0; validate_docs.py --staged: 45/108/0 | PASS |
| Восстановленный C3 через framework | 954 | Существующий pre_commit, stage pre-commit, local tldb-index: Passed; QUICK 465/0, DOCS 45/108/0, exit 0 | PASS |

У C1/C2 ещё нет новой системы реестров/validator: их PASS относится к существовавшему тогда синтаксическому checker, а не к несуществующей документационной системе. C3 проверяет всю систему. На один Markdown меньше, чем в рабочем дереве, поскольку C1 исключает backup README; 108 записей включают новые TASK-0018/TEST-0024.

Исходные деревья до записи итоговых результатов: C1 `1059ac0b3683614ddf1e5463f994280124369a2d`, C2 `249fdc56b946450bedaad24c2f7c64429016a139`, C3 `84ed16b6832002c4975110052b596e4c9b18d8e5`. Это tree ID, **не коммиты**. Финальные документальные результаты/резюме добавлены тем же точным allowlist; полный final candidate index и его восстановленный вариант прошли DOCS 45/108/0, рабочая документация 46/108/0. 954 канонических blob совпали. Изменены только шесть документов TASK-0018, остальные 964 учитываемых файла, все 16 рабочих backup-файлов, настоящий index побайтно и HEAD сохранены. Итоговый tree ID хранится в локальном final-results.json, без самоссылки хеша в собственном документе. Манифест и полные stdout/exit codes — scratch/checkpoint-preview-v2/manifest.json, results.json и final-results.json. Candidate `git diff --cached --check` и рабочий `git diff --check` прошли; совпадений secret scan нет и после финальных правок. Оригинальные .git/index/HEAD сохранились при каждом этапе.

Первый диагностический запуск остановился до checker на сравнении raw blob с CRLF-экспортом: например, .gitignore 160 байт в blob и 172 в экспорте, содержимое после LF-нормализации одинаково. Ошибочным было допущение helper о физических байтах. Проверка исправлена на штатный hash-object с фильтрами без переписывания файлов/настроек; первая попытка сохранена в scratch/checkpoint-preview/first-attempt-limitation.json. Это не ошибка игровой реализации и не скрытый успешным повтором провал: исходный неуспех и причина записаны.

Риски/непроверенное: C2 меняет поставляемый JAR как прежний sidefix; его прежние игровые/native результаты сохранены, заново не выполнялись. C3 содержит прежний QA-код; новые fixture/игровые проверки не запускались, успешный синтаксис не доказывает поведение. Локальный lock привязан к проверенному Windows/Python 3.14; Python/Java/.venv не хранятся в Git. Чистая установка зависимостей и committed clone/restore ещё не выполнены — commit запрещён. Прямой .githooks/pre-commit в клоне без .venv ожидаемо требует bootstrap; фактически проверена та же local pre-commit стадия через существующую исходную .venv, без установки. Игнорируемые диагностические артефакты не восстановятся из Git, их основные факты/границы уже сохранены в документации. Старый backup остаётся в истории Git после C1; история не очищается. Предупреждение LF/CRLF PowerShell не устранялось настройкой окружения ради PASS.

## Воспроизводимая проверка восстановления после утверждения

1. После отдельного разрешения сверить HEAD/настоящий индекс/allowlist и новые изменения; сформировать C1/C2/C3 только утверждёнными путями. C1 — снять tracking без удаления файлов на диске. Проверить полный staged diff каждого коммита и существующий hook. Никаких force-add ignored данных.
2. После создания C3 сохранить его полный SHA и tree ID; проверить `git show --stat`, наличие AGENTS, всех реестров/modules, семи .codex TOML, hook/config/lock и всех вызываемых инструментов. OBS-0018 пока не объявлять устранённой по одному успешному commit.
3. В отдельном временном каталоге выполнить `git clone --no-local --no-hardlinks <путь-исходного-репозитория> <новый-каталог>` и `git -C <новый-каталог> checkout --detach <полный-SHA-C3>`. Это проверка Git-восстановления, без installed mods/миров. Проверить чистый status, индекс/дерево и SHA256 восстановленных документов/инфраструктуры относительно утверждённого манифеста. Не передавать данные внешним сервисам.
4. Из клона запустить штатный `powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/check_project.ps1 -Staged`, затем без -Staged. Они используют существующий Python 3.11+ и не требуют .venv. Полный validate_docs должен читать весь Git-индекс и находить все сохранённые ID/ссылки. Проверить отсутствие raw/ignored/backup/secret-данных в `git ls-tree -r --name-only <SHA>`.
5. Pre-commit: для проверки на текущем компьютере можно использовать существующий абсолютный путь к исходной .venv/Scripts/python.exe с cwd клона, `-I -B -m pre_commit run --all-files --hook-stage pre-commit` и cache только в разрешённом temp. Это проверяет восстановленные local hooks/config, но не новую установку. Чистый bootstrap .venv по requirements-dev.lock — отдельный явно разрешаемый шаг по WORKFLOW; здесь пакеты не устанавливаются. core.hooksPath не переносится Git-клоном как персональная настройка; выполнить только локальную настройку клона по WORKFLOW после разрешения, не глобальную. Не запускать pre-commit install поверх принятого hooksPath.
6. После успешного committed restore обновить OBS-0018, TASK-0018 и TEST-0024 фактическими SHA/командами/результатами. Для OBS оставить Status=confirmed как исторически подтверждённое наблюдение, явно дописать «причина устранена коммитом …, восстановление …». Не переименовывать OBS в disproved и не удалять историю. Сохранить эту post-commit запись отдельным разрешённым документальным C4, проверив весь его индекс; собственный SHA C4 не вписывать в содержимое C4 ради бесконечной самоссылки. Если restore/индекс/hook не прошли, OBS остаётся открытой с точной причиной.

## Историческое основание

Первый план TASK-0016 уже требовал отдельной авторизации commit, отбора docs вместе с AGENTS/validator/lock/QA, проверки всего индекса и чистого восстановления. Он не разрешал git add . и не включал архивы/миры автоматически. Текущий TASK-0018 конкретизирует состав после завершения памяти/аудита/исправлений/Subagents, сохраняя это ограничение. Существующие инструменты переиспользуются; новых системных зависимостей и семантического валидатора не внедряется.
