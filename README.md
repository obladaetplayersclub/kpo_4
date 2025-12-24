## ОКРИАШВИЛИ КОНСТАНТИН БПИ-247

## Задание

Реализовать систему обработки заказов с асинхронной оплатой через микросервисную архитектуру

## Реализация

### Компоненты:
- **order-service (8081)**: создание заказов, управление статусами; transactional outbox → Kafka `order.pay-request`; WebSocket push статусов
- **payment-service (8082)**: счета пользователей (создание/пополнение/баланс); transactional inbox/outbox; списание средств
- **Kafka + Zookeeper**: транспорт событий оплаты (exactly-once семантика)
- **PostgreSQL**: `order_db` (5433), `payment_db` (5434)
- **RabbitMQ (STOMP 61613)**: broker relay для WebSocket — пуши работают с несколькими инстансами
- **Frontend (3000)**: Nginx со статическим `index.html` (SockJS/STOMP + Toastify)

## Запуск

```bash
docker-compose up --build
```

## Доступные URL:
- Frontend:           http://localhost:3000
- Order Swagger:      http://localhost:8081/swagger-ui.html
- Payment Swagger:    http://localhost:8082/swagger-ui.html
- RabbitMQ UI:        http://localhost:15672 (guest/guest)


## API

### Order Service (8081)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/orders` | Создать заказ |
| GET | `/orders` | Список всех заказов |
| GET | `/orders/{id}` | Получить заказ по ID |
| GET | `/orders/user/{userName}` | Заказы пользователя по имени |

**Создание заказа:**
```json
POST /orders
{
  "userName": "konstantin",
  "amount": 100.50,
  "description": "Покупка товара"
}
```

### Payment Service (8082)

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/accounts` | Создать счёт |
| GET | `/accounts` | Список всех счетов |
| GET | `/accounts/{userId}` | Счёт по UUID |
| GET | `/accounts/name/{name}` | Счёт по имени |
| POST | `/accounts/{userId}/deposit` | Пополнить по UUID |
| POST | `/accounts/name/{name}/deposit` | Пополнить по имени |

**Создание счёта:**
```json
POST /accounts
{
  "name": "konstantin"
}
```

**Пополнение:**
```json
POST /accounts/name/konstantin/deposit
{
  "amount": 500.00
}
```

---

## Асинхронный поток оплаты

```
1. POST /orders -> создаёт заказ (status=NEW) + запись в outbox
2. Order Outbox Poller -> отправляет в Kafka "order.pay-request"
3. Payment Service Inbox -> получает, проверяет дубликаты
4. Payment Processing -> списывает средства (или отклоняет)
5. Payment Outbox -> отправляет "payment.status" (SUCCESS/FAILED)
6. Order Service -> обновляет статус заказа (FINISHED/CANCELLED)
7. WebSocket Push → уведомляет клиента через STOMP
```


## WebSocket / Push-уведомления

- **Endpoint:** `/ws` (SockJS)
- **Broker relay:** RabbitMQ STOMP (rabbitmq:61613)
- **Подписка:** `/topic/orders/{orderId}`
- **События:** NEW (заказ создан), FINISHED (оплачен), CANCELLED (отклонён)

## Структура БД

### order_db:
- `orders` — заказы (id, user_name, amount, status, timestamps)
- `order_outbox` — исходящие события для Kafka

### payment_db:
- `accounts` — счета (user_id, name, balance, version)
- `payment_inbox` — входящие события (дедупликация)
- `payment_outbox` — исходящие события статуса

## Сборка вручную (необязательно)

```bash
./gradlew :order-service:bootJar :payment-service:bootJar
```
