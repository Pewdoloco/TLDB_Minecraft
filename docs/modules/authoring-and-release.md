# Разработка, Dev Kits и Release

### OBS-0017

- Status: confirmed
- Source: modpack.json, scripts/build_fixes.py/modsync.py/release.py/server_smoke.py, Dev.java; ENVIRONMENT/WORKFLOW; Git checkpoint и текущие JAR-хеши.
- Components: рабочие папки, сборка, Dev Kits, развёртывание, воспроизводимость
- Related: INV-0006, COMP-0001, COMP-0002, COMP-0004

Исторические связи происхождения (не обязательные зависимости): INV-0001, INV-0002, INV-0006, TASK-0008, TASK-0013, TEST-0018.
- Fact: Development и Release используют один исходный проект. Тесткит подмешивается развёртыванием и runtime-gating; новый полноценный Release-прогон без него ещё не выполнен.
- Evidence: Dev.on проверяет выбранный file/tldb_testkit с кэшем 200 тиков; release исключает datapacks/dev и config_dev. В common tldb_fixes остаются некоторые dev-классы, поэтому наличие Dev.on не доказывает полное разделение каждой ветви.

## Папки и артефакты

Канонический Git-корень: D:\Modding\Codex Workspace\The Long Dark Below. Сервер: D:\Modding\Codex Workspace\Server\NeoForge\The Long Dark Below. Клиент: D:\Games\curseforge\Instances\The Long Dark Below, запускается через подтверждённую верхнюю карточку CurseForge с 1.21.1. Путь D:\Modding\Codex Workspace\TheLongDarkBelow_TLDB_project был отдельной папкой с правилами, не новой исходной сборкой. D:\Modding\Claude Workspace\The Long Dark Below защищён от изменений. Realease — намеренное фактическое написание каталога; не переименовывать и не синхронизировать его автоматически во время разработки.

Minecraft 1.21.1, NeoForge 21.1.259, tldb_fixes 1.43.17, telepoint 1.0.0. Основная сборочная Java — C:/Program Files/Java/jdk-21.0.12/bin/java.exe; PATH-java 17 — другой инструмент. Последний подтверждённый запуск CurseForge использовал его Java 21.0.13.1, не системную. Python 3.14.6 и локальная .venv/pre-commit 4.7.0 уже есть. Gradle/JUnit/GameTest/Spec Kit/Restic/облачный CI дополнительно не внедрены; подробные версии/ограничения — ENVIRONMENT. Поддержку JUnit/GameTest не путать с фактической интеграцией: NeoForge production отключает GameTest.

Исходные моды скачиваются по modpack.json/mods.lock.json; modules и explicit side делят клиент/сервер. mods_local содержит tldb_fixes, telepoint, предоставленный пользователем Why Creepers Fear Cats 1.0.1 и soundattract override; mods_local/client — Munch. Число установленных JAR при этой сверке: сервер 74, клиент 107; это стороны одного проекта, не ошибка равенства количества файлов. Не смешивать число JAR, внутренних mod IDs, число записей download lock и число всех client mods на экране.

SHA256 tldb_fixes совпал в source/server/client: `8b86d126abd621f4adb2173d61d9981949b10d940ead8abf5beceada050e332b`. Soundattract override во всех трёх: `35d2d75b6cdc5804ec56b51b1622b8110023750fcc6767ce791483c20564d311`; официальный оригинал download cache намеренно другой. Why Creepers Fear Cats: `a2d3abd53f835d999cd35c0f38dc0e6092cc0f24a3f7f19deaf9113c2d6321b2`; это пользовательский предоставленный JAR, не доказательство публичного официального выпуска под NeoForge. Не удалять его, повторяя устаревший вывод о Forge-only.

## Существующие точки входа

| Назначение | Где и как устроено |
| --- | --- |
| Быстрый ручной контроль | Check Project.cmd → scripts/check_project.ps1 → синтаксис + validate_docs.py |
| Полный контроль инструментов | check_project.ps1 -Tests, локальный pre-commit manual; Minecraft не запускается |
| Git hook | core.hooksPath=.githooks, единственный hook → -Hook → local pre_commit → -Staged; не выполнять pre-commit install повторно |
| Сборка Java | scripts/build_fixes.py использует существующий javac21, серверные/клиентские библиотеки; fixes и telepoint, без Gradle |
| Синхронизация | modsync.py; явный side, local JAR имеет приоритет; deploy затрагивает конфиги/датапаки, не равен копированию одного JAR |
| Нативные регрессии | server_smoke.py --suite, только существующий smoke_skel; [безопасность/восстановление](server-regressions.md) |
| Профилирование | --profile-idle и [локальный reader](performance.md), без upload |
| Генераторы | gen_uniques, gen_fallen_loot, gen_mountain_heart, gen_cave_camp, gen_testkit, gen_textures, gen_ambient_fix; результат генератора сверять с исходником перед повторным запуском |
| Локализация | i18n_scan.py/i18n_merge.py/rune_codex.py, resourcepack/tldb_ru; полноценная русификация после фиксации состава |
| Диагностика зависания | capture_client_hang.ps1; CurseForge @argfile требует user.dir/главного класса через ограниченный jcmd, не печатать токены/полные свойства; CrashAssistant уже установлен |
| Упаковка | release.py с согласованным --output, server/client/all; не запускать ради документации |

Dev=true добавляет config_dev поверх config и datapacks/dev/tldb_testkit. Функции v11 используют существующий полигон; clean удаляет только помеченные сущности/расходники, unload снимает загрузку/диагностику, но блоки и созданные предметы сцены могут остаться. Отсутствие результата на creative/неподходящей высоте не доказывает игровой баг. Сначала проверять режим, высоту, видимость, естественный spawn против summon, признаки лидера/IM и включённый модуль. Не создавать новую сборку/мир ради каждого теста.

Release исключает dev packs, снимает config_dev overlays и использует основные датапаки/vendor-пакеты; local override-моды должны сохраниться. Dev-команды в общем JAR закрыты не везде доказанным gating: проверить профиль без testkit, diagnostics, worldgen/resource load, LAN и клиент после упаковки. Исторический комплект The Long Dark Below 1.1 — прежний выпуск; не называть его 1.43.17 после одной работы с source. Release здесь не пересобирался.

## Продолжение в нескольких диалогах

Новый диалог читает AGENTS → PROJECT/PROGRESS/INVARIANTS/HANDOFF → подходящие module и связанные IDs; полный STATUS остаётся справочником. Перед самостоятельной задачей сверить AGENTS hash и рабочий Git, а не считать, что другой чат уже всё сохранил. Выделить один TASK, границы файлов и критерий; после этапа внести проверенный результат и нерешённое в HANDOFF. Прямое новое указание пользователя имеет приоритет над старой очередью.

Документы общие, но автоматического обмена памятью/блокировки файлов между независимыми чатами не настроено. При одновременной работе сначала согласовать разные задачи/файлы; не запускать два server_smoke на одном сервере, не делать конкурентные deploy/config edits, не стирать незакоммиченные правки. Git-ветка/worktree — возможный инструмент изоляции исходников после проверки условий, не разрешение плодить полные сборки/копии миров. Текущий запрос не требует создания новых чатов, веток или агентов.

Коммит/индекс/push — отдельное разрешение. Перед редактированием STATUS Git сам не сохраняет его прошлую редакцию; только имеющийся commit даёт историческую версию. Сохранения/бэкапы не обеспечиваются Git и pre-commit. Перед опасным водным/генерационным экспериментом нужен согласованный сохранённый мир и проверяемый путь восстановления; Restic пока идея, не установленная защита.
