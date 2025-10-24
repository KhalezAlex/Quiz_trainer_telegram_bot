#!/bin/bash

# Останавливаем и удаляем старый контейнер
docker rm -f 1c_postgresql 2>/dev/null

# Запускаем контейнер RabbitMQ
docker run -d \
  --name 1c_postgresql \
  --hostname 1c_postgresql \
  -p 6543:5432 \
  -e POSTGRES_USER=klozevitz \
  -e POSTGRES_PASSWORD=ItsMyLife29101012 \
  -e POSTGRES_DB=1c_test \
  --restart=unless-stopped \
  postgres:14.5