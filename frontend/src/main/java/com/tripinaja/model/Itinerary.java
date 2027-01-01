
package com.tripinaja.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Itinerary {

    private int itineraryId;
    private int travelerId;
    private String title;
    private int totalHari;
    private BigDecimal totalBiaya = BigDecimal.ZERO;

    private List<ItineraryDay> days = new ArrayList<>();

    // Constructor kosong
    public Itinerary() {
    }

    // Constructor dengan parameter
    public Itinerary(
            int itineraryId,
            int travelerId,
            String title,
            int totalHari,
            BigDecimal totalBiaya
    ) {
        this.itineraryId = itineraryId;
        this.travelerId = travelerId;
        this.title = title;
        this.totalHari = totalHari;
        setTotalBiaya(totalBiaya);
    }

    public int getItineraryId() {
        return itineraryId;
    }

    public void setItineraryId(int itineraryId) {
        this.itineraryId = itineraryId;
    }

    public int getTravelerId() {
        return travelerId;
    }

    public void setTravelerId(int travelerId) {
        this.travelerId = travelerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getTotalHari() {
        return totalHari;
    }

    public void setTotalHari(int totalHari) {
        this.totalHari = totalHari;
    }

    public BigDecimal getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(BigDecimal totalBiaya) {
        this.totalBiaya = totalBiaya != null
                ? totalBiaya
                : BigDecimal.ZERO;
    }

    public List<ItineraryDay> getDays() {
        return new ArrayList<>(days);
    }

    public void setDays(List<ItineraryDay> days) {
        this.days = days != null
                ? new ArrayList<>(days)
                : new ArrayList<>();
    }

    // Menambahkan rincian hari perjalanan
    public void addDay(ItineraryDay day) {
        if (day != null) {
            days.add(day);
        }
    }

    // Menghitung jumlah rincian hari
    public int getDayCount() {
        return days.size();
    }

    // Memeriksa ketersediaan rincian hari
    public boolean hasDays() {
        return !days.isEmpty();
    }

    // Label durasi perjalanan
    public String getDurationLabel() {
        return totalHari + " hari perjalanan";
    }

    // Memeriksa apakah biaya sudah tersedia
    public boolean hasEstimatedCost() {
        return totalBiaya.compareTo(BigDecimal.ZERO) > 0;
    }
}
