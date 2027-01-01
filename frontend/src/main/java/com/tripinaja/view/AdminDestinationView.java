package com.tripinaja.view;

import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;
import tools.jackson.databind.JsonNode;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.*;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.VaadinSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;

@Route("admin/destinations")
@PageTitle("Manajemen Destinasi | TRIPINAJA")
public class AdminDestinationView extends VerticalLayout
        implements BeforeEnterObserver {

    private static final String PRIMARY = "#087E8B";

    private final ApiService api = new ApiService();

    private final Grid<JsonNode> grid =
            new Grid<>();

    private final List<JsonNode> destinations =
            new ArrayList<>();

    private final List<JsonNode> provinces =
            new ArrayList<>();

    private final TextField search =
            new TextField("Cari Destinasi");

    private final ComboBox<JsonNode> provinceFilter =
            new ComboBox<>("Filter Provinsi");

    private final Span summary = new Span();

    private final Button addButton =
            new Button("Tambah Destinasi");

    private User currentUser;

    public AdminDestinationView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(true);

        getStyle()
                .set("background", "#F0F7F9")
                .set("box-sizing", "border-box");

        buildLayout();
    }

    // ==========================================
    // AUTHORIZATION
    // ==========================================

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {
            event.rerouteTo("login");
            return;
        }

        if (!user.isAdmin()) {
            event.rerouteTo("traveler/dashboard");
            return;
        }

        currentUser = user;

        reloadData();
    }

    // ==========================================
    // PAGE LAYOUT
    // ==========================================

    private void buildLayout() {

        Button back = new Button(
                "Kembali ke Dashboard",
                e -> UI.getCurrent()
                        .navigate("admin/dashboard")
        );

        H1 title = new H1("Manajemen Destinasi");

        title.getStyle()
                .set("color", PRIMARY)
                .set("margin-bottom", "0");

        Paragraph subtitle = new Paragraph(
                "Tambah, ubah, cari, dan kelola "
                + "data destinasi wisata TRIPINAJA."
        );

        subtitle.getStyle()
                .set("color", "#64748B");

        search.setPlaceholder("Nama atau lokasi...");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.EAGER);
        search.addValueChangeListener(e -> applyFilters());

        provinceFilter.setItemLabelGenerator(
                p -> p.path("name").asText()
        );

        provinceFilter.setPlaceholder("Semua Provinsi");
        provinceFilter.setClearButtonVisible(true);

        provinceFilter.addValueChangeListener(
                e -> applyFilters()
        );

        addButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        addButton.setEnabled(false);

        addButton.addClickListener(
                e -> openEditor(null)
        );

        Button refresh = new Button(
                "Refresh",
                e -> reloadData()
        );

        HorizontalLayout toolbar =
                new HorizontalLayout(
                        search,
                        provinceFilter,
                        refresh,
                        addButton
                );

        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");

        summary.getStyle()
                .set("color", PRIMARY)
                .set("font-weight", "600");

        configureGrid();

        add(
                back,
                title,
                subtitle,
                toolbar,
                summary,
                grid
        );
    }

    private void configureGrid() {

        grid.setWidthFull();
        grid.setHeight("580px");

        grid.addColumn(
                d -> d.path("destinasi_id").asInt()
        ).setHeader("ID")
         .setWidth("80px")
         .setFlexGrow(0)
         .setSortable(true);

        grid.addColumn(
                d -> d.path("name").asText()
        ).setHeader("Nama Destinasi")
         .setAutoWidth(true)
         .setSortable(true);

        grid.addColumn(
                d -> d.path("province_name").asText("-")
        ).setHeader("Provinsi")
         .setAutoWidth(true)
         .setSortable(true);

        grid.addColumn(
                d -> d.path("lokasi").asText()
        ).setHeader("Lokasi")
         .setAutoWidth(true);

        grid.addColumn(
                d -> formatPrice(d.path("harga").asText())
        ).setHeader("Harga")
         .setAutoWidth(true);

        grid.addColumn(
                d -> d.path("rating").asText()
        ).setHeader("Rating")
         .setWidth("100px")
         .setFlexGrow(0);

        grid.addComponentColumn(d -> {

            Button edit = new Button(
                    "Edit",
                    e -> openEditor(d)
            );

            Button delete = new Button(
                    "Hapus",
                    e -> confirmDelete(d)
            );

            delete.addThemeVariants(
                    ButtonVariant.LUMO_ERROR
            );

            HorizontalLayout actions =
                    new HorizontalLayout(edit, delete);

            actions.setPadding(false);
            actions.setSpacing(true);

            return actions;

        }).setHeader("Aksi")
          .setWidth("190px")
          .setFlexGrow(0);
    }

    // ==========================================
    // READ AND FILTER
    // ==========================================

    private void reloadData() {

        if (currentUser == null) {
            return;
        }

        try {

            JsonNode data = api.getAdminDestinations(
                    currentUser.getAccessToken()
            );

            if (!data.path("destinations").isArray()
                    || !data.path("provinces").isArray()) {

                throw new IOException(
                        "Format katalog tidak valid."
                );
            }

            JsonNode selected = provinceFilter.getValue();

            int selectedId = selected == null
                    ? 0
                    : selected.path("province_id").asInt();

            destinations.clear();
            provinces.clear();

            for (JsonNode item :
                    data.path("destinations")) {

                destinations.add(item);
            }

            for (JsonNode item :
                    data.path("provinces")) {

                provinces.add(item);
            }

            provinceFilter.setItems(provinces);
            provinceFilter.clear();

            provinces.stream()
                    .filter(p -> p.path("province_id")
                            .asInt() == selectedId)
                    .findFirst()
                    .ifPresent(provinceFilter::setValue);

            addButton.setEnabled(true);

            applyFilters();

        } catch (Exception e) {

            destinations.clear();
            provinces.clear();

            grid.setItems(destinations);
            addButton.setEnabled(false);

            summary.setText("Data belum dapat dimuat.");

            handleError(e);
        }
    }

    private void applyFilters() {

        String keyword = search.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        JsonNode selected = provinceFilter.getValue();

        int provinceId = selected == null
                ? 0
                : selected.path("province_id").asInt();

        List<JsonNode> filtered = destinations.stream()
                .filter(d -> {

                    String name = d.path("name")
                            .asText()
                            .toLowerCase(Locale.ROOT);

                    String location = d.path("lokasi")
                            .asText()
                            .toLowerCase(Locale.ROOT);

                    boolean matchKeyword =
                            name.contains(keyword)
                            || location.contains(keyword);

                    boolean matchProvince =
                            provinceId == 0
                            || d.path("province_id")
                                    .asInt() == provinceId;

                    return matchKeyword && matchProvince;

                }).toList();

        grid.setItems(filtered);

        summary.setText(
                "Menampilkan " + filtered.size()
                + " dari " + destinations.size()
                + " destinasi"
        );
    }

    // ==========================================
    // CREATE AND UPDATE
    // ==========================================

    private void openEditor(JsonNode item) {

        boolean editing = item != null;

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle(
                editing
                        ? "Edit Destinasi"
                        : "Tambah Destinasi"
        );

        dialog.setWidth("600px");
        dialog.setMaxWidth("95vw");
        dialog.setCloseOnOutsideClick(false);

        TextField name = new TextField("Nama Destinasi");
        name.setMaxLength(150);
        name.setRequiredIndicatorVisible(true);

        ComboBox<JsonNode> province =
                new ComboBox<>("Provinsi");

        province.setItems(provinces);

        province.setItemLabelGenerator(
                p -> p.path("name").asText()
        );

        province.setRequiredIndicatorVisible(true);

        TextField location = new TextField("Lokasi");
        location.setMaxLength(255);
        location.setRequiredIndicatorVisible(true);

        TextArea description = new TextArea("Deskripsi");
        description.setMaxLength(5000);

        TextField price = new TextField("Harga (Rp)");
        price.setPlaceholder("Contoh: 35000");
        price.setRequiredIndicatorVisible(true);

        TextField rating = new TextField("Rating (0-5)");
        rating.setPlaceholder("Contoh: 4.5");
        rating.setRequiredIndicatorVisible(true);

        if (editing) {

            name.setValue(item.path("name").asText(""));
            location.setValue(item.path("lokasi").asText(""));
            description.setValue(
                    item.path("deskripsi").asText("")
            );

            price.setValue(item.path("harga").asText("0"));
            rating.setValue(item.path("rating").asText("0"));

            int provinceId = item.path("province_id").asInt();

            provinces.stream()
                    .filter(p -> p.path("province_id")
                            .asInt() == provinceId)
                    .findFirst()
                    .ifPresent(province::setValue);

        } else {

            price.setValue("0");
            rating.setValue("0");
        }

        name.setWidthFull();
        province.setWidthFull();
        location.setWidthFull();
        description.setWidthFull();
        price.setWidthFull();
        rating.setWidthFull();

        Span error = new Span();

        error.getStyle()
                .set("color", "#B91C1C")
                .set("font-size", "14px");

        VerticalLayout form = new VerticalLayout(
                name,
                province,
                location,
                description,
                price,
                rating,
                error
        );

        form.setPadding(false);
        form.setWidthFull();

        dialog.add(form);

        Button cancel = new Button(
                "Batal",
                e -> dialog.close()
        );

        Button save = new Button("Simpan");

        save.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        save.addClickListener(e -> {

            error.setText("");

            String destinationName = name.getValue().trim();
            String destinationLocation = location.getValue().trim();

            if (destinationName.isEmpty()
                    || destinationLocation.isEmpty()
                    || province.getValue() == null) {

                error.setText(
                        "Nama, provinsi, dan lokasi wajib diisi."
                );

                return;
            }

            String priceText = price.getValue().trim();
            String ratingText = rating.getValue().trim();

            if (!priceText.matches(
                    "[0-9]{1,13}(\\.[0-9]{1,2})?"
            )) {

                error.setText(
                        "Harga tidak valid. Gunakan angka "
                        + "tanpa pemisah ribuan."
                );

                return;
            }

            if (!ratingText.matches(
                    "[0-5](\\.[0-9])?"
            )) {

                error.setText(
                        "Rating harus antara 0 sampai 5 "
                        + "dengan maksimal satu angka desimal."
                );

                return;
            }

            BigDecimal priceValue =
                    new BigDecimal(priceText);

            BigDecimal ratingValue =
                    new BigDecimal(ratingText);

            if (ratingValue.compareTo(
                    BigDecimal.valueOf(5)
            ) > 0) {

                error.setText("Rating maksimal 5.");
                return;
            }

            int provinceId = province.getValue()
                    .path("province_id").asInt();

            save.setEnabled(false);

            try {

                if (editing) {

                    api.updateAdminDestination(
                            item.path("destinasi_id").asInt(),
                            provinceId,
                            destinationName,
                            destinationLocation,
                            description.getValue().trim(),
                            priceValue,
                            ratingValue,
                            currentUser.getAccessToken()
                    );

                } else {

                    api.createAdminDestination(
                            provinceId,
                            destinationName,
                            destinationLocation,
                            description.getValue().trim(),
                            priceValue,
                            ratingValue,
                            currentUser.getAccessToken()
                    );
                }

                dialog.close();

                reloadData();

                Notification.show(
                        editing
                                ? "Destinasi berhasil diperbarui."
                                : "Destinasi berhasil ditambahkan."
                );

            } catch (ApiService.ApiException ex) {

                if (ex.getStatusCode() == 401
                        || ex.getStatusCode() == 403) {

                    dialog.close();
                    handleError(ex);

                } else {

                    error.setText(ex.getMessage());
                }

            } catch (Exception ex) {

                if (ex instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }

                error.setText(
                        "Gagal menghubungi server."
                );

            } finally {

                save.setEnabled(true);
            }
        });

        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    // ==========================================
    // DELETE
    // ==========================================

    private void confirmDelete(JsonNode item) {

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle("Hapus Destinasi?");
        dialog.setCloseOnOutsideClick(false);

        Paragraph message = new Paragraph(
                "Apakah kamu yakin ingin menghapus "
                + item.path("name").asText()
                + "? Data yang dihapus tidak dapat "
                + "dikembalikan melalui aplikasi."
        );

        Span error = new Span();

        error.getStyle().set("color", "#B91C1C");

        dialog.add(message, error);

        Button cancel = new Button(
                "Batal",
                e -> dialog.close()
        );

        Button delete = new Button("Ya, Hapus");

        delete.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY,
                ButtonVariant.LUMO_ERROR
        );

        delete.addClickListener(e -> {

            delete.setEnabled(false);

            try {

                api.deleteAdminDestination(
                        item.path("destinasi_id").asInt(),
                        currentUser.getAccessToken()
                );

                dialog.close();

                reloadData();

                Notification.show(
                        "Destinasi berhasil dihapus."
                );

            } catch (ApiService.ApiException ex) {

                if (ex.getStatusCode() == 401
                        || ex.getStatusCode() == 403) {

                    dialog.close();
                    handleError(ex);

                } else {

                    error.setText(ex.getMessage());
                }

            } catch (Exception ex) {

                if (ex instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }

                error.setText(
                        "Gagal menghubungi server."
                );

            } finally {

                delete.setEnabled(true);
            }
        });

        dialog.getFooter().add(cancel, delete);
        dialog.open();
    }

    // ==========================================
    // HELPERS
    // ==========================================

    private String formatPrice(String value) {

        try {

            NumberFormat format =
                    NumberFormat.getNumberInstance(
                            Locale.forLanguageTag("id-ID")
                    );

            format.setMaximumFractionDigits(2);

            return "Rp" + format.format(
                    new BigDecimal(value)
            );

        } catch (NumberFormatException e) {

            return "-";
        }
    }

    private void handleError(Exception e) {

        if (e instanceof ApiService.ApiException ex) {

            if (ex.getStatusCode() == 401
                    || ex.getStatusCode() == 403) {

                if (currentUser != null) {
                    currentUser.clearAuthentication();
                }

                VaadinSession.getCurrent()
                        .setAttribute(User.class, null);

                UI.getCurrent().navigate("login");

                return;
            }

            Notification.show(ex.getMessage());
            return;
        }

        if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }

        Notification.show(
                "Data tidak dapat dimuat. Silakan coba lagi."
        );
    }
}