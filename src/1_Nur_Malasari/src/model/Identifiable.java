package model;

//setiap entity wajib punya satu kunci utama bertipe int.
public interface Identifiable {
    int getId();
    void setId(int id);
}
