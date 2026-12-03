# Практическое задание 10: Unit-тесты

Ветка: `homework-10-unit-tests`, основа: `homework-9-coroutines`.

## Добавленные проверки

| Набор | Файл в app/src/test/java/ru/klimtrofimov/vkeducationstarter | Число @Test |
| --- | --- | --- |
| Repository / data | RepositoryContractTest.kt | 5 |
| Mapper DTO → Domain | CatalogMappingTest.kt, первые пять методов | 5 |
| Mapper Domain → DTO | CatalogMappingTest.kt, последние пять методов | 5 |
| UseCase / domain | RatingsUseCaseContractTest.kt | 5 |

Итого добавлено 20 тестов сверх существующих. Для mapper проверяются оба направления отдельно.

Repository: очистка кеша пустым ответом, сохранение кеша при ошибке обновления, делегирование id/рейтинга, проброс ошибки рейтинга, проброс CancellationException.
UseCase: пустые входы обоих режимов, порядок последовательных вызовов, соответствие id/рейтингов при обратном порядке завершения, остановка последовательной загрузки при ошибке.
Mapper: все поля, пустые строки, Unicode/пробелы, URL, отсутствие выдуманной локальной иконки, обратное преобразование, игнорирование iconKey, пустой URL, отказ для отсутствующего URL, round trip.

Добавлен CatalogAppReverseMapper для обратного преобразования AppInfo → CatalogAppDto. Domain-модель локального приложения без iconUrl не представима серверным DTO с обязательным iconUrl: mapper явно выбрасывает IllegalArgumentException вместо выдуманного адреса. Обратный mapper не меняет поток загрузки каталога.

Тесты используют fake-зависимости и runTest с виртуальным временем. Реальная сеть, эмулятор и Hilt runtime для этих тестов не нужны. Существующие unit- и UI-тесты сохранены. Новые UI-тесты не добавляются: перечисленные требования задания относятся к unit-тестам.

## Запуск

Из корня проекта с настроенными JDK и Android SDK:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "*RepositoryContractTest" --tests "*CatalogMappingTest" --tests "*RatingsUseCaseContractTest"
```

Все unit-тесты:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Linux/macOS: вместо `.\gradlew.bat` использовать `./gradlew`.
Отчёт: `app/build/reports/tests/testDebugUnitTest/index.html`.
Benchmark прошлого задания по умолчанию пропускается без RUN_RATINGS_BENCHMARK=1.

## Статус

Изменения подготовлены по опубликованным сигнатурам исходников задания 9. Запуск Gradle и прохождение новых тестов в текущей среде не выполнялись и не подтверждаются. Успешный запуск тестов предыдущего задания не считается проверкой этих новых тестов.
