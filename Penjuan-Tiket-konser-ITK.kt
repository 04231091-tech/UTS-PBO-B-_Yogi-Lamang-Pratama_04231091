Nama : Yogi Lambag Pratama
Nim  : 04231091
Prody: Teknik elektro 2023

// ============================================================
// Tema 12: Penjualan Tiket Konser Taylor Swift
// Asisten : Muhammad Rubian Rahmatulah (04221044)
// Implementasi Enkapsulasi Kotlin
// ============================================================

// ====== CLASS: KodePromo ======
class KodePromo(
    private val kode: String,
    private val diskon: Double,         // contoh: 0.2 = diskon 20%
    private val tanggalKadaluarsa: String
) {
    private var masihBerlaku: Boolean = true

    fun getKode(): String = kode

    fun isValid(inputKode: String): Boolean {
        if (!masihBerlaku) {
            println("[PROMO] Kode promo '$inputKode' sudah kadaluarsa.")
            return false
        }
        if (inputKode != kode) {
            println("[PROMO] Kode promo '$inputKode' tidak valid.")
            return false
        }
        return true
    }

    fun getDiskon(): Double = diskon

    fun nonaktifkan() {
        masihBerlaku = false
    }
}

// ====== CLASS: Tiket ======
class Tiket(
    private val idTiket: String,
    private val namaEvent: String,
    private val harga: Double,
    kuotaAwal: Int,
    private val kodePromo: KodePromo? = null
) {
    // Data sensitif — tidak bisa diubah langsung dari luar
    private var kuotaTiket: Int = kuotaAwal
        private set

    private var totalTerjual: Int = 0
        private set

    fun getNamaEvent(): String = namaEvent
    fun getHarga(): Double = harga
    fun getKuota(): Int = kuotaTiket
    fun getTotalTerjual(): Int = totalTerjual

    // Validasi kode promo (Business Rule)
    fun hitungHargaSetelahPromo(inputKode: String?): Double {
        if (inputKode == null || kodePromo == null) return harga
        return if (kodePromo.isValid(inputKode)) {
            val hargaDiskon = harga * (1 - kodePromo.getDiskon())
            println("[PROMO] Kode valid! Diskon ${kodePromo.getDiskon() * 100}% diterapkan.")
            hargaDiskon
        } else {
            harga // bayar penuh jika promo tidak valid
        }
    }

    // "Jalur Resmi" untuk memproses pembelian tiket
    fun prosesBeliTiket(jumlah: Int, inputKode: String? = null): Pair<Boolean, Double> {
        // Business Rule 1: Kuota tidak boleh habis (Sold Out)
        if (kuotaTiket <= 0) {
            println("[GAGAL] Tiket '$namaEvent' sudah SOLD OUT!")
            return Pair(false, 0.0)
        }
        // Business Rule 2: Jumlah yang dibeli tidak boleh melebihi kuota
        if (jumlah > kuotaTiket) {
            println("[GAGAL] Stok tiket hanya tersisa $kuotaTiket, tidak bisa membeli $jumlah tiket.")
            return Pair(false, 0.0)
        }

        val hargaPerTiket = hitungHargaSetelahPromo(inputKode)
        val totalBayar = hargaPerTiket * jumlah

        kuotaTiket -= jumlah
        totalTerjual += jumlah
        return Pair(true, totalBayar)
    }

    fun tambahKuota(jumlah: Int) {
        if (jumlah <= 0) {
            println("[ERROR] Jumlah kuota yang ditambah harus lebih dari 0.")
            return
        }
        kuotaTiket += jumlah
        println("[INFO] Kuota '$namaEvent' berhasil ditambah $jumlah. Total kuota: $kuotaTiket")
    }

    fun infoTiket() {
        println("------------------------------------")
        println("Event  : $namaEvent (ID: $idTiket)")
        println("Harga  : Rp ${String.format("%,.0f", harga)}")
        println("Kuota  : $kuotaTiket tiket tersisa")
        println("Terjual: $totalTerjual tiket")
        println("------------------------------------")
    }
}

// ====== CLASS: Pembeli ======
class Pembeli(
    private val idPembeli: String,
    private val namaPembeli: String,
    saldoAwal: Double
) {
    // Saldo tidak boleh diubah sembarangan dari luar
    private var saldoDompet: Double = saldoAwal
        private set

    private val daftarTiketDibeli: MutableList<String> = mutableListOf()

    fun getNama(): String = namaPembeli
    fun getSaldo(): Double = saldoDompet
    fun getDaftarTiket(): List<String> = daftarTiketDibeli.toList()

    // "Jalur Resmi" untuk membeli tiket
    fun beliTiket(tiket: Tiket, jumlah: Int, inputKode: String? = null): Boolean {
        println("\n>>> ${namaPembeli} mencoba membeli $jumlah tiket '${tiket.getNamaEvent()}'...")

        val (sukses, totalBayar) = tiket.prosesBeliTiket(jumlah, inputKode)

        if (!sukses) return false

        // Business Rule: Saldo pembeli harus cukup
        if (saldoDompet < totalBayar) {
            println("[GAGAL] Saldo tidak cukup! Saldo: Rp ${String.format("%,.0f", saldoDompet)}, Butuh: Rp ${String.format("%,.0f", totalBayar)}")
            // Kembalikan kuota karena transaksi batal
            tiket.tambahKuota(jumlah)
            return false
        }

        saldoDompet -= totalBayar
        repeat(jumlah) { daftarTiketDibeli.add(tiket.getNamaEvent()) }

        println("[SUKSES] Pembelian berhasil!")
        println("  Tiket : ${tiket.getNamaEvent()} x$jumlah")
        println("  Bayar : Rp ${String.format("%,.0f", totalBayar)}")
        println("  Saldo : Rp ${String.format("%,.0f", saldoDompet)}")
        return true
    }
}

// ====== CLASS: Panitia ======
class Panitia(
    private val idPanitia: String,
    private val namaPanitia: String
) {
    private val daftarEvent: MutableList<Tiket> = mutableListOf()
    private var totalPendapatan: Double = 0.0
        private set

    fun buatEvent(tiket: Tiket) {
        daftarEvent.add(tiket)
        println("[PANITIA] Event '${tiket.getNamaEvent()}' berhasil dibuat oleh $namaPanitia.")
    }

    fun getPendapatan(): Double = totalPendapatan

    fun lihatLaporan() {
        println("\n===== LAPORAN PENJUALAN =====")
        daftarEvent.forEach { tiket ->
            tiket.infoTiket()
        }
        println("=============================\n")
    }
}

// ====== MAIN FUNCTION: Simulasi ======
fun main() {
    println("========== SISTEM TICKETING EVENT BEM ITK ==========\n")

    // --- Setup ---
    val promoValid   = KodePromo("BEMITK2026", 0.20, "2026-12-31")
    val promoExpired = KodePromo("OLDCODE", 0.10, "2025-01-01")
    promoExpired.nonaktifkan()

    val tiketKonser = Tiket(
        idTiket   = "TKT-001",
        namaEvent = "BEM ITK Music Festival 2026",
        harga     = 150_000.0,
        kuotaAwal = 3,
        kodePromo = promoValid
    )

    val panitia = Panitia("PNT-01", "Divisi Acara BEM")
    panitia.buatEvent(tiketKonser)

    val budi  = Pembeli("USR-01", "Budi",  200_000.0)
    val sari  = Pembeli("USR-02", "Sari",  500_000.0)
    val reza  = Pembeli("USR-03", "Reza",  50_000.0)

    // ---- SIMULASI GAGAL 1: Kode promo salah ----
    println("\n--- [SIMULASI GAGAL 1] Kode promo yang diinput salah ---")
    budi.beliTiket(tiketKonser, 1, "KODEASAL")

    // ---- SIMULASI GAGAL 2: Kode promo kadaluarsa ----
    println("\n--- [SIMULASI GAGAL 2] Kode promo sudah kadaluarsa ---")
    sari.beliTiket(tiketKonser, 1, "OLDCODE")

    // ---- SIMULASI SUKSES 1: Beli dengan kode promo valid ----
    println("\n--- [SIMULASI SUKSES 1] Beli tiket dengan kode promo valid ---")
    sari.beliTiket(tiketKonser, 2, "BEMITK2026")

    // ---- SIMULASI GAGAL 3: Saldo tidak cukup ----
    println("\n--- [SIMULASI GAGAL 3] Saldo Reza tidak cukup ---")
    reza.beliTiket(tiketKonser, 1)

    // ---- SIMULASI SUKSES 2: Beli tiket terakhir ----
    println("\n--- [SIMULASI SUKSES 2] Budi beli tiket terakhir ---")
    budi.beliTiket(tiketKonser, 1)

    // ---- SIMULASI GAGAL 4: Tiket sold out ----
    println("\n--- [SIMULASI GAGAL 4] Tiket habis (Sold Out) ---")
    sari.beliTiket(tiketKonser, 1)

    // ---- Laporan akhir ----
    panitia.lihatLaporan()

    println("Tiket Sari : ${sari.getDaftarTiket()}")
    println("Saldo Budi : Rp ${String.format("%,.0f", budi.getSaldo())}")
}