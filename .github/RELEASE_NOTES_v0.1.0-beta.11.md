Update terbaru AerooMusic sudah tersedia.

Ini rilis beta.11 untuk memperbaiki Search error 403 dan antrean Play All dari playlist yang keluar urutan.

Yang diperbaiki:
- Search: error 403 saat mencari tanpa login sudah diperbaiki. Identitas tamu (visitor id, versi client, API key) sekarang di-refresh kalau kedaluwarsa atau ditolak, lalu permintaan diulang sekali dengan identitas baru. Tidak lagi nyangkut di visitor id lama yang bikin "The music service refused this request (403)".
- Antrean Play All: "Putar semua" dan "Acak" dari playlist, album, atau Trending Now sekarang mempertahankan urutan playlist. Lagu di luar playlist tidak lagi nyelip otomatis waktu skip atau saat sisa antrean tinggal sedikit.
- Skip cepat: tombol next tetap menghormati lagu berikutnya di playlist meskipun daftar lagu masih dimuat.
- Daftar antrean: hapus lagu dari antrean tetap menjaga urutan sisanya.
- Single pick tetap memakai Auto mix/radio seperti biasa; mode playlist tidak mengisinya dengan lagu acak.

Cara update:
- Dari beta.10 ke beta.11: buka Settings > General > Updates lalu cek update, atau tunggu dialog/notifikasi update. APK diunduh ke folder Download HP, lalu lanjut ke instalasi tanpa uninstall dan data tetap aman.
- Dari build beta lama yang memakai kunci tanda tangan berbeda: buka Settings > General > Backup data > Ekspor backup, simpan file backup di luar aplikasi, uninstall build lama, install beta.11, lalu buka Settings > General > Backup data > Impor backup. Download ulang lagu offline karena file audio tidak ikut tersimpan di backup.

Catatan:
- Saat instal, Android bisa menampilkan layar "Keamanan & Privasi Android: Tidak dapat memverifikasi developer aplikasi". Itu peringatan standar Android untuk APK di luar Play Store yang developernya belum terdaftar di verifikasi developer Google, bukan virus. Tekan "Tetap install" untuk lanjut. AerooMusic hanya meminta izin internet, notifikasi, dan pemasangan update; tidak ada akses kontak, SMS, lokasi, kamera, atau mikrofon.
- Pengecekan update berjalan otomatis secara berkala (minimal sekitar 15 menit) dan saat aplikasi dibuka. Notifikasinya bukan push instan.
- Backup mencakup playlist, lagu disukai, riwayat, dan pengaturan aman. File audio yang sudah diunduh tidak termasuk.
