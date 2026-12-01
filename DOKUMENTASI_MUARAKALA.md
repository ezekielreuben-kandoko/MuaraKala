# Dokumentasi Proyek MuaraKala

> Dokumen ini menjelaskan struktur proyek, kegunaan setiap file, hubungannya dengan fitur yang dikerjakan **Reuben** (kamera, watermark, upload), alur kerja kamera, serta penjelasan baris-per-baris untuk file inti.
>
> Semua komentar di dalam kode sumber sudah dihapus. Dokumen ini menjadi satu-satunya penjelasan resmi.

---

## 1. Ringkasan Proyek

**MuaraKala** adalah aplikasi Android untuk mendokumentasikan foto sebuah acara. Tamu mengambil foto, foto diberi watermark permanen `MuaraKala | Taken By [nama tamu]`, lalu (rencananya) diunggah ke galeri bersama.

**Status saat ini: milestone 25%** — fokus pada modul kamera + watermark + dialog konfirmasi.

Yang sudah ada:

- Model domain: `Event`, `EventSession`, `Guest`, `Photo`, `Admin`.
- Tema: warna, tipografi, `MaterialTheme`.
- Widget UI yang bisa dipakai ulang: tombol, back button, text field, kartu, watermark, modal, dekorasi kamera.
- Layar kamera: `TakePhotoScreen`.
- Helper kamera (CameraX) dan pemroses gambar (decode EXIF, watermark, fallback).
- ViewModel untuk menyimpan foto yang menunggu konfirmasi.

Yang **belum** ada (penting dipahami):

- `MainActivity` masih menampilkan `"Hello Android"`; `TakePhotoScreen` belum dipasang di sana.
- Belum ada layer data/network (interface Retrofit, repository, DTO).
- Belum ada upload multipart ke backend.
- Belum ada penyimpanan otomatis ke `MediaStore`.
- Belum ada layar lain (scan QR, verifikasi tamu, galeri, admin).

Teknologi yang dipakai: **Kotlin**, **Jetpack Compose + Material3**, **MVVM** (ViewModel + StateFlow), **CameraX**, **EXIFInterface**. Dependency ML Kit, Retrofit, OkHttp, Coil, dan ZXing sudah ada di Gradle, tetapi belum dipakai di kode saat ini.

---

## 2. Hierarki Folder

```text
MuaraKala/
├─ build.gradle.kts                 # Konfigurasi Gradle tingkat root
├─ settings.gradle.kts              # Daftar module (":app") + repository
├─ gradle.properties                # Properti Gradle (JVM args, config cache, flag R8)
├─ gradlew / gradlew.bat            # Gradle wrapper
├─ gradle/
│  ├─ libs.versions.toml            # Katalog versi & dependency
│  └─ wrapper/
│     ├─ gradle-wrapper.jar
│     └─ gradle-wrapper.properties
├─ app/
│  ├─ build.gradle.kts              # Konfigurasi module app + daftar dependency
│  └─ src/
│     ├─ main/
│     │  ├─ AndroidManifest.xml     # Permission + deklarasi MainActivity
│     │  ├─ java/com/example/muarakala/
│     │  │  ├─ MainActivity.kt
│     │  │  ├─ model/
│     │  │  │  ├─ Admin.kt
│     │  │  │  ├─ Event.kt
│     │  │  │  ├─ EventSession.kt
│     │  │  │  ├─ Guest.kt
│     │  │  │  └─ Photo.kt
│     │  │  ├─ ui/
│     │  │  │  ├─ screen/
│     │  │  │  │  └─ TakePhotoScreen.kt
│     │  │  │  ├─ theme/
│     │  │  │  │  ├─ Color.kt
│     │  │  │  │  ├─ Theme.kt
│     │  │  │  │  └─ Type.kt
│     │  │  │  └─ widgets/
│     │  │  │     ├─ Common.kt
│     │  │  │     ├─ EventItems.kt
│     │  │  │     ├─ MuaraKalaDecorations.kt
│     │  │  │     └─ PhotoItems.kt
│     │  │  ├─ util/
│     │  │  │  ├─ CameraHelper.kt
│     │  │  │  └─ ImageProcessor.kt
│     │  │  └─ viewmodel/
│     │  │     └─ GalleryViewModel.kt
│     │  ├─ keepRules/
│     │  │  └─ rules.keep           # Aturan R8 (saat ini kosong)
│     │  └─ res/
│     │     ├─ drawable/            # Ikon launcher
│     │     ├─ mipmap-*/            # Ikon launcher berbagai densitas
│     │     ├─ values/              # colors.xml, strings.xml, themes.xml
│     │     └─ xml/                 # backup_rules.xml, data_extraction_rules.xml
│     ├─ test/java/com/example/muarakala/
│     │  └─ ExampleUnitTest.kt
│     └─ androidTest/java/com/example/muarakala/
│        └─ ExampleInstrumentedTest.kt
```

---

## 3. Kegunaan Tiap File

| File | Kegunaan | Terkait Reuben? |
|------|----------|-----------------|
| `MainActivity.kt` | Titik masuk aplikasi. Mengaktifkan edge-to-edge, memasang `MuaraKalaTheme`, menampilkan placeholder `"Hello Android"`. | Tidak langsung (belum menyambung ke layar kamera) |
| `model/Admin.kt` | Model data admin. | Tidak |
| `model/Event.kt` | Model data acara + `statusBadge` (ACTIVE/ARCHIVED). | Tidak |
| `model/EventSession.kt` | Model sesi waktu acara + label chip. | Tidak |
| `model/Guest.kt` | Model data tamu. | Tidak |
| `model/Photo.kt` | Model data foto + `watermarkText`. | Ya (model foto) |
| `ui/screen/TakePhotoScreen.kt` | Layar kamera penuh: preview, grid, kontrol flash/shutter/flip, modal konfirmasi. | **Ya (utama)** |
| `ui/theme/Color.kt` | Palet warna monokrom. | Pendukung |
| `ui/theme/Theme.kt` | `MaterialTheme` + warna status/navigation bar. | Pendukung |
| `ui/theme/Type.kt` | Definisi tipografi (serif/sans/mono). | Pendukung |
| `ui/widgets/Common.kt` | Back button, top bar, badge, tombol pill, text field, alert banner. | Pendukung |
| `ui/widgets/EventItems.kt` | Kartu fitur acara + chip filter sesi. | Pendukung |
| `ui/widgets/MuaraKalaDecorations.kt` | Logo vektor, background ambient, aksen kartu, divider, overlay viewfinder. | Pendukung (viewfinder dipakai kamera) |
| `ui/widgets/PhotoItems.kt` | Overlay watermark + modal konfirmasi upload. | **Ya** |
| `util/CameraHelper.kt` | Bungkus CameraX: bind preview + capture foto. | **Ya (utama)** |
| `util/ImageProcessor.kt` | Decode bitmap + EXIF, bakar watermark, buat frame fallback. | **Ya (utama)** |
| `viewmodel/GalleryViewModel.kt` | Menyimpan foto mentah + pratinjau ber-watermark untuk konfirmasi. | **Ya** |
| `app/build.gradle.kts` | Dependency module (CameraX, ML Kit, Retrofit, OkHttp, Coil, ZXing, EXIF). | Ya (dependency kamera) |
| `gradle/libs.versions.toml` | Versi & alias library. | Ya (dependency kamera) |
| `AndroidManifest.xml` | Permission CAMERA/INTERNET/storage + deklarasi activity. | Ya (permission kamera) |
| `test/ExampleUnitTest.kt` | Contoh unit test (`2 + 2 == 4`). | Tidak |
| `androidTest/ExampleInstrumentedTest.kt` | Contoh instrumented test (cek package). | Tidak |

---

## 4. Korelasi dengan Fitur Reuben

Tanggung jawab Reuben (dari pembagian tugas):

**Frontend**
1. Modul kamera di dalam aplikasi.
2. Menggambar watermark `"Taken by [username]"` ke Bitmap.
3. Menampilkan `AlertDialog` konfirmasi sebelum unggah.
4. Menyimpan salinan foto otomatis ke memori lokal HP via `MediaStore`.

**Backend**
5. Endpoint upload foto (`POST Multipart`) menerima file + `taken_by` + `event_code`.
6. Menyimpan berkas ke storage, mencatat record di database.
7. Integrasi Retrofit + Coroutine.

### Status per sub-fitur

| Sub-fitur Reuben | File / Lokasi | Status |
|------------------|---------------|--------|
| Modul kamera: preview + capture | `TakePhotoScreen.kt`, `CameraHelper.kt` | **Selesai** |
| Watermark `"MuaraKala \| Taken By [nama]"` ke Bitmap | `ImageProcessor.burnPermanentWatermark()` | **Selesai** |
| Pratinjau ber-watermark untuk konfirmasi | `GalleryViewModel.kt`, `PhotoItems.kt` | **Selesai** |
| Dialog konfirmasi sebelum unggah | `PhotoItems.PhotoUploadConfirmationModal()` | **Selesai** (tombol "Done" saat ini hanya menutup/membuang) |
| Simpan salinan ke `MediaStore` | belum ada | **Belum** |
| Upload multipart + atribut | belum ada | **Belum** |
| Endpoint backend + storage + database | tidak ada di repo | **Belum** |
| Integrasi Retrofit + Coroutine | dependency ada, kode belum | **Belum** |

> Catatan: pada kode saat ini, tombol **"Done"** dan **"Discard Photo"** sama-sama memanggil `discardStagedPhoto()`. Artinya belum ada upload maupun penyimpanan permanen. Fitur upload/MediaStore adalah tahap berikutnya.

---

## 5. Alur Flow Kamera

```text
MainActivity (placeholder "Hello Android")
        │  (belum tersambung)
        ▼
TakePhotoScreen
   │
   ├─ Cek & minta izin CAMERA
   │
   ├─ LaunchedEffect → CameraHelper.bindPhotoCaptureCamera()
   │        └─ CameraX: Preview + ImageCapture di-bind ke lifecycle
   │
   ├─ AndroidView(PreviewView) menampilkan preview kamera
   │
   ├─ Tombol shutter ditekan
   │        └─ CameraHelper.capturePhotoBitmap()
   │               ├─ takePicture() → file sementara di cacheDir
   │               ├─ ImageProcessor.decodeBitmapWithExif()
   │               └─ onPhotoCaptured(rawBitmap)
   │
   ├─ GalleryViewModel.stageCapturedPhotoForConfirmation(rawBitmap, guestName)
   │        └─ ImageProcessor.burnPermanentWatermark() → pratinjau
   │
   ├─ State berubah: pendingWatermarkedPreview != null
   │        └─ PhotoUploadConfirmationModal muncul
   │               ├─ "Done"            → discardStagedPhoto()
   │               └─ "Discard Photo"   → discardStagedPhoto()
   │
   └─ (Belum) simpan ke MediaStore + upload multipart ke backend
```

---

## 6. Penjelasan Line-by-Line (File Inti Reuben)

### 6.1 `MainActivity.kt`

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 1 | `package com.example.muarakala` | Menentukan paket file. |
| 3–14 | `import ...` | Import Android, Compose, dan tema. |
| 16 | `class MainActivity : ComponentActivity()` | Activity utama aplikasi. |
| 17 | `override fun onCreate(...)` | Dipanggil saat activity dibuat. |
| 18–19 | `super.onCreate(...)`, `enableEdgeToEdge()` | Inisialisasi activity + tampilan edge-to-edge. |
| 20–30 | `setContent { MuaraKalaTheme { Scaffold { Greeting(...) } } }` | Memasang tema dan menampilkan placeholder. |
| 33–39 | `fun Greeting(...)` | Composable placeholder yang menampilkan `"Hello Android!"`. |
| 41–47 | `@Preview fun GreetingPreview()` | Pratinjau Composable di Android Studio. |

> `MainActivity` belum memanggil `TakePhotoScreen`. Untuk demo kamera, layar itu perlu dipasang di sini.

---

### 6.2 `viewmodel/GalleryViewModel.kt` (39 baris)

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 1 | `package com.example.muarakala.viewmodel` | Paket ViewModel. |
| 3–9 | `import ...` | Bitmap, ViewModel, ImageProcessor, StateFlow. |
| 11–14 | `data class GalleryUiState(...)` | State layar: `pendingRawBitmap` (foto asli) dan `pendingWatermarkedPreview` (foto ber-watermark). |
| 12 | `val pendingRawBitmap: Bitmap? = null` | Foto mentah hasil capture; `null` jika belum ada. |
| 13 | `val pendingWatermarkedPreview: Bitmap? = null` | Pratinjau ber-watermark untuk dialog. |
| 16 | `class GalleryViewModel : ViewModel()` | ViewModel yang menyimpan state. |
| 18 | `private val _uiState = MutableStateFlow(GalleryUiState())` | Sumber state internal yang bisa diubah. |
| 19 | `val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()` | State publik read-only untuk UI. |
| 21 | `fun stageCapturedPhotoForConfirmation(rawBitmap, guestName)` | Menyimpan foto hasil capture. |
| 22 | `val watermarkedPreview = ImageProcessor.burnPermanentWatermark(...)` | Membuat versi ber-watermark. |
| 23–28 | `_uiState.update { it.copy(...) }` | Memperbarui state dengan foto asli + pratinjau. |
| 31 | `fun discardStagedPhoto()` | Menghapus foto yang sedang menunggu konfirmasi. |
| 32–37 | `_uiState.update { it.copy(null, null) }` | Mengosongkan kedua bitmap. |
| 39 | `}` | Penutup class. |

---

### 6.3 `util/CameraHelper.kt` (99 baris)

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 1 | `package com.example.muarakala.util` | Paket util. |
| 3–13 | `import ...` | Context, Bitmap, CameraX, Lifecycle, File. |
| 15 | `object CameraHelper` | Singleton helper kamera. |
| 17 | `CAMERA_UNAVAILABLE_MESSAGE` | Pesan error jika kamera gagal. |
| 19 | `RAW_CAPTURE_FILE_PREFIX = "capture_raw_"` | Prefix nama file capture sementara. |
| 21–29 | `fun bindPhotoCaptureCamera(...)` | Fungsi untuk memasang preview + capture ke kamera. Parameter: context, lifecycle, previewView, lens, flash, callback, onError. |
| 30 | `ProcessCameraProvider.getInstance(context)` | Mengambil provider CameraX secara async. |
| 31 | `ContextCompat.getMainExecutor(context)` | Executor untuk callback di main thread. |
| 33 | `cameraProviderFuture.addListener(...)` | Menjalankan blok setelah provider siap. |
| 34 | `try {` | Mulai blok yang bisa gagal. |
| 35 | `cameraProviderFuture.get()` | Mengambil provider. |
| 37–39 | `Preview.Builder()...surfaceProvider = previewView.surfaceProvider` | Membuat use case preview dan menempelkannya ke `PreviewView`. |
| 41–44 | `ImageCapture.Builder()...setCaptureMode(...).setFlashMode(flashMode)` | Membuat use case capture dengan mode latency minimum + flash sesuai state. |
| 46–48 | `CameraSelector.Builder().requireLensFacing(lensFacing)` | Memilih kamera depan/belakang. |
| 50 | `cameraProvider.unbindAll()` | Melepas binding kamera sebelumnya. |
| 51–56 | `cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)` | Mengikat kamera ke lifecycle activity. |
| 57 | `onImageCaptureReady(imageCapture)` | Mengirim objek capture ke pemanggil (untuk tombol shutter). |
| 58–60 | `catch (e) { onError(...) }` | Jika gagal, kirim pesan error. |
| 61 | `}, mainExecutor)` | Menutup listener + menjalankannya di main thread. |
| 62 | `}` | Penutup `bindPhotoCaptureCamera`. |
| 64–70 | `fun capturePhotoBitmap(...)` | Fungsi mengambil satu foto. Parameter: context, imageCapture, guestName, callback, onError. |
| 71 | `mainExecutor` | Executor main thread. |
| 73–76 | `if (imageCapture == null) { fallback; return }` | Jika kamera belum siap, langsung pakai frame fallback. |
| 78–82 | `File(cacheDir, "capture_raw_<waktu>.jpg")` + `OutputFileOptions` | Membuat file sementara tujuan capture. |
| 84–97 | `imageCapture.takePicture(...)` | Mengambil foto secara async. |
| 88–91 | `onImageSaved { decode; onPhotoCaptured(bitmap ?: fallback) }` | Saat berhasil: decode bitmap (EXIF) lalu kirim; jika gagal decode, kirim fallback. |
| 93–95 | `onError { onPhotoCaptured(fallback) }` | Saat gagal capture: kirim frame fallback. |
| 99 | `}` | Penutup object. |

---

### 6.4 `util/ImageProcessor.kt` (182 baris)

**Konstanta (baris 18–28)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 18 | `DEFAULT_MAX_DIMENSION = 2048` | Batas sisi terpanjang saat decode. |
| 20 | `MIN_WATERMARK_DIMENSION = 100` | Ukuran minimum agar watermark muat. |
| 22 | `FALLBACK_GUEST_NAME = "Guest"` | Nama pengganti jika nama kosong. |
| 24 | `WATERMARK_PREFIX = "MuaraKala \| Taken By "` | Awal teks watermark. |
| 26 | `TELEMETRY_TEXT = "35MM • ARCHIVE"` | Label kecil di kanan watermark. |
| 28 | `FALLBACK_FRAME_TITLE = "MuaraKala Archive Frame"` | Judul frame fallback. |

**`decodeBitmapWithExif` (baris 30–49)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 30 | `fun decodeBitmapWithExif(file, maxDimension)` | Mengubah file foto menjadi Bitmap berorientasi benar. |
| 31 | `if (!file.exists()) return null` | File tidak ada → `null`. |
| 33–34 | `BitmapFactory.Options { inJustDecodeBounds = true }` + decode | Pass pertama: hanya baca dimensi. |
| 36–40 | `calculateSampleSize(...)` | Hitung faktor downscale. |
| 42–45 | `Options { inSampleSize; ARGB_8888 }` | Pass kedua: decode piksel dengan downscale. |
| 46 | `decodeFile(...) ?: return null` | Decode bitmap; gagal → `null`. |
| 48 | `rotateAccordingToExif(file, decoded)` | Putar sesuai EXIF. |

**`calculateSampleSize` (baris 51–57)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 51 | `fun calculateSampleSize(...)` | Menghitung `inSampleSize` (pangkat dua). |
| 52 | `var sampleSize = 1` | Mulai tanpa downscale. |
| 53–55 | `while (lebar/sample > max \|\| tinggi/sample > max) sample *= 2` | Menggandakan sampai muat. |
| 56 | `return sampleSize` | Hasil. |

**`rotateAccordingToExif` (baris 59–80)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 59 | `fun rotateAccordingToExif(file, bitmap)` | Memutar bitmap sesuai tag EXIF. |
| 60 | `return try {` | Mulai blok aman. |
| 61–64 | `ExifInterface(...).getAttributeInt(TAG_ORIENTATION, NORMAL)` | Baca orientasi. |
| 65–70 | `when (orientation) { 90/180/270 → derajat; else → 0 }` | Petakan orientasi ke sudut. |
| 71–72 | `if (0f) bitmap` | Tidak perlu rotasi. |
| 73–75 | `Matrix().postRotate(...)` + `Bitmap.createBitmap(...)` | Buat bitmap hasil rotasi. |
| 77–78 | `catch { bitmap }` | Gagal baca EXIF → kembalikan asli. |

**`burnPermanentWatermark` (baris 82–152)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 82 | `fun burnPermanentWatermark(sourceBitmap, guestName)` | Membakar watermark permanen ke salinan bitmap. |
| 83–84 | `width/height = ...coerceAtLeast(100)` | Ukuran minimal. |
| 86–88 | `createBitmap` + `Canvas` + `drawBitmap` | Kanvas baru berisi foto asli. |
| 90–91 | `gradientHeight = height*0.14 (min 72)`, `gradientTop` | Ukuran bar gradient bawah. |
| 92–106 | `LinearGradient` gelap 3 stop | Paint gradient untuk keterbacaan teks. |
| 107 | `drawRect(0, gradientTop, width, height)` | Menggambar bar gradient. |
| 109 | `horizontalPadding = width*0.045` | Jarak kiri/kanan teks. |
| 110 | `barBaselineY = height - max(height*0.036, 24)` | Garis dasar teks. |
| 111 | `textSizePx = (width*0.031).coerceIn(22, 64)` | Ukuran font proporsional. |
| 112 | `watermarkText = PREFIX + (nama atau "Guest")` | Teks watermark final. |
| 114–117 | `linePaint` (putih transparan, stroke tipis) | Paint garis pemisah. |
| 119–125 | `textPaint` (putih, serif, shadow, letter spacing) | Paint teks utama. |
| 126–127 | `getTextBounds(...)` | Mengukur teks. |
| 129 | `ruleY = baseline - tinggiTeks - textSize*0.45` | Posisi garis pemisah. |
| 130 | `drawLine(...)` | Menggambar garis. |
| 131 | `drawText(watermarkText, ...)` | Menggambar watermark. |
| 133–138 | `telemetryPaint` (monospace abu-abu) | Paint label telemetry. |
| 139 | `measureText(TELEMETRY_TEXT)` | Lebar label. |
| 140–141 | `telemetryFits = ...` | Cek apakah label muat. |
| 142–149 | `if (fits) drawText(...)` | Gambar label di kanan bila muat. |
| 151 | `return result` | Bitmap hasil. |

**`createFallbackEditorialBitmap` (baris 154–181)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 154–158 | `fun createFallbackEditorialBitmap(guestName, width=1080, height=1350)` | Membuat frame placeholder. |
| 159–160 | `createBitmap` + `Canvas` | Kanvas kosong. |
| 162 | `drawColor(rgb(22,22,24))` | Latar gelap. |
| 164–168 | `ringPaint` (stroke putih transparan) | Paint lingkaran. |
| 169–170 | `drawCircle(...0.28w)`, `drawCircle(...0.18w)` | Dua lingkaran konsentris. |
| 172–177 | `titlePaint` (putih, serif italic, center) | Paint judul. |
| 178 | `drawText(FALLBACK_FRAME_TITLE, ...)` | Judul di tengah. |
| 180 | `return burnPermanentWatermark(bitmap, guestName)` | Tetap diberi watermark. |

---

### 6.5 `ui/screen/TakePhotoScreen.kt` (302 baris)

**Deklarasi & state awal (baris 67–79)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 67 | `DEFAULT_GUEST_NAME = "Elena Vance"` | Nama demo bila nama kosong. |
| 69–74 | `fun TakePhotoScreen(guestName, galleryViewModel, onBack)` | Composable layar kamera. |
| 75 | `LocalContext.current` | Context Android. |
| 76 | `LocalLifecycleOwner.current` | Lifecycle untuk CameraX. |
| 77 | `galleryViewModel.uiState.collectAsStateWithLifecycle()` | Mengamati state foto pending. |
| 79 | `canonicalGuest = guestName.ifBlank { DEFAULT_GUEST_NAME }` | Nama final yang dipakai. |

**Izin kamera (baris 81–98)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 81–88 | `hasCameraPermission by remember { checkSelfPermission(...) }` | Cek izin awal. |
| 89–93 | `rememberLauncherForActivityResult(RequestPermission) { granted -> ... }` | Launcher permintaan izin. |
| 94–98 | `LaunchedEffect { if (!permission) launch(CAMERA) }` | Minta izin otomatis sekali. |

**State kamera & binding (baris 100–119)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 100 | `lensFacing = LENS_FACING_BACK` | Kamera belakang default. |
| 101 | `flashMode = FLASH_MODE_OFF` | Flash mati default. |
| 102 | `imageCaptureRef` | Menyimpan objek `ImageCapture`. |
| 103 | `previewViewRef` | Menyimpan `PreviewView`. |
| 105–119 | `LaunchedEffect(permission, lens, flash, previewView) { bindPhotoCaptureCamera(...) }` | Bind ulang kamera setiap lens/flash berubah. |
| 108–117 | `CameraHelper.bindPhotoCaptureCamera(...)` | Pasang preview + capture; simpan `ImageCapture`. |

**Lapisan UI (baris 121–289)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 121–125 | `Box(fillMaxSize, background(ObsidianBlack))` | Kontainer utama layar. |
| 126–137 | `if (permission) AndroidView { PreviewView(...) }` | Preview kamera langsung. |
| 129–132 | `implementationMode = COMPATIBLE`, `scaleType = FILL_CENTER`, `previewViewRef = this` | Konfigurasi `PreviewView`. |
| 139–162 | `Box(padding 20/96) { Canvas(grid) + ViewfinderOverlayDecorations }` | Grid rule-of-thirds + dekorasi viewfinder. |
| 144–155 | `Canvas { drawLine(...) }` | Menggambar 4 garis grid. |
| 157–161 | `ViewfinderOverlayDecorations(showRiverAndRings = false)` | Sudut bracket + crosshair. |
| 164–173 | `Column(statusBarsPadding).align(TopCenter) { MuaraKalaTopBar(onBack) }` | Top bar dengan tombol Back. |
| 175–269 | `Column(navigationBarsPadding).align(BottomCenter)...` | Panel kontrol bawah. |
| 184–190 | `Text("WATERMARK STAMP: MuaraKala \| Taken By ...")` | Label watermark di layar. |
| 192 | `Spacer(18.dp)` | Jarak. |
| 194–198 | `Row(SpaceBetween)` | Baris tiga kontrol. |
| 199–223 | `IconButton { flashMode = when(...) }` | Tombol flash: OFF→ON→AUTO→OFF. |
| 213–217 | `flashIcon = when(flashMode) { ON/AUTO/else }` | Ikon sesuai mode. |
| 225–246 | `Box(shutter)` dengan `clickable { capturePhotoBitmap(...) }` | Tombol shutter; capture lalu stage foto. |
| 234–244 | `CameraHelper.capturePhotoBitmap(...)` + `galleryViewModel.stageCapturedPhotoForConfirmation(...)` | Ambil foto → kirim ke ViewModel. |
| 248–267 | `IconButton { lensFacing = ... }` | Tombol ganti kamera depan/belakang. |
| 271–288 | `if (pendingWatermarkedPreview != null) PhotoUploadConfirmationModal(...)` | Dialog konfirmasi. |
| 274–280 | Parameter modal: preview, nama, `isUploading=false`, prompt, label tombol | Konfigurasi dialog. |
| 281–286 | `onConfirmUpload` / `onDiscard` → `discardStagedPhoto()` | Kedua aksi membersihkan state. |
| 289 | `}` | Penutup root Box. |
| 290 | `}` | Penutup `TakePhotoScreen`. |

**Preview (baris 292–302)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 292 | `@Preview(showBackground = true, backgroundColor = ...)` | Anotasi preview. |
| 294–302 | `private fun TakePhotoScreenPreview()` | Menampilkan layar dengan `GalleryViewModel()` dan `onBack = {}`. |

---

### 6.6 `ui/widgets/PhotoItems.kt` (169 baris)

**`PermanentBottomWatermarkOverlay` (baris 41–83)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 41–46 | `fun PermanentBottomWatermarkOverlay(guestName, modifier, compact)` | Overlay gradient + teks watermark. |
| 47–62 | `Box(fillMaxWidth).background(verticalGradient).padding(...)` | Latar gradient gelap; padding beda saat compact. |
| 64–70 | `Column { Box(garis putih 0.8.dp) }` | Garis tipis pemisah. |
| 71 | `Spacer(4/6.dp)` | Jarak. |
| 72–80 | `Text("MuaraKala \| Taken By [nama]")` | Teks watermark, 1 baris, ellipsis. |

**`PhotoUploadConfirmationModal` (baris 85–169)**

| Baris | Kode | Kegunaan |
|-------|------|----------|
| 85–95 | `fun PhotoUploadConfirmationModal(...)` | Dialog konfirmasi; parameter teks punya default. |
| 96–99 | `Dialog(onDismissRequest = { if (!isUploading) onDiscard() }, ...)` | Dialog tidak bisa ditutup saat upload. |
| 100–106 | `Box(fillMaxSize, background(ScrimOverlay), padding 24)` | Latar gelap full-screen. |
| 107–115 | `Column(...rounded 14, border, padding 20)` | Kartu dialog. |
| 116–136 | `Box(aspectRatio 0.82) { Image(preview) + watermark overlay }` | Pratinjau foto ber-watermark. |
| 124–129 | `Image(watermarkedPreviewBitmap.asImageBitmap(), Crop)` | Menampilkan bitmap pratinjau. |
| 131–135 | `PermanentBottomWatermarkOverlay(...)` | Overlay teks watermark. |
| 138–147 | `Text(promptMessage)` | Pesan konfirmasi. |
| 151–155 | `SolidWhitePillButton(confirmButtonText, onConfirmUpload)` | Tombol utama ("Done"). |
| 159–165 | `OutlineMonochromePillButton(discardButtonText, onDiscard)` | Tombol buang ("Discard Photo"). |

---

### 6.7 File Pendukung (ringkas per fungsi)

| File | Fungsi utama |
|------|--------------|
| `ui/widgets/Common.kt` | `UniformBorderlessBackButton` (back tanpa border), `MuaraKalaTopBar` (header), `TelemetryMicroBadge` (label mono), `SolidWhitePillButton` (tombol putih), `OutlineMonochromePillButton` (tombol outline), `MuaraKalaTextField` (input), `MonochromeAlertBanner` (pesan error/sukses). |
| `ui/widgets/EventItems.kt` | `MonochromeHubFeatureCard` (kartu aksi acara), `SessionFilterChip` (chip filter sesi). |
| `ui/widgets/MuaraKalaDecorations.kt` | `MuaraKalaVectorEmblem` (logo), `MuaraKalaBrandLockup` (logo + wordmark), `MuaraKalaAmbientBackground` (garis latar), `drawCardWaterAndLensCornerAccents` (aksen kartu), `FilmstripDivider`, `ViewfinderOverlayDecorations` (bracket viewfinder + crosshair, dipakai `TakePhotoScreen`). |
| `ui/theme/Color.kt` | Palet warna monokrom (`ObsidianBlack`, `CharcoalGray`, `PureWhite`, `MutedSilver`, dll.). |
| `ui/theme/Theme.kt` | `MuaraKalaTheme` + `darkColorScheme` + pengaturan status/navigation bar. |
| `ui/theme/Type.kt` | `PlayfairDisplayFontFamily`, `InterFontFamily`, `JetBrainsMonoFontFamily`, dan `MuaraKalaTypography`. |
| `model/*.kt` | Struktur data domain: `Admin`, `Event`, `EventSession`, `Guest`, `Photo`. |
| `AndroidManifest.xml` | Permission `INTERNET`, `CAMERA`, `WRITE/READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`; deklarasi `MainActivity` sebagai launcher. |
| `app/build.gradle.kts` | Daftar dependency: Compose, CameraX, ML Kit, Retrofit/OkHttp, Coil, ZXing, EXIF. |
| `gradle/libs.versions.toml` | Versi library + alias yang dipakai `build.gradle.kts`. |

---

## 7. Kesiapan Fitur Reuben & Langkah Berikutnya

**Sudah siap (bisa didemokan):**

- Preview kamera live + tombol shutter.
- Ambil foto → decode + rotasi EXIF.
- Watermark permanen `MuaraKala | Taken By [nama]` pada bitmap.
- Pratinjau ber-watermark + dialog konfirmasi.
- Fallback frame jika kamera gagal.
- Ganti kamera depan/belakang + mode flash.

**Belum selesai (untuk melengkapi fitur Reuben):**

1. **Sambungkan `TakePhotoScreen` ke `MainActivity`** (atau navigation) agar layar benar-benar terbuka.
2. **Simpan salinan ke `MediaStore`** setelah konfirmasi (gunakan `ContentResolver` + `MediaStore.Images`).
3. **Buat layer data**:
   - `MuaraKalaApi` (interface Retrofit) dengan endpoint `POST` multipart.
   - `Repository` untuk menyusun `MultipartBody` (file + `taken_by` + `event_code`).
   - DTO request/response.
4. **Upload multipart + Coroutine** dari `GalleryViewModel` (state `isUploading`, sukses/gagal).
5. **Backend terpisah**: endpoint upload, penyimpanan file, dan pencatatan database.

Dengan urutan di atas, fitur Reuben (kamera → watermark → konfirmasi → simpan → upload) akan lengkap.
