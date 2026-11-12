# The Long Dark Below — руководство хозяина сборки

Как собирать, обновлять и выпускать сборку самому. Журнал всех решений и проверок — `STATUS.md`,
идеи на потом — там же, раздел «Идеи на потом».

## Три копии сборки

| Где | Что это | Кто в неё пишет |
|---|---|---|
| `D:\Modding\Claude Workspace\The Long Dark Below` | **проект** — исходники, моды, конфиги, датапаки, скрипты (git) | ты (правки) |
| `D:\Games\curseforge\Instances\The Long Dark Below` и `D:\Modding\Servers\NeoForge\The Long Dark Below` | **рабочие** клиент и сервер, dev-режим, тестовые миры | `modsync.py deploy` |
| `D:\Modding\Releases\The Long Dark Below` | **релиз**: `server\` — настоящий сервер с настоящим миром, `The Long Dark Below <версия>.zip` — архив для друга | `release.py` |

Рабочая копия — полигон: тестовый датапак `tldb_testkit`, командные блоки, отладочные строки.
Релиз — без этого всего. Скрипты релиза рабочую копию не трогают, и наоборот.

## Команды (из папки проекта, Git Bash или PowerShell)

Перед раскладкой и тестами **закрыть игру и сервер** — раскладка поверх запущенной Java ломает файлы.

```
python -I scripts/build_fixes.py          # собрать наши моды (tldb_fixes, telepoint) → mods_local/
python -I scripts/modsync.py deploy       # разложить в рабочие клиент и сервер
python -I scripts/modsync.py status       # сверить моды клиента/сервера со списком
python -I scripts/release.py all          # обновить релизный сервер и пересобрать архив для друга
python -I scripts/release.py server       # только сервер
python -I scripts/release.py client       # только архив
python -I scripts/server_smoke.py --level smoke_x --wait 10   # быстрый запуск рабочего сервера на временном мире
python -I scripts/server_smoke.py --server "D:/Modding/Releases/The Long Dark Below/server" --level smoke_x --wait 10
```

После `server_smoke` с `--level` временный мир остаётся папкой `smoke_x` рядом с сервером — её можно удалить.

## Обычный цикл изменения

1. Правка (конфиг в `config/`, датапак в `datapacks/tldb_core`, код в `fixes/`).
2. Если менялся код — поднять версию в `fixes/src/main/resources/META-INF/neoforge.mods.toml` и `build_fixes.py`.
3. `modsync.py deploy` → проверить на рабочем сервере (тестовые функции `/function tldb_testkit:…`).
4. Работает — поднять `"version"` в `modpack.json` (имя архива для друга) и `release.py all`.
5. Остановить релизный сервер до шага 4, запустить после. Другу — новый архив (моды у всех должны совпадать).
6. `git add -A && git commit -m "…"` — чтобы можно было откатиться.

## Релизный сервер

- Запуск: `D:\Modding\Releases\The Long Dark Below\server\run.bat`. Мир `world` создаётся при первом запуске.
- Хочешь своё зерно мира — до первого запуска впиши `level-seed=` в `server.properties`.
- Прогенерировать мир заранее (меньше лагов в игре), в консоли сервера:
  `chunky center 0 0`, `chunky radius 3000`, `chunky start` (~2 ч; 5000 — ~5–6 ч). Прервать: `chunky pause`.
- Оператор: `op <ник>` в консоли. Командные блоки выключены (`enable-command-block=false`).
- Друг подключается по твоему адресу: в одной сети — локальный IP компьютера, через интернет — внешний IP
  с пробросом порта 25565 (или Radmin VPN / ZeroTier / playit.gg).

### Можно ли добавлять механики в существующий мир

Да, почти всё: код наших модов, лут, рецепты, настройки модов, датапаки — применяются к миру при следующем
запуске после `release.py server`. Нераскрытые сундуки берут лут по новым правилам (лут бросается при открытии).

Исключения:
- **Генерация мира** (новые структуры, тайники, руды, расстановка останков, биомы) — только в ещё не
  созданных чанках. Уже прогенерированное (в том числе Chunky) останется по-старому. Поэтому Chunky не
  стоит гонять на огромный радиус, если ещё планируешь менять генерацию.
- **Удаление мода** с блоками/предметами — эти блоки и предметы из мира исчезнут. Перед удалением — копия мира.
- Новый мир нужен только при крупной смене генерации (новые биомы/рельеф).

Перед каждым обновлением — копия папки `world` (просто скопировать при остановленном сервере).

## Где подкручивать числа

Код: `fixes/src/main/java/pewdoloco/tldb/`, после правки — шаги 2–4 цикла.

| Что | Файл | Значение |
|---|---|---|
| Крепкая порода: начало и дно | `DeepRock.java` | `TOP = 40`, `BOTTOM = -64`; множители на дне — `floor()` |
| Кирка мастера: бонус на дне / штраф наверху | `DeepRock.java` | `PICK_DEEP = 1.25`, `PICK_SURFACE = 0.4` |
| Сланец без алмаза | `DeepRock.java` | `SLATE = 0.6` |
| Инструменты в Незере | `WorldTier.java` | `netherDig()`: алмаз 0.5, железо 0.4, камень/дерево 0.3 |
| Незерская порода | `WorldTier.java` | `NETHER_ROCK = 0.4` |
| Золото в Незере изнашивается в N раз медленнее | `WorldTier.java` | `GOLD_WEAR = 3` |
| Дерево сгорает в руке в Незере (тики, 20 = 1 с) | `WorldTier.java` | `WOOD_BURN = 60` |
| Предел зачарований | `EnchantCap.java` | `MAX = 3` |
| Доля шахтёров в глубине | `mixin/MinerDepthChanceMixin.java` | `TLDB_DEEP_CHANCE = 0.30` |

Конфиги модов — `config/` проекта (без пересборки, только `deploy`/`release.py`):
- Door Knocker — `config/doorknocker-common.toml` (шанс открыть дверь/люк).
- Появление мобов, группы криперов — `config/incontrol/spawn.json`, `spawner.json`.
- Cave Dweller — `config/cave_dweller/server_config.toml`.

Если игра сама переписала конфиг в рабочем клиенте/сервере, `deploy` предупредит `!!` и не тронет файл;
забрать изменения в проект: `python -I scripts/modsync.py pull client <путь>`.

## Если что-то сломалось

- Сервер не стартует → `server\logs\latest.log`, искать `ERROR` и `Exception`; `crash-reports\`.
- Ошибки `h-nigh … creeper_overhaul` и `dungeons_arise` при запуске — старые, безвредные (чужие датапаки
  ссылаются на отсутствующий мод).
- Откатить последнюю правку: `git log --oneline` → `git checkout <коммит> -- <файл>` → пересобрать.
- Модуль «Детонация Сердец» выключается без пересборки: `/scoreboard players set #heart_detonation tldb.modules 0`.
- Отладочные команды в релизе (только операторы): `/function tldb:debug/dweller_watch`, `…/miners_watch`.

## Перед тем как отправлять другу

- Архив: `D:\Modding\Releases\The Long Dark Below\The Long Dark Below <версия>.zip` (~230 МБ) + `Как установить.txt`.
  Отправлять через облако (Google Диск, Яндекс Диск) — в мессенджеры может не влезть.
- Внутри платные/закрытые (ARR) моды и ресурс-паки — архив только для своих, не выкладывать публично.
