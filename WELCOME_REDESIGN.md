# Redesign halaman pembuka AutoMate

Perubahan langsung pada proyek Android `C:\Kuliah\Semester 5\MTS\Project Lec\AutoMate`.

## Penerapan referensi

- Judul “Selamat Datang” dan deskripsi layanan AutoMate diletakkan di bagian atas, rata tengah.
- Area tengah menggunakan kembali `auth_logo` dan nama aplikasi. Logo menjadi pengganti ilustrasi Plasticpay pada referensi; tidak memakai merek atau ilustrasi produk lain.
- Dua tombol berdampingan di bawah: Register sebagai aksi utama di kiri, Login sebagai outline di kanan.
- Baris bahasa di bawah tombol mengikuti posisi referensi. Saat ini hanya Bahasa Indonesia tersedia; tidak ada pilihan bahasa yang belum diterjemahkan.
- Latar `auth_background`, teks `auth_ink`/`auth_muted`, tombol `auth_rust`, serta resource `white` diambil dari resource yang sudah ada. Tidak mengubah tema global atau palet halaman lain.
- Font Plus Jakarta Sans dan logo vector yang sudah ada dipakai kembali. Ukuran sentuh tombol minimal 56dp dan kontrol bahasa minimal 52dp. Layout memakai NestedScrollView, ruang fleksibel di tengah, serta tinggi tombol yang dapat bertambah saat teks membesar.

## Struktur dan navigasi

Tetap memakai `WelcomeFragment` dalam `AuthActivity`. Tidak membuat Activity atau host baru. Handler Login/Register yang sudah ada dipertahankan. Back dari keduanya kembali ke Pembuka ketika dibuka dari sana.

File Login/Register/OTP, AuthActivity, serta tema dan warna autentikasi diperiksa melalui hash sebelum/sesudah dan tidak berubah. Pada preview web, perubahan HTML hanya di section Welcome; script navigasi dan form tidak diubah. CSS tambahan dibatasi ke Welcome.

## File yang diubah

- `app/src/main/res/layout/fragment_welcome.xml`: susunan layar, tombol berdampingan, logo tengah, kontrol bahasa.
- `app/src/main/res/values/welcome_strings.xml`: teks khusus halaman pembuka.
- `app/src/main/res/drawable/welcome_language_background.xml`: bingkai kontrol bahasa memakai warna resource AutoMate.
- `app/src/main/java/com/example/automate/auth/WelcomeFragment.kt`: dialog Bahasa Indonesia dan peran aksesibilitas kontrol bahasa; handler navigasi tetap.
- `app/src/androidTest/java/com/example/automate/AuthFlowTest.kt`: menambah pemeriksaan Back langsung dari Register pada skenario navigasi yang sudah ada.
- `web-preview/index.html` dan `web-preview/styles.css`: preview Welcome diselaraskan dengan Android.

## Skill yang dipakai

- Uncodixfy lokal: `C:/Users/Axioo Pongo/.codex/skills/uncodixfy/SKILL.md` dan panduan referensinya. Referensi pengguna dan palet produk diprioritaskan; tidak menambah kartu dekoratif, animasi, atau elemen di luar susunan yang diminta.
- [UI-UX Pro Max resmi](https://github.com/nextlevelbuilder/ui-ux-pro-max-skill/blob/main/.claude/skills/ui-ux-pro-max/SKILL.md), beserta `references/pro-rules.md` dan `references/quick-reference.md`: hierarki, kontras, ukuran sentuh, safe area, semantik kontrol, dan navigasi Back. Panduan dibaca dari repositori resmi karena skill belum tersedia lokal. Tidak memasang skill global atau mengklaim hasil pencarian database; runtime Python lokal tidak tersedia untuk menjalankan mesin pencari skill.

## Hasil verifikasi

- `gradlew.bat assembleDebug testDebugUnitTest assembleDebugAndroidTest`: **BUILD SUCCESSFUL**.
- **4 unit test lulus**, 0 gagal. Tiga skenario instrumentasi berhasil dikompilasi.
- Kontras teks: putih/rust **6,39:1**, deskripsi/latar **5,17:1**, judul/latar **15,44:1**.
- Preview browser diperiksa pada 375×812, 320×568, dan landscape 812×375. Tidak ada overflow horizontal; tombol dapat dijangkau dengan scroll pada landscape.
- Browser: Pembuka → Login → Back → Pembuka dan Pembuka → Register → Back → Pembuka lulus. Kontrol bahasa menampilkan informasi Bahasa Indonesia.
- Emulator Android dan pengujian ukuran font sistem belum dijalankan: tidak ada device terhubung, dan system image AVD `android-37.0/google_apis_playstore/x86_64` tidak tersedia. Tema autentikasi tetap Light sesuai desain awal; tidak menambahkan varian gelap atau animasi baru.

Preview: http://localhost:4173/#welcome

APK: `app/build/outputs/apk/debug/app-debug.apk`.


Perubahan lanjutan: pilihan bahasa di halaman pembuka dihapus dari Android dan preview. Handler dialog, string, drawable bingkai, serta CSS khusus kontrol bahasa juga dihapus. Tombol Register/Login tetap berdampingan pada bagian bawah.

## Photo welcome update

The latest supplied car photo (`codex-clipboard-cc2ef518-beb4-414c-a69d-d176b5488d6c.png`) replaces the central logo composition. It is copied unchanged into `app/src/main/res/drawable-nodpi/welcome_car.png` and `web-preview/assets/welcome-car.png`. The reference's photograph-led composition is applied with center-crop/cover, a dark navy gradient overlay, white heading and description in the lower portion, and stacked pill-shaped Login and Register buttons. AutoMate orange replaces reference yellow; dark navy button text preserves contrast. Language selection remains removed.

Updated files: `fragment_welcome.xml`, `welcome_photo_scrim.xml`, `welcome_strings.xml`, the two photo assets, and preview HTML/CSS/server whitelist. AuthActivity, WelcomeFragment handlers, Login/Register/OTP layouts and logic remain unchanged (hash-verified).

Verification: Gradle `assembleDebug testDebugUnitTest assembleDebugAndroidTest` succeeded, 4 unit tests passed, and instrumented tests compiled. Browser checks at 375×812 and 320×568 confirmed image loading, no horizontal overflow, reachable 52px buttons, both navigation routes, and Back to Welcome. Android emulator execution remains unverified because the configured AVD system image is unavailable.
