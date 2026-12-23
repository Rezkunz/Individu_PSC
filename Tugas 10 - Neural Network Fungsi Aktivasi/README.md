# Tugas 10 (Tugas I di Papan): Neuron2 Demo, 6 Fungsi Aktivasi & Variasi Learning Rate

Implementasi pengembangan **`Neuron2.java`** dan **`Neuron2Demo.java`** mengikuti instruksi papan tulis **Tugas I**:
- Rumus pembelajaran neuron sesuai papan: `e = y - yHat`, `delta = learningRate * x * e`, `W = W + delta`, `b = b + delta`.
- Menguji **6 fungsi aktivasi** (melebihi syarat minimal 5): `Step (Threshold)`, `Sigmoid`, `Tanh`, `ReLU`, `Leaky ReLU`, dan `Linear`.
- Menguji variasi **Learning Rate** (`0.02`, `0.10`, `0.20`, `0.40`) pada dataset `data/neuron2_dataset_1000.csv` (**1.000 baris data**) dan memplot grafik penurunan Error (`MSE`) terhadap `Epoch` ke `output/activation_error_plot.png`.
