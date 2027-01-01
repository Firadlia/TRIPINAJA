
package com.tripinaja.view;

import com.tripinaja.model.Itinerary;
import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Route("traveler/itineraries")
@PageTitle("Itinerary Saya | TRIPINAJA")
public class ItineraryView extends VerticalLayout
        implements BeforeEnterObserver {

    private static final String PRIMARY = "#087E8B";
    private static final String BACKGROUND = "#F0F7F9";
    private static final String TEXT_SECONDARY = "#64748B";

    private final ApiService apiService = new ApiService();

    private final Div itineraryContainer = new Div();

    private final H2 totalItineraryValue = new H2("0");
    private final H2 totalDaysValue = new H2("0");

    private User currentUser;

    public ItineraryView() {

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        getStyle()
                .set("background", BACKGROUND)
                .set("overflow", "auto");
    }

    // ==========================================
    // AUTHENTICATION AND AUTHORIZATION
    // ==========================================

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        VaadinSession session = VaadinSession.getCurrent();

        User user = session.getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {

            clearLocalAuthentication();

            event.rerouteTo("login");
            return;
        }

        try {

            User verifiedUser = apiService.getCurrentUser(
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

                showError("Gagal memverifikasi sesi.");

                event.rerouteTo("traveler/dashboard");
            }

            return;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            event.rerouteTo("traveler/dashboard");
            return;

        } catch (IOException e) {

            showError("Backend tidak dapat dihubungi.");

            event.rerouteTo("traveler/dashboard");
            return;
        }

        removeAll();

        buildPage();

        loadItineraries();

        // Membaca query parameter dari dashboard
        boolean openCreateForm = event.getLocation()
                .getQueryParameters()
                .getParameters()
                .getOrDefault("create", List.of())
                .contains("true");

        // Membuka formulir setelah navigasi selesai
        if (openCreateForm
                && currentUser != null
                && currentUser.hasAccessToken()) {

            UI.getCurrent().beforeClientResponse(
                    this,
                    context -> {

                        if (isAttached()
                                && currentUser != null
                                && currentUser.hasAccessToken()) {

                            // Menghapus query parameter agar
                            // refresh tidak membuka dialog lagi
                            UI.getCurrent()
                                    .getPage()
                                    .getHistory()
                                    .replaceState(
                                            null,
                                            "/traveler/itineraries"
                                    );

                            openCreateItineraryDialog();
                        }
                    }
            );
        }
    }

    // ==========================================
    // BUILD PAGE
    // ==========================================

    private void buildPage() {

        add(createHeader());

        VerticalLayout content = new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1200px");
        content.setPadding(false);
        content.setSpacing(true);

        content.getStyle()
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("margin", "0 auto");

        Button backButton = new Button(
                "Kembali ke Dashboard",
                VaadinIcon.ARROW_LEFT.create()
        );

        backButton.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY
        );

        backButton.getStyle()
                .set("color", PRIMARY);

        backButton.addClickListener(event ->
                UI.getCurrent().navigate(
                        "traveler/dashboard"
                )
        );

        H1 title = new H1("Itinerary Saya");

        title.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0")
                .set("font-size", "32px");

        Paragraph subtitle = new Paragraph(
                "Rencanakan perjalanan dan ciptakan "
                + "pengalaman baru bersama TRIPINAJA."
        );

        subtitle.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("margin-top", "0");

        content.add(
                backButton,
                title,
                subtitle,
                createActionBar(),
                createSummarySection()
        );

        H2 listTitle = new H2("Daftar Rencana Perjalanan");

        listTitle.getStyle()
                .set("font-size", "22px")
                .set("color", "#1E293B");

        itineraryContainer.setWidthFull();

        itineraryContainer.getStyle()
                .set("display", "grid")
                .set(
                        "grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 300px), 1fr))"
                )
                .set("gap", "20px");

        content.add(
                listTitle,
                itineraryContainer
        );

        add(content);

        add(createFooter());
    }

    // ==========================================
    // HEADER
    // ==========================================

    private HorizontalLayout createHeader() {

        HorizontalLayout header = new HorizontalLayout();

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
                currentUser.getName()
        );

        userName.getStyle()
                .set("color", "white")
                .set("font-weight", "500");

        header.add(brand, userName);

        header.expand(brand);

        return header;
    }

    // ==========================================
    // ACTION BUTTONS
    // ==========================================

    private HorizontalLayout createActionBar() {

        Button createButton = new Button(
                "Buat Itinerary Baru",
                VaadinIcon.PLUS.create()
        );

        createButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        createButton.getStyle()
                .set("background", PRIMARY)
                .set("color", "white");

        createButton.addClickListener(event ->
                 openCreateItineraryDialog()
        );

        Button refreshButton = new Button(
                "Refresh",
                VaadinIcon.REFRESH.create()
        );

        refreshButton.addClickListener(event ->
                loadItineraries()
        );

        HorizontalLayout actions =
                new HorizontalLayout(
                        createButton,
                        refreshButton
                );

        actions.setWidthFull();

        actions.getStyle()
                .set("flex-wrap", "wrap");

        return actions;
    }

    
// ==========================================
// CREATE ITINERARY DIALOG
// ==========================================

private void openCreateItineraryDialog() {

    if (currentUser == null
            || !currentUser.hasAccessToken()) {

        redirectToLogin();
        return;
    }

    Dialog dialog = new Dialog();

    dialog.setHeaderTitle("Buat Itinerary Baru");

    dialog.setWidth("480px");
    dialog.setMaxWidth("95vw");

    dialog.setCloseOnEsc(true);
    dialog.setCloseOnOutsideClick(false);

    // Deskripsi formulir
    Paragraph description = new Paragraph(
            "Masukkan judul dan durasi perjalanan "
            + "untuk membuat itinerary baru."
    );

    description.getStyle()
            .set("color", TEXT_SECONDARY)
            .set("margin-top", "0");

    // Input judul perjalanan
    TextField titleField = new TextField(
            "Judul Perjalanan"
    );

    titleField.setWidthFull();

    titleField.setPlaceholder(
            "Contoh: Liburan ke Banyuwangi"
    );

    titleField.setRequiredIndicatorVisible(true);
    titleField.setMaxLength(150);

    titleField.setValueChangeMode(
            ValueChangeMode.EAGER
    );

    titleField.setHelperText("0/150 karakter");

    titleField.addValueChangeListener(event -> {

        String value = event.getValue();

        titleField.setHelperText(
                value.length() + "/150 karakter"
        );

        titleField.setInvalid(false);
    });

    // Input durasi perjalanan
    IntegerField durationField = new IntegerField(
            "Durasi Perjalanan (Hari)"
    );

    durationField.setWidthFull();
    durationField.setRequiredIndicatorVisible(true);

    durationField.setMin(1);
    durationField.setMax(30);
    durationField.setStepButtonsVisible(true);
    durationField.setValue(1);

    durationField.setHelperText(
            "Minimal 1 hari dan maksimal 30 hari."
    );

    // Ringkasan jumlah hari
    Div informationBox = new Div();

    informationBox.getStyle()
            .set("background", "#E8F5F7")
            .set("border-radius", "10px")
            .set("padding", "16px")
            .set("color", PRIMARY);

    Span informationTitle = new Span(
            "Ringkasan Rencana Perjalanan"
    );

    informationTitle.getStyle()
            .set("font-weight", "600")
            .set("display", "block");

    Paragraph informationText = new Paragraph(
            "Sistem akan membuat 1 rincian "
            + "hari perjalanan secara otomatis."
    );

    informationText.getStyle()
            .set("margin-bottom", "0");

    informationBox.add(
            informationTitle,
            informationText
    );

    durationField.addValueChangeListener(event -> {

        Integer value = event.getValue();

        durationField.setInvalid(false);

        if (value != null
                && value >= 1
                && value <= 30) {

            informationText.setText(
                    "Sistem akan membuat "
                    + value
                    + " rincian hari perjalanan "
                    + "secara otomatis."
            );

        } else {

            informationText.setText(
                    "Masukkan durasi perjalanan "
                    + "antara 1 sampai 30 hari."
            );
        }
    });

    // Menyusun komponen formulir
    VerticalLayout form = new VerticalLayout(
            description,
            titleField,
            durationField,
            informationBox
    );

    form.setWidthFull();
    form.setPadding(false);
    form.setSpacing(true);

    dialog.add(form);

    // Tombol batal
    Button cancelButton = new Button(
            "Batal",
            event -> dialog.close()
    );

    // Tombol simpan
    Button saveButton = new Button(
            "Buat Itinerary",
            VaadinIcon.CHECK.create()
    );

    saveButton.addThemeVariants(
            ButtonVariant.LUMO_PRIMARY
    );

    saveButton.getStyle()
            .set("background", PRIMARY)
            .set("color", "white");

    saveButton.addClickListener(event -> {

        String title = titleField.getValue().strip();

        Integer totalHari = durationField.getValue();

        boolean valid = true;

        // Validasi judul
        if (title.isBlank()) {

            titleField.setInvalid(true);

            titleField.setErrorMessage(
                    "Judul perjalanan wajib diisi."
            );

            valid = false;

        } else if (title.length() > 150) {

            titleField.setInvalid(true);

            titleField.setErrorMessage(
                    "Judul maksimal 150 karakter."
            );

            valid = false;
        }

        // Validasi durasi
        if (totalHari == null
                || totalHari < 1
                || totalHari > 30) {

            durationField.setInvalid(true);

            durationField.setErrorMessage(
                    "Durasi harus antara 1 sampai 30 hari."
            );

            valid = false;
        }

        if (!valid) {
            return;
        }

        // Memeriksa kembali autentikasi
        if (currentUser == null
                || !currentUser.hasAccessToken()) {

            dialog.close();
            redirectToLogin();

            return;
        }

        // Mencegah pengiriman berulang
        saveButton.setEnabled(false);
        cancelButton.setEnabled(false);

        dialog.setCloseOnEsc(false);

        try {

            Itinerary createdItinerary =
                    apiService.createItinerary(
                            title,
                            totalHari,
                            currentUser.getAccessToken()
                    );

            // Pemeriksaan hasil respons
            if (createdItinerary.getTravelerId()
                    != currentUser.getId()
                    || createdItinerary.getTotalHari()
                    != totalHari
                    || createdItinerary.getDayCount()
                    != totalHari) {

                throw new IOException(
                        "Respons itinerary tidak sesuai."
                );
            }

            dialog.close();

            Notification success =
                    Notification.show(
                            "Itinerary berhasil dibuat!",
                            3500,
                            Notification.Position.TOP_CENTER
                    );

            success.addThemeVariants(
                    NotificationVariant.LUMO_SUCCESS
            );

            // Memperbarui daftar itinerary
            loadItineraries();

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                dialog.close();

                redirectToLogin();

            } else if (e.getStatusCode() == 400) {

                showError(e.getMessage());

            } else {

                dialog.close();

                showError(
                        "Hasil penyimpanan belum dapat "
                        + "dipastikan. Periksa daftar "
                        + "itinerary sebelum mencoba lagi."
                );

                loadItineraries();
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            dialog.close();

            showError(
                    "Proses terhenti. Periksa daftar "
                    + "itinerary sebelum mencoba lagi."
            );

        } catch (IOException e) {

            dialog.close();

            showError(
                    "Hasil penyimpanan belum dapat "
                    + "dipastikan. Periksa daftar "
                    + "itinerary sebelum mencoba lagi."
            );

            loadItineraries();

        } finally {

            saveButton.setEnabled(true);
            cancelButton.setEnabled(true);

            dialog.setCloseOnEsc(true);
        }
    });

    dialog.getFooter().add(
            cancelButton,
            saveButton
    );

    dialog.open();

    titleField.focus();
}

    
    // ==========================================
    // SUMMARY SECTION
    // ==========================================

    private Div createSummarySection() {

        Div summary = new Div();

        summary.setWidthFull();

        summary.getStyle()
                .set("display", "grid")
                .set(
                        "grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 220px), 1fr))"
                )
                .set("gap", "16px");

        summary.add(
                createSummaryCard(
                        "Total Itinerary",
                        totalItineraryValue,
                        VaadinIcon.CALENDAR
                ),
                createSummaryCard(
                        "Total Hari Perjalanan",
                        totalDaysValue,
                        VaadinIcon.CLOCK
                )
        );

        return summary;
    }

    private Div createSummaryCard(
            String label,
            H2 value,
            VaadinIcon icon
    ) {

        Div card = new Div();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "14px")
                .set("padding", "22px")
                .set(
                        "box-shadow",
                        "0 3px 12px rgba(0,0,0,0.05)"
                );

        var cardIcon = icon.create();

        cardIcon.getStyle()
                .set("color", PRIMARY);

        Paragraph caption = new Paragraph(label);

        caption.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("margin-bottom", "4px");

        value.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0")
                .set("font-size", "32px");

        card.add(
                cardIcon,
                caption,
                value
        );

        return card;
    }

    // ==========================================
    // LOAD ITINERARIES FROM API
    // ==========================================

    private void loadItineraries() {

        if (currentUser == null
                || !currentUser.hasAccessToken()) {

            redirectToLogin();
            return;
        }

        itineraryContainer.removeAll();

        totalItineraryValue.setText("-");
        totalDaysValue.setText("-");

        try {

            List<Itinerary> itineraries =
                    apiService.getItineraries(
                            currentUser.getAccessToken()
                    );

            // Pemeriksaan tambahan kepemilikan data
            for (Itinerary itinerary : itineraries) {

                if (itinerary.getTravelerId()
                        != currentUser.getId()) {

                    throw new IOException(
                            "Kepemilikan itinerary tidak sesuai."
                    );
                }
            }

            int totalDays = itineraries.stream()
                    .mapToInt(Itinerary::getTotalHari)
                    .sum();

            totalItineraryValue.setText(
                    String.valueOf(itineraries.size())
            );

            totalDaysValue.setText(
                    String.valueOf(totalDays)
            );

            if (itineraries.isEmpty()) {

                showEmptyState();

                return;
            }

            for (Itinerary itinerary : itineraries) {

                itineraryContainer.add(
                        createItineraryCard(itinerary)
                );
            }

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                redirectToLogin();

            } else {

                showLoadError();
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showLoadError();

        } catch (IOException e) {

            showLoadError();
        }
    }

    // ==========================================
    // ITINERARY CARD
    // ==========================================

    private Div createItineraryCard(
            Itinerary itinerary
    ) {

        Div card = new Div();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set(
                        "box-shadow",
                        "0 4px 15px rgba(0,0,0,0.06)"
                )
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("gap", "12px");

        var icon = VaadinIcon.MAP_MARKER.create();

        icon.setSize("32px");

        icon.getStyle()
                .set("color", PRIMARY);

        H3 title = new H3(
                itinerary.getTitle()
        );

        title.getStyle()
                .set("margin", "0")
                .set("color", "#1E293B")
                .set("overflow-wrap", "anywhere");

        Span itineraryId = new Span(
                "Itinerary #" + itinerary.getItineraryId()
        );

        itineraryId.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("font-size", "13px");

        Span duration = new Span(
                itinerary.getDurationLabel()
        );

        NumberFormat rupiah =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("id-ID")
                );

        Span cost = new Span(
                "Total biaya: "
                + rupiah.format(
                        itinerary.getTotalBiaya()
                )
        );

        Button detailButton = new Button(
                "Lihat Detail Itinerary",
                VaadinIcon.ARROW_RIGHT.create()
        );

        detailButton.setWidthFull();

        detailButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        detailButton.getStyle()
                .set("background", PRIMARY)
                .set("color", "white")
                .set("margin-top", "auto");

        detailButton.addClickListener(event ->
                UI.getCurrent().navigate(
                ItineraryDetailView.class,
                itinerary.getItineraryId()
                )
        );

        card.add(
                icon,
                title,
                itineraryId,
                duration,
                cost,
                detailButton
        );

        return card;
    }

    // ==========================================
    // EMPTY STATE
    // ==========================================

    private void showEmptyState() {

        Div emptyState = new Div();

        emptyState.getStyle()
                .set("background", "white")
                .set("padding", "40px 20px")
                .set("border-radius", "14px")
                .set("text-align", "center");

        var icon = VaadinIcon.CALENDAR.create();

        icon.setSize("48px");

        icon.getStyle()
                .set("color", PRIMARY);

        H3 title = new H3(
                "Belum Ada Itinerary"
        );

        Paragraph description = new Paragraph(
                "Kamu belum memiliki rencana perjalanan. "
                + "Mulai buat itinerary pertamamu!"
        );

        description.getStyle()
                .set("color", TEXT_SECONDARY);

        emptyState.add(
                icon,
                title,
                description
        );

        itineraryContainer.add(emptyState);
    }

    // ==========================================
    // ERROR HANDLING
    // ==========================================

    private void showLoadError() {

        itineraryContainer.removeAll();

        totalItineraryValue.setText("-");
        totalDaysValue.setText("-");

        Div errorState = new Div();

        errorState.getStyle()
                .set("background", "white")
                .set("padding", "30px")
                .set("border-radius", "14px")
                .set("text-align", "center");

        H3 title = new H3(
                "Gagal Memuat Itinerary"
        );

        Paragraph message = new Paragraph(
                "Pastikan backend berjalan, "
                + "kemudian coba kembali."
        );

        Button retryButton = new Button(
                "Coba Lagi",
                VaadinIcon.REFRESH.create()
        );

        retryButton.addClickListener(event ->
                loadItineraries()
        );

        errorState.add(
                title,
                message,
                retryButton
        );

        itineraryContainer.add(errorState);
    }

    private void showError(String message) {

        Notification notification =
                Notification.show(
                        message,
                        4000,
                        Notification.Position.MIDDLE
                );

        notification.addThemeVariants(
                NotificationVariant.LUMO_ERROR
        );
    }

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

        itineraryContainer.removeAll();

        UI.getCurrent().navigate("login");
    }

    // ==========================================
    // FOOTER
    // ==========================================

    private Div createFooter() {

        Div footer = new Div();

        footer.setWidthFull();

        footer.setText(
                "\u00A9 2026 TRIPINAJA - Smart Travel Itinerary Planner"
        );

        footer.getStyle()
                .set("text-align", "center")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("color", TEXT_SECONDARY)
                .set("font-size", "13px");

        return footer;
    }
}
