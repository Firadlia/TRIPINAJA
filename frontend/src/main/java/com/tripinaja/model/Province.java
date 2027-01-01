
package com.tripinaja.model;

public class Province {

    private int provinceId;
    private String name;
    private String deskripsi;

    // Constructor kosong
    public Province() {
    }

    // Constructor dengan parameter
    public Province(
            int provinceId,
            String name,
            String deskripsi) {

        this.provinceId = provinceId;
        this.name = name;
        this.deskripsi = deskripsi;
    }

    // Getter dan Setter provinceId
    public int getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(int provinceId) {
        this.provinceId = provinceId;
    }

    // Getter dan Setter name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter dan Setter deskripsi
    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    // Representasi nama provinsi
    @Override
    public String toString() {
        return name;
    }
}
