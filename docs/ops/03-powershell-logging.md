# Logging Emulator di PowerShell
- Simpan log ke direktori yang pasti ada (`$env:USERPROFILE\Documents\emu_log.txt`) menggunakan `Tee-Object`.
- Periksa baris akhir log dengan `Get-Content .\emu_log.txt -Tail 40`.