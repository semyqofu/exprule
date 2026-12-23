(() => {
  const PALETTES = {
    cookie: { ru: 'Печенька', en: 'Cookie', lightMeta: '#2E6C18', darkMeta: '#10150E' },
    sky: { ru: 'Небо', en: 'Sky', lightMeta: '#00629E', darkMeta: '#101418' },
    berry: { ru: 'Ягода', en: 'Berry', lightMeta: '#983867', darkMeta: '#191114' },
    amber: { ru: 'Янтарь', en: 'Amber', lightMeta: '#8B5000', darkMeta: '#19120C' },
  };
  const PALETTE_ORDER = ['cookie', 'sky', 'berry', 'amber'];

  const SHOTS = [
    {
      light: 'assets/screenshots/screen-feed-light.webp',
      dark: 'assets/screenshots/screen-feed-dark.webp',
      titleKey: 'shots.s0Title',
      descKey: 'shots.s0Desc',
    },
    {
      light: 'assets/screenshots/screen-search-light.webp',
      dark: 'assets/screenshots/screen-search-dark.webp',
      titleKey: 'shots.s1Title',
      descKey: 'shots.s1Desc',
    },
    {
      light: 'assets/screenshots/screen-favorites-light.webp',
      dark: 'assets/screenshots/screen-favorites-dark.webp',
      titleKey: 'shots.s2Title',
      descKey: 'shots.s2Desc',
    },
    {
      light: 'assets/screenshots/screen-settings-light.webp',
      dark: 'assets/screenshots/screen-settings-dark.webp',
      titleKey: 'shots.s3Title',
      descKey: 'shots.s3Desc',
    },
  ];

  // Tasteful abstract SFW artwork cards for the interactive phone preview
  const DEMO_POSTS = [
    { id: 101, badge: 'GIF', score: 142, updated: 4, ratio: '4 / 5', g1: '#4f7cac', g2: '#c0e8f9', a1: '#ffe082', tag: 'animated' },
    { id: 102, badge: '', score: 268, updated: 2, ratio: '1 / 1', g1: '#3a5a40', g2: '#b3fa8f', a1: '#e9f5db', tag: 'highres' },
    { id: 103, badge: 'VID', score: 94, updated: 6, ratio: '16 / 11', g1: '#5e3c58', g2: '#ffb0d0', a1: '#fde2e4', tag: 'video' },
    { id: 104, badge: 'HD', score: 315, updated: 1, ratio: '3 / 4', g1: '#8b5000', g2: '#ffdcbe', a1: '#ffd166', tag: 'highres' },
    { id: 105, badge: '', score: 58, updated: 5, ratio: '5 / 6', g1: '#00629e', g2: '#96ccff', a1: '#e0f2fe', tag: 'rating:safe' },
    { id: 106, badge: 'GIF', score: 187, updated: 3, ratio: '1 / 1', g1: '#6a4c93', g2: '#d8bbff', a1: '#ffc6ff', tag: 'animated' },
  ];

  const I18N = {
    ru: {
      pageTitle: 'Exprule — Rule34-клиент в дизайне Material 3 Expressive',
      'nav.about': 'О проекте',
      'nav.features': 'Возможности',
      'nav.lab': 'Интерактив',
      'nav.download': 'Скачать',
      'nav.cta': 'APK',
      'hero.eyebrow': 'Material 3 Expressive · Android 7.0+ · {version}',
      'hero.title': 'Rule34-клиент в дизайне Material 3 Expressive',
      'hero.subtitle':
        '<strong>Exprule</strong> создан на <strong>Kotlin</strong> и <strong>Jetpack Compose</strong>: пружинная физика <code>MotionScheme.expressive()</code>, каскадная сетка 2–4 колонки, встроенный <strong>Media3 ExoPlayer</strong>, 4 фирменные палитры, <strong>AMOLED Pure Black</strong> и шифрованное хранение ключей API.',
      'hero.download': 'Релизы на GitHub',
      'hero.tryLab': 'Скриншоты и демо',
      'hero.github': 'GitHub',
      'stats.uiLabel': 'Дизайн',
      'stats.mediaLabel': 'Медиа',
      'stats.secLabel': 'API-ключи',
      'phone.searchHint': 'Поиск по тегам Rule34…',
      'phone.sortNew': 'Новые',
      'phone.sortTop': 'Топ',
      'phone.sortUpd': 'Обновл.',
      'phone.sortRnd': 'Случайно',
      'phone.searchTitle': 'Поиск по тегам',
      'phone.quickTags': 'Быстрые теги',
      'phone.presets': 'Коллекции и пресеты',
      'phone.preset1': 'High-Res Шедевры',
      'phone.preset2': 'Анимации и GIF',
      'phone.preset3': 'Безопасная лента',
      'phone.favTitle': 'Избранное',
      'phone.favEmpty': 'Нажмите на сердечко в ленте, чтобы добавить карточки сюда.',
      'phone.settingsTitle': 'Оформление M3E',
      'phone.themeLabel': 'Тема приложения',
      'phone.themeSys': 'Система',
      'phone.themeLight': 'Светлая',
      'phone.themeDark': 'Тёмная',
      'phone.paletteLabel': 'Фирменная палитра',
      'phone.amoledTitle': 'AMOLED Чёрный фон',
      'phone.amoledDesc': 'Истинно чёрный фон в тёмной теме',
      'phone.navFeed': 'Лента',
      'phone.navSearch': 'Поиск',
      'phone.navFav': 'Избранное',
      'phone.navSettings': 'Настройки',
      'palette.cookie': 'Печенька',
      'palette.sky': 'Небо',
      'palette.berry': 'Ягода',
      'palette.amber': 'Янтарь',
      'accent.label': 'Палитра:',
      'features.kicker': 'Возможности',
      'features.title': 'Плавная лента, видеоплеер и приватность в стиле M3E',
      'features.lead':
        'Exprule объединяет нативный Material 3 Expressive, продуманную навигацию и полный контроль над отображением контента.',
      'features.m3eTitle': 'Material 3 Expressive и пружинная физика',
      'features.m3eText':
        'Построено на <code>MaterialExpressiveTheme</code> с <code>MotionScheme.expressive()</code>, морфинг-индикаторами загрузки (<code>LoadingIndicator</code>), фирменными формами <code>Cookie9Sided</code> / <code>Cookie7Sided</code> и плавающей панелью навигации <code>ExpressiveFloatingNavBar</code>.',
      'features.apiTitle': 'Вход по Rule34 API и «Умная вставка»',
      'features.apiText':
        'Авторизация по <code>User ID</code> и <code>API Key</code> с проверкой соединения, автоматическим разбором строки <code>&amp;api_key=...&amp;user_id=...</code> и шифрованным хранением в <code>EncryptedSharedPreferences</code>.',
      'features.feedTitle': 'Лента и умный поиск по тегам',
      'features.feedText':
        'Каскадная (Masonry) и ровная сетка 2–4 колонки, бесконечная пагинация, pull-to-refresh, автодополнение тегов, режимы <code>+tag</code> / <code>-tag</code>, фильтры по рейтингу, история и сохраняемые коллекции.',
      'features.viewerTitle': 'Полноэкранный просмотрщик',
      'features.viewerText':
        'Свайп между постами (<code>HorizontalPager</code>), pinch-to-zoom, двойной тап, переключение <code>SD / HD</code>, режим слайд-шоу и шторка деталей с кликабельными тегами и комментариями.',
      'features.playerTitle': 'GIF/WebP и кастомный M3E-плеер',
      'features.playerText':
        'Поддержка GIF/WebP через <code>Coil</code> и MP4/WebM на <code>Media3 ExoPlayer</code>: слайдер перемотки, двойной тап <code>−5с / +5с</code>, скорость <code>0.5× / 1× / 1.5× / 2×</code>, повтор, звук и автопауза.',
      'features.themeTitle': 'Material You, 4 палитры, AMOLED и иконка Pixel',
      'features.themeText':
        'Динамические цвета Android 12+, светлая / тёмная / системная тема, истинно чёрный <strong>AMOLED Pure Black</strong> и 4 фирменные палитры («Печенька», «Небо», «Ягода», «Янтарь»). Адаптивная иконка с мордочкой <code>UwU</code> поддерживает перекрас через <code>&lt;monochrome&gt;</code>-слой для <strong>Pixel Themed Icons</strong> (Android 13+).',
      'features.privacyTitle': 'Приватность и чёрный список',
      'features.privacyText':
        'Глобальный чёрный список тегов, мгновенный блюр ленты в одно касание, защита от скриншотов через <code>FLAG_SECURE</code> и быстрая очистка кэша изображений.',
      'features.favTitle': 'Избранное и загрузка оригиналов',
      'features.favText':
        'Локальное избранное с поиском по тегам и ID и сортировкой по рейтингу. Скачивание в <code>Pictures/Exprule</code> и <code>Movies/Exprule</code> через MediaStore с прогрессом и отправкой файла.',
      'features.adaptiveTitle': 'Адаптивная вёрстка',
      'features.adaptiveText':
        'На телефонах — плавающая нижняя панель <code>ExpressiveFloatingNavBar</code>, а на планшетах и складных экранах — удобный <code>NavigationRail</code> с использованием <code>window-size-class</code>.',
      'lab.kicker': 'Интерактивный обзор',
      'lab.title': 'Экраны приложения, «Умная вставка» и архитектура',
      'lab.lead':
        'Переключайте вкладки ниже, чтобы посмотреть реальные скриншоты в светлой и тёмной темах, проверить парсер строки API и изучить стек.',
      'lab.tabScreens': 'Экраны M3E',
      'lab.tabApi': 'Умная вставка API',
      'lab.tabArch': 'Стек и код',
      'shots.lead':
        'Нажмите на любой экран, чтобы открыть его в полном размере. Скриншоты автоматически переключаются между светлой и тёмной темой сайта (контент в ленте намеренно размыт).',
      'shots.s0Title': 'Лента и фильтры',
      'shots.s0Desc': 'Логотип UwU, поиск, быстрый блюр, переключение сетки, чипы сортировки, кнопка кубика и плавающий навбар.',
      'shots.s1Title': 'Поиск по тегам',
      'shots.s1Desc': 'Быстрые теги, готовые коллекции и пресеты (High-Res, GIF, Безопасная лента, Видео) и история запросов.',
      'shots.s2Title': 'Избранное',
      'shots.s2Desc': 'Локальная коллекция со счётчиком, сортировкой, фильтром по тегам или ID и фирменными бейджами в форме печеньки.',
      'shots.s3Title': 'Настройки и палитры',
      'shots.s3Desc': 'Статус Rule34 API, тема, Material You, выбор фирменной палитры, AMOLED и настройка числа колонок сетки.',
      'api.title': 'Песочница «Умной вставки» API',
      'api.desc':
        'Вставьте строку из <code>Account → Options</code> или выберите тестовый пример — парсер работает полностью локально в браузере и показывает, как Exprule извлекает <code>user_id</code> и <code>api_key</code>.',
      'api.inputLabel': 'Строка подключения или URL',
      'api.sample1': 'Строка Options',
      'api.sample2': 'Полный URL',
      'api.sample3': 'Невалидный ввод',
      'api.statusOk': 'Распознано',
      'api.statusErr': 'Не найдено',
      'api.urlLabel': 'Превью запроса Rule34ApiClient',
      'api.note':
        'В приложении Android ключи сохраняются локально в зашифрованном хранилище EncryptedSharedPreferences и отправляются только на официальный API api.rule34.xxx.',
      'arch.stackTitle': 'Технологический стек',
      'arch.colLayer': 'Слой',
      'arch.colTech': 'Технология',
      'arch.lLang': 'Язык',
      'arch.lUi': 'Интерфейс',
      'arch.lNet': 'Сеть и JSON',
      'arch.lAsync': 'Асинхронность',
      'arch.lMedia': 'Изображения и GIF',
      'arch.lVideo': 'Видеоплеер',
      'arch.lCrypto': 'Безопасность',
      'arch.treeTitle': 'Модульная структура',
      'arch.permsTitle': 'Разрешения Android',
      'dl.kicker': 'Скачать и собрать',
      'dl.title': 'Попробуйте Exprule на Android',
      'dl.text':
        'Проверьте последний релиз на GitHub или соберите APK локально за одну команду. Для работы понадобится ваш User ID и API Key из раздела Account → Options на rule34.xxx.',
      'dl.cta': 'Скачать app-release.apk',
      'dl.copyBtn': 'Копировать команду сборки',
      'dl.copied': 'Скопировано!',
      'dl.repoBtn': 'Исходный код',
      'dl.step1Title': 'Клонируйте репозиторий',
      'dl.step2Title': 'Запустите тесты и сборку',
      'dl.step2Text': 'Выполните <code>./gradlew testDebugUnitTest assembleDebug</code> (нужен JDK 17+ и Android SDK API 37).',
      'dl.step3Title': 'Подключите Rule34 API',
      'dl.step3Text': 'Скопируйте строку из <code>Account → Options</code> и нажмите <strong>«Умная вставка»</strong> в Exprule.',
      'footer.repo': 'Репозиторий',
      'footer.releases': 'Релизы',
      'footer.readme': 'Документация',
    },
    en: {
      pageTitle: 'Exprule — Rule34 Client in Material 3 Expressive',
      'nav.about': 'Overview',
      'nav.features': 'Features',
      'nav.lab': 'Interactive',
      'nav.download': 'Download',
      'nav.cta': 'APK',
      'hero.eyebrow': 'Material 3 Expressive · Android 7.0+ · {version}',
      'hero.title': 'Rule34 client crafted in Material 3 Expressive',
      'hero.subtitle':
        '<strong>Exprule</strong> is built with <strong>Kotlin</strong> and <strong>Jetpack Compose</strong>: spring physics via <code>MotionScheme.expressive()</code>, 2–4 column masonry grid, custom <strong>Media3 ExoPlayer</strong>, 4 brand palettes, <strong>AMOLED Pure Black</strong>, and encrypted API key storage.',
      'hero.download': 'GitHub Releases',
      'hero.tryLab': 'Screens & Demo',
      'hero.github': 'GitHub',
      'stats.uiLabel': 'Design',
      'stats.mediaLabel': 'Media',
      'stats.secLabel': 'API Keys',
      'phone.searchHint': 'Search Rule34 tags…',
      'phone.sortNew': 'New',
      'phone.sortTop': 'Top',
      'phone.sortUpd': 'Updated',
      'phone.sortRnd': 'Random',
      'phone.searchTitle': 'Tag search',
      'phone.quickTags': 'Quick tags',
      'phone.presets': 'Collections & presets',
      'phone.preset1': 'High-Res Favorites',
      'phone.preset2': 'Animations & GIFs',
      'phone.preset3': 'Safe Feed',
      'phone.favTitle': 'Favorites',
      'phone.favEmpty': 'Tap the heart on any card in the feed to save it here.',
      'phone.settingsTitle': 'M3E Appearance',
      'phone.themeLabel': 'App theme',
      'phone.themeSys': 'System',
      'phone.themeLight': 'Light',
      'phone.themeDark': 'Dark',
      'phone.paletteLabel': 'Brand palette',
      'phone.amoledTitle': 'AMOLED Pure Black',
      'phone.amoledDesc': 'True black background in dark theme',
      'phone.navFeed': 'Feed',
      'phone.navSearch': 'Search',
      'phone.navFav': 'Favorites',
      'phone.navSettings': 'Settings',
      'palette.cookie': 'Cookie',
      'palette.sky': 'Sky',
      'palette.berry': 'Berry',
      'palette.amber': 'Amber',
      'accent.label': 'Palette:',
      'features.kicker': 'Features',
      'features.title': 'Smooth feed, video player & privacy in M3E style',
      'features.lead':
        'Exprule combines native Material 3 Expressive craft, adaptive navigation, and full control over what you see.',
      'features.m3eTitle': 'Material 3 Expressive & Spring Physics',
      'features.m3eText':
        'Built on <code>MaterialExpressiveTheme</code> with <code>MotionScheme.expressive()</code>, morphing <code>LoadingIndicator</code>, <code>Cookie9Sided</code> / <code>Cookie7Sided</code> shapes, and the floating <code>ExpressiveFloatingNavBar</code>.',
      'features.apiTitle': 'Rule34 API Login & Smart Paste',
      'features.apiText':
        'Authenticate with <code>User ID</code> and <code>API Key</code>, validate the connection, auto-parse the full <code>&amp;api_key=...&amp;user_id=...</code> string, and store credentials in <code>EncryptedSharedPreferences</code>.',
      'features.feedTitle': 'Feed & Smart Tag Search',
      'features.feedText':
        'Masonry and uniform 2–4 column grids, infinite pagination, pull-to-refresh, live tag autocomplete, <code>+tag</code> / <code>-tag</code> modes, rating filters, search history, and saved collections.',
      'features.viewerTitle': 'Fullscreen Viewer',
      'features.viewerText':
        'Swipe between posts (<code>HorizontalPager</code>), pinch-to-zoom, double-tap zoom, <code>SD / HD</code> toggle, slideshow mode, and a details sheet with clickable tags and comments.',
      'features.playerTitle': 'GIF/WebP & Custom M3E Player',
      'features.playerText':
        'GIF/WebP support via <code>Coil</code> and MP4/WebM via <code>Media3 ExoPlayer</code>: seek bar, double-tap <code>−5s / +5s</code>, speed <code>0.5× / 1× / 1.5× / 2×</code>, loop, mute, and auto-pause.',
      'features.themeTitle': 'Material You, 4 Palettes, AMOLED & Pixel Icon',
      'features.themeText':
        'Android 12+ Dynamic Color, light / dark / system mode, true-black <strong>AMOLED Pure Black</strong>, and 4 brand palettes (Cookie, Sky, Berry, Amber). The adaptive <code>UwU</code> icon ships a <code>&lt;monochrome&gt;</code> layer for <strong>Pixel Themed Icons</strong> (Android 13+).',
      'features.privacyTitle': 'Privacy & Blacklist',
      'features.privacyText':
        'Global tag blacklist, one-tap feed blur toggle, screenshot protection via <code>FLAG_SECURE</code>, and fast image cache clearing.',
      'features.favTitle': 'Favorites & Original Downloads',
      'features.favText':
        'Local favorites with tag/ID search and score sorting. Save originals to <code>Pictures/Exprule</code> and <code>Movies/Exprule</code> via MediaStore with progress and direct sharing.',
      'features.adaptiveTitle': 'Adaptive Layout',
      'features.adaptiveText':
        '<code>ExpressiveFloatingNavBar</code> on phones, plus a comfortable <code>NavigationRail</code> on tablets and foldables powered by <code>window-size-class</code>.',
      'lab.kicker': 'Interactive Tour',
      'lab.title': 'App screens, Smart Paste API & architecture',
      'lab.lead':
        'Switch tabs below to browse real screenshots in light and dark mode, test the API string parser, and inspect the exact stack.',
      'lab.tabScreens': 'M3E Screens',
      'lab.tabApi': 'Smart Paste API',
      'lab.tabArch': 'Stack & Code',
      'shots.lead':
        'Tap any screen to inspect it full-size. Screenshots automatically switch between light and dark themes (feed media is intentionally blurred).',
      'shots.s0Title': 'Feed & Filters',
      'shots.s0Desc': 'UwU logo, search pill, quick blur toggle, grid switcher, sort chips, dice FAB, and floating nav bar.',
      'shots.s1Title': 'Tag Search',
      'shots.s1Desc': 'Quick tags, curated collection presets (High-Res, GIFs, Safe Feed, Video), and recent searches.',
      'shots.s2Title': 'Favorites',
      'shots.s2Desc': 'Local collection with counter, sorting, tag/ID filter, and signature cookie-shaped favorite badges.',
      'shots.s3Title': 'Settings & Palettes',
      'shots.s3Desc': 'Rule34 API status, theme mode, Material You, 4 brand palettes, AMOLED black, and grid column count.',
      'api.title': 'Smart Paste API Sandbox',
      'api.desc':
        'Paste a string from <code>Account → Options</code> or pick a sample — parsing runs 100% locally in your browser to mirror how Exprule extracts <code>user_id</code> and <code>api_key</code>.',
      'api.inputLabel': 'Credential string or URL',
      'api.sample1': 'Options string',
      'api.sample2': 'Full URL',
      'api.sample3': 'Invalid input',
      'api.statusOk': 'Parsed',
      'api.statusErr': 'Not found',
      'api.urlLabel': 'Rule34ApiClient query preview',
      'api.note':
        'Inside the Android app, keys are stored locally in EncryptedSharedPreferences and sent only to the official api.rule34.xxx endpoint.',
      'arch.stackTitle': 'Tech Stack',
      'arch.colLayer': 'Layer',
      'arch.colTech': 'Technology',
      'arch.lLang': 'Language',
      'arch.lUi': 'UI',
      'arch.lNet': 'Networking & JSON',
      'arch.lAsync': 'Concurrency',
      'arch.lMedia': 'Images & GIFs',
      'arch.lVideo': 'Video Player',
      'arch.lCrypto': 'Security',
      'arch.treeTitle': 'Project Structure',
      'arch.permsTitle': 'Android Permissions',
      'dl.kicker': 'Download & Build',
      'dl.title': 'Try Exprule on Android',
      'dl.text':
        'Check the latest GitHub release or build the APK locally in a single command. You will need your User ID and API Key from Account → Options on rule34.xxx.',
      'dl.cta': 'Download app-release.apk',
      'dl.copyBtn': 'Copy build command',
      'dl.copied': 'Copied!',
      'dl.repoBtn': 'Source code',
      'dl.step1Title': 'Clone the repository',
      'dl.step2Title': 'Run tests & build APK',
      'dl.step2Text': 'Execute <code>./gradlew testDebugUnitTest assembleDebug</code> (requires JDK 17+ and Android SDK API 37).',
      'dl.step3Title': 'Connect Rule34 API',
      'dl.step3Text': 'Copy the string from <code>Account → Options</code> and tap <strong>Smart Paste</strong> in Exprule.',
      'footer.repo': 'Repository',
      'footer.releases': 'Releases',
      'footer.readme': 'Docs',
    },
  };

  let currentLang = (() => {
    try {
      const saved = localStorage.getItem('exprule-lang');
      if (saved === 'ru' || saved === 'en') return saved;
    } catch (_) {}
    return 'ru';
  })();

  let currentVersion = 'v1.0.0';
  let currentPalette = document.documentElement.getAttribute('data-palette') || 'cookie';
  if (!PALETTES[currentPalette]) currentPalette = 'cookie';
  let currentThemeMode = (() => {
    try {
      const s = localStorage.getItem('exprule-theme');
      if (s === 'light' || s === 'dark') return s;
    } catch (_) {}
    return 'system';
  })();
  let currentAmoled = document.documentElement.getAttribute('data-amoled') === 'true';

  let currentSort = 'newest';
  let currentCols = 2;
  let isBlurred = true;
  let activeFilterTag = '';
  let favIds = new Set([102, 104]);
  let shuffledIds = DEMO_POSTS.map((p) => p.id);
  let activeShotIndex = 0;

  const prefersDark = window.matchMedia('(prefers-color-scheme: dark)');

  function isEffectiveDark() {
    if (currentThemeMode === 'dark') return true;
    if (currentThemeMode === 'light') return false;
    return prefersDark.matches;
  }

  function t(key) {
    const dict = I18N[currentLang] || I18N.ru;
    return (dict[key] || I18N.ru[key] || key).replace('{version}', currentVersion);
  }

  function updateMetaThemeColor() {
    const meta = document.getElementById('metaThemeColor');
    if (!meta) return;
    const info = PALETTES[currentPalette] || PALETTES.cookie;
    if (isEffectiveDark()) {
      meta.setAttribute('content', currentAmoled ? '#000000' : info.darkMeta);
    } else {
      meta.setAttribute('content', info.lightMeta);
    }
  }

  function updateScreenshotsForTheme() {
    const dark = isEffectiveDark();
    document.querySelectorAll('.shot-card__trigger img').forEach((img, idx) => {
      const shot = SHOTS[idx];
      if (!shot) return;
      img.src = dark ? shot.dark : shot.light;
    });
    const lightbox = document.getElementById('lightbox');
    if (lightbox && lightbox.open) {
      renderLightbox();
    }
  }

  function applyThemeAndPalette() {
    if (currentThemeMode === 'system') {
      document.documentElement.removeAttribute('data-theme');
    } else {
      document.documentElement.setAttribute('data-theme', currentThemeMode);
    }
    document.documentElement.setAttribute('data-palette', currentPalette);
    if (currentAmoled) {
      document.documentElement.setAttribute('data-amoled', 'true');
    } else {
      document.documentElement.removeAttribute('data-amoled');
    }

    document.querySelectorAll('[data-palette-pick]').forEach((btn) => {
      const active = btn.getAttribute('data-palette-pick') === currentPalette;
      btn.classList.toggle('is-active', active);
      btn.setAttribute('aria-pressed', String(active));
    });

    document.querySelectorAll('[data-theme-pick]').forEach((btn) => {
      btn.classList.toggle('is-active', btn.getAttribute('data-theme-pick') === currentThemeMode);
    });

    const amoledSwitch = document.getElementById('phoneAmoledSwitch');
    if (amoledSwitch) amoledSwitch.checked = currentAmoled;

    const amoledBtn = document.getElementById('amoledQuickBtn');
    if (amoledBtn) {
      amoledBtn.classList.toggle('is-active', currentAmoled);
      amoledBtn.setAttribute('aria-pressed', String(currentAmoled));
    }

    const paletteNameEl = document.getElementById('paletteName');
    if (paletteNameEl) {
      paletteNameEl.textContent = PALETTES[currentPalette][currentLang];
    }

    updateMetaThemeColor();
    updateScreenshotsForTheme();
  }

  function savePref(key, val) {
    try {
      localStorage.setItem(key, val);
    } catch (_) {}
  }

  function applyI18n() {
    document.documentElement.lang = currentLang;
    document.title = t('pageTitle');
    const langLabel = document.getElementById('langLabel');
    if (langLabel) langLabel.textContent = currentLang === 'ru' ? 'EN' : 'RU';

    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const key = el.getAttribute('data-i18n');
      const val = t(key);
      if (val.includes('<')) {
        el.innerHTML = val;
      } else {
        el.textContent = val;
      }
    });

    const paletteNameEl = document.getElementById('paletteName');
    if (paletteNameEl) paletteNameEl.textContent = PALETTES[currentPalette][currentLang];

    updateSearchLabel();
    renderDemoGrids();
    parseAndRenderApi();
    const lightbox = document.getElementById('lightbox');
    if (lightbox && lightbox.open) renderLightbox();
  }

  function updateSearchLabel() {
    const label = document.getElementById('phoneSearchLabel');
    if (!label) return;
    label.textContent = activeFilterTag || t('phone.searchHint');
  }

  function makeArtworkSvg(post) {
    return `
      <svg viewBox="0 0 120 120" preserveAspectRatio="xMidYMid slice" style="width:100%;height:100%;display:block;" aria-hidden="true">
        <defs>
          <linearGradient id="g-${post.id}" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stop-color="${post.g1}"/>
            <stop offset="100%" stop-color="${post.g2}"/>
          </linearGradient>
        </defs>
        <rect width="120" height="120" fill="url(#g-${post.id})"/>
        <circle cx="${35 + (post.id % 5) * 9}" cy="${38 + (post.id % 3) * 10}" r="30" fill="${post.a1}" opacity="0.65"/>
        <circle cx="${82 - (post.id % 4) * 8}" cy="${78 - (post.id % 3) * 7}" r="24" fill="#ffffff" opacity="0.32"/>
        <rect x="18" y="68" width="84" height="28" rx="14" fill="${post.g1}" opacity="0.45"/>
      </svg>`;
  }

  function renderPostCard(post) {
    const isFav = favIds.has(post.id);
    return `
      <article class="art-card" style="aspect-ratio:${post.ratio}">
        <div class="art-card__media-bg" style="width:100%;height:100%">
          <div class="art-card__canvas" style="width:100%;height:100%">
            ${makeArtworkSvg(post)}
          </div>
          ${post.badge ? `<span class="art-card__badge">${post.badge}</span>` : ''}
          <span class="art-card__score">★ ${post.score}</span>
          <button type="button" class="art-card__fav ${isFav ? 'is-fav' : ''}" data-fav-id="${post.id}" aria-label="${isFav ? 'Remove favorite' : 'Add favorite'}" aria-pressed="${isFav}">
            <svg viewBox="0 0 24 24" width="13" height="13" fill="${isFav ? 'currentColor' : 'none'}" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.7l-1-1.1a5.5 5.5 0 0 0-7.8 7.8l1 1L12 21l7.8-7.6 1-1a5.5 5.5 0 0 0 0-7.8z"></path>
            </svg>
          </button>
        </div>
      </article>`;
  }

  function getSortedPosts() {
    let list = [...DEMO_POSTS];
    if (activeFilterTag && activeFilterTag !== '-ai_generated') {
      const needle = activeFilterTag.toLowerCase();
      const filtered = list.filter(
        (p) => p.tag.includes(needle) || needle.includes('highres') || needle.includes('score:>'),
      );
      if (filtered.length) list = filtered;
    }
    if (currentSort === 'top') {
      list.sort((a, b) => b.score - a.score);
    } else if (currentSort === 'updated') {
      list.sort((a, b) => a.updated - b.updated);
    } else if (currentSort === 'random') {
      list.sort((a, b) => shuffledIds.indexOf(a.id) - shuffledIds.indexOf(b.id));
    }
    return list;
  }

  function renderDemoGrids() {
    const feedGrid = document.getElementById('phoneFeedGrid');
    const favGrid = document.getElementById('phoneFavGrid');
    const favBadge = document.getElementById('phoneFavBadge');
    const favCountHeading = document.getElementById('phoneFavCountHeading');

    if (feedGrid) {
      feedGrid.classList.toggle('is-blurred', isBlurred);
      feedGrid.classList.toggle('is-cols-3', currentCols === 3);
      feedGrid.innerHTML = getSortedPosts().map(renderPostCard).join('');
    }

    const favPosts = DEMO_POSTS.filter((p) => favIds.has(p.id));
    if (favGrid) {
      favGrid.classList.toggle('is-blurred', isBlurred);
      favGrid.innerHTML = favPosts.length
        ? favPosts.map(renderPostCard).join('')
        : `<div class="phone-fav-empty">${t('phone.favEmpty')}</div>`;
    }

    if (favBadge) {
      favBadge.textContent = String(favPosts.length);
      favBadge.classList.toggle('is-zero', favPosts.length === 0);
    }
    if (favCountHeading) {
      favCountHeading.textContent = String(favPosts.length);
    }
  }

  function switchPhoneTab(tabName) {
    const views = {
      feed: 'phoneViewFeed',
      search: 'phoneViewSearch',
      favorites: 'phoneViewFavorites',
      settings: 'phoneViewSettings',
    };
    Object.entries(views).forEach(([key, id]) => {
      const el = document.getElementById(id);
      if (el) el.hidden = key !== tabName;
    });
    document.querySelectorAll('.exp-nav-item').forEach((btn) => {
      const active = btn.getAttribute('data-phone-tab') === tabName;
      btn.classList.toggle('is-active', active);
      btn.setAttribute('aria-pressed', String(active));
    });
  }

  function shuffleIds() {
    shuffledIds = [...shuffledIds].sort(() => Math.random() - 0.5);
  }

  // ---- Smart Paste API Parser (mirrors Rule34ApiClient.parseRawCredentialString) ----
  function maskKey(key) {
    if (!key) return '—';
    if (key.length <= 8) return '••••' + key.slice(-2);
    return `${key.slice(0, 4)}••••••••${key.slice(-4)}`;
  }

  function parseCredentialString(raw) {
    if (!raw || !raw.trim()) return null;
    const text = raw.trim();
    const keyMatch = text.match(/api_key=([a-zA-Z0-9]+)/i);
    const uidMatch = text.match(/user_id=(\d+)/i);
    if (keyMatch && uidMatch) {
      return { apiKey: keyMatch[1], userId: uidMatch[1] };
    }
    return null;
  }

  function parseAndRenderApi() {
    const input = document.getElementById('apiRawInput');
    const badge = document.getElementById('apiStatusBadge');
    const userEl = document.getElementById('apiParsedUser');
    const keyEl = document.getElementById('apiParsedKey');
    const urlEl = document.getElementById('apiUrlPreview');
    if (!input || !badge || !userEl || !keyEl || !urlEl) return;

    const parsed = parseCredentialString(input.value);
    if (parsed) {
      const masked = maskKey(parsed.apiKey);
      badge.textContent = t('api.statusOk');
      badge.classList.add('is-ok');
      badge.classList.remove('is-err');
      userEl.textContent = parsed.userId;
      keyEl.textContent = masked;
      urlEl.textContent = `https://api.rule34.xxx/index.php?page=dapi&s=post&q=index&json=1&user_id=${parsed.userId}&api_key=${masked}`;
    } else {
      badge.textContent = t('api.statusErr');
      badge.classList.remove('is-ok');
      badge.classList.add('is-err');
      userEl.textContent = '—';
      keyEl.textContent = '—';
      urlEl.textContent = 'https://api.rule34.xxx/index.php?page=dapi&s=post&q=index&json=1';
    }
  }

  // ---- Lightbox ----
  function renderLightbox() {
    const shot = SHOTS[activeShotIndex];
    if (!shot) return;
    const img = document.getElementById('lightboxImg');
    const title = document.getElementById('lightboxTitle');
    const desc = document.getElementById('lightboxDesc');
    if (img) {
      img.src = isEffectiveDark() ? shot.dark : shot.light;
      img.alt = t(shot.titleKey);
    }
    if (title) title.textContent = t(shot.titleKey);
    if (desc) desc.textContent = t(shot.descKey);
  }

  function openLightbox(index) {
    activeShotIndex = (index + SHOTS.length) % SHOTS.length;
    renderLightbox();
    const lightbox = document.getElementById('lightbox');
    if (lightbox && !lightbox.open) lightbox.showModal();
  }

  // ---- Wire Events ----
  document.getElementById('themeToggle')?.addEventListener('click', () => {
    currentThemeMode = isEffectiveDark() ? 'light' : 'dark';
    savePref('exprule-theme', currentThemeMode);
    applyThemeAndPalette();
  });

  document.getElementById('paletteCycleBtn')?.addEventListener('click', () => {
    const idx = PALETTE_ORDER.indexOf(currentPalette);
    currentPalette = PALETTE_ORDER[(idx + 1) % PALETTE_ORDER.length];
    savePref('exprule-palette', currentPalette);
    applyThemeAndPalette();
  });

  document.getElementById('langToggle')?.addEventListener('click', () => {
    currentLang = currentLang === 'ru' ? 'en' : 'ru';
    savePref('exprule-lang', currentLang);
    applyI18n();
  });

  document.querySelectorAll('[data-palette-pick]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const next = btn.getAttribute('data-palette-pick');
      if (next && PALETTES[next]) {
        currentPalette = next;
        savePref('exprule-palette', currentPalette);
        applyThemeAndPalette();
      }
    });
  });

  document.querySelectorAll('[data-theme-pick]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const mode = btn.getAttribute('data-theme-pick');
      if (mode === 'system' || mode === 'light' || mode === 'dark') {
        currentThemeMode = mode;
        if (mode === 'system') {
          try { localStorage.removeItem('exprule-theme'); } catch (_) {}
        } else {
          savePref('exprule-theme', mode);
        }
        applyThemeAndPalette();
      }
    });
  });

  function toggleAmoled(val) {
    currentAmoled = val;
    if (currentAmoled && !isEffectiveDark()) {
      currentThemeMode = 'dark';
      savePref('exprule-theme', 'dark');
    }
    savePref('exprule-amoled', String(currentAmoled));
    applyThemeAndPalette();
  }

  document.getElementById('phoneAmoledSwitch')?.addEventListener('change', (e) => {
    toggleAmoled(e.target.checked);
  });

  document.getElementById('amoledQuickBtn')?.addEventListener('click', () => {
    toggleAmoled(!currentAmoled);
  });

  prefersDark.addEventListener('change', () => {
    if (currentThemeMode === 'system') {
      updateMetaThemeColor();
      updateScreenshotsForTheme();
    }
  });

  // Phone nav
  document.querySelectorAll('.exp-nav-item').forEach((btn) => {
    btn.addEventListener('click', () => switchPhoneTab(btn.getAttribute('data-phone-tab')));
  });

  document.getElementById('phoneOpenSearch')?.addEventListener('click', () => switchPhoneTab('search'));

  document.getElementById('phoneBlurToggle')?.addEventListener('click', (e) => {
    isBlurred = !isBlurred;
    e.currentTarget.classList.toggle('is-active', isBlurred);
    e.currentTarget.setAttribute('aria-pressed', String(isBlurred));
    renderDemoGrids();
  });

  document.getElementById('phoneGridToggle')?.addEventListener('click', () => {
    currentCols = currentCols === 2 ? 3 : 2;
    renderDemoGrids();
  });

  document.querySelectorAll('.phone-chip').forEach((chip) => {
    chip.addEventListener('click', () => {
      currentSort = chip.getAttribute('data-sort') || 'newest';
      if (currentSort === 'random') shuffleIds();
      document.querySelectorAll('.phone-chip').forEach((c) => c.classList.toggle('is-active', c === chip));
      renderDemoGrids();
    });
  });

  document.getElementById('phoneDiceBtn')?.addEventListener('click', () => {
    currentSort = 'random';
    shuffleIds();
    document.querySelectorAll('.phone-chip').forEach((c) => {
      c.classList.toggle('is-active', c.getAttribute('data-sort') === 'random');
    });
    renderDemoGrids();
  });

  // Delegated favorite toggle inside phone grids
  document.querySelector('.demo-phone')?.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-fav-id]');
    if (!btn) return;
    const id = Number(btn.getAttribute('data-fav-id'));
    if (favIds.has(id)) favIds.delete(id);
    else favIds.add(id);
    renderDemoGrids();
  });

  // Search view tag/preset apply
  function applyPhoneTag(tag) {
    activeFilterTag = tag.trim();
    const input = document.getElementById('phoneTagInput');
    if (input) input.value = activeFilterTag;
    updateSearchLabel();
    renderDemoGrids();
    switchPhoneTab('feed');
  }

  document.getElementById('phoneApplyTagBtn')?.addEventListener('click', () => {
    applyPhoneTag(document.getElementById('phoneTagInput')?.value || '');
  });

  document.getElementById('phoneTagInput')?.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') applyPhoneTag(e.target.value);
  });

  document.querySelectorAll('[data-tag]').forEach((btn) => {
    btn.addEventListener('click', () => applyPhoneTag(btn.getAttribute('data-tag') || ''));
  });

  document.querySelectorAll('[data-preset]').forEach((btn) => {
    btn.addEventListener('click', () => applyPhoneTag(btn.getAttribute('data-preset') || ''));
  });

  // Lab tabs
  document.querySelectorAll('.lab-tab').forEach((tab) => {
    tab.addEventListener('click', () => {
      const target = tab.getAttribute('data-tab');
      document.querySelectorAll('.lab-tab').forEach((tBtn) => {
        const active = tBtn === tab;
        tBtn.classList.toggle('is-active', active);
        tBtn.setAttribute('aria-selected', String(active));
      });
      document.querySelectorAll('.lab-panel').forEach((panel) => {
        const show = panel.id === `panel-${target}`;
        panel.classList.toggle('is-active', show);
        panel.hidden = !show;
      });
    });
  });

  // Smart Paste API sandbox
  document.getElementById('apiRawInput')?.addEventListener('input', parseAndRenderApi);
  document.querySelectorAll('[data-api-sample]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const input = document.getElementById('apiRawInput');
      if (input) {
        input.value = btn.getAttribute('data-api-sample') || '';
        parseAndRenderApi();
      }
    });
  });

  // Screenshots lightbox
  document.querySelectorAll('.shot-card__trigger').forEach((btn) => {
    btn.addEventListener('click', () => {
      openLightbox(Number(btn.getAttribute('data-shot-index') || 0));
    });
  });

  const lightbox = document.getElementById('lightbox');
  document.getElementById('lightboxClose')?.addEventListener('click', () => lightbox?.close());
  document.getElementById('lightboxPrev')?.addEventListener('click', () => openLightbox(activeShotIndex - 1));
  document.getElementById('lightboxNext')?.addEventListener('click', () => openLightbox(activeShotIndex + 1));
  lightbox?.addEventListener('click', (e) => {
    if (e.target === lightbox) lightbox.close();
  });
  document.addEventListener('keydown', (e) => {
    if (!lightbox?.open) return;
    if (e.key === 'ArrowLeft') openLightbox(activeShotIndex - 1);
    if (e.key === 'ArrowRight') openLightbox(activeShotIndex + 1);
  });

  // Copy build command
  document.getElementById('copyBuildBtn')?.addEventListener('click', async () => {
    const cmd = './gradlew testDebugUnitTest assembleDebug';
    const label = document.getElementById('copyBuildLabel');
    try {
      await navigator.clipboard.writeText(cmd);
    } catch (_) {
      const ta = document.createElement('textarea');
      ta.value = cmd;
      ta.style.position = 'fixed';
      ta.style.opacity = '0';
      document.body.appendChild(ta);
      ta.select();
      document.execCommand('copy');
      ta.remove();
    }
    if (label) {
      label.textContent = t('dl.copied');
      setTimeout(() => { label.textContent = t('dl.copyBtn'); }, 1800);
    }
  });

  // Optional GitHub latest release version sync
  fetch('https://api.github.com/repos/semyqofu/Exprule/releases/latest', {
    headers: { Accept: 'application/vnd.github+json' },
  })
    .then((r) => (r.ok ? r.json() : null))
    .then((data) => {
      if (data && typeof data.tag_name === 'string' && data.tag_name.trim()) {
        currentVersion = data.tag_name.trim();
        document.querySelectorAll('[data-latest-version]').forEach((el) => {
          el.textContent = currentVersion;
        });
        applyI18n();
      }
    })
    .catch(() => {});

  // Initial render
  applyThemeAndPalette();
  applyI18n();
})();
