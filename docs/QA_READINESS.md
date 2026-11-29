# Готовность QA и план проверки bootstrap

29 ноября 2026, TASK-0019 завершена. Выборочный аудит — TEST-0025; исполнение утверждённого плана — TEST-0026: новая .venv, свежая загрузка 11 wheels с PyPI, базовые 49/49 и полные 69/69 без skips/errors/failures. Offline не потребовался. Исходный HEAD 6518c11, до аудита дерево чистое. Это не повтор TASK-0017/TASK-0018 или TEST-0023/TEST-0024.

**Существующих инструментов достаточно для дальнейшей разработки.** QA bootstrap из Git/lock подтверждён в независимом checkout/.venv на текущей машине. Новый framework, runner, ролевые обёртки, Gradle/JUnit/GameTest или облачный CI не потребовались. Проверка новой машины, установка всей игры, игровая приёмка и Release остаются отдельными работами.

## Подтверждённые факты

### OBS-0031

- Status: confirmed
- Source: Чтение существующих скриптов/тестов, ENVIRONMENT/WORKFLOW, локальных wheel METADATA и версий установленной .venv, 2026-11-29.
- Components: check_project; validate_docs; project hook/pre-commit; server_smoke; profile_report; requirements-dev.lock; инструкции запуска
- Related: COMP-0002, TEST-0012, TEST-0013, TEST-0015, TEST-0019, TEST-0025, TEST-0026, INV-0001, INV-0002, INV-0006
- Fact: Существующие QA-средства пригодны для назначений координатора и профильных агентов. На момент аудита чистая установка не была проверена; последующее исполнение подтверждено TEST-0026 ниже. Полный -Tests требует входов вне Git/requirements-dev.lock. Exit 0 не исключает skips hook-тестов.
- Evidence: check_project.ps1 выбирает локальную .venv; -Hook вызывает local pre_commit, -Staged читает индекс. test_project_hook.py использует skipUnless и .pth к уже установленным пакетам. test_patch_soundattract.py читает оригинал из mods; ReaderTests.setUpClass в test_profile_report.py требует Spark из mods и Java из modpack.json. Все 11 закреплённых версий совпали с установленными; 11 локальных wheels совпали с SHA256 lock, поддерживают текущий CPython 3.14.6 x64 и удовлетворяют 11 активным рёбрам зависимостей по METADATA.

В первоначальном аудите wheel METADATA проверены существующим packaging без установки/сети; только эта проверка не доказывала новую установку или доступность PyPI. Последующая загрузка/установка описана ниже. Pip из venv/ensurepip в lock не закреплён: его версию записывать в bootstrap, автоматически обновлять ради совпадения не требуется. Pip основной и новой .venv — 26.1.2.

## Инструменты и пределы доказательств

| Средство | Покрытие | Ограничение |
| --- | --- | --- |
| check_project.py/.ps1, Check Project.cmd | JSON/MCMeta/TOML/Python; рабочие либо изменённые подготовленные файлы | Синтаксис; не Java/YAML/properties/cfg/mcfunction, схемы данных или игровая семантика |
| validate_docs.py | Все учитываемые Markdown, поля/ID/ссылки, исчезновение ID относительно HEAD; весь индекс в --staged | Не истинность документации и не полнота Related; см. DOCUMENTATION_SCHEMA |
| .githooks/pre-commit + local pre_commit | Одна pipeline -Hook → framework → -Staged | Отдельного project_hook.py нет; test_project_hook.py проверяет настоящую pipeline на fixtures |
| test_project_hook.py | Индекс/рабочая версия, отказ, сохранность файлов | Два теста SKIP без Windows/pre_commit; .pth использует существующие пакеты, установка не тестируется |
| server_smoke.py и 21 fixture-тест | Preflight, lock/recovery, lifecycle, ошибки; suite — шесть нативных команд | Fixtures не Minecraft; suite не заменяет природный AI, рендер, LAN/Release |
| profile_report.py, SparkSummary.java, 14 тестов | Закреплённый reader, настоящий protobuf round-trip, сравнимость | Нужны JDK21/Spark; это не FPS/бой и не утверждённый порог производительности |

QA-субагент отдельно прочитал покрытие без записей/прогонов; [выдача и результат](DELEGATION.md). Новых блокирующих ошибок инструментов не установлено. Exit с skips — конкретная граница приёмки, не основание отменять прежний TEST-0022: там явно подтверждены 69 тестов без skips.

## Актуальность команд

[WORKFLOW](WORKFLOW.md) правильно описывает ручной запуск, полный индекс документации, .venv, core.hooksPath и запрет pre-commit install. Команды сверены с .ps1/.githooks/.pre-commit-config.yaml статически; их нового полного исполнения не было. Lock рассчитан на Windows x64/Python 3.14; прямые syntax/docs проверки требуют Python 3.11+.

Следующие уточнения внесены в WORKFLOW/ENVIRONMENT после утверждения:

- Полный -Tests требует оригиналов mods/soundattract-6.3.8d.jar и mods/spark-1.10.124-neoforge.jar, а также JDK21 по modpack.json. Mods игнорируется Git. Оригинал Soundattract отличается от committed mods_local override. Git и pip lock эти входы не обеспечивают.
- Разделить syntax/docs, 49 тестов без игровых JAR и полный 69; для приёмки требовать ноль skips, не только exit 0.
- Указать процессные TEMP/TMP внутри scratch до venv/ensurepip и отдельный PRE_COMMIT_HOME. Ограничения ensurepip/DNS/MSYS уже известны ENVIRONMENT, но не сведены в процедуру нового checkout.
- Сохранить исторические разделы ENVIRONMENT и добавить компактный актуальный вход: в начале ещё написано «текущий запрос TASK-0008», хотя ниже есть новые результаты.
- Связать исторический Result TEST-0019 с успешным результатом 14 тестов в TEST-0022; старую неопределённость не удалять и TASK-0005 этим не закрывать.

JDK21 сборщика жёстко задан в build_fixes.py; runtime/reader используют modpack.json. Полное игровое окружение требует внешних libraries/live-файлов, уже описанных в [контрактах](modules/contracts-and-devkits.md). Известная OBS-0026 не решается Python bootstrap и здесь заново не исследуется.

## Предлагаемая матрица достаточных проверок

Это маршрут выбора по влиянию, не обязательный полный прогон для каждой правки. Review diff и относящиеся INV нужны всегда. -Staged применяется при подготовке разрешённого коммита; реальный индекс сейчас не изменяется.

| Тип задачи | Базовый контроль | По влиянию |
| --- | --- | --- |
| Документация | check_project.ps1 без флагов, git diff --check, содержательная сверка | При изменении валидатора/схемы — test_validate_docs.py и hook fixtures; обычной прозе все 69 не нужны |
| Конфигурации | Общий синтаксический контроль, review значений/потребителей | Неохваченные форматы проверять соответствующим loader/существующим средством; YAML framework — pre_commit validate-config. Игровые значения требуют целевых сцен |
| Java | Общий контроль и build_fixes.py с уникальным --output scratch/qa/<run>/build | Нативные/клиентские регрессии затронутых классов. Компиляция не поведение; runtime JAR автоматически не заменять |
| Механики | Сборка, относящиеся native/dev-регрессии и TESTING | Природная сцена, клиент, сохранение/перезапуск по влиянию; независимый Reviewer обязателен |
| Совместимость | Точные версии/хеши, COMP, сборка адаптеров и целевые регрессии | Обе physical стороны, mixin/ресурсы, LAN/сеть по влиянию; независимый Reviewer обязателен |
| Производительность | Для reader — test_profile_report.py; для оптимизации — функциональные регрессии и сопоставимые измерения | Существующие Spark/server_smoke/FrameChecks, manifest и повторы; A/A не доказывает A/B, серверный профиль не FPS; без upload |
| Release | Существующий release.py в согласованный output, проверка состава | Оба профиля, testkit independence, сервер/клиент/ресурсы/сохранение/перезапуск/LAN по TASK-0013; независимый Reviewer. Один -Tests выпуск не закрывает |

При изменении самих QA-скриптов — относящиеся fixtures, затем общий -Tests с нужными входами. Уже успешные проверки повторять при изменённых входах/коде или диагностике отказа.

## Самостоятельность ролей

Координатор и роли используют одни CLI из корня проекта; отдельные установки по роли не нужны. Доступ зависит от sandbox: MSYS-отказ не PASS hook и не основание ослаблять безопасность. Syntax/docs не пишут проектные файлы; fixtures создают уникальные каталоги в scratch/qa-temp. Изменяемое дерево, общий cache/отчёт требуют согласованного владения. require_serial в pre-commit не является блокировкой всех чатов.

Server/Spark/deploy/общий build output/Release выполняются последовательно по SUBAGENTS. У server_smoke уже есть OS-lock/recovery. Runtime отдельно авторизуется; профиль не расширяет разрешения. TEST-0023 повторять не нужно.

## Утверждённый план

1. Уточнить только ENVIRONMENT/WORKFLOW и ссылку TEST-0019 на TEST-0022 по фактам выше, сохранив историю. Код инструментов и lock пока не менять: подтверждённой необходимости нет.
2. Создать уникальный ignored scratch/qa-bootstrap/<run>/repo как временный source checkout из Git без миров/сервера/клиента. Его собственная .venv нужна, поскольку .ps1/-Hook ищет её относительно своего корня. Не копировать основную .venv и не подключать её site-packages. Новая установка — изменённый вход; побайтный restore/checkpoint TEST-0024 не повторять.
3. В дочернем процессе задать TEMP/TMP и PRE_COMMIT_HOME внутри checkout/scratch, проверить CPython 3.14.6 x64/Git/powershell.exe; создать там .venv. Записать версии Python/pip/ОС/HEAD и хеш lock. Основную .venv, Git config и глобальные настройки не менять.
4. Получить заново только 11 закреплённых wheels с официального PyPI в пустой каталог: pip download с --require-hashes --only-binary=:all:. Установить в новую .venv через --no-index --find-links <новый каталог> --require-hashes. Для pip использовать изолированные настройки и локальные кэши; lock/pip/пакеты не обновлять, глобально не устанавливать. Если сеть недоступна, зафиксировать отказ; отдельный офлайн-прогон возможен с уже сверенными scratch/qa-wheels, но доступность новой загрузки им не заявлять.
5. Проверить pip check, соответствие 11 версий lock, pre_commit validate-config, syntax/docs; выполнить существующие test_check_project.py (4), test_validate_docs.py (22), test_project_hook.py (2), test_server_smoke.py (21): всего 49 без игровых JAR/Minecraft. Технические commits внутри штатных fixtures — часть теста; коммит проекта не создаётся. Приёмка требует правильного количества и нуля skips/errors/failures. Core.hooksPath менять только в disposable checkout/fixtures.
6. Для полного набора предоставить checkout/mods только два существующих pinned оригинальных JAR и доступный JDK21; сверить хеши с patcher/profile_report и lock. Не копировать сборку/миры и не развёртывать моды. Выполнить pre-commit manual, который вызывает -Tests: 4+22+2+21+6+14=69 без skips. Отдельный дублирующий -Tests не нужен. Это интеграция свежего Python с локальными JAR/JDK, не установка всей игры на новом компьютере. Если входов нет, полный набор оставить непроверенным, не подменять mock/skip.
7. Зафиксировать команды/результаты/версии/хеши/ограничения в TESTING/ENVIRONMENT и итог в PROGRESS/HANDOFF. Артефакты оставить в ignored scratch, наружу ничего не отправлять. Если появится отказ, сначала диагностика существующих средств; технический diff предлагать по доказанной причине.

Приёмка: независимая новая .venv, закреплённые зависимости, успешные базовые 49 и отдельный результат полного 69 без skips, сохранность основной .venv/AGENTS/игры, точные границы воспроизводимости. План исполнен после явного утверждения пользователем; результаты ниже.

Не расширять checker универсальными парсерами без конкретной регрессии. Семантика docs, природный AI, LAN, FPS и Release — известные отдельные ограничения/задачи; их автоматизация здесь не заявляется. Новые CI, блокировки, реестры артефактов и смена тестовой архитектуры сейчас не обоснованы.

## Исполнение TEST-0026

Доказательства остаются локально в `scratch/qa-bootstrap/20261129T151223.202702Z`: `baseline.json`, `installation-proof.json`, `base49-proof.json`, `integration-inputs.json`, `acceptance-proof.json`; для каждой команды отдельные JSON с аргументами/cwd/exit/UTC/длительностью и полные `.log`. Checkout — подкаталог `repo`, HEAD `6518c11e9bd11824a82aa88513c732eaa39afad4`. Код инструментов взят из Git без правок; новые документы основного дерева проверяются отдельно. Никакого восстановления старого checkpoint/полного повторного аудита не выполнялось.

### Установка зависимостей

Свежие 11 wheels загружены с `https://pypi.org/simple` в новый `wheels-network`, с `--no-cache-dir --require-hashes --only-binary=:all: --retries 0 --timeout 15`. Установка выполнена новым Python через `--no-index --find-links <run>/wheels-network --no-cache-dir --require-hashes --only-binary=:all:`. Для обоих вызовов использованы `pip --isolated --disable-pip-version-check`, процессный `PIP_CONFIG_FILE=NUL`, собственные TEMP/TMP/PRE_COMMIT_HOME. Сеть успешна; fallback на старые wheels не использовался.

Точные версии всех 11 пакетов совпали с requirements-dev.lock; единственный дополнительный distribution — pip из ensurepip. Проверены SHA256 всех wheels, отсутствие .pth в новой .venv, `include-system-site-packages=false`, новый sys.prefix и отсутствие основной .venv в sys.path. `pip check` и `pre_commit validate-config` — exit 0.

Версии: Windows 11 build 26100 AMD64; CPython 3.14.6 x64; pip 26.1.2; pre-commit 4.7.0; Git 2.55.0.windows.2; используемый hook PowerShell 5.1.26100.9711; Oracle JDK 21.0.12+7-LTS-205. Java не переустанавливалась. SHA256 **байтов** lock в обоих checkout: `ddfb9ca6c800cc09ed00458728d60b31911007996bcde707db88c1f5a8147711`. Первичный диагностический install-proof хешировал нормализованный текст; `installation-proof.json`/`install-proof-final.log` исправлены на raw bytes. SHA256 текстовой LF-нормализации не следует сравнивать с байтовым CRLF-файлом.

### Базовые 49 тестов

Новая .venv последовательно выполнила существующие test_check_project.py/test_validate_docs.py/test_project_hook.py/test_server_smoke.py: **4+22+2+21=49/49**, все OK, ноль skips/errors/failures. На этом этапе в checkout отсутствовал каталог mods: игровые JAR/JDK для этих 49 не требовались. Количества и отсутствие skips проверены по четырём полным логам, а не только по exit code. Сохранность индекса/рабочей копии проверяется штатными hook fixtures; технические commits создаются только внутри этих fixtures.

### Полные 69 тестов

В checkout/mods скопированы только два **оригинальных** JAR из основного download cache. SHA512 обоих совпал с mods.lock.json; дополнительно проверены ORIGINAL_SHA512 patcher и SPARK_SHA256 reader. Soundattract SHA256 `5113583e6758a0c137175021055d4400a6bd1b30a9c3d9e59f3a9c441042d360`; Spark SHA256 `647e8a81afbe414dba1df4ba15fd06c5d32d4cb544e68828405e8e074c2e16db`. Полные SHA512/пути/версии — integration-inputs.json. Committed mods_local override не изменялся.

В корне нового checkout выполнено `python -I -B -m pre_commit run --all-files --hook-stage manual --verbose` его собственным `.venv/Scripts/python.exe`: framework Passed, exit 0; **4+22+2+21+6+14=69/69**, шесть OK, ноль skips/errors/failures. QUICK 465/0, DOCS 45/108/0 для committed исходников. Отдельный повтор -Tests не запускался. Java выполнила только штатные маленькие protobuf fixture/reader; Minecraft не запускался.

### Сохранность и ограничения

Снимок до/после: **2585 защищённых путей без изменений**, включая **1667 файлов основной .venv**, все tracked недокументальные файлы, два исходных JAR, server.properties и проверяемые Git/Codex/pip config-файлы. Состав основной .venv тоже прежний: нет добавленных/удалённых файлов. AGENTS SHA256 `0ed39f7cf10a69316886b47eef13fce6429246580e93f262e3d606224a6bf863`. Основные .git/config/index и HEAD прежние, staged diff пуст; тестовый checkout чистый и его HEAD прежний. В основном дереве изменена только документация; окружение процесса не записывалось глобально. Полные хеши — baseline.json/acceptance-proof.json; миры побайтно не перечитывались, сервер/клиент/deploy не запускались.

Две первые попытки clone в sandbox завершились MSYS `NtCreateDirectoryObject 0xC0000022`, до появления checkout; логи `clone`/`clone-local` сохранены. Разрешённый запуск в обычном Windows-контексте прошёл. Его предупреждение bash об отсутствии /tmp сохранено; глобальный /tmp не создавался. Это ограничение sandbox, не дефект Git-данных; hooks не отключались. Остальные MSYS-зависимые тесты запускались в разрешённом обычном контексте.

Подтверждён QA bootstrap из Git/lock на этой машине с существующим CPython/JDK и двумя явно предоставленными JAR. Не подтверждены установка runtime на новой машине, другие версии Python/ОС, игровой Release/LAN/AI/рендер и performance A/B. Историческая OBS-0026 и TASK-0013 остаются открыты в своём объёме. Новых постоянных инструментов/зависимостей и изменений QA-кода не потребовалось. Одноразовые helpers в ignored run только сохраняют команды и проверяют доказательства; они не являются новым обязательным runner.

### Локальная фиксация принятых результатов

Пользователь принял TASK-0019/TEST-0026 и отдельно разрешил docs-коммит `docs(qa): record verified QA bootstrap and test readiness`, без push. Точный allowlist: docs/DELEGATION.md, ENVIRONMENT.md, HANDOFF.md, PROGRESS.md, TESTING.md, WORKFLOW.md, QA_READINESS.md. Перед фиксацией проверяются полный рабочий и staged снимки документации, diff/allowlist и сохранность остальных файлов; обычный git commit запускает штатный pre-commit. Manual/69 тестов/bootstrap/Subagents/restore не повторяются. Временные checkout/.venv/wheels/scratch/логи остаются ignored. Фактический SHA и вывод hook сохраняются в Git/локальном журнале и итоговом отчёте; самоссылка SHA в коммит не добавляется. Готовность QA позволяет продолжать игровые задачи с соответствующими регрессиями и независимым Reviewer по SUBAGENTS.
