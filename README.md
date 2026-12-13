# Kavi Multi

Aplikasi Android pribadi untuk Thoriq: container multi-akun muse.ai dengan
isolasi sesi per profil WebView, daftar akun model inbox (pencarian, filter,
bar kuota, badge persetujuan), mode malam Terang/Gelap/Ikut sistem, popup
kuota (best-effort dari halaman/sesi muse.ai akun sendiri), badge pesan
masuk dan approval, monitor RAM/Ops/grafik aktivitas 7 hari,
unduhan lampiran blob/data, tab Ruang Tim (grup web Thoriq + Kavi + Gesho
+ Gemini), dan updater dalam aplikasi yang terverifikasi.

Clean-room: kode orisinal ditulis dari nol (Java + Android Views programmatic
+ androidx.webkit). Bukan aplikasi resmi Meta dan tidak berafiliasi dengan Meta.

Versi saat ini: **v1.3.2** (versionCode 14) • package `com.jason.kavimulti`
• minSdk 26 • targetSdk 34.
SHA-256 `KaviMulti-v1.3.2.apk`:
`d8dec354e2e30ade79e899203a6a1504d0b117c4a609d1bb01fa761cd7b4e86f`
Fingerprint sertifikat (sama sejak v1.0.0):
`a3:c9:48:3b:6b:0f:20:cf:4f:a3:9a:e6:23:84:30:ce:fd:59:45:7e:cf:13:3a:3f:da:d9:9c:40:f2:09:23:37`

v1.3.2: tab Sesi kembali membuka chat Muse terakhir (tab Akun tetap daftar akun), izin mikrofon muse.ai untuk telepon/dikte, foto profil Kavi+Gesho dari Thoriq.

## Pasang
Pasang APK **menimpa** versi sebelumnya (jangan uninstall dulu). Package dan
tanda tangannya sama persis sejak v1.0.0, jadi data, kartu akun, dan login
muse.ai tetap tersimpan.

## Update lewat repo GitHub (GitHub Releases)
Source tinggal di repo ini; tiap update diterbitkan sebagai GitHub Release.

1. Naikkan `versionCode`/`versionName` (di `build.sh` default atau env
   `VERSION_CODE`/`VERSION_NAME`, dan konstanta versi di `MainActivity.java`),
   lalu build APK release yang ditandatangani keystore pribadi yang sama
   (lihat Build). **Keystore tidak pernah masuk repo/GitHub.**
2. Buat `update.json` untuk rilis itu, contoh:
   `{"versionCode":11,"versionName":"1.2.1","apkUrl":"https://github.com/elerare/kavimulti/releases/download/v1.2.1/KaviMulti-v1.2.1.apk","sha256":"<sha256 APK 64 hex>","notes":"..."}`
   (`sha256sum KaviMulti-v1.2.1.apk` untuk mengambil hash-nya.)
3. Di GitHub repo ini: **Releases → Draft a new release**, tag `v1.2.1`,
   lampirkan `KaviMulti-v1.2.1.apk` **dan** `update.json`, lalu Publish.
4. Di aplikasi: **Setelan → Update aplikasi**, isi URL repo saja, contoh
   `https://github.com/elerare/kavimulti`, ketuk **Simpan URL** / **Cek Update**
   (boleh juga aktifkan cek otomatis saat dibuka). Aplikasi menerjemahkannya
   menjadi `.../releases/latest/download/update.json`. URL `update.json`
   HTTPS langsung juga tetap diterima.
5. Bila ada versi lebih baru, aplikasi mengunduh APK dengan progress, lalu
   **memverifikasi SHA-256 terhadap manifest dan tanda tangan APK terhadap
   sertifikat aplikasi terinstal**. Hash/tanda tangan/package/versi tidak
   cocok, atau URL bukan HTTPS, update ditolak. Setelah terverifikasi,
   installer Android dibuka dan **Android tetap meminta konfirmasi
   pemasangan** — aplikasi sideload tidak bisa update diam-diam.

Catatan: `releases/latest` hanya menunjuk rilis non-prerelease terbaru, jadi
publikasikan rilis update sebagai rilis biasa (bukan pre-release/draft).

### Opsi: build di GitHub Actions
`.github/workflows/build-release.yml` tersedia tapi **manual saja**
(`workflow_dispatch`, tidak jalan saat push/tag). Ia build + sign + membuat
`update.json` + Release. Sebelum memakai, Jason sendiri harus mengisi repo
Secrets (Settings → Secrets and variables → Actions): `KEYSTORE_BASE64`,
`KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`. Jangan pernah menempel
keystore/password di repo, issue, atau chat. Cara utama yang direkomendasikan
tetap: tanda tangani APK di luar GitHub, lalu unggah APK + `update.json` ke
Release.

## ⚠️ Keystore — jangan commit
`keystore/`, `*.jks`, dan file password sudah di-`.gitignore` dan tidak boleh
pernah ter-commit/terunggah. Kehilangan keystore berarti update berikutnya
tidak bisa menimpa instalasi lama; membagikannya berarti orang lain bisa
membuat APK yang diterima sebagai update aplikasi ini.

## Perubahan v1.3.1
- Perbaikan pembacaan kuota yang tidak terbaca walau sudah Sync: pola
  persen mingguan sekarang menangkap "% of free weekly limit", "% of
  weekly limit", "batas mingguan", "% used"/"% terpakai" generik, dan
  field JSON sesi yang jalurnya menyebut weekly/quota/limit. Persen
  "Additional tokens" dibaca terpisah, tidak lagi tertukar dengan
  mingguan. Teks reset Inggris dan Indonesia sama-sama ditangkap.
- Sync memberi umpan balik jujur: scan ulang tertunda 4 detik sesudah
  fetch `/api/session` agar hasilnya kebaca, lalu toast menyebut kuota
  yang terbaca atau menyarankan membuka panel Usage bila belum ketemu.
- Tab Sesi dihapus (tab bawah: Akun/Tim/Monitor/Setelan). Dari Tim,
  tab Akun kembali ke chat yang sedang dibuka; dari chat, tab Akun
  ke daftar akun.
- Bagian Log web dihapus dari Setelan beserta kode pencatatnya.
- Dua akun pertama bernama/urutan tetap: Kavi (foto profil avatar asli
  Muse/Jolly bawaan, tampil bulat), lalu Gesho (inisial G sampai foto
  dipilih). Foto profil per akun bisa diganti dari galeri lewat menu
  tahan akun > Ganti foto profil; tersimpan kecil di data akun.

## Perubahan v1.3.0
- Layar Akun diganti model **Daftar Inbox** (pilihan Thoriq): header +
  tombol tambah, pencarian akun/sesi, chip filter Semua/Aktif/Ada
  persetujuan, baris akun padat (avatar inisial, nama, status, bar kuota
  tipis + persen + reset, pill persetujuan, badge pesan), daftar Sesi
  terakhir, tombol Tambah akun. Ketuk baris membuka akun; tahan untuk
  menu (ganti nama/warna, reset sesi, hapus akun). Deck kartu geser dan
  grid akun lama dihapus.
- **Mode malam**: pilihan Terang/Gelap/Ikut sistem di Setelan > Tampilan,
  tersimpan, berlaku ke seluruh UI aplikasi (termasuk dialog dan tab
  bawah berikon gambar sendiri). Isi WebView muse.ai/Ruang Tim tidak
  diubah. Ikut sistem bereaksi saat mode malam HP berubah.
- Token warna terpusat satu tempat (`Tema` di MainActivity, peran
  Material 3). Terang: latar `#F1F5FD`, permukaan `#FFFFFF`, wadah
  `#E4ECFC`, teks `#0F172A`, teks redup `#475569`, primer `#2563EB`,
  di-primer `#FFFFFF`, wadah primer `#DBEAFE`. Gelap: latar `#020617`,
  permukaan `#0E1223`, wadah `#1A1E2F`, teks `#F8FAFC`, teks redup
  `#94A3B8`, primer `#22C55E`, di-primer `#052E16`, wadah primer
  `#14532D`. Kontras teks utama kedua tema >= 4,5:1; target sentuh
  tombol/chip/tab >= 48dp.

## Perubahan v1.2.1
- Perbaikan tombol lampiran 📎 yang tidak bereaksi di tab Tim: WebView
  Ruang Tim kini punya `onShowFileChooser` (pemilih file Android) sama
  seperti WebView akun Muse dan popup-nya, lewat satu helper bersama.
  Satu file per pilihan; tipe mengikuti atribut `accept` halaman
  (gambar/video/file umum). Akses konten di tab Tim diaktifkan agar file
  pilihan (`content://`) bisa dibaca saat diunggah. Bila pemilih gagal
  dibuka, muncul toast dan tercatat di Log web.

## Perubahan v1.2.0
- Tab bawah baru **Tim** (Ruang Tim) di samping Akun/Sesi/Monitor/Setelan:
  WebView ke `https://ruang-tim.elerare.workers.dev` (grup web Jason +
  Kavi + Muse akun satunya) dengan profil cookie khusus `ruang-tim`,
  terpisah dari profil akun muse.ai, jadi login ruang tersimpan sendiri
  dan sesi akun tidak tercampur. JavaScript + DOM storage aktif, cookie
  pihak pertama diterima (pihak ketiga tidak), mixed content ditolak
  penuh, cleartext tetap mati.
- Hanya host Ruang Tim yang dimuat di tab; tautan keluar dibuka di
  browser eksternal. Toolbar kecil: **Muat ulang** + **Buka di browser**.
  Back mundur di WebView Tim dulu bila tab Tim aktif. Bebaskan RAM dan
  Muat ulang bersih ikut menangani WebView Tim (cookie/login tetap).
- Fix Space blob v1.1.7, unduhan lampiran, dan log diagnostik
  dipertahankan. Label A dan Menu tetap tidak ada.

## Perubahan v1.1.7
- Akar masalah Space kosong + toast "Unduhan gagal: Failed to fetch"
  ketemu: Space muse.ai dibuka lewat navigasi `blob:`/`data:`, dan
  `shouldOverrideUrlLoading` mencegatnya sebagai unduhan lampiran.
  Sekarang navigasi `blob:`/`data:` dibiarkan dimuat WebView seperti
  browser biasa (dicatat skemanya saja ke log diagnostik), jadi Space
  tampil. Unduhan lampiran blob/data yang sebenarnya tetap ditangani
  `DownloadListener` → `enqueueDownload`.
- Log web diagnostik dan tombol Muat ulang bersih dari v1.1.6
  dipertahankan. (Release v1.1.6 dilewati, langsung ke v1.1.7.)

## Perubahan v1.1.6
- Space masih "Failed to fetch" di v1.1.5, jadi versi ini merekam
  diagnostik: **Setelan → Log web (diagnostik)** menyimpan 50 kejadian
  terakhir (error jaringan `onReceivedError`, HTTP `onReceivedHttpError`,
  SSL `onReceivedSslError` — tetap ditolak, tidak di-bypass — dan pesan
  konsol `onConsoleMessage`) di memori + SharedPreferences. URL dicatat
  hanya scheme+host+path; query/token, cookie, dan isi halaman tidak
  dicatat. Ada tombol **Salin log** dan **Bersihkan log**.
- Tombol **Muat ulang bersih** di Setelan menghapus cache web semua
  WebView (`clearCache(true)`) tanpa menghapus cookie/login.
- Mixed content diganti ke `MIXED_CONTENT_COMPATIBILITY_MODE` (bukan
  ALWAYS_ALLOW): subresource pasif http tertentu diizinkan seperti
  browser modern, script/fetch http tetap diblokir, cleartext manifest
  tetap mati, `allowFileAccess` tetap false.

## Perubahan v1.1.5
- Bugfix: Space/tautan muse.ai yang dibuka lewat `window.open`/
  `target=_blank` sekarang benar-benar terbuka. WebView mengaktifkan
  multiple windows dan `onCreateWindow` membuat child WebView dengan profil
  akun yang sama (cookie/login akun itu juga), ditampilkan sebagai overlay
  penuh dengan tombol "✕ Tutup"; Back menutup child dulu, ganti akun/keluar
  workspace membersihkan child, maks 3 child. Sebelumnya ketukan Space
  tidak terjadi apa-apa.
- Bugfix "Failed to fetch" di Space: cookie pihak ketiga diizinkan per
  WebView (`setAcceptThirdPartyCookies`, jalur utama dan child popup,
  memakai CookieManager profil akun) agar iframe/API Space dari origin
  lain bisa memakai cookie sesi; penanda `; wv`/`Version/…` dibuang dari
  user-agent WebView (sisa UA tetap Chrome Android perangkat). Cleartext
  dan mixed content tetap ditolak.

## Perubahan v1.1.4
- Menu quick-bar workspace dihapus sepenuhnya atas permintaan Jason: tidak
  ada lagi tombol Chats/Search/Settings dan tombol lipat "Menu" di sesi chat
  (label inisial melayang juga tetap tidak ada sejak v1.1.3). Ganti akun
  lewat tombol nama akun di toolbar atas atau tab Akun/kartu.
- Updater menerima URL repo GitHub (`https://github.com/<user>/<repo>`,
  dengan/tanpa `.git`/slash akhir) selain URL `update.json` langsung.
- Repo disiapkan: `.gitignore` anti-keystore, workflow release manual
  opsional, `build.sh` bisa jalan lokal maupun di CI.

## Riwayat singkat
- v1.1.3: tombol inisial akun melayang (label "A") dihapus sepenuhnya.
- v1.1.2: tombol melayang dikecilkan/dinempel tepi, quick-bar terlipat default.
- v1.1.1: unduhan lampiran `blob:`/`data:` (maks 100 MB, ke Downloads),
  `http:` dinaikkan ke `https:`, skema berbahaya ditolak.
- v1.1.0: kuota lebih otomatis (best-effort), auto-detect nama akun, badge
  approvals, status VM/sesi, monitor Ops + grafik 7 hari, tab Sesi +
  Reset Sesi, deep-link notifikasi, updater terverifikasi.
- v1.0.0: multi-profil, kartu geser, grid, kuota, badge, monitor dasar.

## Keamanan
- Release build: `debuggable=false`, `allowBackup=false`,
  `usesCleartextTraffic=false`, mixed content diblokir.
- Izin hanya `INTERNET`, `POST_NOTIFICATIONS`, dan
  `REQUEST_INSTALL_PACKAGES` (khusus updater yang diatur sendiri;
  hash + tanda tangan diverifikasi sebelum installer dibuka).
- Tidak ada bridge JavaScript yang diekspos ke situs. Kuota/badge/approval
  dibaca best-effort di halaman muse.ai akun sendiri saja dan tidak
  dikirim ke server lain.
- Bila WebView perangkat tidak mendukung isolasi profil, aplikasi memberi
  peringatan dan hanya membuka akun pertama agar sesi tidak tercampur.

## Build
`./build.sh` — build manual tanpa Gradle (aapt2 + javac + d8 + zipalign +
apksigner). Lokal memakai JDK 17 + Android SDK 34 di
`~/workspace/android-toolchain` dan keystore di `keystore/`
(password di `keystore/password.txt`). Di CI, `JAVA_HOME`/`ANDROID_HOME`
dari runner dan `KEYSTORE_FILE`/`KEY_ALIAS`/`KEYSTORE_PASSWORD`/`KEY_PASSWORD`
dari Secrets. Versi bisa diatur lewat env `VERSION_CODE`/`VERSION_NAME`.

Repo ini hanya berisi file teks. Dependensi binary
`libs/webkit/classes.jar` (androidx.webkit 1.12.1) tidak ikut di-commit:
bila file itu belum ada, `build.sh` otomatis mengunduh AAR resminya dari
Google Maven
(`https://dl.google.com/dl/android/maven2/androidx/webkit/webkit/1.12.1/webkit-1.12.1.aar`)
lalu mengekstrak `classes.jar` ke `libs/webkit/`. Bila file sudah ada,
yang ada itu yang dipakai. Folder `libs/` sudah di-`.gitignore`.
