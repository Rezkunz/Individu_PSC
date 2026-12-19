# Tugas Individu: Pahami Yes/No Game Demo & Penjelasan Kode Program (`YesNoGameSolution`)

Dokumen ini memuat panduan menjalankan aplikasi **Yes/No Game** dari Oracle Academy Section 3-4 beserta penjelasan lengkap **setiap kelas, setiap method, dan alur baris demi baris** dari kode solusi `YesNoGameSolution.zip`.

---

## 1. Gambaran Umum Cara Kerja Aplikasi

Aplikasi **Yes/No Game** menebak hewan yang dipikirkan pengguna menggunakan struktur data **Binary Decision Tree** (pohon keputusan biner) yang dapat **belajar secara dinamis**:
- **Simpul Internal (Pertanyaan)**: memiliki atribut `isQuestion = true` dan menyimpan kalimat pertanyaan pembeda (misal `"Is it a mammal"`). Jawaban `'y'` mengarah ke cabang kanan (`yes`), sedangkan jawaban `'n'` mengarah ke cabang kiri (`no`).
- **Simpul Daun / Leaf (Tebakan Hewan)**: memiliki atribut `isQuestion = false` dan menyimpan nama hewan (misal `"dog"` atau `"fish"`).
- **Mekanisme Belajar (Learning)**: apabila tebakan komputer pada simpul daun salah (`'n'`), program meminta pengguna menyebutkan hewan yang dipikirkan, pertanyaan pembeda baru, serta apakah jawaban untuk hewan baru tersebut `'y'` atau `'n'`. Simpul daun lama kemudian digantikan oleh simpul pertanyaan baru yang memiliki dua anak: hewan baru dan hewan lama.
- **Serialisasi (`Serializable`)**: pohon pengetahuan dapat disimpan ke berkas biner `game.ser` dan dimuat kembali (termasuk basis pengetahuan bawaan `Animal.ser`).

---

## 2. Penjelasan Kelas `Question.java` (Representasi Node Pohon)

`Question.java` merepresentasikan **satu simpul (node)** pada pohon keputusan biner.

| Baris / Deklarasi | Penjelasan Maksud Kode |
| :--- | :--- |
| `import java.io.Serializable;` | Mengimpor antarmuka `Serializable` agar objek simpul beserta seluruh cabangnya dapat disimpan ke file `.ser` di disk. |
| `public class Question implements Serializable` | Mendefinisikan kelas `Question` yang mendukung serialisasi objek Java. |
| `int key;` | Variabel penanda numerik simpul (disiapkan untuk identifikasi node). |
| `String question;` | Menyimpan teks: berisi **kalimat pertanyaan** bila node adalah cabang, atau **nama hewan** bila node adalah daun (*leaf*). |
| `public boolean isQuestion = true;` | Penanda jenis node: `true` berarti node pertanyaan (internal node), `false` berarti node jawaban/tebakan akhir (leaf node). Default bernilai `true`. |
| `Question parent;` | Referensi penunjuk balik ke simpul induk (*parent node*), diperlukan saat menyisipkan pertanyaan baru menggantikan daun yang salah tebak. |
| `Boolean parentYesResponse;` | Menyimpan informasi apakah node ini terhubung dari cabang `yes` (`true`) atau cabang `no` (`false`) milik induknya (`parent`). |
| `Question no; //left` | Referensi ke anak kiri (*left child*) yang ditelusuri jika pemain menjawab `'n'` (Tidak). |
| `Question yes; //right` | Referensi ke anak kanan (*right child*) yang ditelusuri jika pemain menjawab `'y'` (Ya). |

---

## 3. Penjelasan Kelas `Questions.java` (Struktur & Operasi Binary Decision Tree)

`Questions.java` bertindak sebagai pengelola pohon keputusan biner (serupa dengan kelas `BTree`), mengatur penelusuran pertanyaan, penambahan pengetahuan baru, pencetakan pohon, serta penyimpanan/pemuatan file `.ser`.

### A. Atribut Kelas (`Baris 12-22`)
- `private static final long serialVersionUID = 1L;`: nomor versi serialisasi agar pembacaan ulang file `.ser` konsisten di berbagai sesi JVM.
- `static String path = "";`: menyimpan lokasi path file serialisasi (`game.ser` atau `Animal.ser`).
- `Question firstQuestion;`: referensi ke **akar pohon (`root`)**, yaitu pertanyaan pertama yang selalu ditanyakan di awal permainan.
- `Question currentQuestion;`: pointer penunjuk posisi node yang sedang aktif saat pemain menjawab pertanyaan demi pertanyaan.
- `int noOfQuestions = 0;`: penghitung jumlah pertanyaan.

### B. Penjelasan Tiap Method pada `Questions.java`

1. **`getCurrentQuestion()` (`Baris 24-26`)**
   - Mengembalikan objek `Question` yang sedang ditunjuk saat ini (`currentQuestion`).

2. **`startGame()` (`Baris 28-30`)**
   - Mengatur ulang posisi permainan kembali ke akar pohon (`currentQuestion = firstQuestion;`), dipanggil setiap kali satu ronde selesai atau setelah memuat file `.ser`.

3. **`isQuestionAnswer()` (`Baris 32-34`)**
   - Mengembalikan `!currentQuestion.isQuestion`: bernilai `true` apabila posisi saat ini sudah mencapai simpul daun (tebakan jawaban akhir).

4. **`isEmpty()` (`Baris 36-38`)**
   - Mengecek apakah pohon masih kosong (`firstQuestion == null`).

5. **`ask()` (`Baris 40-42`)**
   - Mengambil string teks pertanyaan dari node aktif (`currentQuestion.question`) untuk ditampilkan ke pemain.

6. **`nextQuestion(boolean isYes)` (`Baris 44-52`)**
   - Menggerakkan pointer `currentQuestion` turun satu tingkat di dalam pohon:
     - Jika `isYes == true`, pindah ke cabang kanan (`currentQuestion = currentQuestion.yes`).
     - Jika `isYes == false`, pindah ke cabang kiri (`currentQuestion = currentQuestion.no`).
   - Mengembalikan node `currentQuestion` yang baru.

7. **`addNewQuestion(String question, String answer, Boolean isYes)` (`Baris 55-95`) — *Inti Proses Belajar (Learning)***
   - Dipanggil ketika komputer gagal menebak hewan pada simpul daun `currentQuestion`.
   - **Langkah 1 (`Baris 60-64`)**: Membuat simpul pertanyaan baru `newQuestion` dengan `isQuestion = true`, mengisi teks pertanyaan baru, lalu menyalin `parent` dan `parentYesResponse` dari simpul daun lama (`currentQuestion`) karena `newQuestion` akan menggantikan posisi `currentQuestion` di bawah induknya.
   - **Langkah 2 (`Baris 66-69`)**: Membuat simpul daun baru `newAnswer` dengan `isQuestion = false`, mengisi nama hewan baru (`answer`), dan menetapkan induknya ke `newQuestion`.
   - **Langkah 3 (`Baris 71-85`)**: Menghubungkan cabang `yes` dan `no` pada `newQuestion`:
     - Jika jawaban untuk hewan baru adalah **Ya (`isYes == true`)**: `newQuestion.yes = newAnswer`, sedangkan hewan lama digeser ke cabang Tidak (`newQuestion.no = currentQuestion`). Atribut `parentYesResponse` dan `currentQuestion.parent` ikut diperbarui.
     - Jika jawaban untuk hewan baru adalah **Tidak (`isYes == false`)**: `newQuestion.no = newAnswer`, sedangkan hewan lama digeser ke cabang Ya (`newQuestion.yes = currentQuestion`).
   - **Langkah 4 (`Baris 87-92`)**: Menyambungkan induk lama (`newQuestion.parent`) ke `newQuestion`:
     - Jika sebelumnya berada di cabang `yes` milik induk (`parentYesResponse == true`), maka `newQuestion.parent.yes = newQuestion`.
     - Jika sebelumnya berada di cabang `no`, maka `newQuestion.parent.no = newQuestion`.

8. **`displayTree(Question root)` (`Baris 98-104`)**
   - Melakukan **In-Order Traversal** secara rekursif (`root.no` -> cetak `root.question` -> `root.yes`) dalam satu baris teks.

9. **`printBinaryTree(Question root, int level)` (`Baris 106-119`)**
   - Mencetak visualisasi struktur pohon secara rekursif dalam bentuk diagram berindentasi ke konsol:
     - Base case: berhenti jika `root == null`.
     - Memanggil rekursi ke cabang kanan (`root.yes`) terlebih dahulu dengan `level + 1` (sehingga cabang `'y'` tercetak di bagian atas).
     - Mencetak indentasi `|\t` sesuai kedalaman `level` diikuti `|-------` dan isi `root.question` (atau langsung mencetak `root.question` tanpa garis jika `level == 0` / root).
     - Memanggil rekursi ke cabang kiri (`root.no`) dengan `level + 1` (sehingga cabang `'n'` tercetak di bagian bawah).

10. **`getPath()` (`Baris 121-132`)**
    - Mendeteksi direktori tempat aplikasi dijalankan menggunakan `Game.class.getProtectionDomain().getCodeSource()`, lalu mengambil folder induknya (`getParentFile().getPath()`). Di Eclipse, lokasi `.class` ada di folder `bin`, sehingga folder induknya adalah root project `YesNoGameSolution` tempat file `game.ser` dan `Animal.ser` berada.

11. **`saveGame(Questions game)` (`Baris 134-141`)**
    - Menyimpan seluruh objek pohon `Questions` ke berkas `game.ser` menggunakan `FileOutputStream` dan `ObjectOutputStream.writeObject(game)` agar pengetahuan baru yang dipelajari tidak hilang saat aplikasi ditutup.

12. **`loadGame()` (`Baris 143-151`) & `loadAnimalGame()` (`Baris 153-161`)**
    - Membaca kembali objek `Questions` yang tersimpan pada file `game.ser` (`loadGame`) atau dataset hewan bawaan Oracle `Animal.ser` (`loadAnimalGame`) menggunakan `FileInputStream` dan `ObjectInputStream.readObject()`.

13. **`addFirstQuestion(String question, String yesAnswer, String noAnswer)` (`Baris 168-192`)**
    - Menginisialisasi pohon awal dengan 3 node ketika permainan baru dimulai:
      - 1 akar pertanyaan (`newQuestion`, misal `"Is it a mammal"`),
      - 1 daun jawaban Ya di kanan (`newYesAnswer`, misal `"dog"`),
      - 1 daun jawaban Tidak di kiri (`newNoAnswer`, misal `"fish"`),
      - lalu menetapkan `firstQuestion` dan `currentQuestion` ke `newQuestion`.

14. **`askQuestion()` (`Baris 194-199`)**
    - Kerangka method kosong (*stub*) sisa perancangan awal yang tidak dipanggil oleh `Game.java`.

---

## 4. Penjelasan Kelas `Game.java` (Driver Utama & Antarmuka Konsol)

`Game.java` mengatur interaksi pengguna melalui terminal/konsol, menu perintah, dan siklus permainan.

### Penjelasan Tiap Method pada `Game.java`

1. **`static Scanner scanner = new Scanner(System.in);` (`Baris 8`)**
   - Objek `Scanner` global untuk membaca input karakter maupun kalimat dari keyboard pengguna.

2. **`getResponse()` (`Baris 10-16`)**
   - Menampilkan instruksi `"Input 'y' or 'n'"`, mengambil tepat 1 karakter (`scanner.next(".").charAt(0)`), lalu memanggil `scanner.nextLine()` untuk membuang karakter *newline* (`Enter`) yang tersisa di buffer agar pembacaan `nextLine()` berikutnya tidak terlewat.

3. **`clearScreen()` (`Baris 20-30`)**
   - Membersihkan layar konsol Windows dengan menjalankan perintah `cmd /c cls` melalui `ProcessBuilder`.

4. **`displayMenu()` (`Baris 32-39`)**
   - Menampilkan pilihan menu kontrol permainan:
     - `x`: keluar dari program (*eXit*)
     - `s`: simpan pohon saat ini ke `game.ser` (*Save*)
     - `l`: muat pohon dari `game.ser` (*Load*)
     - `a`: muat pohon hewan bawaan dari `Animal.ser` (*Load Animal Questions*)
     - `d`: tampilkan struktur pohon biner ke layar (*Display Tree*)
     - Tombol lain apa saja: lanjut bermain menebak hewan.

5. **`main(String[] args)` (`Baris 43-105`) — *Siklus Utama Permainan***
   - **`Baris 45-46`**: Membuat objek `Questions game = new Questions()` dan mengisi pengetahuan awal `"Is it a mammal"` -> Ya: `"dog"`, Tidak: `"fish"`.
   - **`Baris 47-49`**: Membersihkan layar, menampilkan menu awal, dan membaca 1 karakter perintah `input`.
   - **`Baris 51-101` (`do ... while (input != 'x')`)**:
     - Jika `input == 'l'`: memanggil `Questions.loadGame()`, mereset ke akar (`startGame()`), menampilkan menu, dan membaca input berikutnya.
     - Jika `input == 's'`: menyimpan pohon ke `game.ser` dengan `Questions.saveGame(game)`, mereset ke akar, dan menampilkan menu.
     - Jika `input == 'd'`: mencetak diagram struktur pohon keputusan melalui `Questions.printBinaryTree(game.firstQuestion, 0)`.
     - Jika `input == 'a'`: memuat pohon hewan siap pakai dari `Animal.ser` melalui `Questions.loadAnimalGame()`.
     - **Blok `else` (`Baris 75-99`, saat sedang bermain)**:
       - Jika node saat ini **bukan pertanyaan** (`!game.currentQuestion.isQuestion`, artinya sudah sampai di daun tebakan hewan):
         - Komputer menebak: `"Is it a " + game.currentQuestion.question`.
         - Jika pengguna menjawab `'y'`: komputer menang (`"I know everything!!"`), permainan direset ke akar (`game.startGame()`), dan menu ditampilkan.
         - Jika pengguna menjawab `'n'`: komputer kalah dan memanggil `addNewQuestion(game)` untuk belajar hewan baru, lalu kembali ke akar (`game.startGame()`).
       - Jika node saat ini **masih berupa pertanyaan** (`else` pada `Baris 92-97`):
         - Menampilkan pertanyaan `game.ask()`, membaca jawaban `'y'`/`'n'`, lalu berpindah ke cabang anak yang sesuai dengan `game.nextQuestion(input == 'y')`.
   - **`Baris 103-104`**: Saat pengguna memasukkan `'x'`, mencetak `"Game Over"` dan menutup `scanner`.

6. **`addNewQuestion(Questions game)` (`Baris 107-122`)**
   - Mengumpulkan 3 informasi dari pemain saat tebakan komputer meleset:
     1. `newAnswer`: hewan apa yang sebenarnya dipikirkan pemain (`"Tell me what it was"`).
     2. `newQuestion`: pertanyaan Ya/Tidak untuk membedakan hewan baru tersebut (`"What yes or no queston would you ask for a ..."`).
     3. `input`: apakah jawaban atas pertanyaan tersebut untuk hewan baru bernilai `'y'` atau `'n'`.
   - Meneruskan ketiga data tersebut ke `game.addNewQuestion(newQuestion, newAnswer, input == 'y')` untuk memperbarui struktur pohon keputusan.

---

## 5. Cara Menjalankan untuk Mengambil Screenshot Percobaan LMS

### Di Eclipse IDE
1. `File > Import... > General > Existing Projects into Workspace`.
2. Arahkan ke folder `Tugas 06B - Pahami YesNo Game Demo\YesNoGameSolution`, centang project `YesNoGameSolution`, klik **Finish**.
3. Klik kanan `src/Game.java` > `Run As > Java Application`.
4. Contoh skenario uji di Console Eclipse:
   - Ketik `a` lalu Enter (memuat basis pengetahuan hewan `Animal.ser`), kemudian ketik `d` lalu Enter untuk menampilkan diagram pohon keputusan hewan.
   - Ketik `c` (continue) untuk bermain menebak hewan, coba buat komputer salah menebak (`n`), tambahkan hewan baru beserta pertanyaan pembedanya, lalu ketik `d` kembali untuk membuktikan hewan baru telah masuk ke dalam pohon keputusan!
