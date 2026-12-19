# Perhitungan Manual Algoritma ID3 (Langkah demi Langkah)

Dokumen ini menyajikan perhitungan **manual penuh** pembentukan pohon keputusan **ID3 (Iterative Dichotomiser 3)** menggunakan rumus *Shannon Entropy* dan *Information Gain* untuk dua studi kasus:
1. **Studi Kasus 1**: *Play Outdoor Sport* (`14` data, `4` atribut, `2` kelas target `Yes`/`No` dari Slide Oracle Academy 4-3, termasuk penyelesaian lengkap cabang `Outlook = Rain`).
2. **Studi Kasus 2**: *Credit Risk Evaluation* (`14` data, `4` atribut, `3` kelas target `high`/`moderate`/`low`).

Seluruh angka pada perhitungan manual ini dapat diverifikasi langsung menggunakan program Java Eclipse pada folder ini (`src/id3/ID3EclipseApp.java`).

---

## Rumus Dasar ID3

1. **Shannon Entropy** pada himpunan data $S$ dengan $c$ kelas target:
   $$\text{Entropy}(S) = -\sum_{i=1}^{c} p_i \log_2(p_i)$$
   dengan $p_i = \frac{|S_i|}{|S|}$ adalah proporsi kelas ke-$i$, serta ketentuan $0 \cdot \log_2(0) = 0$.

2. **Information Gain** untuk atribut $A$ yang memiliki himpunan nilai $\text{Values}(A)$:
   $$\text{Gain}(S, A) = \text{Entropy}(S) - \sum_{v \in \text{Values}(A)} \frac{|S_v|}{|S|} \cdot \text{Entropy}(S_v)$$

Atribut dengan nilai $\text{Gain}(S, A)$ **paling besar** dipilih sebagai simpul keputusan pada tingkat tersebut.

---

## Studi Kasus 1: Play Outdoor Sport (14 Data, 2 Kelas)

### A. Tabel Data Awal

| No | Outlook | Temperature | Humidity | Wind | Play |
| :-: | :--- | :--- | :--- | :--- | :---: |
| 1 | Sunny | Hot | High | Weak | No |
| 2 | Sunny | Hot | High | Strong | No |
| 3 | Overcast | Hot | High | Weak | Yes |
| 4 | Rain | Mild | High | Weak | Yes |
| 5 | Rain | Cold | Normal | Weak | Yes |
| 6 | Rain | Cold | Normal | Strong | No |
| 7 | Overcast | Cold | Normal | Strong | Yes |
| 8 | Sunny | Mild | High | Weak | No |
| 9 | Sunny | Cold | Normal | Weak | Yes |
| 10 | Rain | Mild | Normal | Weak | Yes |
| 11 | Sunny | Mild | Normal | Strong | Yes |
| 12 | Overcast | Mild | High | Strong | Yes |
| 13 | Overcast | Hot | Normal | Weak | Yes |
| 14 | Rain | Mild | High | Strong | No |

---

### B. Iterasi 1: Menentukan Simpul Akar (Root Node)

Pada seluruh dataset $S$ ($|S| = 14$), terdapat **9 `Yes`** dan **5 `No`**:

$$\text{Entropy}(S) = -\left(\frac{9}{14}\right)\log_2\left(\frac{9}{14}\right) - \left(\frac{5}{14}\right)\log_2\left(\frac{5}{14}\right)$$
$$\text{Entropy}(S) = -(0.6429)(-0.6374) - (0.3571)(-1.4854) = 0.4098 + 0.5305 = \mathbf{0.9403}$$

#### 1. Menghitung Gain Atribut `Outlook`
- `Sunny` ($5$ data: $2\text{ Yes}, 3\text{ No}$):
  $$\text{Entropy}(S_{\text{Sunny}}) = -\frac{2}{5}\log_2\left(\frac{2}{5}\right) - \frac{3}{5}\log_2\left(\frac{3}{5}\right) = 0.5288 + 0.4422 = 0.9710$$
- `Overcast` ($4$ data: $4\text{ Yes}, 0\text{ No}$):
  $$\text{Entropy}(S_{\text{Overcast}}) = -\frac{4}{4}\log_2(1) - 0 = 0.0000$$
- `Rain` ($5$ data: $3\text{ Yes}, 2\text{ No}$):
  $$\text{Entropy}(S_{\text{Rain}}) = -\frac{3}{5}\log_2\left(\frac{3}{5}\right) - \frac{2}{5}\log_2\left(\frac{2}{5}\right) = 0.4422 + 0.5288 = 0.9710$$
- **Information Gain**:
  $$\text{Gain}(S, \text{Outlook}) = 0.9403 - \left[\frac{5}{14}(0.9710) + \frac{4}{14}(0.0000) + \frac{5}{14}(0.9710)\right] = 0.9403 - 0.6935 = \mathbf{0.2467}$$

#### 2. Menghitung Gain Atribut `Temperature`
- `Hot` ($4$ data: $2\text{ Yes}, 2\text{ No}$): $\text{Entropy}(S_{\text{Hot}}) = -0.5(-1) - 0.5(-1) = 1.0000$
- `Mild` ($6$ data: $4\text{ Yes}, 2\text{ No}$): $\text{Entropy}(S_{\text{Mild}}) = -\frac{4}{6}\log_2\left(\frac{4}{6}\right) - \frac{2}{6}\log_2\left(\frac{2}{6}\right) = 0.3900 + 0.5283 = 0.9183$
- `Cold` ($4$ data: $3\text{ Yes}, 1\text{ No}$): $\text{Entropy}(S_{\text{Cold}}) = -\frac{3}{4}\log_2\left(\frac{3}{4}\right) - \frac{1}{4}\log_2\left(\frac{1}{4}\right) = 0.3113 + 0.5000 = 0.8113$
- **Information Gain**:
  $$\text{Gain}(S, \text{Temperature}) = 0.9403 - \left[\frac{4}{14}(1.0000) + \frac{6}{14}(0.9183) + \frac{4}{14}(0.8113)\right] = 0.9403 - 0.9111 = \mathbf{0.0292}$$

#### 3. Menghitung Gain Atribut `Humidity`
- `High` ($7$ data: $3\text{ Yes}, 4\text{ No}$): $\text{Entropy}(S_{\text{High}}) = -\frac{3}{7}\log_2\left(\frac{3}{7}\right) - \frac{4}{7}\log_2\left(\frac{4}{7}\right) = 0.5239 + 0.4613 = 0.9852$
- `Normal` ($7$ data: $6\text{ Yes}, 1\text{ No}$): $\text{Entropy}(S_{\text{Normal}}) = -\frac{6}{7}\log_2\left(\frac{6}{7}\right) - \frac{1}{7}\log_2\left(\frac{1}{7}\right) = 0.1907 + 0.4011 = 0.5917$
- **Information Gain**:
  $$\text{Gain}(S, \text{Humidity}) = 0.9403 - \left[\frac{7}{14}(0.9852) + \frac{7}{14}(0.5917)\right] = 0.9403 - 0.7885 = \mathbf{0.1518}$$

#### 4. Menghitung Gain Atribut `Wind`
- `Weak` ($8$ data: $6\text{ Yes}, 2\text{ No}$): $\text{Entropy}(S_{\text{Weak}}) = -\frac{6}{8}\log_2(0.75) - \frac{2}{8}\log_2(0.25) = 0.8113$
- `Strong` ($6$ data: $3\text{ Yes}, 3\text{ No}$): $\text{Entropy}(S_{\text{Strong}}) = 1.0000$
- **Information Gain**:
  $$\text{Gain}(S, \text{Wind}) = 0.9403 - \left[\frac{8}{14}(0.8113) + \frac{6}{14}(1.0000)\right] = 0.9403 - 0.8922 = \mathbf{0.0481}$$

#### Keputusan Iterasi 1
| Atribut | Information Gain | Status |
| :--- | :---: | :--- |
| **`Outlook`** | **0.2467** | **Terpilih sebagai ROOT** |
| `Humidity` | 0.1518 | - |
| `Wind` | 0.0481 | - |
| `Temperature` | 0.0292 | - |

---

### C. Iterasi 2: Memecah Tiga Cabang dari `Outlook`

#### 1. Cabang `Outlook = Overcast` (Data #3, #7, #12, #13)
Keempat baris semuanya bernilai `Play = Yes` ($4\text{ Yes}, 0\text{ No} \rightarrow \text{Entropy} = 0$).  
Maka cabang `Outlook = Overcast` langsung berhenti menjadi **Simpul Daun `Yes`**.

#### 2. Cabang `Outlook = Sunny` (Data #1, #2, #8, #9, #11)
Terdapat $5$ baris dengan distribusi $2\text{ Yes}$ (#9, #11) dan $3\text{ No}$ (#1, #2, #8), sehingga $\text{Entropy}(S_{\text{Sunny}}) = 0.9710$.  
Atribut yang tersisa: `Temperature`, `Humidity`, `Wind`.

- **`Temperature`**:
  - `Hot` (#1, #2 $\rightarrow 0\text{ Yes}, 2\text{ No}$): $\text{Entropy} = 0$
  - `Mild` (#8, #11 $\rightarrow 1\text{ Yes}, 1\text{ No}$): $\text{Entropy} = 1.0000$
  - `Cold` (#9 $\rightarrow 1\text{ Yes}, 0\text{ No}$): $\text{Entropy} = 0$
  - $\text{Gain}(S_{\text{Sunny}}, \text{Temperature}) = 0.9710 - \left[\frac{2}{5}(0) + \frac{2}{5}(1.0000) + \frac{1}{5}(0)\right] = 0.5710$
- **`Humidity`**:
  - `High` (#1, #2, #8 $\rightarrow 0\text{ Yes}, 3\text{ No}$): $\text{Entropy} = 0$
  - `Normal` (#9, #11 $\rightarrow 2\text{ Yes}, 0\text{ No}$): $\text{Entropy} = 0$
  - $\text{Gain}(S_{\text{Sunny}}, \text{Humidity}) = 0.9710 - \left[\frac{3}{5}(0) + \frac{2}{5}(0)\right] = \mathbf{0.9710}$
- **`Wind`**:
  - `Weak` (#1, #8, #9 $\rightarrow 1\text{ Yes}, 2\text{ No}$): $\text{Entropy} = 0.9183$
  - `Strong` (#2, #11 $\rightarrow 1\text{ Yes}, 1\text{ No}$): $\text{Entropy} = 1.0000$
  - $\text{Gain}(S_{\text{Sunny}}, \text{Wind}) = 0.9710 - \left[\frac{3}{5}(0.9183) + \frac{2}{5}(1.0000)\right] = 0.9710 - 0.9510 = 0.0200$

**Keputusan Cabang `Sunny`**: Pilih **`Humidity`** ($\text{Gain} = 0.9710$):
- `Humidity = High` ($0\text{ Yes}, 3\text{ No}$) $\rightarrow$ **Daun `No`**
- `Humidity = Normal` ($2\text{ Yes}, 0\text{ No}$) $\rightarrow$ **Daun `Yes`**

#### 3. Cabang `Outlook = Rain` (Data #4, #5, #6, #10, #14)
Terdapat $5$ baris dengan distribusi $3\text{ Yes}$ (#4, #5, #10) dan $2\text{ No}$ (#6, #14), sehingga $\text{Entropy}(S_{\text{Rain}}) = 0.9710$.  
Atribut yang tersisa: `Temperature`, `Humidity`, `Wind`.

- **`Temperature`**:
  - `Mild` (#4, #10, #14 $\rightarrow 2\text{ Yes}, 1\text{ No}$): $\text{Entropy} = 0.9183$
  - `Cold` (#5, #6 $\rightarrow 1\text{ Yes}, 1\text{ No}$): $\text{Entropy} = 1.0000$
  - $\text{Gain}(S_{\text{Rain}}, \text{Temperature}) = 0.9710 - \left[\frac{3}{5}(0.9183) + \frac{2}{5}(1.0000)\right] = 0.0200$
- **`Humidity`**:
  - `High` (#4, #14 $\rightarrow 1\text{ Yes}, 1\text{ No}$): $\text{Entropy} = 1.0000$
  - `Normal` (#5, #6, #10 $\rightarrow 2\text{ Yes}, 1\text{ No}$): $\text{Entropy} = 0.9183$
  - $\text{Gain}(S_{\text{Rain}}, \text{Humidity}) = 0.9710 - \left[\frac{2}{5}(1.0000) + \frac{3}{5}(0.9183)\right] = 0.0200$
- **`Wind`**:
  - `Weak` (#4, #5, #10 $\rightarrow 3\text{ Yes}, 0\text{ No}$): $\text{Entropy} = 0$
  - `Strong` (#6, #14 $\rightarrow 0\text{ Yes}, 2\text{ No}$): $\text{Entropy} = 0$
  - $\text{Gain}(S_{\text{Rain}}, \text{Wind}) = 0.9710 - \left[\frac{3}{5}(0) + \frac{2}{5}(0)\right] = \mathbf{0.9710}$

**Keputusan Cabang `Rain`**: Pilih **`Wind`** ($\text{Gain} = 0.9710$):
- `Wind = Weak` ($3\text{ Yes}, 0\text{ No}$) $\rightarrow$ **Daun `Yes`**
- `Wind = Strong` ($0\text{ Yes}, 2\text{ No}$) $\rightarrow$ **Daun `No`**

### D. Pohon Keputusan Akhir (Play Outdoor Sport)

```text
\-- [ROOT: Outlook]
    |-- Outlook = Sunny
    |   \-- Humidity
    |       |-- Humidity = High
    |       |   \-- => No
    |       \-- Humidity = Normal
    |           \-- => Yes
    |-- Outlook = Overcast
    |   \-- => Yes
    \-- Outlook = Rain
        \-- Wind
            |-- Wind = Weak
            |   \-- => Yes
            \-- Wind = Strong
                \-- => No
```

---

## Studi Kasus 2: Credit Risk Evaluation (14 Data, 3 Kelas Target)

### A. Distribusi Awal & Entropy Akar ($|S| = 14$)
Dari `data/credit_risk.csv`, kelas target `Risk` memiliki 3 nilai:
- `high`: 6 baris (#1, #2, #4, #7, #11, #14)
- `moderate`: 3 baris (#3, #8, #12)
- `low`: 5 baris (#5, #6, #9, #10, #13)

$$\text{Entropy}(S) = -\frac{6}{14}\log_2\left(\frac{6}{14}\right) - \frac{3}{14}\log_2\left(\frac{3}{14}\right) - \frac{5}{14}\log_2\left(\frac{5}{14}\right)$$
$$\text{Entropy}(S) = 0.5239 + 0.4763 + 0.5305 = \mathbf{1.5306}$$

### B. Ringkasan Gain Iterasi 1 (Pemilihan Root)

1. **`Income`**:
   - `$0 to $15k` ($4$ data: $4\text{ high}, 0\text{ mod}, 0\text{ low}$) $\rightarrow \text{Entropy} = 0.0000$
   - `$15 to $35k` ($4$ data: $2\text{ high}, 2\text{ mod}, 0\text{ low}$) $\rightarrow \text{Entropy} = 1.0000$
   - `over $35k` ($6$ data: $0\text{ high}, 1\text{ mod}, 5\text{ low}$) $\rightarrow \text{Entropy} = -\frac{1}{6}\log_2\left(\frac{1}{6}\right) - \frac{5}{6}\log_2\left(\frac{5}{6}\right) = 0.6500$
   - $\text{Gain}(S, \text{Income}) = 1.5306 - \left[\frac{4}{14}(0) + \frac{4}{14}(1.0000) + \frac{6}{14}(0.6500)\right] = 1.5306 - 0.5643 = \mathbf{0.9663}$

2. **`Credit History`**:
   - `bad` ($4$ data: $3\text{ high}, 1\text{ mod}, 0\text{ low}$) $\rightarrow \text{Entropy} = 0.8113$
   - `unknown` ($5$ data: $2\text{ high}, 1\text{ mod}, 2\text{ low}$) $\rightarrow \text{Entropy} = 1.5219$
   - `good` ($5$ data: $1\text{ high}, 1\text{ mod}, 3\text{ low}$) $\rightarrow \text{Entropy} = 1.3710$
   - $\text{Gain}(S, \text{Credit History}) = 1.5306 - \left[\frac{4}{14}(0.8113) + \frac{5}{14}(1.5219) + \frac{5}{14}(1.3710)\right] = 1.5306 - 1.2650 = \mathbf{0.2657}$

3. **`Collateral`**:
   - `none` ($11$ data: $6\text{ high}, 2\text{ mod}, 3\text{ low}$) $\rightarrow \text{Entropy} = 1.4949$
   - `adequate` ($3$ data: $0\text{ high}, 1\text{ mod}, 2\text{ low}$) $\rightarrow \text{Entropy} = 0.9183$
   - $\text{Gain}(S, \text{Collateral}) = 1.5306 - \left[\frac{11}{14}(1.4949) + \frac{3}{14}(0.9183)\right] = 1.5306 - 1.3713 = \mathbf{0.1593}$ *(catatan: pada beberapa versi ejaan data dengan variasi baris, tetap jauh di bawah `Income`)*

4. **`Debt`**:
   - `high` ($7$ data: $4\text{ high}, 1\text{ mod}, 2\text{ low}$) $\rightarrow \text{Entropy} = 1.3788$
   - `low` ($7$ data: $2\text{ high}, 2\text{ mod}, 3\text{ low}$) $\rightarrow \text{Entropy} = 1.5567$
   - $\text{Gain}(S, \text{Debt}) = 1.5306 - \left[\frac{7}{14}(1.3788) + \frac{7}{14}(1.5567)\right] = 1.5306 - 1.4677 = \mathbf{0.0629}$

**Akar Terpilih**: **`Income`** ($\text{Gain} = 0.9663$).

### C. Pemecahan Cabang di Bawah `Income`

1. **`Income = $0 to $15k`** ($4\text{ high}$) $\rightarrow$ murni 1 kelas $\rightarrow$ **Daun `high`**.
2. **`Income = $15 to $35k`** (Data #2, #3, #12, #14: $2\text{ high}, 2\text{ moderate}$, $\text{Entropy} = 1.0000$):
   - $\text{Gain}(\text{Credit History}) = 1.0000 - \left[\frac{2}{4}(1.0000) + \frac{1}{4}(0) + \frac{1}{4}(0)\right] = \mathbf{0.5000}$
   - $\text{Gain}(\text{Debt}) = 1.0000 - \left[\frac{3}{4}(0.9183) + \frac{1}{4}(0)\right] = 0.3113$
   - $\text{Gain}(\text{Collateral}) = 1.0000 - 1.0000 = 0.0000$
   - Pilih **`Credit History`**:
     - `bad` (#14) $\rightarrow$ **Daun `high`**
     - `good` (#12) $\rightarrow$ **Daun `moderate`**
     - `unknown` (#2 `Debt=high -> high`, #3 `Debt=low -> moderate`) $\rightarrow$ pilih **`Debt`** ($\text{Gain} = 1.0000$):
       - `Debt = high` $\rightarrow$ **Daun `high`**
       - `Debt = low` $\rightarrow$ **Daun `moderate`**
3. **`Income = over $35k`** (Data #5, #6, #8, #9, #10, #13: $5\text{ low}, 1\text{ moderate}$, $\text{Entropy} = 0.6500$):
   - $\text{Gain}(\text{Credit History}) = 0.6500 - 0 = \mathbf{0.6500}$ (`unknown` $\rightarrow$ `low`, `bad` $\rightarrow$ `moderate`, `good` $\rightarrow$ `low`)
   - $\text{Gain}(\text{Collateral}) = 0.6500 - \frac{3}{6}(0.9183) = 0.1909$
   - $\text{Gain}(\text{Debt}) = 0.6500 - \frac{4}{6}(0.8113) = 0.1091$
   - Pilih **`Credit History`** $\rightarrow$ ketiga cabangnya langsung murni (`Entropy = 0`).

### D. Pohon Keputusan Akhir (Credit Risk)

```text
\-- [ROOT: Income]
    |-- Income = $0 to $15k
    |   \-- => high
    |-- Income = $15 to $35k
    |   \-- Credit History
    |       |-- Credit History = unknown
    |       |   \-- Debt
    |       |       |-- Debt = high
    |       |       |   \-- => high
    |       |       \-- Debt = low
    |       |           \-- => moderate
    |       |-- Credit History = good
    |       |   \-- => moderate
    |       \-- Credit History = bad
    |           \-- => high
    \-- Income = over $35k
        \-- Credit History
            |-- Credit History = unknown
            |   \-- => low
            |-- Credit History = bad
            |   \-- => moderate
            \-- Credit History = good
                \-- => low
```
