
package com.tripinaja.view;

import com.tripinaja.model.Accommodation;
import com.tripinaja.model.Province;
import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.server.VaadinSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;

@Route("accommodations")
@PageTitle("Katalog Akomodasi | TRIPINAJA")
public class AccommodationView extends VerticalLayout {

    private static final String PRIMARY = "#087E8B";
    private static final String DARK = "#07576b";
    private static final String MUTED = "#64748B";
    private static final String BACKGROUND = "#F0F7F9";
    private static final int PAGE_SIZE = 6;

    private final ApiService api = new ApiService();

    private final TextField search =
            new TextField("Cari Akomodasi");

    private final ComboBox<Province> province =
            new ComboBox<>("Provinsi");

    private final TextField minPrice =
            new TextField("Harga Minimum");

    private final TextField maxPrice =
            new TextField("Harga Maksimum");

    private final ComboBox<String> rating =
            new ComboBox<>("Rating Minimum");

    private final ComboBox<String> availability =
            new ComboBox<>("Ketersediaan");

    private final ComboBox<String> sort =
            new ComboBox<>("Urutkan");

    private final Div catalog = new Div();
    private final Span resultLabel = new Span();
    private final Span pageLabel = new Span();

    private final Button previous =
            new Button("Sebelumnya");

    private final Button next =
            new Button("Selanjutnya");

    private final Map<Integer, String> provinceNames =
            new HashMap<>();

    private List<Accommodation> results =
            new ArrayList<>();

    private int page = 1;

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID"));

    public AccommodationView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", BACKGROUND);

        rupiah.setMaximumFractionDigits(2);
        rupiah.setMinimumFractionDigits(0);

        add(createHeader());

        VerticalLayout content = new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1280px");

        content.getStyle()
                .set("margin", "0 auto")
                .set("box-sizing", "border-box");

        catalog.setWidthFull();

        catalog.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                    "repeat(auto-fit, minmax(min(100%, 280px), 1fr))")
                .set("gap", "20px");

        resultLabel.getStyle()
                .set("color", PRIMARY)
                .set("font-weight", "600");

        previous.addClickListener(e -> {
            if (page > 1) {
                page--;
                render();
            }
        });

        next.addClickListener(e -> {
            if (page < totalPages()) {
                page++;
                render();
            }
        });

        HorizontalLayout pagination =
                new HorizontalLayout(
                        previous, pageLabel, next);

        pagination.setWidthFull();
        pagination.setAlignItems(Alignment.CENTER);

        pagination.setJustifyContentMode(
                JustifyContentMode.CENTER);

        pagination.getStyle()
                .set("flex-wrap", "wrap");

        content.add(
                createHero(),
                createFilters(),
                new H2("Pilihan Akomodasi"),
                resultLabel,
                catalog,
                pagination,
                new Paragraph(
                    "Harga dan ketersediaan berdasarkan katalog "
                    + "TRIPINAJA, bukan informasi reservasi real-time.")
        );

        add(content);

        loadProvinces();
        loadData();
    }

    private HorizontalLayout createHeader() {

        H2 brand = new H2("TRIPINAJA");

        brand.getStyle()
                .set("color", "white")
                .set("margin", "0");

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        boolean traveler = user != null
                && user.isTraveler()
                && user.hasAccessToken();

        Button back = new Button(
                traveler ? "Dashboard" : "Beranda",
                VaadinIcon.ARROW_LEFT.create());

        back.addClickListener(e ->
                UI.getCurrent().navigate(
                        traveler ? "traveler/dashboard" : ""));

        back.getStyle()
                .set("background", "white")
                .set("color", PRIMARY);

        HorizontalLayout header =
                new HorizontalLayout(brand, back);

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);

        header.setJustifyContentMode(
                JustifyContentMode.BETWEEN);

        header.getStyle()
                .set("background", PRIMARY)
                .set("padding", "18px 24px")
                .set("box-sizing", "border-box")
                .set("flex-wrap", "wrap");

        return header;
    }

    private Div createHero() {

        Div hero = new Div();

        hero.setWidthFull();

        hero.getStyle()
                .set("background",
                    "linear-gradient(120deg, #07576b, #0d9488)")
                .set("border-radius", "20px")
                .set("padding", "32px")
                .set("box-sizing", "border-box")
                .set("color", "white");

        H1 title = new H1(
                "Temukan Penginapan Impianmu");

        title.getStyle()
                .set("color", "white")
                .set("margin", "12px 0");

        hero.add(
                new Span("EXPLORE INDONESIA"),
                title,
                new Paragraph(
                    "Pilih akomodasi sesuai lokasi, "
                    + "kenyamanan, dan anggaran perjalananmu.")
        );

        return hero;
    }

    private VerticalLayout createFilters() {

        VerticalLayout panel = new VerticalLayout();

        panel.setWidthFull();

        panel.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("border", "1px solid #dbeafe")
                .set("box-sizing", "border-box");

        search.setPlaceholder(
                "Nama atau lokasi penginapan");

        search.setPrefixComponent(
                VaadinIcon.SEARCH.create());

        search.setClearButtonVisible(true);
        search.setMaxLength(150);
        search.setWidthFull();

        province.setPlaceholder("Semua Provinsi");
        province.setItemLabelGenerator(Province::getName);
        province.setClearButtonVisible(true);

        minPrice.setPlaceholder("Contoh: 100000");
        maxPrice.setPlaceholder("Contoh: 500000");

        minPrice.setPrefixComponent(new Span("Rp"));
        maxPrice.setPrefixComponent(new Span("Rp"));

        minPrice.setMaxLength(16);
        maxPrice.setMaxLength(16);

        rating.setItems(
                "Semua Rating", "3.0", "3.5",
                "4.0", "4.5", "5.0");

        rating.setValue("Semua Rating");

        availability.setItems(
                "Semua Status",
                "Tersedia",
                "Tidak tersedia");

        availability.setValue("Semua Status");

        sort.setItems(
                "Nama A-Z",
                "Nama Z-A",
                "Harga Termurah",
                "Harga Termahal",
                "Rating Tertinggi",
                "Rating Terendah");

        sort.setValue("Nama A-Z");

        province.setWidthFull();
        minPrice.setWidthFull();
        maxPrice.setWidthFull();
        rating.setWidthFull();
        availability.setWidthFull();
        sort.setWidthFull();

        Div filters = new Div(
                province, minPrice, maxPrice,
                rating, availability, sort);

        filters.setWidthFull();

        filters.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                    "repeat(auto-fit, minmax(min(100%, 200px), 1fr))")
                .set("gap", "12px");

        Button apply = new Button(
                "Terapkan Filter",
                VaadinIcon.FILTER.create());

        apply.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        apply.getStyle().set("background", PRIMARY);

        apply.addClickListener(e -> loadData());

        Button reset = new Button(
                "Reset Filter",
                VaadinIcon.REFRESH.create());

        reset.addClickListener(e -> {

            search.clear();
            province.clear();
            minPrice.clear();
            maxPrice.clear();

            rating.setValue("Semua Rating");
            availability.setValue("Semua Status");
            sort.setValue("Nama A-Z");

            loadData();
        });

        Button refresh = new Button(
                "Refresh Data",
                VaadinIcon.REFRESH.create());

        refresh.addClickListener(e -> {
            loadProvinces();
            loadData();
        });

        HorizontalLayout actions =
                new HorizontalLayout(
                        apply, reset, refresh);

        actions.getStyle()
                .set("flex-wrap", "wrap");

        panel.add(
                new H3("Cari dan Filter Akomodasi"),
                search,
                filters,
                actions);

        return panel;
    }

    private void loadProvinces() {

        try {

            Province selected = province.getValue();

            List<Province> items = api.getProvinces();

            provinceNames.clear();

            for (Province item : items) {

                provinceNames.put(
                        item.getProvinceId(),
                        item.getName());
            }

            province.setItems(items);

            if (selected != null) {

                items.stream()
                        .filter(p -> p.getProvinceId()
                                == selected.getProvinceId())
                        .findFirst()
                        .ifPresent(province::setValue);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError("Pengambilan provinsi terhenti.");

        } catch (IOException e) {

            showError("Gagal memuat provinsi: "
                    + e.getMessage());
        }
    }

    private boolean validPrice(String value) {

        return value.isEmpty()
                || value.matches(
                        "[0-9]{1,13}(\\.[0-9]{1,2})?");
    }

    private void loadData() {

        String min = minPrice.getValue().trim();
        String max = maxPrice.getValue().trim();

        if (!validPrice(min) || !validPrice(max)) {

            showError(
                    "Harga harus berupa angka nonnegatif "
                    + "tanpa pemisah ribuan.");

            return;
        }

        BigDecimal lower = min.isEmpty()
                ? null : new BigDecimal(min);

        BigDecimal upper = max.isEmpty()
                ? null : new BigDecimal(max);

        if (lower != null && upper != null
                && lower.compareTo(upper) > 0) {

            showError(
                    "Harga minimum tidak boleh "
                    + "melebihi harga maksimum.");

            return;
        }

        Map<String, String> filters =
                new LinkedHashMap<>();

        if (!search.getValue().isBlank()) {

            filters.put(
                    "search",
                    search.getValue().trim());
        }

        if (province.getValue() != null) {

            filters.put(
                    "province_id",
                    String.valueOf(
                        province.getValue().getProvinceId()));
        }

        if ("Tersedia".equals(
                availability.getValue())) {

            filters.put("available_only", "1");
        }

        try {

            List<Accommodation> items =
                    new ArrayList<>(
                            api.getAccommodations(filters));

            if (lower != null) {

                items.removeIf(a ->
                        a.getHargaPerMalam()
                                .compareTo(lower) < 0);
            }

            if (upper != null) {

                items.removeIf(a ->
                        a.getHargaPerMalam()
                                .compareTo(upper) > 0);
            }

            String selectedRating = rating.getValue();

            if (selectedRating != null
                    && !"Semua Rating".equals(selectedRating)) {

                BigDecimal minimum =
                        new BigDecimal(selectedRating);

                items.removeIf(a ->
                        a.getRating()
                                .compareTo(minimum) < 0);
            }

            if ("Tidak tersedia".equals(
                    availability.getValue())) {

                items.removeIf(Accommodation::isAvailable);
            }

            Comparator<Accommodation> comparator =
                    switch (sort.getValue() == null
                            ? "Nama A-Z" : sort.getValue()) {

                case "Nama Z-A" ->
                    Comparator.comparing(
                        Accommodation::getName,
                        String.CASE_INSENSITIVE_ORDER)
                        .reversed();

                case "Harga Termurah" ->
                    Comparator.comparing(
                        Accommodation::getHargaPerMalam);

                case "Harga Termahal" ->
                    Comparator.comparing(
                        Accommodation::getHargaPerMalam)
                        .reversed();

                case "Rating Tertinggi" ->
                    Comparator.comparing(
                        Accommodation::getRating)
                        .reversed();

                case "Rating Terendah" ->
                    Comparator.comparing(
                        Accommodation::getRating);

                default ->
                    Comparator.comparing(
                        Accommodation::getName,
                        String.CASE_INSENSITIVE_ORDER);
            };

            items.sort(comparator.thenComparingInt(
                    Accommodation::getAccommodationId));

            results = items;
            page = 1;

            render();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            loadFailure("Pengambilan data terhenti.");

        } catch (IOException e) {

            loadFailure("Gagal memuat akomodasi: "
                    + e.getMessage());
        }
    }

    private int totalPages() {

        return (results.size() + PAGE_SIZE - 1)
                / PAGE_SIZE;
    }

    private void render() {

        catalog.removeAll();

        if (results.isEmpty()) {

            catalog.add(new Paragraph(
                    "Akomodasi tidak ditemukan. "
                    + "Coba gunakan filter lain."));

            resultLabel.setText("0 hasil");
            pageLabel.setText("Halaman 0 dari 0");

            previous.setEnabled(false);
            next.setEnabled(false);

            return;
        }

        page = Math.max(
                1, Math.min(page, totalPages()));

        int start = (page - 1) * PAGE_SIZE;

        int end = Math.min(
                start + PAGE_SIZE, results.size());

        for (Accommodation item :
                results.subList(start, end)) {

            catalog.add(createCard(item));
        }

        resultLabel.setText(
                "Menampilkan " + (start + 1)
                + "-" + end + " dari "
                + results.size() + " hasil");

        pageLabel.setText(
                "Halaman " + page
                + " dari " + totalPages());

        previous.setEnabled(page > 1);
        next.setEnabled(page < totalPages());
    }

    private VerticalLayout createCard(
            Accommodation item) {

        VerticalLayout card = new VerticalLayout();

        card.setWidthFull();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("border", "1px solid #dbeafe")
                .set("box-sizing", "border-box")
                .set("box-shadow",
                    "0 4px 16px rgba(0,0,0,0.05)");

        Div banner = new Div();

        banner.setWidthFull();

        banner.getStyle()
                .set("height", "110px")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("border-radius", "12px")
                .set("background",
                    "linear-gradient(135deg, #ccfbf1, #bae6fd)");

        var icon = VaadinIcon.BED.create();

        icon.setSize("48px");
        icon.setColor(PRIMARY);

        banner.add(icon);

        String provinceName =
                item.getProvinceId() == null
                ? "Provinsi belum tersedia"
                : provinceNames.getOrDefault(
                    item.getProvinceId(),
                    "Provinsi belum tersedia");

        Span region = new Span(provinceName);

        region.getStyle()
                .set("color", PRIMARY)
                .set("background", "#e0f2f1")
                .set("padding", "5px 10px")
                .set("border-radius", "20px");

        H3 name = new H3(item.getName());

        name.getStyle()
                .set("color", DARK)
                .set("margin", "4px 0")
                .set("overflow-wrap", "anywhere");

        Span location = new Span(item.getLokasi());

        location.getStyle().set("color", MUTED);

        Span ratingLabel = new Span(
                "Rating: " + item.getRating()
                        .toPlainString() + " / 5");

        ratingLabel.getStyle()
                .set("color", "#b45309")
                .set("font-weight", "600");

        Span status = new Span(
                item.getAvailabilityLabel());

        status.getStyle()
                .set("color", item.isAvailable()
                        ? "#15803d" : "#b91c1c")
                .set("font-weight", "600");

        H3 price = new H3(
                rupiah.format(item.getHargaPerMalam()));

        price.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0");

        Button detail = new Button(
                "Lihat Detail",
                VaadinIcon.ARROW_RIGHT.create());

        detail.setWidthFull();

        detail.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        detail.getStyle().set("background", PRIMARY);

        detail.addClickListener(e ->
                UI.getCurrent().navigate(
                    "accommodations/detail/"
                    + item.getAccommodationId()));

        card.add(
                banner,
                region,
                name,
                location,
                ratingLabel,
                status,
                price,
                new Span("per malam"),
                detail);

        return card;
    }

    private void loadFailure(String message) {

        results = new ArrayList<>();
        page = 1;

        catalog.removeAll();
        catalog.add(new Paragraph(message));

        resultLabel.setText("Data gagal dimuat");
        pageLabel.setText("Halaman 0 dari 0");

        previous.setEnabled(false);
        next.setEnabled(false);

        showError(message);
    }

    private void showError(String message) {

        Notification.show(
                message,
                5000,
                Notification.Position.TOP_CENTER)
                .addThemeVariants(
                        NotificationVariant.LUMO_ERROR);
    }
}
