package com.tripinaja.view;

import com.tripinaja.model.User;
import com.tripinaja.model.Province;
import com.tripinaja.service.ApiService;

import tools.jackson.databind.JsonNode;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.VaadinSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;

@Route("traveler/recommendation")
@PageTitle("Smart Recommendation | TRIPINAJA")
public class SmartRecommendationView extends VerticalLayout
        implements BeforeEnterObserver {

    private static final String PRIMARY = "#087E8B";
    private static final String BACKGROUND = "#F0F7F9";
    private static final String SECONDARY = "#64748B";

    private final ApiService apiService = new ApiService();

    private final ComboBox<Province> province =
            new ComboBox<>("Provinsi Tujuan");

    private final TextField duration =
            new TextField("Durasi Perjalanan (Hari)");

    private final TextField budget =
            new TextField("Budget Perjalanan (Rp)");

    private final TextArea preference =
            new TextArea("Preferensi Wisata");

    private final VerticalLayout result =
            new VerticalLayout();

    private User currentUser;

    private JsonNode currentRecommendation;

    public SmartRecommendationView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", BACKGROUND);
    }

    // ==========================================
    // AUTHENTICATION
    // ==========================================

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        removeAll();

        currentRecommendation = null;

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {

            event.rerouteTo("login");
            return;
        }

        if (!user.isTraveler()) {

            event.rerouteTo("");
            return;
        }

        try {

            JsonNode profile =
                    apiService.getTravelerProfile(
                            user.getAccessToken()
                    );

            if (profile.path("id").asInt()
                    != user.getId()) {

                clearAuthentication();

                event.rerouteTo("login");
                return;
            }

            currentUser = user;

            List<Province> provinces =
                    apiService.getProvinces();

            buildPage(
                    provinces,
                    profile.path("preference").asText("")
            );

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                clearAuthentication();

                event.rerouteTo("login");

            } else {

                showUnavailable();
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showUnavailable();

        } catch (IOException e) {

            showUnavailable();
        }
    }

    // ==========================================
    // PAGE LAYOUT
    // ==========================================

    private void buildPage(
            List<Province> provinces,
            String savedPreference) {

        H2 brand = new H2("TRIPINAJA");

        brand.getStyle()
                .set("color", "white")
                .set("margin", "0");

        Button back = new Button(
                "Dashboard",
                e -> UI.getCurrent()
                        .navigate("traveler/dashboard")
        );

        back.getStyle()
                .set("background", "white")
                .set("color", PRIMARY);

        HorizontalLayout header =
                new HorizontalLayout(brand, back);

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.expand(brand);

        header.getStyle()
                .set("background", PRIMARY)
                .set("padding", "16px 24px")
                .set("box-sizing", "border-box");

        VerticalLayout content =
                new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1100px");

        content.getStyle()
                .set("margin", "0 auto")
                .set("padding", "24px")
                .set("box-sizing", "border-box");

        H1 title = new H1("Smart Recommendation");

        title.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0");

        Paragraph subtitle = new Paragraph(
                "Temukan rekomendasi perjalanan sesuai "
                + "preferensi, lokasi, durasi, dan anggaranmu."
        );

        subtitle.getStyle()
                .set("color", SECONDARY);

        content.add(
                title,
                subtitle,
                createInputCard(
                        provinces,
                        savedPreference
                )
        );

        result.setWidthFull();
        result.setPadding(false);
        result.removeAll();

        result.add(
                new Paragraph(
                        "Hasil rekomendasi akan tampil di sini."
                )
        );

        content.add(result);

        add(header, content);
    }

    // ==========================================
    // INPUT FORM
    // ==========================================

    private VerticalLayout createInputCard(
            List<Province> provinces,
            String savedPreference) {

        VerticalLayout card = createCard();

        H2 heading =
                new H2("Rencanakan Perjalananmu");

        heading.getStyle().set("color", PRIMARY);

        province.setItems(provinces);

        province.setItemLabelGenerator(
                Province::getName
        );

        province.setPlaceholder(
                "Pilih provinsi tujuan"
        );

        province.setWidthFull();

        duration.setValue("3");
        duration.setMaxLength(2);
        duration.setWidthFull();

        duration.setHelperText(
                "Jumlah hari harus sesuai destinasi tersedia."
        );

        budget.setValue("1000000");
        budget.setMaxLength(10);
        budget.setWidthFull();

        budget.setHelperText(
                "Masukkan angka tanpa titik atau koma."
        );

        preference.setWidthFull();
        preference.setMaxLength(255);

        preference.setValue(
                savedPreference == null
                        ? ""
                        : savedPreference
        );

        preference.setHelperText(
                "Diambil dari profil dan dapat disesuaikan."
        );

        preference.setPlaceholder(
                "Contoh: pantai, alam, sejarah, budaya"
        );

        HorizontalLayout numericFields =
                new HorizontalLayout(duration, budget);

        numericFields.setWidthFull();

        numericFields.getStyle()
                .set("flex-wrap", "wrap");

        duration.getStyle()
                .set("flex", "1 1 200px");

        budget.getStyle()
                .set("flex", "1 1 200px");

        Button generate = new Button(
                "Buat Rekomendasi",
                e -> generateRecommendation()
        );

        generate.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        generate.getStyle()
                .set("background", PRIMARY);

        generate.setWidthFull();

        // Hapus preview lama jika parameter berubah.

        province.addValueChangeListener(
                e -> invalidateRecommendation()
        );

        duration.addValueChangeListener(
                e -> invalidateRecommendation()
        );

        budget.addValueChangeListener(
                e -> invalidateRecommendation()
        );

        preference.addValueChangeListener(
                e -> invalidateRecommendation()
        );

        card.add(
                heading,
                province,
                numericFields,
                preference,
                generate
        );

        return card;
    }

    // ==========================================
    // GENERATE RECOMMENDATION
    // ==========================================

    private void generateRecommendation() {

        currentRecommendation = null;
        result.removeAll();

        if (province.getValue() == null) {

            showError("Pilih provinsi tujuan.");
            return;
        }

        int days;
        long amount;

        try {

            days = Integer.parseInt(
                    duration.getValue().strip()
            );

            amount = Long.parseLong(
                    budget.getValue().strip()
            );

        } catch (NumberFormatException e) {

            showError(
                    "Durasi dan budget harus berupa angka."
            );

            return;
        }

        if (days < 1 || days > 30) {

            showError(
                    "Durasi harus antara 1 sampai 30 hari."
            );

            return;
        }

        if (amount < 1 || amount > 1000000000L) {

            showError(
                    "Budget harus antara Rp1 dan Rp1 miliar."
            );

            return;
        }

        try {

            currentRecommendation =
                    apiService.generateRecommendation(
                            province.getValue()
                                    .getProvinceId(),
                            days,
                            amount,
                            preference.getValue(),
                            currentUser.getAccessToken()
                    );

            renderRecommendation(
                    currentRecommendation
            );

            Notification.show(
                    "Rekomendasi berhasil dibuat."
            );

        } catch (ApiService.ApiException e) {

            handleApiError(e);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError(
                    "Proses rekomendasi terhenti."
            );

        } catch (IOException e) {

            showError(
                    "Tidak dapat menghubungi layanan rekomendasi."
            );
        }
    }

    // ==========================================
    // RENDER RECOMMENDATION
    // ==========================================

    private void renderRecommendation(JsonNode data) {

        result.removeAll();

        H2 heading =
                new H2("Hasil Rekomendasi");

        heading.getStyle().set("color", PRIMARY);

        result.add(heading);

        VerticalLayout summary = createCard();

        H2 tripName = new H2(
                "Liburan ke "
                + data.path("province_name").asText()
        );

        tripName.getStyle()
                .set("color", PRIMARY);

        Paragraph tripDuration = new Paragraph(
                data.path("duration").asInt()
                + " hari "
                + data.path("nights").asInt()
                + " malam"
        );

        H2 total = new H2(
                rupiah(data.path("total_cost"))
        );

        total.getStyle().set("color", PRIMARY);

        double usage =
                data.path("budget_usage").asDouble();

        ProgressBar progress = new ProgressBar();

        progress.setMin(0);
        progress.setMax(1);

        progress.setValue(
                Math.max(
                        0,
                        Math.min(1, usage / 100)
                )
        );

        progress.setWidthFull();

        Span status = new Span(
                "Sesuai anggaran"
        );

        status.getStyle()
                .set("color", "#15803D")
                .set("font-weight", "600");

        summary.add(
                tripName,
                tripDuration,
                new Span("Estimasi Total Biaya"),
                total,
                status,
                costLine(
                        "Budget",
                        data.path("budget")
                ),
                costLine(
                        "Sisa Budget",
                        data.path("remaining_budget")
                ),
                progress,
                new Span(
                        "Penggunaan budget: "
                        + decimal(usage)
                        + "%"
                ),
                new Span(
                        "Rata-rata skor rekomendasi: "
                        + decimal(
                                data.path("average_score")
                                        .asDouble()
                        )
                        + "/100"
                )
        );

        result.add(summary);

        // Daily destination recommendation.

        for (JsonNode day : data.path("days")) {

            JsonNode destination =
                    day.path("destination");

            VerticalLayout dayCard = createCard();

            H3 dayTitle = new H3(
                    "Hari ke-"
                    + day.path("hari_ke").asInt()
            );

            dayTitle.getStyle()
                    .set("color", PRIMARY);

            H3 destinationName = new H3(
                    destination.path("name").asText()
            );

            Span location = new Span(
                    destination.path("lokasi").asText()
            );

            location.getStyle()
                    .set("color", SECONDARY);

            Paragraph description = new Paragraph(
                    destination.path("deskripsi")
                            .asText("")
            );

            Span score = new Span(
                    "Skor rekomendasi: "
                    + decimal(
                            destination.path("score")
                                    .asDouble()
                    )
                    + "/100"
            );

            score.getStyle()
                    .set("color", PRIMARY)
                    .set("font-weight", "600");

            Paragraph reason = new Paragraph(
                    destination.path("reason").asText()
            );

            dayCard.add(
                    dayTitle,
                    destinationName,
                    location,
                    description,
                    new Span(
                            "Rating: "
                            + destination.path("rating")
                                    .asText()
                            + "/5"
                    ),
                    costLine(
                            "Biaya destinasi",
                            destination.path("harga")
                    ),
                    score,
                    reason
            );

            result.add(dayCard);
        }

        // Accommodation and transport.

        VerticalLayout services = createCard();

        services.add(
                new H2("Akomodasi dan Transportasi")
        );

        JsonNode accommodation =
                data.path("accommodation");

        if (accommodation.isObject()) {

            services.add(
                    new H3(
                            accommodation.path("name")
                                    .asText()
                    ),
                    new Span(
                            accommodation.path("lokasi")
                                    .asText()
                    ),
                    costLine(
                            "Harga per malam",
                            accommodation.path(
                                    "harga_per_malam"
                            )
                    ),
                    new Span(
                            "Jumlah malam: "
                            + data.path("nights").asInt()
                    ),
                    costLine(
                            "Total akomodasi",
                            data.path(
                                    "accommodation_cost"
                            )
                    )
            );

        } else {

            services.add(
                    new Paragraph(
                            "Tidak membutuhkan akomodasi."
                    )
            );
        }

        JsonNode transport =
                data.path("transport");

        services.add(
                new H3(
                        transport.path("jenis").asText()
                ),
                new Span(
                        transport.path("provider").asText()
                ),
                costLine(
                        "Biaya transportasi",
                        data.path("transport_cost")
                )
        );

        result.add(services);

        // Cost breakdown.

        VerticalLayout breakdown = createCard();

        breakdown.add(
                new H2("Rincian Estimasi Biaya"),
                costLine(
                        "Destinasi",
                        data.path("destination_cost")
                ),
                costLine(
                        "Akomodasi",
                        data.path("accommodation_cost")
                ),
                costLine(
                        "Transportasi",
                        data.path("transport_cost")
                ),
                new Hr(),
                costLine(
                        "Total",
                        data.path("total_cost")
                )
        );

        Paragraph disclaimer = new Paragraph(
                "Rekomendasi berbasis preferensi, rating, "
                + "dan harga katalog. Belum memperhitungkan "
                + "jarak antardestinasi, biaya makan, "
                + "atau seluruh perpindahan transportasi. "
                + "Bukan reservasi aktual."
        );

        disclaimer.getStyle()
                .set("color", SECONDARY)
                .set("font-size", "13px");

        breakdown.add(disclaimer);

        result.add(breakdown);

        // Save integration will be added in STEP 16.07.

        Button save = new Button(
                "Simpan ke Itinerary Saya"
        );

        save.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        save.getStyle()
                .set("background", PRIMARY);

        save.setWidthFull();

        save.addClickListener(
                e -> openSaveDialog(save)
        );

        result.add(save);
    }

    // ==========================================
    // REUSABLE COMPONENTS
    // ==========================================

    private VerticalLayout createCard() {

        VerticalLayout card =
                new VerticalLayout();

        card.setWidthFull();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set(
                        "box-shadow",
                        "0 4px 15px rgba(0,0,0,0.06)"
                );

        return card;
    }

    private HorizontalLayout costLine(
            String label,
            JsonNode amount) {

        Span name = new Span(label);

        Span value = new Span(
                rupiah(amount)
        );

        value.getStyle()
                .set("font-weight", "600");

        HorizontalLayout line =
                new HorizontalLayout(name, value);

        line.setWidthFull();
        line.expand(name);

        return line;
    }

    private String rupiah(JsonNode value) {

        try {

            BigDecimal amount =
                    new BigDecimal(value.asText());

            NumberFormat formatter =
                    NumberFormat.getNumberInstance(
                            Locale.forLanguageTag("id-ID")
                    );

            formatter.setMaximumFractionDigits(2);

            return "Rp" + formatter.format(amount);

        } catch (NumberFormatException e) {

            return "Tidak tersedia";
        }
    }

    private String decimal(double value) {

        return String.format(
                Locale.forLanguageTag("id-ID"),
                "%.2f",
                value
        );
    }

    private void invalidateRecommendation() {

        if (currentRecommendation != null) {

            currentRecommendation = null;

            result.removeAll();

            result.add(
                    new Paragraph(
                            "Parameter berubah. "
                            + "Buat rekomendasi baru."
                    )
            );
        }
    }

    private void showError(String message) {

        currentRecommendation = null;

        result.removeAll();

        VerticalLayout card = createCard();

        Paragraph text = new Paragraph(message);

        text.getStyle()
                .set("color", "#B91C1C");

        card.add(
                new H3("Rekomendasi Belum Tersedia"),
                text
        );

        result.add(card);
    }

    private void handleApiError(
            ApiService.ApiException e) {

        if (e.getStatusCode() == 401
                || e.getStatusCode() == 403) {

            clearAuthentication();

            UI.getCurrent().navigate("login");

        } else {

            showError(e.getMessage());
        }
    }

    private void clearAuthentication() {

        VaadinSession session =
                VaadinSession.getCurrent();

        User user =
                session.getAttribute(User.class);

        if (user != null) {
            user.clearAuthentication();
        }

        session.setAttribute(User.class, null);
    }

    private void showUnavailable() {

        removeAll();

        add(
                new H2("Layanan Belum Tersedia"),
                new Paragraph(
                        "Halaman rekomendasi belum dapat dimuat."
                ),
                new Button(
                        "Kembali ke Dashboard",
                        e -> UI.getCurrent().navigate(
                                "traveler/dashboard"
                        )
                )
        );
    }

    private void openSaveDialog(Button saveButton) {

        if (currentRecommendation == null) {
            showError("Buat rekomendasi terlebih dahulu.");
            return;
        }

        JsonNode approvedPlan = currentRecommendation;

        com.vaadin.flow.component.dialog.Dialog dialog =
                new com.vaadin.flow.component.dialog.Dialog();

        dialog.setHeaderTitle("Simpan Rekomendasi");
        dialog.setWidth("480px");
        dialog.setMaxWidth("95vw");
        dialog.setCloseOnOutsideClick(false);

        TextField title = new TextField("Judul Itinerary");

        title.setWidthFull();
        title.setMaxLength(150);
        title.setRequiredIndicatorVisible(true);

        title.setValue(
                "Liburan ke "
                + approvedPlan.path("province_name").asText()
        );

        Paragraph description = new Paragraph(
                "Destinasi, akomodasi, transportasi, "
                + "dan budget akan disimpan ke itinerary baru."
        );

        Span total = new Span(
                "Estimasi biaya: "
                + rupiah(approvedPlan.path("total_cost"))
        );

        total.getStyle()
                .set("font-weight", "600")
                .set("color", PRIMARY);

        Paragraph error = new Paragraph();

        error.getStyle().set("color", "#B91C1C");
        error.setVisible(false);

        VerticalLayout body = new VerticalLayout(
                description,
                title,
                total,
                error
        );

        body.setPadding(false);
        dialog.add(body);

        Button cancel = new Button(
                "Batal",
                e -> dialog.close()
        );

        Button confirm = new Button("Simpan Itinerary");

        confirm.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        confirm.getStyle().set("background", PRIMARY);

        confirm.addClickListener(e -> {

            if (title.getValue().isBlank()) {

                title.setInvalid(true);
                title.setErrorMessage(
                        "Judul itinerary wajib diisi."
                );

                return;
            }

            if (currentRecommendation != approvedPlan) {

                dialog.close();
                showError("Buat rekomendasi baru.");
                return;
            }

            title.setInvalid(false);

            confirm.setEnabled(false);
            cancel.setEnabled(false);
            saveButton.setEnabled(false);
            dialog.setCloseOnEsc(false);

            try {

                JsonNode response =
                        apiService.saveRecommendation(
                                title.getValue(),
                                approvedPlan,
                                currentUser.getAccessToken()
                        );

                currentRecommendation = null;

                dialog.close();

                renderSavedRecommendation(response);

                Notification.show(
                        "Itinerary berhasil disimpan."
                );

            } catch (ApiService.ApiException ex) {

                if (ex.getStatusCode() == 401
                        || ex.getStatusCode() == 403) {

                    dialog.close();
                    clearAuthentication();
                    UI.getCurrent().navigate("login");

                } else if (ex.getStatusCode() == 409) {

                    currentRecommendation = null;
                    dialog.close();

                    showError(
                            "Data rekomendasi berubah. "
                            + "Buat rekomendasi baru."
                    );

                } else if (ex.getStatusCode() >= 500) {

                    dialog.close();
                    showSaveUncertain();

                } else {

                    error.setText(ex.getMessage());
                    error.setVisible(true);
                }

            } catch (InterruptedException ex) {

                Thread.currentThread().interrupt();

                dialog.close();
                showSaveUncertain();

            } catch (IOException | RuntimeException ex) {

                dialog.close();
                showSaveUncertain();

            } finally {

                if (currentRecommendation == approvedPlan) {

                    confirm.setEnabled(true);
                    cancel.setEnabled(true);
                    saveButton.setEnabled(true);
                    dialog.setCloseOnEsc(true);
                }
            }
        });

        dialog.getFooter().add(cancel, confirm);
        dialog.open();
    }

    private void showSaveUncertain() {

        currentRecommendation = null;
        result.removeAll();

        VerticalLayout card = createCard();

        card.add(
                new H2("Status Penyimpanan Belum Pasti"),
                new Paragraph(
                        "Periksa Itinerary Saya sebelum "
                        + "mencoba menyimpan ulang agar "
                        + "tidak membuat itinerary ganda."
                ),
                new Button(
                        "Kembali ke Dashboard",
                        e -> UI.getCurrent().navigate(
                                "traveler/dashboard"
                        )
                )
        );

        result.add(card);
    }

    private void renderSavedRecommendation(
            JsonNode response) {

        result.removeAll();

        VerticalLayout card = createCard();

        H2 success = new H2(
                "Itinerary Berhasil Disimpan!"
        );

        success.getStyle().set("color", "#15803D");

        Button dashboard = new Button(
                "Kembali ke Dashboard",
                e -> UI.getCurrent().navigate(
                        "traveler/dashboard"
                )
        );

        dashboard.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        dashboard.getStyle().set("background", PRIMARY);

        card.add(
                success,
                new H3(response.path("title").asText()),
                new Span(
                        "ID Itinerary: "
                        + response.path("itinerary_id").asInt()
                ),
                new Span(
                        "Durasi: "
                        + response.path("total_hari").asInt()
                        + " hari"
                ),
                costLine(
                        "Budget",
                        response.path("budget")
                ),
                costLine(
                        "Total Estimasi Biaya",
                        response.path("total_biaya")
                ),
                costLine(
                        "Sisa Budget",
                        response.path("remaining_budget")
                ),
                new Paragraph(
                        "Buka menu Itinerary Saya untuk "
                        + "melihat perjalanan yang tersimpan."
                ),
                dashboard
        );

        result.add(card);
    }

}