# Tugas 5: Binary Tree Fleksibel & Tree Traversal

Implementasi struktur data **Binary Tree** dalam Java (siap dijalankan di **Eclipse IDE** maupun terminal) dengan jumlah node fleksibel, empat algoritma *tree traversal*, serta dua mode visualisasi struktur pohon.

## Fitur Utama

1. **Jumlah Node Fleksibel (`N` dinamis)**:
   - **Mode Level-Order (Complete Binary Tree)**: menyisipkan `N` node berapa pun secara bertingkat dari kiri ke kanan menggunakan `Queue`.
   - **Mode Binary Search Tree (BST)**: menyisipkan `N` node mengikuti aturan nilai kiri `<` induk dan kanan `>=` induk.
   - **Mode Susun Manual (Custom Parent-Child)**: menentukan sendiri nilai `Root` serta posisi anak kiri (`L`) atau kanan (`R`) untuk setiap node baru.
2. **Algoritma Tree Traversal**:
   - `Pre-Order` (`Root -> Left -> Right`)
   - `In-Order` (`Left -> Root -> Right`)
   - `Post-Order` (`Left -> Right -> Root`)
   - `Level-Order / BFS` (per tingkat dari akar ke daun)
3. **Visualisasi Struktur Pohon**:
   - Diagram vertikal (*Top-Down Pyramid*) lengkap dengan garis cabang `/` dan `\`.
   - Diagram horizontal dengan label `[ROOT]`, `[L]`, dan `[R]` yang tetap rapi untuk ukuran node besar.

## Struktur File

- `src/tree/TreeNode.java`: kelas simpul (`data`, `left`, `right`).
- `src/tree/FlexibleBinaryTree.java`: operasi insert fleksibel, hitung jumlah node & tinggi pohon, 4 algoritma traversal, dan pencetak diagram pohon.
- `src/tree/FlexibleBinaryTreeApp.java`: program utama berisi 2 skenario demo otomatis (`N = 6` dan `N = 11`) diikuti menu interaktif di Console.
- `FlexibleBinaryTreeApp.launch`: konfigurasi Run langsung di Eclipse IDE.
- `run.bat`: skrip kompilasi dan eksekusi cepat di Windows.

## Cara Menjalankan

### Di Eclipse IDE
1. `File > Import... > General > Existing Projects into Workspace`.
2. Pilih folder `Tugas 05 - Binary Tree Fleksibel`, lalu klik **Finish**.
3. Klik kanan `FlexibleBinaryTreeApp.java` (atau `FlexibleBinaryTreeApp.launch`) > `Run As > Java Application`.

### Di Terminal (PowerShell / CMD)
```powershell
.\run.bat
# Atau hanya menjalankan demo otomatis tanpa input interaktif:
.\run.bat --demo
```
