# Messenger Server

Backend сервер для мессенджера на Spring Boot с MongoDB и MinIO.

## Технологии

- Spring Boot 3.5.6
- MongoDB (NoSQL база данных)
- MinIO (хранилище для изображений)
- WebSocket (real-time сообщения)
- JWT (аутентификация)
- Docker & Docker Compose

## Запуск с Docker Compose

```bash
cd messanger_server
docker-compose up -d
```

Сервер будет доступен на `http://localhost:8080`

### Сервисы:
- **Messenger Server**: http://localhost:8080
- **MongoDB**: localhost:27017
- **MinIO**: http://localhost:9000 (консоль: http://localhost:9001)
  - Логин: minioadmin
  - Пароль: minioadmin

## API Endpoints

### Аутентификация
- `POST /api/auth/send-code` - Отправить OTP код
- `POST /api/auth/verify` - Проверить OTP и получить JWT токен

### Чаты
- `GET /api/chats` - Получить список чатов пользователя
- `GET /api/chats/{chatId}` - Получить информацию о чате
- `POST /api/chats` - Создать новый чат
- `POST /api/chats/{chatId}/read` - Пометить чат как прочитанный
- `DELETE /api/chats/{chatId}` - Удалить чат

### Сообщения
- `GET /api/messages/{chatId}` - Получить сообщения чата
- `GET /api/messages/{chatId}/before` - Получить старые сообщения
- `POST /api/messages` - Отправить текстовое сообщение
- `POST /api/messages/with-image` - Отправить сообщение с изображением

### Пользователи
- `GET /api/users` - Получить список всех пользователей
- `GET /api/users/me` - Получить информацию о текущем пользователе
- `DELETE /api/users/me` - Удалить аккаунт

### WebSocket
- Подключение: `ws://localhost:8080/ws`
- Топик для получения сообщений: `/topic/chat/{chatId}`

## Остановка

```bash
docker-compose down
```

Для удаления всех данных:
```bash
docker-compose down -v
```

