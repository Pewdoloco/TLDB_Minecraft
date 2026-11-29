# Контракты архитектуры и Dev Kits

Это факты текущего кода, не новые игровые требования. [Исходники](source-index.md), [все dev-функции](devkit-inventory.md), [граф](../CONTEXT_GRAPH.md).

## Сеть и сохранения

| Контракт | Владелец и границы | Проверка и восстановление |
| --- | --- | --- |
| TldbFixes.registerPayloads | optional registrar protocol 1, MAIN; RailwayControlPayload в сервер, VisualSessionPayload в клиент | смена протокола требует двух сторон/LAN, здесь не проводилась |
| railway_control | пустой payload; сервер проверяет живого не spectator пассажира Minecart, выводит локомотив и действие из руки, интервал 5 тиков | J/HUD и полный поезд TEST-0009; UUID-связи RailwayLinks не переименовывать без миграции |
| visual_session | подтверждает сохранение состояния сервером до движения камеры; клиент вызывает VisualChecks.confirmSession и MobArmorGlint.confirmSession | не удалять как косметический пакет; иначе нарушится обратимость сцены |
| tldb.visual_snapshot | PersistentData игрока: dimension, xyz, yaw/pitch, mode/flying, vehicle UUID, time, daylight/weather/spawning, rain/thunder и таймеры | VisualScenes сохраняет player data до подтверждения; restore при end/login/logout/stopping; fallback Overworld если dimension отсутствует; посадка только если транспорт жив и рядом. Аварийное убийство процесса не считается проверенным восстановлением |
| telepoints.dat | PointStore SavedData в overworld; список points, name/dim/xyz/yaw/pitch; имена без учёта регистра | точки переживают сохранение, BACK TelepointCommand — process-local и не гарантирует возврат после рестарта; OP permission 2 |
| tldb.modules | отсутствующий objective/score означает enabled; 0 выключает конкретный модуль | не глобальный сброс; существующие модификаторы автоматически не удаляются |
| unique/heart/depth | tldb.unique, tldb.hp, tldb.phial; tldb_heart_stashes; tldb.init_d и depth_hp/depth_dmg | владение/единицы — OBS-0012/0009; изменение ключей требует отдельного плана миграции сохранений, сейчас не выполняется |

## Сборочные входы и профили

build_fixes.py: жёсткий JDK21.0.12, server libraries, клиентские NeoForge/Minecraft/LWJGL libraries CurseForge, pinned mods; версия берётся из TOML. modsync: modpack/lock + mods_local, config и dev-overlay, datapacks в выбранный level-name. release.py: live config/defaultconfigs/options/resourcepack order, pinned/local JAR; dev-паки исключаются, известные config_dev заменяются/удаляются. Значит Git исходников не равен всем входам релиза.

Порядок воспроизведения на другой машине: установить только отдельно согласованные runtime/лаунчер; подготовить точные NeoForge/server/client libraries и локальные JAR с хешами; сверить пути с modpack и JDK сборщика; восстановить live-конфиги/defaultconfigs/options из отобранного снимка; запустить существующие проверки и сборку во временный output; затем проверить оба профиля. Это документированная процедура, не фактически выполненный clean bootstrap. Новые установки здесь не разрешались и не выполнялись.

Dev.on проверяет выбранный file/tldb_testkit, кэш 200 тиков. Все ветви dev-gating не доказаны. Для TASK-0013 убрать dev-паки/overlay существующей упаковкой, проверить отсутствие зависимости игровых механизмов и команд/диагностики от testkit, старт сервера/клиента, ресурсы, сохранение/перезапуск и LAN. До результата техническая OBS-0026 открыта.

## Безопасность сценариев

| Семейство | Условия | Очистка и предел |
| --- | --- | --- |
| server_smoke suite | существующий smoke_skel, preflight, свободный порт/lock, совпадающие JAR/датапаки | finally и recovery journal; свойства восстанавливаются байтами; основной мир только по метаданным; не хеш всего мира |
| build_houses/полигоны | зарезервированные координаты; посмотреть fill/границы до запуска | блоки остаются; clean не является полным откатом |
| visual/glint | testkit, один владелец, без Darkness/Night Vision перед началом | VisualScenes.end плюс клиентский stop; состояние/погода/режим восстанавливаются, блоки комнаты остаются |
| enderman_verify | настоящий игрок, dev, подготовленный пол | возврат через 100 тиков; управляемый вызов не доказывает естественную телепортацию |
| heart fast | только тестовый режим | снять ускорение после сцены; не принимать ускоренную детонацию за игровой баланс |
| native attributes | временные объекты в памяти | не добавляются в мир; сброс состояния/ServerStopping, не обнулять игровых мобов |

План технического продолжения, требующий отдельной авторизации: семантические поля/проверка графа в validate_docs с fixtures; автоматический контроль артефактов и dev-gating; clean bootstrap и Release runtime. AGENTS менять не требуется. Реализация валидатора/тестов/сборочных скриптов здесь запрещена; настоящие игровые прогоны не подменяются документированием.
