package motocare.service;

import java.util.Collection;
import java.util.Locale;

/** Membentuk ID berurutan untuk pelanggan, mekanik, order, dan invoice. */
final class IdSequence {
    private IdSequence() {
    }

    /**
     * ID berikutnya setelah nomor terbesar yang sudah dipakai, misalnya {@code PLG-0009} setelah
     * {@code PLG-0008}. Nomor dimulai dari 0001 bila belum ada data.
     */
    static String next(String prefix, Collection<String> existingIds) {
        int highest = 0;
        for (String id : existingIds) {
            String value = id.toUpperCase(Locale.ROOT);
            if (value.startsWith(prefix)) {
                try {
                    highest = Math.max(highest, Integer.parseInt(value.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // ID dengan format lain tidak memengaruhi nomor urut.
                }
            }
        }
        return String.format(Locale.ROOT, "%s%04d", prefix, highest + 1);
    }
}
