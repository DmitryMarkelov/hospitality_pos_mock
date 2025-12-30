# Production Deployment & Multi-Client Upgrade Walkthrough

## Overview
We have successfully migrated the POS Server to a production Ubuntu instance, ensuring seamless coexistence with the critical Asterisk PBX, and upgraded the Android client to support robust, resilient remote communication.

## 1. Production Server Deployment
The POS server is now a standalone application running on a remote Ubuntu VM.

*   **Host**: `172.236.234.162`
*   **Port**: `9081` (Selected to avoid conflicts with Asterisk's 5060/8088/etc)
*   **Service Name**: `pos-server` (Systemd)
*   **User**: `posserver` (Isolated system user)
*   **Java Version**: OpenJDK 21 (Headless)

### Verification
You can verify the server status via SSH:
```bash
ssh root@172.236.234.162
systemctl status pos-server
```

You can access the Admin Dashboard from your browser:
[http://172.236.234.162:9081/admin](http://172.236.234.162:9081/admin)

## 2. Asterisk Safety
We took extreme precautions to ensure the existing Asterisk PBX was untouched:
*   **Port Check**: Confirmed Asterisk uses 5060, 2000, etc. chosen 9081 for POS.
*   **Isolation**: POS runs as `posserver`, Asterisk runs as `asterisk`.
*   **Verification**: `systemctl status asterisk` confirms it is active and running.

## 3. Android Client Modernization
The Android application has been refactored to remove the local embedded server and connect to the production instance.

### Key Improvements
1.  **Remote Connection**: Uses `Ktor Client` with WebSockets to maintain a persistent connection to the server.
2.  **Resilience**:
    *   **Auto-Reconnect**: Automatically attempts to reconnect if the network drops.
    *   **Offline Queue**: Orders placed while offline are buffered and flushed automatically upon reconnection.
3.  **Efficiency**: Switching from `LocalDateTime` to `String` (ISO) and adding `@Serializable` ensures robust JSON communication.
4.  **Multi-Client Sync**: The server now assigns global "Row IDs" to orders, ensuring consistent ordering across multiple tablets.

### Configuration
The client configuration is located currently in `app/src/main/assets/config.properties`:
```properties
server.host=172.236.234.162
server.port=9081
room.number=1504
```

## 4. How to Test
1.  **Launch the Android App**: It will automatically connect to `172.236.234.162:9081`.
2.  **Open Admin UI**: Open the URL in your browser.
3.  **Place an Order**: Add items to cart and checkout in the app.
    *   **Result**: The order should appear instantly on the Admin UI (thanks to WebSockets).
4.  **Test Resilience**:
    *   Turn off Wi-Fi on the Android device (or Emulator).
    *   Place an order. (It will say "Order Placed" locally).
    *   Turn Wi-Fi back on.
    *   **Result**: The order will be sent to the server and appear on the Admin UI.

## 5. Troubleshooting
If the client fails to connect:
1.  Check if the firewall on the VM allows 9081 (currently inactive/allowed).
2.  Check `Logcat` on Android for `OrderRepo` tag.
3.  Ensure the Android device has internet access to the VM IP.
