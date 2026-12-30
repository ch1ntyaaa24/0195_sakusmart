# Pemanggilan ADB & Kill Emulator
- Jika `adb` belum ada di `PATH`, panggil `$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe`.
- Matikan instance aktif dengan `adb -s emulator-5554 emu kill` lalu restart server bila perlu.