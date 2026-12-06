package id.ac.rentgame.core.support;

/**
 * Pelanggaran aturan bisnis yang harus tampil sebagai pesan ramah ke pengguna,
 * bukan sebagai stack trace 500.
 *
 * Dipakai untuk mencerminkan aturan yang juga dijaga database:
 *   - ON DELETE RESTRICT  -> data master yang masih dipakai transaksi tidak boleh dihapus
 *   - trigger Bawa Pulang -> jaminan wajib sebelum Berjalan / Selesai
 * Pesan selalu berbahasa Indonesia dan siap ditampilkan apa adanya.
 */
public class AturanBisnisException extends RuntimeException {

    public AturanBisnisException(String pesan) {
        super(pesan);
    }
}
