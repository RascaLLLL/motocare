package motocare.service;

public class NoDiscountPolicy implements DiscountPolicy {
    @Override
    public long calculateDiscount(long subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Subtotal tidak boleh negatif.");
        }
        return 0;
    }
}
