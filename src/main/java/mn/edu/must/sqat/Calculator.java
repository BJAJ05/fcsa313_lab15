package mn.edu.must.sqat;

/**
 * Лаб 15 — Энгийн тооны машин.
 *
 * <p>
 * Нэмэх, хасах, үржих, хуваах үйлдлүүд.
 * </p>
 */
public final class Calculator {

    /** Хоёр тооны нийлбэр. */
    public int add(int a, int b) {
        return a + b;
    }

    /** Хоёр тооны ялгавар. */
    public int subtract(int a, int b) {
        return a - b;
    }

    /** Хоёр тооны үржвэр. */
    public int multiply(int a, int b) {
        return a * b;
    }

    /**
     * Бүхэл тооны хуваалт.
     *
     * <p>
     * Java-гийн бүхэл хуваалт 0 руу таслагддаг: divide(-7, 2) == -3.
     * </p>
     *
     * @throws IllegalArgumentException b == 0 үед
     */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("0-д хуваах боломжгүй");
        }
        return a / b;
    }

    /**
     * a нь b-ийн хэдэн хувь болохыг буцаана.
     *
     * <p>
     * b == 0 үед 0 буцаана.
     * </p>
     */
    public double percentOf(int a, int b) {
        if (b == 0) {
            return 0;
        }
        return a * 100.0 / b;
    }
}
