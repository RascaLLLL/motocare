package motocare.service;

import java.util.Collection;
import java.util.Locale;

/** Menentukan nomor urut ID berikutnya, misalnya PLG-0009 setelah PLG-0008 dimuat dari database. */
final class IdSequence {
    private IdSequence() {
    }

    static int next(String prefix, Collection<String> existingIds) {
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
        return highest + 1;
    }
}
