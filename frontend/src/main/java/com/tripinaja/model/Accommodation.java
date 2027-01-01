package com.tripinaja.model;

import java.math.BigDecimal;

public class Accommodation {

    private int accommodationId;
    private Integer provinceId;
    private String name;
    private String lokasi;
    private BigDecimal hargaPerMalam = BigDecimal.ZERO;
    private BigDecimal rating = BigDecimal.ZERO;
    private int statusKetersediaan;

    // Constructor tanpa parameter
    public Accommodation() {
    }

    // Constructor dengan seluruh atribut
    public Accommodation(
            int accommodationId,
            Integer provinceId,
            String name,
            String lokasi,
            BigDecimal hargaPerMalam,
            BigDecimal rating,
            int statusKetersediaan
    ) {
        this.accommodationId = accommodationId;
        this.provinceId = provinceId;
        this.name = name;
        this.lokasi = lokasi;

        setHargaPerMalam(hargaPerMalam);
        setRating(rating);

        this.statusKetersediaan = statusKetersediaan;
    }

    // Getter dan setter accommodationId
    public int getAccommodationId() {
        return accommodationId;
    }

    public void setAccommodationId(int accommodationId) {
        this.accommodationId = accommodationId;
    }

    // Getter dan setter provinceId
    public Integer getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(Integer provinceId) {
        this.provinceId = provinceId;
    }

    // Getter dan setter name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Getter dan setter lokasi
    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    // Getter dan setter hargaPerMalam
    public BigDecimal getHargaPerMalam() {
        return hargaPerMalam;
    }

    public void setHargaPerMalam(BigDecimal hargaPerMalam) {
        this.hargaPerMalam = hargaPerMalam != null
                ? hargaPerMalam
                : BigDecimal.ZERO;
    }

    // Getter dan setter rating
    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating != null
                ? rating
                : BigDecimal.ZERO;
    }

    // Getter dan setter statusKetersediaan
    public int getStatusKetersediaan() {
        return statusKetersediaan;
    }

    public void setStatusKetersediaan(int statusKetersediaan) {
        this.statusKetersediaan = statusKetersediaan;
    }

    // Memeriksa ketersediaan akomodasi
    public boolean isAvailable() {
        return statusKetersediaan == 1;
    }

    // Label ketersediaan untuk frontend
    public String getAvailabilityLabel() {
        return isAvailable()
                ? "Tersedia"
                : "Tidak tersedia";
    }

    // Memeriksa apakah akomodasi memiliki provinsi
    public boolean hasProvince() {
        return provinceId != null && provinceId > 0;
    }

    // Memeriksa apakah akomodasi memiliki rating
    public boolean hasRating() {
        return rating.compareTo(BigDecimal.ZERO) > 0;
    }

    // Menghitung biaya berdasarkan jumlah malam
    public BigDecimal calculateTotalCost(int jumlahMalam) {

        if (jumlahMalam < 0) {
            throw new IllegalArgumentException(
                    "Jumlah malam tidak boleh negatif."
            );
        }

        return hargaPerMalam.multiply(
                BigDecimal.valueOf(jumlahMalam)
        );
    }

    // Representasi objek untuk komponen pilihan
    @Override
    public String toString() {
        return name != null && !name.isBlank()
                ? name
                : "Akomodasi #" + accommodationId;
    }
}