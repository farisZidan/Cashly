# Refactor Project Cashly - MVVM & Clean Code

Refactor ini dilakukan untuk memisahkan logika presentasi, utilitas, dan UI sesuai dengan prinsip MVVM yang lebih ketat.

## 1. Struktur Folder

### Struktur Lama (Flat)
```text
com.example/
├── MainActivity.kt
├── data/
│   ├── db/
│   ├── model/
│   └── repository/
└── ui/
    ├── screens/ (Semua screen + komponen privat di sini)
    ├── theme/
    └── FinanceViewModel.kt
```

### Struktur Baru (Modular)
```text
com.example/
├── core/
│   └── utils/           # Centralized Utility (Currency, Date)
├── data/
│   ├── db/
│   ├── model/
│   └── repository/
├── ui/
│   ├── components/      # Reusable UI Components
│   ├── mapper/          # UI Metadata Mapping
│   ├── screens/         # Clean UI Screens (Stateless/Pure UI)
│   ├── state/           # UiState Models
│   ├── theme/
│   └── FinanceViewModel.kt
```

---

## 2. Rincian Perubahan

### File Baru yang Dibuat
- **Utility:** [CurrencyUtils.kt](file:///G:/My%20Drive/cashly/app/src/main/java/com/example/core/utils/CurrencyUtils.kt), [DateUtils.kt](file:///G:/My%20Drive/cashly/app/src/main/java/com/example/core/utils/DateUtils.kt)
- **Mapper:** [CategoryMapper.kt](file:///G:/My%20Drive/cashly/app/src/main/java/com/example/ui/mapper/CategoryMapper.kt), [AccountMapper.kt](file:///G:/My%20Drive/cashly/app/src/main/java/com/example/ui/mapper/AccountMapper.kt)
- **UiState:** `HomeUiState.kt`, `AssetsUiState.kt`, `HistoryUiState.kt`, `StatsUiState.kt`
- **Components:** `TransactionItemRow.kt`, `HistoryItemRow.kt`, `EmptyStateCard.kt`, `AccountCard.kt`, `MiniBarChart.kt`, `CategoryBreakdownRow.kt`, `LegendItem.kt`

### Logika yang Dipindahkan ke ViewModel (via UiState)
- **HomeScreen:** Kalkulasi `totalBalance`, `incomeSum`, `expenseSum`, dan `recentTransactions` (take 4).
- **AssetsScreen:** Kalkulasi `totalAssets`, `groupedAccounts`, dan `accountCount`.
- **HistoryScreen:** Logika grouping transaksi berdasarkan tanggal ("TODAY", "YESTERDAY", dll) dan kalkulasi saldo harian (`dailySums`).
- **StatsScreen:** Format label bulan terpilih, penentuan warna tren, dan persiapan data breakdown.

### Utility & Mapper yang Dipisahkan
- Semua pemformatan mata uang IDR kini menggunakan `CurrencyUtils`.
- Semua pemformatan tanggal dan waktu manusiawi kini menggunakan `DateUtils`.
- Logika penentuan ikon/warna berdasarkan kategori transaksi dipindah ke `CategoryMapper`.
- Logika penentuan ikon/warna berdasarkan tipe akun dipindah ke `AccountMapper`.

---

## 3. Hasil Refactor (Ukuran File)
Semua file screen sekarang jauh lebih ramping dan mudah dibaca:
- **HomeScreen.kt:** ~180 baris (Sebelumnya ~380)
- **HistoryScreen.kt:** ~160 baris (Sebelumnya ~280)
- **StatsScreen.kt:** ~230 baris (Sebelumnya ~350)
- **AssetsScreen.kt:** ~110 baris (Sebelumnya ~250)

## 4. Verifikasi
- [x] Project berhasil di-build.
- [x] Navigasi tetap berfungsi normal.
- [x] Semua data ditampilkan dengan benar menggunakan UiState baru.
- [x] Tidak ada perubahan desain UI (Pixel Perfect Refactor).
