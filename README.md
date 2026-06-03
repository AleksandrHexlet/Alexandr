
## Ветки Git

- **`master`** — чистая, только релизы
- **`dev`** — активная разработка

### Работа с ветками

```powershell
# Начать работу
git checkout dev
git pull

# Завершить работу
git add .
git commit -m "Описание изменений"
git push

# Обновить dev из master
git checkout dev
git merge master

# Выкатить релиз
git checkout master
git merge dev
git push
```

## Тестирование

```powershell
# Удалить контейнеры в docker
docker compose down -v

# Создать контейнеры в docker
docker compose up -d

# Запустить сборку
mvn clean package 

# Запустить приложение
mvn spring-boot:run   
```

Тесты используют **H2 в памяти** (автоматически).

## liquibase

Миграции базы данных находятся в:
`src/main/resources/db/changelog/db.changelog-master.xml`

## API

Основные эндпоинты:

- `GET http://localhost:8080/benchmark` — время выполнения запросов к Postgres и Redis
