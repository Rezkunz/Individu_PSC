# Tugas 13: Reinforcement Learning (Q-Learning Gridworld 3x4)

Pengembangan kode program **Q-Learning** dari slide perkuliahan (*Reinforcement Learning - Q-Learning Java Code*) pada studi kasus **Gridworld 3x4** sesuai soal LMS:

- **Grid Hijau `(0,3)` / `S3`**: *Goal* terminal dengan reward `R = +1.00`.
- **Grid Merah `(1,3)` / `S7`**: *Jebakan (Trap)* terminal dengan penalti `R = -1.00`.
- **Grid Hitam `(1,1)` / `S5`**: *Penghalang (Obstacle)* yang tidak dapat dilewati agen.
- **9 Grid Putih Lainnya**: area jelajah agen dengan biaya langkah (*step reward*) `R = -0.04` sesuai ilustrasi pada soal.

## Fitur Program

1. **Pelatihan Q-Learning (`alpha = 0.1`, `gamma = 0.9`)**: menghitung konvergensi nilai `Q*(s, a)` untuk 4 aksi arah (`ATAS`, `BAWAH`, `KIRI`, `KANAN`) di seluruh grid.
2. **Penentuan Optimal Policy $\pi^*(s)$**: menampilkan tabel nilai Q, daftar transisi `from S(r,c) goto ...`, dan peta visual ASCII 3x4.
3. **Simulasi Terjun dari Seluruh Grid**: menguji lintasan optimal apabila agen diterjunkan dari masing-masing ke-9 grid putih (termasuk `S11(2,3)` di bawah jebakan merah yang otomatis memutar ke `KIRI` menghindari jebakan!).
4. **Visualisasi Grafik PNG**: menghasilkan gambar `output/gridworld_optimal_policy.png` berisi peta panah *Optimal Policy* dan rincian segitiga `Q*(s, a)` tiap sel.

## Cara Menjalankan

- **Di Eclipse IDE**: Import project `Tugas 13 - Reinforcement Learning Gridworld`, lalu jalankan `QlearningGridworld.java` (atau `QlearningGridworld.launch`).
- **Di Terminal Windows**: `.\run.bat`.
