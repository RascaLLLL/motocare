package motocare.service;

/** Kontrak kebijakan diskon. Implementasinya dapat ditukar tanpa mengubah {@link BillingService}. */
public interface DiscountPolicy {
    /** Nominal potongan dalam rupiah untuk subtotal tertentu. */
    long calculateDiscount(long subtotal);
}
