# PRD: Aplikasi CCTV dari HP Android Bekas

Dec 15, 2026 @Duwi

## 1. Ringkasan Produk

Aplikasi Android (nama sementara: **CamBekas**) mengubah HP Android bekas menjadi kamera CCTV HD yang bisa dipantau dari HP utama kapan saja dan dari mana saja, lengkap dengan walkie-talkie dua arah, perekaman otomatis saat ada gerakan, dan penyimpanan ke Google Drive.

Satu aplikasi punya dua mode: **Mode Kamera** (dipasang di HP bekas) dan **Mode Monitor** (dipakai di HP utama).

### Latar belakang

Kamera CCTV IP dari toko harganya mahal dan sering terkunci pada aplikasi vendor. Banyak orang punya HP bekas dengan kamera yang masih bagus, tetapi tidak terpakai. Aplikasi ini memanfaatkan perangkat itu agar biaya pemasangan mendekati nol.

### Tujuan

1. Mengubah HP Android bekas menjadi kamera pengawas yang stabil dan berjalan 24 jam.
2. Memberi akses pantau jarak jauh tanpa pengaturan jaringan yang rumit (tanpa port forwarding).
3. Merekam otomatis hanya saat ada kejadian, supaya penyimpanan hemat.
4. Kompatibel dengan ekosistem lain: mode IP Camera (RTSP) dan Google Assistant/Google Home.

### Metrik keberhasilan

| Metrik | Target MVP |
| --- | --- |
| Waktu dari instal sampai kamera tampil di HP utama | ≤ 3 menit |
| Latensi live view (jaringan 4G/Wi-Fi normal) | ≤ 2 detik |
| Kualitas live view | 480p–720p, menyesuaikan kemampuan HP dan jaringan |
| Akurasi deteksi gerak (kejadian nyata terdeteksi) | ≥ 90% |
| Notifikasi gerak sampai ke HP utama | ≤ 5 detik |
| Kamera tetap hidup tanpa berhenti sendiri | ≥ 7 hari terus-menerus (saat dicolok charger) |

### Keputusan proyek

Keputusan berikut berlaku untuk seluruh dokumen. Prinsipnya: sederhana, tetapi stabil dipakai sehari-hari.

| Hal | Keputusan | Dampak pada produk |
| --- | --- | --- |
| Pemakaian | Pribadi, tidak dirilis ke Google Play | Dipasang langsung lewat file APK; tidak perlu verifikasi publik atau banyak pengguna |
| Jumlah kamera | 1–3 kamera sekaligus | HP utama menampilkan grid 1–3 kamera; kualitas grid rendah, layar penuh naik ke 720p |
| Anggaran server | Gratis | Firebase paket gratis + STUN Google + layanan TURN gratis berkuota; tanpa VPS |
| Android terendah | Android 5.0 (API 21) | Tanpa zoom optik (butuh Android 9+) dan tanpa mode malam bawaan (butuh Android 12+); cahaya rendah lewat pengaturan eksposur dan perangkat lunak |
| Pengembang | Satu orang | Fase 1 hanya berisi fitur inti; Google Assistant dan ONVIF menjadi opsional di akhir |

### Hal yang harus diuji sejak prototipe

1. **Sambungan dari jaringan seluler.** TURN gratis punya kuota terbatas; pastikan live view dari 4G/5G ke rumah Anda berhasil.
2. **Versi pustaka di Android 5.** Pustaka WebRTC dan Firebase versi terbaru bisa menuntut Android lebih tinggi; kunci versi yang masih mendukung API 21 dan uji di HP bekas Anda sebelum menambah fitur.
3. **Ketahanan HP bekas.** Uji dicolok charger 24 jam: suhu, baterai, dan apakah aplikasi tetap hidup.

## 2. Target Pengguna & Skenario

Pengguna utama adalah pemilik rumah, toko, atau usaha kecil (termasuk UMKM) yang butuh pengawasan murah dan mudah dipasang tanpa teknisi.

| Persona | Kebutuhan | Skenario |
| --- | --- | --- |
| Pemilik rumah | Memantau rumah saat bekerja atau bepergian | Melihat teras dari kantor, bicara dengan kurir lewat walkie-talkie |
| Pemilik toko/UMKM | Mengawasi kasir, gudang, dan etalase | Menerima notifikasi bila ada gerakan setelah jam tutup, memutar rekaman di Drive |
| Orang tua / pengasuh | Memantau anak, lansia, atau bayi | Kamera di kamar dengan mode cahaya rendah, suara dua arah |
| Pengguna teknis | Menyambungkan ke sistem lain | Memakai mode IP Camera (RTSP) di aplikasi NVR atau Home Assistant |

### Skenario utama

1. Pengguna memasang aplikasi di HP bekas, memilih **Mode Kamera**, lalu meletakkannya di dudukan sambil dicolok charger.
2. Pengguna memasang aplikasi di HP utama, memilih **Mode Monitor**, dan memindai kode QR dari HP bekas.
3. Kamera muncul di daftar; pengguna melihat live view, zoom, dan bicara lewat walkie-talkie.
4. Saat ada gerakan, HP bekas merekam, mengunggah ke Google Drive, dan mengirim notifikasi ke HP utama.

## 3. Lingkup Produk

MVP fokus pada live view jarak jauh, walkie-talkie, deteksi gerak, dan penyimpanan; fitur integrasi (IP Camera dan Google Assistant) menyusul di fase berikutnya karena butuh pengerjaan dan sertifikasi tambahan.

| Fitur | MVP (Fase 1) | Fase 2 | Opsional (terakhir) |
| --- | --- | --- | --- |
| Live view HD jarak jauh, 1–3 kamera | Ya |  |  |
| Kamera depan/belakang, ganti langsung | Ya |  |  |
| Zoom digital (pinch) | Ya |  |  |
| Walkie-talkie (push-to-talk) | Ya |  |  |
| Deteksi gerak + notifikasi | Ya |  |  |
| Rekam foto resolusi tinggi / video bersuara ke memori HP | Ya |  |  |
| Simpan ke Google Drive |  | Ya |  |
| Peningkatan cahaya rendah (perangkat lunak) |  | Ya |  |
| Mode IP Camera (RTSP) |  | Ya |  |
| Retensi rekaman, zona deteksi, jadwal rekam |  | Ya |  |
| Integrasi Google Assistant / Google Home |  |  | Ya |
| ONVIF untuk aplikasi NVR |  |  | Ya |

### Di luar lingkup

- Aplikasi iOS.
- Analisis AI (pengenalan wajah, orang vs hewan) pada versi awal.
- Perangkat keras tambahan (sensor, sirene, pan-tilt motor).
- Siaran publik atau berbagi kamera ke banyak orang tak dikenal.

## 4. Kebutuhan Fungsional

Setiap kebutuhan diberi kode (FR-xx) dan prioritas: **P0** wajib di MVP, **P1** fase 2, **P2** fase 3.

### 4.1 Streaming & akses jarak jauh

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| FR-01 | Live view HD: 720p bila HP dan jaringan mampu, turun otomatis ke 480p atau 360p | P0 |
| FR-02 | Pairing HP bekas ke HP utama lewat kode QR dan akun Google yang sama | P0 |
| FR-03 | Akses dari jaringan mana pun (Wi-Fi, 4G/5G) tanpa port forwarding | P0 |
| FR-04 | Indikator status kamera: online/offline, level baterai, kekuatan sinyal | P0 |
| FR-05 | Pantau 1–3 kamera sekaligus: grid memakai kualitas rendah, layar penuh naik ke 720p | P0 |

### 4.2 Kamera

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| FR-10 | Pilih kamera depan atau belakang, dapat diganti dari HP utama saat live | P0 |
| FR-11 | Zoom digital lewat pinch atau slider dari HP utama | P0 |
| FR-12 | Zoom optik/telephoto tidak dibuat: butuh API multi-kamera Android 9+, sedangkan target terendah Android 5.0 | Tidak dikerjakan |
| FR-13 | Mode cahaya rendah: naikkan eksposur dan ISO, turunkan fps, dan pertajam gambar lewat perangkat lunak (mode malam bawaan Android tidak tersedia di Android 5) | P1 |
| FR-14 | Kontrol manual dasar: kecerahan, fokus, senter/lampu sebagai penerang | P1 |

### 4.3 Walkie-talkie (audio dua arah)

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| FR-20 | Tombol tahan-untuk-bicara di HP utama; suara terdengar di speaker HP bekas | P0 |
| FR-21 | Mendengar suara sekitar kamera (mikrofon) saat live view, dapat dimatikan | P0 |
| FR-22 | Peredam gema (echo cancellation) dan peredam bising | P1 |

### 4.4 Deteksi gerak & perekaman

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| FR-30 | Deteksi gerak di perangkat (on-device) lewat perbandingan frame, tingkat sensitivitas dapat diatur | P0 |
| FR-31 | Saat gerakan terdeteksi: kirim notifikasi push ke HP utama | P0 |
| FR-32 | Opsi hasil rekam: **foto resolusi tinggi** atau **video bersuara** (durasi klip 10–60 detik, ada pra-rekam 3 detik) | P0 |
| FR-33 | Jeda antar-kejadian (cooldown) agar tidak membanjiri notifikasi | P0 |
| FR-34 | Zona deteksi (menggambar area yang dipantau) dan jadwal aktif | P2 |
| FR-35 | Rekam manual dan foto manual dari HP utama | P0 |

### 4.5 Penyimpanan & pemutaran

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| FR-40 | Simpan rekaman ke memori perangkat (folder khusus aplikasi), dengan batas kuota dan hapus otomatis rekaman terlama | P0 |
| FR-41 | Unggah otomatis ke Google Drive (folder per kamera dan per tanggal), opsi hanya lewat Wi-Fi | P1 |
| FR-42 | Galeri kejadian di HP utama: daftar klip, pemutar, bagikan, hapus | P0 |
| FR-43 | Retensi dapat diatur (misalnya 7, 14, 30 hari) | P1 |

### 4.6 Integrasi

| Kode | Kebutuhan | Prioritas |
| --- | --- | --- |
| FR-50 | Mode IP Camera: server RTSP di jaringan lokal (opsional dengan username dan password), agar bisa dibuka di VLC, aplikasi NVR, atau Home Assistant | P1 |
| FR-51 | Dukungan ONVIF dasar untuk penemuan otomatis di aplikasi NVR | Opsional |
| FR-52 | Integrasi Google Assistant/Google Home: kamera muncul di Google Home dan bisa ditampilkan lewat perintah suara | Opsional, paling akhir |

### 4.7 Pengaturan

- Kualitas video (resolusi, fps, bitrate) dan mode hemat data.
- Mode hemat baterai: layar mati saat streaming, kecerahan minimum.
- Mulai otomatis setelah HP menyala ulang (boot) dan pulih sendiri bila aplikasi berhenti.

## 5. Kebutuhan Non-Fungsional

| Aspek | Kebutuhan |
| --- | --- |
| Kompatibilitas | Android 5.0 (API 21) ke atas; RAM minimal 1 GB; Google Play Services harus bisa diperbarui di HP bekas |
| Performa | Latensi live view ≤ 2 detik; encoding H.264 memakai hardware encoder; CPU rata-rata di bawah 40% |
| Keandalan | Berjalan 24 jam sebagai foreground service; pulih otomatis bila koneksi putus atau aplikasi dihentikan sistem; mulai otomatis setelah HP restart |
| Baterai & panas | Disarankan dicolok charger terus; ada peringatan suhu tinggi dan opsi batas pengisian; mode hemat saat baterai di bawah 20% |
| Keamanan | Video dan audio terenkripsi (WebRTC DTLS-SRTP); login Google; pairing lewat QR sekali pakai; RTSP wajib kata sandi; tidak ada akses publik tanpa autentikasi |
| Privasi | Tidak ada video disimpan di server pengembang; rekaman hanya di perangkat dan Google Drive pemilik; ada indikator di layar HP bekas bahwa kamera aktif; kebijakan privasi dan persetujuan izin kamera, mikrofon, dan notifikasi |
| Penggunaan data | Mode hemat data (480p) dan opsi unggah Drive hanya lewat Wi-Fi |
| Bahasa | Indonesia (utama) dan Inggris |
| Kepatuhan | Dipasang langsung (APK) untuk pemakaian pribadi; tetap beri tahu orang yang direkam sesuai aturan setempat |

## 6. Arsitektur & Teknologi

*Diagram: Video dan suara mengalir langsung antar-HP; server hanya menyambungkan (arsitektur sistem · 2 HP, server ringan, Google Drive)*

Video dan suara berjalan langsung dari HP bekas ke HP utama lewat WebRTC; server hanya mempertemukan kedua HP, menjadi relay cadangan, dan mengirim notifikasi. Rekaman tersimpan di HP bekas dan Google Drive pemilik, bukan di server.

### Pilihan teknologi

| Komponen | Pilihan | Alasan |
| --- | --- | --- |
| Aplikasi | Kotlin (Android native), minSdk 21 | Butuh akses penuh kamera, mikrofon, dan layanan latar belakang |
| Kamera | CameraX + Camera2 interop | Zoom digital dan kontrol eksposur untuk cahaya rendah; mendukung Android 5.0 |
| Streaming & walkie-talkie | WebRTC | Latensi rendah, audio dua arah, terenkripsi bawaan |
| Signaling | Firebase (Auth Google + Firestore/Realtime Database) | Gratis di skala kecil, login Google sudah tersedia |
| Relay | Layanan TURN gratis (terkelola) | Cadangan saat sambungan langsung gagal; kuota gratis terbatas |
| Notifikasi | Firebase Cloud Messaging | Standar di Android |
| Deteksi gerak | Selisih frame grayscale beresolusi kecil | Ringan untuk HP lama |
| Penyimpanan | MediaStore + Google Drive API (cakupan `drive.file`) | Tanpa akses ke seluruh isi Drive |
| Mode IP Camera | Server RTSP di aplikasi (mis. pustaka RootEncoder) | Terbaca di VLC, NVR, Home Assistant |
| Google Home | Smart Home cloud-to-cloud dengan trait kamera | Opsional, dikerjakan paling akhir; cek syarat terbaru Google sebelum mulai |

### Catatan untuk pengembang pemula

Aplikasi ini tidak bisa dibuat dengan platform no-code seperti AppSheet, karena butuh kamera, streaming real-time, dan layanan yang tetap hidup di latar belakang. Untuk pemula, urutan belajar yang disarankan: Kotlin dasar, CameraX, lalu WebRTC.

## 7. Alur Pengguna & Layar

*Diagram: Dari pemasangan sampai notifikasi, semua langkah ada dalam satu aplikasi (alur pengguna · pemasangan, kejadian gerak, notifikasi)*

Pemasangan cukup sekali; setelah itu kejadian gerak berjalan otomatis sampai pengguna menerima notifikasi dan bisa langsung melihat atau bicara.

### Layar utama

| Mode | Layar | Isi |
| --- | --- | --- |
| Kamera | Beranda kamera | Status (online, baterai, suhu), pilih kamera depan/belakang, kualitas, tombol mulai/berhenti, QR pairing |
| Kamera | Pengaturan deteksi | Sensitivitas, cooldown, pilihan foto HD atau video bersuara, kuota penyimpanan |
| Monitor | Daftar kamera | Kartu tiap kamera dengan pratinjau dan status |
| Monitor | Live view | Video, slider zoom, ganti kamera, tombol tahan-untuk-bicara, rekam dan foto manual, senter |
| Monitor | Galeri kejadian | Daftar klip per tanggal, pemutar, bagikan, hapus |
| Keduanya | Pengaturan | Akun Google, Google Drive, mode hemat data, notifikasi |

## 8. Risiko & Pertanyaan Terbuka

| Risiko | Dampak | Mitigasi |
| --- | --- | --- |
| Android membatasi kamera di latar belakang dan mematikan aplikasi untuk hemat baterai | Kamera berhenti tanpa disadari | Foreground service bertipe kamera + notifikasi permanen, minta pengecualian optimasi baterai, watchdog yang menghidupkan ulang |
| Koneksi langsung (P2P) gagal di jaringan seluler tertentu (NAT ketat) | Live view tidak muncul | Pakai STUN Google + layanan TURN gratis; uji dari jaringan seluler Anda sejak prototipe karena kuota gratis terbatas |
| Baterai HP bekas menggembung bila dicolok terus-menerus | Bahaya keselamatan | Peringatan suhu, saran melepas baterai atau memakai pembatas pengisian, panduan penggunaan aman di aplikasi |
| Kualitas kamera dan chip tiap HP berbeda | Video patah-patah di HP lama | Deteksi kemampuan perangkat saat pertama dipakai, pilih resolusi dan bitrate otomatis |
| Integrasi Google Home membutuhkan Cloud-to-cloud dan proses sertifikasi Google | Fase 3 mundur | Dikerjakan paling akhir dan opsional; alternatifnya RTSP untuk Home Assistant |
| Izin Google Drive tingkat sensitif memerlukan verifikasi aplikasi OAuth | Untuk pemakaian pribadi cukup mode pengujian; cek masa berlaku login | Pakai cakupan `drive.file` (hanya file buatan aplikasi) yang lebih ringan verifikasinya |
| Deteksi gerak salah (bayangan, hujan, serangga di malam hari) | Notifikasi palsu berlebihan | Sensitivitas, zona, cooldown, dan filter ukuran objek |

### Pertanyaan terbuka

- [ ] Merek, tipe, dan RAM HP bekas yang akan dipakai (menentukan resolusi dan fps yang realistis)
- [ ] Apakah HP bekas masih bisa memperbarui Google Play Services?
- [ ] Jenis internet di rumah (provider, apakah sering putus)
- [ ] Apakah HP bekas boleh dicolok charger terus-menerus?

## 9. Roadmap

*Diagram: Tiga fase; fase berikutnya dimulai setelah gerbang kualitas terpenuhi (roadmap · 3 fase, 2 gerbang kualitas)*

Fase 1 membuktikan bahwa inti produk (melihat, bicara, merekam saat gerak) stabil di HP bekas. Estimasi waktu belum dicantumkan karena bergantung pada jumlah pengembang dan pengalaman tim.

### Langkah awal yang disarankan

1. Buat prototipe kecil: tampilkan kamera HP bekas ke HP utama lewat WebRTC di Wi-Fi yang sama.
2. Uji di 2–3 HP bekas yang berbeda untuk melihat batas performa dan suhu.
3. Tambahkan jaringan seluler (TURN) dan notifikasi push.
4. Tambahkan deteksi gerak dan penyimpanan lokal, lalu ukur akurasi dan hasil positif palsu.
5. Jawab pertanyaan terbuka di bagian 8 sebelum mulai Fase 2.
