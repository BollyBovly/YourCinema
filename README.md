# YourCinema

## Проверка Catalog через Postman

Запустите PostgreSQL и приложение из одного терминала с Java 21.

```sh
export POSTGRES_PASSWORD='your-local-db-password'
docker compose up -d db
./mvnw spring-boot:run
```

В Postman задайте `baseUrl` равным `http://localhost:8080`. Для запросов с JSON выберите **Body → raw → JSON**.

1. Зарегистрируйте локальную тестовую запись через `POST {{baseUrl}}/auth/register`.

   ```json
   {"name":"Catalog","surname":"Tester","email":"catalog-admin@example.com","password":"catalog-test-123"}
   ```

2. Назначьте этой записи роль `ADMIN` в локальной тестовой базе.

   ```sh
   docker compose exec db psql -U your-cinema -d postgres -c "UPDATE users SET role = 'ADMIN' WHERE email = 'catalog-admin@example.com'"
   ```

3. Сохраните `GET {{baseUrl}}/auth/csrf` в коллекции и настройте **Basic Auth** с email и паролем тестовой записи. В **Scripts → Post-response** добавьте скрипт.

   ```javascript
   if (pm.response.code === 200) {
       pm.collectionVariables.set("csrfToken", pm.response.json().token);
   }
   ```

   Непосредственно перед каждым административным `POST` или `PATCH` выполните `GET /auth/csrf`. Postman должен сохранить cookie `XSRF-TOKEN`. В запросах записи укажите `X-XSRF-TOKEN` со значением `{{csrfToken}}`, а для JSON-тела добавьте `Content-Type: application/json`.
4. Создайте кинотеатр, зал, фильм и сеанс в указанном порядке. Сохраните `id` из ответов как переменные `cinemaId`, `hallId`, `filmId` и `sessionId`. Задайте `sessionStart` будущим временем в ISO 8601, например `2030-01-15T18:30:00Z`.

| Запрос | JSON | Ответ |
| --- | --- | --- |
| `POST /admin/cinemas` | `{"name":"Аврора","address":"Ленина, 12"}` | `201` |
| `POST /admin/halls` | `{"cinemaId":"{{cinemaId}}","name":"Зал 1","rowsCount":3,"seatsPerRow":5}` | `201` |
| `POST /admin/films` | `{"title":"Премьера","description":"Описание фильма","durationMinutes":90}` | `201` |
| `POST /admin/sessions` | `{"filmId":"{{filmId}}","hallId":"{{hallId}}","startTime":"{{sessionStart}}","price":350.00}` | `201` |
| `PATCH /admin/films/{{filmId}}/hide` | | `204` |
| `PATCH /admin/films/{{filmId}}/unhide` | | `204` |
| `PATCH /admin/sessions/{{sessionId}}/cancel` | | `204` |

| Чтение | Доступ |
| --- | --- |
| `GET /cinemas`, `GET /cinemas/{{cinemaId}}`, `GET /cinemas/{{cinemaId}}/halls` | Публичный |
| `GET /halls/{{hallId}}`, `GET /halls/{{hallId}}/seats` | Публичный |
| `GET /films`, `GET /films/{{filmId}}`, `GET /films/{{filmId}}/sessions` | Публичный |
| `GET /sessions`, `GET /sessions/{{sessionId}}` | Публичный |

Для зала из примера запрос мест вернёт 15 записей от ряда 1, места 1 до ряда 3, места 5. Повторное создание этого зала или пересекающегося сеанса вернёт `409`. После скрытия фильма его карточка и карточка связанного сеанса вернут `404`. После отмены сеанс исчезнет из расписания, а его карточка для видимого фильма покажет `CANCELLED`.
