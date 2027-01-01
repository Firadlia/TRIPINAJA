package com.tripinaja.view;

import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;
import tools.jackson.databind.JsonNode;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.server.VaadinSession;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Route("admin/transports")
@PageTitle("Manajemen Transportasi | TRIPINAJA")
public class AdminTransportView extends VerticalLayout
        implements BeforeEnterObserver {

    private final ApiService apiService = new ApiService();

    private final Grid<JsonNode> grid =
            new Grid<>(JsonNode.class, false);

    private final TextField search =
            new TextField("Cari Transportasi");

    private final ComboBox<JsonNode> provinceFilter =
            new ComboBox<>("Filter Provinsi");

    private final ComboBox<String> typeFilter =
            new ComboBox<>("Filter Jenis");

    private final Span summary = new Span();

    private final List<JsonNode> transports =
            new ArrayList<>();

    private final List<JsonNode> provinces =
            new ArrayList<>();

    private final List<String> types =
            new ArrayList<>();

    private User user;

    public AdminTransportView() {

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background", "#F0F6F9")
                .set("min-height", "100vh");

        Button back = new Button(
                "Kembali ke Dashboard",
                e -> UI.getCurrent().navigate("admin/dashboard")
        );

        H1 title = new H1("Manajemen Transportasi");

        title.getStyle()
                .set("color", "#087E8B")
                .set("margin", "0");

        Paragraph subtitle = new Paragraph(
                "Tambah, ubah, cari, dan kelola data transportasi TRIPINAJA."
        );

        subtitle.getStyle().set("color", "#64748B");

        configureFilters();
        configureGrid();

        Button refresh = new Button(
                "Refresh",
                e -> loadData()
        );

        Button addButton = new Button(
                "Tambah Transportasi",
                e -> openForm(null)
        );

        addButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        HorizontalLayout toolbar = new HorizontalLayout(
                search,
                provinceFilter,
                typeFilter,
                refresh,
                addButton
        );

        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");

        summary.getStyle()
                .set("color", "#087E8B")
                .set("font-weight", "600");

        add(back, title, subtitle, toolbar, summary, grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {
            event.forwardTo("login");
            return;
        }

        if (!user.isAdmin()) {
            event.forwardTo("traveler/dashboard");
            return;
        }

        loadData();
    }

    private void configureFilters() {

        search.setPlaceholder("Jenis atau provider...");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.EAGER);

        search.addValueChangeListener(
                e -> applyFilters()
        );

        provinceFilter.setItemLabelGenerator(
                p -> p.path("name").asText()
        );

        provinceFilter.setPlaceholder("Semua Provinsi");
        provinceFilter.setClearButtonVisible(true);

        provinceFilter.addValueChangeListener(
                e -> applyFilters()
        );

        typeFilter.setPlaceholder("Semua Jenis");
        typeFilter.setClearButtonVisible(true);

        typeFilter.addValueChangeListener(
                e -> applyFilters()
        );
    }

    private void configureGrid() {

        grid.setWidthFull();
        grid.setHeight("560px");

        grid.addColumn(
                t -> t.path("transport_id").asInt()
        ).setHeader("ID")
         .setSortable(true)
         .setWidth("80px")
         .setFlexGrow(0);

        grid.addColumn(
                t -> t.path("jenis").asText()
        ).setHeader("Jenis Transportasi")
         .setSortable(true)
         .setAutoWidth(true);

        grid.addColumn(
                t -> t.path("provider").asText()
        ).setHeader("Provider")
         .setSortable(true)
         .setFlexGrow(2);

        grid.addColumn(
                t -> t.path("province_name").asText("-")
        ).setHeader("Provinsi")
         .setSortable(true)
         .setAutoWidth(true);

        grid.addColumn(
                t -> formatPrice(t.path("harga").asText("0"))
        ).setHeader("Tarif")
         .setAutoWidth(true);

        grid.addComponentColumn(t -> {

            Button edit = new Button(
                    "Edit",
                    e -> openForm(t)
            );

            Button delete = new Button(
                    "Hapus",
                    e -> confirmDelete(t)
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

    private String formatPrice(String value) {

        try {

            NumberFormat format = NumberFormat.getNumberInstance(
                    Locale.forLanguageTag("id-ID")
            );

            format.setMaximumFractionDigits(2);

            return "Rp" + format.format(
                    new BigDecimal(value)
            );

        } catch (Exception e) {
            return "Rp0";
        }
    }

    private void loadData() {

        if (user == null || !user.hasAccessToken()) {
            return;
        }

        try {

            JsonNode response = apiService.getAdminTransports(
                    user.getAccessToken()
            );

            int selectedProvince =
                    provinceFilter.getValue() == null
                    ? 0
                    : provinceFilter.getValue()
                            .path("province_id").asInt();

            String selectedType = typeFilter.getValue();

            transports.clear();
            provinces.clear();
            types.clear();

            response.path("transports").forEach(
                    transports::add
            );

            response.path("provinces").forEach(
                    provinces::add
            );

            response.path("types").forEach(
                    t -> types.add(t.asText())
            );

            provinceFilter.setItems(provinces);
            typeFilter.setItems(types);

            provinces.stream()
                    .filter(p ->
                            p.path("province_id").asInt()
                            == selectedProvince)
                    .findFirst()
                    .ifPresent(provinceFilter::setValue);

            if (selectedType != null
                    && types.contains(selectedType)) {

                typeFilter.setValue(selectedType);
            }

            applyFilters();

        } catch (Exception e) {

            Notification.show(
                    "Gagal memuat transportasi: "
                    + e.getMessage(),
                    5000,
                    Notification.Position.BOTTOM_START
            );
        }
    }

    private void applyFilters() {

        String keyword = search.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        JsonNode province = provinceFilter.getValue();

        String selectedType = typeFilter.getValue();

        List<JsonNode> filtered = transports.stream()
                .filter(t -> {

                    String searchable =
                            t.path("jenis").asText()
                            + " "
                            + t.path("provider").asText();

                    boolean matchKeyword = searchable
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword);

                    boolean matchProvince =
                            province == null
                            || t.path("province_id").asInt()
                            == province.path("province_id").asInt();

                    boolean matchType =
                            selectedType == null
                            || selectedType.equals(
                                    t.path("jenis").asText()
                            );

                    return matchKeyword
                            && matchProvince
                            && matchType;

                }).toList();

        grid.setItems(filtered);

        summary.setText(
                "Menampilkan "
                + filtered.size()
                + " dari "
                + transports.size()
                + " transportasi"
        );
    }

    private void openForm(JsonNode item) {

        boolean editing = item != null;

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle(
                editing
                ? "Edit Transportasi"
                : "Tambah Transportasi"
        );

        dialog.setWidth("700px");
        dialog.setMaxWidth("95vw");
        dialog.setCloseOnOutsideClick(false);

        ComboBox<JsonNode> province =
                new ComboBox<>("Provinsi");

        province.setItems(provinces);

        province.setItemLabelGenerator(
                p -> p.path("name").asText()
        );

        TextField type =
                new TextField("Jenis Transportasi");

        type.setMaxLength(100);
        type.setPlaceholder("Contoh: Bus");

        TextField provider =
                new TextField("Provider");

        provider.setMaxLength(150);

        TextField price =
                new TextField("Tarif (Rp)");

        price.setPlaceholder("Contoh: 150000");

        province.setRequiredIndicatorVisible(true);
        type.setRequiredIndicatorVisible(true);
        provider.setRequiredIndicatorVisible(true);
        price.setRequiredIndicatorVisible(true);

        province.setWidthFull();
        type.setWidthFull();
        provider.setWidthFull();
        price.setWidthFull();

        if (editing) {

            int provinceId =
                    item.path("province_id").asInt();

            provinces.stream()
                    .filter(p ->
                            p.path("province_id").asInt()
                            == provinceId)
                    .findFirst()
                    .ifPresent(province::setValue);

            type.setValue(
                    item.path("jenis").asText("")
            );

            provider.setValue(
                    item.path("provider").asText("")
            );

            price.setValue(
                    item.path("harga").asText("0")
            );
        }

        VerticalLayout form = new VerticalLayout(
                province,
                type,
                provider,
                price
        );

        form.setPadding(false);
        form.setWidthFull();

        Button cancel = new Button(
                "Batal",
                e -> dialog.close()
        );

        Button save = new Button("Simpan");

        save.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        save.addClickListener(e -> {

            if (province.getValue() == null
                    || type.getValue().isBlank()
                    || provider.getValue().isBlank()) {

                Notification.show(
                        "Provinsi, jenis, dan provider wajib diisi."
                );

                return;
            }

            String rawPrice = price.getValue().trim();

            if (!rawPrice.matches(
                    "\\d{1,13}(\\.\\d{1,2})?"
            )) {

                Notification.show(
                        "Tarif harus berupa angka tidak negatif, maksimal dua angka desimal."
                );

                return;
            }

            BigDecimal amount = new BigDecimal(rawPrice);

            int provinceId = province.getValue()
                    .path("province_id").asInt();

            save.setEnabled(false);

            try {

                if (editing) {

                    apiService.updateAdminTransport(
                            item.path("transport_id").asInt(),
                            provinceId,
                            type.getValue().trim(),
                            provider.getValue().trim(),
                            amount,
                            user.getAccessToken()
                    );

                } else {

                    apiService.createAdminTransport(
                            provinceId,
                            type.getValue().trim(),
                            provider.getValue().trim(),
                            amount,
                            user.getAccessToken()
                    );
                }

                dialog.close();

                loadData();

                Notification.show(
                        editing
                        ? "Transportasi berhasil diperbarui."
                        : "Transportasi berhasil ditambahkan.",
                        3000,
                        Notification.Position.BOTTOM_START
                );

            } catch (Exception ex) {

                Notification.show(
                        ex.getMessage(),
                        5000,
                        Notification.Position.BOTTOM_START
                );

            } finally {
                save.setEnabled(true);
            }
        });

        dialog.add(form);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private void confirmDelete(JsonNode item) {

        Dialog dialog = new Dialog();

        dialog.setHeaderTitle("Hapus Transportasi?");
        dialog.setCloseOnOutsideClick(false);

        Paragraph message = new Paragraph(
                "Apakah kamu yakin ingin menghapus "
                + item.path("provider").asText()
                + "? Data yang dihapus tidak dapat dikembalikan melalui aplikasi."
        );

        Button cancel = new Button(
                "Batal",
                e -> dialog.close()
        );

        Button confirm = new Button("Ya, Hapus");

        confirm.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY,
                ButtonVariant.LUMO_ERROR
        );

        confirm.addClickListener(e -> {

            confirm.setEnabled(false);

            try {

                apiService.deleteAdminTransport(
                        item.path("transport_id").asInt(),
                        user.getAccessToken()
                );

                dialog.close();

                loadData();

                Notification.show(
                        "Transportasi berhasil dihapus.",
                        3000,
                        Notification.Position.BOTTOM_START
                );

            } catch (Exception ex) {

                Notification.show(
                        ex.getMessage(),
                        5000,
                        Notification.Position.BOTTOM_START
                );

            } finally {
                confirm.setEnabled(true);
            }
        });

        dialog.add(message);
        dialog.getFooter().add(cancel, confirm);
        dialog.open();
    }
}