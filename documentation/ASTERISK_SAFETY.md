# 🚨 КРИТИЧЕСКАЯ БЕЗОПАСНОСТЬ: POS + Asterisk

## ⚠️ ГЛАВНОЕ ПРАВИЛО
**НИ В КОЕМ СЛУЧАЕ НЕ ЛОМАТЬ ASTERISK PBX!**

---

## 🔴 Запрещенные порты (занято Asterisk)

| Порт | Протокол | Назначение | Действие |
|------|----------|------------|----------|
| 5060 | UDP/TCP | SIP | **НЕ ТРОГАТЬ** |
| 5061 | TCP | SIP TLS | **НЕ ТРОГАТЬ** |
| 8088 | TCP | HTTP (AMI/ARI) | **НЕ ТРОГАТЬ** |
| 8089 | TCP | HTTPS (AMI/ARI) | **НЕ ТРОГАТЬ** |
| 10000-20000 | UDP | RTP (медиа) | **НЕ ТРОГАТЬ** |
| 4569 | UDP | IAX2 | **НЕ ТРОГАТЬ** |
| 2000 | TCP | AMI | **НЕ ТРОГАТЬ** |

---

## ✅ Безопасные порты для POS

**Используем: `9081`**

Диапазон `9000-9999` безопасен и не конфликтует с Asterisk.

---

## 📋 ОБЯЗАТЕЛЬНАЯ ПРОВЕРКА ПЕРЕД УСТАНОВКОЙ

### 1. Проверить доступность порта
```bash
ssh user@192.168.1.100

# Проверить порт 9081
sudo netstat -tlnp | grep 9081
sudo lsof -i :9081

# Результат должен быть ПУСТОЙ ✅
# Если что-то показалось - выбрать другой порт!
```

### 2. Убедиться что Asterisk работает
```bash
sudo systemctl status asterisk
# Должно быть: active (running) ✅

# Проверить основные порты Asterisk
sudo netstat -tlnp | grep -E '5060|8088'
# Должны быть заняты процессом asterisk ✅
```

---

## 🛡️ Меры изоляции

### 1. Отдельный пользователь
```bash
# POS работает от posserver (НЕ от asterisk!)
sudo useradd -r -s /bin/false posserver

# Asterisk продолжает работать от своего пользователя
ps aux | grep asterisk
# НЕ ДОЛЖЕН показывать posserver!
```

### 2. Ограничения в systemd
```ini
[Service]
User=posserver              # Отдельный пользователь
PrivateTmp=true            # Изолированная /tmp
NoNewPrivileges=true       # Запрет повышения привилегий
```

### 3. Firewall
```bash
# Открыть ТОЛЬКО порт POS
sudo ufw allow 9081/tcp

# НЕ изменять правила для Asterisk портов!
```

---

## 🔍 Проверки после установки

### 1. POS работает
```bash
sudo systemctl status pos-server
# active (running) ✅

curl http://localhost:9081/admin
# Должна вернуться HTML страница ✅
```

### 2. Asterisk НЕ затронут
```bash
sudo systemctl status asterisk
# active (running) БЕЗ ИЗМЕНЕНИЙ ✅

# Проверить процессы
ps aux | grep asterisk
# Должен работать от пользователя 'asterisk' ✅

ps aux | grep pos-server
# Должен работать от пользователя 'posserver' ✅
```

### 3. Порты не пересекаются
```bash
# Порты Asterisk заняты им
sudo lsof -i :5060
# COMMAND: asterisk ✅

# Порт POS занят им
sudo lsof -i :9081
# COMMAND: java (pos-server) ✅
```

---

## 🚑 АВАРИЙНЫЕ ДЕЙСТВИЯ

### Если Asterisk упал

```bash
# 1. НЕМЕДЛЕННО остановить POS
sudo systemctl stop pos-server

# 2. Проверить логи Asterisk
sudo tail -100 /var/log/asterisk/messages
sudo journalctl -u asterisk -n 100

# 3. Попробовать перезапустить Asterisk
sudo systemctl restart asterisk

# 4. Если Asterisk восстановился - только тогда запускать POS
sudo systemctl status asterisk  # Проверить!
sudo systemctl start pos-server
```

### Если POS конфликтует с портами

```bash
# 1. Остановить POS
sudo systemctl stop pos-server

# 2. Изменить порт в файле сервиса
sudo nano /etc/systemd/system/pos-server.service
# ExecStart=... --port=9082  (или 9083, 9084...)

# 3. Перезагрузить конфиг и запустить
sudo systemctl daemon-reload
sudo systemctl start pos-server

# 4. Открыть новый порт
sudo ufw allow 9082/tcp
```

### Если сомневаетесь

```bash
# НЕ рискуйте! Остановите POS
sudo systemctl stop pos-server
sudo systemctl disable pos-server

# Свяжитесь с администратором Asterisk
```

---

## 📞 Тестирование без риска

### Сначала тестировать локально

1. Запустить POS на **другой** VM или компьютере
2. Убедиться что всё работает
3. Только потом переносить на production сервер с Asterisk

### Поэтапное развертывание

1. **Этап 1**: Установить JAR, НО НЕ ЗАПУСКАТЬ
2. **Этап 2**: Проверить конфигурацию, порты
3. **Этап 3**: Запустить на 5 минут
4. **Этап 4**: Проверить Asterisk (звонки, SIP, AMI)
5. **Этап 5**: Если всё ОК - включить автозапуск

---

## ✅ Финальный чеклист безопасности

- [ ] Использую порт из диапазона 9000-9999
- [ ] Проверил что порт свободен
- [ ] Создал отдельного пользователя `posserver`
- [ ] Добавил изоляцию в systemd (PrivateTmp, NoNewPrivileges)
- [ ] НЕ изменял firewall правила для Asterisk портов
- [ ] Проверил что Asterisk работает до установки
- [ ] Проверил что Asterisk работает после установки
- [ ] POS и Asterisk работают от разных пользователей
- [ ] Знаю как остановить POS в экстренном случае
- [ ] Есть план отката (backup конфигов)

---

## 📚 Полезные команды

```bash
# Мониторинг
watch -n 2 'sudo systemctl status asterisk && echo "---" && sudo systemctl status pos-server'

# Логи в реальном времени
sudo tail -f /var/log/asterisk/messages &
sudo journalctl -u pos-server -f

# Сетевая активность
sudo netstat -tlnp | grep -E '5060|8088|9081'
```

---

## ⚡ Быстрые команды для экстренных ситуаций

```bash
# Если что-то пошло не так - копировать и запускать:

# 1. Остановить POS
sudo systemctl stop pos-server && echo "POS остановлен"

# 2. Проверить Asterisk
sudo systemctl status asterisk

# 3. Отключить автозапуск POS
sudo systemctl disable pos-server && echo "Автозапуск POS отключен"

# 4. Восстановить Asterisk
sudo systemctl restart asterisk && sleep 3 && sudo systemctl status asterisk
```
