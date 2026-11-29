# Минимальный рабочий процесс

Двойной щелчок по **Check Project.cmd** в корне: проверка JSON, TOML, синтаксиса Python и **всей документации**, включая STATUS и реестры ID. Файлы игры не изменяются, сервер не запускается. Прямые проверки требуют Python 3.11+ без дополнительных библиотек. Проверка не доказывает правильность механик Minecraft. Формат записей: [DOCUMENTATION_SCHEMA](DOCUMENTATION_SCHEMA.md).

Перед каждым обычным Git-коммитом hook проверяет именно подготовленные к коммиту версии файлов. Сохранение в редакторе само по себе не создаёт версию в Git. После клонирования нужно один раз выполнить `git config core.hooksPath .githooks`.

Документация в hook проверяется **целиком из индекса Git**, в том числе ссылки из неизменённых файлов. Рабочая копия не скрывает ошибку подготовленной версии. Ручной запуск проверяет все рабочие документы, включая новые неигнорируемые. Не включённый в индекс документ не может удовлетворять ссылку из коммита.

## Ручные проверки

Из корня проекта:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/check_project.ps1
python -I -B scripts/validate_docs.py
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/check_project.ps1 -Tests
```

Первая команда — тот же общий контроль, что и кнопка Check Project.cmd. Вторая запускает только полный валидатор документов. Третья дополнительно проверяет сами инструменты, защиту серверного запускателя на fixtures и настоящий hook во временных маленьких Git-репозиториях; исходный индекс проекта не изменяется. Полный тест hook требует установленного локального pre-commit и обычного Windows-окружения: ограниченная среда Codex может блокировать оболочку Git.

Полный `-Tests` — **69 тестов**, включая интеграцию с двумя оригинальными JAR в игнорируемом `mods/`: `soundattract-6.3.8d.jar` и `spark-1.10.124-neoforge.jar`. Нужен существующий JDK21 по `java` в modpack.json. Soundattract брать из download cache, а не из `mods_local`: там другой, исправленный override. Скрипты проверяют закреплённые хеши; недостающие JAR не скачиваются автоматически. Minecraft не запускается, но Java выполняет маленький protobuf fixture/reader.

Для приёмки нужны **69/69 и ноль skips/errors/failures**, отдельно от exit 0. `test_project_hook.py` пропускает два теста без Windows/pre_commit; такой запуск не подтверждает проверку hook. Fixtures hook подключают пакеты текущего интерпретатора через .pth и сами по себе не доказывают новую установку из lock.

## Локальная настройка после клонирования

В основной рабочей папке `.venv` уже настроена; повторно создавать или устанавливать в неё зависимости ради bootstrap не нужно. Следующие команды выполнять в **отдельном новом checkout**, в отдельном процессе PowerShell, на Windows x64 с CPython 3.14.6. Меняются только файлы и Git config этого checkout. TEMP/TMP задаются до ensurepip: системный temp в ограниченной среде ранее давал отказ.

```powershell
if (Test-Path -LiteralPath '.venv') { throw 'Use a new checkout with no .venv' }
$qaTemp = Join-Path (Get-Location) 'scratch\qa-temp'
[void][IO.Directory]::CreateDirectory($qaTemp)
$env:TEMP = $qaTemp
$env:TMP = $qaTemp
$env:PRE_COMMIT_HOME = Join-Path (Get-Location) 'scratch\pre-commit-cache'
$env:PIP_CONFIG_FILE = 'NUL'
$qaWheels = Join-Path (Get-Location) 'scratch\qa-wheels'
python -I -B -m venv .venv
if ($LASTEXITCODE -ne 0) { throw 'venv failed' }
& '.\.venv\Scripts\python.exe' -I -B -m pip --isolated --disable-pip-version-check download --index-url https://pypi.org/simple --no-cache-dir --require-hashes --only-binary=:all: --dest $qaWheels -r requirements-dev.lock
if ($LASTEXITCODE -ne 0) { throw 'Download failed; see the verified offline option below' }
& '.\.venv\Scripts\python.exe' -I -B -m pip --isolated --disable-pip-version-check install --no-index --find-links $qaWheels --no-cache-dir --require-hashes --only-binary=:all: -r requirements-dev.lock
if ($LASTEXITCODE -ne 0) { throw 'Install failed' }
& '.\.venv\Scripts\python.exe' -I -B -m pip --isolated --disable-pip-version-check check
if ($LASTEXITCODE -ne 0) { throw 'pip check failed' }
& '.\.venv\Scripts\python.exe' -I -B -m pre_commit validate-config
if ($LASTEXITCODE -ne 0) { throw 'pre-commit config failed' }
git config core.hooksPath .githooks
```

Все пакеты устанавливаются в проектную `.venv`, глобальные Python/Java/PATH не меняются. `requirements-dev.lock` фиксирует pre-commit и все его зависимости с SHA256 для проверенного Windows/Python 3.14. Другие версии Python/ОС не считать проверенными этим lock-файлом и не обновлять его автоматически. Прямые проверки документации не требуют установки framework.

Каталог `$qaWheels` при проверке свежей загрузки должен быть новым и пустым. При недоступности PyPI разрешён заранее проверенный локальный wheelhouse: указать его в `$qaWheels` и выполнить установку с теми же `--no-index --require-hashes`. Результат offline не доказывает доступность свежей сетевой загрузки. Не обновлять lock или pip для устранения несовпадений без диагностики. В результат записать версии Python/pip/ОС, хеш lock и всех wheels, установленные версии, коды возврата и skips. Pip из ensurepip в lock не закреплён.

После установки без игровых JAR можно выполнить **49 базовых тестов**:

```powershell
foreach ($qaTest in @('check_project', 'validate_docs', 'project_hook', 'server_smoke')) {
    & '.\.venv\Scripts\python.exe' -I -B ("scripts/test_$qaTest.py")
    if ($LASTEXITCODE -ne 0) { throw "Failed: $qaTest" }
}
```

Ожидаются отдельные `Ran 4`, `Ran 22`, `Ran 2`, `Ran 21`, все `OK` без skips/errors/failures. Затем при наличии двух pinned JAR/JDK выполнить manual ниже — он сам вызывает полный `-Tests`, дублирующий запуск не нужен. Обычной правке документации все 69 тестов не требуются; [матрица выбора по типу задачи](QA_READINESS.md#предлагаемая-матрица-достаточных-проверок). При MSYS `NtCreateDirectoryObject` результаты не считать успешными: использовать разрешённое обычное Windows-окружение, не отключая проверки.

Единственный существующий `.githooks/pre-commit` вызывает локальный runner. **Не выполнять `pre-commit install`**: в проекте уже настроен core.hooksPath. Отсутствие локального runner при коммите даёт понятную ошибку, проверки молча не пропускаются. Конфигурация содержит только local hooks над нашими скриптами; удалённых hook-репозиториев, форматирования и новых игровых зависимостей нет.

Для ручного запуска именно через framework:

```powershell
$env:PRE_COMMIT_HOME = Join-Path (Get-Location) 'scratch\pre-commit-cache'
& '.\.venv\Scripts\python.exe' -I -B -m pre_commit run --all-files --hook-stage manual --verbose
```

Этот режим проверяет рабочие файлы и тесты инструментов. `--verbose` показывает отдельные количества/OK и возможные skips даже при Passed framework; для приёмки bootstrap сохранить этот вывод. Commit-стадия использует индекс. Кэши и временные fixtures остаются в существующем игнорируемом scratch; `.venv` уже исключена из Git. Установка инструментов не является результатом теста: фактические запуски записаны в [TESTING](TESTING.md), ограничения — в [ENVIRONMENT](ENVIRONMENT.md).

Для расширенного аудита моделей: `powershell -NoProfile -ExecutionPolicy Bypass -File scripts/check_project.ps1 -Models`. Он использует существующий visual_audit.py и локально установленные ресурсы Minecraft. Проверка рендера всё равно требует игры. Сборку Java и server_smoke.py выполнять только для соответствующего изменения; серверный прогон требует остановленного игрового сервера.

Рабочий цикл: посмотреть diff → подготовить только файлы одной задачи → проверки → небольшой коммит → записать результат автотеста и отдельно подтверждение игрока. Не использовать `git add .` для накопленных изменений без разбора. Старые накопленные правки не включать в коммит настройки инструментов.

origin: https://github.com/Pewdoloco/TLDB_Minecraft . Настройка remote не отправляет файлы. Push и публикация — отдельный шаг после проверки состава. Никакие новые GitHub Actions/облачные сервисы пока не подключены.

Игровые миры резервируются отдельно при согласованном сохранении/остановке сервера. Git и этот hook не являются резервной копией миров. Автоматические копии папок сборки и Restic сейчас не настроены.

Правило безопасности проекта: запрещено менять D:\Modding\Claude Workspace\The Long Dark Below. Release не изменять при разработке, тесты вести в существующей dev-инфраструктуре. Обновления клиента/сервера выполнять отдельно от этих быстрых проверок.

Серверные проверки TASK-0004 запускаются отдельно: [порядок и результаты](modules/server-regressions.md). Check Project.cmd и -Tests не запускают Minecraft. --suite возвращает fail при ERROR/FATAL, даже если все шесть нативных команд дали pass; прежняя BUG-0005 устранена и подтверждена новым чистым серверным прогоном.

Локальное профилирование TASK-0005 использует этот же запускатель с --profile-idle, отдельно от suite. [Команды, формат отчётов и пределы сравнения](modules/performance.md). Маленькие тесты profile_report/Java-читателя входят в -Tests, но не запускают сервер и не измеряют FPS.
