# Quick Start Guide: Production POS Deployment

## Краткая инструкция по развертыванию

### 🎯 Цель
Перенести POS сервер на Ubuntu VM и сделать систему устойчивой к сбоям с поддержкой нескольких клиентов.

---

## 📋 Часть 1: Развертывание сервера на Ubuntu

### Предварительные требования
- Ubuntu VM со статическим IP (например, `192.168.1.100`)
- SSH доступ к VM
- Java 17+ на VM

> [!CAUTION]
> **КРИТИЧЕСКИ ВАЖНО**: На сервере уже работает Asterisk PBX!
> 
> **Запрещенные порты (используются Asterisk):**
> - `5060`, `5061` - SIP
> - `8088`, `8089` - Asterisk HTTP/HTTPS (AMI/ARI)
> - `10000-20000` - RTP (медиа потоки)
> - `4569` - IAX2
> - `2000` - Manager Interface (AMI)
> 
> **Рекомендуемые порты для POS сервера:**
> - `9000-9999` (безопасный диапазон)
> - **Используем: `9081`** вместо 8081

### Проверка доступности порта ПЕРЕД установкой

```bash
# ОБЯЗАТЕЛЬНО выполнить на VM перед развертыванием!
ssh user@192.168.1.100

# Проверить, что порт 9081 свободен
sudo netstat -tlnp | grep 9081
sudo lsof -i :9081

# Если команды ничего не вывели - порт свободен ✅
# Если показали процесс - выбрать другой порт ❌
```

### Шаги развертывания

#### 1. Подготовка проекта
```bash
# Создать новый модуль server в корне проекта
cd pos_mock
mkdir -p server/src/main/kotlin/com/hotel/ordering/server
mkdir -p server/src/main/resources
```

#### 2. Скопировать и адаптировать код сервера
Файлы для переноса:
- `app/.../server/PosServer.kt` → `server/src/.../StandalonePosServer.kt`
- `app/.../data/repository/OrderRepository.kt` → `server/src/.../OrderRepository.kt`
- `app/.../data/model/*.kt` → `server/src/.../model/`

**Основные изменения:**
- Убрать Android-специфичные зависимости
- Добавить `main()` функцию
- Настроить порт через args или config

#### 3. Создать `server/build.gradle.kts`
```kotlin
plugins {
    kotlin("jvm") version "1.9.21"
    kotlin("plugin.serialization") version "1.9.21"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

dependencies {
    implementation("io.ktor:ktor-server-core:2.3.7")
    implementation("io.ktor:ktor-server-cio:2.3.7")
    implementation("io.ktor:ktor-server-websockets:2.3.7")
    implementation("io.ktor:ktor-server-content-negotiation:2.3.7")
    implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.7")
    implementation("ch.qos.logback:logback-classic:1.4.11")
}

application {
    mainClass.set("com.hotel.ordering.server.MainKt")
}

tasks.shadowJar {
    archiveBaseName.set("pos-server")
    archiveClassifier.set("all")
    archiveVersion.set("")
}
```

#### 4. Собрать JAR
```bash
cd server
./gradlew shadowJar
# Результат: server/build/libs/pos-server-all.jar
```

#### 5. Загрузить на VM
```bash
# Скопировать JAR на сервер
scp server/build/libs/pos-server-all.jar user@192.168.1.100:/tmp/

# Подключиться к VM
ssh user@192.168.1.100

# Создать директорию
sudo mkdir -p /opt/pos-server
sudo mv /tmp/pos-server-all.jar /opt/pos-server/
```

#### 6. Создать systemd сервис
```bash
sudo nano /etc/systemd/system/pos-server.service
```

Содержимое:
```ini
[Unit]
Description=Hotel POS Server
After=network.target

[Service]
Type=simple
User=posserver
WorkingDirectory=/opt/pos-server
ExecStart=/usr/bin/java -jar /opt/pos-server/pos-server-all.jar --port=9081
Restart=always
RestartSec=10
StandardOutput=journal
StandardError=journal

# Безопасность: изоляция от Asterisk
PrivateTmp=true
NoNewPrivileges=true

[Install]
WantedBy=multi-user.target
```

> [!NOTE]
> **User=posserver** - отдельный пользователь для изоляции от Asterisk

#### 7. Создать отдельного пользователя и запустить сервис
```bash
# Создать пользователя для POS (изоляция от asterisk)
sudo useradd -r -s /bin/false posserver
sudo chown -R posserver:posserver /opt/pos-server

# Запустить сервис
sudo systemctl daemon-reload
sudo systemctl enable pos-server
sudo systemctl start pos-server

# Проверить статус
sudo systemctl status pos-server

# Смотреть логи
sudo journalctl -u pos-server -f
```

> [!TIP]
> Проверить, что не мешаем Asterisk:
> ```bash
> # POS сервис работает от posserver
> ps aux | grep pos-server
> 
> # Asterisk работает от asterisk (должен остаться без изменений)
> ps aux | grep asterisk
> ```

#### 8. Открыть порт в firewall
```bash
# Открыть ТОЛЬКО порт POS сервера
sudo ufw allow 9081/tcp

# НЕ трогать порты Asterisk!
sudo ufw reload

# Проверить правила
sudo ufw status numbered
```

#### 9. Проверить доступность
```bash
# Локально на VM
curl http://localhost:9081/admin

# С другой машины
curl http://192.168.1.100:9081/admin

# Проверить, что Asterisk не затронут
sudo systemctl status asterisk
# Должен показать: active (running) без изменений
```

---

## 📋 Часть 2: Настройка клиентов (Android)

### 1. Обновить конфигурацию
Создать файл `app/src/main/assets/config.properties`:
```properties
server.url=http://192.168.1.100:9081
room.number=1504
```

### 2. Обновить код клиента
```kotlin
// app/.../MainActivity.kt
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val config = loadConfig() // Загрузить из assets
        val orderRepository = OrderRepository(
            serverUrl = config.serverUrl,
            roomNumber = config.roomNumber
        )
        
        setContent { /* ... */ }
    }
}
```

### 3. Пересобрать и установить APK
```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 📋 Часть 3: Защита от сбоев

### Основные изменения в `OrderRepository.kt`

```kotlin
class OrderRepository(
    private val serverUrl: String,
    private val roomNumber: String
) {
    // Состояние подключения
    private val _connectionState = MutableStateFlow<ConnectionState>(
        ConnectionState.Disconnected("Not connected")
    )
    val connectionState = _connectionState.asStateFlow()
    
    init {
        // Автоматическое переподключение
        viewModelScope.launch {
            while (isActive) {
                try {
                    connectToServer()
                } catch (e: Exception) {
                    Log.e("OrderRepo", "Connection failed", e)
                    _connectionState.value = ConnectionState.Error(e)
                    delay(5000) // Повтор через 5 сек
                }
            }
        }
    }
    
    private suspend fun connectToServer() {
        _connectionState.value = ConnectionState.Connecting
        
        // WebSocket подключение
        client.webSocket("$serverUrl/ws/room/$roomNumber") {
            _connectionState.value = ConnectionState.Connected
            
            for (frame in incoming) {
                // Обработка обновлений
                val orders = Json.decodeFromString<List<Order>>(frame.data)
                _orders.value = orders
            }
        }
    }
    
    suspend fun createOrder(order: Order) {
        try {
            // Попытка отправить на сервер
            client.post("$serverUrl/api/orders") {
                setBody(order)
            }
        } catch (e: Exception) {
            // Сохранить локально для повторной отправки
            pendingOrdersDb.insert(order)
            Log.w("OrderRepo", "Order saved offline", e)
        }
    }
}
```

### UI индикатор подключения

```kotlin
// HomeScreen.kt
Row {
    when (connectionState) {
        is Connected -> {
            Icon(Icons.Default.CloudDone, tint = Color.Green)
            Text("Online")
        }
        is Connecting -> {
            CircularProgressIndicator(size = 16.dp)
            Text("Connecting...")
        }
        is Disconnected -> {
            Icon(Icons.Default.CloudOff, tint = Color.Gray)
            Text("Offline")
        }
        is Error -> {
            Icon(Icons.Default.Error, tint = Color.Red)
            Text("Error")
        }
    }
}
```

---

## ✅ Проверочный список

### Сервер
- [ ] Проверен доступный порт (9081 свободен, не конфликтует с Asterisk)
- [ ] JAR успешно собран
- [ ] Создан отдельный пользователь `posserver`
- [ ] Сервис запущен на Ubuntu (`systemctl status pos-server`)
- [ ] Логи не показывают ошибок (`journalctl -u pos-server`)
- [ ] Порт 9081 открыт в firewall
- [ ] Admin UI загружается (`curl http://IP:9081/admin`)
- [ ] **Asterisk работает без изменений** (`systemctl status asterisk`)

### Клиенты
- [ ] Конфиг обновлен с IP сервера
- [ ] APK пересобран и установлен
- [ ] Клиент подключается к серверу
- [ ] Заказы отображаются в реальном времени
- [ ] При отключении сервера клиент не крашится
- [ ] Заказы сохраняются локально в offline режиме

### Multi-Client
- [ ] Запущено 2+ клиента с разными номерами комнат
- [ ] Каждый клиент видит только свои заказы
- [ ] POS Admin показывает все заказы со всех комнат
- [ ] Обновление статуса на POS отражается на клиенте мгновенно

---

## 🔧 Troubleshooting

### ⚠️ ПЕРВОЕ ПРАВИЛО: Проверить Asterisk
```bash
# ВСЕГДА проверять перед любыми действиями!
sudo systemctl status asterisk
# Должен показать: active (running)

# Если Asterisk упал - НЕМЕДЛЕННО остановить POS
sudo systemctl stop pos-server

# Проверить логи Asterisk на ошибки
sudo tail -100 /var/log/asterisk/messages
```

### Сервер не запускается
```bash
# Проверить порт
sudo netstat -tlnp | grep 9081

# Если порт занят
sudo lsof -i :9081
sudo kill -9 <PID>

# Проверить логи
sudo journalctl -u pos-server -n 50 --no-pager

# Убедиться что не конфликтуем с Asterisk
sudo netstat -tlnp | grep -E '5060|8088|8089'
# Эти порты должны быть заняты asterisk, НЕ posserver!
```

### Клиент не может подключиться
```bash
# Проверить firewall на VM
sudo ufw status

# Проверить доступность с компьютера
ping 192.168.1.100
curl http://192.168.1.100:9081/admin

# Проверить на Android через adb logcat
adb logcat | grep "OrderRepo\|Ktor"
```

### Заказы не синхронизируются
- Проверить WebSocket подключение в логах сервера
- Убедиться, что `roomNumber` правильно установлен на клиенте
- Проверить JSON serialization (версии kotlinx-serialization должны совпадать)

---

## 📚 Дополнительные материалы

Полный план реализации: `implementation_plan.md`  
Tracking Tasks: `task.md`
