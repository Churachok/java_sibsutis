# РГР Коноплев ИВ-523

## Сборка, тесты и запуск

Нужны JDK 25 и Maven. Команды выполняются из папки `rgr`.

```bash
mvn package
mvn verify
java -jar target/repair-1.0.0.jar
```

`spring-boot-starter-webmvc` нужен для REST API, JSON и встроенного сервера. `spring-boot-starter-validation` проверяет поля запросов. `spring-boot-starter-webmvc-test` добавляет JUnit Jupiter, MockMvc и Mockito для тестов.

## Демоданные

При запуске в памяти появляются мастера Иван Петров (`1`) и Анна Смирнова (`2`). Заявка `1` срочная, просрочена и доступна для назначения. Заявка `2` в работе, заявка `3` готова к выдаче. После перезапуска данные создаются заново.

## Приём и выдача

```bash
base=http://localhost:8080
curl -i -X POST "$base/tickets" -H 'Content-Type: application/json' \
  -d '{"deviceName":"Ноутбук","issueDescription":"Не включается"}'
```

Возьмите адрес из заголовка `Location`. При первом приёме после запуска это `/tickets/4`.

```bash
ticket="$base/tickets/4"
curl -sS -X PATCH "$ticket/status" -H 'Content-Type: application/json' \
  -d '{"status":"IN_PROGRESS","technicianId":1}'
curl -sS -X PATCH "$ticket/status" -H 'Content-Type: application/json' \
  -d '{"status":"READY","resolution":"Заменён разъём питания"}'
curl -sS -X PATCH "$ticket/status" -H 'Content-Type: application/json' \
  -d '{"status":"ISSUED"}'
curl -sS "$ticket"
curl -sS "$base/tickets?priority=URGENT&status=RECEIVED"
curl -sS "$base/tickets?overdue=true"
curl -sS "$base/reports/workload"
```

Повторная выдача вернёт `409 INVALID_TRANSITION`.

```bash
curl -i -X PATCH "$ticket/status" -H 'Content-Type: application/json' -d '{"status":"ISSUED"}'
```

## Переопределение SLA

Остановите приложение и запустите тот же JAR с параметром.

```bash
java -jar target/repair-1.0.0.jar --repair.sla.urgent=4h
```

```bash
curl -sS -X POST http://localhost:8080/tickets -H 'Content-Type: application/json' \
  -d '{"deviceName":"Телефон","issueDescription":"Нет звука","priority":"URGENT"}'
curl -sS -X POST http://localhost:8080/tickets -H 'Content-Type: application/json' \
  -d '{"deviceName":"Планшет","issueDescription":"Не заряжается"}'
```

В ответах разница между `receivedAt` и `dueAt` составит 4 и 48 часов соответственно. Параметр `--repair.sla.urgent=48h` остановит запуск с ошибкой конфигурации.

## CSV

```bash
curl -fsS -X POST http://localhost:8080/reports/workload/csv
```

Команда возвращает CSV и сохраняет его как `reports/workload.csv`. Каталог задаётся в `application.yml` через `repair.report.directory`. Формат UTF-8, первая строка содержит заголовок, вторая содержит числа в том же порядке.

```csv
RECEIVED,IN_PROGRESS,READY,ISSUED,overdueCount
1,1,1,0,1
```

При ошибке публикации API возвращает `500 REPORT_EXPORT_FAILED`. Предыдущий файл остаётся доступен в каталоге отчётов.
