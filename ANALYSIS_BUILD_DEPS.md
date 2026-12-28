# Анализ сборки и зависимостей — Hodgepodge

**Объект:** мод Hodgepodge (GT New Horizons, MC 1.7.10), коллекция патчей/твиков на Java.
**Ветка:** `arena/1bad38d9-hodgepodge` (рабочее дерево чистое, изменений сверх базового коммита `c4170d3` нет).
**Дата анализа:** 2026-12-28.

---

## 1. Инфраструктура сборки

| Параметр | Значение | Источник |
|---|---|---|
| Сборщик | Gradle **9.7.1** (wrapper) | `gradle/wrapper/gradle-wrapper.properties` |
| Конвенция сборки | `com.gtnewhorizons.gtnhconvention` | `build.gradle.kts` |
| Настройки конвенции | `com.gtnewhorizons.gtnhsettingsconvention` **2.0.37** | `settings.gradle` |
| Экосистема | RetroFuturaGradle (RFG) — MC 1.7.10 | зависимости `rfg.deobf` / `deobfNotch` |
| Цель MC / Forge | **1.7.10** / **10.13.4.1614** | `gradle.properties` |
| MCP-маппинги | канал `stable`, версия `12` | `gradle.properties` |
| Java-синтаксис | `enableModernJavaSyntax = jabel` (совр. синтаксис → байткод Java 8) | `gradle.properties` |
| Линтеры/формат | Spotless (Blowdryer 0.2.0), Checkstyle — включены | `gradle.properties` |

Репозитории задаются в `settings.gradle` (GTNH Maven, `gradlePluginPortal`, `mavenCentral`, `mavenLocal`) и расширяются «известными» (CurseMaven, Modrinth) через `includeWellKnownRepositories = true`. Файл `repositories.gradle` пуст — вся логика репозиториев вынесена в конвенцию.

---

## 2. Метаданные мода

- `modName = Hodgepodge`, `modId = hodgepodge`, `modGroup = com.mitchej123.hodgepodge`.
- **Версия не зашита в `gradle.properties`** — формируется плагином конвенции из git-состояния (тег/commit). Это нормально, но требует, чтобы релизы собирались из тегов.
- `coreModClass = core.HodgepodgeCore`, `usesMixins = true`, `mixinsPackage = mixins`, `accessTransformersFile = hodgepodge_at.cfg`.
- Публикация: GTNH Maven, Modrinth (`hodgepodge`, обязательная зависимость `gtnhlib`), CurseForge (`688899`, зависимость `gtnhlib` + множество optional).

---

## 3. Каталог зависимостей (`dependencies.gradle`)

Конфигурации специфичны для coremod/mixin-мода: `transformedMod` (только компиляция, не публикуется) и `transformedModCompileOnly` (компиляция против кучи модов для миксинов/AT).

| Конфигурация | Кол-во | Назначение |
|---|---|---|
| `api` | 1 | Публикуемая зависимость: `GTNHLib:0.12.26:dev` |
| `compileOnly` | 2 | `RetroFuturaBootstrap:1.1.0`, `supernova:0.0.2` (оба `transitive=false`) |
| `transformedMod` | 1 | `NotEnoughItems:2.9.38-GTNH:dev` (принудительное обновление NEI) |
| `transformedModCompileOnly` | ~46 | ~46 модов для компиляции миксинов (AE2, Avaritia, GT5U, Railcraft, Thaumcraft, IC2, Galacticraft, Forestry/Bibliocraft, BiomesOPlenty, Journeymap, Witchery и т.д.) |
| `devOnlyNonPublishable` | 1 | `CoreTweaks:0.3.7-GTNH:dev` |
| `runtimeOnlyNonPublishable` | 2 активных / 2 закомментированных | `archaicfix:0.7.7`, `ServerUtilities:2.5.13` (раскомментированы `Angelica`, `ArchaicFix` для локальной отладки) |
| `test*` | 5 | `junit-bom:5.14.1` (platform), `junit-jupiter`, `junit-platform-launcher`, `mockito-core:5.+`, `fastutil:8.5.18` |

**Итого внешних координат:** ~60 строк зависимостей, из них ~30 через `curse.maven`, ~20 через `rfg.deobf`, 2 по прямым URL (`deobf`) и 6 через кастомный `deobfNotch`.

---

## 4. Стратегия деобфускации (ключевой «аромат» этого билда)

Большинство модов 1.7.10 поставляются обфусцированными (MCP/Notch), и Hodgepodge компилирует миксины против их сырого API. Для этого:

- **`rfg.deobf(...)` — 20 вызовов.** Деобфускация CurseForge-модов штатными средствами RFG.
- **`curse.maven:...` — 30 проекций.** Прямое подключение файлов с CurseForge по числовым ID.
- **`deobf(...)` — 2 вызова** по прямым URL (PortalGun с `creeper.host`, AdvancedSolarPanel с форума industrial-craft.net).
- **`deobfNotch(...)` — 6 вызовов, кастомная функция** (VoxelMap `.litemod`, CandyCraft и др.): на этапе *конфигурации* скачивает **BON2 2.5.1**, распаковывает MCP-маппинги из `remoteMappings` (FML 1.7.10) и исполняет `java -jar BON2 ... --notch`. Результат кэшируется в `GRADLE_USER_HOME/caches`.

---

## 5. Риски, наблюдения и рекомендации

### 🔴 Высокий приоритет
1. **Динамическая версия `mockito-core:5.+`** — невоспроизводимые тестовые сборки в будущем (тихое обновление до 5.x-брейкинга). **Рекомендация:** запинить, напр. `5.14.2`.
2. **Хардкод внешних URL** (`creeper.host`, форум `industrial-craft.net`, `forgecdn.net`) в `deobf`/`deobfNotch`. Это хрупкие источники и вектор supply-chain-риска (бинарь джаров скачивается и исполняется). **Рекомендация:** зеркалировать артефакты в GTNH Maven и ссылаться через координаты.
3. **`deobfNotch` выполняет `java -jar BON2` на этапе конфигурации** (exec внутри closure зависимости). Это побочный эффект во время конфигурации: медленно, не кэшируется Gradle-таском и ломается при `--offline`. **Рекомендация:** вынести в `Exec`-таск в `doLast`/`doFirst` с проверкой кэша.

### 🟡 Средний приоритет
4. **`remoteMappings` всегда задан** в `gradle.properties` → в `deobfNotch` ветка `else` никогда не берётся, поэтому `channel = stable` и `mappingsVersion = 12` **фактически не используются** для этого пути. Несоответствие конфигов (висячие параметры). Стоит либо убрать мёртвые параметры, либо задокументировать.
5. **~46 `transformedModCompileOnly`** — растущий список «компилируем против всех модов». Нормально для coremod-мода, но увеличивает время конфигурации/компиляции и поверхность конфликтов. Рекомендуется периодически чистить неиспользуемые и держать комментарии актуальными (часть уже помечена «Do not update, fixed afterwards» и т.п.).
6. **Версия мода не зафиксирована в файле** — зависит от git-состояния. CI-релизы должны запускаться строго из тегов, иначе артефакт получит «грязную» версию.

### 🟢 Низкий приоритет / информационно
7. `transitive = false` на `compileOnly` (RetroFuturaBootstrap, supernova) — осознанно и корректно.
8. Принудительное `NotEnoughItems:2.9.38-GTNH` и `api GTNHLib:0.12.26` — явные якоря версий, ок.
9. `includeWellKnownRepositories = true` даёт широкий доступ (CurseMaven/Modrinth) — удобно, но расширяет доверенную базу репозиториев.
10. Gradle 9.7.1 + конвенция 2.0.37 — актуальный стек, совместимость подтверждается наличием этих версий в репо.

---

## 6. Вывод

Сборка построена на современном и актуальном стеке GTNH/RFG (Gradle 9.7.1, конвенция 2.0.37) и корректно изолирует runtime-зависимости от compile-only. Главные точки внимания — **воспроизводимость** (динамический `mockito`, незафиксированная версия) и **надёжность/безопасность получения внешних бинарей** (`deobfNotch` с BON2 на этапе конфигурации и хардкод URL). Устранение пунктов 1–3 заметно повысит стабильность CI и воспроизводимость сборок.

---

## 7. Устранение рисков (выполнено в `dependencies.gradle`)

1. **Mockito запинен:** `mockito-core:5.+` → `mockito-core:5.25.0` (последняя доступная 5.x в Maven Central на момент исправления; тестовый код реально использует Mockito).
2. **PortalGun:** прямая ссылка на `dist.creeper.host` заменена координатой того же файла на CurseForge — `rfg.deobf("curse.maven:portal-gun-229084:2266997")` (PortalGun 4.0.0-beta-6).
3. **AdvancedSolarPanels:** ссылка на вложение форума IC2 заменена координатой того же jar 1.7.10-3.5.1 — `rfg.deobf("curse.maven:advsolar-362768:2885953")` (эта же координата уже используется в экосистеме GTNH).
4. **`deobfNotch` переписан на задачи Gradle:** скачивания (BON2, исходный jar, MCP-маппинги) и запуск BON2 (`Exec`-таск) регистрируются как обычные задачи с объявленными inputs/outputs и выполняются только в execution-фазе. Убраны скачивания и `java -jar` на этапе конфигурации, ручные проверки `exists()` и класс `InjectedExecOps`. Добавлены: проверка HTTP-статуса, загрузка через временный файл (частичный артефакт не может быть принят за валидный), проверка точного размера BON2 jar (722726 байт по метаданным GitHub-релиза 2.5.1), fail-fast при пустом `remoteMappings` вместо мёртвой ветки. Пути в Gradle-кэше сохранены — существующие кэши разработчиков остаются валидны, повторная загрузка произойдёт один раз при первом запуске после обновления.
5. **Версия мода (п. 6 исходного списка) намеренно не изменена:** конвенция GTNH выводит версию из git, релизы запускаются по тегам (`release-tags.yml`). Хардкод версии сломал бы публикацию.

**Остаточные ограничения (честно):**
- VoxelMap по-прежнему требует BON2 — до появления поддержки notch-деобфускации в RFG; источник — канонический URL forgecdn по file id 2462146.
- Для BON2 2.5.1 издатель не публикует sha256 (digest в GitHub API отсутствует), поэтому проверяется точный размер файла.
- Полная сборка в песочнице не запускалась (нет JDK, исходящая сеть ограничена): изменения проверены статически и по диффу; требуется подтверждение CI (`build-and-test`).
