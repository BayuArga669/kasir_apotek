package model;

import java.util.Date;

public class Obat {
    private int obatId;
    private int bentukId;
    private String ukuran;
    private String kodeObat;
    private double hargaBeli;
    private double hargaJual;
    private int stok;
    private int stokMinimum;
    private Date tanggalKadaluarsa;
    private String deskripsi;
    
    // Untuk view lengkap
    private String kategoriPenyakit;
    private String jenisObat;
    private String namaMerk;
    private String pabrik;
    private String namaBentuk;
    private String namaLengkap;
    private String statusStok;
    
    // Constructor
    public Obat() {}
    
    public Obat(int obatId, String kodeObat, String namaLengkap, double hargaJual, int stok) {
        this.obatId = obatId;
        this.kodeObat = kodeObat;
        this.namaLengkap = namaLengkap;
        this.hargaJual = hargaJual;
        this.stok = stok;
    }
    
    // Getters and Setters
    public int getObatId() {
        return obatId;
    }
    
    public void setObatId(int obatId) {
        this.obatId = obatId;
    }
    
    public int getBentukId() {
        return bentukId;
    }
    
    public void setBentukId(int bentukId) {
        this.bentukId = bentukId;
    }
    
    public String getUkuran() {
        return ukuran;
    }
    
    public void setUkuran(String ukuran) {
        this.ukuran = ukuran;
    }
    
    public String getKodeObat() {
        return kodeObat;
    }
    
    public void setKodeObat(String kodeObat) {
        this.kodeObat = kodeObat;
    }
    
    public double getHargaBeli() {
        return hargaBeli;
    }
    
    public void setHargaBeli(double hargaBeli) {
        this.hargaBeli = hargaBeli;
    }
    
    public double getHargaJual() {
        return hargaJual;
    }
    
    public void setHargaJual(double hargaJual) {
        this.hargaJual = hargaJual;
    }
    
    public int getStok() {
        return stok;
    }
    
    public void setStok(int stok) {
        this.stok = stok;
    }
    
    public int getStokMinimum() {
        return stokMinimum;
    }
    
    public void setStokMinimum(int stokMinimum) {
        this.stokMinimum = stokMinimum;
    }
    
    public Date getTanggalKadaluarsa() {
        return tanggalKadaluarsa;
    }
    
    public void setTanggalKadaluarsa(Date tanggalKadaluarsa) {
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }
    
    public String getDeskripsi() {
        return deskripsi;
    }
    
    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }
    
    public String getKategoriPenyakit() {
        return kategoriPenyakit;
    }
    
    public void setKategoriPenyakit(String kategoriPenyakit) {
        this.kategoriPenyakit = kategoriPenyakit;
    }
    
    public String getJenisObat() {
        return jenisObat;
    }
    
    public void setJenisObat(String jenisObat) {
        this.jenisObat = jenisObat;
    }
    
    public String getNamaMerk() {
        return namaMerk;
    }
    
    public void setNamaMerk(String namaMerk) {
        this.namaMerk = namaMerk;
    }
    
    public String getPabrik() {
        return pabrik;
    }
    
    public void setPabrik(String pabrik) {
        this.pabrik = pabrik;
    }
    
    public String getNamaBentuk() {
        return namaBentuk;
    }
    
    public void setNamaBentuk(String namaBentuk) {
        this.namaBentuk = namaBentuk;
    }
    
    public String getNamaLengkap() {
        return namaLengkap;
    }
    
    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }
    
    public String getStatusStok() {
        return statusStok;
    }
    
    public void setStatusStok(String statusStok) {
        this.statusStok = statusStok;
    }
}