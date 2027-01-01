package com.tripinaja.view;

import com.tripinaja.model.User;
import com.tripinaja.model.Itinerary;
import com.tripinaja.model.ItineraryDay;
import com.tripinaja.model.BudgetSummary;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.VaadinSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Route("traveler/budget")
@PageTitle("Budget Perjalanan | TRIPINAJA")
public class BudgetDashboardView extends VerticalLayout
        implements BeforeEnterObserver {

    private static final String PRIMARY = "#087E8B";
    private static final String BACKGROUND = "#F0F7F9";
    private static final String SECONDARY = "#64748B";

    private final ApiService apiService = new ApiService();

    private final ComboBox<Itinerary> selector =
            new ComboBox<>("Pilih Itinerary");

    private final VerticalLayout result =
            new VerticalLayout();

    private User currentUser;

    public BudgetDashboardView() {
        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);
        getStyle().set("background", BACKGROUND);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        removeAll();

        VaadinSession session = VaadinSession.getCurrent();
        User user = session.getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {
            event.rerouteTo("login");
            return;
        }

        try {
            User verified = apiService.getCurrentUser(
                    user.getAccessToken());

            if (verified.getId() != user.getId()) {
                clearAuthentication();
                event.rerouteTo("login");
                return;
            }

            if (!verified.isTraveler()) {
                event.rerouteTo("");
                return;
            }

            verified.setAccessToken(user.getAccessToken());
            verified.setTokenType(user.getTokenType());
            verified.setExpiresIn(user.getExpiresIn());

            session.setAttribute(User.class, verified);
            user.clearAuthentication();

            currentUser = verified;

            buildPage();

        } catch (ApiService.ApiException e) {
            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {
                clearAuthentication();
                event.rerouteTo("login");
            } else {
                showPageError();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showPageError();
        } catch (IOException e) {
            showPageError();
        }
    }

    private void buildPage()
            throws IOException, InterruptedException {

        H2 brand = new H2("TRIPINAJA");
        brand.getStyle()
                .set("color", "white")
                .set("margin", "0");

        Button back = new Button("Dashboard", e ->
                UI.getCurrent().navigate("traveler/dashboard"));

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

        VerticalLayout content = new VerticalLayout();
        content.setWidthFull();
        content.setMaxWidth("1200px");

        content.getStyle()
                .set("margin", "0 auto")
                .set("padding", "24px")
                .set("box-sizing", "border-box");

        H1 title = new H1("Budget Perjalanan");
        title.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0");

        Paragraph subtitle = new Paragraph(
                "Pantau dan kelola anggaran perjalananmu.");

        subtitle.getStyle().set("color", SECONDARY);

        List<Itinerary> itineraries =
                apiService.getItineraries(
                        currentUser.getAccessToken());

        for (Itinerary item : itineraries) {
            if (item.getTravelerId() != currentUser.getId()) {
                throw new IOException(
                        "Data itinerary tidak sesuai.");
            }
        }

        selector.setWidthFull();
        selector.setPlaceholder("Pilih rencana perjalanan");

        selector.setItemLabelGenerator(item ->
                item.getTitle() + " - "
                        + item.getTotalHari() + " hari");

        selector.setItems(itineraries);

        Button refresh = new Button("Refresh Data", e -> {
            if (selector.getValue() != null) {
                loadBudget(selector.getValue());
            }
        });

        VerticalLayout selectionCard = card();
        selectionCard.add(selector, refresh);

        result.setWidthFull();
        result.setPadding(false);

        content.add(title, subtitle, selectionCard, result);
        add(header, content);

        selector.addValueChangeListener(e -> {
            result.removeAll();

            if (e.getValue() != null) {
                loadBudget(e.getValue());
            }
        });

        if (itineraries.isEmpty()) {
            selector.setEnabled(false);
            refresh.setEnabled(false);

            VerticalLayout empty = card();

            empty.add(
                    new H3("Belum ada itinerary"),
                    new Paragraph(
                            "Buat rencana perjalanan terlebih dahulu."),
                    primaryButton("Buat Itinerary", () ->
                            UI.getCurrent().navigate(
                                    "traveler/itineraries"))
            );

            result.add(empty);
        } else {
            selector.setValue(itineraries.get(0));
        }
    }

    private String accessToken() throws IOException {
        User active = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (active == null
                || !active.hasAccessToken()
                || !active.isTraveler()
                || active.getId() != currentUser.getId()) {

            throw new IOException(
                    "Session pengguna tidak valid.");
        }

        return active.getAccessToken();
    }

    private void loadBudget(Itinerary selected) {
        result.removeAll();

        try {
            String token = accessToken();
            int id = selected.getItineraryId();

            Itinerary detail =
                    apiService.getItineraryById(id, token);

            BudgetSummary summary =
                    apiService.getBudgetSummary(id, token);

            if (detail.getItineraryId() != id
                    || detail.getTravelerId() != currentUser.getId()
                    || summary.getItineraryId() != id
                    || summary.getTravelerId() != currentUser.getId()
                    || detail.getTotalHari() != summary.getTotalHari()
                    || detail.getDayCount() != detail.getTotalHari()
                    || detail.getTotalBiaya().compareTo(
                            summary.getTotalBiaya()) != 0) {

                throw new IOException(
                        "Ringkasan perjalanan tidak konsisten.");
            }

            renderBudget(detail, summary);

        } catch (ApiService.ApiException e) {
            handleApiError(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showResultError();
        } catch (IOException | RuntimeException e) {
            showResultError();
        }
    }

    private void renderBudget(
            Itinerary detail, BudgetSummary summary) {

        result.add(new H2(detail.getTitle()));

        Div metrics = new Div();
        metrics.setWidthFull();

        metrics.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, minmax(210px, 1fr))")
                .set("gap", "16px");

        metrics.add(
                metric("Total Anggaran",
                        summary.hasBudget()
                                ? money(summary.getBudget())
                                : "Belum ditetapkan",
                        PRIMARY),

                metric("Estimasi Biaya",
                        money(summary.getTotalBiaya()),
                        "#1E293B"),

                metric(summary.isOverBudget()
                                ? "Kekurangan Anggaran"
                                : "Sisa Anggaran",
                        !summary.hasBudget() ? "-"
                                : money(summary.isOverBudget()
                                        ? summary.getOverBudgetAmount()
                                        : summary.getRemainingBudget()),
                        summary.getStatusColor()),

                metric("Penggunaan Anggaran",
                        summary.getUsageLabel(),
                        summary.getStatusColor())
        );

        VerticalLayout progressCard = card();

        Span status = new Span(summary.getStatusLabel());
        status.getStyle()
                .set("color", summary.getStatusColor())
                .set("font-weight", "600");

        ProgressBar progress = new ProgressBar();
        progress.setWidthFull();
        progress.setValue(summary.getProgressValue());

        progress.getElement().setAttribute(
                "aria-label", "Penggunaan anggaran");

        progress.getStyle().set(
                "--lumo-primary-color",
                summary.getStatusColor());

        progressCard.add(
                new H3("Status Anggaran"),
                status,
                progress,
                new Span(summary.getUsageLabel()));

        VerticalLayout breakdown = card();
        breakdown.add(new H3("Rincian Estimasi Biaya"));

        try {
            BigDecimal destination = BigDecimal.ZERO;
            BigDecimal accommodation = BigDecimal.ZERO;
            BigDecimal transport = BigDecimal.ZERO;

            for (ItineraryDay day : detail.getDays()) {
                destination = destination.add(
                        day.getTotalDestinationCost());

                accommodation = accommodation.add(
                        day.getTotalAccommodationCost());

                transport = transport.add(
                        day.getTotalTransportCost());
            }

            BigDecimal calculated = destination
                    .add(accommodation).add(transport);

            if (calculated.compareTo(
                    summary.getTotalBiaya()) != 0) {

                breakdown.add(new Paragraph(
                        "Rincian biaya belum konsisten dengan "
                        + "total backend. Silakan refresh data."));

            } else {
                breakdown.add(
                        costRow("Destinasi Wisata", destination,
                                calculated, "#0D9488"),

                        costRow("Akomodasi", accommodation,
                                calculated, "#0284C7"),

                        costRow("Transportasi", transport,
                                calculated, "#D97706"),

                        new Hr(),

                        new H3("Total: " + money(calculated))
                );
            }

        } catch (IllegalStateException e) {
            breakdown.add(new Paragraph(
                    "Detail biaya belum tersedia secara lengkap."));
        }

        HorizontalLayout actions = new HorizontalLayout();
        actions.getStyle().set("flex-wrap", "wrap");

        actions.add(primaryButton(
                summary.hasBudget()
                        ? "Ubah Anggaran"
                        : "Atur Anggaran",
                () -> openBudgetDialog(summary)));

        if (summary.hasBudget()) {
            Button remove = new Button(
                    "Hapus Anggaran",
                    e -> openRemoveDialog(summary));

            remove.addThemeVariants(ButtonVariant.LUMO_ERROR);
            actions.add(remove);
        }

        actions.add(new Button("Itinerary Saya", e ->
                UI.getCurrent().navigate("traveler/itineraries")));

        result.add(metrics, progressCard, breakdown, actions);
    }

    private VerticalLayout costRow(
            String label, BigDecimal value,
            BigDecimal total, String color) {

        VerticalLayout row = new VerticalLayout();
        row.setPadding(false);
        row.setWidthFull();

        HorizontalLayout line = new HorizontalLayout();
        line.setWidthFull();

        Span name = new Span(label);
        Span amount = new Span(money(value));

        amount.getStyle().set("font-weight", "600");

        line.add(name, amount);
        line.expand(name);

        double fraction = total.signum() > 0
                ? value.doubleValue() / total.doubleValue()
                : 0.0;

        ProgressBar bar = new ProgressBar();

        bar.setWidthFull();
        bar.setValue(Math.max(0.0, Math.min(1.0, fraction)));

        bar.getElement().setAttribute("aria-label", label);
        bar.getStyle().set("--lumo-primary-color", color);

        row.add(line, bar);

        return row;
    }

    private void openBudgetDialog(BudgetSummary summary) {

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle(
                summary.hasBudget()
                        ? "Ubah Anggaran"
                        : "Atur Anggaran");

        TextField amount = new TextField("Anggaran (Rp)");
        amount.setWidthFull();
        amount.setPlaceholder("Contoh: 2000000");

        amount.setHelperText(
                "Gunakan angka tanpa pemisah ribuan. "
                + "Desimal menggunakan titik.");

        if (summary.hasBudget()) {
            amount.setValue(summary.getBudget()
                    .stripTrailingZeros().toPlainString());
        }

        Button save = primaryButton("Simpan", () -> {
            BigDecimal value;

            try {
                String raw = amount.getValue().trim();

                if (!raw.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                    throw new IllegalArgumentException();
                }

                value = new BigDecimal(raw);

                if (value.signum() <= 0
                        || value.compareTo(
                                ApiService.MAX_BUDGET) > 0) {

                    throw new IllegalArgumentException();
                }

            } catch (IllegalArgumentException e) {
                amount.setInvalid(true);
                amount.setErrorMessage(
                        "Masukkan nominal anggaran yang valid.");
                return;
            }

            changeBudget(summary, value, false, dialog);
        });

        dialog.add(amount);
        dialog.getFooter().add(
                new Button("Batal", e -> dialog.close()), save);

        dialog.open();
    }

    private void openRemoveDialog(BudgetSummary summary) {

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Hapus Anggaran?");

        dialog.add(new Paragraph(
                "Anggaran akan dihapus. "
                + "Rencana perjalanan dan estimasi biaya tetap tersimpan."));

        Button remove = new Button("Hapus", e ->
                changeBudget(summary, BigDecimal.ZERO, true, dialog));

        remove.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY,
                ButtonVariant.LUMO_ERROR);

        dialog.getFooter().add(
                new Button("Batal", e -> dialog.close()), remove);

        dialog.open();
    }

    private void changeBudget(
            BudgetSummary previous,
            BigDecimal amount,
            boolean remove,
            Dialog dialog) {

        Itinerary selected = selector.getValue();

        if (selected == null
                || selected.getItineraryId()
                        != previous.getItineraryId()) {
            dialog.close();
            return;
        }

        try {
            String token = accessToken();

            BudgetSummary updated = remove
                    ? apiService.removeItineraryBudget(
                            previous.getItineraryId(), token)
                    : apiService.setItineraryBudget(
                            previous.getItineraryId(), amount, token);

            if (updated.getItineraryId()
                        != previous.getItineraryId()
                    || updated.getTravelerId()
                        != currentUser.getId()
                    || (remove && updated.hasBudget())
                    || (!remove && (!updated.hasBudget()
                        || updated.getBudget().compareTo(amount) != 0))) {

                throw new IOException(
                        "Perubahan anggaran belum terkonfirmasi.");
            }

            dialog.close();

            Notification.show(remove
                    ? "Anggaran berhasil dihapus."
                    : "Anggaran berhasil disimpan.");

            loadBudget(selected);

        } catch (ApiService.ApiException e) {
            dialog.close();
            handleApiError(e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            dialog.close();
            showResultError();

        } catch (IOException | RuntimeException e) {
            dialog.close();
            showResultError();
        }
    }

    private VerticalLayout card() {
        VerticalLayout card = new VerticalLayout();
        card.setWidthFull();

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("box-shadow",
                        "0 4px 15px rgba(0,0,0,0.06)");

        return card;
    }

    private VerticalLayout metric(
            String label, String value, String color) {

        VerticalLayout card = card();

        Span caption = new Span(label);
        caption.getStyle().set("color", SECONDARY);

        H3 amount = new H3(value);
        amount.getStyle()
                .set("color", color)
                .set("margin", "0")
                .set("overflow-wrap", "anywhere");

        card.add(caption, amount);

        return card;
    }

    private Button primaryButton(String label, Runnable action) {

        Button button = new Button(label, e -> action.run());

        button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        button.getStyle()
                .set("background", PRIMARY)
                .set("color", "white");

        return button;
    }

    private String money(BigDecimal value) {
        if (value == null) {
            return "-";
        }

        NumberFormat format = NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("id-ID"));

        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(2);

        return format.format(value);
    }

    private void clearAuthentication() {
        VaadinSession session = VaadinSession.getCurrent();
        User user = session.getAttribute(User.class);

        if (user != null) {
            user.clearAuthentication();
        }

        session.setAttribute(User.class, null);
        currentUser = null;
    }

    private void handleApiError(ApiService.ApiException e) {
        if (e.getStatusCode() == 401
                || e.getStatusCode() == 403) {

            clearAuthentication();
            removeAll();
            UI.getCurrent().navigate("login");

        } else {
            showResultError();
        }
    }

    private void showResultError() {
        result.removeAll();

        result.add(new Paragraph(
                "Data atau perubahan anggaran belum dapat "
                + "dikonfirmasi. Silakan refresh data."));

        result.add(new Button("Coba Lagi", e -> {
            if (selector.getValue() != null) {
                loadBudget(selector.getValue());
            }
        }));
    }

    private void showPageError() {
        removeAll();

        add(new Paragraph(
                "Budget Dashboard belum dapat dimuat."),

                new Button("Coba Lagi", e ->
                        UI.getCurrent().getPage().reload()),

                new Button("Kembali ke Dashboard", e ->
                        UI.getCurrent().navigate(
                                "traveler/dashboard")));
    }
}