package com.tripinaja.view;

import com.tripinaja.model.Transport;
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

@Route("transports")
@PageTitle("Katalog Transportasi | TRIPINAJA")
public class TransportView extends VerticalLayout {

    private static final String PRIMARY = "#087E8B";
    private static final String DARK = "#07576B";
    private static final String MUTED = "#64748B";
    private static final String BACKGROUND = "#F0F7F9";

    private static final int PAGE_SIZE = 6;

    private final ApiService api = new ApiService();

    private final TextField search =
            new TextField("Cari Transportasi");

    private final ComboBox<Province> province =
            new ComboBox<>("Provinsi");

    private final ComboBox<String> type =
            new ComboBox<>("Jenis Transportasi");

    private final TextField minPrice =
            new TextField("Harga Minimum");

    private final TextField maxPrice =
            new TextField("Harga Maksimum");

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

    private List<Transport> results =
            new ArrayList<>();

    private int page = 1;

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID"));

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public TransportView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", BACKGROUND);

        rupiah.setMinimumFractionDigits(0);
        rupiah.setMaximumFractionDigits(2);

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

        Paragraph disclaimer = new Paragraph(
                "Harga dan provider transportasi merupakan "
                + "data simulasi katalog TRIPINAJA, "
                + "bukan tarif aktual atau layanan reservasi.");

        disclaimer.getStyle()
                .set("color", MUTED)
                .set("font-size", "14px");

        content.add(
                createHero(),
                createFilters(),
                new H2("Pilihan Transportasi"),
                resultLabel,
                catalog,
                pagination,
                disclaimer
        );

        add(content);

        loadProvinces();
        loadData();
    }

    // ==========================================
    // HEADER
    // ==========================================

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

    // ==========================================
    // HERO SECTION
    // ==========================================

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
                "Temukan Transportasi Perjalananmu");

        title.getStyle()
                .set("color", "white")
                .set("margin", "12px 0");

        hero.add(
                new Span("EXPLORE INDONESIA"),
                title,
                new Paragraph(
                    "Pilih transportasi sesuai tujuan, "
                    + "kebutuhan, dan anggaran perjalananmu.")
        );

        return hero;
    }

    // ==========================================
    // SEARCH AND FILTER
    // ==========================================

    private VerticalLayout createFilters() {

        VerticalLayout panel = new VerticalLayout();

        panel.setWidthFull();

        panel.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("border", "1px solid #dbeafe")
                .set("box-sizing", "border-box");

        search.setPlaceholder(
                "Cari jenis atau provider transportasi");

        search.setPrefixComponent(
                VaadinIcon.SEARCH.create());

        search.setClearButtonVisible(true);
        search.setMaxLength(150);
        search.setWidthFull();

        province.setPlaceholder("Semua Provinsi");

        province.setItemLabelGenerator(
                Province::getName);

        province.setClearButtonVisible(true);

        type.setItems(
                "Bus",
                "Sewa Motor",
                "Taksi",
                "Shuttle / Travel",
                "Sewa Mobil"
        );

        type.setPlaceholder("Semua Jenis");
        type.setClearButtonVisible(true);

        minPrice.setPlaceholder("Contoh: 50000");
        maxPrice.setPlaceholder("Contoh: 150000");

        minPrice.setPrefixComponent(new Span("Rp"));
        maxPrice.setPrefixComponent(new Span("Rp"));

        minPrice.setMaxLength(16);
        maxPrice.setMaxLength(16);

        sort.setItems(
                "Jenis A-Z",
                "Jenis Z-A",
                "Provider A-Z",
                "Harga Termurah",
                "Harga Termahal"
        );

        sort.setValue("Jenis A-Z");

        province.setWidthFull();
        type.setWidthFull();
        minPrice.setWidthFull();
        maxPrice.setWidthFull();
        sort.setWidthFull();

        Div filters = new Div(
                province,
                type,
                minPrice,
                maxPrice,
                sort
        );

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
            type.clear();
            minPrice.clear();
            maxPrice.clear();

            sort.setValue("Jenis A-Z");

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
                new H3("Cari dan Filter Transportasi"),
                search,
                filters,
                actions
        );

        return panel;
    }

    // ==========================================
    // LOAD PROVINCES
    // ==========================================

    private void loadProvinces() {

        try {

            Province selected = province.getValue();

            List<Province> items =
                    new ArrayList<>(api.getProvinces());

            items.sort(Comparator.comparing(
                    Province::getName,
                    String.CASE_INSENSITIVE_ORDER));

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

    // ==========================================
    // PRICE VALIDATION
    // ==========================================

    private boolean validPrice(String value) {

        return value.isEmpty()
                || value.matches(
                        "[0-9]{1,13}(\\.[0-9]{1,2})?");
    }

    // ==========================================
    // LOAD TRANSPORT CATALOG
    // ==========================================

    private void loadData() {

        String min = minPrice.getValue().trim();
        String max = maxPrice.getValue().trim();

        minPrice.setInvalid(false);
        maxPrice.setInvalid(false);

        if (!validPrice(min) || !validPrice(max)) {

            minPrice.setInvalid(!validPrice(min));
            maxPrice.setInvalid(!validPrice(max));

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

            minPrice.setInvalid(true);
            maxPrice.setInvalid(true);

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

        if (type.getValue() != null) {

            filters.put(
                    "jenis",
                    type.getValue());
        }

        try {

            List<Transport> items =
                    new ArrayList<>(
                            api.getTransports(filters));

            if (lower != null) {

                items.removeIf(t ->
                        t.getHarga()
                                .compareTo(lower) < 0);
            }

            if (upper != null) {

                items.removeIf(t ->
                        t.getHarga()
                                .compareTo(upper) > 0);
            }

            Comparator<Transport> comparator =
                    switch (sort.getValue() == null
                            ? "Jenis A-Z" : sort.getValue()) {

                case "Jenis Z-A" ->
                    Comparator.comparing(
                        Transport::getJenis,
                        String.CASE_INSENSITIVE_ORDER)
                        .reversed();

                case "Provider A-Z" ->
                    Comparator.comparing(
                        Transport::getProvider,
                        String.CASE_INSENSITIVE_ORDER);

                case "Harga Termurah" ->
                    Comparator.comparing(
                        Transport::getHarga);

                case "Harga Termahal" ->
                    Comparator.comparing(
                        Transport::getHarga)
                        .reversed();

                default ->
                    Comparator.comparing(
                        Transport::getJenis,
                        String.CASE_INSENSITIVE_ORDER);
            };

            items.sort(
                    comparator
                    .thenComparing(
                            Transport::getProvider,
                            String.CASE_INSENSITIVE_ORDER)
                    .thenComparingInt(
                            Transport::getTransportId));

            results = items;

            page = 1;

            render();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            loadFailure("Pengambilan data terhenti.");

        } catch (IOException e) {

            loadFailure("Gagal memuat transportasi: "
                    + e.getMessage());
        }
    }

    // ==========================================
    // PAGINATION
    // ==========================================

    private int totalPages() {

        return (results.size() + PAGE_SIZE - 1)
                / PAGE_SIZE;
    }

    private void render() {

        catalog.removeAll();

        if (results.isEmpty()) {

            catalog.add(new Paragraph(
                    "Transportasi tidak ditemukan. "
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

        for (Transport item :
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

    // ==========================================
    // TRANSPORT CARD
    // ==========================================

    private VerticalLayout createCard(
            Transport item) {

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

        var icon = getTransportIcon(
                item.getJenis()).create();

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

        H3 name = new H3(item.getJenis());

        name.getStyle()
                .set("color", DARK)
                .set("margin", "4px 0")
                .set("overflow-wrap", "anywhere");

        Span provider = new Span(
                item.getProvider());

        provider.getStyle()
                .set("color", MUTED)
                .set("overflow-wrap", "anywhere");

        Span simulation = new Span(
                "Data Simulasi");

        simulation.getStyle()
                .set("color", "#92400E")
                .set("background", "#FEF3C7")
                .set("padding", "4px 10px")
                .set("border-radius", "12px")
                .set("font-size", "12px");

        H3 price = new H3(
                rupiah.format(item.getHarga()));

        price.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0");

        Span priceLabel = new Span(
                "Per pilihan transportasi");

        priceLabel.getStyle()
                .set("color", MUTED)
                .set("font-size", "14px");

        Button detail = new Button(
                "Lihat Detail",
                VaadinIcon.ARROW_RIGHT.create());

        detail.setWidthFull();

        detail.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        detail.getStyle()
                .set("background", PRIMARY);

        detail.addClickListener(e ->
                UI.getCurrent().navigate(
                    "transports/detail/"
                    + item.getTransportId()));

        card.add(
                banner,
                region,
                name,
                provider,
                simulation,
                price,
                priceLabel,
                detail
        );

        return card;
    }

    // ==========================================
    // TRANSPORT ICON
    // ==========================================

    private VaadinIcon getTransportIcon(String jenis) {

        if (jenis == null) {
            return VaadinIcon.BUS;
        }

        return switch (jenis) {

            case "Bus", "Shuttle / Travel" ->
                VaadinIcon.BUS;

            case "Sewa Mobil", "Taksi" ->
                VaadinIcon.CAR;

            case "Sewa Motor" ->
                VaadinIcon.ROAD;

            default ->
                VaadinIcon.BUS;
        };
    }

    // ==========================================
    // ERROR HANDLING
    // ==========================================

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