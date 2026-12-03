# Практическое задание 11: Wishlist, Room и Flow

Ветка: `homework-11-wishlist`, основа: `homework-9-coroutines`.

В проекте не было базы данных, поэтому добавлен Room 2.6.1 (через уже подключённый KSP). Задание 10 в эту ветку не входит.

## Что сделано

1. `AppDetails.isInWishlist = false` и поле `isInWishlist` в `AppDetailsEntity` (таблица `app_details`).
2. `AppDetailsEntityMapper`: Entity → Domain и Domain → Entity.
3. `AppDetailsDao.updateWishlistStatus` с запросом из задания, `getAppDetails(id): Flow<AppDetailsEntity?>` и `insertIfAbsent` (IGNORE).
4. Интерфейс `AppDetailsRepository`: `observeAppDetails(id): Flow<AppDetails>` и `toggleWishlist(id)`. Создан отдельным интерфейсом, `AppsRepository` не менялся.
5. `AppDetailsRepositoryImpl`: запись создаётся из данных каталога при первом просмотре и больше не перезаписывается, поэтому статус сохраняется между запусками.
6. UseCase для карточки в проекте нет, обновлять нечего.
7. `AppDetailsViewModel` подписывается на Flow (`catch` → `Error`), `Content.isInWishlist` берётся из БД, добавлен `toggleWishlist()`. В отличие от примера в задании `descriptionCollapsed` не сбрасывается при каждом обновлении, а прогресс установки сохраняется.
8. Иконка-сердечко в тулбаре карточки (`Favorite` / `FavoriteBorder`).
9. Иконка меняется только после того, как данные пришли из БД через Flow.

Hilt: `DatabaseModule` (база и DAO), `@Binds` для `AppDetailsRepository` в `AppsModule`.

## Тесты

`AppDetailsEntityMapperTest` (5), `AppDetailsRepositoryTest` (6), `AppDetailsViewModelTest` (+3 новых теста wishlist, существующие адаптированы под новый конструктор).

## Самопроверка на телефоне

1. Открыть карточку: сердечко пустое.
2. Нажать сердечко: оно закрашивается.
3. Нажать ещё раз: снова пустое.
4. Закрасить, выйти назад, открыть снова: сердечко закрашено.
5. Полностью закрыть и снова запустить приложение: статус сохранился.
6. Во время установки нажать сердечко: прогресс не сбрасывается.

## Статус

Сборка Gradle и тесты в среде подготовки не запускались и не подтверждаются: нет JDK и Android SDK. Запустите `.\gradlew.bat :app:testDebugUnitTest` у себя.
