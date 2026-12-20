# Cashly - Personal Finance Manager

**Cashly** adalah aplikasi Android modern untuk membantu pengelolaan keuangan pribadi. Dibangun dengan fokus pada kemudahan penggunaan dan desain yang bersih menggunakan **Jetpack Compose**.

## 🚀 Fitur Utama
- **Dashboard Ringkasan:** Pantau total saldo, pemasukan, dan pengeluaran dalam satu layar.
- **Manajemen Aset:** Kelola berbagai akun bank, e-wallet, dan uang tunai secara terpisah.
- **Riwayat Transaksi:** Catat dan tinjau riwayat pengeluaran dengan kategori yang cerdas.
- **Lokalisasi:** Format mata uang Rupiah (IDR) yang akurat.

## 🛠 Tech Stack
- **Bahasa:** Kotlin
- **UI Framework:** Jetpack Compose (Modern Declarative UI)
- **Arsitektur:** MVVM (Model-View-ViewModel)
- **Penyimpanan Data:** Room Database (Lokal)
- **Dependency Injection:** Hilt (Direkomendasikan) / Manual injection

## 📖 Struktur Proyek
- `com.example.ui.screens`: Berisi UI per-layar (Home, Assets, History).
- `com.example.data.model`: Definisi entitas data (Account, Transaction).
- `com.example.ui.theme`: Pengaturan tema, warna, dan tipografi aplikasi.

## ⚙️ Cara Menjalankan Proyek
1. Buka folder proyek ini di **Android Studio (Ladybug atau lebih baru)**.
2. Tunggu proses **Gradle Sync** selesai.
3. Jalankan aplikasi pada Emulator atau Perangkat Fisik.

---
*Dokumentasi ini dikelola oleh Senior Developer untuk memudahkan onboarding developer baru.*
