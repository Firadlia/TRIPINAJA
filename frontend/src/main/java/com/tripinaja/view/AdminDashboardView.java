package com.tripinaja.view;

import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;

import tools.jackson.databind.JsonNode;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.VaadinSession;

import java.io.IOException;

@Route("admin/dashboard")
@PageTitle("Admin Dashboard | TRIPINAJA")
public class AdminDashboardView extends VerticalLayout
        implements BeforeEnterObserver {

    private static final String PRIMARY = "#087E8B";
    private static final String BACKGROUND = "#F0F7F9";
    private static final String SECONDARY = "#64748B";

    private final ApiService apiService = new ApiService();

    private User currentUser;

    public AdminDashboardView() {

        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", BACKGROUND);
    }

    // ==========================================
    // ADMIN AUTHORIZATION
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

        try {

            JsonNode data = apiService.getAdminDashboard(
                    user.getAccessToken()
            );

            if (data.path("admin").path("id").asInt()
                    != user.getId()) {

                event.rerouteTo("login");
                return;
            }

            buildDashboard(data);

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                user.clearAuthentication();

                VaadinSession.getCurrent()
                        .setAttribute(User.class, null);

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
    // DASHBOARD LAYOUT
    // ==========================================

    private void buildDashboard(JsonNode data) {

        removeAll();

        JsonNode admin = data.path("admin");
        JsonNode stats = data.path("statistics");

        add(createHeader());

        VerticalLayout content = new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1250px");

        content.getStyle()
                .set("margin", "0 auto")
                .set("padding", "24px")
                .set("box-sizing", "border-box");

        H1 title = new H1("Admin Dashboard");

        title.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0");

        H2 greeting = new H2(
                "Selamat datang, "
                + admin.path("name").asText()
                + "!"
        );

        greeting.getStyle().set("margin-bottom", "0");

        Paragraph description = new Paragraph(
                "Kelola data dan pantau aktivitas "
                + "aplikasi TRIPINAJA."
        );

        description.getStyle().set("color", SECONDARY);

        Span role = new Span(
                "Administrator | Level "
                + admin.path("admin_level").asInt()
        );

        role.getStyle()
                .set("background", "#DDF4F1")
                .set("color", PRIMARY)
                .set("padding", "8px 16px")
                .set("border-radius", "20px")
                .set("font-weight", "600");

        Button refresh = new Button(
                "Refresh Statistik",
                VaadinIcon.REFRESH.create(),
                e -> refreshDashboard()
        );

        HorizontalLayout heading = new HorizontalLayout(
                role,
                refresh
        );

        heading.setWidthFull();
        heading.setAlignItems(Alignment.CENTER);
        heading.expand(role);

        VerticalLayout hero = new VerticalLayout();

        hero.setWidthFull();
        hero.setPadding(false);
        hero.setSpacing(false);

        hero.getStyle()
                .set("background",
                     "linear-gradient(120deg, #DFF2F0, #EAF1FC)")
                .set("padding", "clamp(20px, 4vw, 42px)")
                .set("border-radius", "24px")
                .set("box-sizing", "border-box")
                .set("gap", "12px")
                .set("border", "1px solid #DCE9ED");

        Span eyebrow = new Span("ADMIN DASHBOARD");

        eyebrow.getStyle()
                .set("color", PRIMARY)
                .set("font-size", "14px")
                .set("font-weight", "700")
                .set("letter-spacing", "2px");

        greeting.getStyle()
                .set("color", "#164E63")
                .set("font-size", "clamp(26px, 4vw, 40px)")
                .set("margin", "0")
                .set("overflow-wrap", "anywhere");

        description.getStyle()
                .set("margin", "0 0 8px 0");

        refresh.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        refresh.getStyle()
                .set("background", "#2563EB")
                .set("color", "white")
                .set("border-radius", "10px");

        heading.getStyle()
                .set("flex-wrap", "wrap");

        hero.add(eyebrow, greeting, description, heading);

        content.setPadding(false);
        content.getStyle()
                .set("gap", "16px")
                .set("padding", "clamp(16px, 3vw, 40px)")
                .set("max-width", "1440px");

        content.add(
                hero,
                sectionTitle("Manajemen Data"),
                createManagementGrid(),
                sectionTitle("Ringkasan Statistik"),
                createStatisticsGrid(stats),
                sectionTitle("Status Ketersediaan Akomodasi"),
                createAvailabilityGrid(stats)
        );

        add(content, createFooter());
    }

    // ==========================================
    // HEADER
    // ==========================================

    private HorizontalLayout createHeader() {

        H2 brand = new H2("TRIPINAJA");

        brand.getStyle()
                .set("color", "white")
                .set("margin", "0");

        Span panel = new Span("Admin Panel");

        panel.getStyle()
                .set("color", "white")
                .set("font-weight", "600");

        Button logoutButton = new Button(
                "Keluar",
                VaadinIcon.SIGN_OUT.create(),
                e -> logout()
        );

        logoutButton.getStyle()
                .set("background", "white")
                .set("color", PRIMARY)
                .set("border-radius", "10px")
                .set("font-weight", "600")
                .set("cursor", "pointer")
                .set("flex-shrink", "0");

        HorizontalLayout header = new HorizontalLayout(
                brand,
                panel,
                logoutButton
        );

        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.expand(brand);

        header.getStyle()
                .set("background", PRIMARY)
                .set("padding", "18px 24px")
                .set("box-sizing", "border-box");

        return header;
    }

    // ==========================================
    // STATISTICS
    // ==========================================

    private Div createStatisticsGrid(JsonNode stats) {

        Div grid = createGrid();

        grid.add(
                statisticCard(
                        VaadinIcon.USERS,
                        "Total Pengguna",
                        stats.path("total_users").asInt()
                ),
                statisticCard(
                        VaadinIcon.USER,
                        "Total Traveler",
                        stats.path("total_travelers").asInt()
                ),
                statisticCard(
                        VaadinIcon.USER,
                        "Total Admin",
                        stats.path("total_admins").asInt()
                ),
                statisticCard(
                        VaadinIcon.MAP_MARKER,
                        "Total Provinsi",
                        stats.path("total_provinces").asInt()
                ),
                statisticCard(
                        VaadinIcon.MAP_MARKER,
                        "Total Destinasi",
                        stats.path("total_destinations").asInt()
                ),
                statisticCard(
                        VaadinIcon.HOME,
                        "Total Akomodasi",
                        stats.path("total_accommodations").asInt()
                ),
                statisticCard(
                        VaadinIcon.CAR,
                        "Total Transportasi",
                        stats.path("total_transports").asInt()
                ),
                statisticCard(
                        VaadinIcon.CALENDAR,
                        "Total Itinerary",
                        stats.path("total_itineraries").asInt()
                )
        );

        return grid;
    }

    private Div createAvailabilityGrid(JsonNode stats) {

        Div grid = createGrid();

        grid.add(
                statisticCard(
                        VaadinIcon.CHECK,
                        "Akomodasi Tersedia",
                        stats.path(
                                "available_accommodations"
                        ).asInt()
                ),
                statisticCard(
                        VaadinIcon.CLOSE,
                        "Akomodasi Tidak Tersedia",
                        stats.path(
                                "unavailable_accommodations"
                        ).asInt()
                )
        );

        return grid;
    }

    private VerticalLayout statisticCard(
            VaadinIcon iconType,
            String label,
            int value) {

        VerticalLayout card = createCard();

        Icon icon = iconType.create();

        icon.setSize("30px");
        icon.setColor(PRIMARY);

        Span caption = new Span(label);

        caption.getStyle().set("color", SECONDARY);

        H2 number = new H2(String.valueOf(value));

        number.getStyle()
                .set("color", PRIMARY)
                .set("font-size", "32px")
                .set("margin", "0");

        card.add(icon, caption, number);

        return card;
    }

    // ==========================================
    // MANAGEMENT MENU
    // ==========================================

    private Div createManagementGrid() {

        Div grid = createGrid();

        grid.add(
                managementCard(
                        VaadinIcon.MAP_MARKER,
                        "Kelola Destinasi",
                        "Tambah, ubah, dan kelola destinasi wisata.",
                        "admin/destinations"
                ),
                managementCard(
                        VaadinIcon.HOME,
                        "Kelola Akomodasi",
                        "Kelola penginapan, harga, dan ketersediaan.",
                        "admin/accommodations"
                ),
                managementCard(
                        VaadinIcon.CAR,
                        "Kelola Transportasi",
                        "Kelola jenis transportasi dan tarif.",
                        "admin/transports"
                ),
                managementCard(
                        VaadinIcon.USERS,
                        "Kelola Pengguna",
                        "Lihat dan pantau akun pengguna.",
                        "admin/users"
                )
        );

        return grid;
    }

    private VerticalLayout managementCard(
            VaadinIcon iconType,
            String title,
            String description,
            String route) {

        VerticalLayout card = createCard();

        Icon icon = iconType.create();

        icon.setSize("30px");
        icon.setColor(PRIMARY);

        H3 heading = new H3(title);

        heading.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0");

        Paragraph text = new Paragraph(description);

        text.getStyle()
                .set("color", SECONDARY)
                .set("font-size", "14px");

        Button manage = new Button(
                "Segera Tersedia"
        );

        manage.setWidthFull();

        manage.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        boolean available = "admin/destinations".equals(route)
                || "admin/accommodations".equals(route)
                || "admin/transports".equals(route)
                || "admin/users".equals(route);

        manage.setEnabled(available);

        if (available) {
            manage.setText("Kelola Sekarang");

            manage.addClickListener(
                    e -> UI.getCurrent().navigate(route)
            );
        }

        // Management routes will be enabled
        // after their implementation is complete.

        card.getStyle()
                .set("height", "100%")
                .set("box-sizing", "border-box");

        manage.getStyle()
                .set("margin-top", "auto")
                .set("flex-shrink", "0")
                .set("background", "#2563EB")
                .set("color", "white")
                .set("border-radius", "10px")
                .set("font-weight", "600");

        card.add(icon, heading, text, manage);

        return card;
    }

    // ==========================================
    // REUSABLE COMPONENTS
    // ==========================================

    private Div createGrid() {

        Div grid = new Div();

        grid.setWidthFull();

        grid.getStyle()
                .set("display", "grid")
                .set(
                        "grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 240px), 1fr))"
                )
                .set("gap", "18px");

        return grid;
    }

    private VerticalLayout createCard() {

        VerticalLayout card = new VerticalLayout();

        card.setWidthFull();

        card.getStyle()
                .set("background", "white")
                .set("padding", "24px")
                .set("border-radius", "20px")
                .set("border", "1px solid #E3ECEF")
                .set("box-sizing", "border-box")
                .set(
                        "box-shadow",
                        "0 8px 24px rgba(15,76,92,0.06)"
                );

        return card;
    }

    private H2 sectionTitle(String text) {

        H2 title = new H2(text);

        title.getStyle()
                .set("color", "#164E63")
                .set("font-size", "24px")
                .set("margin", "20px 0 0 0");

        return title;
    }

    // ==========================================
    // REFRESH AND ERROR HANDLING
    // ==========================================

    private Div createFooter() {

        Div footer = new Div();

        footer.setWidthFull();

        footer.setText(
                "© 2026 TRIPINAJA | Smart Travel Itinerary Planner"
        );

        footer.getStyle()
                .set("background", "#164E63")
                .set("color", "white")
                .set("text-align", "center")
                .set("padding", "28px 16px")
                .set("box-sizing", "border-box")
                .set("font-size", "14px")
                .set("margin-top", "24px");

        return footer;
    }

    private void refreshDashboard() {

        try {

            JsonNode data = apiService.getAdminDashboard(
                    currentUser.getAccessToken()
            );

            if (data.path("admin").path("id").asInt()
                    != currentUser.getId()) {

                currentUser.clearAuthentication();

                VaadinSession.getCurrent()
                        .setAttribute(User.class, null);

                UI.getCurrent().navigate("login");
                return;
            }

            buildDashboard(data);

            Notification.show(
                    "Statistik berhasil diperbarui."
            );

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                currentUser.clearAuthentication();

                VaadinSession.getCurrent()
                        .setAttribute(User.class, null);

                UI.getCurrent().navigate("login");

            } else {

                Notification.show(e.getMessage());
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            Notification.show(
                    "Proses refresh terhenti."
            );

        } catch (IOException e) {

            Notification.show(
                    "Tidak dapat memperbarui statistik."
            );
        }
    }

    private void showUnavailable() {

        removeAll();

        add(
                createHeader(),
                new H2("Dashboard Belum Tersedia"),
                new Paragraph(
                        "Statistik Admin belum dapat dimuat."
                ),
                new Button(
                        "Coba Lagi",
                        e -> refreshDashboard()
                )
        );
    }

    // ==========================================
    // ADMIN LOGOUT
    // ==========================================

    private void logout() {

        UI ui = UI.getCurrent();
        VaadinSession session = VaadinSession.getCurrent();
        User user = session.getAttribute(User.class);

        boolean revocationConfirmed = false;

        try {

            if (user != null && user.hasAccessToken()) {

                apiService.logout(user.getAccessToken());
                revocationConfirmed = true;
            }

        } catch (ApiService.ApiException e) {

            // Backend token revocation is not confirmed.

        } catch (IOException e) {

            // Backend connection failed.

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } finally {

            if (user != null) {
                user.clearAuthentication();
            }

            currentUser = null;
            session.setAttribute(User.class, null);

            removeAll();

            if (revocationConfirmed) {

                session.getSession().invalidate();
                session.close();

                ui.getPage().setLocation("/login");

            } else {

                add(
                    new Paragraph(
                        "Kamu sudah keluar dari session lokal. "
                        + "Pencabutan token backend belum dapat dikonfirmasi."
                    ),
                    new Button("Kembali ke Login", e -> {

                        session.getSession().invalidate();
                        session.close();

                        ui.getPage().setLocation("/login");
                    })
                );
            }
        }
    }
}