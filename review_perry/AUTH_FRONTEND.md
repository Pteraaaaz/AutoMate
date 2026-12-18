# Frontend autentikasi AutoMate

## Struktur dan navigasi

- Kotlin + XML + Material Components, mengikuti stack proyek.
- `auth/AuthActivity.kt` menjadi launcher dan host tanpa bottom navigation.
- `WelcomeFragment`, `LoginFragment`, `RegisterFragment`, dan `OtpFragment` memakai back stack `FragmentManager` yang sama dengan pola navigasi proyek.
- `MainActivity` tetap menjadi host navigasi utama dengan bottom navigation. Beranda dapat dibuka sebagai demo setelah validasi lokal.
- Kembali dari OTP mengembalikan pengguna ke formulir asal. Tautan ubah nomor memakai alur yang sama. Kembali dari Register menuju layar asal (Pembuka atau Login); kembali dari Login menuju Pembuka. Tautan Masuk di sini dari Register membuka Login dengan Pembuka sebagai halaman sebelumnya.
- Isian biasa disimpan melalui state view Fragment dengan ID stabil. Kata sandi disimpan sementara di ViewModel Fragment agar tetap ada saat kembali atau rotasi, tanpa menulis kata sandi ke disk. Setelah proses aplikasi dihentikan sistem, kata sandi perlu diisi lagi.

## Tampilan dan perilaku

- Palet jingga/navy, latar biru pucat, kartu putih, sudut membulat, logo vector AutoMate, header kembali/bantuan, dan tab nomor/email mengikuti referensi.
- Login: validasi sesuai mode, prefix +62, tampil/sembunyi sandi, checkbox perangkat, tautan Register, serta akses OTP WhatsApp.
- Register: langkah 1/2, nama, nomor, email, sandi minimal 8 karakter, indikator kekuatan, persetujuan wajib, serta Garasi Digital opsional yang bisa dibuka/tutup.
- OTP: nomor disamarkan, satu input numerik enam digit yang mendukung paste, validasi lengkap/salah/kedaluwarsa, cooldown kirim ulang 30 detik, masa berlaku 5 menit, dan konteks Login/Register.
- Seluruh formulir memakai NestedScrollView. Host menangani inset sistem dan keyboard agar tombol bisa dijangkau pada layar kecil.
- Tema autentikasi Light terpisah menjaga tampilan referensi saat perangkat menggunakan dark mode.
- Compile SDK disesuaikan dari 37.1 ke 37.0 yang tersedia lokal dan didukung AGP 9.2.1. Min SDK, target SDK, dan versi dependensi tetap.

## Batas integrasi

Belum ada backend, kontrak OTP, atau kode autentikasi pada proyek awal. Semua login, register, dan OTP merupakan **simulasi lokal**, diberi label di UI. Kode demo **123456**, berlaku 5 menit. Kirim ulang hanya mereset sesi demo; tidak mengirim WhatsApp. Dialog hasil menyebut simulasi dan menawarkan beranda demo. Tidak ada akun, token, sesi login, atau data garasi yang dibuat di server. Checkbox ingat perangkat hanya mempertahankan state UI, belum menyimpan sesi.

Google, Apple ID, pemulihan sandi, bantuan, serta dokumen ketentuan/privasi menampilkan penjelasan bahwa layanan/dokumen belum tersedia. Tidak ada status berhasil palsu.

Untuk integrasi produksi, ganti `DemoOtp` dan pemanggilan `completeDemo` dengan layanan autentikasi serta rute hasil yang disepakati. Panjang kode saat ini 6 karena kontrak belum ada. Verifikasi OTP dan penerbitan token harus dilakukan server.

## Verifikasi

Perintah build: `gradlew.bat assembleDebug testDebugUnitTest assembleDebugAndroidTest`.

Hasil akhir, dijalankan langsung pada folder proyek AutoMate tanggal 12 Desember 2026:

- **BUILD SUCCESSFUL** (69 task), APK aplikasi dan APK tes instrumentasi berhasil dibuat.
- **4 unit test lulus, 0 gagal**: 3 tes autentikasi baru dan 1 tes bawaan proyek.
- Dua skenario instrumentasi berhasil dikompilasi, belum dieksekusi karena system image emulator tidak tersedia.
- `git diff --check` lulus dan seluruh XML resource baru dapat diparse.
- APK: `app/build/outputs/apk/debug/app-debug.apk`.
- Laporan unit test: `app/build/reports/tests/testDebugUnitTest/index.html`.

- `AuthValidationTest`: normalisasi nomor Indonesia dan penolakan input salah; email, sandi, masking; OTP lengkap/salah/kedaluwarsa/valid.
- `AuthFlowTest`: Login → OTP → kembali, mode email, Register → OTP → ubah nomor, persetujuan, pemulihan isian dan garasi setelah rekreasi Activity, serta hasil simulasi OTP valid.
- AVD `Medium_Phone_API_37.0` terdaftar tetapi system image `system-images/android-37.0/google_apis_playstore/x86_64` tidak tersedia. Tes instrumentasi dan pemeriksaan visual/keyboard pada emulator belum dapat dijalankan. Setelah image tersedia, jalankan `gradlew.bat connectedDebugAndroidTest` dan periksa ketiga halaman di emulator.

### Pemeriksaan manual saat emulator tersedia

1. Buka aplikasi; pastikan Login terlihat tanpa bottom navigation. Beralih nomor/email, coba input salah, tampil/sembunyi sandi, lalu OTP dengan nomor valid.
2. Coba kode kurang dari 6 digit, kode salah, paste `123456`, cooldown kirim ulang, dan kode setelah 5 menit. Pastikan tombol ubah nomor dan kembali mempertahankan konteks.
3. Buka Register. Coba sandi 7 karakter dan formulir tanpa persetujuan. Isi valid, buka garasi, lanjut OTP, rotasi perangkat, lalu kembali. Periksa seluruh isian.
4. Coba layar kecil, font besar, dan keyboard terbuka; semua tombol harus bisa dicapai dengan scroll. Google/Apple/pemulihan sandi harus menampilkan keterangan belum terintegrasi.

## Penyempurnaan detail referensi

Detail Login dan Register disesuaikan dengan dua foto resolusi lebih tinggi: font Plus Jakarta Sans lokal, logo hero vector dan badge petir, ikon garis yang seragam, logo Google/Apple, prefix negara Register terpisah dari input, step indicator, empat segmen kekuatan sandi, kartu Garasi Digital dengan ikon mobil/subjudul, checkbox, divider, tautan, serta footer keamanan. Posisi lupa sandi dipindah ke baris label Kata Sandi. Form Android tetap memakai ID dan alur autentikasi yang sama. Logo header merupakan rekonstruksi vector karena aset logo asli terpisah belum tersedia.

Font berlisensi SIL Open Font License; salinannya tersedia di `licenses/PlusJakartaSans-OFL.txt`. Preview memuat font dari aset lokal dan server membaca ulang file saat refresh.

Verifikasi setelah revisi: Gradle `assembleDebug testDebugUnitTest assembleDebugAndroidTest` berhasil; 4 unit test lulus. Preview diperiksa pada lebar 390 dan 320 piksel tanpa overflow horizontal. Uji browser mencakup persetujuan wajib, Register → OTP, pesan kode salah, kembali dengan isian dan persetujuan tetap terisi, pergantian mode Email/HP, Login → OTP, serta kode demo valid. Emulator Android masih belum dapat dijalankan karena system image AVD tidak tersedia.

## Halaman pembuka

Halaman awal autentikasi sekarang `WelcomeFragment`: hanya logo, nama AutoMate, tombol Login, dan tombol Register. Header bantuan/kembali disembunyikan di halaman ini. Login → Kembali mengarah ke Pembuka, termasuk ketika Login dibuka dari tautan Masuk di sini setelah membuka Register langsung. OTP tetap kembali ke formulir asal.

Preview memiliki rute `#welcome` dengan alur identik; tautan langsung `#login` dan `#register` menyiapkan Pembuka sebagai dasar navigasi. Diverifikasi di browser: Login → Kembali → Pembuka, Pembuka → Register → Masuk di sini → Login → Kembali → Pembuka, dan tombol Back browser. Build Android dan kompilasi tiga skenario instrumentasi berhasil; 4 unit test lulus. Tes emulator belum dijalankan karena system image AVD belum tersedia.


## Penyederhanaan Login

Judul Login diganti dari “Selamat Datang Kembali” menjadi “Login”. Tombol masuk cepat via OTP WhatsApp beserta handler-nya dihapus dari Android dan preview web. Login tetap memakai nomor/email dan kata sandi; OTP pendaftaran tetap tersedia. Tes instrumentasi Login diperbarui untuk validasi nomor, email, dan sandi.


Redesign terbaru halaman pembuka mengikuti referensi susunan judul, deskripsi, logo tengah, tombol berdampingan, dan kontrol bahasa. Detail file serta hasil verifikasi tercatat pada WELCOME_REDESIGN.md.

