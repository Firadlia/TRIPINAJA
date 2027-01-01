package com.tripinaja.view;

import com.tripinaja.model.Transport;
import com.tripinaja.model.Province;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

@Route("transports/detail")
@PageTitle("Detail Transportasi | TRIPINAJA")
public class TransportDetailView
        extends VerticalLayout
        implements HasUrlParameter<Integer> {

    private static final String PRIMARY = "#087E8B";
    private static final String DARK = "#07576B";
    private static final String MUTED = "#64748B";
    private static final String BACKGROUND = "#F0F7F9";

    private final ApiService api = new ApiService();

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID"));

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public TransportDetailView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", BACKGROUND);

        rupiah.setMinimumFractionDigits(0);
        rupiah.setMaximumFractionDigits(2);
    }

    // ==========================================
    // LOAD TRANSPORT DETAIL
    // ==========================================

    @Override
    public void setParameter(
            BeforeEvent event,
            Integer parameter) {

        removeAll();

        add(createHeader());

        if (parameter == null || parameter <= 0) {

            showError("ID transportasi tidak valid.");

            return;
        }

        try {

            Transport item =
                    api.getTransportById(parameter);

            String provinceName =
                    resolveProvinceName(
                            item.getProvinceId());

            buildPage(item, provinceName);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError("Pengambilan data terhenti.");

        } catch (IOException e) {

            showError(
                    "Gagal memuat detail transportasi: "
                    + e.getMessage());
        }
    }

    // ==========================================
    // RESOLVE PROVINCE NAME
    // ==========================================

    private String resolveProvinceName(
            Integer provinceId)
            throws InterruptedException {

        if (provinceId == null || provinceId <= 0) {

            return "Provinsi belum tersedia";
        }

        try {

            for (Province province :
                    api.getProvinces()) {

                if (province.getProvinceId()
                        == provinceId) {

                    return province.getName();
                }
            }

        } catch (IOException e) {

            return "Nama provinsi gagal dimuat";
        }

        return "Provinsi belum tersedia";
    }

    // ==========================================
    // HEADER
    // ==========================================

    private HorizontalLayout createHeader() {

        H2 brand = new H2("TRIPINAJA");

        brand.getStyle()
                .set("color", "white")
                .set("margin", "0");

        Button catalog = new Button(
                "Katalog Transportasi",
                VaadinIcon.ARROW_LEFT.create());

        catalog.getStyle()
                .set("background", "white")
                .set("color", PRIMARY);

        catalog.addClickListener(e ->
                UI.getCurrent()
                        .navigate("transports"));

        HorizontalLayout header =
                new HorizontalLayout(
                        brand, catalog);

        header.setWidthFull();

        header.setAlignItems(
                Alignment.CENTER);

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
    // BUILD DETAIL PAGE
    // ==========================================

    private void buildPage(
            Transport item,
            String provinceName) {

        VerticalLayout content =
                new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1100px");

        content.getStyle()
                .set("margin", "0 auto")
                .set("box-sizing", "border-box");

        Button back = new Button(
                "Kembali ke Katalog Transportasi",
                VaadinIcon.ARROW_LEFT.create());

        back.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY);

        back.getStyle()
                .set("color", PRIMARY);

        back.addClickListener(e ->
                UI.getCurrent()
                        .navigate("transports"));

        // ======================================
        // MAIN DETAIL CARD
        // ======================================

        VerticalLayout card =
                new VerticalLayout();

        card.setWidthFull();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "20px")
                .set("box-shadow",
                        "0 4px 20px rgba(0,0,0,0.06)")
                .set("box-sizing", "border-box");

        Div banner = new Div();

        banner.setWidthFull();

        banner.getStyle()
                .set("height", "220px")
                .set("background",
                        "linear-gradient(135deg,"
                        + "#ccfbf1,#bae6fd)")
                .set("border-radius", "16px")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center");

        var transportIcon =
                getTransportIcon(
                        item.getJenis()).create();

        transportIcon.setSize("80px");
        transportIcon.setColor(PRIMARY);

        banner.add(transportIcon);

        Span category =
                new Span("TRANSPORTASI WISATA");

        category.getStyle()
                .set("color", PRIMARY)
                .set("font-weight", "600");

        H1 title = new H1(item.getJenis());

        title.getStyle()
                .set("color", DARK)
                .set("margin", "0")
                .set("overflow-wrap", "anywhere");

        Span provider =
                new Span(item.getProvider());

        provider.getStyle()
                .set("color", MUTED)
                .set("font-size", "18px")
                .set("overflow-wrap", "anywhere");

        HorizontalLayout location =
                new HorizontalLayout(
                        VaadinIcon.MAP_MARKER.create(),
                        new Span(provinceName));

        location.setAlignItems(
                Alignment.CENTER);

        location.getStyle()
                .set("color", MUTED);

        Span idLabel = new Span(
                "Transportasi #"
                + item.getTransportId());

        idLabel.getStyle()
                .set("color", MUTED);

        Span simulation = new Span(
                "Data Simulasi");

        simulation.getStyle()
                .set("background", "#FEF3C7")
                .set("color", "#92400E")
                .set("padding", "6px 12px")
                .set("border-radius", "20px")
                .set("font-weight", "600");

        // ======================================
        // TRANSPORT METRICS
        // ======================================

        Div information = new Div();

        information.setWidthFull();

        information.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit,"
                        + "minmax(min(100%,220px),1fr))")
                .set("gap", "16px");

        information.add(

                createMetric(
                        "Estimasi Biaya",
                        rupiah.format(
                                item.getHarga()),
                        VaadinIcon.WALLET,
                        PRIMARY),

                createMetric(
                        "Jenis Transportasi",
                        item.getJenis(),
                        getTransportIcon(
                                item.getJenis()),
                        PRIMARY),

                createMetric(
                        "Provinsi",
                        provinceName,
                        VaadinIcon.MAP_MARKER,
                        PRIMARY),

                createMetric(
                        "Sumber Data",
                        "Katalog Simulasi",
                        VaadinIcon.INFO_CIRCLE,
                        "#B45309")
        );

        card.add(
                banner,
                category,
                title,
                provider,
                location,
                idLabel,
                simulation,
                information
        );

        // ======================================
        // TRANSPORT INFORMATION
        // ======================================

        VerticalLayout description =
                new VerticalLayout();

        description.setWidthFull();

        description.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("box-sizing", "border-box");

        H2 descriptionTitle =
                new H2("Informasi Transportasi");

        descriptionTitle.getStyle()
                .set("color", DARK);

        Paragraph descriptionText =
                new Paragraph(
                        item.getJenis()
                        + " merupakan salah satu "
                        + "pilihan transportasi dalam "
                        + "katalog TRIPINAJA untuk wilayah "
                        + provinceName
                        + ". Estimasi biaya yang "
                        + "tercatat dalam katalog adalah "
                        + rupiah.format(item.getHarga())
                        + " per pilihan transportasi.");

        H3 usageTitle =
                new H3("Kegunaan Transportasi");

        usageTitle.getStyle()
                .set("color", DARK);

        Paragraph usageText =
                new Paragraph(
                        getTransportDescription(
                                item.getJenis()));

        description.add(
                descriptionTitle,
                descriptionText,
                usageTitle,
                usageText
        );

        // ======================================
        // ITINERARY INFORMATION
        // ======================================

        VerticalLayout itineraryInfo =
                new VerticalLayout();

        itineraryInfo.setWidthFull();

        itineraryInfo.getStyle()
                .set("background", "#E5F3F5")
                .set("border-radius", "16px")
                .set("box-sizing", "border-box");

        H2 itineraryTitle =
                new H2("Gunakan dalam Itinerary");

        itineraryTitle.getStyle()
                .set("color", DARK);

        Paragraph itineraryText =
                new Paragraph(
                        "Transportasi ini dapat "
                        + "ditambahkan melalui halaman "
                        + "detail itinerary dengan memilih "
                        + "hari perjalanan yang sesuai. "
                        + "Estimasi biaya transportasi "
                        + "akan dihitung ke dalam "
                        + "total biaya perjalanan.");

        Paragraph budgetText =
                new Paragraph(
                        "Biaya transportasi dihitung "
                        + "satu kali untuk setiap pilihan "
                        + "transportasi pada hari yang "
                        + "dipilih.");

        itineraryInfo.add(
                itineraryTitle,
                itineraryText,
                budgetText
        );

        // ======================================
        // SIMULATION DISCLAIMER
        // ======================================

        VerticalLayout disclaimer =
                new VerticalLayout();

        disclaimer.setWidthFull();

        disclaimer.getStyle()
                .set("background", "#FFFBEB")
                .set("border", "1px solid #FDE68A")
                .set("border-radius", "12px")
                .set("box-sizing", "border-box");

        H3 disclaimerTitle =
                new H3("Informasi Penting");

        disclaimerTitle.getStyle()
                .set("color", "#92400E")
                .set("margin", "0");

        Paragraph disclaimerText =
                new Paragraph(
                        "Nama provider dan harga "
                        + "transportasi merupakan data "
                        + "simulasi untuk membantu "
                        + "perencanaan perjalanan. "
                        + "Informasi ini bukan tarif aktual, "
                        + "jadwal keberangkatan, informasi "
                        + "ketersediaan real-time, "
                        + "atau layanan reservasi.");

        disclaimerText.getStyle()
                .set("color", "#92400E");

        disclaimer.add(
                disclaimerTitle,
                disclaimerText
        );

        // ======================================
        // RETURN BUTTON
        // ======================================

        Button returnButton = new Button(
                "Jelajahi Transportasi Lain",
                VaadinIcon.ARROW_LEFT.create());

        returnButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        returnButton.getStyle()
                .set("background", PRIMARY);

        returnButton.addClickListener(e ->
                UI.getCurrent()
                        .navigate("transports"));

        // ======================================
        // FOOTER
        // ======================================

        Paragraph footer = new Paragraph(
                "\u00A9 2026 TRIPINAJA - "
                + "Smart Travel Itinerary Planner");

        footer.setWidthFull();

        footer.getStyle()
                .set("text-align", "center")
                .set("color", MUTED)
                .set("padding", "20px 0");

        content.add(
                back,
                card,
                description,
                itineraryInfo,
                disclaimer,
                returnButton,
                footer
        );

        add(content);
    }

    // ==========================================
    // METRIC COMPONENT
    // ==========================================

    private Div createMetric(
            String label,
            String value,
            VaadinIcon iconType,
            String color) {

        Div metric = new Div();

        metric.getStyle()
                .set("background", "#E5F3F5")
                .set("border-radius", "12px")
                .set("padding", "20px")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "10px")
                .set("box-sizing", "border-box");

        var icon = iconType.create();

        icon.setColor(color);
        icon.setSize("24px");

        Span labelText = new Span(label);

        labelText.getStyle()
                .set("color", MUTED);

        Span valueText = new Span(value);

        valueText.getStyle()
                .set("color", color)
                .set("font-size", "20px")
                .set("font-weight", "600")
                .set("overflow-wrap", "anywhere");

        metric.add(
                icon,
                labelText,
                valueText
        );

        return metric;
    }

    // ==========================================
    // TRANSPORT ICON
    // ==========================================

    private VaadinIcon getTransportIcon(
            String jenis) {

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
    // TRANSPORT DESCRIPTION
    // ==========================================

    private String getTransportDescription(
            String jenis) {

        if (jenis == null) {

            return "Pilihan transportasi untuk "
                    + "mendukung mobilitas perjalanan.";
        }

        return switch (jenis) {

            case "Bus" ->
                "Bus dapat menjadi pilihan "
                + "transportasi bersama untuk "
                + "perjalanan dalam kota maupun "
                + "antarwilayah, bergantung pada "
                + "rute yang tersedia.";

            case "Sewa Motor" ->
                "Sewa motor dapat mendukung "
                + "mobilitas perjalanan yang lebih "
                + "fleksibel untuk mengunjungi "
                + "berbagai destinasi wisata.";

            case "Sewa Mobil" ->
                "Sewa mobil dapat menjadi pilihan "
                + "untuk perjalanan keluarga atau "
                + "kelompok yang membutuhkan "
                + "ruang dan fleksibilitas.";

            case "Taksi" ->
                "Taksi dapat digunakan untuk "
                + "perjalanan menuju destinasi, "
                + "penginapan, atau titik "
                + "keberangkatan lainnya.";

            case "Shuttle / Travel" ->
                "Shuttle atau travel dapat menjadi "
                + "alternatif perjalanan bersama "
                + "antara titik keberangkatan "
                + "dan tujuan tertentu.";

            default ->
                "Pilihan transportasi untuk "
                + "mendukung mobilitas perjalanan.";
        };
    }

    // ==========================================
    // ERROR HANDLING
    // ==========================================

    private void showError(String message) {

        VerticalLayout error =
                new VerticalLayout();

        error.setWidthFull();
        error.setMaxWidth("800px");

        error.getStyle()
                .set("margin", "32px auto")
                .set("background", "white")
                .set("border-radius", "16px")
                .set("box-sizing", "border-box");

        H2 title = new H2(
                "Detail Transportasi Tidak Tersedia");

        title.getStyle()
                .set("color", DARK);

        Button back = new Button(
                "Kembali ke Katalog",
                VaadinIcon.ARROW_LEFT.create());

        back.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        back.getStyle()
                .set("background", PRIMARY);

        back.addClickListener(e ->
                UI.getCurrent()
                        .navigate("transports"));

        error.add(
                title,
                new Paragraph(message),
                back
        );

        add(error);
    }
}