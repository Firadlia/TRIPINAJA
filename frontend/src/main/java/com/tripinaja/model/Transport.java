
package com.tripinaja.model;

import java.math.BigDecimal;

public class Transport {

    // ==========================================
    // ATTRIBUTES
    // ==========================================

    private int transportId;
    private Integer provinceId;
    private String jenis;
    private String provider;
    private BigDecimal harga = BigDecimal.ZERO;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public Transport() {
    }

    public Transport(
            int transportId,
            Integer provinceId,
            String jenis,
            String provider,
            BigDecimal harga
    ) {
        this.transportId = transportId;
        this.provinceId = provinceId;
        this.jenis = jenis;
        this.provider = provider;

        setHarga(harga);
    }

    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public int getTransportId() {
        return transportId;
    }

    public void setTransportId(int transportId) {
        this.transportId = transportId;
    }

    public Integer getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(Integer provinceId) {
        this.provinceId = provinceId;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {

        if (harga != null && harga.signum() < 0) {

            throw new IllegalArgumentException(
                    "Harga transportasi tidak boleh negatif."
            );
        }

        this.harga = harga != null
                ? harga
                : BigDecimal.ZERO;
    }

    // ==========================================
    // TRANSPORT HELPERS
    // ==========================================

    public boolean hasProvince() {
        return provinceId != null
                && provinceId > 0;
    }

    public boolean hasProvider() {
        return provider != null
                && !provider.isBlank();
    }

    public boolean hasEstimatedCost() {
        return harga.compareTo(BigDecimal.ZERO) > 0;
    }

    public String getDisplayName() {

        String typeLabel =
                jenis != null && !jenis.isBlank()
                ? jenis
                : "Transportasi #" + transportId;

        if (hasProvider()) {
            return typeLabel + " - " + provider;
        }

        return typeLabel;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
