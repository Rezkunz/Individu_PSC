# Tugas 9B: MLP Buatan Sendiri (Tanpa WEKA) pada UCI German Credit

MLP ditulis dari nol dalam Java murni, tanpa library eksternal. Dataset: `data/credit_german_1000.arff` (1.000 nasabah, 20 atribut, kelas `good`/`bad`).

## Isi
- `ArffData.java`: pembaca file ARFF.
- `Preprocessor.java`: atribut numerik di-z-score, atribut nominal di-one-hot (statistik hanya dari data latih tiap fold).
- `Mlp.java`: jaringan 1 hidden layer (8 neuron), 1 output sigmoid, loss binary cross-entropy, backpropagation SGD dengan momentum. Fungsi aktivasi hidden bisa dipilih: sigmoid, tanh, ReLU.
- `ManualMlpApp.java`: eksperimen dengan 10-fold cross validation (aktivasi, learning rate, momentum, epoch).

## Menjalankan
`.\run.bat`, atau di Eclipse jalankan `mlp.ManualMlpApp`. Hasil tersimpan di `hasil_output.txt`.
