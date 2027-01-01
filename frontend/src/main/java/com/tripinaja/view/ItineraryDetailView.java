package com.tripinaja.view;

import com.tripinaja.model.Destination;
import com.tripinaja.model.Transport;
import com.tripinaja.model.Accommodation;
import java.util.Map;
import java.util.stream.IntStream;
import com.tripinaja.model.Itinerary;
import com.tripinaja.model.ItineraryDay;
import com.tripinaja.model.BudgetSummary;
import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import java.math.BigDecimal;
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
import com.vaadin.flow.server.VaadinSession;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Route("traveler/itinerary")
@PageTitle("Detail Itinerary | TRIPINAJA")
public class ItineraryDetailView extends VerticalLayout
        implements HasUrlParameter<Integer> {

    private static final String PRIMARY = "#087E8B";
    private static final String BACKGROUND = "#F0F7F9";
    private static final String TEXT_SECONDARY = "#64748B";

    private final ApiService apiService = new ApiService();

    private User currentUser;

    private int itineraryId;

    public ItineraryDetailView() {

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background", BACKGROUND)
                .set("overflow", "auto");
    }

    // ==========================================
    // ROUTE PARAMETER AND AUTHENTICATION
    // ==========================================

    @Override
    public void setParameter(
            BeforeEvent event,
            Integer parameter
    ) {

        VaadinSession session =
                VaadinSession.getCurrent();

        User user = session.getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {

            clearLocalAuthentication();

            event.rerouteTo("login");
            return;
        }

        try {

            User verifiedUser =
                    apiService.getCurrentUser(
                            user.getAccessToken()
                    );

            if (verifiedUser.getId() != user.getId()) {

                clearLocalAuthentication();

                event.rerouteTo("login");
                return;
            }

            if (!verifiedUser.isTraveler()) {

                event.rerouteTo("");
                return;
            }

            verifiedUser.setAccessToken(
                    user.getAccessToken()
            );

            verifiedUser.setTokenType(
                    user.getTokenType()
            );

            verifiedUser.setExpiresIn(
                    user.getExpiresIn()
            );

            session.setAttribute(
                    User.class,
                    verifiedUser
            );

            currentUser = verifiedUser;

            user.clearAuthentication();

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                clearLocalAuthentication();

                event.rerouteTo("login");

            } else {

                showErrorPage(
                        "Gagal Memverifikasi Sesi",
                        "Silakan kembali dan coba lagi."
                );
            }

            return;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showErrorPage(
                    "Proses Terhenti",
                    "Silakan coba kembali."
            );

            return;

        } catch (IOException e) {

            showErrorPage(
                    "Backend Tidak Dapat Dihubungi",
                    "Pastikan backend development berjalan."
            );

            return;
        }

        if (parameter == null || parameter <= 0) {

            showErrorPage(
                    "ID Itinerary Tidak Valid",
                    "Silakan pilih itinerary dari daftar."
            );

            return;
        }

        itineraryId = parameter;

        loadItineraryDetail();
    }

    // ==========================================
    // LOAD DETAIL FROM API
    // ==========================================

    private void loadItineraryDetail() {

        if (currentUser == null
                || !currentUser.hasAccessToken()) {

            redirectToLogin();
            return;
        }

        try {

            Itinerary itinerary =
                    apiService.getItineraryById(
                            itineraryId,
                            currentUser.getAccessToken()
                    );

            // Pemeriksaan identitas dan kepemilikan
            if (itinerary.getItineraryId() != itineraryId
                    || itinerary.getTravelerId()
                    != currentUser.getId()) {

                showErrorPage(
                        "Itinerary Tidak Ditemukan",
                        "Itinerary tidak tersedia "
                        + "atau tidak dapat diakses."
                );

                return;
            }

            // Pemeriksaan jumlah rincian hari
            if (itinerary.getDayCount()
                    != itinerary.getTotalHari()) {

                throw new IOException(
                        "Jumlah rincian hari tidak sesuai."
                );
            }

            BudgetSummary budgetSummary =
                    apiService.getBudgetSummary(
                            itineraryId,
                            currentUser.getAccessToken()
                    );

            if (budgetSummary.getItineraryId()
                        != itineraryId
                    || budgetSummary.getTravelerId()
                        != currentUser.getId()
                    || budgetSummary.getTotalHari()
                        != itinerary.getTotalHari()
                    || budgetSummary.getTotalBiaya()
                        .compareTo(itinerary.getTotalBiaya()) != 0) {

                throw new IOException(
                        "Ringkasan anggaran tidak konsisten. "
                        + "Silakan refresh detail."
                );
            }

            buildPage(itinerary, budgetSummary);

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                redirectToLogin();

            } else if (e.getStatusCode() == 404) {

                showErrorPage(
                        "Itinerary Tidak Ditemukan",
                        "Itinerary tidak tersedia "
                        + "atau tidak dapat diakses."
                );

            } else {

                showErrorPage(
                        "Gagal Memuat Itinerary",
                        "Silakan coba kembali."
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showErrorPage(
                    "Proses Terhenti",
                    "Silakan coba kembali."
            );

        } catch (IOException e) {

            showErrorPage(
                    "Gagal Memuat Detail Itinerary",
                    "Pastikan backend berjalan "
                    + "dan data itinerary tersedia."
            );
        }
    }

    // ==========================================
    // BUILD PAGE
    // ==========================================

    private void buildPage(Itinerary itinerary, BudgetSummary budgetSummary) {

        removeAll();

        add(createHeader());

        VerticalLayout content =
                createContentLayout();

        content.add(createBackButton());

        content.add(
                createItinerarySummary(itinerary)
        );

        content.add(createBudgetSection(budgetSummary));

        H2 sectionTitle = new H2(
                "Rencana Perjalanan Harian"
        );

        sectionTitle.getStyle()
                .set("color", "#1E293B")
                .set("font-size", "24px");

        content.add(sectionTitle);

        List<ItineraryDay> days =
                itinerary.getDays();

        days.sort(
                Comparator.comparingInt(
                        ItineraryDay::getHariKe
                )
        );

        for (ItineraryDay day : days) {

            content.add(createDayCard(day, itinerary));
        }

        add(content);

        add(createFooter());
    }

    // ==========================================
    // HEADER
    // ==========================================

    private HorizontalLayout createHeader() {

        HorizontalLayout header =
                new HorizontalLayout();

        header.setWidthFull();

        header.setAlignItems(Alignment.CENTER);

        header.getStyle()
                .set("background", PRIMARY)
                .set("padding", "18px 24px")
                .set("box-sizing", "border-box")
                .set("flex-wrap", "wrap");

        H2 brand = new H2("TRIPINAJA");

        brand.getStyle()
                .set("color", "white")
                .set("margin", "0")
                .set("font-size", "24px");

        Span userName = new Span(
                currentUser != null
                ? currentUser.getName()
                : ""
        );

        userName.getStyle()
                .set("color", "white")
                .set("font-weight", "500");

        header.add(brand, userName);

        header.expand(brand);

        return header;
    }

    // ==========================================
    // CONTENT LAYOUT
    // ==========================================

    private VerticalLayout createContentLayout() {

        VerticalLayout content =
                new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1200px");
        content.setPadding(false);
        content.setSpacing(true);

        content.getStyle()
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("margin", "0 auto");

        return content;
    }

    // ==========================================
    // BACK BUTTON
    // ==========================================

    private Button createBackButton() {

        Button backButton = new Button(
                "Kembali ke Itinerary Saya",
                VaadinIcon.ARROW_LEFT.create()
        );

        backButton.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY
        );

        backButton.getStyle()
                .set("color", PRIMARY);

        backButton.addClickListener(event ->
                UI.getCurrent().navigate(
                        "traveler/itineraries"
                )
        );

        return backButton;
    }

    // ==========================================
    // ITINERARY SUMMARY
    // ==========================================

    // ==========================================
    // ITINERARY V6 - BUDGET MANAGEMENT
    // ==========================================

    private Div createBudgetSection(
            BudgetSummary summary
    ) {

        Div card = new Div();

        card.setWidthFull();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("box-shadow",
                        "0 4px 15px rgba(0,0,0,0.06)");

        H2 heading = new H2("Anggaran Perjalanan");

        heading.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0 0 12px");

        Span status = new Span(
                summary.getStatusLabel()
        );

        status.getStyle()
                .set("color", summary.getStatusColor())
                .set("font-weight", "600")
                .set("display", "block")
                .set("margin-bottom", "16px");

        Div metrics = new Div();

        metrics.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, "
                        + "minmax(min(100%, 180px), 1fr))")
                .set("gap", "16px");

        metrics.add(
                createMetric(
                        "Anggaran Perjalanan",
                        summary.hasBudget()
                                ? formatRupiah(summary.getBudget())
                                : "Belum diatur",
                        VaadinIcon.WALLET
                ),
                createMetric(
                        "Estimasi Total Biaya",
                        formatRupiah(summary.getTotalBiaya()),
                        VaadinIcon.WALLET
                )
        );

        card.add(heading, status, metrics);

        if (summary.hasBudget()) {

            HorizontalLayout usageRow =
                    new HorizontalLayout();

            usageRow.setWidthFull();

            usageRow.setAlignItems(Alignment.CENTER);

            usageRow.getStyle()
                    .set("margin-top", "20px")
                    .set("flex-wrap", "wrap");

            Span usageLabel = new Span(
                    "Penggunaan anggaran"
            );

            usageLabel.getStyle()
                    .set("color", TEXT_SECONDARY);

            Span usageValue = new Span(
                    summary.getUsageLabel()
            );

            usageValue.getStyle()
                    .set("color", summary.getStatusColor())
                    .set("font-weight", "700");

            usageRow.add(usageLabel, usageValue);

            usageRow.expand(usageLabel);

            Div progressTrack = new Div();

            progressTrack.setWidthFull();

            progressTrack.getStyle()
                    .set("height", "12px")
                    .set("background", "#E2E8F0")
                    .set("border-radius", "999px")
                    .set("overflow", "hidden");

            progressTrack.getElement()
                    .setAttribute("role", "progressbar");

            progressTrack.getElement()
                    .setAttribute("aria-label",
                            "Penggunaan anggaran");

            progressTrack.getElement()
                    .setAttribute("aria-valuemin", "0");

            progressTrack.getElement()
                    .setAttribute("aria-valuemax", "100");

            progressTrack.getElement()
                    .setAttribute(
                            "aria-valuenow",
                            Double.toString(
                                    summary.getProgressValue()
                                    * 100
                            )
                    );

            progressTrack.getElement()
                    .setAttribute(
                            "aria-valuetext",
                            summary.getUsageLabel()
                    );

            Div progressFill = new Div();

            progressFill.getStyle()
                    .set("height", "100%")
                    .set("border-radius", "999px")
                    .set("background",
                            summary.getStatusColor())
                    .set("width",
                            summary.getProgressValue()
                            * 100 + "%");

            progressTrack.add(progressFill);

            boolean overBudget =
                    summary.isOverBudget();

            Paragraph remainingLabel = new Paragraph(
                    overBudget
                            ? "Kekurangan Anggaran"
                            : "Sisa Anggaran"
            );

            remainingLabel.getStyle()
                    .set("color", TEXT_SECONDARY)
                    .set("margin", "20px 0 4px");

            BigDecimal remainingValue = overBudget
                    ? summary.getOverBudgetAmount()
                    : summary.getRemainingBudget();

            H2 remainingAmount = new H2(
                    formatRupiah(remainingValue)
            );

            remainingAmount.getStyle()
                    .set("color", summary.getStatusColor())
                    .set("margin", "0")
                    .set("overflow-wrap", "anywhere");

            card.add(
                    usageRow,
                    progressTrack,
                    remainingLabel,
                    remainingAmount
            );

            if (overBudget) {

                Paragraph warning = new Paragraph(
                        "Estimasi biaya melebihi anggaran. "
                        + "Sesuaikan anggaran atau pilihan "
                        + "kegiatan perjalanan."
                );

                warning.getStyle()
                        .set("color", "#B91C1C");

                card.add(warning);
            }

        } else {

            Paragraph information = new Paragraph(
                    "Tentukan anggaran perjalanan "
                    + "untuk memantau estimasi biaya "
                    + "dan sisa anggaran."
            );

            information.getStyle()
                    .set("color", TEXT_SECONDARY);

            card.add(information);
        }

        HorizontalLayout actions =
                new HorizontalLayout();

        actions.setWidthFull();

        actions.getStyle()
                .set("margin-top", "20px")
                .set("flex-wrap", "wrap");

        Button editButton = new Button(
                summary.hasBudget()
                        ? "Ubah Anggaran"
                        : "Atur Anggaran"
        );

        editButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        editButton.getStyle()
                .set("background", PRIMARY)
                .set("color", "white");

        editButton.addClickListener(event ->
                openBudgetDialog(summary)
        );

        actions.add(editButton);

        if (summary.hasBudget()) {

            Button deleteButton = new Button(
                    "Hapus Anggaran"
            );

            deleteButton.addThemeVariants(
                    ButtonVariant.LUMO_ERROR
            );

            deleteButton.addClickListener(event ->
                    openRemoveBudgetDialog(summary)
            );

            actions.add(deleteButton);
        }

        Paragraph disclaimer = new Paragraph(
                "Anggaran dibandingkan dengan estimasi "
                + "biaya destinasi, akomodasi, dan "
                + "transportasi yang dipilih. "
                + "Bukan pencatatan pengeluaran aktual."
        );

        disclaimer.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("font-size", "13px")
                .set("margin-bottom", "0");

        card.add(actions, disclaimer);

        return card;
    }

    private void openBudgetDialog(
            BudgetSummary summary
    ) {

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle(
                summary.hasBudget()
                        ? "Ubah Anggaran Perjalanan"
                        : "Atur Anggaran Perjalanan"
        );

        dialog.setWidth("460px");

        dialog.setMaxWidth("95vw");

        dialog.setCloseOnOutsideClick(false);

        VerticalLayout body =
                new VerticalLayout();

        body.setPadding(false);
        body.setWidthFull();

        Paragraph info = new Paragraph(
                "Estimasi total biaya saat ini: "
                + formatRupiah(summary.getTotalBiaya())
        );

        com.vaadin.flow.component.textfield.TextField
                budgetField =
                new com.vaadin.flow.component.textfield.TextField(
                        "Nominal Anggaran (Rp)"
                );

        budgetField.setWidthFull();

        budgetField.setRequiredIndicatorVisible(true);

        budgetField.setMaxLength(16);

        budgetField.setPlaceholder(
                "Contoh: 2000000"
        );

        budgetField.setHelperText(
                "Masukkan angka tanpa pemisah ribuan. "
                + "Desimal menggunakan titik, maksimal 2 digit."
        );

        budgetField.setValueChangeMode(
                ValueChangeMode.EAGER
        );

        if (summary.hasBudget()) {

            budgetField.setValue(
                    summary.getBudget()
                            .stripTrailingZeros()
                            .toPlainString()
            );
        }

        Button cancel = new Button("Batal");

        cancel.addClickListener(event ->
                dialog.close()
        );

        Button save = new Button("Simpan Anggaran");

        save.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        save.getStyle()
                .set("background", PRIMARY)
                .set("color", "white");

        save.setEnabled(
                isValidBudgetInput(budgetField.getValue())
        );

        budgetField.addValueChangeListener(event -> {

            boolean valid =
                    isValidBudgetInput(event.getValue());

            budgetField.setInvalid(
                    !event.getValue().isBlank() && !valid
            );

            budgetField.setErrorMessage(
                    "Masukkan anggaran positif yang valid."
            );

            save.setEnabled(valid);
        });

        save.addClickListener(event -> {

            String value = budgetField.getValue().trim();

            if (!isValidBudgetInput(value)) {

                budgetField.setInvalid(true);

                return;
            }

            save.setEnabled(false);

            try {

                changeBudget(
                        summary,
                        new BigDecimal(value),
                        false,
                        dialog
                );

            } finally {

                save.setEnabled(
                        isValidBudgetInput(
                                budgetField.getValue()
                        )
                );
            }
        });

        body.add(info, budgetField);

        dialog.add(body);

        dialog.getFooter().add(cancel, save);

        dialog.open();
    }

    private boolean isValidBudgetInput(String input) {

        if (input == null) {
            return false;
        }

        String value = input.trim();

        if (!value.matches(
                "(0|[1-9][0-9]{0,12})(\\.[0-9]{1,2})?"
        )) {
            return false;
        }

        try {

            BigDecimal amount = new BigDecimal(value);

            return amount.signum() > 0
                    && amount.compareTo(
                            ApiService.MAX_BUDGET
                    ) <= 0;

        } catch (NumberFormatException e) {

            return false;
        }
    }

    private void openRemoveBudgetDialog(
            BudgetSummary summary
    ) {

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle(
                "Hapus Anggaran Perjalanan?"
        );

        dialog.setWidth("440px");

        dialog.setMaxWidth("95vw");

        dialog.setCloseOnOutsideClick(false);

        Paragraph message = new Paragraph(
                "Anggaran sebesar "
                + formatRupiah(summary.getBudget())
                + " akan dihapus. Destinasi, akomodasi, "
                + "transportasi, catatan, dan estimasi "
                + "biaya perjalanan tetap tersimpan."
        );

        Button cancel = new Button("Batal");

        cancel.addClickListener(event ->
                dialog.close()
        );

        Button confirm = new Button("Ya, Hapus");

        confirm.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY,
                ButtonVariant.LUMO_ERROR
        );

        confirm.addClickListener(event -> {

            confirm.setEnabled(false);

            try {

                changeBudget(
                        summary,
                        null,
                        true,
                        dialog
                );

            } finally {

                confirm.setEnabled(true);
            }
        });

        dialog.add(message);

        dialog.getFooter().add(cancel, confirm);

        dialog.open();
    }

    private void changeBudget(
            BudgetSummary previous,
            BigDecimal amount,
            boolean remove,
            Dialog dialog
    ) {

        if (currentUser == null
                || !currentUser.hasAccessToken()) {

            dialog.close();

            redirectToLogin();

            return;
        }

        if (previous.getItineraryId() != itineraryId
                || previous.getTravelerId()
                    != currentUser.getId()) {

            dialog.close();

            Notification.show(
                    "Itinerary tidak dapat diakses."
            );

            loadItineraryDetail();

            return;
        }

        try {

            BudgetSummary updated;

            if (remove) {

                updated = apiService.removeItineraryBudget(
                        itineraryId,
                        currentUser.getAccessToken()
                );

            } else {

                updated = apiService.setItineraryBudget(
                        itineraryId,
                        amount,
                        currentUser.getAccessToken()
                );
            }

            if (updated.getItineraryId() != itineraryId
                    || updated.getTravelerId()
                        != currentUser.getId()) {

                throw new IOException(
                        "Identitas ringkasan anggaran "
                        + "tidak sesuai."
                );
            }

            dialog.close();

            String message;

            if (remove) {

                message = "Anggaran perjalanan "
                        + "berhasil dihapus.";

            } else if (
                    previous.getBudget()
                            .compareTo(updated.getBudget()) == 0
            ) {

                message = "Anggaran tidak berubah.";

            } else if (previous.hasBudget()) {

                message = "Anggaran perjalanan "
                        + "berhasil diperbarui.";

            } else {

                message = "Anggaran perjalanan "
                        + "berhasil ditambahkan.";
            }

            loadItineraryDetail();

            Notification.show(message);

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                dialog.close();

                redirectToLogin();

            } else if (e.getStatusCode() == 404) {

                dialog.close();

                loadItineraryDetail();

                Notification.show(
                        "Itinerary tidak ditemukan."
                );

            } else {

                Notification.show(
                        "Gagal memproses anggaran. "
                        + "Periksa kembali permintaan."
                );
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            dialog.close();

            Notification.show(
                    "Proses terhenti. Refresh detail "
                    + "untuk memeriksa status anggaran."
            );

        } catch (IOException e) {

            dialog.close();

            Notification.show(
                    "Hasil perubahan belum dapat dipastikan. "
                    + "Refresh detail sebelum mencoba lagi."
            );
        }
    }

    private Div createItinerarySummary(
            Itinerary itinerary
    ) {

        Div card = new Div();

        card.setWidthFull();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "28px")
                .set("box-sizing", "border-box")
                .set(
                        "box-shadow",
                        "0 4px 15px rgba(0,0,0,0.06)"
                );

        Span idLabel = new Span(
                "ITINERARY #"
                + itinerary.getItineraryId()
        );

        idLabel.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("font-size", "13px")
                .set("font-weight", "600");

        H1 title = new H1(
                itinerary.getTitle()
        );

        title.getStyle()
                .set("color", PRIMARY)
                .set("margin", "10px 0 24px")
                .set("overflow-wrap", "anywhere");

        NumberFormat rupiah =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        Div metrics = new Div();

        metrics.getStyle()
                .set("display", "grid")
                .set(
                        "grid-template-columns",
                        "repeat(auto-fit, "
                        + "minmax(min(100%, 180px), 1fr))"
                )
                .set("gap", "16px");

        metrics.add(
                createMetric(
                        "Durasi Perjalanan",
                        itinerary.getTotalHari() + " hari",
                        VaadinIcon.CALENDAR
                ),
                createMetric(
                        "Total Biaya",
                        rupiah.format(
                                itinerary.getTotalBiaya()
                        ),
                        VaadinIcon.WALLET
                ),
                createMetric(
                        "Rincian Hari",
                        itinerary.getDayCount()
                        + "/" + itinerary.getTotalHari(),
                        VaadinIcon.LIST
                )
        );

        Button refreshButton = new Button(
                "Refresh Detail",
                VaadinIcon.REFRESH.create()
        );

        refreshButton.getStyle()
                .set("color", PRIMARY);

        refreshButton.addClickListener(event ->
                loadItineraryDetail()
        );

        Button editButton = new Button("Edit Itinerary",
                VaadinIcon.PENCIL.create());
        editButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        editButton.getStyle()
                .set("background", PRIMARY)
                .set("color", "white");
        editButton.addClickListener(event ->
                openManagementDialog(itinerary, false));

        Button deleteButton = new Button("Hapus Itinerary",
                VaadinIcon.TRASH.create());
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteButton.addClickListener(event ->
                openManagementDialog(itinerary, true));

        for (Button button : List.of(refreshButton, editButton, deleteButton)) {
            button.getStyle()
                    .set("margin", "0")
                    .set("height", "40px")
                    .set("border-radius", "8px");
        }

        HorizontalLayout managementActions = new HorizontalLayout(editButton, deleteButton);
        managementActions.setPadding(false);
        managementActions.setSpacing(false);
        managementActions.setAlignItems(Alignment.CENTER);
        managementActions.getStyle()
                .set("gap", "12px")
                .set("flex-wrap", "wrap");

        HorizontalLayout actions = new HorizontalLayout(refreshButton, managementActions);
        actions.setWidthFull();
        actions.setPadding(false);
        actions.setSpacing(false);
        actions.setAlignItems(Alignment.CENTER);
        actions.getStyle()
                .set("margin-top", "20px")
                .set("justify-content", "space-between")
                .set("gap", "12px")
                .set("flex-wrap", "wrap");
        card.add(idLabel, title, metrics, actions);

        return card;
    }

    private Div createMetric(
            String label,
            String value,
            VaadinIcon icon
    ) {

        Div metric = new Div();

        metric.getStyle()
                .set("background", "#E8F5F7")
                .set("border-radius", "12px")
                .set("padding", "18px");

        var metricIcon = icon.create();

        metricIcon.getStyle()
                .set("color", PRIMARY);

        Paragraph caption = new Paragraph(label);

        caption.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("margin-bottom", "4px");

        H3 metricValue = new H3(value);

        metricValue.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0")
                .set("overflow-wrap", "anywhere");

        metric.add(
                metricIcon,
                caption,
                metricValue
        );

        return metric;
    }

    // ==========================================
    // DAILY ITINERARY CARD
    // ==========================================

    private Div createDayCard(ItineraryDay day, Itinerary itinerary) {

        Div card = new Div();

        card.setWidthFull();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "14px")
                .set("overflow", "hidden")
                .set(
                        "box-shadow",
                        "0 4px 15px rgba(0,0,0,0.06)"
                );

        HorizontalLayout dayHeader =
                new HorizontalLayout();

        dayHeader.setWidthFull();

        dayHeader.setAlignItems(Alignment.CENTER);

        dayHeader.getStyle()
                .set("background", PRIMARY)
                .set("padding", "16px 22px")
                .set("box-sizing", "border-box");

        var calendarIcon =
                VaadinIcon.CALENDAR.create();

        calendarIcon.getStyle()
                .set("color", "white");

        H3 dayTitle = new H3(
                day.getDayLabel()
        );

        dayTitle.getStyle()
                .set("color", "white")
                .set("margin", "0");

        Span dayId = new Span(
                "Day #" + day.getDayId()
        );

        dayId.getStyle()
                .set("color", "white")
                .set("font-size", "12px");

        dayHeader.add(
                calendarIcon,
                dayTitle,
                dayId
        );

        dayHeader.expand(dayTitle);

        VerticalLayout body =
                new VerticalLayout();

        body.setWidthFull();
        body.setPadding(false);
        body.setSpacing(true);

        body.getStyle()
                .set("padding", "22px")
                .set("box-sizing", "border-box");

        body.add(createDestinationSection(day));

        body.add(createAccommodationSection(day, itinerary));
        body.add(createTransportSection(day));
        body.add(createInformationRow(VaadinIcon.WALLET, "Subtotal harian",
                formatRupiah(day.getTotalDayCost())
                + " (destinasi, akomodasi, dan transportasi)"));

        body.add(createNoteSection(day));

        card.add(dayHeader, body);

        return card;
    }

    private String formatRupiah(BigDecimal amount) {
        return amount == null ? "Harga belum tersedia" :
                NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
                        .format(amount);
    }

    private VerticalLayout createDestinationSection(ItineraryDay day) {
        VerticalLayout section = new VerticalLayout();
        section.setWidthFull();
        section.setPadding(false);
        section.add(createInformationRow(VaadinIcon.MAP_MARKER,
                "Destinasi Wisata", day.getDestinationCount() + " destinasi | Subtotal: "
                + formatRupiah(day.getTotalDestinationCost())));
        if (!day.hasDestinations()) {
            section.add(new Paragraph("Belum ada destinasi wisata."));
        }
        for (Destination destination : day.getDestinations()) {
            HorizontalLayout row = new HorizontalLayout();
            row.setWidthFull();
            row.setAlignItems(Alignment.CENTER);
            row.getStyle().set("flex-wrap", "wrap").set("background", "#F0F7F9")
                    .set("padding", "12px").set("border-radius", "10px")
                    .set("box-sizing", "border-box");
            Div details = new Div();
            Span name = new Span(destination.getName());
            name.getStyle().set("font-weight", "600");
            Paragraph info = new Paragraph(destination.getLokasi() + " | "
                    + formatRupiah(destination.getHarga()));
            info.getStyle().set("margin", "4px 0").set("overflow-wrap", "anywhere");
            details.add(name, info);
            Button remove = new Button("Hapus", e -> openRemoveDialog(day, destination));
            remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
            row.add(details, remove);
            row.expand(details);
            section.add(row);
        }
        Button add = new Button("Tambah Destinasi", VaadinIcon.PLUS.create());
        add.getStyle().set("color", PRIMARY);
        add.addClickListener(e -> openDestinationDialog(day));
        section.add(add);
        return section;
    }

    private void openDestinationDialog(ItineraryDay day) {
        if (currentUser == null || !currentUser.hasAccessToken()) {
            redirectToLogin();
            return;
        }
        try {
            List<Destination> available = apiService.getDestinations().stream()
                    .filter(d -> !day.containsDestination(d.getDestinasiId()))
                    .sorted(Comparator.comparing(Destination::getName))
                    .toList();
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle("Tambah Destinasi - " + day.getDayLabel());
            dialog.setWidth("560px");
            dialog.setMaxWidth("95vw");
            ComboBox<Destination> picker = new ComboBox<>("Cari destinasi wisata");
            picker.setWidthFull();
            picker.setItems(available);
            picker.setItemLabelGenerator(d -> d.getName() + " | " + d.getLokasi()
                    + " | " + formatRupiah(d.getHarga()));
            picker.setPlaceholder("Ketik nama atau lokasi destinasi");
            Paragraph info = new Paragraph(available.isEmpty()
                    ? "Tidak ada destinasi lain yang tersedia." : "Pilih destinasi dari daftar.");
            Button save = new Button("Tambahkan");
            save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            save.setEnabled(false);
            picker.addValueChangeListener(e -> save.setEnabled(e.getValue() != null));
            save.addClickListener(e -> {
                Destination selected = picker.getValue();
                if (selected != null) {
                    save.setEnabled(false);
                    changeDestination(dialog, day, selected, true);
                }
            });
            dialog.add(info, picker);
            dialog.getFooter().add(new Button("Batal", e -> dialog.close()), save);
            dialog.open();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Notification.show("Proses terhenti. Silakan coba kembali.");
        } catch (IOException e) {
            Notification.show("Gagal memuat katalog destinasi. Periksa backend.");
        }
    }

    private void openRemoveDialog(ItineraryDay day, Destination destination) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Hapus Destinasi?");
        dialog.add(new Paragraph("Hapus " + destination.getName() + " dari "
                + day.getDayLabel() + "? Data master destinasi tidak akan dihapus."));
        Button confirm = new Button("Hapus");
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirm.addClickListener(e -> {
            confirm.setEnabled(false);
            changeDestination(dialog, day, destination, false);
        });
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), confirm);
        dialog.open();
    }

    private void changeDestination(Dialog dialog, ItineraryDay day,
            Destination destination, boolean add) {
        dialog.close();
        if (currentUser == null || !currentUser.hasAccessToken()) {
            redirectToLogin();
            return;
        }
        try {
            if (add) {
                apiService.addItineraryDestination(day.getDayId(),
                        destination.getDestinasiId(), currentUser.getAccessToken());
            } else {
                apiService.removeItineraryDestination(day.getDayId(),
                        destination.getDestinasiId(), currentUser.getAccessToken());
            }
            Notification.show(add ? "Destinasi berhasil ditambahkan." : "Destinasi berhasil dihapus.");
            loadItineraryDetail();
        } catch (ApiService.ApiException e) {
            if (e.getStatusCode() == 401 || e.getStatusCode() == 403) {
                redirectToLogin();
                return;
            }
            Notification.show(switch (e.getStatusCode()) {
                case 400 -> "Permintaan tidak valid.";
                case 404 -> "Hari atau destinasi tidak ditemukan.";
                case 409 -> "Terjadi konflik data destinasi.";
                default -> "Perubahan gagal dikonfirmasi oleh server.";
            });
            loadItineraryDetail();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Notification.show("Hasil perubahan belum diketahui. Gunakan Refresh Detail sebelum mencoba lagi.");
        } catch (IOException e) {
            Notification.show("Hasil perubahan belum diketahui. Memuat ulang detail.");
            loadItineraryDetail();
        }
    }

    // ==========================================
    // DAILY INFORMATION ROW
    // ==========================================

    private int maxAccommodationNights(ItineraryDay day, Itinerary itinerary) {
        int start = day.getHariKe();
        int max = Math.max(0, itinerary.getTotalHari() - start);
        for (ItineraryDay other : itinerary.getDays()) {
            if (other.getDayId() == day.getDayId() || !other.hasAccommodation()) continue;
            int otherStart = other.getHariKe();
            int otherEnd = otherStart + other.getJumlahMalam();
            if (otherStart <= start && start < otherEnd) return 0;
            if (otherStart > start) max = Math.min(max, otherStart - start);
        }
        return max;
    }

    private VerticalLayout createAccommodationSection(ItineraryDay day, Itinerary itinerary) {
        VerticalLayout section = new VerticalLayout();
        section.setWidthFull();
        section.setPadding(false);
        section.add(createInformationRow(VaadinIcon.HOME, "Akomodasi",
                day.getAccommodationName() + " | Subtotal: "
                + formatRupiah(day.getTotalAccommodationCost())));
        if (day.hasAccommodationDetails()) {
            Accommodation hotel = day.getAccommodation();
            Paragraph info = new Paragraph(hotel.getLokasi() + " | Rating: "
                    + hotel.getRating() + " | " + formatRupiah(hotel.getHargaPerMalam())
                    + "/malam | " + day.getJumlahMalam() + " malam | "
                    + hotel.getAvailabilityLabel());
            info.getStyle().set("margin", "0");
            section.add(info);
        }
        int max = maxAccommodationNights(day, itinerary);
        Button choose = new Button(day.hasAccommodation() ? "Ubah Akomodasi" : "Pilih Akomodasi",
                e -> openAccommodationDialog(day, itinerary));
        choose.getStyle().set("color", PRIMARY);
        choose.setEnabled(max > 0);
        HorizontalLayout actions = new HorizontalLayout(choose);
        actions.getStyle().set("flex-wrap", "wrap");
        if (day.hasAccommodation()) {
            Button remove = new Button("Hapus Akomodasi", e -> openRemoveAccommodationDialog(day));
            remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
            actions.add(remove);
        }
        section.add(actions);
        if (max == 0) section.add(new Paragraph(day.getHariKe() == itinerary.getTotalHari()
                ? "Hari terakhir tidak memerlukan tambahan malam."
                : "Malam pada hari ini sudah tercakup oleh penginapan lain."));
        return section;
    }

    private void openAccommodationDialog(ItineraryDay day, Itinerary itinerary) {
        if (currentUser == null || !currentUser.hasAccessToken()) {
            redirectToLogin();
            return;
        }
        int max = maxAccommodationNights(day, itinerary);
        if (max < 1) return;
        try {
            List<Accommodation> available = apiService.getAccommodations(Map.of("available_only", "1"))
                    .stream().filter(Accommodation::isAvailable)
                    .sorted(Comparator.comparing(Accommodation::getName)).toList();
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle("Pilih / Ubah Akomodasi - " + day.getDayLabel());
            dialog.setWidth("600px");
            dialog.setMaxWidth("95vw");
            ComboBox<Accommodation> picker = new ComboBox<>("Cari nama atau lokasi penginapan");
            picker.setWidthFull();
            picker.setItems(available);
            picker.setItemLabelGenerator(a -> a.getName() + " | " + a.getLokasi()
                    + " | " + formatRupiah(a.getHargaPerMalam()) + "/malam");
            ComboBox<Integer> nights = new ComboBox<>("Jumlah malam");
            nights.setWidthFull();
            nights.setItems(IntStream.rangeClosed(1, max).boxed().toList());
            nights.setValue(Math.max(1, Math.min(max, day.getJumlahMalam())));
            if (day.hasAccommodation()) available.stream()
                    .filter(a -> a.getAccommodationId() == day.getAccommodationId())
                    .findFirst().ifPresent(picker::setValue);
            Paragraph preview = new Paragraph();
            Button save = new Button("Simpan Akomodasi");
            save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            Runnable update = () -> {
                Accommodation selected = picker.getValue();
                Integer count = nights.getValue();
                boolean valid = selected != null && count != null && count >= 1 && count <= max;
                save.setEnabled(valid);
                preview.setText(valid ? "Rating: " + selected.getRating() + " | Estimasi: "
                        + formatRupiah(selected.calculateTotalCost(count))
                        : "Pilih penginapan dan jumlah malam.");
            };
            picker.addValueChangeListener(e -> update.run());
            nights.addValueChangeListener(e -> update.run());
            update.run();
            save.addClickListener(e -> {
                if (picker.getValue() == null || nights.getValue() == null) return;
                save.setEnabled(false);
                changeAccommodation(dialog, day, picker.getValue(), nights.getValue(), false);
            });
            dialog.add(new Paragraph("Maksimal " + max + " malam tanpa tumpang tindih. "
                    + "Ketersediaan mengikuti katalog aplikasi, bukan reservasi hotel."), picker, nights, preview);
            dialog.getFooter().add(new Button("Batal", e -> dialog.close()), save);
            dialog.open();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Notification.show("Proses terhenti. Silakan coba kembali.");
        } catch (IOException e) {
            Notification.show("Gagal memuat katalog akomodasi.");
        }
    }

    private void openRemoveAccommodationDialog(ItineraryDay day) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Hapus Akomodasi?");
        dialog.add(new Paragraph("Hapus " + day.getAccommodationName() + " dari "
                + day.getDayLabel() + "? Data master penginapan tidak akan dihapus."));
        Button confirm = new Button("Hapus");
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirm.addClickListener(e -> {
            confirm.setEnabled(false);
            changeAccommodation(dialog, day, null, 0, true);
        });
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), confirm);
        dialog.open();
    }

    private void changeAccommodation(Dialog dialog, ItineraryDay day,
            Accommodation hotel, int nights, boolean remove) {
        dialog.close();
        if (currentUser == null || !currentUser.hasAccessToken()) {
            redirectToLogin();
            return;
        }
        try {
            if (remove) apiService.removeItineraryAccommodation(day.getDayId(), currentUser.getAccessToken());
            else apiService.setItineraryAccommodation(day.getDayId(), hotel.getAccommodationId(),
                    nights, currentUser.getAccessToken());
            Notification.show(remove ? "Akomodasi berhasil dihapus." : "Akomodasi berhasil disimpan.");
            loadItineraryDetail();
        } catch (ApiService.ApiException e) {
            if (e.getStatusCode() == 401 || e.getStatusCode() == 403) {
                redirectToLogin();
                return;
            }
            Notification.show(switch (e.getStatusCode()) {
                case 400 -> "Pilihan atau jumlah malam tidak valid.";
                case 404 -> "Hari atau akomodasi tidak ditemukan.";
                case 409 -> "Akomodasi tidak tersedia atau alokasi malam bertabrakan.";
                default -> "Perubahan gagal dikonfirmasi oleh server.";
            });
            loadItineraryDetail();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Notification.show("Hasil perubahan belum diketahui. Refresh Detail sebelum mencoba lagi.");
        } catch (IOException e) {
            Notification.show("Hasil perubahan belum diketahui. Memuat ulang detail.");
            loadItineraryDetail();
        }
    }

    // ==========================================
    // TRANSPORTATION MANAGEMENT - V4
    // ==========================================

    private VerticalLayout createTransportSection(ItineraryDay day) {
        VerticalLayout section = new VerticalLayout();
        section.setWidthFull();
        section.setPadding(false);
        section.add(createInformationRow(VaadinIcon.ROAD, "Transportasi",
                day.getTransportCount() + " transportasi | Subtotal: "
                + formatRupiah(day.getTotalTransportCost())));
        if (!day.hasTransports()) {
            section.add(new Paragraph("Belum ada transportasi yang dipilih."));
        }
        for (Transport transport : day.getTransports()) {
            HorizontalLayout row = new HorizontalLayout();
            row.setWidthFull();
            row.setAlignItems(Alignment.CENTER);
            row.getStyle().set("flex-wrap", "wrap").set("background", "#F0F7F9")
                    .set("padding", "12px").set("border-radius", "10px")
                    .set("box-sizing", "border-box");
            Div details = new Div();
            details.getStyle().set("min-width", "0");
            Span name = new Span(transport.getJenis());
            name.getStyle().set("font-weight", "600");
            Paragraph info = new Paragraph(transport.getProvider() + " | "
                    + formatRupiah(transport.getHarga()));
            info.getStyle().set("margin", "4px 0").set("overflow-wrap", "anywhere");
            details.add(name, info);
            Button remove = new Button("Hapus", e -> openRemoveTransportDialog(day, transport));
            remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
            row.add(details, remove);
            row.expand(details);
            section.add(row);
        }
        Button add = new Button("Tambah Transportasi", VaadinIcon.PLUS.create());
        add.getStyle().set("color", PRIMARY);
        add.addClickListener(e -> openTransportDialog(day));
        section.add(add);
        Paragraph note = new Paragraph("Harga simulasi per pilihan transportasi, bukan tarif aktual atau reservasi.");
        note.getStyle().set("color", TEXT_SECONDARY).set("font-size", "13px").set("margin", "0");
        section.add(note);
        return section;
    }

    private void openTransportDialog(ItineraryDay day) {
        if (currentUser == null || !currentUser.hasAccessToken()) {
            redirectToLogin();
            return;
        }
        try {
            List<Transport> available = apiService.getTransports().stream()
                    .filter(t -> !day.containsTransport(t.getTransportId()))
                    .sorted(Comparator.comparing(Transport::getJenis)
                            .thenComparing(Transport::getProvider))
                    .toList();
            Dialog dialog = new Dialog();
            dialog.setHeaderTitle("Tambah Transportasi - " + day.getDayLabel());
            dialog.setWidth("600px");
            dialog.setMaxWidth("95vw");
            ComboBox<Transport> picker = new ComboBox<>("Cari jenis atau provider transportasi");
            picker.setWidthFull();
            picker.setItems(available);
            picker.setItemLabelGenerator(t -> t.getJenis() + " | " + t.getProvider()
                    + " | " + formatRupiah(t.getHarga()));
            picker.setPlaceholder("Contoh: Sewa Motor atau Jawa Timur");
            Paragraph info = new Paragraph(available.isEmpty()
                    ? "Tidak ada transportasi lain yang tersedia."
                    : "Pilih transportasi dari katalog simulasi. Harga dihitung sekali per pilihan pada hari ini.");
            Paragraph preview = new Paragraph("Pilih transportasi untuk melihat estimasi biaya.");
            Button save = new Button("Tambahkan");
            save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            save.setEnabled(false);
            picker.addValueChangeListener(e -> {
                Transport selected = e.getValue();
                save.setEnabled(selected != null);
                preview.setText(selected == null ? "Pilih transportasi untuk melihat estimasi biaya."
                        : "Estimasi tambahan biaya: " + formatRupiah(selected.getHarga()));
            });
            save.addClickListener(e -> {
                Transport selected = picker.getValue();
                if (selected != null) {
                    save.setEnabled(false);
                    changeTransport(dialog, day, selected, true);
                }
            });
            dialog.add(info, picker, preview);
            dialog.getFooter().add(new Button("Batal", e -> dialog.close()), save);
            dialog.open();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Notification.show("Proses terhenti. Silakan coba kembali.");
        } catch (IOException e) {
            Notification.show("Gagal memuat katalog transportasi. Periksa backend.");
        }
    }

    private void openRemoveTransportDialog(ItineraryDay day, Transport transport) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Hapus Transportasi?");
        dialog.add(new Paragraph("Hapus " + transport.getDisplayName() + " dari "
                + day.getDayLabel() + "? Data master transportasi tidak akan dihapus."));
        Button confirm = new Button("Hapus");
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirm.addClickListener(e -> {
            confirm.setEnabled(false);
            changeTransport(dialog, day, transport, false);
        });
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), confirm);
        dialog.open();
    }

    private void changeTransport(Dialog dialog, ItineraryDay day,
            Transport transport, boolean add) {
        dialog.close();
        if (currentUser == null || !currentUser.hasAccessToken()) {
            redirectToLogin();
            return;
        }
        try {
            if (add) {
                apiService.addItineraryTransport(day.getDayId(),
                        transport.getTransportId(), currentUser.getAccessToken());
            } else {
                apiService.removeItineraryTransport(day.getDayId(),
                        transport.getTransportId(), currentUser.getAccessToken());
            }
            Notification.show(add ? "Transportasi berhasil ditambahkan." : "Transportasi berhasil dihapus.");
            loadItineraryDetail();
        } catch (ApiService.ApiException e) {
            if (e.getStatusCode() == 401 || e.getStatusCode() == 403) {
                redirectToLogin();
                return;
            }
            Notification.show(switch (e.getStatusCode()) {
                case 400 -> "Permintaan transportasi tidak valid.";
                case 404 -> "Hari atau transportasi tidak ditemukan.";
                case 409 -> "Transportasi sudah dipilih atau terjadi konflik data.";
                default -> "Perubahan gagal dikonfirmasi oleh server.";
            });
            loadItineraryDetail();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Notification.show("Hasil perubahan belum diketahui. Gunakan Refresh Detail sebelum mencoba lagi.");
        } catch (IOException e) {
            Notification.show("Hasil perubahan belum diketahui. Memuat ulang detail.");
            loadItineraryDetail();
        }
    }

    // ITINERARY V5 - DAILY TRAVEL NOTES
    private static final int MAX_NOTE_LENGTH = 2000;

    private VerticalLayout createNoteSection(ItineraryDay day) {
        VerticalLayout section = new VerticalLayout();
        section.setWidthFull();
        section.setPadding(false);
        section.add(createInformationRow(VaadinIcon.FILE_TEXT,
                "Catatan Perjalanan", day.hasNotes() ? day.getCatatan()
                : "Belum ada catatan perjalanan."));
        Button edit = new Button(day.hasNotes() ? "Ubah Catatan" : "Tambah Catatan",
                e -> openNoteDialog(day));
        edit.getStyle().set("color", PRIMARY);
        HorizontalLayout actions = new HorizontalLayout(edit);
        actions.getStyle().set("flex-wrap", "wrap");
        if (day.hasNotes()) {
            Button remove = new Button("Hapus Catatan", e -> openRemoveNoteDialog(day));
            remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
            actions.add(remove);
        }
        section.add(actions);
        return section;
    }

    private void openNoteDialog(ItineraryDay day) {
        if (currentUser == null || !currentUser.hasAccessToken()) {
            redirectToLogin();
            return;
        }
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle((day.hasNotes() ? "Ubah" : "Tambah")
                + " Catatan Perjalanan - " + day.getDayLabel());
        dialog.setWidth("600px");
        dialog.setMaxWidth("95vw");
        TextArea note = new TextArea("Catatan perjalanan");
        note.setWidthFull();
        note.setMinHeight("180px");
        note.setPlaceholder("Tuliskan agenda, pengingat, atau informasi penting perjalanan...");
        note.setValueChangeMode(ValueChangeMode.EAGER);
        note.setValue(day.hasNotes() ? day.getCatatan() : "");
        Button save = new Button("Simpan Catatan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Runnable validate = () -> {
            String value = note.getValue();
            int length = value.codePointCount(0, value.length());
            boolean tooLong = length > MAX_NOTE_LENGTH;
            note.setHelperText(length + " / 2000 karakter");
            note.setErrorMessage("Catatan maksimal 2000 karakter.");
            note.setInvalid(tooLong);
            save.setEnabled(!value.isBlank() && !tooLong);
        };
        note.addValueChangeListener(e -> validate.run());
        validate.run();
        save.addClickListener(e -> {
            String value = note.getValue();
            if (value.isBlank() || value.codePointCount(0, value.length()) > MAX_NOTE_LENGTH) return;
            save.setEnabled(false);
            changeNote(dialog, day, value, false);
        });
        dialog.add(new Paragraph("Catatan tidak memengaruhi biaya perjalanan."), note);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), save);
        dialog.open();
    }

    private void openRemoveNoteDialog(ItineraryDay day) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Hapus Catatan Perjalanan?");
        dialog.add(new Paragraph("Hapus catatan " + day.getDayLabel()
                + "? Destinasi, akomodasi, transportasi, dan biaya tidak akan berubah."));
        Button confirm = new Button("Hapus Catatan");
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        confirm.addClickListener(e -> {
            confirm.setEnabled(false);
            changeNote(dialog, day, null, true);
        });
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), confirm);
        dialog.open();
    }

    private void changeNote(Dialog dialog, ItineraryDay day, String note, boolean remove) {
        dialog.close();
        if (currentUser == null || !currentUser.hasAccessToken()) {
            redirectToLogin();
            return;
        }
        try {
            String action = remove
                    ? apiService.removeItineraryNote(day.getDayId(), currentUser.getAccessToken())
                    : apiService.saveItineraryNote(day.getDayId(), note, currentUser.getAccessToken());
            Notification.show(switch (action) {
                case "added" -> "Catatan perjalanan berhasil ditambahkan.";
                case "updated" -> "Catatan perjalanan berhasil diperbarui.";
                case "unchanged" -> "Catatan perjalanan tidak berubah.";
                case "removed" -> "Catatan perjalanan berhasil dihapus.";
                default -> "Catatan perjalanan berhasil diproses.";
            });
            loadItineraryDetail();
        } catch (ApiService.ApiException e) {
            if (e.getStatusCode() == 401 || e.getStatusCode() == 403) {
                redirectToLogin();
                return;
            }
            Notification.show(switch (e.getStatusCode()) {
                case 400 -> "Catatan atau permintaan tidak valid.";
                case 404 -> "Hari atau catatan tidak ditemukan atau tidak dapat diakses.";
                default -> "Perubahan gagal dikonfirmasi oleh server.";
            });
            loadItineraryDetail();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Notification.show("Hasil perubahan belum diketahui. Refresh Detail sebelum mencoba lagi.");
        } catch (IOException e) {
            Notification.show("Hasil perubahan belum diketahui. Memuat ulang detail.");
            loadItineraryDetail();
        }
    }

    private HorizontalLayout createInformationRow(
            VaadinIcon icon,
            String title,
            String description
    ) {

        HorizontalLayout row =
                new HorizontalLayout();

        row.setWidthFull();

        row.setAlignItems(Alignment.START);

        row.getStyle()
                .set("padding", "8px 0");

        Div iconBox = new Div();

        iconBox.getStyle()
                .set("background", "#E8F5F7")
                .set("border-radius", "10px")
                .set("width", "42px")
                .set("height", "42px")
                .set("flex-shrink", "0")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center");

        var informationIcon = icon.create();

        informationIcon.getStyle()
                .set("color", PRIMARY);

        iconBox.add(informationIcon);

        Div textContainer = new Div();

        textContainer.getStyle()
                .set("min-width", "0");

        Span titleLabel = new Span(title);

        titleLabel.getStyle()
                .set("font-weight", "600")
                .set("color", "#1E293B");

        Paragraph descriptionLabel =
                new Paragraph(description);

        descriptionLabel.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("margin", "4px 0 0")
                .set("white-space", "pre-wrap")
                .set("overflow-wrap", "anywhere");

        textContainer.add(
                titleLabel,
                descriptionLabel
        );

        row.add(
                iconBox,
                textContainer
        );

        row.expand(textContainer);

        return row;
    }

    // ==========================================
    // ERROR PAGE
    // ==========================================

    private void showErrorPage(
            String title,
            String message
    ) {

        removeAll();

        add(createHeader());

        VerticalLayout content =
                createContentLayout();

        content.add(createBackButton());

        Div errorCard = new Div();

        errorCard.setWidthFull();

        errorCard.getStyle()
                .set("background", "white")
                .set("border-radius", "14px")
                .set("padding", "40px 24px")
                .set("box-sizing", "border-box")
                .set("text-align", "center");

        var icon = VaadinIcon.WARNING.create();

        icon.setSize("48px");

        icon.getStyle()
                .set("color", PRIMARY);

        H2 errorTitle = new H2(title);

        Paragraph errorMessage =
                new Paragraph(message);

        errorMessage.getStyle()
                .set("color", TEXT_SECONDARY);

        errorCard.add(
                icon,
                errorTitle,
                errorMessage
        );

        content.add(errorCard);

        add(content);

        add(createFooter());
    }

    // ==========================================
    // AUTHENTICATION HELPERS
    // ==========================================

    private void clearLocalAuthentication() {

        VaadinSession session =
                VaadinSession.getCurrent();

        User user = session.getAttribute(User.class);

        if (user != null) {

            user.clearAuthentication();
        }

        if (currentUser != null) {

            currentUser.clearAuthentication();
            currentUser = null;
        }

        session.setAttribute(User.class, null);
    }

    private void redirectToLogin() {

        clearLocalAuthentication();

        removeAll();

        UI.getCurrent().navigate("login");
    }

    // ==========================================
    // FOOTER
    // ==========================================

    private Div createFooter() {

        Div footer = new Div();

        footer.setWidthFull();

        footer.setText(
                "\u00A9 2026 TRIPINAJA "
                + "- Smart Travel Itinerary Planner"
        );

        footer.getStyle()
                .set("text-align", "center")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("color", TEXT_SECONDARY)
                .set("font-size", "13px");

        return footer;
    }

    private void openManagementDialog(Itinerary itinerary, boolean remove) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(remove ? "Hapus Itinerary" : "Edit Itinerary");
        dialog.setWidth("460px");
        dialog.setMaxWidth("95vw");
        dialog.setCloseOnOutsideClick(false);
        VerticalLayout body = new VerticalLayout();
        body.setPadding(false);
        com.vaadin.flow.component.textfield.TextField title =
                new com.vaadin.flow.component.textfield.TextField("Judul itinerary");
        title.setWidthFull();
        title.setMaxLength(150);
        title.setValue(itinerary.getTitle());
        title.setValueChangeMode(ValueChangeMode.EAGER);
        com.vaadin.flow.component.textfield.IntegerField days =
                new com.vaadin.flow.component.textfield.IntegerField("Durasi (hari)");
        days.setWidthFull();
        days.setMin(1);
        days.setMax(30);
        days.setValue(itinerary.getTotalHari());
        Button confirm = new Button(remove ? "Hapus Permanen" : "Simpan Perubahan");
        confirm.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        if (remove) {
            confirm.addThemeVariants(ButtonVariant.LUMO_ERROR);
            body.add(new Paragraph("Hapus itinerary \"" + itinerary.getTitle() + "\" (#"
                    + itinerary.getItineraryId() + ") secara permanen? Seluruh hari, catatan, alokasi perjalanan dan budget ikut terhapus. Data master tetap tersedia."));
        } else {
            body.add(title, days, new Paragraph("Durasi 1–30 hari. Hanya hari terakhir yang kosong dapat dihapus. Alokasi malam harus tetap sesuai durasi."));
            Runnable validate = () -> confirm.setEnabled(!title.getValue().trim().isEmpty()
                    && days.getValue() != null && days.getValue() >= 1 && days.getValue() <= 30);
            title.addValueChangeListener(e -> validate.run());
            days.addValueChangeListener(e -> validate.run());
            validate.run();
        }
        confirm.addClickListener(e -> {
            if (currentUser == null || !currentUser.hasAccessToken()) {
                dialog.close(); redirectToLogin(); return;
            }
            confirm.setEnabled(false);
            try {
                String action = apiService.manageItinerary(itinerary.getItineraryId(),
                        title.getValue().trim(), days.getValue(), currentUser.getAccessToken(), remove);
                dialog.close();
                Notification.show(remove ? "Itinerary berhasil dihapus." :
                        "unchanged".equals(action) ? "Itinerary tidak berubah." : "Itinerary berhasil diperbarui.");
                if (remove) UI.getCurrent().navigate("traveler/itineraries");
                else loadItineraryDetail();
            } catch (ApiService.ApiException ex) {
                if (ex.getStatusCode() == 401 || ex.getStatusCode() == 403) {
                    dialog.close(); redirectToLogin(); return;
                }
                Notification.show(ex.getMessage());
                dialog.close(); loadItineraryDetail();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt(); dialog.close();
                Notification.show("Hasil belum diketahui. Refresh Detail sebelum mencoba lagi.");
            } catch (IOException | RuntimeException ex) {
                dialog.close();
                Notification.show("Hasil belum diketahui. Memuat ulang detail.");
                loadItineraryDetail();
            }
        });
        dialog.add(body);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), confirm);
        dialog.open();
    }

}
