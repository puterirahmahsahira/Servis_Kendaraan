package model;

import exception.StatusTidakSahException;
import exception.ValidationException;

/**
 * MODUL TRANSAKSI. Pemilik: Ketua Tim (Putri).
 * Tidak ada constructor kosong dan tidak ada setStatus:
 * status hanya bisa berubah lewat ubahStatus().
 */
public class Servis extends BaseEntity {
    private final int kendaraanId;
    private final int jenisPekerjaanId;
    private final String tanggalMasuk;
    private final String keluhan;
    private StatusServis status;
    private double biaya;

    /** Servis baru. Status selalu dimulai dari MASUK dan biaya awal 0. */
    public Servis(int kendaraanId, int jenisPekerjaanId,
                  String tanggalMasuk, String keluhan) {
        this(0, kendaraanId, jenisPekerjaanId, tanggalMasuk, keluhan,
                StatusServis.MASUK, 0);
    }

    /** Dipakai DAO saat membaca satu baris tabel. */
    public Servis(int id, int kendaraanId, int jenisPekerjaanId,
                  String tanggalMasuk, String keluhan,
                  StatusServis status, double biaya) {
        setId(id);
        this.kendaraanId = kendaraanId;
        this.jenisPekerjaanId = jenisPekerjaanId;
        this.tanggalMasuk = tanggalMasuk;
        this.keluhan = keluhan;
        this.status = status;
        this.biaya = biaya;
    }

    public int getKendaraanId() { return kendaraanId; }
    public int getJenisPekerjaanId() { return jenisPekerjaanId; }
    public String getTanggalMasuk() { return tanggalMasuk; }
    public String getKeluhan() { return keluhan; }
    public StatusServis getStatus() { return status; }
    public double getBiaya() { return biaya; }

    public void setBiaya(double biaya) {
        this.biaya = biaya;
    }

    /** Satu-satunya pintu untuk mengubah status. */
    public void ubahStatus(StatusServis baru) throws StatusTidakSahException {
        if (baru == null || !status.bolehMenjadi(baru)) {
            throw new StatusTidakSahException(String.valueOf(status),
                    String.valueOf(baru));
        }
        status = baru;
    }

    @Override
    public void validasi() throws ValidationException {
        if (kendaraanId <= 0) {
            throw new ValidationException("kendaraan", "belum dipilih");
        }
        if (jenisPekerjaanId <= 0) {
            throw new ValidationException("jenis pekerjaan", "belum dipilih");
        }
        if (tanggalMasuk == null || tanggalMasuk.trim().isEmpty()) {
            throw new ValidationException("tanggal masuk", "tidak boleh kosong");
        }
        if (keluhan == null || keluhan.trim().isEmpty()) {
            throw new ValidationException("keluhan", "tidak boleh kosong");
        }
        if (status == null) {
            throw new ValidationException("status", "tidak boleh kosong");
        }
        if (biaya < 0) {
            throw new ValidationException("biaya", "tidak boleh bernilai negatif");
        }
        if (biaya > 0 && status != StatusServis.SELESAI && status != StatusServis.DIAMBIL) {
            throw new ValidationException("biaya",
                    "baru boleh diisi ketika status mencapai SELESAI");
        }
    }

    @Override
    public String label() {
        return "Servis #" + getId() + " (" + status + ")";
    }
}
