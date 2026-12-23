# Penjelasan Tugas yang Ada di RPS

Dokumen ini hanya memuat tugas yang tercantum di RPS (bagian "9 Tugas"):

| Kelompok di RPS | Tugas | Bagian di dokumen ini | Folder |
|---|---|---|---|
| I. Kuis Oracle Academy | Kuis 1 dan 2, Kuis 3 dan 4 | Bagian Praktikum dan kuis (di akhir) | tidak ada kode |
| II. Tugas I (Individu) | Binary Tree Task | Slide 3 | Tugas 05 |
| | Neural Network Single Perceptron | Slide 5 | Tugas 08 |
| | Neural Network Multilayer Perceptron | Slide 8 | Tugas 09 |
| | ID3 manual generation | Slide 9 | Tugas 07 |
| | Langgraph Multiagent | Slide 10 | Tugas 12 |
| | Reinforcement Learning | Slide 11 | Tugas 13 |
| IV. Tugas III (Individu) | Praktikum 1 dan 2, Praktikum 3 dan 4 | Bagian Praktikum (di akhir) | Tugas 03 dan 04 |

Tugas II (Kelompok) di RPS dikerjakan berkelompok, jadi tidak dibahas di sini.

Tiga bagian dari penjelasan lengkap sengaja tidak dimasukkan karena namanya tidak ada di daftar RPS: Rekursi Oracle Section 3, Fungsi Aktivasi (Neuron2), dan Backpropagation. Semuanya masih ada di `PENJELASAN_LENGKAP_TUGAS.md`.

Nomor slide mengikuti deck 11 tugas (LMS).

---

## 0. Hal umum yang perlu dipahami dulu

### 0.1 Cara menjalankan program (berlaku untuk semua tugas)

Semua tugas ditulis dengan **Java**. Syaratnya JDK (bukan hanya JRE) sudah terpasang, supaya perintah `javac` dan `java` bisa dipakai.

**Cara 1: lewat file `run.bat` (paling mudah).** Tiap folder tugas punya `run.bat`. Isinya selalu sama pola:
1. pindah ke folder tugas,
2. buat folder `bin` kalau belum ada,
3. `javac` mengubah file `.java` di `src` menjadi `.class` di `bin`,
4. `java` menjalankan class utamanya.

Di PowerShell:
```powershell
cd "e:\Pengembangan-Sistem-Cerdas\TUGAS INDIVIDU\Individu_PSC\Tugas 08 - Neural Network Single Perceptron"
.\run.bat
```
Ganti nama folder sesuai tugas. Program harus dijalankan dari dalam folder tugas, karena file data dibaca dengan alamat relatif seperti `data/kelulusan_mahasiswa_1000.csv`, dan grafik disimpan ke folder `output/`.

**Cara 2: lewat Eclipse.** `File > Import > General > Existing Projects into Workspace`, pilih folder tugas, lalu klik kanan class utama, `Run As > Java Application`. Beberapa folder punya file `.launch` yang sudah berisi pengaturan jalannya.

Setiap folder juga punya `hasil_output.txt`, yaitu hasil output yang sudah disimpan. Bagian "cara menjalankan" per tugas di bawah memberi perintah yang persis sama dengan `run.bat`.

### 0.2 Istilah yang dipakai berulang

| Istilah | Arti sederhana |
|---|---|
| Neuron | Satu "juri" kecil: menerima angka, mengalikan dengan bobot, menjumlahkan, lalu memutuskan keluaran |
| Bobot (weight) | Seberapa penting tiap masukan bagi neuron. Inilah yang "dipelajari" |
| Bias | Angka penambah yang menggeser keputusan neuron |
| Net | Hasil jumlah berbobot: bias + (masukan1 × bobot1) + (masukan2 × bobot2) + ... |
| Fungsi aktivasi | Aturan yang mengubah net menjadi keluaran akhir neuron |
| Epoch | Satu putaran penuh melewati seluruh data latih |
| Learning rate (lr) | Besar langkah perbaikan bobot. Terlalu kecil: lambat. Terlalu besar: bisa tidak stabil |
| Error | Selisih antara jawaban yang benar dan tebakan |
| MSE | Rata-rata kuadrat error. Makin kecil makin bagus |
| Akurasi | Persentase tebakan yang benar |
| Konvergen | Sudah berhenti salah (error nol) atau error sudah stabil |
| Overfitting | Model terlalu hafal data latih sehingga jelek pada data baru |
| Data latih / data uji | Data untuk belajar / data untuk menguji pada soal yang belum dilihat |

---

## Slide 3. Binary Tree Fleksibel (folder: Tugas 05 - Binary Tree Fleksibel)

### Soal dan tujuan
Membuat binary tree (pohon biner) dalam Java dengan **jumlah node bebas (N dinamis)**, lalu menjalankan empat traversal dan menampilkan bentuk pohonnya.

Pohon biner adalah susunan data bercabang. Tiap node punya nilai, paling banyak satu anak kiri dan satu anak kanan.

### File dan fungsinya
| File | Fungsi |
|---|---|
| `TreeNode.java` | Satu node: menyimpan `data`, `left`, `right`, dan `isLeaf()` (true kalau tidak punya anak) |
| `FlexibleBinaryTree.java` | Isi pohon, hitung node dan tinggi, cari daun, 4 traversal, dan cetak diagram |
| `FlexibleBinaryTreeApp.java` | Program utama: 2 demo otomatis, lalu menu interaktif |

### Cara kerja kode (`FlexibleBinaryTree`)
**Tiga cara mengisi pohon**
1. `insertLevelOrder(value)`: node baru ditaruh di tempat kosong pertama, dari atas ke bawah dan kiri ke kanan. Caranya memakai antrean (`Queue`): ambil node dari depan antrean, kalau anak kirinya kosong isi di situ, kalau tidak masukkan anak kirinya ke antrean, lalu cek anak kanan dengan cara yang sama. Hasilnya pohon yang terisi rapat (complete).
2. `insertBST(value)`: aturan Binary Search Tree. Nilai lebih kecil ke kiri, nilai lebih besar atau sama ke kanan. Dilakukan dengan rekursi sampai ketemu tempat kosong.
3. `insertCustomChild(parent, child, kiriAtauKanan)`: pengguna menentukan sendiri. Program mencari node parent (`findNode`). Hasilnya `false` kalau parent tidak ada atau sisi itu sudah terisi.

**Fungsi hitung**
- `countNodes()`: jumlah node = 1 + jumlah node kiri + jumlah node kanan (rekursi).
- `getHeight()`: tinggi = 1 + yang lebih besar antara tinggi kiri dan kanan.
- `getLeafNodes()`: mengumpulkan semua daun (node tanpa anak).

**Empat traversal** (cara "berjalan" ke semua node)
| Traversal | Urutan | Cara |
|---|---|---|
| Pre-order | induk, kiri, kanan | rekursi, catat node sebelum anak-anaknya |
| In-order | kiri, induk, kanan | rekursi, catat di tengah |
| Post-order | kiri, kanan, induk | rekursi, catat setelah anak-anaknya |
| Level-order | per tingkat | antrean (`Queue`), bukan rekursi |

**Dua gaya gambar pohon**
- `printHorizontalDiagram()`: pohon menyamping dengan label `[ROOT]`, `[L]`, `[R]`. Cabang kanan tercetak di atas.
- `printTopDownDiagram()`: pohon dari atas ke bawah dengan garis `/` dan `\`. Hanya dipakai kalau tinggi pohon 5 atau kurang, karena lebarnya berlipat tiap tingkat. Kalau lebih, program menyuruh pakai diagram horizontal.

### Cara kerja program utama (`FlexibleBinaryTreeApp`)
1. Cetak judul.
2. **Demo 1:** pohon level-order dengan 6 node: 10, 20, 30, 40, 50, 60.
3. **Demo 2:** pohon BST dengan 11 node: 50, 30, 75, 20, 40, 65, 85, 15, 35, 70, 95.
4. Tiap demo dicetak lewat `displayFullReport`: jumlah node, tinggi, daun, dua diagram, dan empat traversal.
5. Kalau dijalankan dengan argumen `--demo`, program berhenti di sini. Kalau tidak, masuk menu interaktif:
   - 1: buat pohon level-order dengan N node (nilai manual atau otomatis)
   - 2: buat BST dengan N node
   - 3: susun manual (tentukan root, lalu parent dan sisi kiri/kanan tiap node)
   - 4: tambah satu node ke pohon aktif
   - 5: tampilkan pohon aktif dan traversalnya
   - 0: keluar

   Input angka divalidasi. Kalau yang diketik bukan angka, program meminta ulang.

### Cara menjalankan
```powershell
cd "...\Tugas 05 - Binary Tree Fleksibel"
.\run.bat          # demo + menu interaktif
.\run.bat --demo   # hanya demo, tanpa menu
```

### Hasil Demo 1 (yang tampil di slide)
Jumlah node 6, tinggi 3, daun [40, 50, 60].
- Pre-order: 10 → 20 → 40 → 50 → 30 → 60
- In-order: 40 → 20 → 50 → 10 → 60 → 30
- Post-order: 40 → 50 → 20 → 60 → 30 → 10
- Level-order: 10 → 20 → 30 → 40 → 50 → 60

### Apa pengembangannya
Contoh dari slide Oracle hanya memakai pohon 7 node yang ditulis tetap di kode. Di tugas ini:
1. jumlah node bebas,
2. ada tiga cara mengisi pohon (level-order, BST, manual),
3. ada traversal level-order dan hitungan tinggi serta daun,
4. ada dua gaya diagram dan menu interaktif.

---

## Slide 5. Single Perceptron (folder: Tugas 08 - Neural Network Single Perceptron)

### Soal dan tujuan
Membuat **single layer perceptron** dari nol di Java, dilatih dengan data eksternal **1.000 baris** (`data/kelulusan_mahasiswa_1000.csv`), lalu dibuat grafik konvergensi error dan garis pemisah.

### Data
Tiap baris: `jam_belajar_norm`, `kehadiran_norm`, `lulus`. Kedua fitur sudah dinormalkan ke skala 0 sampai 1. `lulus = 1` artinya lulus. Jumlahnya 500 lulus dan 500 tidak lulus.

### File dan fungsinya
| File | Fungsi |
|---|---|
| `SinglePerceptron.java` | Model perceptron dan cara belajarnya |
| `SinglePerceptronApp.java` | Membaca data, melatih, menguji, mencoba AND/OR/XOR, membuat grafik |
| `PerceptronChartPlotter.java` | Menggambar grafik ke `output/perceptron_summary.png` |

### Cara kerja `SinglePerceptron`
1. `computeNet(x)`: `net = bias + w1·x1 + w2·x2`.
2. `activate(net)`: fungsi **step**. Kalau `net >= 0` keluaran 1, selain itu 0.
3. `train(...)`: ulangi sampai `maxEpochs`. Pada tiap epoch, untuk tiap data:
   - hitung `net` dan keluaran `y`,
   - `error = target - y`,
   - **kalau error tidak nol**, perbaiki: `w = w + lr × error × x` dan `bias = bias + lr × error`. Kalau tebakan benar, bobot tidak diubah.
   - hitung jumlah kesalahan epoch itu, simpan di `misclassifiedHistory`.
   - kalau satu epoch penuh tanpa kesalahan, tandai **konvergen** dan berhenti.
4. `evaluateAccuracy`: persentase data yang diprediksi benar.

### Cara kerja `SinglePerceptronApp`
1. Baca CSV ke array fitur dan label, hitung jumlah lulus/tidak lulus.
2. **Pelatihan penuh:** perceptron `lr = 0.15`, maksimal 30 epoch, bobot awal (0.10, -0.10), bias 0.05, dilatih pada seluruh 1.000 data.
3. **Uji split:** perceptron kedua dengan pengaturan sama, dilatih pada **800 baris pertama** lalu diuji pada **200 baris terakhir** (data yang belum pernah dilihat).
4. **Gerbang logika** (`runGate`), masing-masing `lr = 0.2`, maksimal 15 epoch, bobot awal 0:
   - AND: target 0, 0, 0, 1
   - OR: target 0, 1, 1, 1
   - XOR: target 0, 1, 1, 0

   Untuk AND, tabel langkah per data ikut dicetak.
5. Simpan grafik lewat `PerceptronChartPlotter`.

### Cara menjalankan
```powershell
cd "...\Tugas 08 - Neural Network Single Perceptron"
.\run.bat
```
Hasil grafik: `output/perceptron_summary.png`.

### Hasil (dari slide)
- Data kelulusan: **konvergen di epoch ke-2**, jumlah error per epoch `[16, 0]`. Bobot akhir w1 = 0.3235, w2 = 0.2006, bias = -0.2500. Akurasi penuh 100,00% dan uji split 100,00%.
- AND: konvergen (epoch 4), akurasi 100%. OR: konvergen (epoch 4), akurasi 100%.
- **XOR: tidak konvergen** (sampai epoch 15), akurasi 50%.

### Kenapa XOR gagal
Satu perceptron hanya bisa memisahkan data dengan **satu garis lurus**. Pada AND dan OR hal itu mungkin. Pada XOR tidak ada satu garis lurus yang bisa memisahkan kelas 0 dari kelas 1. Itulah alasan perlu jaringan berlapis (Multilayer Perceptron, slide 8).

### Apa pengembangannya
Perceptron ditulis dari nol dan dilatih pada 1.000 data dari file CSV (bukan data kecil yang ditulis di kode). Ditambah uji split 800/200, perbandingan dengan AND/OR/XOR, serta grafik error dan garis pemisah (1.000 titik) yang dibuat otomatis.

---

## Slide 8. Multilayer Perceptron WEKA (folder: Tugas 09 - Neural Network MLP WEKA)

### Soal dan tujuan
Memakai **WEKA** (aplikasi dan library machine learning siap pakai) untuk melatih **MultilayerPerceptron** pada dataset **UCI German Credit** berisi **1.000 nasabah** bank dan 20 indikator. Targetnya menebak kredit `good` (baik) atau `bad` (buruk).


### Data
`data/credit_german_1000.arff`: format ARFF milik WEKA. 700 nasabah `good` (70%) dan 300 `bad` (30%). Kolom terakhir adalah kelas.

### File
| File | Fungsi |
|---|---|
| `WekaMlpGermanCreditApp.java` | Program utama: profil data, ranking indikator, tiga eksperimen, evaluasi terbaik |
| `WekaMlpChartPlotter.java` | Menggambar `output/weka_mlp_comparison.png` |
| `RunWekaBeanShell.java` | Menjalankan skrip BeanShell `scripts/eksplorasi_weka.bsh` atau konsol interaktif |
| `lib/weka.jar`, `lib/bsh-2.0b4.jar` | Library WEKA dan BeanShell |

### Cara kerja `WekaMlpGermanCreditApp`
1. **Muat data** dan atur kolom terakhir sebagai kelas.
2. **Profil data:** cetak jumlah nasabah, indikator, dan proporsi good/bad.
3. **Ranking indikator** (`analyzeDeterminingIndicators`): tiap dari 20 indikator dinilai dengan `InfoGainAttributeEval` (seberapa banyak indikator itu mengurangi ketidakpastian kelas) dan `CorrelationAttributeEval` (korelasi dengan kelas). Diurutkan menurut InfoGain, lalu 8 teratas ditampilkan. Tiga teratas: `checking_status` (0.0947), `credit_history` (0.0436), `duration` (0.0329).
4. **Tiga eksperimen bertahap.** Satu parameter diubah sedangkan yang lain tetap, dan **nilai terbaik dibawa ke eksperimen berikutnya**:
   - Eksperimen 1: learning rate 0.02, 0.05, 0.10, 0.20, 0.40 (momentum 0.20, epoch 200).
   - Eksperimen 2: momentum 0.00, 0.10, 0.20, 0.40, 0.70 (memakai learning rate terbaik dari eksperimen 1, epoch 200).
   - Eksperimen 3: epoch 50, 100, 200, 300, 500 (memakai learning rate dan momentum terbaik).

   Jaringan selalu punya satu lapisan tersembunyi dengan 8 neuron (`"8"`).
5. **Cara menilai (`runTenFoldCV`)**: **10-fold cross validation**. Data dibagi 10 bagian. Bergantian, 9 bagian untuk melatih dan 1 bagian untuk menguji, diulang 10 kali. Jadi setiap nasabah pernah menjadi data uji, dan hasilnya lebih jujur daripada menguji pada data yang sama dengan data latih. Seed tetap 42 agar hasilnya bisa diulang.
6. Tiap baris tabel menampilkan akurasi, Kappa, RMSE, F1, dan ROC-AUC.
7. **Ringkasan model terbaik** dengan confusion matrix, lalu simpan grafik.

### Arti metrik
| Metrik | Arti |
|---|---|
| Akurasi | Persentase tebakan benar |
| Kappa | Akurasi setelah memperhitungkan tebakan kebetulan (0 = sama dengan menebak asal) |
| RMSE | Akar rata-rata kuadrat error. Makin kecil makin baik |
| F1 | Keseimbangan ketepatan dan kelengkapan |
| ROC-AUC | Kemampuan membedakan dua kelas (0,5 = asal, 1 = sempurna) |
| Confusion matrix | Tabel berapa yang benar dan salah di tiap kelas |

### Cara menjalankan
Program utama:
```powershell
cd "...\Tugas 09 - Neural Network MLP WEKA"
.\run.bat
```
`run.bat` memakai `--add-opens java.base/java.lang=ALL-UNNAMED` dan classpath `lib\*`. Kalau lewat Eclipse, gunakan file `WekaMlpGermanCreditApp.launch`.

Skrip eksplorasi BeanShell (tidak dijalankan oleh `run.bat`, perintahnya manual):
```powershell
java --add-opens java.base/java.lang=ALL-UNNAMED -cp "bin;lib\*" mlp.RunWekaBeanShell --script
```
Tanpa `--script`, muncul konsol BeanShell interaktif. Skrip `eksplorasi_weka.bsh` memuat data, membuat satu MLP dengan setelan terbaik (hidden `8`, lr 0.02, momentum 0.00, 100 epoch, seed 42), menjalankan 10-fold CV, dan mencetak ringkasan serta confusion matrix.

### Hasil (dari slide)
Model terbaik: **lr 0.02, momentum 0.00, epoch 100**.
- Benar 747 dari 1.000 (**74,7%**), RMSE 0.4139, ROC-AUC 0.7767.
- Confusion matrix: kelas good 605 benar dan 95 salah; kelas bad 142 benar dan 158 salah.

**Cara membacanya dengan jujur:** menebak "semua good" saja sudah menghasilkan 70%. Jadi 74,7% hanya sedikit di atasnya, dan model masih lemah mengenali kelas bad (hanya 142 dari 300 yang benar).

### Apa pengembangannya
Peringkat 20 indikator kredit dengan InfoGain dan korelasi. Learning rate, momentum, dan epoch dicoba bertahap (setelan terbaik dibawa ke tahap berikutnya). Penilaian diperluas dengan Kappa, RMSE, F1, ROC-AUC, dan confusion matrix, plus grafik PNG otomatis.

---

## Slide 9. ID3 Manual dan Eclipse (folder: Tugas 07 - ID3 Manual dan Eclipse)

### Soal dan tujuan
Dua bagian:
1. **Hitung manual** pembentukan pohon keputusan ID3 (entropy dan information gain), dengan contoh Play Outdoor Sport dari slide Oracle 4-3.
2. **Implementasi otomatis di Eclipse** yang memverifikasi hitungan manual, lalu dipakai pada data kredit **1.000 baris**.

### Konsep ID3
Pohon keputusan menebak kelas lewat serangkaian pertanyaan. ID3 memilih pertanyaan (atribut) yang paling banyak mengurangi ketidakpastian lebih dulu.
- **Entropy**: ukuran ketidakpastian. `Entropy(S) = -Σ p·log2(p)`. Nol kalau semua data satu kelas.
- **Information Gain**: `Gain(S, A) = Entropy(S) - Σ (|Sv|/|S|) × Entropy(Sv)`. Atribut dengan gain terbesar dijadikan pertanyaan.

### Hitung manual (`PERHITUNGAN_MANUAL_ID3.md`)
Data Play Outdoor Sport: 14 baris, 9 Yes dan 5 No.
- `Entropy(S) = 0.9403`.
- Gain: **Outlook 0.2467**, Humidity 0.1518, Wind 0.0481, Temperature 0.0292. Jadi **Outlook** jadi akar.
- Cabang Overcast semuanya Yes, jadi langsung daun Yes.
- Cabang Sunny dipecah dengan Humidity (gain 0.9710): High = No, Normal = Yes.
- Cabang Rain dipecah dengan Wind (gain 0.9710): Weak = Yes, Strong = No.

Pohon akhir:
```
Outlook
  Sunny    -> Humidity: High = No, Normal = Yes
  Overcast -> Yes
  Rain     -> Wind: Weak = Yes, Strong = No
```
Dokumen yang sama juga memuat studi kasus kedua (Credit Risk, 14 data, 3 kelas) yang hanya dihitung manual dan tidak dijalankan oleh program.

### File dan fungsinya
| File | Fungsi |
|---|---|
| `ID3Builder.java` | Inti algoritma: baca CSV, bangun pohon, hitung entropy/gain, prediksi, aturan, akurasi |
| `Node.java` | Node pohon (anaknya bisa lebih dari dua) dan cetak pohon |
| `NodeType.java` | Jenis node: akar, cabang, daun |
| `Tree.java` | Pembungkus pohon (akar dan cetak) |
| `ID3EclipseApp.java` | Program utama |

### Cara kerja `ID3Builder.buildRecursive`
Untuk satu kumpulan baris data:
1. Hitung jumlah tiap kelas. **Kalau hanya ada satu kelas, jadikan daun** dengan kelas itu.
2. **Kalau atribut sudah habis**, jadikan daun dengan kelas terbanyak.
3. Hitung `Entropy(S)` awal.
4. Untuk **tiap atribut yang masih tersedia**: bagi data menurut nilai atribut (`partitionByColumn`), hitung entropy tiap bagian, jumlahkan dengan bobot ukuran bagian (`weightedEntropy`), lalu `gain = entropy awal - weightedEntropy`.
5. Pilih atribut dengan **gain terbesar** (kalau seri, yang pertama dalam urutan kolom).
6. Buat node atribut itu, lalu **untuk tiap nilainya** panggil `buildRecursive` lagi pada bagian data tersebut. Atribut yang sudah dipakai dibuang dari daftar untuk cabang di bawahnya.

Fungsi pendukung:
- `calculateEntropy`: rumus `-Σ p·log2(p)`.
- `loadCSV`: baris pertama nama kolom, kolom terakhir adalah kelas.
- `predict`: telusuri pohon dari akar sesuai nilai atribut data. Kalau nilainya tidak dikenali pohon, jawab dengan kelas terbanyak di node itu (`fallbackClass`).
- `extractRules`: tiap jalur dari akar ke daun diubah jadi aturan `IF ... THEN ...`.
- `evaluateAccuracy`: persentase tebakan benar.
- Mode cetak: `ALL_STEPS` (semua langkah hitung), `ROOT_ONLY` (hanya akar), `SILENT` (diam).

### Cara kerja `ID3EclipseApp`
**Bagian 1: verifikasi hitung manual.** Muat `play_outdoor_sport.csv` (14 baris), bangun pohon dengan mode `ALL_STEPS` sehingga semua entropy dan gain tercetak (bisa dicocokkan dengan hitungan manual), cetak pohon, dan akurasinya.

**Bagian 2: data 1.000 baris** (`german_credit_id3_1000.csv`, 7 atribut kategori: CheckingStatus, CreditHistory, Savings, Employment, Property, Housing, Job, dengan kelas `CreditClass` good/bad):
1. Bangun pohon dari seluruh 1.000 baris (mode `ROOT_ONLY`), ambil aturan, dan hitung akurasi pada data yang sama.
2. **Uji split:** bangun pohon dari **800 baris pertama**, uji pada **200 baris terakhir**.
3. Cetak ringkasan dan 5 aturan pertama.

### Cara menjalankan
```powershell
cd "...\Tugas 07 - ID3 Manual dan Eclipse"
.\run.bat
```

### Hasil (dari slide)
- Contoh cuaca: akar **Outlook**, hasil program **sama dengan hitungan manual**.
- Data kredit 1.000 baris: akar **CheckingStatus**, **439 aturan** keputusan, akurasi data latih **91,90%**, akurasi uji (800/200) **69,50%**.

**Artinya:** pohon sangat hafal data latih (91,9%) tapi jauh lebih lemah di data baru (69,5%). Itulah **overfitting**. Penyebab: 439 aturan terlalu banyak sehingga pohon ikut menghafal kebetulan di data latih.

### Apa pengembangannya
Contoh Oracle 4-3 dan 4-4 dihitung manual dulu (entropy dan gain tiap atribut), lalu program ID3 otomatis dicocokkan dengan hitungan manual, lalu dicoba ke 1.000 data kredit dengan uji split 800/200 untuk melihat overfitting. Cetak pohonnya juga mengikuti bentuk di slide Oracle 4-4.

---

## Slide 10. LangGraph4j Multiagen (folder: Tugas 12 - LangGraph4j Multiagent)

### Soal dan tujuan
Membuat sistem **multi-agen berbasis graf** dalam Java dengan pustaka **LangGraph4j** (`langgraph4j-core` 1.8.27), mengikuti artikel *"Building Multi-Agent Workflows with LangGraph4j: Practical Examples"* oleh James Tang.

### Konsep dasar
- **Agen/node:** satu langkah kerja (fungsi kecil) yang menerima state dan mengembalikan data yang diubah.
- **State:** "kotak data bersama" yang dibawa dari node ke node.
- **Edge:** panah dari satu node ke node berikutnya.
- **Conditional edge:** panah yang tujuannya dipilih saat jalan, berdasarkan isi state (percabangan).
- `START` adalah titik masuk dan `END` titik selesai. `graph.compile()` mengubah rancangan menjadi graf yang bisa dijalankan (`invoke` atau `stream`).

**Penting:** semua "agen" di tugas ini **simulasi**. Jawabannya berupa teks tetap atau aturan sederhana. Tidak ada model AI/LLM yang dipanggil.

### File
| File | Fungsi |
|---|---|
| `artikel/SimpleExample.java` | Contoh 1 artikel: greeter → processor → responder |
| `artikel/ConditionalRoutingGraphExample.java` | Contoh 2 artikel: percabangan perlu tool atau tidak |
| `artikel/AsyncLlmExample.java` | Contoh 3 artikel: pemanggilan LLM (simulasi) |
| `artikel/ConversationState.java` | State untuk contoh artikel |
| `LinearPipelineExample.java` | Pengembangan: pipeline lurus |
| `SupervisorRoutingExample.java` | Pengembangan: supervisor membagi tiket |
| `CyclicResearchCriticExample.java` | Pengembangan: siklus writer dan critic |
| `WorkflowState.java` | State untuk pengembangan |
| `LangGraphMultiAgentApp.java` | Program utama, menjalankan keenamnya berurutan |

### Tiga contoh dari artikel
1. **Contoh 1 (alur lurus):** START → greeter → processor → responder → END. Pesan awal pengguna: "User Message: Hi, there!".
   - `greeter` menambah pesan "Hi, this is greeter.".
   - `processor` menambah pesan "I am processor, I've processed your request." dan menaikkan penghitung langkah (step count) dari 0 menjadi 1.
   - `responder` memeriksa apakah pesan greeter sudah ada di daftar pesan. Kalau ada, ia menjawab "This responder. I acknowledged greeting!", kalau tidak "No greeting found.".
   - Di akhir dicetak semua pesan dan `Final Step Count: 1`.
2. **Contoh 2 (routing bersyarat):** `intent_analyzer` membaca pesan terakhir dan menebak maksud dari **kata kunci**: mengandung "weather" menjadi `weather_query`, mengandung "calculate" atau "math" menjadi `calculation`, selain itu `general_chat`. Dua yang pertama butuh tool. `RoutingEdgeAction` memilih `tool_executor` kalau butuh tool, atau langsung `response_generator`. Jalur tool: `tool_executor` lalu `response_generator`. Tiga pesan uji: cuaca, hitung 25 × 25, dan sapaan. Hasil hitung dari artikel adalah nilai simulasi, bukan hitungan sungguhan.
3. **Contoh 3 (async LLM):** START → `llm_node` → END. Node menunggu 3 detik (`Thread.sleep(3000)`) untuk meniru waktu tunggu LLM, lalu mengembalikan "AI Response: I've analyzed your request asynchronously!".

Menurut artikelnya beberapa `import` dan satu kurung kurawal hilang. Keduanya sudah dilengkapi di kode ini.

### Tiga pengembangan
1. **Pipeline lurus (`LinearPipelineExample`):** greeter → processor → responder, dengan masukan nama "Reza" dan topik "Stateful Multi-Agent Systems di JVM". Memperlihatkan dasar `StateGraph`, state bersama, dan log tiap agen yang digabung ke satu daftar (`Channels.appender`). Program mencetak diagram Mermaid graf, jejak log tiap agen, dan hasil akhir.
2. **Supervisor (`SupervisorRoutingExample`):** node `supervisor` membaca tiket dan memilih rute dari kata kunci:
   - mengandung "tagihan", "invoice", atau "pembayaran" menjadi **billing**
   - mengandung "akses", "token", atau "keamanan" menjadi **security**
   - selain itu **technical**

   Lalu salah satu dari `technical_agent`, `billing_agent`, `security_agent` bekerja, dan `synthesizer` merangkum jadi respons akhir. Diuji dengan 3 tiket: server timeout (technical), selisih invoice (billing), akses token asing (security).
3. **Siklus writer dan critic (`CyclicResearchCriticExample`):** planner → researcher → writer ⇄ critic → publisher.
   - `writer` membuat draf. Draf pertama pendek dan belum ada data metrik.
   - `critic` memberi skor: **92** kalau draf memuat "38%" dan "Rekomendasi", selain itu **68**.
   - Conditional edge: kalau skor `>= 85` atau draf sudah 3 kali, lanjut ke `publisher` (approve). Kalau tidak, kembali ke `writer` (revise). Ini yang disebut **siklus**.
   - Hasilnya: draf 1 mendapat 68, direvisi, draf 2 mendapat 92, lalu dipublikasikan.
   - Struktur graf juga diekspor otomatis sebagai diagram **Mermaid** (`compiled.getGraph(MERMAID, ...)`).

### Cara menjalankan
```powershell
cd "...\Tugas 12 - LangGraph4j Multiagent"
.\run.bat
```
`run.bat` memakai classpath `lib\*` (jar LangGraph4j sudah disertakan di folder `lib`). Contoh 3 artikel akan terasa berhenti sekitar 3 detik karena jeda simulasi.

### Hasil (dari slide)
Contoh 2: weather dan calculate dialihkan ke `tool_executor`, chat ke `response_generator`. Tiket diarahkan ke TECHNICAL, BILLING, SECURITY. Writer-critic: skor 68/100, direvisi, 92/100, dipublikasikan.

### Apa pengembangannya
Tiga contoh artikel dilengkapi (import dan kurung kurawal yang hilang). Ditambah supervisor yang membagi tiket ke tiga agen, serta siklus writer dan critic yang saling memperbaiki, plus diagram alur otomatis.

---

## Slide 11. Reinforcement Learning Gridworld (folder: Tugas 13 - Reinforcement Learning Gridworld)

### Soal dan tujuan
Soal dari LMS: mengembangkan contoh program **Q-Learning** dari slide kuliah (*Reinforcement Learning, Q-Learning Java Code*) menjadi **Gridworld 3×4**.

### Konsep dasar
Reinforcement learning adalah belajar lewat percobaan dan hadiah, tanpa diberi tahu jawabannya. Agen berjalan di grid, mendapat **reward** (hadiah atau hukuman), lalu belajar langkah mana yang paling menguntungkan.

**Q-Learning** menyimpan tabel `Q(s, a)`: seberapa bagus melakukan aksi `a` di kotak `s`. Rumus pembaruannya:
```
Q(s,a) = Q(s,a) + alpha × ( R + gamma × maxQ(s') - Q(s,a) )
```
- `alpha = 0.1`: seberapa cepat memperbarui pengetahuan lama,
- `gamma = 0.9`: seberapa penting hadiah di masa depan,
- `R`: hadiah langkah ini,
- `maxQ(s')`: nilai terbaik yang bisa didapat dari kotak berikutnya.

### Dunia grid (3 baris × 4 kolom)
```
 S0(0,0)   S1(0,1)   S2(0,2)   S3(0,3)  GOAL   +1
 S4(1,0)   S5(1,1)   S6(1,2)   S7(1,3)  JEBAKAN -1
           TEMBOK
 S8(2,0)   S9(2,1)   S10(2,2)  S11(2,3)
```
- **Goal** `(0,3)`: reward +1,00, episode selesai.
- **Jebakan** `(1,3)`: reward -1,00, episode selesai.
- **Tembok** `(1,1)`: tidak bisa dilewati.
- **Sembilan kotak putih lainnya**: tiap langkah dapat -0,04 (supaya agen tidak berputar-putar).
- Empat aksi: ATAS, BAWAH, KIRI, KANAN. Gerakannya pasti (tidak acak). Kalau menabrak tepi atau tembok, agen tetap di tempat.

### File dan fungsinya
| File | Fungsi |
|---|---|
| `QlearningGridworld.java` | Dunia grid, pelatihan Q-Learning, policy, simulasi, dan cetak hasil |
| `GridworldPolicyVisualizer.java` | Menggambar peta policy dan nilai Q ke `output/gridworld_optimal_policy.png` |
| `laporan.md` | Laporan yang membandingkan kode dasar slide dengan pengembangannya |

### Cara kerja `QlearningGridworld`
- `init()`: menandai kotak goal, tembok, dan jebakan.
- `stepNextPos`: menghitung posisi berikutnya dari aksi, dengan aturan tabrak tepi atau tembok.
- `rewardAt`: reward kotak tujuan (+1, -1, atau -0,04).
- `run()` (pelatihan): ulangi **25.000 episode**. Tiap episode:
  1. mulai di salah satu dari 9 kotak putih yang dipilih acak,
  2. selama belum sampai goal atau jebakan (maksimal 200 langkah): pilih **aksi acak**, gerak, dapat reward, lalu perbarui `Q` dengan rumus di atas. Di kotak akhir (goal atau jebakan) nilai masa depan dianggap 0.
- `policy(r, c)`: aksi dengan nilai Q terbesar di kotak itu. Kalau seri, urutan pilihnya ATAS, BAWAH, KIRI, KANAN.
- `printResult`: tabel `Q(s,a)` dan `V*(s)` (nilai terbaik tiap kotak).
- `showPolicy`: daftar "dari kotak X pergi ke kotak Y" dan peta ASCII 3×4.
- `simulateAllDropLocations`: agen diturunkan di tiap dari 9 kotak awal dan mengikuti policy sampai selesai. Dicatat langkah dan total reward.

**Catatan penting:** selama latihan agen memilih aksi **secara acak penuh** (bukan "kadang acak kadang terbaik"). Tidak masalah untuk Q-Learning karena ia bisa belajar nilai terbaik dari pengalaman acak. Setelah selesai, barulah tabel Q dipakai untuk memilih aksi terbaik.

### Cara menjalankan
```powershell
cd "...\Tugas 13 - Reinforcement Learning Gridworld"
.\run.bat
```

### Hasil (dari slide)
Semua 9 kotak awal berakhir di **GOAL (+1)**. Contoh lintasan:
- Start (2,0): ATAS, ATAS, KANAN, KANAN, KANAN, total reward +0,84 (empat langkah × -0,04, lalu +1)
- Start (2,1): KANAN, ATAS, ATAS, KANAN, +0,88
- Start (2,3): KIRI, ATAS, ATAS, KANAN, +0,88

Perhatikan start (2,3) yang ada tepat di bawah jebakan: agen belajar belok ke KIRI untuk menghindarinya.

Dari kiri bawah, lewat atas dan lewat kanan nilainya sama, sehingga peta hanya menampilkan satu arah (yang urutannya duluan, yaitu ATAS).

Nilai teoretis yang bisa dicek manual: `Q*(S2, KANAN) = 1.0`, `Q*(S1, KANAN) = -0.04 + 0.9 × 1.0 = 0.86`, `Q*(S0, KANAN) = -0.04 + 0.9 × 0.86 = 0.734`. Angka ini sama dengan V* di gambar peta.

### Apa pengembangannya (kode slide dibandingkan tugas)
| Aspek | Kode dasar di slide kuliah | Pengembangan tugas ini |
|---|---|---|
| Ukuran dunia | 2×3 (6 kotak A..F) | 3×4 (12 kotak S0..S11) |
| Aksi | Tetangga yang ditulis tetap | 4 arah dengan aturan tabrak tembok |
| Reward | Hanya goal (+100), lainnya 0 | Goal +1, jebakan -1, tembok, dan biaya langkah -0,04 |
| Episode | 1.000 | 25.000 |
| Keluaran | Teks `from A goto B` | Tabel Q dan V, peta ASCII, simulasi 9 titik awal, dan gambar PNG |

---

## Praktikum Modul 1 sampai 4 (slide 12 sampai 14) dan kuis/ujian

Bagian ini **bukan kode yang Anda tulis**. Praktikum memakai proyek **Yooreeka** (buku *Algorithms of the Intelligent Web*) yang sudah tersedia dari mata kuliah. Yang Anda kerjakan adalah mengikuti langkah modul, menjalankan skrip, dan mengambil hasilnya. Penjelasan di bawah berasal dari `README.md` folder `Tugas 03 dan 04 - Praktikum 1-4 (Yooreeka)` dan hasil di slide. Kode library Yooreeka-nya tidak saya bedah baris per baris.

| Modul | Isi | Hasil di slide |
|---|---|---|
| 1 | Menyiapkan proyek Yooreeka di Eclipse, library, dan data | Setup berjalan |
| 2 | Deteksi fraud dengan neural network lewat BeanShell. Latih classifier, cek transaksi ID 1 dan 305, evaluasi, lalu uji pengaruh mengganti nama toko menjadi "SOME DUDE" | 1.100 data uji benar semua; setelah nama toko diganti, 1.096 benar |
| 3 | Penilaian kelayakan kredit dengan decision tree | Dari 100.000 data uji, 64.375 benar (sekitar 64,4%) |
| 4 | Tiga cara clustering: K-Means (k=8), ROCK, DBSCAN | Hasil K-Means bisa beda tiap dijalankan karena titik awalnya acak |

Cara menjalankan (dari README folder itu): di Eclipse, klik kanan `RunBeanShell.java` pada package modul, lalu salin perintah dari skrip `scripts/modul2_fraud_nn.bsh`, `modul3_credit_dt.bsh`, atau `modul4_clustering.bsh`. Untuk menjalankan semuanya otomatis: `.\run_all_praktikum.bat` (atau `modul2`, `modul3`, `modul4`).

Kuis Oracle (93,33% dan 100%) dan Final Exam (92%) adalah nilai ujian, bukan program.

---

