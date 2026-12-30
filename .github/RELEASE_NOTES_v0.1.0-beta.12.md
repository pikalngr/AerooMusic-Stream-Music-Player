Update terbaru AerooMusic sudah tersedia.

Ini rilis beta.12 untuk memperkuat perbaikan Search saat layanan musik menolak permintaan tanpa login dengan error 403.

Yang diperbaiki:
- Search: refresh identitas tamu sekarang selalu mengambil visitor id baru, walaupun pengambilan konfigurasi awal gagal atau mengembalikan visitor id yang sama dengan yang lama. Visitor id yang pernah ditolak tidak dipakai ulang.
- Search: kalau permintaan pertama masih ditolak (401/403), aplikasi mengulang dengan identitas baru. Kalau masih ditolak, aplikasi mencoba sekali lagi tanpa visitor id. Percobaan dibatasi, tidak berulang tanpa henti.
- Search: permintaan konfigurasi dibatasi 6 detik, permintaan pencarian 15 detik, dan total budget pencarian di UI dinaikkan dari 45 detik menjadi 75 detik supaya pemulihan identitas punya waktu cukup tanpa menggantung.
- Perbaikan antrean Play All, dukungan offline, lirik sinkron, Trending Now, dan fitur beta.11 lainnya tetap terbawa.

Cara update:
- Dari beta.11 atau beta.10 ke beta.12: buka Settings > General > Updates lalu cek update, atau tunggu dialog/notifikasi update. APK diunduh ke folder Download HP, lalu lanjut ke instalasi tanpa uninstall dan data tetap aman.
- Dari build beta lama yang memakai kunci tanda tangan berbeda: buka Settings > General > Backup data > Ekspor backup, simpan file backup di luar aplikasi, uninstall build lama, install beta.12, lalu buka Settings > General > Backup data > Impor backup. Download ulang lagu offline karena file audio tidak ikut tersimpan di backup.

Catatan:
- Saat instal, Android bisa menampilkan layar "Keamanan & Privasi Android: Tidak dapat memverifikasi developer aplikasi". Itu peringatan standar Android untuk APK di luar Play Store yang developernya belum terdaftar di verifikasi developer Google, bukan virus. Tekan "Tetap install" untuk lanjut. AerooMusic hanya meminta izin internet, notifikasi, dan pemasangan update; tidak ada akses kontak, SMS, lokasi, kamera, atau mikrofon.
- Pengecekan update berjalan otomatis secara berkala (minimal sekitar 15 menit) dan saat aplikasi dibuka. Notifikasinya bukan push instan.
- Backup mencakup playlist, lagu disukai, riwayat, dan pengaturan aman. File audio yang sudah diunduh tidak termasuk.
- APK beta.12 tetap memakai production key yang sama, jadi update dari beta.11 atau beta.10 terpasang di tempat tanpa uninstall.
