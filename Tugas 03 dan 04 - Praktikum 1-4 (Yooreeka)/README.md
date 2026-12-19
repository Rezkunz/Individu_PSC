# Tugas 3 & 4: Praktikum Modul 1, 2 (Week 7) dan Modul 3, 4 (Week 9)

Proyek lengkap **Yooreeka (`Algorithms of the Intelligent Web` - iWeb2)** yang sudah dikonfigurasi sebagai project **Eclipse IDE** siap pakai untuk menjalankan seluruh modul praktikum:

- **Modul 1 (Week 7)**: Setup proyek *Yooreeka* di Eclipse IDE beserta library (`lib/*.jar`), dataset (`data/`), dan konfigurasi otomatis path `IWeb2Config` (otomatis mendeteksi folder project tanpa wajib memindahkan file ke `C:\iWeb2`).
- **Modul 2 (Week 7)**: *Fraud Detection dengan Neural Network menggunakan BeanShell* (`iweb2.ch5.usecase.fraud.RunBeanShell`, pelatihan `NNFraudClassifier` 10 iterasi, sanity check ID `1` & `305`, evaluasi `FraudErrorEstimator`, serta eksperimen noise `"BLACK DIAMOND COFFEE"` menjadi `"SOME DUDE"`).
- **Modul 3 (Week 9)**: *Credit Worthiness Evaluation dengan Decision Tree menggunakan BeanShell* (`iweb2.ch6.usecase.credit.RunBeanShell`, pelatihan `DTCreditClassifier` 11 atribut, evaluasi matriks konfusi 5x5 `EX/VG/GD/BD/DN` melalui `CreditErrorEstimator`, dan inspeksi `decisionTree.printTree()`).
- **Modul 4 (Week 9)**: *Algoritma Clustering menggunakan BeanShell* (`iweb2.ch4.run.RunBeanShell` untuk **K-Means** `k=8`, **ROCK** `k=5, th=0.2` dendrogram level `21`, dan **DBSCAN** `eps=0.8, minPoints=2` dengan `CosineDistance`).

## Lokasi Kelas & Skrip Praktikum

| Modul | Kelas Konsol Interaktif (`bsh %`) | Skrip BeanShell |
| :--- | :--- | :--- |
| Modul 2 | `src/iweb2/ch5/usecase/fraud/RunBeanShell.java` | `scripts/modul2_fraud_nn.bsh` |
| Modul 3 | `src/iweb2/ch6/usecase/credit/RunBeanShell.java` | `scripts/modul3_credit_dt.bsh` |
| Modul 4 | `src/iweb2/ch4/run/RunBeanShell.java` | `scripts/modul4_clustering.bsh` |
| Gabungan Otomatis | `src/praktikum/PraktikumAllModulesRunner.java` | Menjalankan seluruh modul (2, 3, 4) secara otomatis |

## Cara Menjalankan

### 1. Konsol Interaktif `bsh %` di Eclipse (Sesuai Langkah Modul PDF)
1. `File > Import... > General > Existing Projects into Workspace` > pilih folder ini > **Finish**.
2. Klik kanan `RunBeanShell.java` pada package modul yang sedang dikerjakan (`iweb2.ch5.usecase.fraud`, `iweb2.ch6.usecase.credit`, atau `iweb2.ch4.run`) > `Run As > Java Application`.
3. Ketika muncul prompt `bsh %` di Console Eclipse, ketik atau salin baris perintah dari `scripts/modul2_fraud_nn.bsh`, `scripts/modul3_credit_dt.bsh`, atau `scripts/modul4_clustering.bsh`.

### 2. Menjalankan Seluruh Modul Otomatis (Verifikasi Cepat)
Dari Eclipse: jalankan `src/praktikum/PraktikumAllModulesRunner.java`.  
Dari Terminal Windows:
```powershell
.\run_all_praktikum.bat
# Atau jalankan salah satu modul saja:
.\run_all_praktikum.bat modul2
.\run_all_praktikum.bat modul3
.\run_all_praktikum.bat modul4
```
