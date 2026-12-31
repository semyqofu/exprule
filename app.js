(() => {
  const PALETTES = {
    cookie: { ru: 'Печенька', en: 'Cookie', lightMeta: '#2E6C18', darkMeta: '#10150E' },
    sky: { ru: 'Небо', en: 'Sky', lightMeta: '#00629E', darkMeta: '#101418' },
    berry: { ru: 'Ягода', en: 'Berry', lightMeta: '#983867', darkMeta: '#191114' },
    amber: { ru: 'Янтарь', en: 'Amber', lightMeta: '#8B5000', darkMeta: '#19120C' },
  };
  const PALETTE_ORDER = ['cookie', 'sky', 'berry', 'amber'];

  const API_HOSTS = {
    rule34: 'https://api.rule34.xxx/index.php',
    gelbooru: 'https://gelbooru.com/index.php',
  };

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

  // Tasteful abstract SFW artwork cards showcasing multi-source badges & Stories
  const DEMO_POSTS = [
    { id: 101, badge: 'GIF', source: 'Danbooru', score: 142, updated: 4, ratio: '4 / 5', g1: '#4f7cac', g2: '#c0e8f9', a1: '#ffe082', tag: 'animated', story: false },
    { id: 102, badge: 'STORY', source: 'Rule34', score: 268, updated: 2, ratio: '2 / 3', g1: '#3a5a40', g2: '#b3fa8f', a1: '#e9f5db', tag: 'comic', story: true },
    { id: 103, badge: 'VID', source: 'Gelbooru', score: 94, updated: 6, ratio: '16 / 11', g1: '#5e3c58', g2: '#ffb0d0', a1: '#fde2e4', tag: 'video', story: false },
    { id: 104, badge: 'HD', source: 'Zerochan', score: 315, updated: 1, ratio: '3 / 4', g1: '#8b5000', g2: '#ffdcbe', a1: '#ffd166', tag: 'highres', story: false },
    { id: 105, badge: '', source: 'yande.re', score: 58, updated: 5, ratio: '5 / 6', g1: '#00629e', g2: '#96ccff', a1: '#e0f2fe', tag: 'rating:safe', story: false },
    { id: 106, badge: 'GIF', source: 'Konachan', score: 187, updated: 3, ratio: '1 / 1', g1: '#6a4c93', g2: '#d8bbff', a1: '#ffc6ff', tag: 'animated', story: false },
  ];

  const I18N = {
    ru: {
      pageTitle: 'Exprule — мульти-источниковый Booru-просмотрщик в дизайне Material 3 Expressive',
      'nav.about': 'О проекте',
      'nav.sources': 'Источники',
      'nav.features': 'Возможности',
      'nav.lab': 'Интерактив',
      'nav.download': 'Скачать',
      'nav.cta': 'APK',
      'hero.eyebrow': 'Material 3 Expressive · Android 7.0+ · {version}',
      'hero.title': 'Мульти-источниковый Booru-просмотрщик в стиле M3E',
      'hero.subtitle':
        '<strong>Exprule</strong> объединяет SFW и 18+ источники (<strong>Zerochan</strong>, <strong>Alcy</strong>, <strong>yande.re</strong>, <strong>Konachan</strong>, <strong>Danbooru</strong>, <strong>waifu.im</strong>, <strong>Gelbooru</strong> и <strong>Rule34</strong>) в одной ленте с поиском по тегам, ландшафтным видеоплеером, тайловой читалкой историй и скачиванием — большинство работают без входа.',
      'hero.download': 'Релизы на GitHub',
      'hero.tryLab': 'Скриншоты и что нового',
      'hero.github': 'GitHub',
      'stats.sourcesLabel': 'Источники',
      'stats.sourcesVal': '8 Booru',
      'stats.readerLabel': 'Читалка',
      'stats.readerVal': 'до 500 МБ',
      'stats.langLabel': 'Языки',
      'phone.searchHint': 'Поиск по тегам',
      'phone.sortNew': 'Новые',
      'phone.sortStories': 'Истории',
      'phone.sortTop': 'Топ',
      'phone.sortRnd': 'Случайно',
      'phone.storyBadge': 'История',
      'phone.searchTitle': 'Поиск по тегам',
      'phone.quickTags': 'Быстрые теги',
      'phone.presets': 'Коллекции и пресеты',
      'phone.preset1': 'Истории и комиксы',
      'phone.preset2': 'High-Res Шедевры',
      'phone.preset3': 'Безопасная лента',
      'phone.favTitle': 'Избранное',
      'phone.favEmpty': 'Нажмите на сердечко в ленте, чтобы добавить карточки сюда.',
      'phone.settingsTitle': 'Оформление M3E',
      'phone.themeLabel': 'Тема приложения',
      'phone.themeLight': 'Светлая',
      'phone.themeDark': 'Тёмная',
      'phone.themeSys': 'Система',
      'phone.paletteLabel': 'Фирменная палитра',
      'phone.amoledTitle': 'AMOLED Чёрный фон',
      'phone.amoledDesc': 'Истинно чёрный фон в тёмной теме',
      'phone.fabTitle': 'Кнопка случайного арта',
      'phone.fabDesc': 'Показывать FAB-кубик в ленте',
      'phone.navFeed': 'Лента',
      'phone.navSearch': 'Поиск',
      'phone.navFav': 'Избранное',
      'phone.navSettings': 'Настройки',
      'palette.cookie': 'Печенька',
      'palette.sky': 'Небо',
      'palette.berry': 'Ягода',
      'palette.amber': 'Янтарь',
      'accent.label': 'Палитра:',
      'sources.kicker': 'Источники · v2.0.0',
      'sources.title': '8 Booru-источников в одной общей ленте',
      'sources.lead':
        'Выберите один или сразу несколько источников на экране онбординга или в настройках — ответы объединяются параллельно. Большинство источников работают без регистрации.',
      'sources.sfwBadge': 'SFW',
      'sources.sfwTitle': 'Обычные (без входа)',
      'sources.sfwDesc':
        'Безопасные галереи, которые работают сразу после установки — аккаунт не требуется.',
      'sources.nsfwFreeTitle': 'NSFW без авторизации',
      'sources.nsfwFreeDesc':
        'Работают без логина и API-ключей. При первом включении запрашивается одноразовое подтверждение возраста.',
      'sources.nsfwKeyTitle': 'Опциональные API-ключи',
      'sources.nsfwKeyDesc':
        'Подключаются через «Умную вставку» из Account → Options, поддерживают комментарии и хранятся в <code>EncryptedSharedPreferences</code>.',
      'sources.c1': 'Смешивание round-robin',
      'sources.c2': 'Параллельная загрузка',
      'sources.c4': 'ID без коллизий',
      'sources.c5': 'Бейджи источника',
      'features.kicker': 'Возможности',
      'features.title': 'Общая лента, читалка историй и плеер в стиле M3E',
      'features.lead':
        'Exprule объединяет нативный Material 3 Expressive, плавную работу с большими комиксами и полный контроль над источниками и приватностью.',
      'features.m3eTitle': 'Material 3 Expressive и новый онбординг',
      'features.m3eText':
        'Построено на <code>MaterialExpressiveTheme</code> с <code>MotionScheme.expressive()</code>, <code>LoadingIndicator</code> / <code>ContainedLoadingIndicator</code>, формами <code>Cookie9Sided</code> / <code>Cookie7Sided</code> и плавающей панелью <code>ExpressiveFloatingNavBar</code> (на планшетах — <code>NavigationRail</code>). При первом запуске вместо обязательного входа — friendly-экран <em>«Давайте настроим вашу ленту»</em>.',
      'features.m3eChip3': 'Без обязательного входа',
      'features.feedTitle': 'Лента и умный поиск по тегам',
      'features.feedText':
        'Masonry и ровная сетка 2–4 колонки, бесконечная пагинация, pull-to-refresh, автопрокрутка наверх при смене фильтров, автодополнение (<code>Rule34</code> + fallback на <code>Danbooru</code>), <code>+tag / -tag</code>, фильтр <strong>Истории</strong>, история и коллекции.',
      'features.storyTitle': 'Тайловая читалка историй и закладки',
      'features.storyText':
        'Полноширинный рендеринг сверхдлинных комиксов (<code>1450×15900</code> и <code>1450×65000</code>) через <code>BitmapRegionDecoder</code> + <code>LazyColumn</code> без чёрных полос: предпросмотр первого слайда в ленте, <code>RGB_565</code>, даунскейл под ширину экрана, асинхронный JPEG-кэш, параллельные lock-free воркеры, low-res подложка, <code>prepareToDraw()</code>, быстрое открытие по <code>meta.txt</code>, динамический RAM-кэш до <strong>500 МБ</strong> и плавающие закладки <code>К закладке • %</code>.',
      'features.storyChip3': 'RAM-кэш до 500 МБ',
      'features.viewerTitle': 'Просмотрщик и направление свайпов',
      'features.viewerText':
        'Раздельный выбор направления скролла для <strong>Фото</strong> и <strong>Видео / GIF</strong> (горизонтально / вертикально), pinch-to-zoom, <code>SD / HD</code>, адаптивные цвета строки состояния, true immersive fullscreen, слайд-шоу и комментарии (<code>Rule34</code>, <code>Gelbooru</code>).',
      'features.playerTitle': 'YouTube-подобный видеоплеер и GIF',
      'features.playerText':
        'GIF/WebP через <code>Coil</code> и MP4/WebM на <code>Media3 ExoPlayer</code>: в ландшафтном режиме — <strong>единая нижняя полоса в стиле YouTube</strong> с полноширинным ползунком, двойным тапом <code>−5с / +5с</code>, скоростью <code>0.5×–2×</code>, повтором и автопаузой.',
      'features.themeTitle': 'Темы, RU / EN без моргания и иконка Pixel',
      'features.themeText':
        '<strong>Material You</strong> (Android 12+), связанная группа кнопок M3E (<code>Светлая / Тёмная / Система</code> с иконками), <strong>AMOLED Pure Black</strong>, 4 фирменные палитры и полная <strong>английская / русская</strong> локализация с переключением без пересоздания <code>Activity</code>. Адаптивная иконка <code>UwU</code> имеет <code>&lt;monochrome&gt;</code>-слой для <strong>Pixel Themed Icons</strong> (Android 13+).',
      'features.apiTitle': 'Опциональные API-ключи',
      'features.apiText':
        'Для <strong>Rule34</strong> и <strong>Gelbooru</strong> поддерживается «Умная вставка» строки <code>&amp;api_key=...&amp;user_id=...</code>, выровненные кнопки действий и шифрованное хранение в <code>EncryptedSharedPreferences</code>.',
      'features.favTitle': 'Избранное, загрузки и скорость',
      'features.favText':
        'Локальное избранное с поиском и сортировкой, MediaStore в <code>Pictures/Exprule</code> и <code>Movies/Exprule</code>, прямой шаринг. В сетках — лёгкий <code>AsyncImage</code>, <code>@Immutable</code>-модели, <code>contentType</code> и R8-сборка.',
      'features.privacyTitle': 'Приватность и контроль интерфейса',
      'features.privacyText':
        'Глобальный чёрный список тегов, быстрый блюр ленты, защита от скриншотов <code>FLAG_SECURE</code>, опция скрытия FAB-кнопки случайного арта и быстрая очистка кэша.',
      'lab.kicker': 'Интерактивный обзор',
      'lab.title': 'Экраны, история версий, API и архитектура',
      'lab.lead':
        'Переключайте вкладки ниже, чтобы посмотреть скриншоты в светлой и тёмной темах, прочитать полный список изменений до v2.0.0, протестировать парсер API и изучить стек.',
      'lab.tabScreens': 'Экраны M3E',
      'lab.tabChangelog': 'Что нового',
      'lab.tabApi': 'Умная вставка API',
      'lab.tabArch': 'Стек и код',
      'shots.lead':
        'Нажмите на любой экран, чтобы открыть его в полном размере. Скриншоты автоматически переключаются между светлой и тёмной темой сайта; строка состояния, User ID и API Key убраны.',
      'shots.s0Title': 'Лента и фильтры',
      'shots.s0Desc': 'Логотип UwU, поиск, быстрый блюр, переключение сетки, чипы сортировки, кнопка кубика и плавающий навбар.',
      'shots.s1Title': 'Поиск по тегам',
      'shots.s1Desc': 'Быстрые теги, готовые коллекции и пресеты (High-Res, GIF, Безопасная лента, Видео) и история запросов.',
      'shots.s2Title': 'Избранное',
      'shots.s2Desc': 'Локальная коллекция со счётчиком, сортировкой, фильтром по тегам или ID и фирменными бейджами в форме печеньки.',
      'shots.s3Title': 'Настройки и палитры',
      'shots.s3Desc': 'Статус API (ключи скрыты), тема, Material You, 4 фирменные палитры, AMOLED и настройка числа колонок сетки.',
      'cl.latest': 'Актуальный релиз',
      'cl.v200':
        '<li><strong>Мульти-источниковый Booru-просмотрщик:</strong> Zerochan, Alcy, yande.re, Konachan, Danbooru, waifu.im, Gelbooru и Rule34 в общей ленте (round-robin, параллельная загрузка, ID без коллизий, бейджи источника, пометка <code>18+</code> с одноразовым подтверждением возраста).</li>' +
        '<li><strong>Новый онбординг:</strong> экран настройки ленты <em>«Давайте настроим вашу ленту»</em> без обязательного входа; подсказка поиска упрощена до <strong>«Поиск по тегам»</strong>.</li>' +
        '<li><strong>Просмотрщик и плеер:</strong> единая нижняя полоса в стиле YouTube в ландшафтном режиме видео и раздельная настройка направления свайпов для <strong>Фото</strong> и <strong>Видео / GIF</strong>.</li>' +
        '<li><strong>Читалка историй и локализация:</strong> асинхронный JPEG-кэш, lock-free воркеры, low-res подложка, <code>prepareToDraw()</code>, <code>meta.txt</code> и переключение RU / EN без моргания экрана.</li>',
      'cl.v110Sub': 'Истории, закладки, EN-локализация',
      'cl.v110':
        '<li><strong>Читалка историй и закладки:</strong> категория <strong>Истории</strong> (<code>comic height:&gt;2500 -video -animated</code>), тайловый просмотрщик <code>BitmapRegionDecoder</code>, предпросмотр первого слайда, <code>RGB_565</code>, RAM-кэш до <strong>500 МБ</strong> и плавающая кнопка <code>К закладке • %</code>.</li>' +
        '<li><strong>Локализация и интерфейс:</strong> полная английская локализация (<code>values/</code> + <code>values-ru/</code>), переключатель языка без пересоздания Activity, адаптивные иконки системных баров и true immersive fullscreen.</li>' +
        '<li><strong>Лента и производительность:</strong> автопрокрутка наверх при смене фильтров, connected-переключатель темы M3E, опция скрытия рандом-FAB, лёгкий <code>AsyncImage</code>, <code>@Immutable</code> и R8-сборка.</li>',
      'cl.v100Sub': 'Первый релиз',
      'cl.v100':
        '<li>Релиз <code>com.semyqofu.exprule</code> на Kotlin + Jetpack Compose в дизайне Material 3 Expressive.</li>' +
        '<li>Вход по Rule34 API с «Умной вставкой» и <code>EncryptedSharedPreferences</code>, Masonry-лента, полноэкранный просмотрщик, GIF/WebP и Media3 ExoPlayer.</li>' +
        '<li>Локальное избранное, загрузки через MediaStore, чёрный список тегов, быстрый блюр, <code>FLAG_SECURE</code> и монохромная иконка Pixel.</li>',
      'api.title': 'Песочница «Умной вставки» API',
      'api.desc':
        'Вставьте строку из <code>Account → Options</code> (Rule34 или Gelbooru) или выберите пример — парсер работает полностью локально в браузере и показывает, как Exprule извлекает <code>user_id</code> и <code>api_key</code>.',
      'api.inputLabel': 'Строка подключения или URL',
      'api.sample1': 'Строка Options',
      'api.sample2': 'Полный URL',
      'api.sample3': 'Невалидный ввод',
      'api.statusOk': 'Распознано',
      'api.statusErr': 'Не найдено',
      'api.keyLabel': 'API Key (маска)',
      'api.urlLabel': 'Превью запроса API',
      'api.note':
        'Большинство источников (Zerochan, Alcy, yande.re, Konachan, Danbooru, waifu.im) работают без ключей. Ключи Rule34 / Gelbooru хранятся только локально в EncryptedSharedPreferences.',
      'arch.stackTitle': 'Технологический стек',
      'arch.colLayer': 'Слой',
      'arch.colTech': 'Технология',
      'arch.lLang': 'Язык',
      'arch.lUi': 'Интерфейс',
      'arch.lNet': 'Сеть и JSON',
      'arch.lAsync': 'Асинхронность',
      'arch.lMedia': 'Изображения и GIF',
      'arch.lVideo': 'Видеоплеер',
      'arch.lL10n': 'Локализация',
      'arch.lCrypto': 'Безопасность',
      'arch.treeTitle': 'Модульная структура',
      'arch.permsTitle': 'Разрешения и конфигурация',
      'dl.kicker': 'Скачать и собрать',
      'dl.title': 'Попробуйте Exprule {version} на Android',
      'dl.text':
        'Скачайте последний релиз с GitHub или соберите APK локально. Большинство источников работают сразу без аккаунта; ключи Rule34 и Gelbooru добавляются опционально в настройках.',
      'dl.cta': 'Скачать app-release.apk',
      'dl.copyBtn': 'Копировать команду сборки',
      'dl.copied': 'Скопировано!',
      'dl.repoBtn': 'Исходный код',
      'dl.step1Title': 'Клонируйте репозиторий',
      'dl.step2Title': 'Запустите тесты и сборку',
      'dl.step2Text': 'Выполните <code>./gradlew testDebugUnitTest assembleDebug</code> (нужен JDK 17+ и Android SDK API 37).',
      'dl.step3Title': 'Выберите источники в ленте',
      'dl.step3Text': 'На экране онбординга отметьте SFW или 18+ источники. Ключи <strong>Rule34 / Gelbooru</strong> можно добавить позже через «Умную вставку».',
      'footer.repo': 'Репозиторий',
      'footer.releases': 'Релизы',
      'footer.changelog': 'Что нового',
      'footer.readme': 'Документация',
      'aria.mainNav': 'Основная навигация',
      'aria.paletteCycle': 'Сменить фирменную палитру',
      'aria.themeToggle': 'Переключить тему',
      'aria.stats': 'Ключевые показатели Exprule',
      'aria.phoneDemo': 'Интерактивный макет приложения Exprule',
      'aria.openSearch': 'Открыть поиск по тегам',
      'aria.blurToggle': 'Включить или выключить блюр ленты',
      'aria.gridToggle': 'Сменить число колонок',
      'aria.sortGroup': 'Фильтры и сортировка ленты',
      'aria.shuffle': 'Перемешать ленту',
      'aria.tagInput': 'Теги поиска',
      'aria.applyTag': 'Применить тег',
      'aria.themeGroup': 'Выбор темы',
      'aria.phoneNav': 'Навигация внутри превью Exprule',
      'aria.paletteBar': 'Фирменная палитра Exprule',
      'aria.labTabs': 'Разделы обзора Exprule',
      'aria.shot0': 'Увеличить скриншот ленты',
      'aria.shot1': 'Увеличить скриншот поиска по тегам',
      'aria.shot2': 'Увеличить скриншот избранного',
      'aria.shot3': 'Увеличить скриншот настроек',
      'aria.apiSource': 'Источник API',
      'aria.installSteps': 'Как собрать и настроить Exprule',
      'aria.close': 'Закрыть',
      'aria.prevShot': 'Предыдущий скриншот',
      'aria.nextShot': 'Следующий скриншот',
      'title.palette': 'Палитра',
      'title.theme': 'Тема',
      'title.blur': 'Блюр',
    },
    en: {
      pageTitle: 'Exprule — Multi-Source Booru Viewer in Material 3 Expressive',
      'nav.about': 'Overview',
      'nav.sources': 'Sources',
      'nav.features': 'Features',
      'nav.lab': 'Interactive',
      'nav.download': 'Download',
      'nav.cta': 'APK',
      'hero.eyebrow': 'Material 3 Expressive · Android 7.0+ · {version}',
      'hero.title': 'Multi-source Booru viewer crafted in M3E',
      'hero.subtitle':
        '<strong>Exprule</strong> mixes SFW and 18+ sources (<strong>Zerochan</strong>, <strong>Alcy</strong>, <strong>yande.re</strong>, <strong>Konachan</strong>, <strong>Danbooru</strong>, <strong>waifu.im</strong>, <strong>Gelbooru</strong>, and <strong>Rule34</strong>) into one feed with tag search, landscape video player, tiled story reader, and downloads — most require no sign-in.',
      'hero.download': 'GitHub Releases',
      'hero.tryLab': 'Screens & Changelog',
      'hero.github': 'GitHub',
      'stats.sourcesLabel': 'Sources',
      'stats.sourcesVal': '8 Booru',
      'stats.readerLabel': 'Reader',
      'stats.readerVal': 'up to 500 MB',
      'stats.langLabel': 'Languages',
      'phone.searchHint': 'Search tags',
      'phone.sortNew': 'New',
      'phone.sortStories': 'Stories',
      'phone.sortTop': 'Top',
      'phone.sortRnd': 'Random',
      'phone.storyBadge': 'Story',
      'phone.searchTitle': 'Tag search',
      'phone.quickTags': 'Quick tags',
      'phone.presets': 'Collections & presets',
      'phone.preset1': 'Stories & Comics',
      'phone.preset2': 'High-Res Favorites',
      'phone.preset3': 'Safe Feed',
      'phone.favTitle': 'Favorites',
      'phone.favEmpty': 'Tap the heart on any card in the feed to save it here.',
      'phone.settingsTitle': 'M3E Appearance',
      'phone.themeLabel': 'App theme',
      'phone.themeLight': 'Light',
      'phone.themeDark': 'Dark',
      'phone.themeSys': 'System',
      'phone.paletteLabel': 'Brand palette',
      'phone.amoledTitle': 'AMOLED Pure Black',
      'phone.amoledDesc': 'True black background in dark theme',
      'phone.fabTitle': 'Random post button',
      'phone.fabDesc': 'Show the dice FAB in the feed',
      'phone.navFeed': 'Feed',
      'phone.navSearch': 'Search',
      'phone.navFav': 'Favorites',
      'phone.navSettings': 'Settings',
      'palette.cookie': 'Cookie',
      'palette.sky': 'Sky',
      'palette.berry': 'Berry',
      'palette.amber': 'Amber',
      'accent.label': 'Palette:',
      'sources.kicker': 'Sources · v2.0.0',
      'sources.title': '8 Booru sources in a single unified feed',
      'sources.lead':
        'Pick one or several sources during onboarding or in Settings — results interleave in parallel. Most sources work with no account.',
      'sources.sfwBadge': 'SFW',
      'sources.sfwTitle': 'General (no login)',
      'sources.sfwDesc':
        'Safe-for-work galleries ready out of the box with no account required.',
      'sources.nsfwFreeTitle': 'NSFW without sign-in',
      'sources.nsfwFreeDesc':
        'No login or API keys needed. Enabling 18+ sources triggers a one-time age confirmation dialog.',
      'sources.nsfwKeyTitle': 'Optional API keys',
      'sources.nsfwKeyDesc':
        'Configured via Smart Paste from Account → Options, with comments support and <code>EncryptedSharedPreferences</code> storage.',
      'sources.c1': 'Round-robin interleaving',
      'sources.c2': 'Parallel loading',
      'sources.c4': 'Collision-free IDs',
      'sources.c5': 'Source badges',
      'features.kicker': 'Features',
      'features.title': 'Unified feed, story reader & video player in M3E',
      'features.lead':
        'Exprule combines native Material 3 Expressive craft, smooth long-strip comic reading, and full control over sources and privacy.',
      'features.m3eTitle': 'Material 3 Expressive & New Onboarding',
      'features.m3eText':
        'Built on <code>MaterialExpressiveTheme</code> with <code>MotionScheme.expressive()</code>, <code>LoadingIndicator</code> / <code>ContainedLoadingIndicator</code>, <code>Cookie9Sided</code> / <code>Cookie7Sided</code> shapes, and <code>ExpressiveFloatingNavBar</code> (<code>NavigationRail</code> on tablets). First launch opens <em>"Let\'s set up your feed"</em> instead of a mandatory login.',
      'features.m3eChip3': 'No mandatory login',
      'features.feedTitle': 'Feed & Smart Tag Search',
      'features.feedText':
        'Masonry and uniform 2–4 column grids, infinite pagination, pull-to-refresh, auto-scroll to top on filter changes, autocomplete (<code>Rule34</code> + <code>Danbooru</code> fallback), <code>+tag / -tag</code>, <strong>Stories</strong> chip, history, and collections.',
      'features.storyTitle': 'Tiled Story Reader & Bookmarks',
      'features.storyText':
        'Full-width tiled rendering for ultra-tall strips (<code>1450×15900</code> and <code>1450×65000</code>) via <code>BitmapRegionDecoder</code> + <code>LazyColumn</code>: first-slide grid previews, <code>RGB_565</code>, screen-width downscaling, async JPEG disk cache, lock-free parallel disk workers, low-res preview strip fallback, <code>prepareToDraw()</code>, <code>meta.txt</code> fast reopen, dynamic RAM cache up to <strong>500 MB</strong>, and floating <code>To bookmark • %</code> pills.',
      'features.storyChip3': 'Up to 500 MB RAM cache',
      'features.viewerTitle': 'Viewer & Swipe Direction',
      'features.viewerText':
        'Separate scroll direction settings for <strong>Photos</strong> and <strong>Video / GIF</strong> (Horizontal / Vertical), pinch-to-zoom, <code>SD / HD</code>, adaptive system bar colors, true immersive fullscreen, slideshow, and comments (<code>Rule34</code>, <code>Gelbooru</code>).',
      'features.playerTitle': 'YouTube-Style Video Player & GIFs',
      'features.playerText':
        'GIF/WebP via <code>Coil</code> and MP4/WebM on <code>Media3 ExoPlayer</code>: landscape mode features a <strong>YouTube-style single bottom bar</strong> with full-width seek slider, double-tap <code>−5s / +5s</code>, <code>0.5×–2×</code> speed, loop, and auto-pause.',
      'features.themeTitle': 'Themes, Flicker-Free RU / EN & Pixel Icon',
      'features.themeText':
        '<strong>Material You</strong> (Android 12+), connected M3E theme group (<code>Light / Dark / System</code> with icons), <strong>AMOLED Pure Black</strong>, 4 brand palettes, and full <strong>English / Russian</strong> localization switching without recreating <code>Activity</code>. The adaptive <code>UwU</code> icon ships a <code>&lt;monochrome&gt;</code> layer for <strong>Pixel Themed Icons</strong> (Android 13+).',
      'features.apiTitle': 'Optional API Keys',
      'features.apiText':
        'For <strong>Rule34</strong> and <strong>Gelbooru</strong>, Smart Paste parses <code>&amp;api_key=...&amp;user_id=...</code> with matched action buttons and stores credentials in <code>EncryptedSharedPreferences</code>.',
      'features.favTitle': 'Favorites, Downloads & Speed',
      'features.favText':
        'Local favorites with search & sorting, MediaStore saves to <code>Pictures/Exprule</code> and <code>Movies/Exprule</code>, and direct sharing. Grids use lightweight <code>AsyncImage</code>, <code>@Immutable</code> models, <code>contentType</code>, and R8 shrinking.',
      'features.privacyTitle': 'Privacy & Interface Controls',
      'features.privacyText':
        'Global tag blacklist, quick privacy blur, <code>FLAG_SECURE</code> screenshot protection, toggle to hide the random-post FAB, and cache cleanup.',
      'lab.kicker': 'Interactive Tour',
      'lab.title': 'Screens, changelog, API & architecture',
      'lab.lead':
        'Switch tabs below to browse light/dark screenshots, read the full changelog up to v2.0.0, test the API parser, and inspect the stack.',
      'lab.tabScreens': 'M3E Screens',
      'lab.tabChangelog': 'What\'s New',
      'lab.tabApi': 'Smart Paste API',
      'lab.tabArch': 'Stack & Code',
      'shots.lead':
        'Tap any screen to inspect it full-size. Screenshots automatically switch between light and dark themes; the status bar, User ID, and API Key are removed.',
      'shots.s0Title': 'Feed & Filters',
      'shots.s0Desc': 'UwU logo, search pill, quick blur toggle, grid switcher, sort chips, dice FAB, and floating nav bar.',
      'shots.s1Title': 'Tag Search',
      'shots.s1Desc': 'Quick tags, curated collection presets (High-Res, GIFs, Safe Feed, Video), and recent searches.',
      'shots.s2Title': 'Favorites',
      'shots.s2Desc': 'Local collection with counter, sorting, tag/ID filter, and signature cookie-shaped favorite badges.',
      'shots.s3Title': 'Settings & Palettes',
      'shots.s3Desc': 'API status (keys redacted), theme mode, Material You, 4 brand palettes, AMOLED black, and grid columns.',
      'cl.latest': 'Latest release',
      'cl.v200':
        '<li><strong>Multi-Source Booru Viewer:</strong> Zerochan, Alcy, yande.re, Konachan, Danbooru, waifu.im, Gelbooru, and Rule34 in a unified feed (round-robin, parallel loading, collision-free IDs, source badges, <code>18+</code> badge with one-time age confirmation).</li>' +
        '<li><strong>New Onboarding:</strong> M3E feed setup screen (<em>"Let\'s set up your feed"</em>) with no mandatory login; main search hint simplified to <strong>Search tags</strong>.</li>' +
        '<li><strong>Viewer & Player:</strong> YouTube-style single bottom bar in landscape video playback and separate fullscreen swipe direction settings for <strong>Photos</strong> and <strong>Video / GIF</strong>.</li>' +
        '<li><strong>Story Reader & Localization:</strong> async JPEG disk cache, lock-free workers, low-res preview strip fallback, <code>prepareToDraw()</code>, <code>meta.txt</code> fast reopen, and flicker-free RU / EN switching.</li>',
      'cl.v110Sub': 'Stories, bookmarks, EN localization',
      'cl.v110':
        '<li><strong>Story Reader & Bookmarks:</strong> <strong>Stories</strong> chip (<code>comic height:&gt;2500 -video -animated</code>), tiled <code>BitmapRegionDecoder</code> viewer, first-slide previews, <code>RGB_565</code>, dynamic RAM cache up to <strong>500 MB</strong>, and floating <code>To bookmark • %</code> pill.</li>' +
        '<li><strong>Localization & UI:</strong> full English localization (<code>values/</code> + <code>values-ru/</code>), flicker-free language switch, adaptive system bar icon colors, and true immersive fullscreen.</li>' +
        '<li><strong>Feed & Performance:</strong> auto-scroll to top on filter changes, connected M3E theme selector, toggle to hide the random-post FAB, lightweight <code>AsyncImage</code>, <code>@Immutable</code>, and R8 release build.</li>',
      'cl.v100Sub': 'Initial release',
      'cl.v100':
        '<li>Initial release of <code>com.semyqofu.exprule</code> built with Kotlin, Jetpack Compose, and Material 3 Expressive.</li>' +
        '<li>Rule34 API login with Smart Paste and <code>EncryptedSharedPreferences</code>, masonry feed, fullscreen pager viewer, GIF/WebP, and Media3 ExoPlayer.</li>' +
        '<li>Local favorites, MediaStore downloads, global tag blacklist, quick blur, <code>FLAG_SECURE</code>, and Pixel monochrome themed icon.</li>',
      'api.title': 'Smart Paste API Sandbox',
      'api.desc':
        'Paste a string from <code>Account → Options</code> (Rule34 or Gelbooru) or pick a sample — parsing runs 100% locally in your browser to mirror how Exprule extracts <code>user_id</code> and <code>api_key</code>.',
      'api.inputLabel': 'Credential string or URL',
      'api.sample1': 'Options string',
      'api.sample2': 'Full URL',
      'api.sample3': 'Invalid input',
      'api.statusOk': 'Parsed',
      'api.statusErr': 'Not found',
      'api.keyLabel': 'API Key (masked)',
      'api.urlLabel': 'API query preview',
      'api.note':
        'Most sources (Zerochan, Alcy, yande.re, Konachan, Danbooru, waifu.im) need no keys. Rule34 / Gelbooru keys are stored only locally in EncryptedSharedPreferences.',
      'arch.stackTitle': 'Tech Stack',
      'arch.colLayer': 'Layer',
      'arch.colTech': 'Technology',
      'arch.lLang': 'Language',
      'arch.lUi': 'UI',
      'arch.lNet': 'Networking & JSON',
      'arch.lAsync': 'Concurrency',
      'arch.lMedia': 'Images & GIFs',
      'arch.lVideo': 'Video Player',
      'arch.lL10n': 'Localization',
      'arch.lCrypto': 'Security',
      'arch.treeTitle': 'Project Structure',
      'arch.permsTitle': 'Permissions & Build Config',
      'dl.kicker': 'Download & Build',
      'dl.title': 'Try Exprule {version} on Android',
      'dl.text':
        'Download the latest GitHub release or build the APK locally. Most sources work immediately with no account; Rule34 and Gelbooru API keys are optional in Settings.',
      'dl.cta': 'Download app-release.apk',
      'dl.copyBtn': 'Copy build command',
      'dl.copied': 'Copied!',
      'dl.repoBtn': 'Source code',
      'dl.step1Title': 'Clone the repository',
      'dl.step2Title': 'Run tests & build APK',
      'dl.step2Text': 'Execute <code>./gradlew testDebugUnitTest assembleDebug</code> (requires JDK 17+ and Android SDK API 37).',
      'dl.step3Title': 'Pick your feed sources',
      'dl.step3Text': 'Select SFW or 18+ sources during onboarding. Optional <strong>Rule34 / Gelbooru</strong> keys can be added later via Smart Paste.',
      'footer.repo': 'Repository',
      'footer.releases': 'Releases',
      'footer.changelog': 'Changelog',
      'footer.readme': 'Docs',
      'aria.mainNav': 'Main navigation',
      'aria.paletteCycle': 'Cycle brand palette',
      'aria.themeToggle': 'Toggle theme',
      'aria.stats': 'Exprule highlights',
      'aria.phoneDemo': 'Interactive Exprule app preview',
      'aria.openSearch': 'Open tag search',
      'aria.blurToggle': 'Toggle feed privacy blur',
      'aria.gridToggle': 'Switch grid column count',
      'aria.sortGroup': 'Feed filters and sorting',
      'aria.shuffle': 'Shuffle feed',
      'aria.tagInput': 'Search tags',
      'aria.applyTag': 'Apply tag',
      'aria.themeGroup': 'Choose theme',
      'aria.phoneNav': 'Exprule preview navigation',
      'aria.paletteBar': 'Exprule brand palette',
      'aria.labTabs': 'Exprule overview sections',
      'aria.shot0': 'Zoom feed screenshot',
      'aria.shot1': 'Zoom tag search screenshot',
      'aria.shot2': 'Zoom favorites screenshot',
      'aria.shot3': 'Zoom settings screenshot',
      'aria.apiSource': 'API source',
      'aria.installSteps': 'How to build and configure Exprule',
      'aria.close': 'Close',
      'aria.prevShot': 'Previous screenshot',
      'aria.nextShot': 'Next screenshot',
      'title.palette': 'Palette',
      'title.theme': 'Theme',
      'title.blur': 'Blur',
    },
  };

  let currentLang = (() => {
    try {
      const saved = localStorage.getItem('exprule-lang');
      if (saved === 'ru' || saved === 'en') return saved;
    } catch (_) {}
    return 'ru';
  })();

  let currentVersion = 'v2.0.0';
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
  let showFab = true;
  let activeFilterTag = '';
  let favIds = new Set([102, 104]);
  let shuffledIds = DEMO_POSTS.map((p) => p.id);
  let activeShotIndex = 0;
  let activeApiHost = 'rule34';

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

    document.querySelectorAll('[data-i18n-aria-label]').forEach((el) => {
      const key = el.getAttribute('data-i18n-aria-label');
      el.setAttribute('aria-label', t(key));
    });

    document.querySelectorAll('[data-i18n-title]').forEach((el) => {
      const key = el.getAttribute('data-i18n-title');
      el.setAttribute('title', t(key));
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
    const badgeText = post.story ? t('phone.storyBadge') : post.badge;
    const badgeClass = post.story ? 'art-card__badge art-card__badge--story' : 'art-card__badge';
    return `
      <article class="art-card" style="aspect-ratio:${post.ratio}">
        <div class="art-card__media-bg" style="width:100%;height:100%">
          <div class="art-card__canvas" style="width:100%;height:100%">
            ${makeArtworkSvg(post)}
          </div>
          ${badgeText ? `<span class="${badgeClass}">${badgeText}</span>` : ''}
          <span class="art-card__source">${post.source}</span>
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
    if (currentSort === 'stories') {
      list = list.filter((p) => p.story);
    } else if (activeFilterTag && activeFilterTag !== '-ai_generated') {
      const needle = activeFilterTag.toLowerCase();
      const filtered = list.filter(
        (p) => p.tag.includes(needle) || needle.includes('highres') || needle.includes('score:>'),
      );
      if (filtered.length) list = filtered;
    }
    if (currentSort === 'top') {
      list.sort((a, b) => b.score - a.score);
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
    const diceBtn = document.getElementById('phoneDiceBtn');

    if (diceBtn) diceBtn.hidden = !showFab;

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

  // ---- Smart Paste API Parser (Rule34 & Gelbooru) ----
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

    const base = API_HOSTS[activeApiHost] || API_HOSTS.rule34;
    const parsed = parseCredentialString(input.value);
    if (parsed) {
      const masked = maskKey(parsed.apiKey);
      badge.textContent = t('api.statusOk');
      badge.classList.add('is-ok');
      badge.classList.remove('is-err');
      userEl.textContent = parsed.userId;
      keyEl.textContent = masked;
      urlEl.textContent = `${base}?page=dapi&s=post&q=index&json=1&user_id=${parsed.userId}&api_key=${masked}`;
    } else {
      badge.textContent = t('api.statusErr');
      badge.classList.remove('is-ok');
      badge.classList.add('is-err');
      userEl.textContent = '—';
      keyEl.textContent = '—';
      urlEl.textContent = `${base}?page=dapi&s=post&q=index&json=1`;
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

  document.getElementById('phoneFabSwitch')?.addEventListener('change', (e) => {
    showFab = e.target.checked;
    renderDemoGrids();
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
    currentSort = activeFilterTag.includes('comic') ? 'stories' : 'newest';
    document.querySelectorAll('.phone-chip').forEach((c) => {
      c.classList.toggle('is-active', c.getAttribute('data-sort') === currentSort);
    });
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
  document.querySelectorAll('[data-api-host]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const host = btn.getAttribute('data-api-host');
      if (host && API_HOSTS[host]) {
        activeApiHost = host;
        document.querySelectorAll('[data-api-host]').forEach((b) => b.classList.toggle('is-active', b === btn));
        parseAndRenderApi();
      }
    });
  });

  document.getElementById('apiRawInput')?.addEventListener('input', parseAndRenderApi);
  document.querySelectorAll('[data-api-sample]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const input = document.getElementById('apiRawInput');
      if (input) {
        const sample = btn.getAttribute('data-api-sample') || '';
        input.value = sample;
        if (sample.includes('gelbooru.com')) {
          activeApiHost = 'gelbooru';
          document.querySelectorAll('[data-api-host]').forEach((b) => {
            b.classList.toggle('is-active', b.getAttribute('data-api-host') === 'gelbooru');
          });
        }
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
