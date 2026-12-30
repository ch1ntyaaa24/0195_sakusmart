# Verifikasi Input Login & Keyboard/IME
- Uji ketik lewat *on-screen keyboard* sebelum menyimpulkan *state* form bermasalah.
- Uji injeksi teks via `adb shell input text "<teks>"` untuk memisahkan isu IME/keyboard fisik dari *state* Compose.
- Pantau Logcat (`SakuSmart` / `AndroidRuntime`) saat perpindahan fokus field.