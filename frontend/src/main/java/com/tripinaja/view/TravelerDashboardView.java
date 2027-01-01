package com.tripinaja.view;

import com.vaadin.flow.router.QueryParameters;
import java.util.Map;
import java.util.List;

import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;
import java.io.IOException;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@Route("traveler/dashboard")
@PageTitle("Dashboard Traveler | TRIPINAJA")
public class TravelerDashboardView extends VerticalLayout
        implements BeforeEnterObserver {

    private static final String PRIMARY = "#087E8B";
    private static final String BACKGROUND = "#F0F7F9";
    private static final String TEXT_SECONDARY = "#64748B";

    private final ApiService apiService = new ApiService();

    public TravelerDashboardView() {

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", BACKGROUND);
    }

    // Memeriksa session sebelum halaman ditampilkan
    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        removeAll();
        VaadinSession session = VaadinSession.getCurrent();
        User user = session.getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {
            clearLocalAuthentication(session);
            event.rerouteTo("login");
            return;
        }

        try {
            User verifiedUser = apiService.getCurrentUser(user.getAccessToken());
            if (verifiedUser.getId() != user.getId()) {
                clearLocalAuthentication(session);
                event.rerouteTo("login");
                return;
            }
            if (!verifiedUser.isTraveler()) {
                event.rerouteTo("");
                return;
            }
            verifiedUser.setAccessToken(user.getAccessToken());
            verifiedUser.setTokenType(user.getTokenType());
            verifiedUser.setExpiresIn(user.getExpiresIn());
            session.setAttribute(User.class, verifiedUser);
            user.clearAuthentication();
            buildDashboard(verifiedUser);
        } catch (ApiService.ApiException e) {
            if (e.getStatusCode() == 401 || e.getStatusCode() == 403) {
                clearLocalAuthentication(session);
                event.rerouteTo("login");
            } else {
                showValidationUnavailable();
            }
        } catch (IOException e) {
            showValidationUnavailable();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showValidationUnavailable();
        }
    }

    private void showValidationUnavailable() {
        removeAll();
        add(new Paragraph("Autentikasi belum dapat diverifikasi. Silakan coba kembali."),
                new Button("Coba Lagi", e -> UI.getCurrent().getPage().reload()),
                new Button("Keluar", e -> logout()));
    }

    private void clearLocalAuthentication(VaadinSession session) {
        User user = session.getAttribute(User.class);
        if (user != null) {
            user.clearAuthentication();
        }
        session.setAttribute(User.class, null);
    }

    private void buildDashboard(User user) {

        add(createHeader(user));

        VerticalLayout content = new VerticalLayout();
        content.setWidthFull();
        content.setMaxWidth("1280px");
        content.setPadding(false);
        content.setSpacing(true);

        content.getStyle()
                .set("margin", "0 auto")
                .set("padding", "clamp(16px, 3vw, 40px)")
                .set("box-sizing", "border-box")
                .set("gap", "24px");

        VerticalLayout hero = new VerticalLayout();
        hero.setWidthFull();
        hero.getStyle()
                .set("background", "linear-gradient(135deg, #E0F2F1, #EDF4FF)")
                .set("border-radius", "22px")
                .set("padding", "clamp(20px, 4vw, 40px)")
                .set("box-sizing", "border-box")
                .set("border", "1px solid #D7E9EC");

        Span eyebrow = new Span("TRAVELER DASHBOARD");
        eyebrow.getStyle()
                .set("color", PRIMARY)
                .set("font-weight", "700")
                .set("letter-spacing", "2px")
                .set("font-size", "13px");

        H1 welcome = new H1(
                "Selamat datang, " + user.getName() + "!"
        );

        welcome.getStyle()
                .set("color", "#124E59")
                .set("font-size", "clamp(26px, 3vw, 40px)")
                .set("margin", "0")
                .set("overflow-wrap", "anywhere");

        Paragraph subtitle = new Paragraph(
                "Jelajahi Indonesia dan rencanakan perjalanan impianmu bersama TRIPINAJA."
        );

        subtitle.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("margin", "8px 0 16px");

        Button createTrip = new Button(
                "Buat Rencana Perjalanan",
                VaadinIcon.PLUS.create()
        );

        createTrip.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        createTrip.getStyle()
                .set("background", "#2563EB")
                .set("color", "white")
                .set("border-radius", "10px")
                .set("max-width", "100%");

        createTrip.addClickListener(event ->
                UI.getCurrent().navigate(
                        "traveler/itineraries",
                        new QueryParameters(
                                Map.of("create", List.of("true"))
                        )
                )
        );

        hero.add(eyebrow, welcome, subtitle, createTrip);

        content.add(hero, createFeatureGrid(), createProfileCard(user));

        add(content);

        Div footer = new Div();
        footer.setWidthFull();

        Span footerText = new Span(
                "\u00A9 2026 TRIPINAJA | Smart Travel Itinerary Planner"
        );

        footer.add(footerText);

        footer.getStyle()
                .set("background", "#124E59")
                .set("color", "white")
                .set("text-align", "center")
                .set("padding", "24px 16px")
                .set("box-sizing", "border-box");

        add(footer);
    }

    // Header dashboard
    private HorizontalLayout createHeader(User user) {

        H2 brand = new H2("TRIPINAJA");

        brand.getStyle()
                .set("color", "white")
                .set("margin", "0");

        Span username = new Span(user.getName());

        username.getStyle().set("color", "white");

        Button logoutButton = new Button(
                "Keluar",
                VaadinIcon.SIGN_OUT.create()
        );

        logoutButton.getStyle()
                .set("background", "white")
                .set("color", PRIMARY);

        logoutButton.addClickListener(
                event -> logout()
        );

        HorizontalLayout header = new HorizontalLayout(
                brand,
                username,
                logoutButton
        );

        header.setWidthFull();
        header.setPadding(true);
        header.setAlignItems(Alignment.CENTER);
        header.expand(brand);

        header.getStyle()
                .set("background", PRIMARY)
                .set("padding", "16px 24px")
                .set("box-sizing", "border-box")
                .set("flex-wrap", "wrap");

        return header;
    }

    // Informasi akun pengguna
    private VerticalLayout createProfileCard(User user) {

        VerticalLayout card = new VerticalLayout();
        card.setWidthFull();

        String accountType = user.getAccountType();

        if (accountType == null) {
            accountType = "Tidak tersedia";
        }

        H3 title = new H3("Informasi Akun");
        title.getStyle()
                .set("color", PRIMARY)
                .set("margin", "0");

        Div details = new Div();
        details.setWidthFull();

        details.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 220px), 1fr))")
                .set("gap", "16px")
                .set("overflow-wrap", "anywhere");

        details.add(
                new Span("Nama: " + user.getName()),
                new Span("Email: " + user.getEmail()),
                new Span("Role: Traveler"),
                new Span("Tipe akun: " + accountType)
        );

        Button profileButton = new Button(
                "Kelola Profil", VaadinIcon.USER.create()
        );

        profileButton.getStyle().set("color", PRIMARY);

        profileButton.addClickListener(event ->
                UI.getCurrent().navigate("traveler/profile")
        );

        card.add(title, details, profileButton);

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "18px")
                .set("border", "1px solid #DFE9ED")
                .set("box-shadow", "0 6px 20px rgba(15,78,89,0.05)")
                .set("padding", "24px")
                .set("box-sizing", "border-box");

        return card;
    }

    // Susunan menu fitur dashboard
    private Div createFeatureGrid() {

        Div wrapper = new Div();
        wrapper.setWidthFull();

        H2 plannerTitle = new H2("Rencanakan Perjalananmu");
        plannerTitle.getStyle()
                .set("color", "#124E59")
                .set("margin", "0 0 16px");

        Div planner = createResponsiveGrid();

        planner.add(
                createFeatureCard(
                        VaadinIcon.CALENDAR,
                        "Itinerary Saya",
                        "Susun dan kelola agenda perjalanan harianmu.",
                        () -> UI.getCurrent().navigate("traveler/itineraries")
                ),
                createFeatureCard(
                        VaadinIcon.WALLET,
                        "Budget Perjalanan",
                        "Pantau estimasi biaya dan sisa anggaran perjalanan.",
                        () -> UI.getCurrent().navigate("traveler/budget")
                ),
                createFeatureCard(
                        VaadinIcon.STAR,
                        "Rekomendasi Pintar",
                        "Dapatkan itinerary sesuai preferensi dan budget.",
                        () -> UI.getCurrent().navigate("traveler/recommendation")
                )
        );

        H2 catalogTitle = new H2("Jelajahi Indonesia");
        catalogTitle.getStyle()
                .set("color", "#124E59")
                .set("margin", "32px 0 16px");

        Div catalog = createResponsiveGrid();

        catalog.add(
                createFeatureCard(
                        VaadinIcon.MAP_MARKER,
                        "Destinasi Wisata",
                        "Jelajahi destinasi wisata dari berbagai provinsi.",
                        () -> UI.getCurrent().navigate("destinations")
                ),
                createFeatureCard(
                        VaadinIcon.BED,
                        "Akomodasi",
                        "Temukan penginapan sesuai kebutuhan perjalanan.",
                        () -> UI.getCurrent().navigate("accommodations")
                ),
                createFeatureCard(
                        VaadinIcon.BUS,
                        "Transportasi",
                        "Temukan pilihan transportasi dan estimasi tarif.",
                        () -> UI.getCurrent().navigate("transports")
                )
        );

        wrapper.add(plannerTitle, planner, catalogTitle, catalog);

        return wrapper;
    }

    private Div createResponsiveGrid() {

        Div grid = new Div();
        grid.setWidthFull();

        grid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 280px), 1fr))")
                .set("gap", "20px")
                .set("align-items", "stretch");

        return grid;
    }

    private VerticalLayout createFeatureCard(
            VaadinIcon icon,
            String title,
            String description,
            Runnable action) {

        VerticalLayout card = new VerticalLayout();
        card.setWidthFull();
        card.setHeightFull();

        var featureIcon = icon.create();
        featureIcon.setSize("32px");
        featureIcon.getStyle().set("color", PRIMARY);

        H3 heading = new H3(title);
        heading.getStyle()
                .set("color", PRIMARY)
                .set("margin", "4px 0");

        Paragraph text = new Paragraph(description);
        text.getStyle()
                .set("color", TEXT_SECONDARY)
                .set("line-height", "1.6")
                .set("margin", "0");

        Button openButton = new Button("Buka");
        openButton.setWidthFull();

        openButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        openButton.getStyle()
                .set("background", "#2563EB")
                .set("color", "white")
                .set("border-radius", "10px")
                .set("margin-top", "auto");

        openButton.addClickListener(event -> action.run());

        card.add(featureIcon, heading, text, openButton);
        card.expand(text);

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "18px")
                .set("border", "1px solid #DFE9ED")
                .set("box-shadow", "0 6px 20px rgba(15,78,89,0.05)")
                .set("padding", "24px")
                .set("box-sizing", "border-box");

        return card;
    }

    // Pemberitahuan untuk fitur yang belum tersedia
    private void showComingSoon(String feature) {

        Notification.show(
                feature + " akan tersedia pada modul berikutnya.",
                3000,
                Notification.Position.TOP_CENTER
        );
    }

    // Mengakhiri session pengguna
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
            // HTTP 401 berarti token tidak diterima, bukan bukti pencabutan.
        } catch (IOException e) {
            // Koneksi gagal: pencabutan belum dapat dikonfirmasi.
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            clearLocalAuthentication(session);
            removeAll();
            // Jangan tampilkan data dashboard lagi setelah logout lokal.
            if (revocationConfirmed) {
                session.getSession().invalidate();
                session.close();
                ui.getPage().setLocation("/login");
            } else {
                add(new Paragraph("Kamu sudah keluar dari session lokal. "
                        + "Pencabutan token backend belum dapat dikonfirmasi."),
                        new Button("Kembali ke Login", e -> {
                            session.getSession().invalidate();
                            session.close();
                            ui.getPage().setLocation("/login");
                        }));
            }
        }
    }
}
