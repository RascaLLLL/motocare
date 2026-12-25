package motocare.service;

/** Diskon berdasarkan persentase 0 sampai 100. Pecahan rupiah dibulatkan ke bawah. */
public class PercentageDiscountPolicy implements DiscountPolicy {
    private final int percentage;

    public PercentageDiscountPolicy(int percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Persentase diskon harus antara 0 dan 100.");
        }
        this.percentage = percentage;
    }

    @Override
    public long calculateDiscount(long subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Subtotal tidak boleh negatif.");
        }
        // Pecah pembagian untuk mencegah overflow saat subtotal mendekati Long.MAX_VALUE.
        return subtotal / 100 * percentage + subtotal % 100 * percentage / 100;
    }
}
