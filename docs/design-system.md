# Дизайн-система и принятые решения — Expressive Bypass

Документ описывает правила дизайна, токены, общие компоненты и принятые решения проекта Expressive Bypass. Стандарт приведён в единую линию с дизайн-системой SmokingYou и служит опорным справочником при доработке существующих и добавлении новых экранов и компонентов.

---

## 1. Базовая платформа и принципы

- **Целевая дизайн-система:** Material 3 Expressive (`androidx.compose.material3:material3:1.5.0`, Compose BOM `2026.11.01`, `compileSdk` 37.1, `minSdk` 34), нативный вид Android 16/17.
- **Нативное в первую очередь:** использовать штатные компоненты M3/M3E (`MaterialExpressiveTheme`, `LargeFlexibleTopAppBar`, `SegmentedListItem`, `ListItemDefaults.segmentedShapes`, `ToggleButton`, `ButtonGroupDefaults`, `ModalBottomSheet`, `TimePickerDialog`, `IconButtonDefaults.shapes`, `MaterialShapes.*.toShape()`). Самописные аналоги (ручные `PolygonShape`, кастомные морфящиеся ряды `Surface`, самописные `CanonicalSegmentedColumn`) не добавлять.
- **Единый стандарт со SmokingYou:** общие имена и роли токенов (`Spacing`, `ContainerIcon`, `HapticFeedbackHelper`, `ensureDynamicContrast`, `subContainer`), структура пакета `ui/designsystem/` и правила отступов, форм, движения и тактильного отклика совпадают со SmokingYou.
- **Идентичность продукта:** Expressive Bypass сохраняет собственную сине-сланцевую резервную палитру (`Color.kt`) при выключенном или недоступном Dynamic Color и компактную двухэкранную структуру: основной экран управления службой обхода DND (`MainScreen`) и вторичный экран о приложении/обновлениях (`AboutScreen`).
- **Внешний справочник компонентов:** `C:\Users\memet\AndroidStudioProjects\M3DEGallery`.

---

## 2. Тема, цвета и типографика (`ui/theme/`)

### Тема — [`ExpressiveBypassTheme`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/theme/Theme.kt)
- Вызывает `MaterialExpressiveTheme(colorScheme = finalColors, motionScheme = MotionScheme.expressive(), typography = BypassTypography, content = content)`.
- Кастомные `Shapes` в тему не передаются: дефолтный `Shapes()` в `material3 1.5.0` уже содержит Expressive-шкалу (`4 / 8 / 12 / 16 / 20 / 28 / 32 / 48 dp`).
- Хелпер `Context.findActivity()` используется для безопасной настройки `WindowCompat.getInsetsController` (светлые/тёмные иконки статус-бара и панели навигации).
- Хелпер `ColorScheme.subContainer`: в тёмной теме — `surfaceContainerHighest`, в светлой — `surfaceVariant.copy(alpha = 0.45f)`.
- **Сплэш-скрин (`Theme.App.Starting`):** `androidx.core:core-splashscreen:1.2.0` (`installSplashScreen()` в `MainActivity`), иконка `@mipmap/ic_launcher_foreground`, адаптивный фон `@color/splash_background` (`#FFF2F3F8` в светлой / `#FF111318` в `values-night/`), `postSplashScreenTheme` → `Theme.ExpressiveBypass` (`values/` и `values-night/`).

### Цветовые схемы (`Color.kt`, `Theme.kt`)
- **Dynamic Color:** включён по умолчанию на Android 12+ (`dynamicDarkColorScheme` / `dynamicLightColorScheme`) и проходит через `ensureDynamicContrast()` (защита от низкоконтрастных OEM-палитр: минимум `3.5:1` для основных ролей, `3.0:1` для `onSurfaceVariant`).
- **Резервная палитра (`ui/theme/Color.kt`):** фирменные сине-сланцевые `LightColorScheme` и `DarkColorScheme` (`LightPrimary = 0xFF435E91`, `DarkPrimary = 0xFFAAC7FF`).
- **Коррекция поверхностей в светлой теме** (совпадает со SmokingYou):
  - `background`, `surface`, `surfaceContainerLowest` → `baseColors.surfaceContainerLow` (фон экрана);
  - `surfaceContainerLow` → `lerp(baseColors.surface, Color.White, 0.45f)`;
  - `surfaceContainer` → `Color.White` (карточки и сегменты списков);
  - `surfaceContainerHigh` → `lerp(Color.White, baseColors.surfaceContainerHighest, 0.35f)`.
- **Семантика поверхностей во всём UI:** локальные расширения `cardContainerColor` / `screenBackgroundColor` и `LocalIsDarkTheme` удалены. Используются стандартные роли:
  - `MaterialTheme.colorScheme.surface` — фон экрана;
  - `MaterialTheme.colorScheme.surfaceContainer` — карточки и сегменты;
  - `MaterialTheme.colorScheme.surfaceContainerHighest` — контролы и плитки внутри карточек (`ToggleButton`, `ScheduleTimeTile`, `AppTopBarIconButton`).

### Типографика — [`Type.kt`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/theme/Type.kt)
- **`BypassTypography`:** стандартный `androidx.compose.material3.Typography()` (аналог `FontPreset.SYSTEM` / `DefaultMaterialTypography` в SmokingYou), где `titleMedium` имеет вес **`FontWeight.Medium`** для спокойной системной иерархии M3.
- Не переопределять вес и размер локальными `.copy(fontWeight = ...)` там, где роль уже задана темой.
- Кнопки (`Button`, `FilledTonalButton`, `TextButton`) используют штатную типографику (`labelLarge`), формы и внутренние отступы M3.

---

## 3. Токены отступов, форм, иконок, движения и тактильного отклика

### Отступы — [`Spacing`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/theme/Spacing.kt)
Сетка 8dp с полушагом 4dp:
- `xxs = 2.dp`
- `xs = 4.dp`
- `sm = 8.dp`
- `md = 12.dp`
- `lg = 16.dp` (`screenHorizontal = lg`)
- `xl = 24.dp` (`sheetHorizontal = xl`)
- `xxl = 32.dp`

Отступы вне сетки (3, 5, 6, 10, 14, 18 dp) не использовать — брать ближайший токен `Spacing.*`. Для отступов внутри кнопок с иконкой использовать `ButtonDefaults.IconSize` и `ButtonDefaults.IconSpacing`, внутри `ToggleButton` — `ToggleButtonDefaults.IconSize` и `ToggleButtonDefaults.IconSpacing`.

### Шкала форм (`MaterialTheme.shapes.*`)
- **Сегментированные строки и карточки настроек:** нативные `ListItemDefaults.segmentedShapes(index, count)` с зазором `ListItemDefaults.SegmentedGap`.
- **Поля ввода и компактные внутренние плитки (`OutlinedTextField`, `ScheduleTimeTile`):** `MaterialTheme.shapes.large` (`16.dp`).
- **Мелкие статусные метки (бейдж причины в `EventLogRow`):** `MaterialTheme.shapes.extraSmall` (`4.dp`).
- **Круглые бейджи, счётчики и hero-переключатель `MainSwitchBar`:** `CircleShape`.
- **Кнопки и иконки действий:** дефолтные капсульные/морфящиеся формы M3 (`Button`, `FilledTonalButton`, `TextButton`, `FilledTonalIconButton(shapes = IconButtonDefaults.shapes())`).
- **Кастомный `RoundedCornerShape(...)`:** запрещён без явного комментария `// custom:`.

### Иконки и touch-target'ы
- **`ContainerIcon` (`Theme.kt`):** контейнер `MaterialShapes.Cookie9Sided.toShape()`, по умолчанию `40.dp` (глиф `size * 0.5f`). Используется в строках `SettingsRow`, `EventLogRow` и `AddVipContactSegment`.
- **`vipAvatarPolygon(identifier)` (`Theme.kt`):** детерминированный выбор из 11 округлых фигур `MaterialShapes` для аватаров VIP-контактов (`VipContactAvatar`), конвертируется через нативный `.toShape()` (`40.dp` в списке, `64.dp` в `AddContactBottomSheet`). Разрешены только формы, близкие к кругу (`Circle`, `Cookie4Sided`, `Cookie6Sided`, `Cookie7Sided`, `Cookie9Sided`, `Cookie12Sided`, `Sunny`, `VerySunny`, `SoftBurst`, `Clover8Leaf`, `Flower`); вытянутые, угловатые и сильно вырезанные фигуры (`Bun`, `ClamShell`, `Gem`, `PuffyDiamond`, `SoftBoom`, `Clover4Leaf` и т.п.) для аватаров контактов не допускаются.
- **Минимальный touch-target:** `≥ 48.dp` для всех интерактивных элементов (сохраняется нативными `SegmentedListItem`, `ToggleButton`, `IconButton`, `FilledTonalIconButton`, `Surface(onClick = ...)`).

### Движение (`MaterialTheme.motionScheme`)
- Базовая схема: **`MotionScheme.expressive()`**. В не-composable лямбдах (`transitionSpec`, `AnimatedVisibility`) предварительно поднимать `val motion = MaterialTheme.motionScheme`.
- **Политика выбора спецификаций:**
  - `Spatial` — размер, раскрытие, поворот шеврона, scale; `Effects` — alpha и цвет.
  - Вход / раскрытие → `defaultSpatialSpec()` / `defaultEffectsSpec()`.
  - Выход / сворачивание → `fastSpatialSpec()` / `fastEffectsSpec()`.
  - Мелкий отклик (`SwitchThumbIcon`, поворот шеврона в `EventLogCard` и `SystemHealthCollapsibleSegment`) → `fastSpatialSpec()`.
  - Цвет/прозрачность состояний (`MainSwitchBar`) → `fastEffectsSpec()`.
- **Кастомные `tween`/`spring`:** запрещены без комментария `// custom:`.
- **Нативный отклик нажатия:** все кликабельные элементы используют нативные `Surface(onClick = ...)`, `Surface(checked = ..., onCheckedChange = ...)`, `SegmentedListItem`, `ToggleButton` или `IconButton` с системным ripple и state layers. Кастомные `clickable(indication = null)` и scale-bounce-модификаторы не используются.

### Тактильный отклик — [`HapticFeedbackHelper`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/theme/HapticFeedbackHelper.kt)
Политика «Restraint / Less is More» (Слой 1 — только action-oriented системные константы `HapticFeedbackType.*`, уважающие системную настройку Touch Feedback; в Expressive Bypass с `minSdk = 34` кастомный `Vibrator`-слой не требуется):
- `MainSwitchBar`, `SettingsSwitchRow`, `ExpandableSwitchHeader` → `performToggle` (`ToggleOn` / `ToggleOff`);
- `SegmentedSelector`, дискретный `Slider` громкости (при смене шага), выбор дней недели → `performTick` (`SegmentTick`);
- подтверждение значимых действий (добавление VIP-контакта в `AddContactBottomSheet`, добавление из журнала, удаление VIP-контакта, очистка журнала) → `performConfirm` (`Confirm`);
- попытка снять последний активный день в расписании → `performReject` (`Reject`).
- **Запрещено (виброшум):** раскрытие/сворачивание аккордеонов (`EventLogCard`, `SystemHealthCollapsibleSegment`), клики по подсказкам и кнопки отмены/закрытия.

---

## 4. Обязательные общие компоненты (`ui/designsystem/`)

Локальные дубликаты в экранах не создавать; использовать компоненты из `app/src/main/java/io/github/bodyaant/expressivebypass/ui/designsystem/`:

1. **[`AppTopAppBar`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/designsystem/AppTopAppBar.kt)** и **`AppTopBarIconButton`**
   - Сворачиваемая шапка поверх `LargeFlexibleTopAppBar` с бесшовным фоном Android 17 (`containerColor = surface`, `scrolledContainerColor = surface`).
   - В раскрытом виде заголовок (`DisplaySmall`) переносится до 2 строк, в свёрнутом (`TitleLarge`) остаётся в 1 строке с ellipsis.
   - Кнопки навигации и действий — нативный `FilledTonalIconButton` с `IconButtonDefaults.shapes()` и ролями `surfaceContainerHighest` / `onSurface`.

2. **[`AppBottomSheet`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/designsystem/AppBottomSheet.kt)**
   - Единственная обёртка над `ModalBottomSheet` (дефолтные форма, цвет, drag handle и инсеты M3). Используется в `AddContactBottomSheet`, `UpdateBottomSheet`, `SupportBottomSheet` и `LicensesBottomSheet`.
   - Отступы контента: боковой `Spacing.sheetHorizontal` (`24.dp`), нижний `Spacing.xl` (`24.dp`).
   - Без кнопки закрытия ✕; если у листа кастомная шапка с иконкой/аватаром и подзаголовком (как `AddContactBottomSheet`), параметр `title` не передаётся.
   - Для форм внутри листа обязательны `.verticalScroll(rememberScrollState())` и `.imePadding()`.

3. **[`AppTimePickerDialog`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/designsystem/AppTimePickerDialog.kt)**
   - Единственная обёртка над нативным `androidx.compose.material3.TimePickerDialog` со стандартными кнопками `R.string.action_ok` / `R.string.action_cancel`.

4. **[`SettingsRow`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/designsystem/SettingsRow.kt)**, **`SettingsSwitchRow`**, **`SettingsSectionHeader`**, **`SettingsRowDefaults`**, **`SwitchThumbIcon`**
   - Нативный `SegmentedListItem` + `ListItemDefaults.segmentedShapes(index, count)`, фон `surfaceContainer` (`SettingsRowDefaults.colors()`), зазор `ListItemDefaults.SegmentedGap`.
   - Во всех вызовах `SegmentedListItem` обязательно `verticalAlignment = Alignment.CenterVertically`.
   - `SettingsSwitchRow`: переключатель срабатывает по тапу на всю строку (`Switch(onCheckedChange = null)` — одна accessibility-нода) с анимацией `SwitchThumbIcon` без ручного переопределения `SwitchDefaults.colors`.
   - `SettingsSectionHeader(text, first, badgeText, badgeIsError)`: заголовок цветом `primary` с `semantics { heading() }`, верхний отступ `Spacing.sm` для первой секции и `Spacing.xl` для остальных; опциональный статусный бейдж (`CircleShape`).

5. **[`SegmentedSelector`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/designsystem/SegmentedSelector.kt)**
   - Одиночный выбор на `Row` + `ToggleButton` + `ButtonGroupDefaults.connected*ButtonShapes()` с зазором `ButtonGroupDefaults.ConnectedSpaceBetween`, `semantics { role = Role.RadioButton }`, фоном невыбранных кнопок `surfaceContainerHighest` и тактильным откликом `performTick`.
   - Используется для выбора темы (`ThemeSelectorSegment`) и длительности нарастания громкости (`AscendingVolumeSegment`).

6. **[`SheetHint`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/designsystem/SheetHint.kt)**
   - Информационная выноска без фона по образцу Android Settings `FooterPreference`: `Icons.Outlined.Info` (`24.dp`) сверху, текст `bodyMedium` цвета `onSurfaceVariant` снизу.

7. **[`MainSwitchBar`](../app/src/main/java/io/github/bodyaant/expressivebypass/ui/designsystem/MainSwitchBar.kt)**
   - Главный hero-тумблер (по образцу AOSP `MainSwitchPreference`): капсула `CircleShape`, `minHeight = 72.dp`, единая accessibility-нода `Surface(checked, onCheckedChange)` с `semantics { role = Role.Switch }` и встроенным `Switch(onCheckedChange = null)`.

---

## 5. Иерархия контейнеров, экран, инсеты и раскладки

- **Не больше двух уровней контейнеров:** без вложенных карточек. Плитки внутри карточек (`ScheduleTimeTile`) и контролы (`ToggleButton`, `Slider`) используют тональный сдвиг `surfaceContainerHighest` поверх `surfaceContainer`.
- **Edge-to-edge и инсеты (`MainScreen.kt`):**
  - `Scaffold`: `containerColor = MaterialTheme.colorScheme.surface`, `contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)`, `modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection)`, `topBar = AppTopAppBar(...)`.
  - `LazyColumn`: `.padding(innerPadding).consumeWindowInsets(innerPadding)`, `contentPadding = PaddingValues(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, top = Spacing.sm, bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + Spacing.xxl)`.
- **Равные высоты парных элементов:** плитки времени начала и конца в `ScheduleSegment` обёрнуты в `Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min))` с `Modifier.weight(1f).fillMaxHeight()`, чтобы не расходились при `fontScale = 1.3`.

---

## 6. Осознанные исключения и локализация

- **Уникальные элементы (не загоняются в базовые строки `SettingsRow`/`SegmentedSelector`):**
  - `VipContactAvatar` / `VipContactRow` — строка `SegmentedListItem` с детерминированным аватаром `MaterialShapes` (11 округлых фигур) и кнопкой удаления.
  - `AddVipContactSegment` — двуцелевая строка с вертикальным разделителем: левая часть открывает системный пикер контактов, правая (`FilledTonalIconButton`) открывает `AddContactBottomSheet`.
  - Группа дней недели в `ScheduleSegment` — множественный выбор (`Role.Checkbox`) поверх нативных `ToggleButton` + `ButtonGroupDefaults.connected*ButtonShapes()` (одиночный `SegmentedSelector` для multi-select не подходит).
  - Раскрывающиеся сегменты `EventLogCard`, `SystemHealthCollapsibleSegment` и карточка громкости `VolumeSettingSegment` — используют `ListItemDefaults.segmentedShapes` снаружи и `surfaceContainer` для визуального слияния с группой.
- **Локализация:** все строковые ключи должны совпадать в трёх файлах: `app/src/main/res/values/strings.xml`, `values-en/strings.xml` и `values-ru/strings.xml`.

---

## 7. Чек-лист при разработке фич

1. Использованы `Spacing.*`, `MaterialTheme.shapes.*`, `MaterialTheme.motionScheme`, `HapticFeedbackHelper` и компоненты из `ui/designsystem/`.
2. Нет устаревших ссылок на `ui.tokens`, `Canonical*`, `cardContainerColor`, `screenBackgroundColor`, `LocalIsDarkTheme`, `expressiveClickable`, `indication = null`, `TextHandleMove`.
3. Нет ручных `RoundedCornerShape(`, `tween(`, `spring(` без комментария `// custom:`.
4. Нет прямых `ModalBottomSheet(` и `AlertDialog(` для пикеров вне `ui/designsystem/`.
5. Синхронизированы строковые ресурсы во всех трёх локалях (`values`, `values-en`, `values-ru`).
6. Выполнена сборка и тесты: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --no-daemon`.
7. Визуальная проверка на эмуляторе/устройстве или `@Preview`: светлая/тёмная тема, Dynamic Color on/off, `fontScale = 1.3`, RTL и узкий экран (проверка кнопок дней недели и заголовков).
