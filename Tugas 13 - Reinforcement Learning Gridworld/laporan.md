# Tugas Individu Reinforcement Learning, Pengembangan Sistem Cerdas

- **Kode Mata Kuliah**: `BBK4EBB3`
- **Kelas**: `BS1SI-47-REG-01`
- **Disusun oleh**: **Reza Dwi Saputra (`102022300078`)**

---

## 1. Deskripsi Kasus dan Rumusan Masalah

Tugas individu ini mengembangkan contoh kasus program **Q-Learning** pada slide perkuliahan *Reinforcement Learning* ke dalam lingkungan navigasi **Gridworld berukuran 3 baris x 4 kolom (`12` kotak)** sesuai spesifikasi soal LMS:
- **Grid Hijau `S3 (0,3)`**: merupakan titik tujuan akhir (*Goal*) dengan reward `+1,00`.
- **Grid Merah `S7 (1,3)`**: merupakan titik jebakan (*Trap*) tepat di bawah Goal dengan penalti `-1,00`.
- **Grid Hitam `S5 (1,1)`**: merupakan penghalang (*Obstacle*) yang tidak dapat dilewati agen.
- **9 Grid Putih lainnya**: area jelajah tempat agen dapat diterjunkan dengan biaya perpindahan per langkah (*step reward*) sebesar `-0,04`.

Tujuan program adalah melatih agen secara mandiri menggunakan **Q-Learning** hingga nilai $Q^*(s, a)$ konvergen, lalu menentukan **Optimal Policy $\pi^*(s)$** beserta lintasan terbaik dari setiap kotak tempat agen diterjunkan.

---

## 2. Pemodelan Lingkungan (State, Action, dan Reward)

### 2.1 Peta Koordinat State Gridworld 3 x 4

Setiap kotak dinyatakan dalam koordinat `(baris r, kolom c)` dari `(0,0)` di kiri atas hingga `(2,3)` di kanan bawah, dengan penomoran `id = r * 4 + c`:

| Baris \ Kolom | Kolom `c = 0` | Kolom `c = 1` | Kolom `c = 2` | Kolom `c = 3` |
| :---: | :---: | :---: | :---: | :---: |
| **`r = 0`** | `S0 (0,0)` Putih (`-0,04`) | `S1 (0,1)` Putih (`-0,04`) | `S2 (0,2)` Putih (`-0,04`) | **`S3 (0,3)` HIJAU / GOAL (`+1,00`)** |
| **`r = 1`** | `S4 (1,0)` Putih (`-0,04`) | **`S5 (1,1)` HITAM / TEMBOK** | `S6 (1,2)` Putih (`-0,04`) | **`S7 (1,3)` MERAH / JEBAKAN (`-1,00`)** |
| **`r = 2`** | `S8 (2,0)` Putih (`-0,04`) | `S9 (2,1)` Putih (`-0,04`) | `S10 (2,2)` Putih (`-0,04`) | `S11 (2,3)` Putih (`-0,04`) |

### 2.2 Ruang Aksi dan Aturan Transisi

Pada setiap kotak putih, agen memiliki 4 pilihan aksi deterministik (`ATAS`, `BAWAH`, `KIRI`, `KANAN`). Apabila aksi mengarah ke luar batas grid `3 x 4` atau menabrak penghalang hitam `S5 (1,1)`, posisi agen tertahan di kotak semula dan tetap menerima biaya langkah `-0,04`. Episode berakhir ketika agen memasuki salah satu state terminal: `S3 (Goal)` atau `S7 (Jebakan)`.

---

## 3. Pengembangan Algoritma Q-Learning dari Slide Perkuliahan

### 3.1 Perbandingan Kode Dasar Slide vs Pengembangan Program

| Aspek Program | Kode Dasar di Slide Kuliah (`Qlearning.java`) | Pengembangan pada `QlearningGridworld.java` |
| :--- | :--- | :--- |
| **Ukuran Lingkungan** | `2 x 3` (`6` state `A..F`), matriks `R[6][6]` | `3 x 4` (`12` state `S0..S11`) berbasis koordinat `(r, c)` |
| **Ruang Aksi** | Array tetangga statis (`actionsFromA`, dst.) | 4 aksi arah dinamis (`ATAS`, `BAWAH`, `KIRI`, `KANAN`) + deteksi pantulan tembok |
| **Struktur Reward** | Hanya Goal `C` (`+100`), lainnya `0` | Goal Hijau (`+1,00`), Jebakan Merah (`-1,00`), Penghalang Hitam, biaya langkah (`-0,04`) |
| **Jumlah Episode** | `1.000` episode | `25.000` episode (`alpha = 0,1`, `gamma = 0,9`) hingga konvergen 4 desimal |
| **Evaluasi & Visualisasi** | Cetak teks `from A goto B` | Tabel `Q*(s,a)` & `V*(s)`, peta ASCII, simulasi 9 titik terjun, dan ekspor grafik PNG |

### 3.2 Persamaan Pembaruan Q-Learning & Verifikasi Hitung Manual

Pembaruan nilai Q pada setiap langkah mengikuti persamaan Bellman:

$$Q(s, a) \leftarrow Q(s, a) + \alpha \left[ R(s, a) + \gamma \max_{a'} Q(s', a') - Q(s, a) \right]$$

Dengan $\alpha = 0.1$ dan $\gamma = 0.9$, nilai konvergensi teoretis $Q^*(s, a)$ jika dihitung mundur dari Goal adalah:
1. `S2 (0,2)` pilih `KANAN` ke Goal `S3`: $Q^*(S_2, \text{KANAN}) = +1.0000$.
2. `S1 (0,1)` pilih `KANAN` ke `S2`: $Q^*(S_1, \text{KANAN}) = -0.04 + 0.9(1.0000) = 0.8600$.
3. `S0 (0,0)` pilih `KANAN` ke `S1`: $Q^*(S_0, \text{KANAN}) = -0.04 + 0.9(0.8600) = 0.7340$.
4. `S6 (1,2)` pilih `ATAS` ke `S2`: $Q^*(S_6, \text{ATAS}) = -0.04 + 0.9(1.0000) = 0.8600$, sedangkan `KANAN` masuk Jebakan `S7` bernilai $-1.0000$.
5. `S10 (2,2)` pilih `ATAS` ke `S6`: $Q^*(S_{10}, \text{ATAS}) = -0.04 + 0.9(0.8600) = 0.7340$.
6. `S11 (2,3)` pilih `KIRI` ke `S10`: $Q^*(S_{11}, \text{KIRI}) = -0.04 + 0.9(0.7340) = 0.6206$ (menghindari `ATAS` ke Jebakan yang bernilai $-1.0000$).

---

## 4. Hasil Pengujian dan Optimal Policy di Setiap Grid

![Visualisasi Optimal Policy Gridworld 3x4](output/gridworld_optimal_policy.png)

### 4.1 Tabel Nilai Konvergensi `Q*(s, a)` dan `V*(s)` (25.000 Episode)

| Grid State | `Q(ATAS)` | `Q(BAWAH)` | `Q(KIRI)` | `Q(KANAN)` | `V*(s)` | Optimal Policy $\pi^*(s)$ |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| **`S0 (0,0)`** | `0.6206` | `0.5185` | `0.6206` | **`0.7340`** | `0.7340` | **`KANAN`** menuju `S1 (0,1)` |
| **`S1 (0,1)`** | `0.7340` | `0.7340` | `0.6206` | **`0.8600`** | `0.8600` | **`KANAN`** menuju `S2 (0,2)` |
| **`S2 (0,2)`** | `0.8600` | `0.7340` | `0.7340` | **`1.0000`** | `1.0000` | **`KANAN`** menuju `GOAL S3 (0,3)` |
| **`S3 (0,3)`** | - | - | - | - | `+1.0000` | `[HIJAU: TERMINAL GOAL]` |
| **`S4 (1,0)`** | **`0.6206`** | `0.4267` | `0.5185` | `0.5185` | `0.6206` | **`ATAS`** menuju `S0 (0,0)` |
| **`S5 (1,1)`** | - | - | - | - | - | `[HITAM: PENGHALANG]` |
| **`S6 (1,2)`** | **`0.8600`** | `0.6206` | `0.7340` | `-1.0000` | `0.8600` | **`ATAS`** menuju `S2 (0,2)` |
| **`S7 (1,3)`** | - | - | - | - | `-1.0000` | `[MERAH: TERMINAL JEBAKAN]` |
| **`S8 (2,0)`** | **`0.5185`** | `0.4267` | `0.4267` | **`0.5185`** | `0.5185` | **`ATAS`** ke `S4` (seri **`KANAN`** ke `S9`) |
| **`S9 (2,1)`** | `0.5185` | `0.5185` | `0.4267` | **`0.6206`** | `0.6206` | **`KANAN`** menuju `S10 (2,2)` |
| **`S10 (2,2)`** | **`0.7340`** | `0.6206` | `0.5185` | `0.5185` | `0.7340` | **`ATAS`** menuju `S6 (1,2)` |
| **`S11 (2,3)`** | `-1.0000` | `0.5185` | **`0.6206`** | `0.5185` | `0.6206` | **`KIRI`** menuju `S10 (2,2)` |

### 4.2 Simulasi Rute Optimal dari Seluruh 9 Titik Terjun Agen

| Titik Terjun | Aksi Pertama | Lintasan Optimal Lengkap Menuju Goal | Jumlah Langkah | Total Reward |
| :--- | :---: | :--- | :---: | :---: |
| **`S0 (0,0)`** | `KANAN` | `S0 -> S1 -> S2 -> S3 (GOAL)` | 3 | `+0.92` |
| **`S1 (0,1)`** | `KANAN` | `S1 -> S2 -> S3 (GOAL)` | 2 | `+0.96` |
| **`S2 (0,2)`** | `KANAN` | `S2 -> S3 (GOAL)` | 1 | `+1.00` |
| **`S4 (1,0)`** | `ATAS` | `S4 -> S0 -> S1 -> S2 -> S3 (GOAL)` | 4 | `+0.88` |
| **`S6 (1,2)`** | `ATAS` | `S6 -> S2 -> S3 (GOAL)` | 2 | `+0.96` |
| **`S8 (2,0)`** | `ATAS` / `KANAN` | `S8 -> S4 -> S0 -> S1 -> S2 -> S3 (GOAL)` | 5 | `+0.84` |
| **`S9 (2,1)`** | `KANAN` | `S9 -> S10 -> S6 -> S2 -> S3 (GOAL)` | 4 | `+0.88` |
| **`S10 (2,2)`** | `ATAS` | `S10 -> S6 -> S2 -> S3 (GOAL)` | 3 | `+0.92` |
| **`S11 (2,3)`** | `KIRI` | `S11 -> S10 -> S6 -> S2 -> S3 (GOAL)` | 4 | `+0.88` |

---

## 5. Analisis dan Pembahasan

1. **Penghindaran Jebakan Merah di `S11 (2,3)` dan `S6 (1,2)`**: Meskipun `S11 (2,3)` berada satu kolom dengan Goal `S3 (0,3)`, jalur lurus ke atas tertutup oleh Jebakan Merah `S7 (1,3)` yang bernilai `-1,00`. Agen berhasil mempelajari bahwa nilai `Q(S11, ATAS) = -1,0000` jauh lebih buruk daripada memutar ke **`KIRI`** (`Q* = 0,6206`), sehingga agen mengambil rute aman `S11 -> S10 -> S6 -> S2 -> S3`.
2. **Dua Jalur Optimal Setara dari `S8 (2,0)`**: Dari pojok kiri bawah `S8 (2,0)`, arah `ATAS` (lewat koridor atas penghalang hitam) dan arah `KANAN` (lewat koridor bawah-tengah seperti ilustrasi *Example Episode 1* pada soal) menghasilkan nilai optimal yang sama persis (`Q* = 0,5185`, `5` langkah, total reward `+0,84`).
3. **Konvergensi Presisi Tinggi**: Seluruh nilai `Q*(s, a)` hasil simulasi `25.000` episode cocok 100% hingga empat angka di belakang koma dengan perhitungan persamaan Bellman secara analitik.

---

## 6. Kesimpulan

Seluruh 9 grid putih pada lingkungan Gridworld `3 x 4` telah memiliki **Optimal Policy** yang mengantarkan agen ke **Goal Hijau `S3 (0,3)`** dengan tingkat keberhasilan `100%` (`9/9` titik terjun) tanpa pernah terjebak di kotak merah maupun tersangkut pada penghalang hitam.
