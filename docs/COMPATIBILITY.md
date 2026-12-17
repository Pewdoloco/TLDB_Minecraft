# Совместимость инструментов и профилей

Актуальное дополнение17декабря2026: TASK-0038 / TEST-0044 завершили permanent Development rollout HRTF+HUSH31c6 и адресный smoke, результаты и ограничения — [модуль](modules/audio-and-hearing.md#постоянная-development-установка--текущий-этап). Все3установленныеJAR уже31c6, старые записи оcanonicalC отражают предыдущиеэтапы. Full TEST-0043 остаётсяblocked толькоMP; полныйRelease отдельно. Finalreview текущегоразвёртыванияscopedPASS.

TASK-0037 / OBS-0045/0046/0047: одиночные HRTF/occlusion/ambient/Ear/ATS приняты в проверенном объёме client31c6 + serverC; новый audio-closure exactrestored, canonical C3. Полный TEST-0043 blocked только двухигровыми сценариями, финальный factual/doc gate scopedPASS. OFF human положителен только в тихом повторе; первый bell-микс не принят, несовместимость из него не установлена. Hardware/форматы/полная Release-приёмка остаются ограничениями, permanent rollout не выполнялся. [Матрица и границы](modules/audio-and-hearing.md#obs-0047). Нижние temporaryactive-описания — история.

TASK-0030/TEST-0037: текущая Development — C aa858968…58f7e в mods_local/client/server. Ровно3JAR заменены без пересборки, остальные payload/ATS JAR/config/helper/tag и4parasiteфункции прежние. Installed22scopedPASS подтвердил dry/обе руки/запрещённый и разрешённый свет/mixed/серебро/границы/Dev=false; точный native dry parity сохраняет основание TEST-0036. OBS-0038 исправляет трактовку1.3: это environmental mismatch config, не универсальная водная формула. Совместимость COMP-0006/0007 остаётся limited для прежних непроверенных веток/погоды/natural threshold/Release/LAN. [Установка и ограничения](modules/underwater-ats-fix.md#исполнение-task-0030--test-0037-16-декабря-2026). Ниже canonical66db/не deployed относятся к предшествующим этапам.

TASK-0029/TEST-0036: BUG-0024 исправлен в собственном common mixin (ATS JAR/config/helper/tag прежние). Native B0/C106×3 подтвердил dry29/unaffectedwet22/P48bitparity и7исправленных wetH;8weather-строк I по активации. Клиент/dedicated/Dev=false проверены; полная Release/LAN/новые версии ATS не принимались. Canonical66db восстановлена и пока сохраняет BUG-0024 до отдельной постоянной установки. [Контракт и доказательства](modules/underwater-ats-fix.md).

TASK-0026 done / TEST-0034: текущая Development66db/IM/EAI/ATS дала4scopedPASS естественного automatic anti-cheese (два отрицательных контроля и два переноса настоящего игрока). Конфиги/версии/JAR/механики не менялись, exactrestore/сохранность выполнены; финальноеcleanupreview принято без блокеров. COMP-0006 limited сохраняется: исходный BUG-0008/точное event46-render/звук/частота/LAN/Release не закрыты. [Границы](modules/enderman-natural.md).

TASK-0025 / TEST-0033 проверил текущую композицию IM/EAI/ATS, защиту и урон в конечной Development-матрице: 141 PASS и 1 INCONCLUSIVE из142. Неподтверждённая строка E_rider_avoid1shoot1_post и исторический BUG-0007 остаются открытыми ограничениями. Исходники, версии, конфиги и постоянная установка66db не менялись; тестовый мир восстановлен. COMP-0006 сохраняет status limited: матрица не подтверждает LAN/Release и не заменяет проверку естественных вероятностей. [Доказательства и границы](modules/combat-matrix.md).

Текущее Development-состояние после TASK-0024: candidate66db постоянно установлен в трёх точках, attach/check согласованы в world/smoke_skel. Адресный TEST-0032 подтвердил parasite7false/Ownerguard/ordinary7true с настоящим clientjoin; прежние полные TEST-0031 и границы COMP-0006 сохраняются. [Установка и ограничения](modules/cats-and-creepers.md#постоянное-development-развёртывание-task-0024--test-0032). Следующий абзац описывает историческое восстановление ce13 до этого rollout.

TASK-0022 / DEC-0012: TEST-0031 PASS4декабря2026 на candidate66db:45server/компонентные проверки и15client, включая восстановление камеры/управления и звук/модель внутри полных окон. BUG-0016/0018/0019 verified в этом объёме; исходный TEST-0030 FAIL сохранён. LAN/Release отложены; natural/broad combat и OBS-0033 runtime-атрибуция не заявлены. Client/server/source JAR вновьce13, постоянного rollout нет. [Итог и границы доказательств](modules/cats-and-creepers.md#закрытие-test-0031-4-декабря-2026).

Это проверенные границы QA, не полный повтор MODLIST. Прочие межмодовые связи сохраняются в истории и исходниках; неизвестное отмечается явно.


### COMP-0001

- Status: supported
- Source: modpack.json, META-INF и первоначальный аудит OBS-0002/OBS-0003.
- Components: инфраструктура QA
- Related: none

Исторические связи происхождения (не обязательные зависимости): TASK-0001.
- Versions: Minecraft 1.21.1; NeoForge 21.1.259; JDK 21.0.12; tldb_fixes 1.43.17; telepoint 1.0.0
- Constraint: В PATH Java 17; сборка использует явно выбранную 21. Игровой запуск в этом этапе не повторяется.



### COMP-0002

- Status: supported
- Source: TASK-0003; официальная документация в ENVIRONMENT.
- Components: инфраструктура QA
- Related: none

Исторические связи происхождения (не обязательные зависимости): TASK-0003.
- Versions: Python 3.14.6; pre-commit 4.7.0; Git 2.55.0.windows.2
- Constraint: Проверено на Windows x64/Python 3.14.6: .venv, lock с хешами, validate-config, pip check, ручная стадия и настоящий hook (TEST-0013). Core.hooksPath=.githooks сохранён, install не выполняется. Иные ОС/версии этим platform-specific lock не проверены.



### COMP-0003

- Status: limited
- Source: OBS-0004; существующий серверный latest.log.
- Components: инфраструктура QA
- Related: none

Исторические связи происхождения (не обязательные зависимости): TASK-0001.
- Versions: Spark 1.10.124 NeoForge; Windows11/amd64; Java 21
- Constraint: Серверный Java sampler подтверждён, async engine на Windows недоступен. Локальный экспорт/чтение и A/A трёх idle-профилей уже прошли; бой/FPS/настоящее изменение A/B этим не проверены. Точные команды версии и ограничения в modules/performance.md.



### COMP-0004

- Status: limited
- Source: OBS-0004; проверенный bytecode GameTestHooks и официальные docs.
- Components: инфраструктура QA
- Related: none

Исторические связи происхождения (не обязательные зависимости): TASK-0001.
- Versions: NeoForge GameTest API 21.1.259; текущий production launch
- Constraint: API присутствует, но production его отключает. JUnit и Gradle в минимальном этапе не внедряются.



### COMP-0010

- Status: limited
- Source: TASK-0037 / TEST-0043, BUG-0027 / OBS-0043; исходники и bytecode Library/SPR, нативные пробы и клиентское меню 16 декабря 2026.
- Components: Minecraft OpenAL HRTF; AudioDeviceWatchMixin; Sound Physics Remastered LibraryMixin
- Related: TASK-0037, TEST-0043, BUG-0027, OBS-0043, DEC-0014, INV-0006, INV-0009
- Versions: Minecraft 1.21.1 / NeoForge 21.1.259; LWJGL 3.3.3 / OpenAL Soft 1.23.1; Sound Physics Remastered 1.5.1; tldb_fixes 1.43.17 Development31c6832d…f1843 после TASK-0038
- Constraint: HRTF request передаётся при создании контекста с сохранением limiter/aux sends. Проверка поддержки кешируется до выделения атрибутов: SPR освобождает свой stack frame до native call, поэтому даже LWJGL query перед heap-копией может повредить его буфер. Java-harness проверил оба порядка реальных callbacks и alias; live FiiO подтвердил Mixin/startup/on-off-on, sourcefix принят независимо. Canonical C/settings восстановлены. OBS-0044 подтвердил выбранные single-client сценарии Уха/VOICE и выявил initial-play HUSH bypass. Последующий BUG-0028 source/candidate fix по DEC-0015 прошёл адресные component/livePRE-POST проверки: VOICE/MASTER исключения сохранены, один float hook без SoundInstance doublefactor. Одиночные human HRTF/Ear и выбранные ATS/occlusion/ambient сценарии затем приняты в OBS-0045/0046/0047. Полный TEST-0043 blocked только реальной двухигровой частью; исходный FAIL сохранён, последующая TASK-0038 установила оба аудиофикса постоянно31c6 и выполнила адресный TEST-0044; final review scopedPASS. Другие устройства/форматы/полная Release-приёмка остаются ограничениями либо отдельными работами. [Подробности и отклонённые варианты](modules/audio-and-hearing.md).

### COMP-0005

- Status: limited
- Source: Локальный byte-level аудит оригинала и runtime TEST-0014 после исправления.
- Components: Attract to Sound physical sides
- Related: BUG-0005, TEST-0017, TEST-0018

Исторические связи происхождения (не обязательные зависимости): TASK-0007, BUG-0005, TEST-0017, TEST-0018.
- Versions: Soundattract 6.3.8d + TLDB sidefix; NeoForge 21.1.259/Minecraft 1.21.1.
- Constraint: Dedicated server проверен: ERROR/FATAL=0. Все class/resource payload прежние, на клиенте сохраняется прежний порядок 15 регистраций. Рабочий physical client через CurseForge дошёл до главного меню, все шесть target-классов загружены без ошибок Attract to Sound. Новая сцена звука/экипировки в игровом мире пока не пройдена; полный TEST-0018 остаётся planned.


### COMP-0006

- Status: limited
- Source: Текущие mods.lock.json, исходники адаптеров и сохранённые результаты; TASK-0016, contracts-and-devkits.md.
- Components: enhanced-ai, improved-mobs, attract-to-sound
- Related: OBS-0010, TEST-0007, TEST-0027, TEST-0030, BUG-0007, BUG-0008, BUG-0013, BUG-0015, BUG-0016, BUG-0018, BUG-0019
- Versions: enhanced-ai 4.2.4.0; improved-mobs 1.21.1-1.16.0.b-neoforge; attract-to-sound 6.3.8d
- Constraint: IM атрибуты/экипировка, EAI память/копка/лидерство, ATS слух/скрытность; MinerTool восстанавливает кирку вместо щита. Не менять один слой без остальных. TEST-0027 выявил BUG-0013/0015; TASK-0020 исправил pose только Cave Dweller, TEST-0028 дал30+4 PASS/native19 при неизменных Brain/Miner/Bypass/EAI/blacklist. Это не проверка всей связки в естественной игре/LAN/Release, статус limited сохранён.

TEST-0030 выявил несовпадение namespace parasite overrides с установленными EAI/InsaneLib (BUG-0016), пропуск защиты реальной приручённой Cat (BUG-0018) и ERROR Hardcore Revival после player torn (BUG-0019). Успешные серверные кошачьи циклы не доказывают совместимость этих исключений; [раздельные результаты и ограничения](modules/cats-and-creepers.md#итог-и-границы-доказательств). На исходном этапе TEST-0030 правки совместимости не выполнялись; последующий согласованный DEC-0012 и ограниченный результат TEST-0031 описаны в начале этого документа.


### COMP-0007

- Status: limited
- Source: Текущие mods.lock.json, исходники адаптеров и сохранённые результаты; TASK-0016, contracts-and-devkits.md.
- Components: simple-diving-gear, hardcore-torches, lambdynamiclights, iris
- Related: INV-0003, INV-0008, INV-0009, TEST-0005, TEST-0006
- Versions: simple-diving-gear 10.0.0; hardcore-torches 1.21.0-2.7; lambdynamiclights 4.8.11+1.21.1; iris 1.8.14-beta.1+1.21.1-neoforge
- Constraint: Серверный dynlight и оба клиентских фильтра используют воду у глаз; максимум допустимого света двух рук, фонари 15/10. Нативные PASS не доказывают рендер.

TASK-0028/TEST-0035: native57 и scoped render25 без/с LowWater проверены, physical serverlight=score−3 (12/7 для15/10). Совместимость с ATS остаётся limited: BUG-0024, direct BlockItem emission обходит подводный фильтр при расчёте range. LowWater FadingDepths patchmissing/legacydeferred предупреждения, другие shaders/oldHandLight/LAN/Release не закрыты. [Доказательства и восстановление](modules/underwater-light.md); COMP-0006.


### COMP-0008

- Status: limited
- Source: Текущие mods.lock.json, исходники адаптеров и сохранённые результаты; TASK-0016, contracts-and-devkits.md.
- Components: поезд; HUD; сеть
- Related: INV-0009, INV-0006, TEST-0009
- Versions: tldb_fixes 1.43.17; Minecraft 1.21.1 / NeoForge 21.1.259; обе стороны
- Constraint: Сцепки/локомотив/таран/броня — сервер; J и HUD — клиент. Сервер выводит действие из руки и места игрока, ограничение 5 тиков. TASK-0036 / TEST-0042 подтвердил ограниченный полный рейс четырёх вагонов с пассажиром/грузом, J/HUD, бронёй/мобами, restart/fullunload; см. OBS-0042 и modules/railway-journey.md. Дополнительная missing-cart проба INCONCLUSIVE: нетикающий rear ещё зарегистрирован. LAN двух реальных игроков/Release не проверены; протокол и код не менялись.


### COMP-0009

- Status: limited
- Source: Текущие mods.lock.json, исходники адаптеров и сохранённые результаты; TASK-0016, contracts-and-devkits.md.
- Components: iris, sodium, more-darkness
- Related: INV-0008, INV-0003, INV-0009, BUG-0004
- Versions: iris 1.8.14-beta.1+1.21.1-neoforge; sodium mc1.21.1-0.8.13-neoforge; more-darkness 2.0.1+1.21.1+neoforge
- Constraint: Мост/кэш ограничены точной парой Iris/Sodium в коде; флаг disableWithShaders не доказывает отключение расчёта More Darkness. Проверить поверхность, воду, луну, свет и frametime, не один кадр.
