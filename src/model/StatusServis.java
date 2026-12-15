package model;

/** Empat keadaan servis kendaraan. Urutan perpindahannya hanya ditulis di sini. */
public enum StatusServis {

    MASUK, DIKERJAKAN, SELESAI, DIAMBIL;

    /** Status hanya boleh maju berurutan: MASUK -> DIKERJAKAN -> SELESAI -> DIAMBIL. */
    public boolean bolehMenjadi(StatusServis baru) {
        if (this == MASUK) {
            return baru == DIKERJAKAN;
        }
        if (this == DIKERJAKAN) {
            return baru == SELESAI;
        }
        if (this == SELESAI) {
            return baru == DIAMBIL;
        }
        return false;
    }

    /** Servis aktif selama belum berstatus DIAMBIL. */
    public boolean aktif() {
        return this != DIAMBIL;
    }
}
