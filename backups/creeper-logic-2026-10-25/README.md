# Резервная копия логики криперов — 25 окт 2026

Состояние до правки «зрение криперов как у всех» (тег git `creeper-logic-v1` — то же самое целиком).

Что здесь определяет криперов:
- `config/soundattract/general.toml` — `stealthBypassMobIds = ["minecraft:creeper", "cave_dweller:cave_dweller"]`:
  криперы не подчиняются скрытности Attract to Sound (видят одинаково в темноте и на свету). Добавлено после плейтеста 6
  (17 окт), чтобы паразит реагировал вплотную.
- `config/soundattract/stealth.toml`, `integration.toml` — FOV, бегство от огня.
- `config/enhancedai/common.toml` — Creeper swell / launch / TNT-like / штурмовые и т.д.
- `config/incontrol/spawner.json` — появление.
- `datapacks/tldb_core/.../function/creepers/` — ядерные криперы; `.../parasites/` — паразиты; `mobs/tick.mcfunction`, `tags/entity_type/hostiles.json`.

Откат: скопировать файлы обратно в корень проекта и `python -I scripts/modsync.py deploy`
(или `git checkout creeper-logic-v1 -- <файлы>`).
