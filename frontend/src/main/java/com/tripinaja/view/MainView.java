package com.tripinaja.view;

import com.tripinaja.model.User;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@Route("")
@PageTitle("TRIPINAJA | Smart Travel Itinerary Planner")
public class MainView extends VerticalLayout {

    private static final String TEAL = "#087e8b";
    private static final String DARK = "#134e59";
    private static final String MUTED = "#64748b";

    public MainView() {

        setWidthFull();
        setPadding(false);
        setSpacing(false);
        setAlignItems(Alignment.CENTER);

        getStyle()
                .set("min-height", "100vh")
                .set("background-color", "#f0f7f8")
                .set("box-sizing", "border-box");

        add(
                createNavigation(),
                createHero(),
                createCatalogSection(),
                createFeatureSection(),
                createFooter()
        );
    }

    private HorizontalLayout createNavigation() {

        HorizontalLayout navigation = new HorizontalLayout();
        navigation.setWidthFull();
        navigation.setAlignItems(Alignment.CENTER);
        navigation.setPadding(true);

        navigation.getStyle()
                .set("background", "#ffffff")
                .set("padding", "16px clamp(16px, 5vw, 64px)")
                .set("box-sizing", "border-box")
                .set("flex-wrap", "wrap")
                .set("border-bottom", "1px solid #dce8eb");

        Icon logo = VaadinIcon.MAP_MARKER.create();
        logo.setColor(TEAL);
        logo.setSize("28px");

        H2 brand = new H2("TRIPINAJA");
        brand.getStyle()
                .set("margin", "0")
                .set("color", TEAL)
                .set("font-size", "24px");

        HorizontalLayout identity =
                new HorizontalLayout(logo, brand);

        identity.setAlignItems(Alignment.CENTER);

        Div spacer = new Div();
        spacer.getStyle().set("flex-grow", "1");

        HorizontalLayout actions = new HorizontalLayout();
        actions.getStyle().set("flex-wrap", "wrap");

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (user != null && user.hasAccessToken()) {

            actions.add(primaryButton(
                    "Dashboard",
                    this::openDashboard
            ));

        } else {

            Button login = new Button(
                    "Masuk",
                    e -> UI.getCurrent().navigate("login")
            );

            Button register = primaryButton(
                    "Daftar",
                    () -> UI.getCurrent().navigate("register")
            );

            actions.add(login, register);
        }

        navigation.add(identity, spacer, actions);

        return navigation;
    }

    private VerticalLayout createHero() {

        VerticalLayout hero = new VerticalLayout();

        hero.setWidthFull();
        hero.setMaxWidth("1100px");
        hero.setAlignItems(Alignment.CENTER);
        hero.setSpacing(true);

        hero.getStyle()
                .set("padding", "64px 24px 48px")
                .set("box-sizing", "border-box")
                .set("text-align", "center");

        Span eyebrow = new Span(
                "SMART TRAVEL ITINERARY PLANNER"
        );

        eyebrow.getStyle()
                .set("color", TEAL)
                .set("font-weight", "700")
                .set("font-size", "13px")
                .set("letter-spacing", "1.5px");

        H1 heading = new H1(
                "Perjalanan Impian, Perencanaan Lebih Mudah."
        );

        heading.getStyle()
                .set("color", DARK)
                .set("font-size", "clamp(32px, 5vw, 56px)")
                .set("line-height", "1.15")
                .set("max-width", "850px")
                .set("margin", "12px 0");

        Paragraph description = new Paragraph(
                "Jelajahi Indonesia, susun itinerary, "
                + "dan kelola anggaran perjalananmu "
                + "dalam satu aplikasi."
        );

        description.getStyle()
                .set("color", MUTED)
                .set("font-size", "18px")
                .set("line-height", "1.7")
                .set("max-width", "650px");

        Button start = primaryButton(
                "Mulai Perjalanan",
                this::openDashboard
        );

        start.setIcon(VaadinIcon.ARROW_RIGHT.create());

        Button explore = new Button(
                "Jelajahi Destinasi",
                e -> UI.getCurrent().navigate("destinations")
        );

        explore.getStyle().set("color", TEAL);

        HorizontalLayout actions =
                new HorizontalLayout(start, explore);

        actions.setJustifyContentMode(
                JustifyContentMode.CENTER
        );

        actions.getStyle()
                .set("flex-wrap", "wrap")
                .set("margin-top", "12px");

        hero.add(eyebrow, heading, description, actions);

        return hero;
    }

    private VerticalLayout createCatalogSection() {

        VerticalLayout section = createSection(
                "Jelajahi Indonesia",
                "Temukan kebutuhan perjalananmu dari berbagai provinsi."
        );

        Div grid = createGrid();

        grid.add(
                createCard(
                        VaadinIcon.MAP_MARKER,
                        "Destinasi Wisata",
                        "Temukan destinasi wisata menarik "
                        + "di berbagai provinsi Indonesia.",
                        "Lihat Destinasi",
                        () -> UI.getCurrent().navigate("destinations")
                ),
                createCard(
                        VaadinIcon.HOME,
                        "Akomodasi",
                        "Bandingkan penginapan berdasarkan "
                        + "harga, rating, dan ketersediaan.",
                        "Lihat Akomodasi",
                        () -> UI.getCurrent().navigate("accommodations")
                ),
                createCard(
                        VaadinIcon.CAR,
                        "Transportasi",
                        "Temukan pilihan transportasi "
                        + "dan estimasi tarif perjalanan.",
                        "Lihat Transportasi",
                        () -> UI.getCurrent().navigate("transports")
                )
        );

        section.add(grid);

        return section;
    }

    private VerticalLayout createFeatureSection() {

        VerticalLayout section = createSection(
                "Rencanakan Perjalananmu",
                "Kelola seluruh rencana perjalanan dengan lebih terstruktur."
        );

        Div grid = createGrid();

        grid.add(
                createCard(
                        VaadinIcon.CALENDAR,
                        "Itinerary Planner",
                        "Susun agenda perjalanan harian, "
                        + "destinasi, penginapan, dan transportasi.",
                        "Buat Itinerary",
                        () -> openTravelerFeature("traveler/itineraries")
                ),
                createCard(
                        VaadinIcon.WALLET,
                        "Budget Planner",
                        "Pantau estimasi biaya perjalanan "
                        + "dan sisa anggaran secara otomatis.",
                        "Kelola Budget",
                        () -> openTravelerFeature("traveler/budget")
                ),
                createCard(
                        VaadinIcon.STAR,
                        "Smart Recommendation",
                        "Dapatkan rekomendasi itinerary "
                        + "berdasarkan preferensi dan anggaran.",
                        "Coba Rekomendasi",
                        () -> openTravelerFeature("traveler/recommendation")
                )
        );

        section.add(grid);

        return section;
    }

    private VerticalLayout createSection(
            String title,
            String description
    ) {

        VerticalLayout section = new VerticalLayout();

        section.setWidthFull();
        section.setMaxWidth("1200px");
        section.setAlignItems(Alignment.CENTER);

        section.getStyle()
                .set("padding", "24px 24px 40px")
                .set("box-sizing", "border-box");

        H2 heading = new H2(title);

        heading.getStyle()
                .set("color", DARK)
                .set("margin", "0")
                .set("text-align", "center");

        Paragraph subtitle = new Paragraph(description);

        subtitle.getStyle()
                .set("color", MUTED)
                .set("text-align", "center")
                .set("margin", "0 0 16px");

        section.add(heading, subtitle);

        return section;
    }

    private Div createGrid() {

        Div grid = new Div();

        grid.setWidthFull();

        grid.getStyle()
                .set("display", "grid")
                .set(
                        "grid-template-columns",
                        "repeat(auto-fit, minmax(min(100%, 260px), 1fr))"
                )
                .set("gap", "20px");

        return grid;
    }

    private VerticalLayout createCard(
            VaadinIcon iconType,
            String title,
            String description,
            String buttonText,
            Runnable action
    ) {

        VerticalLayout card = new VerticalLayout();

        card.setWidthFull();
        card.setAlignItems(Alignment.START);

        card.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "18px")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("border", "1px solid #e1eaed")
                .set("box-shadow", "0 6px 20px rgba(19,78,89,0.06)");

        Icon icon = iconType.create();

        icon.setColor(TEAL);
        icon.setSize("32px");

        H3 heading = new H3(title);

        heading.getStyle()
                .set("color", TEAL)
                .set("margin", "4px 0");

        Paragraph detail = new Paragraph(description);

        detail.getStyle()
                .set("color", MUTED)
                .set("line-height", "1.6")
                .set("margin", "0");

        Button button = primaryButton(buttonText, action);

        button.setWidthFull();

        card.add(icon, heading, detail, button);
        card.setFlexGrow(1, detail);

        return card;
    }

    private Button primaryButton(
            String label,
            Runnable action
    ) {

        Button button = new Button(
                label,
                e -> action.run()
        );

        button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        button.getStyle()
                .set("background-color", "#2563eb")
                .set("color", "#ffffff")
                .set("border-radius", "10px")
                .set("font-weight", "600")
                .set("cursor", "pointer");

        return button;
    }

    private void openDashboard() {

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {

            UI.getCurrent().navigate("login");

        } else if (user.isAdmin()) {

            UI.getCurrent().navigate("admin/dashboard");

        } else if (user.isTraveler()) {

            UI.getCurrent().navigate("traveler/dashboard");

        } else {

            UI.getCurrent().navigate("login");
        }
    }

    private void openTravelerFeature(String route) {

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {

            UI.getCurrent().navigate("login");

        } else if (user.isTraveler()) {

            UI.getCurrent().navigate(route);

        } else {

            openDashboard();
        }
    }

    private VerticalLayout createFooter() {

        VerticalLayout footer = new VerticalLayout();

        footer.setWidthFull();
        footer.setAlignItems(Alignment.CENTER);

        footer.getStyle()
                .set("background", DARK)
                .set("color", "#ffffff")
                .set("padding", "28px 16px")
                .set("text-align", "center")
                .set("margin-top", "auto");

        H3 brand = new H3("TRIPINAJA");

        brand.getStyle()
                .set("color", "#ffffff")
                .set("margin", "0");

        Span description = new Span(
                "Smart Travel Itinerary Planner"
        );

        Span copyright = new Span(
                "\u00A9 2026 TRIPINAJA"
        );

        copyright.getStyle()
                .set("font-size", "13px")
                .set("opacity", "0.8");

        footer.add(brand, description, copyright);

        return footer;
    }
}