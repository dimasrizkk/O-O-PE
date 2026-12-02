/**
 * Damageable (interface)
 *
 * Kontrak "bisa kena damage". Dipakai Player, Enemy, dan Boss supaya Explosion
 * cukup memanggil target.takeDamage(...) tanpa perlu tahu target itu Player atau musuh.
 * Interface tidak punya isi: tiap class yang implement menentukan sendiri apa yang terjadi saat kena damage.
 */
public interface Damageable {
    /**
     * Menerima damage.
     *
     * @param amount besar damage (arti pastinya ditentukan class yang implement)
     */
    void takeDamage(int amount);

    /**
     * @return true jika masih hidup
     */
    boolean isAlive();
}
