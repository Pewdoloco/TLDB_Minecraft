# Принятые решения

История существенных решений, основания и область действия. Заменённые записи сохраняются с ReplacedBy и причиной.

### DEC-0015

- Status: accepted
- Source: Прямое поручение пользователя исправить BUG-0028 в TASK-0037 с исключениями VOICE/MASTER, без двойного приглушения, с независимым review и адресным TEST-0043.
- Components: client.DeepEarHushMixin; SoundEngine.play и calculateVolume overloads
- Related: TASK-0037, TEST-0043, BUG-0028, OBS-0044, COMP-0010, INV-0006, INV-0009
- Decision: Один client-only Inject RETURN/require1 в calculateVolume(float,SoundSource). Старый hook calculateVolume(SoundInstance) удалён. Сохранить MAIN-only идентификацию по custom_data tldb_unique=deep_ear, исключения VOICE/MASTER и ранний выход без игрока/предмета. Умножать уже рассчитанный vanilla return после clamp на прежние0.15, не менять входную громкость или пользовательские уровни. Каждое обновление вычисляется из свежей громкости; SoundInstance делегирует общей перегрузке ровно один раз. Не добавлять второй hook, накопительный множитель, состояние/caching или зависимости от Dev Kit.
- Reason: Initial-play обходит SoundInstance overload, но прямо вызывает float overload; оба пути сходятся в одной точке. Масштабирование входа до clamp изменило бы прежнюю семантику звуков с volume>1; второй hook дал бы0.15². Соседний установленный SPR SoundSystemMixin не перехватывает эту перегрузку. Данные мира/loot/AI/сеть/сервер/конфиги не меняются; дополнительная проверка предмета на старте звука не объявляется оптимизацией производительности. Code review PASS, compile/component и реальный клиент проверены отдельно; permanent C пока не обновлён. [Результаты и ограничения](modules/audio-and-hearing.md#исправление-bug-0028--адресная-регрессия).

### DEC-0014

- Status: accepted
- Source: Принятый пользователем план TASK-0037 / TEST-0043; BUG-0027/OBS-0043 и независимая проверка текущего кандидатного diff.
- Components: AudioDeviceWatchMixin; Library.init alcCreateContext arguments; SPR LibraryMixin
- Related: TASK-0037, TEST-0043, BUG-0027, OBS-0043, INV-0006, INV-0009
- Decision: Узкий client-only ModifyArgs на единственном alcCreateContext в Library.init, require1. Поддержку extension/NUM>0 кешировать после Library.setHrtf (отдельный require1) ДОcalloc/SPRbuffer, присваивая cache при каждом init. В ModifyArgs доheapcopy запрещены сами LWJGLquery wrappers, использующие MemoryStack. Передать фактический пользовательский requested в HRTF-пару контекста; сохранить остальные пары/ID/лимитер/aux/позицию. Весь вход сначала копировать в heap, затем выделять output в живом vanilla MemoryStack frame; обработать первый terminator, existing/duplicate HRTF, null/malformed без изменения оригинального вызова. RETURN AudioDiagnostics продолжает читать фактическое состояние; defaults/драйвер/OS/VOICE/ATS не менять.
- Reason: Причина — потеря HRTF при createContext, не отсутствие поддержки FiiO. Кандидат повторного vanilla setHrtf после контекста отклонён по V3 limiter1→0. ДобавлениеHRTF вcontext V4 сохраняет limiter1/aux4 на3devices. SPR освобождает свой временный stack frame доnativecall; первый ModifyArgs с queryguard доheapcopy дал Missingtermination в Javaharness и тоже отклонён. Кеширование выше формированияbuffer устранило это:187Javachecks/18nativecontexts/обаorders с реальнымalias PASS. LiveC FiiOtrue/false противcandidate true/true→false/false→true/true и независимыйReviewer подтвердили sourcefix; приняты обеrequire1/Mixincaptureточки, scopedcleanup. Permanentrollout отдельно не выполнен, C/settings возвращены; полныйзвук/TEST43/Release не приняты. [Подробности](modules/audio-and-hearing.md).

### DEC-0013

- Status: accepted
- Source: План TASK-0029 по прямому запросу пользователя; BUG-0024/TEST-0035 и актуальный bytecode ATS6.3.8d с LocalVariableTable.
- Components: ATS Player-range overload; UnderwaterHandLight; MixinExtras WrapOperation/Local; fixes common mixins
- Related: TASK-0029, TEST-0036, BUG-0024, DEC-0004, COMP-0006, COMP-0007, INV-0003, INV-0006, INV-0008
- Decision: Обернуть единственный call-site BlockState.getLightEmission(BlockGetter,BlockPos)I внутри getRealisticStealthDetectionRange(Player,Mob,Level)D. Для фактически перебираемого ItemStack под водой у глаз и вне существующего underwater_hand_lights возвращать0; иначе делегировать исходной операции ровно один раз. Сохранять сам цикл обеих рук/max и весь остальной метод. Требовать единственную корректную точку/Local capture при фактической Mixin-трансформации; не подменять итоговый range и не патчить ATS архив.
- Reason: Причина локализована в прямом чтении BlockItem emission, а не в коэффициентах итоговой дальности. В актуальном bytecode это одна инструкция1136 в цикле, выполняющаяся до2раз; локальный ItemStack s существует вslot16 на1090..1149, в этой точке единственный живой ItemStack. Узкая обёртка сохраняет прочие факторы и DEC-0004 physical-side override. TASK-0029 реализовал это решение; TEST-0036 подтвердил реальную трансформацию/capture на dedicated и клиенте, dry/unaffected parity и независимость от Dev Kit. Постоянная установка/полный Release отдельно. [Подробности и отклонённые подходы](modules/underwater-ats-fix.md).

### DEC-0012

- Status: accepted
- Source: TASK-0022: пользователь2декабря2026 явно согласовал исправления BUG-0016/0018/0019 и TEST-0031, без ослабления критериев; annotation cbe426fb-00e9-4c13-bb95-f5c2c0f30e1a.
- Components: Parasite overrides/eligibility; EAI join callbacks; CatFear/Hardcore Revival
- Related: TASK-0022, TEST-0031, BUG-0016, BUG-0018, BUG-0019, COMP-0006
- Decision: Сеять семь effective EAI false-ключей в summon и HIGHEST server-join только для tldb.parasite перед NORMAL EAI callbacks; дополнять ранний Tame guard проверкой Owner; оборачивать только три player-call-site CatFear с HR-KO guards, сохраняя исходные вызовы для не-KO и post-torn cleanup. QA-наблюдатель read-only/Dev-gated, отдельный client patch не вводится. Баланс/шансы/HR-конфиги/таймеры не меняются.
- Reason: Причины подтверждены primary bytecode/NBT: неверный namespace+поздняя запись не обновляли cached callbacks, Cat/Parrot сохраняют Owner, живой HR-KO ошибочно выбирался повторно. TEST-0031 завершён4декабря2026:45server/компоненты и15client с camera/input/audio-render в прежних окнах; ограничения LAN/Release/natural/broad combat сохранены. [Итог и границы доказательств](modules/cats-and-creepers.md#закрытие-test-0031-4-декабря-2026).

### DEC-0011

- Status: accepted
- Source: TASK-0020: пользователь30ноября2026 явно согласовал предложение исправлений и TEST-0028; exact upstream JAR/baseline trace и результаты фиксированного прогона.
- Components: Cave Dweller posture; собственный адаптер; существующий synchronized movement state
- Related: TASK-0020, TEST-0028, BUG-0013, BUG-0015, DEC-0009, COMP-0006
- Decision: Исправлять физический выбор позы и небезопасное расширение только адаптером Cave Dweller; сохранить исходные размеры, synced field, SPOTTED, таймеры/EAI/fortified/баланс. Отложенный безопасный reset — transient-only, с заменой новым запросом и retry без path; детали/границы — [пилот](modules/dweller-pilot.md#предлагаемые-изменения-после-согласования).
- Reason: Upstream partial-shape→gap0→STANDING подтверждён реальными причинными трассами; увеличение окна/FLEE или ослабление collision guard не исправляет причину. TEST-0028 подтвердил30+4/native19, исходный TEST-0027 и непроведённые сценарии не переоцениваются.

### DEC-0001

- Status: accepted
- Source: Первоначальный аудит и план от 2026-11-28; исторические материалы ниже. Первичный источник: codex_clean.jsonl, строка 209; паспорт и timestamp — SOURCES.md.
- Components: организация проекта
- Related: OBS-0001
- Decision: Разработка в существующем The Long Dark Below, без копирования сборки.
- Reason: Пользователь явно выбрал существующий Git-репозиторий.

#### Исторические материалы до внедрения

- Статус: accepted.
- Решение: единственный корень разработки — существующий `D:\Modding\Codex Workspace\The Long Dark Below`.
- Основание: пользователь выбрал этот вариант в ответе на уточнение 28 ноября. Правила и документы аудита размещать здесь без копирования сборки.
- Проверка: Git/исходники здесь обнаружены; AGENTS.md скопирован побайтно, исходник сохранён. См. [OBS-0001](ENVIRONMENT.md#obs-0001).


### DEC-0002

- Status: accepted
- Source: Явное сообщение пользователя 2026-11-28: утверждаю начало с оформления документации и структурного валидатора. Первичный источник: codex_clean.jsonl, строка 228; паспорт и timestamp — SOURCES.md.
- Components: docs; scripts; локальный pre-commit
- Related: INV-0001

Исторические связи происхождения (не обязательные зависимости): TASK-0002, TASK-0003, INV-0001.
- Decision: Выполнить первый этап плана без игровых изменений.
- Reason: Аудит завершён; существующие механизмы переиспользуются, установки только локальные.



### DEC-0003

- Status: accepted
- Source: Явное сообщение пользователя: переходи к следующему этапу после завершения TASK-0002/TASK-0003. Первичный источник: codex_clean.jsonl, строка 268; паспорт и timestamp — SOURCES.md.
- Components: server_smoke.py; серверные dev-регрессии
- Related: INV-0001

Исторические связи происхождения (не обязательные зависимости): TASK-0004, INV-0001.
- Decision: Выполнить следующий этап серверных регрессий на существующей dev-инфраструктуре.
- Reason: Продолжение согласованного порядка; не менять игровые механики и не останавливать чужой запущенный сервер.

### DEC-0004

- Status: accepted
- Source: Запрос пользователя устранить BUG-0005; аудит конкретного JAR/документации Mixin, технический выбор в рамках согласованной задачи. Первичный источник: codex_clean.jsonl, строка 309; паспорт и timestamp — SOURCES.md.
- Components: soundattract-6.3.8d.jar; mods_local; modsync/release
- Related: BUG-0005, TEST-0017

Исторические связи происхождения (не обязательные зависимости): TASK-0007, BUG-0005, TEST-0017.
- Decision: Оставить версию/код мода прежними и изменить ровно один JSON с physical-side регистрациями через существующий local override.
- Reason: Минимальная правка причины ERROR без отключения модификаций слуха/AI, с побайтным контрактом всего остального архива и сохранением исходного download lock.

### DEC-0005

- Status: accepted
- Source: Пользователь разрешил продолжить следующий этап после TASK-0007; установленный Spark 1.10.124 и его фактический байткод, 2026-11-28. Первичный источник: codex_clean.jsonl, строка 351; паспорт и timestamp — SOURCES.md.
- Components: server_smoke.py; profile_report.py; SparkSummary.java; Spark
- Related: INV-0001, INV-0002, TEST-0011, TEST-0019

Исторические связи происхождения (не обязательные зависимости): TASK-0005, INV-0001, INV-0002, TEST-0011, TEST-0019.
- Decision: Дополнить существующий безопасный запускатель локальной idle-записью Spark и маленьким офлайн-читателем из закреплённого JAR; сравнение допускает только явно описанные условия и не выставляет необоснованный порог регрессии.
- Reason: Экспорт уже есть в моде, а локального чтения/сравнения в проекте не было. Это устраняет конкретный пробел без нового профилировщика, pip protobuf, viewer, обновления зависимостей и изменения игровых классов. Новая документация Spark не полностью совпадает с 1.10.124, поэтому команды подтверждаются реальным прогоном. Клиентский FrameChecks уже есть и не дублируется.

### DEC-0006

- Status: accepted
- Source: Прямой запрос пользователя 2026-11-29: вместо дальнейшего внедрения QA подготовить документацию для независимых диалогов, используя AGENTS и архивы.
- Components: оперативная и долговременная память, контекст/очередь
- Related: OBS-0008, INV-0001, INV-0006, TEST-0020

Исторические связи происхождения (не обязательные зависимости): TASK-0008, OBS-0008, INV-0001, INV-0006, TEST-0020.
- Decision: Сохранить существующие инструменты и подробную историю, добавить тематические указатели/ID/источники и честный аудит пробелов; не продолжать и не откатывать код QA в документационной задаче. Оперативные файлы остаются коротким входом, детали — в modules и исторических источниках.
- Reason: Исходные требования запрещают кодовые изменения и новые инструменты; автоматическое сжатие/неполный экспорт не позволяют гарантировать полное восстановление каждой реплики. Документы должны помогать найти реальные свидетельства, а не подменять их уверенностью ассистента.


### DEC-0007

- Status: accepted
- Source: Текущий запрос пользователя TASK-0016, пункт 4; исходное согласование JSONL 267–269, SOURCES.md.
- Components: TASK-0004; TASK-0013; Development/Release
- Related: TASK-0013, INV-0006
- Decision: Передать непроведённый критерий Release без testkit в TASK-0013; исходный TASK-0004 остаётся частично выполненным in_progress до закрытия этого критерия.
- Reason: Пользователь явно разрешил корректно отразить перенос; шесть dev-PASS не доказывают Release. Это новое решение о регистрации переноса, не вымышленное согласование задним числом.


### DEC-0008

- Status: accepted
- Source: Текущий запрос и уточнение пользователя TASK-0016 об OBS-0019/0027.
- Components: документация; выборочный контекст
- Related: INV-0001, INV-0002
- Decision: Использовать существующие поля карточек и обычные тематические таблицы; историческое происхождение сохранять вне Related, инварианты считать конечными требованиями.
- Reason: Не требует изменения AGENTS, валидатора, конфигураций или установки инструментов. Новые машинные типизированные поля требуют отдельного плана и разрешения.


### DEC-0009

- Status: accepted
- Source: Claude USER 2139/2142/2236; SOURCES.md; существующий OBS-0010.
- Components: Dweller; уникальные предметы; обратная связь
- Related: INV-0007, INV-0009
- Decision: Сохранять авторские базовые HP/урон Dweller без IM-масштабирования и оставить отдельно усиления темноты/ярости и уже начатую погоню на поверхности.
- Reason: Раздельные прямые уточнения пользователя не допускают ошибочного отката всех усилений вместе с IM.


### DEC-0010

- Status: accepted
- Source: Claude USER 2394; SOURCES.md; существующий OBS-0012.
- Components: Dweller; уникальные предметы; обратная связь
- Related: INV-0007, INV-0009
- Decision: Фиал заряжается только в полнолуние с временным запасом; иммунитет и отказ имеют визуально-звуковой отклик.
- Reason: Пользователь отверг возможность спамом исключить опасность и потребовал понятный отклик. Числа 240/360 секунд и 3 дня — зафиксированная реализация в OBS-0012, не новая инструкция этого решения.
