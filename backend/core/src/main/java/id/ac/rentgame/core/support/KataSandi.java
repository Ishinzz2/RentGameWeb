package id.ac.rentgame.core.support;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Verifikasi & pembuatan hash kata sandi karyawan.
 *
 * Format tersimpan (kolom tb_karyawan.password_hash):
 *   pbkdf2$&lt;iterasi&gt;$&lt;saltBase64&gt;$&lt;hashBase64&gt;
 *
 * Algoritma: PBKDF2WithHmacSHA256, panjang kunci 256 bit. Tidak ada library
 * tambahan (hanya JDK), sehingga tidak menambah dependensi proyek.
 */
public final class KataSandi {

    public static final String PREFIX = "pbkdf2";
    public static final int ITERASI = 120_000;
    private static final int PANJANG_BIT = 256;

    private KataSandi() {}

    /** Hash baru dengan salt acak (dipakai saat membuat/mengubah karyawan). */
    public static String hash(String kataSandi) {
        if (kataSandi == null || kataSandi.isBlank()) {
            throw new IllegalArgumentException("Kata sandi tidak boleh kosong.");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return PREFIX + "$" + ITERASI + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(turunkan(kataSandi, salt, ITERASI));
    }

    /** Cocokkan kata sandi dengan hash tersimpan. Tidak pernah melempar. */
    public static boolean cocok(String kataSandi, String tersimpan) {
        if (kataSandi == null || tersimpan == null) return false;
        String[] bagian = tersimpan.split("\\$");
        if (bagian.length != 4 || !PREFIX.equals(bagian[0])) return false;
        try {
            int iterasi = Integer.parseInt(bagian[1]);
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] harap = Base64.getDecoder().decode(bagian[3]);
            byte[] hasil = turunkan(kataSandi, salt, iterasi);
            return MessageDigest.isEqual(harap, hasil);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static byte[] turunkan(String kataSandi, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(kataSandi.toCharArray(), salt, iterasi, PANJANG_BIT);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Gagal memproses kata sandi.", e);
        }
    }
}
