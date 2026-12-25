package motocare.service;

/** Kebijakan tanpa diskon: potongan selalu 0. */
public class NoDiscountPolicy implements DiscountPolicy {
    @Override
    public long calculateDiscount(long subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Subtotal tidak boleh negatif.");
        }
        return 0;
    }
}
