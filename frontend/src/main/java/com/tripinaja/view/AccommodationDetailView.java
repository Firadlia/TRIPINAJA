
package com.tripinaja.view;

import com.tripinaja.model.Accommodation;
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
import java.util.Map;

@Route("accommodations/detail")
@PageTitle("Detail Akomodasi | TRIPINAJA")
public class AccommodationDetailView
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

    public AccommodationDetailView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", BACKGROUND);

        rupiah.setMinimumFractionDigits(0);
        rupiah.setMaximumFractionDigits(2);
    }

    @Override
    public void setParameter(
            BeforeEvent event, Integer parameter) {

        removeAll();

        add(createHeader());

        if (parameter == null || parameter <= 0) {

            showError("ID akomodasi tidak valid.");

            return;
        }

        try {

            Accommodation item = api
                    .getAccommodations(
                            Map.<String, String>of())
                    .stream()
                    .filter(a -> a.getAccommodationId()
                            == parameter)
                    .findFirst()
                    .orElse(null);

            if (item == null) {

                showError("Akomodasi tidak ditemukan.");

                return;
            }

            String provinceName =
                    "Provinsi belum tersedia";

            if (item.getProvinceId() != null) {

                for (Province province :
                        api.getProvinces()) {

                    if (province.getProvinceId()
                            == item.getProvinceId()) {

                        provinceName = province.getName();

                        break;
                    }
                }
            }

            buildPage(item, provinceName);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError("Pengambilan data terhenti.");

        } catch (IOException e) {

            showError(
                    "Gagal memuat detail akomodasi: "
                    + e.getMessage());
        }
    }

    private HorizontalLayout createHeader() {

        H2 brand = new H2("TRIPINAJA");

        brand.getStyle()
                .set("color", "white")
                .set("margin", "0");

        Button catalog = new Button(
                "Katalog Akomodasi",
                VaadinIcon.ARROW_LEFT.create());

        catalog.getStyle()
                .set("background", "white")
                .set("color", PRIMARY);

        catalog.addClickListener(e ->
                UI.getCurrent()
                        .navigate("accommodations"));

        HorizontalLayout header =
                new HorizontalLayout(brand, catalog);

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

    private void buildPage(
            Accommodation item,
            String provinceName) {

        VerticalLayout content = new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1100px");

        content.getStyle()
                .set("margin", "0 auto")
                .set("box-sizing", "border-box");

        Button back = new Button(
                "Kembali ke Katalog Akomodasi",
                VaadinIcon.ARROW_LEFT.create());

        back.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY);

        back.getStyle().set("color", PRIMARY);

        back.addClickListener(e ->
                UI.getCurrent()
                        .navigate("accommodations"));

        VerticalLayout card = new VerticalLayout();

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

        var bedIcon = VaadinIcon.BED.create();

        bedIcon.setSize("80px");
        bedIcon.setColor(PRIMARY);

        banner.add(bedIcon);

        Span category = new Span("AKOMODASI WISATA");

        category.getStyle()
                .set("color", PRIMARY)
                .set("font-weight", "600");

        H1 title = new H1(item.getName());

        title.getStyle()
                .set("color", DARK)
                .set("margin", "0")
                .set("overflow-wrap", "anywhere");

        HorizontalLayout location =
                new HorizontalLayout(
                        VaadinIcon.MAP_MARKER.create(),
                        new Span(item.getLokasi()));

        location.setAlignItems(Alignment.CENTER);

        location.getStyle().set("color", MUTED);

        Span idLabel = new Span(
                "Akomodasi #"
                + item.getAccommodationId());

        idLabel.getStyle().set("color", MUTED);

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
                        "Harga per Malam",
                        rupiah.format(
                                item.getHargaPerMalam()),
                        VaadinIcon.WALLET,
                        PRIMARY),

                createMetric(
                        "Rating Penginapan",
                        item.getRating()
                                .toPlainString() + " / 5",
                        VaadinIcon.STAR,
                        "#B45309"),

                createMetric(
                        "Ketersediaan",
                        item.getAvailabilityLabel(),
                        VaadinIcon.CHECK_CIRCLE,
                        item.isAvailable()
                                ? "#15803D"
                                : "#B91C1C"),

                createMetric(
                        "Provinsi",
                        provinceName,
                        VaadinIcon.MAP_MARKER,
                        PRIMARY)
        );

        card.add(
                banner,
                category,
                title,
                location,
                idLabel,
                information);

        VerticalLayout description =
                new VerticalLayout();

        description.setWidthFull();

        description.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("box-sizing", "border-box");

        H2 descriptionTitle =
                new H2("Informasi Penginapan");

        descriptionTitle.getStyle()
                .set("color", DARK);

        Paragraph descriptionText = new Paragraph(
                item.getName()
                + " merupakan pilihan akomodasi "
                + "dalam katalog TRIPINAJA yang "
                + "berlokasi di "
                + item.getLokasi()
                + ". Estimasi biaya penginapan "
                + "per malam adalah "
                + rupiah.format(
                        item.getHargaPerMalam())
                + ".");

        Paragraph itineraryInfo = new Paragraph(
                "Akomodasi dapat ditambahkan melalui "
                + "halaman detail itinerary dengan "
                + "memilih hari perjalanan dan "
                + "jumlah malam menginap.");

        Paragraph disclaimer = new Paragraph(
                "Harga, rating, dan status ketersediaan "
                + "bersumber dari katalog TRIPINAJA. "
                + "Informasi ini bukan konfirmasi "
                + "reservasi atau ketersediaan real-time.");

        disclaimer.getStyle()
                .set("color", MUTED)
                .set("font-size", "14px");

        description.add(
                descriptionTitle,
                descriptionText,
                itineraryInfo,
                disclaimer);

        Button returnButton = new Button(
                "Jelajahi Akomodasi Lain",
                VaadinIcon.ARROW_LEFT.create());

        returnButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        returnButton.getStyle()
                .set("background", PRIMARY);

        returnButton.addClickListener(e ->
                UI.getCurrent()
                        .navigate("accommodations"));

        Paragraph footer = new Paragraph(
                "© 2026 TRIPINAJA - "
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
                returnButton,
                footer);

        add(content);
    }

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

        metric.add(icon, labelText, valueText);

        return metric;
    }

    private void showError(String message) {

        VerticalLayout error = new VerticalLayout();

        error.setWidthFull();
        error.setMaxWidth("800px");

        error.getStyle()
                .set("margin", "32px auto")
                .set("background", "white")
                .set("border-radius", "16px")
                .set("box-sizing", "border-box");

        H2 title = new H2(
                "Detail Akomodasi Tidak Tersedia");

        title.getStyle()
                .set("color", DARK);

        Button back = new Button(
                "Kembali ke Katalog",
                VaadinIcon.ARROW_LEFT.create());

        back.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY);

        back.getStyle().set("background", PRIMARY);

        back.addClickListener(e ->
                UI.getCurrent()
                        .navigate("accommodations"));

        error.add(
                title,
                new Paragraph(message),
                back);

        add(error);
    }
}
