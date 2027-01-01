
package com.tripinaja.view;

import com.tripinaja.model.Destination;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

@Route("destinations/detail")
@PageTitle("Detail Destinasi | TRIPINAJA")
public class DestinationDetailView extends VerticalLayout
        implements HasUrlParameter<Integer> {

    private static final String PRIMARY = "#087b91";
    private static final String DARK = "#07576b";
    private static final String MUTED = "#64748b";
    private static final String BACKGROUND = "#f0f9fa";

    private final ApiService apiService = new ApiService();

    private final VerticalLayout content =
            new VerticalLayout();

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID")
            );

    public DestinationDetailView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background", BACKGROUND)
                .set("box-sizing", "border-box");

        rupiah.setMaximumFractionDigits(0);
        rupiah.setMinimumFractionDigits(0);

        createHeader();

        content.setWidthFull();
        content.setMaxWidth("1100px");
        content.setPadding(true);
        content.setSpacing(true);

        content.getStyle()
                .set("margin", "0 auto")
                .set("box-sizing", "border-box");

        add(content);
    }

    // ==========================================
    // MENGAMBIL PARAMETER ID DARI URL
    // ==========================================

    @Override
    public void setParameter(
            BeforeEvent event,
            Integer id) {

        content.removeAll();

        if (id == null || id <= 0) {

            showError(
                    "ID destinasi tidak valid.",
                    null
            );

            return;
        }

        loadDestination(id);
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

        Button backButton = createBackButton();

        backButton.getStyle()
                .set("background", "white")
                .set("color", PRIMARY);

        HorizontalLayout header =
                new HorizontalLayout(
                        brand,
                        backButton
                );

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

    private Button createBackButton() {

        Button button = new Button(
                "Kembali ke Destinasi",
                VaadinIcon.ARROW_LEFT.create()
        );

        button.getStyle()
                .set("cursor", "pointer");

        button.addClickListener(event ->
                getUI().ifPresent(ui ->
                        ui.navigate("destinations")
                )
        );

        return button;
    }

    // ==========================================
    // LOAD DETAIL DARI BACKEND
    // ==========================================

    private void loadDestination(int id) {

        content.removeAll();

        try {

            Destination destination =
                    apiService.getDestinationById(id);

            renderDestination(destination);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError(
                    "Pengambilan detail destinasi terhenti.",
                    id
            );

        } catch (IOException e) {

            showError(
                    "Gagal mengambil detail destinasi: "
                    + e.getMessage(),
                    id
            );
        }
    }

    // ==========================================
    // MENAMPILKAN DETAIL DESTINASI
    // ==========================================

    private void renderDestination(
            Destination destination) {

        content.removeAll();

        content.add(
                createHero(destination),
                createInformationGrid(destination),
                createDescription(destination),
                createItinerarySection()
        );
    }

    // ==========================================
    // HERO SECTION
    // ==========================================

    private Div createHero(
            Destination destination) {

        Div hero = new Div();

        hero.setWidthFull();

        hero.getStyle()
                .set("background",
                        "linear-gradient(120deg, #07576b, #0d9488)")
                .set("border-radius", "20px")
                .set("padding", "clamp(24px, 5vw, 48px)")
                .set("box-sizing", "border-box")
                .set("color", "white");

        Span province = new Span(
                "EXPLORE INDONESIA · "
                + safeText(
                        destination.getProvinceName(),
                        "Indonesia"
                ).toUpperCase(Locale.ROOT)
        );

        province.getStyle()
                .set("font-size", "13px")
                .set("letter-spacing", "2px")
                .set("font-weight", "700")
                .set("color", "#ccfbf1");

        H1 title = new H1(
                destination.getName()
        );

        title.getStyle()
                .set("color", "white")
                .set("font-size",
                        "clamp(28px, 5vw, 46px)")
                .set("margin", "16px 0")
                .set("overflow-wrap", "anywhere");

        var locationIcon =
                VaadinIcon.MAP_MARKER.create();

        locationIcon.setColor("#ccfbf1");

        Span location = new Span(
                safeText(
                        destination.getLokasi(),
                        "Lokasi belum tersedia"
                )
        );

        HorizontalLayout locationRow =
                new HorizontalLayout(
                        locationIcon,
                        location
                );

        locationRow.setAlignItems(Alignment.CENTER);

        Span rating = new Span(
                destination.getRating() == null
                        ? "Rating belum tersedia"
                        : "★ "
                        + formatRating(
                                destination.getRating()
                        )
                        + " / 5"
        );

        rating.getStyle()
                .set("display", "inline-block")
                .set("color", "#fde68a")
                .set("font-weight", "700")
                .set("margin-top", "16px");

        hero.add(
                province,
                title,
                locationRow,
                rating
        );

        return hero;
    }

    // ==========================================
    // INFORMASI UTAMA
    // ==========================================

    private Div createInformationGrid(
            Destination destination) {

        Div grid = new Div();

        grid.setWidthFull();

        grid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 220px), 1fr))")
                .set("gap", "16px");

        grid.add(
                createInfoCard(
                        VaadinIcon.WALLET,
                        "Harga Wisata",
                        formatHarga(destination.getHarga())
                ),
                createInfoCard(
                        VaadinIcon.MAP_MARKER,
                        "Provinsi",
                        safeText(
                                destination.getProvinceName(),
                                "Belum tersedia"
                        )
                ),
                createInfoCard(
                        VaadinIcon.STAR,
                        "Rating",
                        destination.getRating() == null
                                ? "Belum tersedia"
                                : formatRating(
                                        destination.getRating()
                                ) + " / 5"
                )
        );

        return grid;
    }

    private Div createInfoCard(
            VaadinIcon vaadinIcon,
            String label,
            String value) {

        Div card = createWhitePanel();

        var icon = vaadinIcon.create();

        icon.setSize("28px");
        icon.setColor(PRIMARY);

        Span caption = new Span(label);

        caption.getStyle()
                .set("display", "block")
                .set("color", MUTED)
                .set("font-size", "14px")
                .set("margin-top", "12px");

        H3 heading = new H3(value);

        heading.getStyle()
                .set("color", DARK)
                .set("margin", "8px 0 0")
                .set("overflow-wrap", "anywhere");

        card.add(
                icon,
                caption,
                heading
        );

        return card;
    }

    // ==========================================
    // DESKRIPSI DESTINASI
    // ==========================================

    private Div createDescription(
            Destination destination) {

        Div panel = createWhitePanel();

        H2 title = new H2("Tentang Destinasi");

        title.getStyle()
                .set("color", DARK)
                .set("margin-top", "0");

        Paragraph description = new Paragraph(
                safeText(
                        destination.getDeskripsi(),
                        "Deskripsi belum tersedia."
                )
        );

        description.getStyle()
                .set("color", MUTED)
                .set("line-height", "1.8")
                .set("white-space", "pre-wrap")
                .set("overflow-wrap", "anywhere");

        H3 locationTitle = new H3("Lokasi Wisata");

        locationTitle.getStyle()
                .set("color", DARK);

        Paragraph location = new Paragraph(
                safeText(
                        destination.getLokasi(),
                        "Lokasi belum tersedia."
                )
        );

        location.getStyle()
                .set("color", MUTED)
                .set("overflow-wrap", "anywhere");

        panel.add(
                title,
                description,
                locationTitle,
                location
        );

        return panel;
    }

    // ==========================================
    // NAVIGASI FITUR ITINERARY
    // ==========================================

    private Div createItinerarySection() {

        Div panel = createWhitePanel();

        H2 title = new H2(
                "Rencanakan Perjalananmu"
        );

        title.getStyle()
                .set("color", DARK)
                .set("margin-top", "0");

        Paragraph description = new Paragraph(
                "Susun rencana perjalananmu dan "
                + "tambahkan destinasi pilihan melalui "
                + "halaman detail itinerary."
        );

        description.getStyle()
                .set("color", MUTED);

        Button itineraryButton = new Button(
                "Buka Itinerary",
                VaadinIcon.CALENDAR.create()
        );

        itineraryButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        // Navigasi menuju halaman itinerary.
        itineraryButton.addClickListener(event ->
                getUI().ifPresent(ui ->
                        ui.navigate("traveler/itineraries")
                )
        );

        Span information = new Span(
                "Pilih itinerary dan hari perjalanan untuk menambahkan destinasi."
        );

        information.getStyle()
                .set("display", "block")
                .set("font-size", "13px")
                .set("color", MUTED)
                .set("margin-top", "8px");

        panel.add(
                title,
                description,
                itineraryButton,
                information
        );

        return panel;
    }

    // ==========================================
    // PANEL STYLE
    // ==========================================

    private Div createWhitePanel() {

        Div panel = new Div();

        panel.setWidthFull();

        panel.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("border", "1px solid #dbeafe")
                .set("box-shadow",
                        "0 4px 16px rgba(0,0,0,0.04)");

        return panel;
    }

    // ==========================================
    // ERROR STATE
    // ==========================================

    private void showError(
            String message,
            Integer id) {

        content.removeAll();

        Div panel = createWhitePanel();

        panel.getStyle()
                .set("text-align", "center")
                .set("padding", "48px 24px");

        var icon = VaadinIcon.WARNING.create();

        icon.setSize("48px");
        icon.setColor(MUTED);

        H2 title = new H2(
                "Detail Destinasi Tidak Tersedia"
        );

        title.getStyle()
                .set("color", DARK);

        Paragraph description =
                new Paragraph(message);

        description.getStyle()
                .set("color", MUTED);

        HorizontalLayout actions =
                new HorizontalLayout();

        actions.setWidthFull();

        actions.setJustifyContentMode(
                JustifyContentMode.CENTER
        );

        actions.getStyle()
                .set("flex-wrap", "wrap");

        actions.add(createBackButton());

        if (id != null && id > 0) {

            Button retryButton = new Button(
                    "Coba Lagi",
                    VaadinIcon.REFRESH.create()
            );

            retryButton.addThemeVariants(
                    ButtonVariant.LUMO_PRIMARY
            );

            retryButton.addClickListener(event ->
                    loadDestination(id)
            );

            actions.add(retryButton);
        }

        panel.add(
                icon,
                title,
                description,
                actions
        );

        content.add(panel);
    }

    // ==========================================
    // FORMAT HELPERS
    // ==========================================

    private String formatHarga(BigDecimal harga) {

        return harga == null
                ? "Belum tersedia"
                : rupiah.format(harga);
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
}
