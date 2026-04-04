# gRPC Key-Value Service

Высоконагруженный микросервис на Java и Spring Boot, реализующий gRPC API для управления Key-Value хранилищем. В качестве базы данных используется in-memory БД **Tarantool**.

Проект включает в себя настроенный пайплайн мониторинга (VictoriaMetrics + Grafana)

## 🚀 Стек технологий

* **Язык и Фреймворк:** Java 21+, Spring Boot 3.5
* **API:** gRPC (Netty Server)
* **База данных:** Tarantool 3.2.x, `tarantool-java-sdk` 1.5.0
* **Мониторинг:** VictoriaMetrics, Grafana
* **Инфраструктура:** Docker Compose
* **Тестирование:** JUnit 5, Mockito

## ⚙️ Особенности реализации

* **Схема данных:** Строго типизированный спейс `KV` (key: string, value: varbinary, nullable).
* **B-Tree Индексы:** Оптимизированный поиск по диапазонам (метод `range`) и точечные `get` запросы.
* **Генератор нагрузки:** Встроенный асинхронный генератор на 5 000 000 записей для стресс-тестирования.
* **Observability:** Автоматический экспорт метрик (gRPC latency, JVM, системные ресурсы) в формате Prometheus.

## 🛠 Установка и запуск

### 1. Запуск инфраструктуры (БД и Мониторинг)
Для поднятия Tarantool, VictoriaMetrics и Grafana выполните команду в корне проекта:
```bash
docker-compose up -d
