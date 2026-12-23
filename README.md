# Exprule

Android-приложение для просмотра ленты **Rule34** в дизайне **Material 3 Expressive** на **Kotlin + Jetpack Compose**.

## Возможности

- **Material 3 Expressive UI**: `MaterialExpressiveTheme`, пружинная физика (`MotionScheme.expressive()`), `LoadingIndicator` / `ContainedLoadingIndicator`, формы `MaterialShapes.Cookie9Sided` / `Cookie7Sided`, адаптивная навигация (`ExpressiveFloatingNavBar` на телефонах и `NavigationRail` на планшетах / складных экранах).
- **Темы и палитры**: динамические цвета **Material You** (Android 12+), светлая/тёмная/системная тема, **AMOLED Pure Black** и 4 фирменные палитры («Печенька», «Небо», «Ягода», «Янтарь»).
- **Иконка с поддержкой перекраса Pixel**: адаптивная иконка (мордочка `UwU` на салатовом фоне) и `<monochrome>`-слой для **Pixel Themed Icons** (Android 13+).
- **Вход по Rule34 API**: авторизация по `User ID` и `API Key` с проверкой подключения, «умной вставкой» полной строки `&api_key=...&user_id=...` из `Account → Options` и хранением в `EncryptedSharedPreferences`.
- **Лента и поиск по тегам**: каскадная (Masonry) и ровная сетка (2–4 колонки), бесконечная пагинация, pull-to-refresh, живое автодополнение тегов, режимы `+tag` / `-tag`, сортировка, фильтры по рейтингу и типу медиа, история поиска и сохраняемые коллекции.
- **Полноэкранный просмотрщик**:
  - Свайп между постами (`HorizontalPager`), pinch-to-zoom, двойной тап, переключение `SD / HD`.
  - Поддержка **GIF/WebP** (Coil) и **MP4/WebM** (Media3 ExoPlayer) с кастомным M3E-плеером: слайдер перемотки, двойной тап `-5с / +5с`, скорость `0.5× / 1× / 1.5× / 2×`, повтор, звук и автопауза.
  - Слайд-шоу, шторка деталей с кликабельными тегами и комментариями Rule34.
- **Избранное, скачивание и приватность**:
  - Локальное избранное с поиском и сортировкой по рейтингу.
  - Скачивание оригиналов в `Pictures/Exprule` и `Movies/Exprule` через MediaStore с отображением прогресса и отправкой файла напрямую.
  - Глобальный чёрный список тегов, быстрый блюр ленты, `FLAG_SECURE` и очистка кэша изображений.

## Настройка API

1. Войдите на `rule34.xxx` и перейдите в **Account → Options**.
2. В разделе **API Access Credentials** скопируйте строку вида `&api_key=...&user_id=...`.
3. В **Exprule** нажмите **«Умная вставка»** — поля заполнятся автоматически.
   *(Если указан только ключ, `user_id` можно посмотреть в URL профиля: `id=...`.)*

## Сборка

Требования: JDK 17+ (или Android Studio JBR), Android SDK (`compileSdk 37.1`, `minSdk 24`).

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (R8 + сжатие ресурсов; подписан debug-ключом по умолчанию)
./gradlew assembleRelease

# Unit-тесты
./gradlew testDebugUnitTest
```

## Стек

- Kotlin 2.4, Jetpack Compose, Material 3 Expressive (`compose-bom:2026.11.01`)
- OkHttp 5, Gson, Coil 2 (`coil-compose`, `coil-gif`)
- AndroidX Media3 ExoPlayer, Security Crypto (`EncryptedSharedPreferences`)
- Package: `com.semyqofu.exprule`
