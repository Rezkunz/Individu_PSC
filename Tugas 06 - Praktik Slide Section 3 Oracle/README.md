# Tugas 6: Praktik Kode Slide Section 3 Oracle Academy (Binary Tree & Recursion)

Implementasi seluruh latihan kode Java dari slide resmi **Oracle Academy - Artificial Intelligence with Machine Learning in Java (Section 3)**:
- **Lesson 3-1 (`Binary Trees`)**: pembuatan kelas `Node` (`data`, `left`, `right`, konstruktor, getter, dan setter).
- **Lesson 3-2 (`Recursion`)**: `power` iteratif vs rekursif beserta jejak pemanggilan `a` dan `n`, pembuktian `StackOverflowError` pada `power(39676, 89765)`, serta fungsi rekursif `factorial` dan `Fibonacci`.
- **Lesson 3-3 (`Tree Traversal`)**: traversal rekursif (`printPreorder`, `printPostorder`, `printInorder`), visualisasi diagram pohon `print()`, kelas `NodeDriver`, kelas pembungkus `BTree` (`search`, `countNodes`, `isEmpty`, `currentNode`), dan kelas `TreeDriver`.

## Daftar Kelas (Siap Screenshot di Eclipse untuk Upload LMS)

| File | Acuan Slide Oracle | Keterangan |
| :--- | :--- | :--- |
| `src/oracle/section3/RecursionPractice.java` | Lesson 3-2 (Slide 8-17) | Dapat di-run tersendiri untuk screenshot latihan Recursion. |
| `src/oracle/section3/Node.java` | Lesson 3-1 (Slide 15-19) & 3-3 (Slide 10-19) | Kelas simpul Binary Tree & method traversal/diagram. |
| `src/oracle/section3/NodeDriver.java` | Lesson 3-3 (Slide 13-15 & 20) | Driver pengujian `Node` dengan 7 node sesuai diagram slide. |
| `src/oracle/section3/BTree.java` | Lesson 3-3 (Slide 21-30) | Kelas Binary Tree lengkap dengan `search` dan `countNodes`. |
| `src/oracle/section3/TreeDriver.java` | Lesson 3-3 (Slide 31-35) | Driver pengujian `BTree` sesuai urutan instruksi di slide. |
| `src/oracle/section3/Section3AllDemo.java` | Gabungan 3-1, 3-2, 3-3 | Menjalankan seluruh praktik Section 3 sekaligus dalam satu eksekusi. |

## Cara Menjalankan di Eclipse IDE

1. `File > Import... > General > Existing Projects into Workspace`.
2. Pilih folder `Tugas 06 - Praktik Slide Section 3 Oracle` > **Finish**.
3. Untuk mengambil screenshot masing-masing materi:
   - Klik kanan `RecursionPractice.java` > `Run As > Java Application`
   - Klik kanan `NodeDriver.java` > `Run As > Java Application`
   - Klik kanan `TreeDriver.java` > `Run As > Java Application`
   - Atau jalankan `Section3AllDemo.launch` untuk menjalankan ketiganya sekaligus.
