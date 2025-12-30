# Application Configuration Guide

The POS Android Application is designed to be configurable without rebuilding the code. Key settings such as the Server URL, Room Number, and Guest Name can be modified by editing a configuration file.

## Configuration File Location
The configuration file is located inside the project at:
`app/src/main/assets/config.properties`

## How to Edit
Open the file in Android Studio or any text editor.

### Available Settings

| Setting | Description | Default |
| :--- | :--- | :--- |
| `server.host` | IP Address of the POS Server | `172.236.234.162` |
| `server.port` | Port of the POS Server | `9081` |
| `room.number` | Room Number assigned to this tablet | `1504` |
| `guest.name` | Name of the guest to greet on Home Screen | `Guest` |

### Example
```properties
server.host=192.168.1.50
server.port=9081
room.number=202
guest.name=John Doe
```

## Applying Changes
After saving the file, you must **Re-install the application** (Run from Android Studio) for the changes to take effect, as assets are packaged into the APK.
(Note: You do not need to modify Kotlin code, just this file).
