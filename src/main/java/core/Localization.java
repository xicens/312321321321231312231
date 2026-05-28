package core;

import enums.Language;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Localization {
   private static final Localization INSTANCE = new Localization();
   private volatile Language Hz = Language.ENGLISH;
   private final Map<String, String> azN = new ConcurrentHashMap<String, String>();
   private final List<Runnable> uY = new CopyOnWriteArrayList<Runnable>();
   private volatile boolean akT = false;

   private static final Map<String, String> FALLBACK_EN = buildFallbackEn();

   private static Map<String, String> buildFallbackEn() {
      HashMap<String, String> hashmap = new HashMap<String, String>();
      hashmap.put("Ð‘Ð»ÑŽÑ€ GUI", "GUI blur");
      hashmap.put("Ð Ð°Ð·Ð¼Ñ‹Ñ‚Ð¸Ðµ Ñ„Ð¾Ð½Ð° Ð¿Ñ€Ð¸ Ð¾Ñ‚ÐºÑ€Ñ‹Ñ‚Ð¾Ð¼ ClickGUI", "Blur the background behind ClickGUI");
      hashmap.put("Ð‘Ð»ÑŽÑ€ ÐºÐ°ÑÑ‚Ð¾Ð¼ Ð¸Ð½Ð²", "Custom inventory blur");
      hashmap.put("Ð Ð°Ð·Ð¼Ñ‹Ñ‚Ð¸Ðµ Ñ„Ð¾Ð½Ð° Ð² ÐºÐ°ÑÑ‚Ð¾Ð¼Ð½Ð¾Ð¼ Ð¸Ð½Ð²ÐµÐ½Ñ‚Ð°Ñ€Ðµ", "Blur the background in the custom inventory");
      hashmap.put("Ð¡Ð»Ð¸ÑÐºÐ“ÑƒÐ¸", "Click GUI");
      hashmap.put("ÐžÑ‚ÐºÑ€Ñ‹Ñ‚ÑŒ/Ð·Ð°ÐºÑ€Ñ‹Ñ‚ÑŒ Ð¼ÐµÐ½ÑŽ", "Open or close the client menu");
      hashmap.put("Комбат", "Combat");
      hashmap.put("Движение", "Movement");
      hashmap.put("Игрок", "Player");
      hashmap.put("Рендер", "Render");
      hashmap.put("Визуал", "Visual");
      hashmap.put("Частицы", "Particles");
      hashmap.put("Клиент", "Client");
      hashmap.put("Здесь пока нет", "No settings here yet");
      hashmap.put("настроек", "settings");
      hashmap.put("Введите ваш поисковой запрос...", "Enter your search query...");
      hashmap.put("КейБиндз", "Keybinds");
      hashmap.put("Потионз", "Potions");
      hashmap.put("Стафф лист", "Staff List");
      hashmap.put("Выключить модуль", "Disable module");
      hashmap.put("Включить модуль", "Enable module");
      hashmap.put("Убрать из избранного", "Remove from favourites");
      hashmap.put("Добавить в избранное", "Add to favourites");
      hashmap.put("Клавиша включения", "Toggle key");
      hashmap.put("БлоскЕЗП", "Block ESP");
      hashmap.put("НоЗерверРотате", "No Server Rotate");
      hashmap.put("АутоТотем", "Auto Totem");
      hashmap.put("ЗхошИнвизибле", "Show Invisible");
      hashmap.put("Трасерз", "Tracers");
      hashmap.put("Хитбо$Тшеакз", "Hitbox Tweaks");
      hashmap.put("АустионХелпер", "Auction Helper");
      hashmap.put("ФрееСам", "Free Cam");
      hashmap.put("Транзлатор", "Translator");
      hashmap.put("АнтиБот", "Anti Bot");
      hashmap.put("Шайпоинтз", "Waypoints");
      hashmap.put("ЗшингАниматион", "Swing Animation");
      hashmap.put("Тражесториез", "Trajectories");
      hashmap.put("ПлайерСхамз", "Player Chams");
      hashmap.put("ПлайерЕЗП", "Player ESP");
      hashmap.put("ТриггерБот", "Trigger Bot");
      hashmap.put("Хитбо$", "Hitbox");
      hashmap.put("Показывать ценные блоки сквозь стены", "Show valuable blocks through walls");
      hashmap.put("Отменяет принудительный поворот камеры от сервера", "Cancels server-forced camera rotation");
      hashmap.put("Автоматически устанавливает тотем бессмертия в руку", "Automatically puts a totem of undying in your hand");
      hashmap.put("Показывает невидимых игроков", "Shows invisible players");
      hashmap.put("Рисует линии к игрокам", "Draws lines to players");
      hashmap.put("Показывает имена игроков и их здоровье", "Shows player names and health");
      hashmap.put("манипуляции с хитбоксом", "Hitbox tweaks");
      hashmap.put("Подсветка лучших предметов на аукционе.", "Highlights best items on the auction.");
      hashmap.put("Бесплатный кам", "Free cam");
      hashmap.put("Перевод сообщений. СКМ по сообщению / Ctrl+T", "Translate messages. MMB on message / Ctrl+T");
      hashmap.put("Игнорирует ботов от анти-читов", "Ignores anti-cheat bots");
      hashmap.put("Точки в мире по координатам. .wp", "World waypoints by coordinates. .wp");
      hashmap.put("Меняет анимацию удара", "Changes attack swing animation");
      hashmap.put("Показывает предполагаемую траекторию полёта снарядов", "Shows projected projectile trajectory");
      hashmap.put("Рендерит игроков сквозь стены", "Renders players through walls");
      hashmap.put("Показывать игроков сквозь стены", "Show players through walls");
      hashmap.put("Автоматически бьёт игрока, который попадает под прицел", "Automatically hits the player under crosshair");
      hashmap.put("Увеличивает размер хитбокса игрока", "Increases player hitbox size");
      hashmap.put("Режим ESP", "ESP mode");
      hashmap.put("Режим отображения ESP", "ESP display mode");
      hashmap.put("Ящик", "Box");
      hashmap.put("Углы", "Corners");
      hashmap.put("Заливка", "Fill");
      hashmap.put("Размер углов", "Corner size");
      hashmap.put("Размер углов ESP", "ESP corner size");
      hashmap.put("Дальность", "Range");
      hashmap.put("Дальность поиска блоков", "Block search range");
      hashmap.put("Прозрачность заливки", "Fill opacity");
      hashmap.put("Прозрачность заливки блоков", "Block fill opacity");
      hashmap.put("Список блоков", "Block list");
      hashmap.put("Управление блоками для ESP", "Blocks to show in ESP");
      hashmap.put("Задержка", "Delay");
      hashmap.put("Диапазон заморозки пакетов (мс)", "Packet freeze range (ms)");
      hashmap.put("Показать серверную позицию", "Show server position");
      hashmap.put("Отображает вашу модельку на сервере", "Shows your model on the server");
      hashmap.put("мс", "ms");
      hashmap.put("Режим отображения", "Display mode");
      hashmap.put("Линии или стрелки", "Lines or arrows");
      hashmap.put("Линии", "Lines");
      hashmap.put("Стрелки", "Arrows");
      hashmap.put("Стиль стрелки", "Arrow style");
      hashmap.put("Выбор между обычной и заполненной стрелкой", "Normal or filled arrow");
      hashmap.put("Обычные", "Normal");
      hashmap.put("Заполненные", "Filled");
      hashmap.put("Цвет", "Color");
      hashmap.put("Цвет линий к игрокам", "Line color to players");
      hashmap.put("Цвет для друзей", "Color for friends");
      hashmap.put("Цвет линий к друзьям", "Line color to friends");
      hashmap.put("Показывать друзей", "Show friends");
      hashmap.put("Отображать друзей", "Show friends");
      hashmap.put("Макс. дистанция", "Max distance");
      hashmap.put("Максимальная дистанция отображения", "Max display distance");
      hashmap.put("Размер стрелки", "Arrow size");
      hashmap.put("Размер стрелок", "Arrow size");
      hashmap.put("Радиус стрелок", "Arrow radius");
      hashmap.put("Радиус круга стрелок", "Arrow circle radius");
      hashmap.put("Показывать имена", "Show names");
      hashmap.put("Отображать ники игроков", "Show player names");
      hashmap.put("Показывать дистанцию", "Show distance");
      hashmap.put("Отображать расстояние до игроков", "Show distance to players");
      hashmap.put("Размер текста", "Text size");
      hashmap.put("Размер шрифта", "Font size");
      hashmap.put("Альфа", "Alpha");
      hashmap.put("Прозрачность модельки", "Model transparency");
      hashmap.put("Минимальное HP", "Min health");
      hashmap.put("HP при котором возьмется тотем", "Health threshold to take totem");
      hashmap.put("Приоритет обычных", "Prioritize unenchanted");
      hashmap.put("Сначала брать незачарённые тотемы, зачарённые — в последнюю очередь", "Take unenchanted totems first, enchanted last");
      hashmap.put("Кристаллы", "Crystals");
      hashmap.put("Брать тотем при кристалле рядом", "Take totem when crystal nearby");
      hashmap.put("Дист. кристаллов", "Crystal distance");
      hashmap.put("Максимальная дистанция до кристалла", "Max distance to crystal");
      hashmap.put("ТНТ", "TNT");
      hashmap.put("Брать тотем при активированном ТНТ рядом", "Take totem when TNT active nearby");
      hashmap.put("Дист. ТНТ", "TNT distance");
      hashmap.put("Максимальная дистанция до ТНТ", "Max distance to TNT");
      hashmap.put("Фьюз ТНТ", "TNT fuse");
      hashmap.put("Максимальный оставшийся фьюз для срабатывания", "Max remaining fuse to trigger");
      hashmap.put(" блоков", " blocks");
      hashmap.put(" тиков", " ticks");
      hashmap.put("Размер", "Size");
      hashmap.put("Масштаб имени игрока", "Player name scale");
      hashmap.put("Прозрачность фона", "Background opacity");
      hashmap.put("Показывать броню", "Show armor");
      hashmap.put("Отображать броню игрока", "Show player armor");
      hashmap.put("Показывать предметы в руках", "Show hand items");
      hashmap.put("Отображать предметы в руках игрока", "Show player hand items");
      hashmap.put("Режим HP", "Health mode");
      hashmap.put("Способ отображения здоровья", "Health display style");
      hashmap.put("Очки здоровья", "Health points");
      hashmap.put("Сердца", "Hearts");
      hashmap.put("Обход HP", "HP bypass");
      hashmap.put("Режим получения реального HP", "Real HP mode");
      hashmap.put("Выкл", "Off");
      hashmap.put("Процент", "Percent");
      hashmap.put("Отображать донат", "Show donate");
      hashmap.put("Показывать ранг/донат перед ником", "Show rank/donate before name");
      hashmap.put("Отображение", "Display");
      hashmap.put("Настройки рендера", "Render settings");
      hashmap.put("Статичный размер", "Static size");
      hashmap.put("Размер не зависит от дистанции", "Size independent of distance");
      hashmap.put("Показывать себя", "Show self");
      hashmap.put("Отображать себя", "Show self");
      hashmap.put("Цвет друга", "Friend color");
      hashmap.put("Цвет хитбокса для друзей", "Hitbox color for friends");
      hashmap.put("Цвет игрока", "Player color");
      hashmap.put("Цвет хитбокса для остальных игроков", "Hitbox color for other players");
      hashmap.put("Подсветка при наводке", "Highlight on hover");
      hashmap.put("Менять цвет хитбокса при наведении прицела", "Change hitbox color when aiming at target");
      hashmap.put("Цвет наводки", "Hover color");
      hashmap.put("Цвет хитбокса при наведении прицела", "Hitbox color when aiming");
      hashmap.put("Анимация при ударе", "Hit animation");
      hashmap.put("Анимация хитбокса при попадании", "Hitbox animation on hit");
      hashmap.put("Цвет удара", "Hit color");
      hashmap.put("Цвет подсветки хитбокса при ударе", "Hitbox highlight color on hit");
      hashmap.put("Время", "Time");
      hashmap.put("Длительность анимации удара (мс)", "Hit animation duration (ms)");
      hashmap.put("Начало затухания", "Fade start");
      hashmap.put("Момент начала затухания анимации (%)", "When hit animation starts fading (%)");
      hashmap.put("Отключать при уроне", "Disable on damage");
      hashmap.put("Автоматически отключать при получении урона", "Auto disable when taking damage");
      hashmap.put("Скорость движения", "Move speed");
      hashmap.put("Обычная скорость движения в FreeCam", "Normal FreeCam move speed");
      hashmap.put("Быстрая скорость", "Fast speed");
      hashmap.put("Скорость движения при спринте", "Move speed when sprinting");
      hashmap.put("Самый дешевый предмет", "Cheapest item");
      hashmap.put("Экономичный предмет", "Economic item");
      hashmap.put("Цвет стрелки", "Arrow color");
      hashmap.put("Цвет текста", "Text color");
      hashmap.put("Показывать точку приземления", "Show landing point");
      hashmap.put("Отображать крестик в точке приземления", "Show cross at landing point");
      hashmap.put("Цвет приземления", "Landing color");
      hashmap.put("Цвет крестика приземления", "Landing cross color");
      hashmap.put("Сила", "Strength");
      hashmap.put("сила взмаха", "Swing strength");
      hashmap.put("Только в главной руке", "Main hand only");
      hashmap.put("только в главной руке", "Main hand only");
      hashmap.put("Сила плавности", "Smooth strength");
      hashmap.put("скорость плавности", "Smooth speed");
      hashmap.put("Только с Аura", "Only with Aura");
      hashmap.put("работает только когда Аura включена", "Only when Aura is enabled");
      hashmap.put("Удалять из мира", "Remove from world");
      hashmap.put("Полностью скрывает обнаруженных ботов.", "Fully hides detected bots.");
      hashmap.put("Режим", "Mode");
      hashmap.put("Бокс", "Box");
      hashmap.put("Толщина линии", "Line width");
      hashmap.put("Толщина линий", "Line width");
      hashmap.put("Цвет линий", "Line color");
      hashmap.put("Показывать скелет", "Show skeleton");
      hashmap.put("скелет", "skeleton");
      hashmap.put("Цели", "Targets");
      hashmap.put("Выбор типа целей для атаки", "Target type for attack");
      hashmap.put("Все", "All");
      hashmap.put("Только игроки", "Players only");
      hashmap.put("Только мобы", "Mobs only");
      hashmap.put("Режим атаки", "Attack mode");
      hashmap.put("Выбор режима атаки", "Attack mode");
      hashmap.put("Криты", "Crits");
      hashmap.put("Умный", "Smart");
      hashmap.put("Режим PvP", "PvP mode");
      hashmap.put("1.8 - мгновенные атаки без кулдауна, 1.9+ - ждёт перезарядку атаки", "1.8: instant attacks, 1.9+: wait for attack cooldown");
      hashmap.put("Управление спринтом", "Sprint control");
      hashmap.put("Автоматически управлять спринтом при атаке", "Auto control sprint when attacking");
      hashmap.put("ТПС Синк", "TPS sync");
      hashmap.put("Синхронизация с ТПС сервера", "Sync with server TPS");
      hashmap.put("Кастомная задержка", "Custom delay");
      hashmap.put("Включить ручную настройку задержки перед ударом", "Enable manual delay before hit");
      hashmap.put("Доп. Задержка", "Extra delay");
      hashmap.put("Задержка перед ударом после остановки спринта (0 = мгновенно)", "Delay after sprint stop before hit (0 = instant)");
      hashmap.put("Только с оружием", "Weapon only");
      hashmap.put("бить только с оружием", "Only hit with weapon");
      hashmap.put("Синхронизация с ХитБокс", "Hitbox sync");
      hashmap.put("Учитывать настройки модуля Хитбокс при атаке", "Use Hitbox module settings when attacking");
      hashmap.put("Дистанция атаки", "Attack distance");
      hashmap.put("Максимальная дистанция атаки", "Max attack distance");
      hashmap.put("Атаковать невидимых", "Attack invisible");
      hashmap.put("Атаковать невидимые цели", "Attack invisible targets");
      hashmap.put("Невидимых с бронёй", "Invisible with armor");
      hashmap.put("Атаковать невидимых только если на них броня", "Attack invisible only if they have armor");
      hashmap.put("Только в броне", "Armored only");
      hashmap.put("Атаковать игроков только если на них броня", "Attack only armored players");
      hashmap.put("Проверка прямой видимости", "Line of sight check");
      hashmap.put("Атаковать только видимые цели", "Attack only visible targets");
      hashmap.put("Проверка блокирующих блоков", "Blocking blocks check");
      hashmap.put("Не атаковать, если цель в блокирующих блоках", "Don't attack if target in blocking blocks");
      hashmap.put("Шум", "Noise");
      hashmap.put("Добавляет случайный разброс к таймингу удара", "Adds random spread to hit timing");
      hashmap.put("Диапазон шума", "Noise range");
      hashmap.put("Максимальный разброс задержки удара (в мс)", "Max hit delay spread (ms)");
      hashmap.put("Промахи", "Misses");
      hashmap.put("Разрешить случайные промахи", "Allow random misses");
      hashmap.put("Шанс промаха", "Miss chance");
      hashmap.put("Вероятность промаха (в %)", "Miss chance (%)");
      hashmap.put("Какие сущности увеличивать", "Which entities to enlarge");
      hashmap.put("Мобы", "Mobs");
      hashmap.put("Игроки", "Players");
      hashmap.put("Работает только при оружии в руке", "Only when holding weapon");
      hashmap.put("Только на противнике", "Target only");
      hashmap.put("Увеличивать хитбокс только для последней атакованной цели", "Enlarge hitbox only for last attacked target");
      hashmap.put("Время сброса", "Reset time");
      hashmap.put("Время в секундах до сброса цели", "Time in seconds until target reset");
      hashmap.put("Невидимый хитбокс", "Invisible hitbox");
      hashmap.put("Не показывать увеличенный хитбокс", "Don't show enlarged hitbox");
      hashmap.put("Скрыть индикатор", "Hide indicator");
      hashmap.put("Скрыть индикатор атаки на увеличенном хитбоксе", "Hide attack indicator on enlarged hitbox");
      hashmap.put("Настройки размера", "Size settings");
      hashmap.put("Параметры хитбокса", "Hitbox parameters");
      hashmap.put("Фиксированный размер", "Fixed size");
      hashmap.put("Использовать фиксированный размер хитбокса", "Use fixed hitbox size");
      hashmap.put("Фикс. размер", "Fixed size");
      hashmap.put("Фиксированный размер хитбокса", "Hitbox fixed size");
      hashmap.put("Мин. размер", "Min size");
      hashmap.put("Минимальный размер хитбокса", "Min hitbox size");
      hashmap.put("Макс. размер", "Max size");
      hashmap.put("Максимальный размер хитбокса", "Max hitbox size");
      hashmap.put("Шаг", "Step");
      hashmap.put("Шаг изменения размера", "Size change step");
      hashmap.put("Анимация", "Animation");
      hashmap.put("Плавное изменение размера хитбокса", "Smooth hitbox size change");
      hashmap.put("Размер хитбокса", "Hitbox size");
      hashmap.put("Скорость анимации", "Animation speed");
      hashmap.put("Скорость плавного изменения размера хитбокса", "Smooth hitbox size change speed");
      hashmap.put("Режим ротации", "Rotation mode");
      hashmap.put("Тип ротации обхода", "Bypass rotation type");
      hashmap.put("Обычная", "Normal");
      hashmap.put("Новая", "New");
      hashmap.put("Настройки обхода", "Bypass settings");
      hashmap.put("Автоматическое наведение на цель", "Auto aim at target");
      hashmap.put("Обход", "Bypass");
      hashmap.put("Включить автоприцел на цели", "Enable auto aim on target");
      hashmap.put("Анти-Reach", "Anti-Reach");
      hashmap.put("Отменяет атаки дальше 3 блоков при увеличенном хитбоксе", "Cancels attacks beyond 3 blocks with enlarged hitbox");
      hashmap.put("Фейк свинг", "Fake swing");
      hashmap.put("Визуальный свинг при отмене удара", "Visual swing when attack cancelled");
      hashmap.put("Дистанция", "Distance");
      hashmap.put("Дистанция поиска цели", "Target search distance");
      hashmap.put("Скорость наводки", "Aim speed");
      hashmap.put("Скорость наведения на оригинальный хитбокс и возврата", "Speed to aim at original hitbox and return");
      hashmap.put("Скорость слежения", "Tracking speed");
      hashmap.put("Скорость поворота камеры при движении цели", "Camera turn speed when target moves");
      hashmap.put("Горячие клавиши", "Hotkeys");
      hashmap.put("Кнопки управления размером", "Size control keys");
      hashmap.put("Сбросить размер", "Reset size");
      hashmap.put("Сбросить размер хитбокса", "Reset hitbox size");
      hashmap.put("Увеличить размер", "Increase size");
      hashmap.put("Увеличить хитбокс", "Increase hitbox");
      hashmap.put("Уменьшить размер", "Decrease size");
      hashmap.put("Уменьшить хитбокс", "Decrease hitbox");
      hashmap.put("Дистанция Анти-Reach", "Anti-Reach distance");
      hashmap.put("Максимальная дистанция для атаки при увеличенном хитбоксе", "Max attack distance with enlarged hitbox");
      hashmap.put("Язык перевода", "Translation language");
      hashmap.put("На какой язык переводить (для СКМ по сообщению)", "Target language (for MMB on message)");
      hashmap.put("Обзор", "Overview");
      hashmap.put("Поиск...", "Search...");
      hashmap.put("Друзья", "Friends");
      hashmap.put("Конфиги", "Configs");
      hashmap.put("Выбор блока", "Block selection");
      hashmap.put("Добавить блок", "Add block");
      hashmap.put("Здесь будет список друзей", "Friends list will appear here");
      hashmap.put("Здесь пока нет избранных модулей", "No favourite modules yet");
      hashmap.put("Закрыть группу настроек", "Close settings group");
      hashmap.put("Группа настроек: ", "Settings group: ");
      hashmap.put("Новая конфигурация", "New configuration");
      hashmap.put("Конфигурация", "Configuration");
      hashmap.put("Ошибка при экспорте", "Export error");
      hashmap.put("Сохранено", "Saved");
      hashmap.put("Ошибка при сохранении", "Save error");
      hashmap.put("Введите никнейм...", "Enter nickname...");
      hashmap.put("Введите ключ конфигурации...", "Enter config key...");
      hashmap.put("Выберите предмет для колеса", "Select item for wheel");
      hashmap.put("Выкинуть все предметы", "Drop all items");
      hashmap.put("Цвет блока", "Block color");
      hashmap.put("Переведено (", "Translated (");
      hashmap.put("Сообщение скопировано в буфер обмена", "Message copied to clipboard");
      hashmap.put("Скопирован!", "Copied!");
      hashmap.put("Нет", "None");
      hashmap.put("БлоскОутлине", "Block Outline");
      hashmap.put("Подсвечивает выбранный блок", "Highlights selected block");
      hashmap.put("Партислез", "Particles");
      hashmap.put("Создает летающие анимированные кубы вокруг игрока", "Creates flying animated cubes around player");
      hashmap.put("ИтемРадиуз", "Item Radius");
      hashmap.put("Отображает радиус действия предметов", "Shows item effect radius");
      hashmap.put("Тип частиц", "Particle type");
      hashmap.put("Кубы", "Cubes");
      hashmap.put("Треугольники", "Triangles");
      hashmap.put("Шарики", "Spheres");
      hashmap.put("Кометы", "Comets");
      hashmap.put("Предметы", "Items");
      hashmap.put("Какие предметы отслеживать", "Which items to track");
      hashmap.put("Дезка", "Ender");
      hashmap.put("Око Эндера — радиус 10", "Eye of Ender — radius 10");
      hashmap.put("Явка", "Sugar");
      hashmap.put("Сахар — радиус 10", "Sugar — radius 10");
      hashmap.put("Трапка", "Scrap");
      hashmap.put("Незеритовый скрап — куб 4x4", "Netherite scrap — 4x4 cube");
      hashmap.put("Пласт", "Kelp");
      hashmap.put("Сушёная ламинария — плоскость", "Dried kelp — plane");
      hashmap.put("можно юзать", "optional");
      hashmap.put("Показывать скелет", "Show skeleton");
      hashmap.put("Показывать ценные блоки сквозь стены", "Show valuable blocks through walls");
      hashmap.put("Режим отображения контура", "Outline display mode");
      hashmap.put("Включить заливку блока", "Enable block fill");
      hashmap.put("Очки здоровья", "Health points");
      hashmap.put("название", "name");
      hashmap.put("предметы", "items");
      hashmap.put("Клавиша включения", "Toggle key");
      hashmap.put("МасеЗшап", "Mace Swap");
      hashmap.put("СризталТап", "Crystal Tap");
      hashmap.put("АнсхорТап", "Anchor Tap");
      hashmap.put("ЗхиепдБреакер", "Shield Breaker");
      hashmap.put("АимАззизт", "Aim Assist");
      hashmap.put("Аупа", "Aura");
      hashmap.put("Триггер", "Trigger");
      hashmap.put("Хитбокс", "Hitbox");
      hashmap.put("АутоТотем", "Auto Totem");
      hashmap.put("Авто Тотем", "Auto Totem");
      hashmap.put("Окружение", "Environment");
      hashmap.put("Друзья", "Friends");
      hashmap.put("Конфигурации", "Configs");
      hashmap.put("Все", "All");
      hashmap.put("Локализация", "Localization");
      hashmap.put("Язык интерфейса", "Interface language");
      hashmap.put("Русский", "Russian");
      hashmap.put("Английский", "English");
      hashmap.put("СлискГуи", "Click GUI");
      hashmap.put("Открыть/закрыть меню", "Open/close menu");
      hashmap.put("ЖумпПартислез", "Jump Particles");
      hashmap.put("Создает эффектные частицы или волны при прыжке", "Creates particles or waves on jump");
      hashmap.put("ТаргетЕЗП", "Target ESP");
      hashmap.put("Подсвечивает цель при ударе", "Highlights target on hit");
      hashmap.put("ПлайерОутлинез", "Player Outlines");
      hashmap.put("Обводка контура игрока через ванильный эффект свечения", "Player outline via vanilla glow");
      hashmap.put("АутоСарт", "Auto Cart");
      hashmap.put("Автоматически ставит рельсы, вагонетку и стреляет из лука", "Auto place rails, cart and shoot bow");
      hashmap.put("ПеарлТрасер", "Pearl Tracer");
      hashmap.put("Показывает траекторию полёта пёрлов и место их приземления", "Shows pearl trajectory and landing");
      hashmap.put("ИтемЕЗП", "Item ESP");
      hashmap.put("Показывать предметы сквозь стены", "Show items through walls");
      hashmap.put("АутоАссепт", "Auto Accept");
      hashmap.put("Автоматически принимает запросы на телепортацию", "Auto accept teleport requests");
      hashmap.put("АутоЗшап", "Auto Swap");
      hashmap.put("Автоматическая смена предметов.", "Automatic item switching.");
      hashmap.put("Автоматически бьёт игроков", "Automatically hits players");
      hashmap.put("КейПеарл", "Key Pearl");
      hashmap.put("Использование эндер жемчугов по клавише", "Use ender pearls on key");
      hashmap.put("ИнвМове", "Inv Move");
      hashmap.put("Позволяет ходить с открытым инвентарём", "Walk with inventory open");
      hashmap.put("АБ Raidmine", "AB Raidmine");
      hashmap.put("Автоматическая покупка предметов на аукционе", "Auto buy items on auction");
      hashmap.put("СузтомФог", "Custom Fog");
      hashmap.put("Кастомный туман с настройками цвета и дистанции", "Custom fog with color and distance");
      hashmap.put("Zоом", "Zoom");
      hashmap.put("Плавное приближение камеры (зажатие клавиши)", "Smooth camera zoom (hold key)");
      hashmap.put("ШорлдТинт", "World Tint");
      hashmap.put("Меняет цвет мира", "Changes world color");
      hashmap.put("ШиндСхарге", "Wind Charge");
      hashmap.put("Автоматический бросок заряда ветра", "Auto throw wind charge");
      hashmap.put("ВиешМодел", "View Model");
      hashmap.put("Позволяет изменять позицию, размер и поворот рук", "Change hand position, size and rotation");
      hashmap.put("Траилз", "Trails");
      hashmap.put("Создает след из частиц за игроком", "Particle trail behind player");
      hashmap.put("ТабТшеакз", "Tab Tweaks");
      hashmap.put("Утилита для таба", "Tab list utility");
      hashmap.put("Зпринт", "Sprint");
      hashmap.put("Автоматически прожимает спринт", "Auto sprint");
      hashmap.put("Зпидер", "Spider");
      hashmap.put("Позволяет лазить по стенам, для активации нужны блоки в слоте", "Climb walls, blocks in slot required");
      hashmap.put("Зпеед", "Speed");
      hashmap.put("ускоряет вас (только грим античит)", "Speeds you up (Grim anticheat only)");
      hashmap.put("ЗхифтТап", "Shift Tap");
      hashmap.put("ЗхиелдБреакер", "Shield Breaker");
      hashmap.put("Автоматически ломает щит противника", "Auto break enemy shield");
      hashmap.put("Протест", "Protest");
      hashmap.put("Прячет ваше имя", "Hides your name");
      hashmap.put("ПлайерЗсалер", "Player Scaler");
      hashmap.put("Изменяет размер других игроков", "Changes other players' size");
      hashmap.put("ПеарлПартислез", "Pearl Particles");
      hashmap.put("Создает след из частиц за эндер-пёрлом", "Particle trail behind pearl");
      hashmap.put("Паррот", "Parrot");
      hashmap.put("Рендер птички-скуфа на плече", "Render parrot on shoulder");
      hashmap.put("Панис", "Panic");
      hashmap.put("Отключает все функции до перезапуска", "Disables all features until restart");
      hashmap.put("НоШеб", "No Web");
      hashmap.put("Позволяет ходить через паутину", "Walk through cobwebs");
      hashmap.put("НоЗлош", "No Slow");
      hashmap.put("Отключает замедление при использовании предметов", "No slow when using items");
      hashmap.put("НоПузх", "No Push");
      hashmap.put("Отключает коллизию", "Disables collision");
      hashmap.put("НоОверлай", "No Overlay");
      hashmap.put("Отключает рендер на экране", "Disables screen overlay");
      hashmap.put("НоЖумпДелай", "No Jump Delay");
      hashmap.put("Отключение задержки прыжка", "No jump delay");
      hashmap.put("НоАрморЗтанд", "No Armor Stand");
      hashmap.put("Модуль для отключения взаимодействия со стойками", "Disable armor stand interaction");
      hashmap.put("МСФ", "MCF");
      hashmap.put("Добавление в друзья по нажатию кнопки. Команды: .friend", "Add friends by key. Commands: .friend");
      hashmap.put("При ударе мечем, модуль свапнет на булаву, урон увеличится на 1-2 единицы. Рабоатет на серверах 1.21+", "Swap to mace on hit for +1-2 damage. 1.21+");
      hashmap.put("ЛагРанге", "Lag Range");
      hashmap.put("Задерживает отправку пакетов рядом с игроками", "Delays packets near players");
      hashmap.put("ЖумпРезет", "Jump Reset");
      hashmap.put("Прыгает при получении урона от игрока", "Jump on player damage");
      hashmap.put("ИтемЗсроллер", "Item Scroller");
      hashmap.put("Перемещайте предметы, удерживая клавишу Shift и наводя курсор на ячейки.", "Move items with Shift + cursor on slots.");
      hashmap.put("Худ", "HUD");
      hashmap.put("Рендер определенных элементов на экране", "Render HUD elements");
      hashmap.put("ХитПартислез", "Hit Particles");
      hashmap.put("Создает эффектные частицы при ударе", "Particles on hit");
      hashmap.put("ХандТшеакз", "Hand Tweaks");
      hashmap.put("Манипуляции с рукой", "Hand tweaks");
      hashmap.put("ФуллБригхт", "Full Bright");
      hashmap.put("Даёт вам эффект ночного виденья", "Night vision effect");
      hashmap.put("ФазтУзе", "Fast Use");
      hashmap.put("Отключение задержки на пкм", "No right-click delay");
      hashmap.put("ФакеПлайер", "Fake Player");
      hashmap.put("Создаёт фейкового игрока", "Spawns fake player");
      hashmap.put("ФакеЛаг", "Fake Lag");
      hashmap.put("Задерживает отправку пакетов", "Delays packet send");
      hashmap.put("ЕмергенсйЗтоп", "Emergency Stop");
      hashmap.put("По бинду останавливает вас.", "Stops you on keybind.");
      hashmap.put("Переключение элитры по бинду", "Elytra swap on keybind");
      hashmap.put("СузтомТиме", "Custom Time");
      hashmap.put("Меняет время в мире на ваше", "Set world time");
      hashmap.put("Позволяет изменить тему", "Change theme");
      hashmap.put("СрйзталТап", "Crystal Tap");
      hashmap.put("автоматически ставит / взрывает кристал", "Auto place/break crystals");
      hashmap.put("СрйзталОпт", "Crystal Opt");
      hashmap.put("Оптимизация установки и уничтожения кристаллов", "Crystal place/break optimization");
      hashmap.put("СлеанХуд", "Clean HUD");
      hashmap.put("Отключает рендер элементы с худа", "Hides HUD elements");
      hashmap.put("СхезтЗтеалер", "Chest Stealer");
      hashmap.put("Автоматически забирает предметы из контейнеров", "Auto take items from containers");
      hashmap.put("СхатТшеакз", "Chat Tweaks");
      hashmap.put("Утилита для чата", "Chat utility");
      hashmap.put("Сапе", "Cape");
      hashmap.put("Кастомный плащ System", "Custom cape");
      hashmap.put("СамТшеакз", "Cam Tweaks");
      hashmap.put("Позволяет смотреть от ф5 через стены и менять анимацию", "F5 through walls, camera tweaks");
      hashmap.put("БоатФлй", "Boat Fly");
      hashmap.put("Позволяет двигаться на лодке сквозь блоки", "Boat flies through blocks");
      hashmap.put("Блинк", "Blink");
      hashmap.put("Замораживает модельку пока модуль включён", "Freezes position while enabled");
      hashmap.put("АутоТоол", "Auto Tool");
      hashmap.put("Автоматически меняет инструмент", "Auto switch tool");
      hashmap.put("АутоРезпашн", "Auto Respawn");
      hashmap.put("Автоматически возрождает игрока после смерти", "Auto respawn on death");
      hashmap.put("АутоЛеаве", "Auto Leave");
      hashmap.put("Автоматически выходит с сервера при приближении игрока, кристалла или ТНТ", "Auto leave when player/crystal/TNT near");
      hashmap.put("АутоХеалтхПот", "Auto Health Pot");
      hashmap.put("Автоматическое использование зелий исцеления", "Auto use health potions");
      hashmap.put("АзпестРатио", "Aspect Ratio");
      hashmap.put("Позволяет растягивать экран", "Stretch screen aspect");
      hashmap.put("автоматически заряжает и взрывает якорь", "Auto charge and explode anchor");
      hashmap.put("Замораживает игрока в воздухе", "Freezes player in air");
      hashmap.put("Плавно наводится на противника", "Smoothly aims at target");
      hashmap.put("Выбор алгоритма поворота камеры", "Camera rotation algorithm");
      hashmap.put("Выбор режима нанесения ударов", "Attack mode");
      hashmap.put("Только криты", "Crits only");
      hashmap.put("Смарт", "Smart");
      hashmap.put("Приоритет цели", "Target priority");
      hashmap.put("По какому критерию выбирать цель", "Target selection criteria");
      hashmap.put("Ближайший", "Closest");
      hashmap.put("Меньше HP", "Lowest HP");
      hashmap.put("Текущая цель", "Current target");
      hashmap.put("Задержка смены цели", "Target switch delay");
      hashmap.put("Время удержания текущей цели в тиках", "Ticks to keep current target");
      hashmap.put("Радиус атаки в блоках", "Attack radius in blocks");
      hashmap.put("Своя дистанция Y", "Custom Y distance");
      hashmap.put("Использовать отдельную дистанцию для вертикальной оси", "Separate vertical distance");
      hashmap.put("Дистанция Y", "Y distance");
      hashmap.put("Вертикальная дистанция атаки в блоках", "Vertical attack distance");
      hashmap.put("Пре-дистанция", "Pre-distance");
      hashmap.put("Дополнительная дистанция для раннего обнаружения целей", "Extra distance for early target detection");
      hashmap.put("Угол FOV", "FOV angle");
      hashmap.put("Угол обзора для поиска целей", "FOV for target search");
      hashmap.put("Наводить и атаковать только при оружии в руках", "Only aim/attack with weapon");
      hashmap.put("Ломать щит", "Break shield");
      hashmap.put("Автоматически ломает щит противника топором", "Auto break shield with axe");
      hashmap.put("Только игроки", "Players only");
      hashmap.put("Атаковать только игроков, игнорируя мобов", "Attack only players");
      hashmap.put("Атаковать только цели с надетой бронёй", "Attack only armored targets");
      hashmap.put("Проверка экрана", "Screen check");
      hashmap.put("Отключать при открытом интерфейсе", "Disable when GUI open");
      hashmap.put("Атака невидимых", "Attack invisible");
      hashmap.put("Атаковать невидимых игроков", "Attack invisible players");
      hashmap.put("Игнорировать правую руку", "Ignore offhand");
      hashmap.put("Игнорировать использование предметов игроком и целью (щит, еда)", "Ignore shield/food use");
      hashmap.put("Через стены", "Through walls");
      hashmap.put("Атаковать и наводиться на цели за блоками", "Attack/aim through blocks");
      hashmap.put("Мультипоинт", "Multipoint");
      hashmap.put("Наводиться на разные точки хитбокса", "Aim at different hitbox points");
      hashmap.put("Интервал смены точки", "Point switch interval");
      hashmap.put("Частота переключения точек мультипоинта в тиках", "Multipoint switch rate (ticks)");
      hashmap.put("Буст фейерверка", "Firework boost");
      hashmap.put("Множитель буста фейерверка (0 = без буста)", "Firework boost multiplier (0 = off)");
      hashmap.put("Синхронизация с TPS", "TPS sync");
      hashmap.put("Synchronize attack timing with server TPS", "Sync attack with server TPS");
      hashmap.put("Ватермарка", "Watermark");
      hashmap.put("Рендерить ватермарку?", "Render watermark?");
      hashmap.put("Настройки ватермарки", "Watermark settings");
      hashmap.put("Элементы ватермарки", "Watermark elements");
      hashmap.put("Показывать FPS", "Show FPS");
      hashmap.put("Показывать пинг", "Show ping");
      hashmap.put("Показывать TPS сервера", "Show server TPS");
      hashmap.put("Показывать текущее время", "Show current time");
      hashmap.put("Кейбинды", "Keybinds");
      hashmap.put("Рендерить кейбинды?", "Render keybinds?");
      hashmap.put("Визуалы в биндах", "Visuals in binds");
      hashmap.put("Показывать бинды на визуал-модули", "Show binds for visual modules");
      hashmap.put("Список стафа", "Staff list");
      hashmap.put("Рендерить список включенных модулей?", "Render enabled modules list?");
      hashmap.put("Эффекты зелий", "Potion effects");
      hashmap.put("Рендерить список активных зелий?", "Render active potions?");
      hashmap.put("Броня", "Armor");
      hashmap.put("Рендерить список брони?", "Render armor?");
      hashmap.put("ТаргетХуд", "Target HUD");
      hashmap.put("Рендерить список броню?", "Render target HUD?");
      hashmap.put("Кастом хотбар", "Custom hotbar");
      hashmap.put("Кастомный инв", "Custom inventory");
      hashmap.put("Насыщение", "Saturation");
      hashmap.put("Сбросить позиции HUD", "Reset HUD positions");
      hashmap.put("Сбросить все позиции HUD элементов на дефолтные", "Reset all HUD positions to default");
      hashmap.put("Клавиша зума", "Zoom key");
      hashmap.put("Зажмите для приближения", "Hold to zoom");
      hashmap.put("Зум FOV", "Zoom FOV");
      hashmap.put("Уровень приближения (меньше = ближе)", "Zoom level (lower = closer)");
      hashmap.put("Скорость", "Speed");
      hashmap.put("Скорость анимации", "Animation speed");
      hashmap.put("Скролл управление", "Scroll control");
      hashmap.put("Колёсико мыши меняет уровень зума", "Mouse wheel changes zoom");
      hashmap.put("Шаг скролла", "Scroll step");
      hashmap.put("Насколько меняется FOV за скролл", "FOV change per scroll");
      hashmap.put("Обычный", "Normal");
      hashmap.put("Хотбар", "Hotbar");
      hashmap.put("Открывать инвентарь", "Open inventory");
      hashmap.put("Открывать инвентарь во время свапа", "Open inventory during swap");
      hashmap.put("Делей закрытия инв.", "Inventory close delay");
      hashmap.put("Задержка перед закрытием инвентаря (в мс)", "Delay before closing inventory (ms)");
      hashmap.put("Делей свапа", "Swap delay");
      hashmap.put("Задержка между действиями (в мс)", "Delay between actions (ms)");
      hashmap.put("Делей фейерверка", "Firework delay");
      hashmap.put("Задержка перед запуском фейерверка (не в хотбаре) (в мс)", "Delay before firework (ms)");
      hashmap.put("Делей юза", "Use delay");
      hashmap.put("Задержка перед использованием фейерверка (в мс)", "Delay before using firework (ms)");
      hashmap.put("Клавиша свапа", "Swap key");
      hashmap.put("Кнопка для смены элитры", "Elytra swap key");
      hashmap.put("Клавиша фейерверка", "Firework key");
      hashmap.put("Кнопка для запуска фейерверка", "Firework launch key");
      hashmap.put("Позиция руки по X", "Hand X position");
      hashmap.put("Позиция руки по Y", "Hand Y position");
      hashmap.put("Позиция руки по Z", "Hand Z position");
      hashmap.put("Размер руки", "Hand size");
      hashmap.put("Пов. X", "Rotate X");
      hashmap.put("Поворот руки по X", "Hand rotation X");
      hashmap.put("Пов. Y", "Rotate Y");
      hashmap.put("Поворот руки по Y", "Hand rotation Y");
      hashmap.put("Пов. Z", "Rotate Z");
      hashmap.put("Поворот руки по Z", "Hand rotation Z");
      hashmap.put("Л. X", "Left X");
      hashmap.put("Позиция левой руки по X", "Left hand X");
      hashmap.put("Л. Y", "Left Y");
      hashmap.put("Позиция левой руки по Y", "Left hand Y");
      hashmap.put("Л. Z", "Left Z");
      hashmap.put("Позиция левой руки по Z", "Left hand Z");
      hashmap.put("Л. Размер", "Left size");
      hashmap.put("Размер левой руки", "Left hand size");
      hashmap.put("Л. Пов. X", "Left Rotate X");
      hashmap.put("Поворот левой руки по X", "Left hand rotation X");
      hashmap.put("Л. Пов. Y", "Left Rotate Y");
      hashmap.put("Поворот левой руки по Y", "Left hand rotation Y");
      hashmap.put("Л. Пов. Z", "Left Rotate Z");
      hashmap.put("Поворот левой руки по Z", "Left hand rotation Z");
      hashmap.put("Зеркало", "Mirror");
      hashmap.put("Левая рука зеркалит правую", "Left hand mirrors right");
      hashmap.put("Сброс", "Reset");
      hashmap.put("Вернуть все настройки по умолчанию", "Reset to defaults");
      hashmap.put("Пустой текст", "Empty text");
      hashmap.put("Не удалось перевести", "Translation failed");
      hashmap.put("Выбор между 2D и 3D стрелкой", "2D or 3D arrow");
      hashmap.put("this", "this");
      hashmap.put("Частицы", "Particles");
      hashmap.put("Волны", "Waves");
      hashmap.put("Выбор между частицами и волнами", "Particles or waves");
      hashmap.put("Справа", "Right");
      hashmap.put("Слева", "Left");
      hashmap.put("Сторона", "Side");
      hashmap.put("Выбор плеча для птички-скуфа", "Shoulder for parrot");
      hashmap.put("Выбор режима работы модуля", "Module mode");
      hashmap.put("1.8", "1.8");
      hashmap.put("1.9+", "1.9+");
      return Collections.unmodifiableMap(hashmap);
   }

   private Localization() {
   }

   public static Localization a() {
      return INSTANCE;
   }

   public void b() {
      try {
         bm bm = new bm(AuthConfig.getHost(), AuthConfig.getPort());
         Map map = bm.a("en");
         if (map != null && !map.isEmpty()) {
            this.azN.clear();
            this.azN.putAll(map);
            this.akT = true;
         }
      } catch (Exception exception) {
         PrintStream printstream = System.err;
         String s = exception.getMessage();
         printstream.println("Failed to load translations: " + s);
      }
   }

   public String c(String s) {
      if (s == null || s.isEmpty()) {
         return s;
      }
      if (this.Hz == Language.RUSSIAN) {
         return s;
      }
      String fromServer = this.akT ? this.azN.get(s) : null;
      if (fromServer != null) {
         return fromServer;
      }
      String fallback = FALLBACK_EN.get(s);
      if (fallback != null) {
         return fallback;
      }

      String fixed = this.h(s);
      if (!fixed.equals(s)) {
         String fixedFallback = FALLBACK_EN.get(fixed);
         if (fixedFallback != null) {
            return fixedFallback;
         }
      }

      return this.i(fixed);
   }

   public void d() {
      this.Hz = this.Hz.next();
      this.f();
   }

   public void e(Language language) {
      if (this.Hz != language) {
         this.Hz = language;
         this.f();
      }
   }

   private void f() {
      for (Runnable runnable : this.uY) {
         try {
            runnable.run();
         } catch (Exception exception) {
            PrintStream printstream = System.err;
            String s = exception.getMessage();
            printstream.println("er 1 : " + s);
         }
      }
   }

   public Language g() {
      return this.Hz;
   }

   private String h(String s) {
      if (s == null || (!s.contains("Ð") && !s.contains("Ñ"))) {
         return s;
      }

      try {
         return new String(s.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
      } catch (Exception exception) {
         return s;
      }
   }

   private String i(String s) {
      if (s == null || s.isEmpty()) {
         return s;
      }

      boolean flag = false;
      for (int i = 0; i < s.length(); i++) {
         char c = s.charAt(i);
         if ((c >= 'А' && c <= 'я') || c == 'Ё' || c == 'ё' || c == 'Ð' || c == 'Ñ') {
            flag = true;
            break;
         }
      }

      if (!flag) {
         return s;
      }

      String result = s.replace("Блюр", "Blur")
         .replace("блюр", "blur")
         .replace("Клавиша", "Key")
         .replace("клавиша", "key")
         .replace("Цвет", "Color")
         .replace("цвет", "color")
         .replace("Размер", "Size")
         .replace("размер", "size")
         .replace("Скорость", "Speed")
         .replace("скорость", "speed")
         .replace("Режим", "Mode")
         .replace("режим", "mode")
         .replace("Дистанция", "Distance")
         .replace("дистанция", "distance")
         .replace("Показывать", "Show")
         .replace("показывать", "show")
         .replace("Включить", "Enable")
         .replace("включить", "enable")
         .replace("Отключить", "Disable")
         .replace("отключить", "disable");

      return this.j(result).replaceAll("\\s+", " ").trim();
   }

   private String j(String s) {
      StringBuilder stringbuilder = new StringBuilder(s.length());
      for (int i = 0; i < s.length(); i++) {
         char c = s.charAt(i);
         switch (c) {
            case 'А': stringbuilder.append('A'); break;
            case 'Б': stringbuilder.append('B'); break;
            case 'В': stringbuilder.append('V'); break;
            case 'Г': stringbuilder.append('G'); break;
            case 'Д': stringbuilder.append('D'); break;
            case 'Е':
            case 'Ё': stringbuilder.append('E'); break;
            case 'Ж': stringbuilder.append("Zh"); break;
            case 'З': stringbuilder.append('Z'); break;
            case 'И': stringbuilder.append('I'); break;
            case 'Й': stringbuilder.append('Y'); break;
            case 'К': stringbuilder.append('K'); break;
            case 'Л': stringbuilder.append('L'); break;
            case 'М': stringbuilder.append('M'); break;
            case 'Н': stringbuilder.append('N'); break;
            case 'О': stringbuilder.append('O'); break;
            case 'П': stringbuilder.append('P'); break;
            case 'Р': stringbuilder.append('R'); break;
            case 'С': stringbuilder.append('S'); break;
            case 'Т': stringbuilder.append('T'); break;
            case 'У': stringbuilder.append('U'); break;
            case 'Ф': stringbuilder.append('F'); break;
            case 'Х': stringbuilder.append("Kh"); break;
            case 'Ц': stringbuilder.append("Ts"); break;
            case 'Ч': stringbuilder.append("Ch"); break;
            case 'Ш': stringbuilder.append("Sh"); break;
            case 'Щ': stringbuilder.append("Sch"); break;
            case 'Ы': stringbuilder.append('Y'); break;
            case 'Э': stringbuilder.append('E'); break;
            case 'Ю': stringbuilder.append("Yu"); break;
            case 'Я': stringbuilder.append("Ya"); break;
            case 'Ь':
            case 'Ъ': break;
            case 'а': stringbuilder.append('a'); break;
            case 'б': stringbuilder.append('b'); break;
            case 'в': stringbuilder.append('v'); break;
            case 'г': stringbuilder.append('g'); break;
            case 'д': stringbuilder.append('d'); break;
            case 'е':
            case 'ё': stringbuilder.append('e'); break;
            case 'ж': stringbuilder.append("zh"); break;
            case 'з': stringbuilder.append('z'); break;
            case 'и': stringbuilder.append('i'); break;
            case 'й': stringbuilder.append('y'); break;
            case 'к': stringbuilder.append('k'); break;
            case 'л': stringbuilder.append('l'); break;
            case 'м': stringbuilder.append('m'); break;
            case 'н': stringbuilder.append('n'); break;
            case 'о': stringbuilder.append('o'); break;
            case 'п': stringbuilder.append('p'); break;
            case 'р': stringbuilder.append('r'); break;
            case 'с': stringbuilder.append('s'); break;
            case 'т': stringbuilder.append('t'); break;
            case 'у': stringbuilder.append('u'); break;
            case 'ф': stringbuilder.append('f'); break;
            case 'х': stringbuilder.append("kh"); break;
            case 'ц': stringbuilder.append("ts"); break;
            case 'ч': stringbuilder.append("ch"); break;
            case 'ш': stringbuilder.append("sh"); break;
            case 'щ': stringbuilder.append("sch"); break;
            case 'ы': stringbuilder.append('y'); break;
            case 'э': stringbuilder.append('e'); break;
            case 'ю': stringbuilder.append("yu"); break;
            case 'я': stringbuilder.append("ya"); break;
            case 'ь':
            case 'ъ': break;
            default: stringbuilder.append(c);
         }
      }
      return stringbuilder.toString();
   }
}
