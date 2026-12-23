# Tugas 11 (Tugas II di Papan): Backpropagation, Variasi Aktivasi & Learning Rate

Implementasi algoritma **Backpropagation** dari nol pada jaringan saraf `2-6-1` menggunakan dataset non-linear `data/backprop_xor_1000.csv` (**1.000 baris data**) sesuai seluruh poin papan tulis **Tugas II**:
1. **Ubah Activation Function**: menguji `Sigmoid`, `Tanh`, `ReLU`, `Leaky ReLU`, dan `ELU` pada lapisan tersembunyi Backpropagation.
2. **Ubah-Ubah Learning Rate ($\xi$)**: menguji `0.05`, `0.10`, **`0.20`**, **`0.40`** (sesuai contoh kurva di papan tulis), dan `0.60`.
3. **Plot Grafik Error ($\varepsilon$ vs $t$)**: menghasilkan visualisasi 2 panel grafik kurva + tabel evaluasi ke `output/backprop_lr_error_plot.png`.
