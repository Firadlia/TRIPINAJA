package com.tripinaja.view;

import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Route("traveler/profile")
@PageTitle("Profil Saya | TRIPINAJA")
public class TravelerProfileView extends VerticalLayout
        implements BeforeEnterObserver {

    private static final String PRIMARY = "#087E8B";
    private static final String BACKGROUND = "#F0F7F9";
    private static final String SECONDARY = "#64748B";

    private final ApiService apiService = new ApiService();

    private final TextField name = new TextField("Nama Lengkap");
    private final EmailField email = new EmailField("Email");
    private final TextArea preference = new TextArea("Preferensi Wisata");

    private final PasswordField currentPassword =
            new PasswordField("Password Lama");

    private final PasswordField newPassword =
            new PasswordField("Password Baru");

    private final PasswordField confirmPassword =
            new PasswordField("Konfirmasi Password Baru");

    public TravelerProfileView() {
        setWidthFull();
        setMinHeight("100vh");
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", BACKGROUND);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        removeAll();

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (user == null || !user.hasAccessToken()) {
            clearLocalAuthentication();
            event.rerouteTo("login");
            return;
        }

        if (!user.isTraveler()) {
            event.rerouteTo("");
            return;
        }

        try {
            var profile = apiService.getTravelerProfile(
                    user.getAccessToken()
            );

            if (profile.path("id").asInt() != user.getId()) {
                clearLocalAuthentication();
                event.rerouteTo("login");
                return;
            }

            user.setName(profile.path("name").asText());
            user.setEmail(profile.path("email").asText());
            user.setAccountType(
                    profile.path("account_type").asText("")
            );

            VaadinSession.getCurrent()
                    .setAttribute(User.class, user);

            buildPage(
                    user,
                    profile.path("preference").asText("")
            );

        } catch (ApiService.ApiException e) {

            if (e.getStatusCode() == 401
                    || e.getStatusCode() == 403) {

                clearLocalAuthentication();
                event.rerouteTo("login");

            } else {
                showUnavailable();
            }

        } catch (IOException e) {
            showUnavailable();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showUnavailable();
        }
    }

    private void buildPage(User user, String savedPreference) {

        H2 brand = new H2("TRIPINAJA");
        brand.getStyle()
                .set("color", "white")
                .set("margin", "0");

        Button back = new Button(
                "Dashboard",
                VaadinIcon.ARROW_LEFT.create(),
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
                .set("box-sizing", "border-box")
                .set("flex-wrap", "wrap");

        VerticalLayout content = new VerticalLayout();

        content.setWidthFull();
        content.setMaxWidth("1000px");

        content.getStyle()
                .set("margin", "0 auto")
                .set("padding", "24px")
                .set("box-sizing", "border-box");

        H1 title = new H1("Profil Saya");

        title.getStyle()
                .set("color", PRIMARY)
                .set("margin-bottom", "0");

        Paragraph subtitle = new Paragraph(
                "Kelola informasi akun dan keamanan perjalananmu."
        );

        subtitle.getStyle().set("color", SECONDARY);

        content.add(
                title,
                subtitle,
                createAccountCard(user),
                createProfileCard(user, savedPreference),
                createPasswordCard()
        );

        add(header, content);
    }

    private VerticalLayout createCard(String title) {

        VerticalLayout card = new VerticalLayout();

        card.setWidthFull();
        card.setPadding(true);
        card.setSpacing(true);

        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "24px")
                .set("box-sizing", "border-box")
                .set("box-shadow",
                        "0 4px 15px rgba(0,0,0,0.06)");

        H3 heading = new H3(title);

        heading.getStyle()
                .set("color", PRIMARY)
                .set("margin-top", "0");

        card.add(heading);

        return card;
    }

    private VerticalLayout createAccountCard(User user) {

        VerticalLayout card = createCard("Informasi Akun");

        var icon = VaadinIcon.USER.create();

        icon.setSize("48px");
        icon.getStyle().set("color", PRIMARY);

        Span role = new Span("Role: Traveler");

        Span type = new Span(
                "Tipe akun: " + user.getAccountType()
        );

        card.add(icon, role, type);

        return card;
    }

    private VerticalLayout createProfileCard(
            User user,
            String savedPreference) {

        VerticalLayout card = createCard("Informasi Pribadi");

        name.setWidthFull();
        name.setMaxLength(100);
        name.setRequiredIndicatorVisible(true);
        name.setValue(user.getName());

        email.setWidthFull();
        email.setMaxLength(255);
        email.setRequiredIndicatorVisible(true);
        email.setValue(user.getEmail());

        preference.setWidthFull();
        preference.setMaxLength(255);
        preference.setValue(savedPreference);

        preference.setPlaceholder(
                "Contoh: wisata alam, pantai, budaya, kuliner"
        );

        preference.setHelperText(
                "Preferensi membantu personalisasi rekomendasi wisata."
        );

        Button save = new Button(
                "Simpan Perubahan",
                VaadinIcon.CHECK.create(),
                e -> saveProfile()
        );

        stylePrimaryButton(save);

        card.add(name, email, preference, save);

        return card;
    }

    private VerticalLayout createPasswordCard() {

        VerticalLayout card = createCard("Keamanan Akun");

        currentPassword.setWidthFull();
        newPassword.setWidthFull();
        confirmPassword.setWidthFull();

        currentPassword.clear();
        newPassword.clear();
        confirmPassword.clear();

        newPassword.setHelperText(
                "Minimal 8 karakter dan maksimal 72 byte."
        );

        Paragraph info = new Paragraph(
                "Setelah password diubah, seluruh sesi login "
                + "akan dicabut dan kamu perlu login kembali."
        );

        info.getStyle().set("color", SECONDARY);

        Button change = new Button(
                "Ubah Password",
                VaadinIcon.LOCK.create(),
                e -> changePassword()
        );

        stylePrimaryButton(change);

        card.add(
                info,
                currentPassword,
                newPassword,
                confirmPassword,
                change
        );

        return card;
    }

    private void stylePrimaryButton(Button button) {

        button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        button.getStyle()
                .set("background", PRIMARY)
                .set("color", "white");
    }

    private User getSessionUser() {

        User user = VaadinSession.getCurrent()
                .getAttribute(User.class);

        if (user == null
                || !user.hasAccessToken()
                || !user.isTraveler()) {

            clearLocalAuthentication();
            UI.getCurrent().navigate("login");

            return null;
        }

        return user;
    }

    private void saveProfile() {

        User user = getSessionUser();

        if (user == null) {
            return;
        }

        String newName = name.getValue().strip();
        String newEmail = email.getValue().strip();

        if (newName.isEmpty()) {
            notifyError("Nama lengkap wajib diisi.");
            return;
        }

        if (newEmail.isEmpty() || email.isInvalid()) {
            notifyError("Masukkan email yang valid.");
            return;
        }

        try {

            var profile = apiService.updateTravelerProfile(
                    newName,
                    newEmail,
                    preference.getValue().strip(),
                    user.getAccessToken()
            );

            if (profile.path("id").asInt() != user.getId()) {
                clearLocalAuthentication();
                UI.getCurrent().navigate("login");
                return;
            }

            user.setName(profile.path("name").asText());
            user.setEmail(profile.path("email").asText());

            user.setAccountType(
                    profile.path("account_type").asText("")
            );

            VaadinSession.getCurrent()
                    .setAttribute(User.class, user);

            name.setValue(user.getName());
            email.setValue(user.getEmail());

            preference.setValue(
                    profile.path("preference").asText("")
            );

            notifySuccess("Profil berhasil diperbarui.");

        } catch (ApiService.ApiException e) {
            handleApiError(e);

        } catch (IOException e) {
            notifyError(
                    "Perubahan belum dapat dikonfirmasi. "
                    + "Muat ulang profil untuk memeriksa hasilnya."
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            notifyError("Proses penyimpanan terhenti.");
        }
    }

    private void changePassword() {

        User user = getSessionUser();

        if (user == null) {
            return;
        }

        String oldValue = currentPassword.getValue();
        String newValue = newPassword.getValue();
        String confirmation = confirmPassword.getValue();

        if (oldValue.isEmpty()) {
            notifyError("Password lama wajib diisi.");
            return;
        }

        if (newValue.codePointCount(0, newValue.length()) < 8
                || newValue.getBytes(
                        StandardCharsets.UTF_8).length > 72) {

            notifyError(
                    "Password baru minimal 8 karakter "
                    + "dan maksimal 72 byte."
            );

            return;
        }

        if (!newValue.equals(confirmation)) {
            notifyError("Konfirmasi password tidak sesuai.");
            return;
        }

        if (oldValue.equals(newValue)) {
            notifyError("Password baru harus berbeda.");
            return;
        }

        try {

            apiService.changeTravelerPassword(
                    oldValue,
                    newValue,
                    confirmation,
                    user.getAccessToken()
            );

            currentPassword.clear();
            newPassword.clear();
            confirmPassword.clear();

            UI ui = UI.getCurrent();
            VaadinSession session = VaadinSession.getCurrent();

            clearLocalAuthentication();
            removeAll();

            add(
                    new H2("Password Berhasil Diubah"),
                    new Paragraph(
                            "Silakan login kembali "
                            + "menggunakan password baru."
                    ),
                    new Button("Kembali ke Login", e -> {
                        session.getSession().invalidate();
                        session.close();
                        ui.getPage().setLocation("/login");
                    })
            );

        } catch (ApiService.ApiException e) {

            currentPassword.clear();
            newPassword.clear();
            confirmPassword.clear();

            handleApiError(e);

        } catch (IOException e) {

            currentPassword.clear();
            newPassword.clear();
            confirmPassword.clear();

            notifyError(
                    "Hasil perubahan belum dapat dikonfirmasi. "
                    + "Periksa sesi atau coba login kembali."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            currentPassword.clear();
            newPassword.clear();
            confirmPassword.clear();

            notifyError("Proses perubahan password terhenti.");
        }
    }

    private void handleApiError(ApiService.ApiException e) {

        if (e.getStatusCode() == 401
                || e.getStatusCode() == 403) {

            clearLocalAuthentication();
            UI.getCurrent().navigate("login");

        } else {
            notifyError(e.getMessage());
        }
    }

    private void clearLocalAuthentication() {

        VaadinSession session = VaadinSession.getCurrent();

        User user = session.getAttribute(User.class);

        if (user != null) {
            user.clearAuthentication();
        }

        session.setAttribute(User.class, null);
    }

    private void showUnavailable() {

        removeAll();

        add(
                new H2("Profil Belum Dapat Dimuat"),
                new Paragraph(
                        "Silakan periksa koneksi dan coba kembali."
                ),
                new Button("Coba Lagi",
                        e -> UI.getCurrent().getPage().reload()),
                new Button("Kembali ke Dashboard",
                        e -> UI.getCurrent()
                                .navigate("traveler/dashboard"))
        );
    }

    private void notifySuccess(String message) {

        Notification notification = Notification.show(
                message,
                3500,
                Notification.Position.TOP_CENTER
        );

        notification.addThemeVariants(
                NotificationVariant.LUMO_SUCCESS
        );
    }

    private void notifyError(String message) {

        Notification notification = Notification.show(
                message,
                4000,
                Notification.Position.TOP_CENTER
        );

        notification.addThemeVariants(
                NotificationVariant.LUMO_ERROR
        );
    }
}