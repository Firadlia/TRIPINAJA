
package com.tripinaja.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ItineraryDay {

    // ==========================================
    // ATTRIBUTES
    // ==========================================

    private int dayId;
    private int itineraryId;
    private int hariKe;
    private String catatan;
    private int jumlahMalam;
    private Integer accommodationId;

    // Itinerary V2 - Destination Management
    private List<Destination> destinations = new ArrayList<>();

    // Itinerary V3 - Accommodation Management
    private Accommodation accommodation;

    // Itinerary V4 - Transportation Management
    private List<Transport> transports = new ArrayList<>();

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public ItineraryDay() {
    }

    // Constructor Itinerary V1
    public ItineraryDay(
            int dayId,
            int itineraryId,
            int hariKe,
            String catatan,
            int jumlahMalam,
            Integer accommodationId
    ) {
        this.dayId = dayId;
        this.itineraryId = itineraryId;
        this.hariKe = hariKe;
        this.catatan = catatan;
        this.jumlahMalam = jumlahMalam;
        this.accommodationId = accommodationId;
    }

    // Constructor Itinerary V2
    public ItineraryDay(
            int dayId,
            int itineraryId,
            int hariKe,
            String catatan,
            int jumlahMalam,
            Integer accommodationId,
            List<Destination> destinations
    ) {
        this(
                dayId,
                itineraryId,
                hariKe,
                catatan,
                jumlahMalam,
                accommodationId
        );

        setDestinations(destinations);
    }

    // Constructor Itinerary V3
    public ItineraryDay(
            int dayId,
            int itineraryId,
            int hariKe,
            String catatan,
            int jumlahMalam,
            Integer accommodationId,
            List<Destination> destinations,
            Accommodation accommodation
    ) {
        this(
                dayId,
                itineraryId,
                hariKe,
                catatan,
                jumlahMalam,
                accommodationId,
                destinations
        );

        setAccommodation(accommodation);
    }

    // Constructor Itinerary V4
    public ItineraryDay(
            int dayId,
            int itineraryId,
            int hariKe,
            String catatan,
            int jumlahMalam,
            Integer accommodationId,
            List<Destination> destinations,
            Accommodation accommodation,
            List<Transport> transports
    ) {
        this(
                dayId,
                itineraryId,
                hariKe,
                catatan,
                jumlahMalam,
                accommodationId,
                destinations,
                accommodation
        );

        setTransports(transports);
    }

    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public int getDayId() {
        return dayId;
    }

    public void setDayId(int dayId) {
        this.dayId = dayId;
    }

    public int getItineraryId() {
        return itineraryId;
    }

    public void setItineraryId(int itineraryId) {
        this.itineraryId = itineraryId;
    }

    public int getHariKe() {
        return hariKe;
    }

    public void setHariKe(int hariKe) {
        this.hariKe = hariKe;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public int getJumlahMalam() {
        return jumlahMalam;
    }

    public void setJumlahMalam(int jumlahMalam) {
        this.jumlahMalam = jumlahMalam;
    }

    public Integer getAccommodationId() {
        return accommodationId;
    }

    public void setAccommodationId(Integer accommodationId) {

        this.accommodationId = accommodationId;

        // Hindari objek akomodasi lama yang tidak sesuai ID
        if (accommodation != null
                && (accommodationId == null
                || accommodation.getAccommodationId()
                != accommodationId)) {

            accommodation = null;
        }
    }

    // ==========================================
    // DESTINATION MANAGEMENT - V2
    // ==========================================

    public List<Destination> getDestinations() {
        return new ArrayList<>(destinations);
    }

    public void setDestinations(List<Destination> destinations) {

        this.destinations = new ArrayList<>();

        if (destinations != null) {

            for (Destination destination : destinations) {
                addDestination(destination);
            }
        }
    }

    public void addDestination(Destination destination) {

        if (destination != null
                && destination.getDestinasiId() > 0
                && !containsDestination(
                        destination.getDestinasiId()
                )) {

            destinations.add(destination);
        }
    }

    public boolean removeDestination(int destinasiId) {

        return destinations.removeIf(
                destination ->
                        destination.getDestinasiId() == destinasiId
        );
    }

    public boolean containsDestination(int destinasiId) {

        return destinations.stream()
                .anyMatch(
                        destination ->
                                destination.getDestinasiId()
                                == destinasiId
                );
    }

    public int getDestinationCount() {
        return destinations.size();
    }

    public boolean hasDestinations() {
        return !destinations.isEmpty();
    }

    // ==========================================
    // DESTINATION COST - V2
    // ==========================================

    public BigDecimal getTotalDestinationCost() {

        BigDecimal total = BigDecimal.ZERO;

        for (Destination destination : destinations) {

            if (destination.getHarga() != null) {

                total = total.add(
                        destination.getHarga()
                );
            }
        }

        return total;
    }

    // ==========================================
    // ACCOMMODATION MANAGEMENT - V3
    // ==========================================

    public Accommodation getAccommodation() {
        return accommodation;
    }

    public void setAccommodation(Accommodation accommodation) {

        if (accommodation == null) {

            // Detail belum tersedia.
            // ID dan jumlah malam tetap dipertahankan.
            this.accommodation = null;
            return;
        }

        if (accommodation.getAccommodationId() <= 0) {

            throw new IllegalArgumentException(
                    "ID akomodasi tidak valid."
            );
        }

        if (accommodationId != null
                && accommodationId
                != accommodation.getAccommodationId()) {

            throw new IllegalArgumentException(
                    "ID dan detail akomodasi tidak sesuai."
            );
        }

        this.accommodation = accommodation;

        this.accommodationId =
                accommodation.getAccommodationId();
    }

    public boolean hasAccommodationDetails() {

        return hasAccommodation()
                && accommodation != null
                && accommodation.getAccommodationId()
                == accommodationId;
    }

    public String getAccommodationName() {

        if (hasAccommodationDetails()) {
            return accommodation.toString();
        }

        if (hasAccommodation()) {
            return "Akomodasi #" + accommodationId;
        }

        return "Belum memilih penginapan";
    }

    public void clearAccommodation() {

        accommodation = null;
        accommodationId = null;
        jumlahMalam = 0;
    }

    // ==========================================
    // ACCOMMODATION COST - V3
    // ==========================================

    public BigDecimal getTotalAccommodationCost() {

        if (!hasAccommodation()) {
            return BigDecimal.ZERO;
        }

        if (!hasAccommodationDetails()) {

            throw new IllegalStateException(
                    "Detail biaya akomodasi belum tersedia."
            );
        }

        return accommodation.calculateTotalCost(
                jumlahMalam
        );
    }

    // ==========================================
    // TRANSPORTATION MANAGEMENT - V4
    // ==========================================

    public List<Transport> getTransports() {

        return new ArrayList<>(transports);
    }

    public void setTransports(List<Transport> transports) {

        this.transports = new ArrayList<>();

        if (transports != null) {

            for (Transport transport : transports) {

                addTransport(transport);
            }
        }
    }

    public void addTransport(Transport transport) {

        if (transport != null
                && transport.getTransportId() > 0
                && !containsTransport(
                        transport.getTransportId()
                )) {

            transports.add(transport);
        }
    }

    public boolean removeTransport(int transportId) {

        return transports.removeIf(
                transport ->
                        transport.getTransportId() == transportId
        );
    }

    public boolean containsTransport(int transportId) {

        return transports.stream()
                .anyMatch(
                        transport ->
                                transport.getTransportId()
                                == transportId
                );
    }

    public int getTransportCount() {

        return transports.size();
    }

    public boolean hasTransports() {

        return !transports.isEmpty();
    }

    // ==========================================
    // TRANSPORTATION COST - V4
    // ==========================================

    public BigDecimal getTotalTransportCost() {

        BigDecimal total = BigDecimal.ZERO;

        for (Transport transport : transports) {

            if (transport.getHarga() != null) {

                total = total.add(
                        transport.getHarga()
                );
            }
        }

        return total;
    }

    // ==========================================
    // DAILY COST - V4
    // ==========================================

    public BigDecimal getTotalDayCost() {

        return getTotalDestinationCost()
                .add(getTotalAccommodationCost())
                .add(getTotalTransportCost());
    }

    // ==========================================
    // DAILY ITINERARY HELPERS
    // ==========================================

    public String getDayLabel() {

        return "Hari ke-" + hariKe;
    }

    public boolean hasAccommodation() {

        return accommodationId != null
                && accommodationId > 0;
    }

    public boolean hasNotes() {

        return catatan != null
                && !catatan.isBlank();
    }
}
