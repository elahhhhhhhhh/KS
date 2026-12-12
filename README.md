Учет продаж и склад розничного магазина

1. Описание проекта

Проект представляет собой серверное веб-приложение (REST API) для автоматизации учета товаров на складе, продаж и экономической аналитики небольшой розничной сети.

2. Реализованные блоки

Модели:
- Product - товар в каталоге (id, название, категория, поставщик, цена, количество на складе, дата последнего пополнения, путь к фото).
- Category - категория товара (id, название).
- Supplier - поставщик товара (id, название, контактная информация).
- Store - розничный магазин (id, адрес).
- Sale - продажа / чек (id, магазин, список позиций, дата и время продажи, кассир).
- SaleItem - позиция товара в продаже (id, продажа, товар, количество, цена).
- User - пользователь (id, логин, полное имя, зашифрованный пароль, флаг активности, роли, дата создания, токены).
- Role - роль пользователя (ADMIN, MANAGER, MODERATOR, USER) со списком разрешений. !!!!!!!!!!!!
- Permission - разрешение на операцию (например, product:read, product:write, product:delete).
- Token - JWT-токен (access или refresh) с датой истечения и флагом отзыва.
- TokenType - перечисление типов токенов (ACCESS, REFRESH).

Сервисы:
- ProductService - бизнес-логика каталога товаров: поиск по фильтрам с пагинацией, получение по id, создание, обновление, удаление, загрузка фото.
- SaleService - оформление продаж в транзакции (проверка и списание остатков, публикация событий, если товар имеет кол-во меньше 5 после продажи) и история продаж.
- AnalyticsService - расчет топ-10 товаров за период, ABC-анализ товаров по выручке и прогноз даты исчерпания остатка на складе (определяется по динамике продаж за период).
- ReportService - формирование Excel-отчета (.xlsx) по выручке с тепловой картой по категориям и дням.
- CategoryService - CRUD-операции для категорий товаров.
- SupplierService - CRUD-операции для поставщиков.
- StoreService - CRUD-операции для магазинов.
- UserService - CRUD-операции для пользователей с назначением ролей и шифрованием паролей.
- AuthService - аутентификация, выдача JWT-токенов в HttpOnly-cookie, обновление токена, выход и получение информации о текущем пользователе.
- IdGeneratorService - генератор последовательных числовых идентификаторов.

Контроллеры (папка controller):
- ProductController (реализует ProductApi) - HTTP-эндпоинты каталога товаров, загрузки фото и импорта CSV (/api/products).
- SaleController - оформление продажи и получение истории продаж (/api/sales).
- AnalyticsController - получение топ-10 товаров, ABC-анализа и прогноза остатка (/api/analytics).
- ReportController - выгрузка отчета по выручке в формате Excel (/api/reports/revenue/export).
- ReportSseController - SSE-поток, уведомления об отчетах и низких остатках (/api/reports/stream).
- CategoryController - CRUD для категорий (/api/categories).
- SupplierController - CRUD для поставщиков (/api/suppliers).
- StoreController - CRUD для магазинов (/api/stores).
- UserController - CRUD для пользователей и кассиров (/api/users).
- AuthenticationController - вход, обновление токена, выход, информация о пользователе, смена пароля (/api/auth).

3. Что было реализовано

Товары:
- Добавление, просмотр, редактирование и удаление товаров.
- Динамическая фильтрация каталога через ProductSpecifications: по категории, по поставщику и по низкому остатку (lowStock=true, выбираются товары с остатком <= 5 штук).
- Пагинация и сортировка списка товаров.
- Загрузка фотографии товара с сохранением в папку storage/product-photos.
- Импорт товаров из CSV-файла (title, categoryName, supplierName, price, stockQuantity) с созданием недостающих категорий и поставщиков и возвратом построчного отчета об ошибках.
- Кэширование каталога товаров с сбросом при создании, обновлении, удалении, загрузке фото и продаже.

Категории, поставщики, магазины, пользователи:
- Для всех справочников реализован полный CRUD (получение списка, получение по id, создание, обновление, удаление).

Продажи:
- Регистрация продажи через POST /api/sales.
- Выполнение в одной транзакции: при нехватке хотя бы одного товара на складе выбрасывается исключение и вся операция откатывается.
- Уменьшение остатка на складе и фиксация цены на момент продажи (priceAtSaleTime).
- История продаж (GET /api/sales) с фильтрацией по магазину (storeId) и датам (from, to).

Аутентификация и безопасность:
- Stateless-безопасность на Spring Security + JWT (Access и Refresh токены).
- Токены передаются через HttpOnly, Secure, SameSite=None cookie.
- Фильтр JwtAuthFilter проверяет access_token из cookie при каждом запросе; JwtAuthEntryPoint возвращает 401 Unauthorized при отсутствии доступа.
- Логирование успешного входа пользователя в консоль (LoginLogger).

Отчеты и аналитика:
- Топ-10 товаров по выручке за неделю, месяц или год.
- ABC-анализ товаров по выручке.
- Прогноз даты исчерпания остатка товара на складе.
- Выгрузка отчета по выручке в Excel (.xlsx) с тепловой картой.
- Генерация текстового отчета в папку storage/reports после продажи.

SSE-уведомления:
- Постоянный поток уведомлений GET /api/reports/stream (Server-Sent Events).
- Событие report-ready отправляется после завершения генерации отчета.
- Событие low-stock отправляется при продаже, если остаток товара упал до 5 или ниже.

Логирование:
- Во все сервисы и контроллеры добавлено логирование через @Slf4j (входящие запросы, параметры операций, ошибки).

- Добавлен интерфейс src/main/resources/static/index.html.

4. Алгоритм работы отчетов и аналитики (как отбираются данные)

1) Топ-10 товаров (GET /api/analytics/top-products?period=month):
- Определяется начальная дата отсечки: week (текущая дата минус 7 дней), month (минус 1 месяц), year (минус 1 год).
- В базе данных выбираются все позиции продаж (SaleItem), у которых дата продажи (soldAt) больше или равна дате отсечки.
- Данные группируются по товару, для каждого товара суммируется выручка (quantity * priceAtSaleTime).
- Результат сортируется по убыванию выручки, берутся первые 10 записей.

2) ABC-анализ (GET /api/analytics/abc):
- Из базы выбираются продажи за все время, сгруппированные по товарам и отсортированные по убыванию выручки.
- Вычисляется общая выручка по всем товарам.
- Программа проходит по отсортированному списку от самого доходного товара к наименее доходному, накапливая сумму выручки предыдущих товаров и вычисляя долю (накопленная_выручка / общая_выручка):
  - если доля < 0.80 (первые 80% выручки) - товару присваивается класс A;
  - если доля от 0.80 до 0.95 (следующие 15% выручки) - класс B;
  - если доля >= 0.95 (оставшиеся 5% выручки) - класс C.

3) Прогноз остатка (GET /api/analytics/forecast?productId=&days=30):
- Находится товар по productId и берется его текущий остаток на складе (currentStock).
- Считается суммарное количество проданных штук этого товара (totalSoldInPeriod) за последние Х дней (кол-во выбирается).
- Вычисляется средняя скорость продаж в день: avgDailySales = totalSoldInPeriod / days.
- Если avgDailySales > 0, рассчитывается оставшееся количество дней: estimatedDaysLeft = floor(currentStock / avgDailySales), и дата исчерпания: текущая дата + estimatedDaysLeft дней. Если продаж за период не было, прогноз равен null.

4) Выгрузка отчета по выручке в Excel (GET /api/reports/revenue/export?format=xlsx):
- Читаются все позиции продаж (SaleItem).
- Для каждой позиции берется название категории товара, дата продажи и сумма.
- Формируется двумерная матрица: строки - категории товаров, столбцы - даты продаж в хронологическом порядке, последний столбец - Итого по категории.
- Находится максимальное значение выручки в одной ячейке (maxCell). Каждая ненулевая ячейка окрашивается в зависимости от отношения к максимуму (тепловая карта): >= 70% - зеленый, >= 30% - оранжевый, < 30% - желтый.

5) Асинхронный отчет (ReportEventSubscriber):
- Запускается после коммита транзакции продажи (@TransactionalEventListener AFTER_COMMIT) или по расписанию в отдельном потоке пула taskExecutor.
- Подсчитывает общее количество товаров и продаж в базе и записывает текстовый файл в storage/reports/report-<id>.txt, после чего публикует событие ReportComplitedEvent для рассылки по SSE.

5. Список классов проекта

Основной класс:
- RetailApplication

Папка api:
- ProductApi

Папка config:
- AppPropertiesConfig
- AsyncConfig
- DataInitializer
- LoginLogger
- SecurityConfig
- StorageProperties

Папка controller:
- AnalyticsController
- AuthenticationController
- CategoryController
- ProductController
- ReportController
- ReportSseController
- SaleController
- StoreController
- SupplierController
- UserController

Папка dto:
- AbcAnalysisDTO
- ChangePasswordRequest
- CsvImportResult
- CsvImportRowError
- LoginRequest
- LoginResponse
- LowStockEvent
- ProductFilter
- ProductRequest
- ProductResponse
- ReportComplitedEvent
- ReportRequestedEvent
- SaleRequest
- SaleResponse
- StockoutForecastDTO
- UserDto
- UserLoggedDto

Папка exception:
- ApiException
- ApiExceptionHandler
- ErrorDetails
- InvalidFileException
- ResourceNotFoundException

Папка model:
- Category
- Permission
- Product
- Role
- Sale
- SaleItem
- Store
- Supplier
- Token
- TokenType
- User

Папка report:
- ProductImportService
- ProductRowImporter

Папка repository:
- CategoryRepository
- PermissionRepository
- ProductRepository
- RoleRepository
- SaleItemRepository
- SaleRepository
- StoreRepository
- SupplierRepository
- TokenRepository
- UserRepository
- ProductSpecifications (в подпапке spec)

Папка service:
- AnalyticsService
- AuthService
- CategoryService
- IdGeneratorService
- ProductService
- ReportService
- SaleService
- StoreService
- SupplierService
- UserService

Папка storage:
- FileSignatureValidator
- LocalFileStorageService
- StorageService

6. Исключения и их обработка

В проекте используются и обрабатываются следующие исключения:
1) ApiException - базовый абстрактный класс пользовательских API-исключений. Обрабатывается в ApiExceptionHandler с возвратом JSON-структуры ErrorDetails и заданного HTTP-статуса.
2) InvalidFileException - наследник ApiException со статусом 400 Bad Request. Выбрасывается при пустом файле, недопустимой сигнатуре изображения (не JPEG/PNG), ошибке сохранения файла, неверном количестве колонок или ошибке чтения CSV, а также при неподдерживаемом формате экспорта (не xlsx).
3) ResourceNotFoundException - исключение выбрасывается, когда сущность не найдена в базе (категория, поставщик, магазин, товар при прогнозе)
4) MethodArgumentNotValidException - исключение Spring при ошибке валидации полей DTO (аннотации @NotBlank, @NotNull, @Min, @Size). Перехватывается в ApiExceptionHandler и возвращает статус 400 Bad Request со списком полей и сообщений об ошибках.
5) AccessDeniedException - исключение Spring Security при нехватке прав доступа. Перехватывается в ApiExceptionHandler и возвращает статус 403 Forbidden.
6) AuthenticationException - обрабатывается в JwtAuthEntryPoint и возвращает статус 401 Unauthorized в формате JSON, если пользователь не аутентифицирован.
7) UncheckedIOException - выбрасывается в ProductController при ошибке чтения загружаемого CSV-файла.
8) RuntimeException - выбрасывается в сервисах при бизнес-ошибках (нехватка товара на складе, неизвестный период аналитики, товар/категория/поставщик/магазин/пользователь не найден).
9) Exception - общий перехватчик в ApiExceptionHandler для всех остальных непредвиденных ошибок, возвращает статус 500 Internal Server Error и структуру ErrorDetails.

7. Выводы по работе

В ходе выполнения работы было разработано серверное Spring Boot приложение для автоматизации учета товаров, продаж и аналитики розничного магазина. Реализована работа с реляционной базой данных PostgreSQL через JPA и транзакционное списание остатков, кэширование запросов, загрузка изображений с проверкой сигнатур, построчный импорт CSV, выгрузка аналитических отчетов в Excel, и SSE-уведомления, а также stateless-аутентификация на базе JWT в HttpOnly-cookie и ролевая модель доступа.

