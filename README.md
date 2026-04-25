# ☁️ Cloud Storage (REST API)

Многопользовательское файловое облако. Бэкенд-часть приложения, предоставляющая REST API для загрузки файлов, управления структурой директорий и работы с аккаунтами пользователей.

## 🛠 Технологический стек

**Бэкенд:**
* **Язык:** Kotlin
* **Фреймворк:** Spring Boot 3
* **База данных:** PostgreSQL 18 + Liquibase (миграции)
* **Сессии:** Redis + Spring Session
* **Файловое хранилище:** MinIO
* **Инфраструктура:** Docker, Docker Compose
* **Тестирование:** JUnit 5, Testcontainers (PostgreSQL, MinIO, Redis)

**Фронтенд:** * **Фреймворк:** React + TypeScript + Vite
* **Стейт-менеджер:** MobX
* **Репозиторий:** [client-cloud-storage](https://gitlab.com/Alf51/client-cloud-storage)

---

## 🚀 Запуск для локальной разработки

**Требование:** Для запуска должен быть установлен **Docker** и **Docker Compose**.

### 1. Подготовка репозиториев
Склонируйте бэкенд и фронтенд в рабочую директорию:

```bash
git clone [https://gitlab.com/Alf51/cloud-storage.git](https://gitlab.com/Alf51/cloud-storage.git)
```

```bash
git clone [https://gitlab.com/Alf51/client-cloud-storage.git](https://gitlab.com/Alf51/client-cloud-storage.git)
```

### 2. Настройка окружения
Обязательно ! Проставить значение `CLIENT_REPO_PATH` в файле .env (путь к папке с фронтендом (там, где лежит Dockerfile фронтенда)) и при необходимости проставить значения для остальных переменных.


### 3. Запуск приложения

В корневой папке бэкенда ввести команду:
```bash
docker compose -f docker-compose-local.yml up -d
```

По умолчанию сервис доступен на http://localhost:5173/

Swager доступен по адресу http://localhost:8080/swagger-ui/index.html
