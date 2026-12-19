package oracle.section3;

/**
 * Implementasi latihan kode dari Slide Oracle Academy Lesson 3-2: Recursion.
 * Mencakup:
 * 1. Non-Recursive Power vs Recursive Power dengan jejak pemanggilan (Slide 8-12)
 * 2. Eksperimen batas memori StackOverflowError pada rekursi dalam (Slide 13-14)
 * 3. Task Factorial rekursif (Slide 15-16)
 * 4. Task Fibonacci Numbers rekursif (Slide 15 & Slide 17)
 */
public class RecursionPractice {

    // Slide 8: Non-recursive power
    public static int powerIterative(int a, int n) {
        int result = 1;
        for (int i = 0; i < n; i++) {
            result *= a;
        }
        return result;
    }

    // Slide 9-10: Recursive power dengan trace output
    public static int power(int a, int n) {
        System.out.println("a: " + a + " n: " + n);
        if (n == 0) {
            return 1;
        } else {
            return a * power(a, n - 1);
        }
    }

    // Recursive power tanpa print untuk pengujian StackOverflowError (Slide 13)
    public static int powerSilent(int a, int n) {
        if (n == 0) {
            return 1;
        } else {
            return a * powerSilent(a, n - 1);
        }
    }

    // Slide 16: Factorial Solution
    public static int factorial(int n) {
        if (n <= 1) {
            return 1;
        }
        return n * factorial(n - 1);
    }

    // Slide 17: Fibonacci Solution sesuai kode di slide
    public static int Fibonacci(int x) {
        if (x < 2) {
            return 1;
        } else {
            return Fibonacci(x - 1) + Fibonacci(x - 2);
        }
    }

    // Slide 15: Fibonacci dengan seed standar F0 = 0 dan F1 = 1
    public static int fibonacciWithZeroSeed(int n) {
        if (n <= 0) {
            return 0;
        }
        if (n == 1) {
            return 1;
        }
        return fibonacciWithZeroSeed(n - 1) + fibonacciWithZeroSeed(n - 2);
    }

    public static void main(String[] args) {
        System.out.println("=== ORACLE SECTION 3-2: RECURSION PRACTICE ===\n");

        System.out.println("1. Non-Recursive Power: powerIterative(2, 3) = " + powerIterative(2, 3));

        System.out.println("\n2. Recursive Power Trace: power(2, 3)");
        int powResult = power(2, 3);
        System.out.println("Hasil power(2, 3) = " + powResult);

        System.out.println("\n3. Pengujian Masalah Memori Rekursi (Slide 13: power(39676, 89765)):");
        try {
            powerSilent(39676, 89765);
        } catch (StackOverflowError err) {
            System.out.println("Terjadi StackOverflowError sesuai penjelasan Slide 14 (terlalu banyak tumpukan frame rekursi).");
        }

        System.out.println("\n4. Task Factorial Rekursif (Slide 16):");
        for (int n = 1; n <= 6; n++) {
            System.out.println("   " + n + "! = " + factorial(n));
        }

        System.out.println("\n5. Task Fibonacci Rekursif:");
        System.out.print("   Versi solusi Slide 17 (x = 0..7)         : ");
        for (int i = 0; i <= 7; i++) {
            System.out.print(Fibonacci(i) + (i < 7 ? ", " : "\n"));
        }
        System.out.print("   Versi seed Slide 15 (F0=0, F1=1, n=0..7) : ");
        for (int i = 0; i <= 7; i++) {
            System.out.print(fibonacciWithZeroSeed(i) + (i < 7 ? ", " : "\n"));
        }
    }
}
