
package com.tripinaja.model;

import java.math.BigDecimal;

public class Destination {

    private int destinasiId;
    private Integer provinceId;
    private String provinceName;
    private String name;
    private String lokasi;
    private String deskripsi;
    private BigDecimal harga;
    private BigDecimal rating;

    // Constructor kosong
    public Destination() {
    }

    // Constructor sebelumnya
    public Destination(
            int destinasiId,
            Integer provinceId,
            String name,
            String lokasi,
            String deskripsi,
            BigDecimal harga,
            BigDecimal rating) {

        this(
                destinasiId,
                provinceId,
                null,
                name,
                lokasi,
                deskripsi,
                harga,
                rating
        );
    }

    // Constructor lengkap
    public Destination(
            int destinasiId,
            Integer provinceId,
            String provinceName,
            String name,
            String lokasi,
            String deskripsi,
            BigDecimal harga,
            BigDecimal rating) {

        this.destinasiId = destinasiId;
        this.provinceId = provinceId;
        this.provinceName = provinceName;
        this.name = name;
        this.lokasi = lokasi;
        this.deskripsi = deskripsi;
        this.harga = harga;
        this.rating = rating;
    }

    // Getter dan Setter destinasiId
    public int getDestinasiId() {
        return destinasiId;
    }

    public void setDestinasiId(int destinasiId) {
        this.destinasiId = destinasiId;
    }

    // Getter dan Setter provinceId
    public Integer getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(Integer provinceId) {
        this.provinceId = provinceId;
    }

    // Getter dan Setter provinceName
    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    // Getter dan Setter name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter dan Setter lokasi
    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    // Getter dan Setter deskripsi
    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    // Getter dan Setter harga
    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        this.harga = harga;
    }

    // Getter dan Setter rating
    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }
}
