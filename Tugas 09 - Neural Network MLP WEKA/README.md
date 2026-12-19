# Tugas 9: Neural Network Multilayer Perceptron (WEKA) pada Dataset 1.000 Baris UCI German Credit

Implementasi **MultilayerPerceptron (MLP)** menggunakan library **WEKA 3.8.6** di Eclipse IDE pada dataset perbankan **UCI Statlog German Credit** (`data/credit_german_1000.arff`: tepat **1.000 baris data nasabah asli**, `20` indikator finansial & profil kredit, serta kelas target `good` / `bad`).

## Indikator Penentu & Eksperimen Hyperparameter

1. **Pemeringkatan 20 Indikator Penentu Kredit**: dihitung otomatis menggunakan `InfoGainAttributeEval` dan `CorrelationAttributeEval` di WEKA (`checking_status`, `credit_history`, `duration`, `savings_status`, `purpose`, `credit_amount`, `property_magnitude`, `employment`, dll.).
2. **Eksperimen Hyperparameter (`10-Fold Cross-Validation` pada `1.000` Data)**:
   - **Variasi Learning Rate (`-L`)**: `0.02`, `0.05`, `0.10`, `0.20`, `0.40`
   - **Variasi Momentum (`-M`)**: `0.00`, `0.10`, `0.20`, `0.40`, `0.70`
   - **Variasi Epoch (`-N`)**: `50`, `100`, `200`, `300`, `500`
3. **Visualisasi Grafik Otomatis**: menghasilkan `output/weka_mlp_comparison.png`.

## Cara Menjalankan

- **Di Eclipse IDE**: Import project `Tugas 09 - Neural Network MLP WEKA`, lalu jalankan `WekaMlpGermanCreditApp.launch`.
- **Di Terminal Windows**: `.\run.bat`.
