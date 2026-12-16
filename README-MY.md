# LUMEN TRANSFER — Android camera receiver (starter)

Projek ini ialah prototaip penerima kamera. Ia memaparkan kamera dan menukar purata kecerahan imej kepada bit 0/1. Ia BELUM menyahkod fail gambar JPG/PNG.

## Cara bina APK tanpa Android Studio

1. Log masuk ke GitHub dan cipta repository baharu bernama `LumenTransfer`.
2. Pilih Public atau Private, kemudian cipta repository.
3. Upload semua fail dan folder daripada projek ini ke repository (pastikan folder `.github/workflows` turut dimuat naik).
4. Pastikan branch utama bernama `main`.
5. Buka tab **Actions** pada repository.
6. Pilih **Build LUMEN TRANSFER APK** di sebelah kiri.
7. Tekan **Run workflow** > **Run workflow**.
8. Tunggu sehingga workflow selesai dengan tanda hijau.
9. Buka run tersebut, pergi ke bahagian **Artifacts**, muat turun `LumenTransfer-debug-apk`.
10. Extract ZIP artifact itu. Di dalamnya terdapat `app-debug.apk`. Pindahkan ke telefon Android dan pasang.

## Nota
- Build menggunakan GitHub Actions; tiada Android Studio diperlukan.
- Projek memerlukan sambungan internet semasa build di GitHub.
- APK debug belum diuji pada Redmi 14C sebenar.
- Untuk menerima gambar sebenar, protokol pemancar/penerima masih perlu dibangunkan: penyegerakan, preamble, panjang fail, checksum dan pembinaan semula bait/JPG.
- Jika GitHub meminta pengesahan, ikut arahan akaun GitHub anda.
