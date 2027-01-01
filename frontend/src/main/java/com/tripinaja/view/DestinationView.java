
package com.tripinaja.view;

import com.tripinaja.model.Destination;
import com.tripinaja.model.Province;
import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Route("destinations")
@PageTitle("Destinasi Wisata | TRIPINAJA")
public class DestinationView extends VerticalLayout {

    private static final String PRIMARY = "#087b91";
    private static final String DARK = "#07576b";
    private static final String MUTED = "#64748b";
    private static final String BACKGROUND = "#f0f9fa";

    private static final int PAGE_SIZE = 6;

    private final ApiService apiService = new ApiService();

    private final TextField searchField = new TextField();

    private final ComboBox<Province> provinceFilter =
            new ComboBox<>("Provinsi");

    private final TextField minPriceField =
            new TextField("Harga Minimum");

    private final TextField maxPriceField =
            new TextField("Harga Maksimum");

    private final ComboBox<String> ratingFilter =
            new ComboBox<>("Rating Minimum");

    private final ComboBox<String> sortFilter =
            new ComboBox<>("Urutkan");

    private final Div catalog = new Div();

    private final Span totalLabel = new Span();

    private final Span pageLabel = new Span();

    private final Button previousButton =
            new Button("Sebelumnya", VaadinIcon.ANGLE_LEFT.create());

    private final Button nextButton =
            new Button("Selanjutnya", VaadinIcon.ANGLE_RIGHT.create());

    private List<Destination> destinations =
            new ArrayList<>();

    private Map<String, String> activeFilters =
            new LinkedHashMap<>();

    private int currentPage = 1;

    private int totalDestinations = 0;

    private boolean loadFailed = false;

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID")
            );

    public DestinationView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background-color", BACKGROUND)
                .set("box-sizing", "border-box");

        rupiah.setMaximumFractionDigits(0);
        rupiah.setMinimumFractionDigits(0);

        createHeader();

        VerticalLayout content = new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1280px");
        content.setPadding(true);
        content.setSpacing(true);

        content.getStyle()
                .set("margin", "0 auto")
                .set("box-sizing", "border-box");

        content.add(
                createHero(),
                createFilterPanel(),
                createResultHeader()
        );

        configureCatalog();

        content.add(
                catalog,
                createPagination()
        );

        add(content);

        loadProvinces();
        loadInitialDestinations();
    }

    // ==========================================
    // HEADER DAN NAVIGASI
    // ==========================================

    private void createHeader() {

        H2 brand = new H2("TRIPINAJA");

        brand.getStyle()
                .set("color", "white")
                .set("margin", "0")
                .set("font-weight", "800");

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        boolean traveler = user != null
                && user.isTraveler();

        Button backButton = new Button(
                traveler ? "Dashboard" : "Beranda",
                traveler
                        ? VaadinIcon.DASHBOARD.create()
                        : VaadinIcon.HOME.create()
        );

        backButton.getStyle()
                .set("background", "white")
                .set("color", PRIMARY)
                .set("cursor", "pointer");

        backButton.addClickListener(event ->
                getUI().ifPresent(ui -> {

                    User currentUser =
                            VaadinSession.getCurrent()
                                    .getAttribute(User.class);

                    if (currentUser != null
                            && currentUser.isTraveler()) {

                        ui.navigate("traveler/dashboard");

                    } else {

                        ui.navigate("");
                    }
                })
        );

        HorizontalLayout header =
                new HorizontalLayout(brand, backButton);

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.setJustifyContentMode(
                JustifyContentMode.BETWEEN
        );

        header.getStyle()
                .set("background", PRIMARY)
                .set("padding", "18px 24px")
                .set("box-sizing", "border-box")
                .set("flex-wrap", "wrap");

        add(header);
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
                .set("padding", "clamp(20px, 4vw, 40px)")
                .set("box-sizing", "border-box")
                .set("color", "white");

        Span subtitle = new Span("EXPLORE INDONESIA");

        subtitle.getStyle()
                .set("font-size", "13px")
                .set("font-weight", "700")
                .set("letter-spacing", "3px")
                .set("color", "#ccfbf1");

        H1 title = new H1(
                "Temukan Destinasi Impianmu"
        );

        title.getStyle()
                .set("color", "white")
                .set("font-size", "clamp(26px, 4vw, 42px)")
                .set("margin", "12px 0");

        Paragraph description = new Paragraph(
                "Jelajahi destinasi wisata dari berbagai "
                + "provinsi di Indonesia dan rencanakan "
                + "perjalanan terbaikmu bersama TRIPINAJA."
        );

        description.getStyle()
                .set("color", "#e0f2fe")
                .set("max-width", "700px")
                .set("margin", "0");

        hero.add(subtitle, title, description);

        return hero;
    }

    // ==========================================
    // FILTER PANEL
    // ==========================================

    private Div createFilterPanel() {

        Div panel = new Div();

        panel.setWidthFull();

        panel.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "20px")
                .set("box-sizing", "border-box")
                .set("border", "1px solid #dbeafe")
                .set("box-shadow",
                        "0 4px 16px rgba(0,0,0,0.04)");

        H3 title = new H3("Cari dan Filter Destinasi");

        title.getStyle()
                .set("color", DARK)
                .set("margin-top", "0");

        searchField.setLabel("Cari Destinasi");
        searchField.setPlaceholder(
                "Masukkan nama atau lokasi wisata..."
        );

        searchField.setPrefixComponent(
                VaadinIcon.SEARCH.create()
        );

        searchField.setClearButtonVisible(true);
        searchField.setMaxLength(150);
        searchField.setWidthFull();

        provinceFilter.setPlaceholder("Semua Provinsi");
        provinceFilter.setItemLabelGenerator(Province::getName);
        provinceFilter.setClearButtonVisible(true);
        provinceFilter.setWidthFull();

        minPriceField.setPlaceholder("Contoh: 10000");
        minPriceField.setPrefixComponent(new Span("Rp"));
        minPriceField.setClearButtonVisible(true);
        minPriceField.setWidthFull();

        maxPriceField.setPlaceholder("Contoh: 50000");
        maxPriceField.setPrefixComponent(new Span("Rp"));
        maxPriceField.setClearButtonVisible(true);
        maxPriceField.setWidthFull();

        ratingFilter.setItems(
                "Semua Rating",
                "3.0",
                "3.5",
                "4.0",
                "4.5",
                "5.0"
        );

        ratingFilter.setValue("Semua Rating");
        ratingFilter.setWidthFull();

        sortFilter.setItems(
                "Nama A-Z",
                "Nama Z-A",
                "Harga Termurah",
                "Harga Termahal",
                "Rating Tertinggi",
                "Rating Terendah"
        );

        sortFilter.setValue("Nama A-Z");
        sortFilter.setWidthFull();

        Div filterGrid = new Div();

        filterGrid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 200px), 1fr))")
                .set("gap", "12px")
                .set("width", "100%");

        filterGrid.add(
                provinceFilter,
                minPriceField,
                maxPriceField,
                ratingFilter,
                sortFilter
        );

        Button applyButton = new Button(
                "Terapkan Filter",
                VaadinIcon.FILTER.create()
        );

        applyButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        applyButton.getStyle()
                .set("background", PRIMARY)
                .set("cursor", "pointer");

        applyButton.addClickListener(event ->
                applyFilters()
        );

        Button resetButton = new Button(
                "Reset Filter",
                VaadinIcon.REFRESH.create()
        );

        resetButton.addClickListener(event ->
                resetFilters()
        );

        Button refreshButton = new Button(
                "Refresh Data",
                VaadinIcon.REFRESH.create()
        );

        refreshButton.addClickListener(event -> {

            loadProvinces();
            refreshDestinations();
        });

        HorizontalLayout actions = new HorizontalLayout(
                applyButton,
                resetButton,
                refreshButton
        );

        actions.setWidthFull();

        actions.getStyle()
                .set("flex-wrap", "wrap")
                .set("margin-top", "16px");

        panel.add(
                title,
                searchField,
                filterGrid,
                actions
        );

        return panel;
    }

    // ==========================================
    // RESULT HEADER
    // ==========================================

    private HorizontalLayout createResultHeader() {

        H2 title = new H2("Destinasi Wisata");

        title.getStyle()
                .set("color", DARK)
                .set("margin", "0");

        totalLabel.getStyle()
                .set("color", PRIMARY)
                .set("font-weight", "600")
                .set("background", "#e0f2f1")
                .set("padding", "10px 16px")
                .set("border-radius", "20px");

        HorizontalLayout resultHeader =
                new HorizontalLayout(title, totalLabel);

        resultHeader.setWidthFull();
        resultHeader.setAlignItems(Alignment.CENTER);
        resultHeader.setJustifyContentMode(
                JustifyContentMode.BETWEEN
        );

        resultHeader.getStyle()
                .set("flex-wrap", "wrap")
                .set("margin-top", "12px");

        return resultHeader;
    }

    // ==========================================
    // CATALOG GRID
    // ==========================================

    private void configureCatalog() {

        catalog.setWidthFull();

        catalog.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 280px), 1fr))")
                .set("gap", "20px")
                .set("align-items", "stretch");
    }

    // ==========================================
    // LOAD PROVINCES
    // ==========================================

    private void loadProvinces() {

        try {

            Province selected = provinceFilter.getValue();

            List<Province> provinces =
                    apiService.getProvinces();

            provinceFilter.setItems(provinces);

            if (selected != null) {

                provinces.stream()
                        .filter(province ->
                                province.getProvinceId()
                                == selected.getProvinceId()
                        )
                        .findFirst()
                        .ifPresent(provinceFilter::setValue);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError("Pengambilan provinsi terhenti.");

        } catch (IOException e) {

            showError(
                    "Gagal mengambil data provinsi: "
                    + e.getMessage()
            );
        }
    }

    // ==========================================
    // INITIAL DATA
    // ==========================================

    private void loadInitialDestinations() {

        try {

            destinations =
                    apiService.getDestinations();

            totalDestinations = destinations.size();

            activeFilters = new LinkedHashMap<>();

            currentPage = 1;
            loadFailed = false;

            renderCatalog();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            handleLoadFailure(
                    "Pengambilan destinasi terhenti."
            );

        } catch (IOException e) {

            handleLoadFailure(
                    "Gagal mengambil destinasi: "
                    + e.getMessage()
            );
        }
    }

    // ==========================================
    // APPLY FILTERS
    // ==========================================

    private void applyFilters() {

        Map<String, String> filters =
                new LinkedHashMap<>();

        String keyword =
                searchField.getValue().trim();

        if (!keyword.isEmpty()) {
            filters.put("search", keyword);
        }

        Province province =
                provinceFilter.getValue();

        if (province != null) {

            filters.put(
                    "province_id",
                    String.valueOf(province.getProvinceId())
            );
        }

        String minPrice =
                minPriceField.getValue().trim();

        String maxPrice =
                maxPriceField.getValue().trim();

        if (!isValidPrice(minPrice)
                || !isValidPrice(maxPrice)) {

            showError(
                    "Harga harus berupa angka nonnegatif "
                    + "tanpa pemisah ribuan."
            );

            return;
        }

        if (!minPrice.isEmpty()
                && !maxPrice.isEmpty()
                && new BigDecimal(minPrice).compareTo(
                        new BigDecimal(maxPrice)
                ) > 0) {

            showError(
                    "Harga minimum tidak boleh "
                    + "melebihi harga maksimum."
            );

            return;
        }

        if (!minPrice.isEmpty()) {
            filters.put("min_price", minPrice);
        }

        if (!maxPrice.isEmpty()) {
            filters.put("max_price", maxPrice);
        }

        String rating = ratingFilter.getValue();

        if (rating != null
                && !rating.equals("Semua Rating")) {

            filters.put("min_rating", rating);
        }

        String selectedSort = sortFilter.getValue();

        String sort = switch (
                selectedSort == null
                        ? "Nama A-Z"
                        : selectedSort
        ) {

            case "Nama Z-A" -> "name_desc";

            case "Harga Termurah" -> "price_asc";

            case "Harga Termahal" -> "price_desc";

            case "Rating Tertinggi" -> "rating_desc";

            case "Rating Terendah" -> "rating_asc";

            default -> "name_asc";
        };

        filters.put("sort", sort);

        loadFilteredDestinations(filters);
    }

    // ==========================================
    // PRICE VALIDATION
    // ==========================================

    private boolean isValidPrice(String value) {

        return value.isEmpty()
                || value.matches(
                        "[0-9]{1,13}(\\.[0-9]{1,2})?"
                );
    }

    // ==========================================
    // LOAD FILTERED DATA
    // ==========================================

    private void loadFilteredDestinations(
            Map<String, String> filters) {

        try {

            List<Destination> result =
                    apiService.getDestinations(filters);

            destinations = result;

            activeFilters =
                    new LinkedHashMap<>(filters);

            currentPage = 1;
            loadFailed = false;

            renderCatalog();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            handleLoadFailure(
                    "Proses filter terhenti."
            );

        } catch (IOException e) {

            handleLoadFailure(
                    "Gagal menerapkan filter: "
                    + e.getMessage()
            );
        }
    }

    // ==========================================
    // RESET FILTERS
    // ==========================================

    private void resetFilters() {

        searchField.clear();
        provinceFilter.clear();
        minPriceField.clear();
        maxPriceField.clear();

        ratingFilter.setValue("Semua Rating");
        sortFilter.setValue("Nama A-Z");

        loadInitialDestinations();
    }

    // ==========================================
    // REFRESH DATA
    // ==========================================

    private void refreshDestinations() {

        try {

            List<Destination> all =
                    apiService.getDestinations();

            totalDestinations = all.size();

            destinations = activeFilters.isEmpty()
                    ? all
                    : apiService.getDestinations(activeFilters);

            currentPage = 1;
            loadFailed = false;

            renderCatalog();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            handleLoadFailure(
                    "Refresh data terhenti."
            );

        } catch (IOException e) {

            handleLoadFailure(
                    "Gagal refresh data: "
                    + e.getMessage()
            );
        }
    }

    // ==========================================
    // RENDER CATALOG
    // ==========================================

    private void renderCatalog() {

        catalog.removeAll();

        if (loadFailed) {

            showEmptyState(
                    "Data gagal dimuat",
                    "Periksa koneksi backend dan "
                    + "tekan Refresh Data."
            );

            totalLabel.setText("Data gagal dimuat");

            updatePagination();

            return;
        }

        if (destinations.isEmpty()) {

            showEmptyState(
                    "Destinasi tidak ditemukan",
                    "Coba gunakan kata kunci atau "
                    + "kombinasi filter lainnya."
            );

            totalLabel.setText(
                    "0 dari " + totalDestinations
                    + " destinasi"
            );

            updatePagination();

            return;
        }

        currentPage = Math.max(
                1,
                Math.min(currentPage, getTotalPages())
        );

        int start = (currentPage - 1) * PAGE_SIZE;

        int end = Math.min(
                start + PAGE_SIZE,
                destinations.size()
        );

        for (Destination destination
                : destinations.subList(start, end)) {

            catalog.add(
                    createDestinationCard(destination)
            );
        }

        totalLabel.setText(
                "Menampilkan " + (start + 1)
                + "-" + end
                + " dari " + destinations.size()
                + " hasil"
        );

        updatePagination();
    }

    // ==========================================
    // DESTINATION CARD
    // ==========================================

    private VerticalLayout createDestinationCard(
            Destination destination) {

        VerticalLayout card = new VerticalLayout();

        card.setWidthFull();
        card.setPadding(false);
        card.setSpacing(false);

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("overflow", "hidden")
                .set("border", "1px solid #dbeafe")
                .set("box-sizing", "border-box")
                .set("box-shadow",
                        "0 4px 16px rgba(0,0,0,0.05)");

        Div banner = new Div();

        banner.getStyle()
                .set("width", "100%")
                .set("height", "120px")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("background",
                        "linear-gradient(135deg, #ccfbf1, #bae6fd)");

        var icon = VaadinIcon.MAP_MARKER.create();

        icon.setSize("48px");
        icon.setColor(PRIMARY);

        banner.add(icon);

        VerticalLayout body = new VerticalLayout();

        body.setWidthFull();
        body.setPadding(true);
        body.setSpacing(true);

        body.getStyle()
                .set("box-sizing", "border-box")
                .set("flex-grow", "1");

        Span province = new Span(
                safeText(
                        destination.getProvinceName(),
                        "Provinsi belum tersedia"
                )
        );

        province.getStyle()
                .set("background", "#e0f2f1")
                .set("color", PRIMARY)
                .set("padding", "5px 10px")
                .set("border-radius", "20px")
                .set("font-size", "12px");

        Span rating = new Span(
                "★ " + formatRating(destination.getRating())
        );

        rating.getStyle()
                .set("color", "#b45309")
                .set("font-weight", "700");

        HorizontalLayout meta =
                new HorizontalLayout(province, rating);

        meta.setWidthFull();
        meta.setAlignItems(Alignment.CENTER);
        meta.setJustifyContentMode(
                JustifyContentMode.BETWEEN
        );

        meta.getStyle().set("flex-wrap", "wrap");

        H3 name = new H3(destination.getName());

        name.getStyle()
                .set("color", DARK)
                .set("margin", "4px 0");

        Span location = new Span(
                safeText(
                        destination.getLokasi(),
                        "Lokasi belum tersedia"
                )
        );

        location.getStyle()
                .set("color", MUTED)
                .set("font-size", "14px");

        Paragraph description = new Paragraph(
                safeText(
                        destination.getDeskripsi(),
                        "Deskripsi belum tersedia."
                )
        );

        description.getStyle()
                .set("color", MUTED)
                .set("font-size", "14px")
                .set("line-height", "1.6")
                .set("margin", "0")
                .set("display", "-webkit-box")
                .set("-webkit-line-clamp", "3")
                .set("-webkit-box-orient", "vertical")
                .set("overflow", "hidden");

        Div priceSection = new Div();

        priceSection.setWidthFull();

        priceSection.getStyle()
                .set("border-top", "1px solid #e2e8f0")
                .set("padding-top", "12px")
                .set("margin-top", "auto");

        Span priceLabel = new Span("Harga wisata");

        priceLabel.getStyle()
                .set("display", "block")
                .set("font-size", "12px")
                .set("color", MUTED);

        H3 price = new H3(
                formatHarga(destination.getHarga())
        );

        price.getStyle()
                .set("color", PRIMARY)
                .set("margin", "4px 0 10px");

        Button detailButton = new Button(
                "Lihat Detail",
                VaadinIcon.ARROW_RIGHT.create()
        );

        detailButton.setWidthFull();

        detailButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        detailButton.getStyle()
                .set("background", PRIMARY)
                .set("cursor", "pointer");

        detailButton.addClickListener(event ->
            getUI().ifPresent(ui ->
                ui.navigate(
                        DestinationDetailView.class,
                        destination.getDestinasiId()
                )
            )
        );

        priceSection.add(
                priceLabel,
                price,
                detailButton
        );

        body.add(
                meta,
                name,
                location,
                description,
                priceSection
        );

        card.add(banner, body);
        card.expand(body);

        return card;
    }

    // ==========================================
    // DESTINATION DETAIL DIALOG
    // ==========================================

    private void showDestinationDetail(int id) {

        try {

            Destination destination =
                    apiService.getDestinationById(id);

            Dialog dialog = new Dialog();

            dialog.setHeaderTitle(
                    destination.getName()
            );

            dialog.setWidth("600px");
            dialog.setMaxWidth("95vw");

            VerticalLayout detail =
                    new VerticalLayout();

            detail.setPadding(false);
            detail.setSpacing(true);

            detail.add(
                    createDetailRow(
                            "Provinsi",
                            destination.getProvinceName()
                    ),
                    createDetailRow(
                            "Lokasi",
                            destination.getLokasi()
                    ),
                    createDetailRow(
                            "Harga Wisata",
                            formatHarga(destination.getHarga())
                    ),
                    createDetailRow(
                            "Rating",
                            formatRating(destination.getRating())
                            + " / 5"
                    ),
                    createDetailRow(
                            "Deskripsi",
                            destination.getDeskripsi()
                    )
            );

            Button closeButton =
                    new Button("Tutup", event -> dialog.close());

            closeButton.addThemeVariants(
                    ButtonVariant.LUMO_PRIMARY
            );

            closeButton.getStyle()
                    .set("background", PRIMARY);

            dialog.add(detail);

            dialog.getFooter().add(closeButton);

            dialog.open();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError("Pengambilan detail terhenti.");

        } catch (IOException e) {

            showError(
                    "Gagal mengambil detail destinasi: "
                    + e.getMessage()
            );
        }
    }

    private Div createDetailRow(
            String label,
            String value) {

        Div row = new Div();

        Span title = new Span(label);

        title.getStyle()
                .set("font-weight", "700")
                .set("color", DARK)
                .set("display", "block");

        Paragraph text = new Paragraph(
                safeText(value, "Belum tersedia")
        );

        text.getStyle()
                .set("color", MUTED)
                .set("margin", "4px 0 12px")
                .set("white-space", "pre-wrap")
                .set("overflow-wrap", "anywhere");

        row.add(title, text);

        return row;
    }

    // ==========================================
    // PAGINATION
    // ==========================================

    private HorizontalLayout createPagination() {

        previousButton.addClickListener(event -> {

            if (currentPage > 1) {

                currentPage--;

                renderCatalog();
            }
        });

        nextButton.addClickListener(event -> {

            if (currentPage < getTotalPages()) {

                currentPage++;

                renderCatalog();
            }
        });

        pageLabel.getStyle()
                .set("font-weight", "600")
                .set("color", DARK);

        HorizontalLayout pagination =
                new HorizontalLayout(
                        previousButton,
                        pageLabel,
                        nextButton
                );

        pagination.setWidthFull();
        pagination.setAlignItems(Alignment.CENTER);
        pagination.setJustifyContentMode(
                JustifyContentMode.CENTER
        );

        pagination.getStyle()
                .set("padding", "20px 0")
                .set("flex-wrap", "wrap");

        return pagination;
    }

    private int getTotalPages() {

        return (int) Math.ceil(
                (double) destinations.size() / PAGE_SIZE
        );
    }

    private void updatePagination() {

        int totalPages = getTotalPages();

        boolean hasData = !loadFailed
                && totalPages > 0;

        pageLabel.setText(
                hasData
                        ? "Halaman " + currentPage
                            + " dari " + totalPages
                        : "Halaman 0 dari 0"
        );

        previousButton.setEnabled(
                hasData && currentPage > 1
        );

        nextButton.setEnabled(
                hasData && currentPage < totalPages
        );
    }

    // ==========================================
    // EMPTY STATE
    // ==========================================

    private void showEmptyState(
            String title,
            String message) {

        Div empty = new Div();

        empty.getStyle()
                .set("grid-column", "1 / -1")
                .set("text-align", "center")
                .set("padding", "50px 20px")
                .set("background", "white")
                .set("border-radius", "16px");

        var icon = VaadinIcon.SEARCH.create();

        icon.setSize("48px");
        icon.setColor(MUTED);

        H3 heading = new H3(title);

        heading.getStyle().set("color", DARK);

        Paragraph description =
                new Paragraph(message);

        description.getStyle().set("color", MUTED);

        empty.add(icon, heading, description);

        catalog.add(empty);
    }

    // ==========================================
    // FORMAT HELPERS
    // ==========================================

    private String formatHarga(BigDecimal harga) {

        if (harga == null) {
            return "Belum tersedia";
        }

        return rupiah.format(harga);
    }

    private String formatRating(BigDecimal rating) {

        return rating == null
                ? "-"
                : rating.toPlainString();
    }

    private String safeText(
            String value,
            String fallback) {

        return value == null || value.isBlank()
                ? fallback
                : value;
    }

    // ==========================================
    // ERROR HANDLING
    // ==========================================

    private void handleLoadFailure(String message) {

        destinations = new ArrayList<>();

        currentPage = 1;
        loadFailed = true;

        renderCatalog();

        showError(message);
    }

    private void showError(String message) {

        Notification notification =
                Notification.show(
                        message,
                        5000,
                        Notification.Position.TOP_CENTER
                );

        notification.addThemeVariants(
                NotificationVariant.LUMO_ERROR
        );
    }
}
