package com.tripinaja.view;

import tools.jackson.databind.JsonNode;
import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Route("admin/users")
@PageTitle("Manajemen Pengguna | TRIPINAJA")
public class AdminUserView extends VerticalLayout
        implements BeforeEnterObserver {

    private final ApiService apiService = new ApiService();

    private final List<JsonNode> users = new ArrayList<>();

    private final Grid<JsonNode> grid =
            new Grid<>(JsonNode.class, false);

    private final TextField search =
            new TextField("Cari Pengguna");

    private final ComboBox<String> roleFilter =
            new ComboBox<>("Filter Role");

    private final Span resultCount = new Span();

    private final H2 totalUsers = new H2("0");
    private final H2 totalTravelers = new H2("0");
    private final H2 totalAdmins = new H2("0");

    private User currentUser;

    public AdminUserView() {
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background", "#eff5f8")
                .set("min-height", "100vh")
                .set("box-sizing", "border-box");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        currentUser = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (currentUser == null
                || !currentUser.hasAccessToken()) {

            event.rerouteTo("login");
            return;
        }

        if (!currentUser.isAdmin()) {

            event.rerouteTo("traveler/dashboard");
            return;
        }

        buildPage();
        loadUsers(false);
    }

    private void buildPage() {

        removeAll();

        Button back = new Button(
                "Kembali ke Dashboard",
                e -> UI.getCurrent()
                        .navigate("admin/dashboard")
        );

        H1 title = new H1("Manajemen Pengguna");

        title.getStyle()
                .set("color", "#087e89")
                .set("margin", "0")
                .set("font-size", "2rem");

        Paragraph description = new Paragraph(
                "Lihat dan pantau data akun pengguna TRIPINAJA."
        );

        description.getStyle()
                .set("color", "#64748b")
                .set("margin", "0 0 12px 0");

        Div statistics = new Div();

        statistics.setWidthFull();

        statistics.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, minmax(180px, 1fr))")
                .set("gap", "16px");

        statistics.add(
                createStatCard("Total Pengguna", totalUsers),
                createStatCard("Total Traveler", totalTravelers),
                createStatCard("Total Admin", totalAdmins)
        );

        search.setPlaceholder("Nama atau email...");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.EAGER);
        search.setWidth("300px");

        roleFilter.setItems(
                "Semua Role",
                "Traveler",
                "Admin",
                "Role Tidak Valid"
        );

        roleFilter.setValue("Semua Role");
        roleFilter.setWidth("220px");

        Button refresh = new Button(
                "Refresh",
                e -> loadUsers(true)
        );

        HorizontalLayout toolbar = new HorizontalLayout(
                search,
                roleFilter,
                refresh
        );

        toolbar.setWidthFull();

        toolbar.setAlignItems(Alignment.END);

        toolbar.getStyle().set("flex-wrap", "wrap");

        search.addValueChangeListener(
                e -> applyFilters()
        );

        roleFilter.addValueChangeListener(
                e -> applyFilters()
        );

        resultCount.getStyle()
                .set("color", "#087e89")
                .set("font-weight", "600");

        configureGrid();

        add(
                back,
                title,
                description,
                statistics,
                toolbar,
                resultCount,
                grid
        );

        setFlexGrow(1, grid);
    }

    private Div createStatCard(String label, H2 value) {

        Div card = new Div();

        card.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set("box-shadow",
                        "0 5px 18px rgba(0,0,0,0.05)");

        Span caption = new Span(label);

        caption.getStyle()
                .set("color", "#64748b")
                .set("font-size", "15px");

        value.getStyle()
                .set("color", "#087e89")
                .set("font-size", "32px")
                .set("margin", "8px 0 0 0");

        card.add(caption, value);

        return card;
    }

    private void configureGrid() {

        grid.removeAllColumns();

        grid.setWidthFull();
        grid.setHeight("440px");

        grid.addColumn(
                user -> user.path("id").asInt()
        )
                .setHeader("ID")
                .setSortable(true)
                .setWidth("75px")
                .setFlexGrow(0);

        grid.addColumn(
                user -> user.path("name").asText("-")
        )
                .setHeader("Nama Pengguna")
                .setSortable(true)
                .setAutoWidth(true);

        grid.addColumn(
                user -> user.path("email").asText("-")
        )
                .setHeader("Email")
                .setSortable(true)
                .setAutoWidth(true);

        grid.addComponentColumn(
                user -> createRoleBadge(
                        user.path("role").asText()
                )
        )
                .setHeader("Role")
                .setAutoWidth(true);

        grid.addColumn(user -> {

            String role = user.path("role").asText();

            if ("admin".equals(role)) {

                return "Level "
                        + user.path("admin_level").asInt();
            }

            if ("traveler".equals(role)) {

                return user.path("account_type")
                        .asText("-");
            }

            return "-";

        })
                .setHeader("Tipe Akun / Level")
                .setAutoWidth(true);

        grid.addColumn(
                user -> user.path("total_itineraries").asInt()
        )
                .setHeader("Jumlah Itinerary")
                .setSortable(true)
                .setAutoWidth(true);
    }

    private Span createRoleBadge(String role) {

        Span badge = new Span();

        badge.getStyle()
                .set("padding", "5px 12px")
                .set("border-radius", "20px")
                .set("font-weight", "600")
                .set("font-size", "13px");

        switch (role) {

            case "admin":

                badge.setText("Admin");

                badge.getStyle()
                        .set("background", "#e0e7ff")
                        .set("color", "#3730a3");

                break;

            case "traveler":

                badge.setText("Traveler");

                badge.getStyle()
                        .set("background", "#dcfce7")
                        .set("color", "#166534");

                break;

            default:

                badge.setText("Role Tidak Valid");

                badge.getStyle()
                        .set("background", "#fee2e2")
                        .set("color", "#991b1b");
        }

        return badge;
    }

    private void loadUsers(boolean showNotification) {

        try {

            JsonNode response = apiService.getAdminUsers(
                    currentUser.getAccessToken()
            );

            JsonNode data = response.has("users")
                    ? response
                    : response.path("data");

            JsonNode userArray = data.path("users");
            JsonNode statistics = data.path("statistics");

            if (!userArray.isArray()
                    || !statistics.isObject()) {

                throw new IllegalStateException(
                        "Format data pengguna tidak valid."
                );
            }

            users.clear();

            for (JsonNode user : userArray) {
                users.add(user);
            }

            totalUsers.setText(
                    statistics.path("total_users").asText("0")
            );

            totalTravelers.setText(
                    statistics.path("total_travelers").asText("0")
            );

            totalAdmins.setText(
                    statistics.path("total_admins").asText("0")
            );

            applyFilters();

            if (showNotification) {

                Notification.show(
                        "Data pengguna berhasil diperbarui."
                );
            }

        } catch (Exception e) {

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            users.clear();
            grid.setItems(users);

            totalUsers.setText("-");
            totalTravelers.setText("-");
            totalAdmins.setText("-");

            resultCount.setText(
                    "Data pengguna gagal dimuat."
            );

            Notification.show(
                    "Gagal mengambil data pengguna. "
                    + "Periksa sesi login dan koneksi backend.",
                    5000,
                    Notification.Position.MIDDLE
            );
        }
    }

    private void applyFilters() {

        String keyword = search.getValue()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedRole = roleFilter.getValue();

        List<JsonNode> filtered = new ArrayList<>();

        for (JsonNode user : users) {

            String name = user.path("name")
                    .asText("")
                    .toLowerCase(Locale.ROOT);

            String email = user.path("email")
                    .asText("")
                    .toLowerCase(Locale.ROOT);

            String role = user.path("role").asText();

            boolean matchesKeyword =
                    keyword.isEmpty()
                    || name.contains(keyword)
                    || email.contains(keyword);

            boolean matchesRole =
                    selectedRole == null
                    || "Semua Role".equals(selectedRole)
                    || ("Traveler".equals(selectedRole)
                        && "traveler".equals(role))
                    || ("Admin".equals(selectedRole)
                        && "admin".equals(role))
                    || ("Role Tidak Valid".equals(selectedRole)
                        && !"admin".equals(role)
                        && !"traveler".equals(role));

            if (matchesKeyword && matchesRole) {
                filtered.add(user);
            }
        }

        grid.setItems(filtered);

        resultCount.setText(
                "Menampilkan "
                + filtered.size()
                + " dari "
                + users.size()
                + " pengguna"
        );
    }
}