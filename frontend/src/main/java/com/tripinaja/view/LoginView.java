package com.tripinaja.view;

import com.tripinaja.model.User;
import com.tripinaja.service.ApiService;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.VaadinService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Route("login")
@PageTitle("Login | TRIPINAJA")
public class LoginView extends VerticalLayout {

    private final ApiService apiService = new ApiService();

    private final EmailField emailField =
            new EmailField("Email");

    private final PasswordField passwordField =
            new PasswordField("Password");

    private final Button loginButton =
            new Button("Masuk");

    public LoginView() {

        configureLayout();
        createLoginForm();
    }

    // ==========================================
    // KONFIGURASI HALAMAN
    // ==========================================

    private void configureLayout() {

        setWidthFull();
        getStyle().set("min-height", "100dvh");
        getStyle().set("box-sizing", "border-box");
        setPadding(true);
        setSpacing(true);

        setAlignItems(Alignment.CENTER);

        setJustifyContentMode(
                JustifyContentMode.CENTER
        );

        getStyle().set(
                "background",
                "linear-gradient(135deg, #e6f4f5, #f0f6fa 60%, #eaf1fc)"
        );

        getStyle().set("overflow", "auto");
    }

    // ==========================================
    // MEMBUAT FORM LOGIN
    // ==========================================

    private void createLoginForm() {

        H1 title = new H1("TRIPINAJA");

        title.getStyle()
                .set("color", "#087f8c")
                .set("margin", "0")
                .set("text-align", "center");

        Span subtitle = new Span(
                "Smart Travel Itinerary Planner"
        );

        subtitle.getStyle()
                .set("color", "#64748b")
                .set("font-size", "14px");

        H2 formTitle = new H2(
                "Selamat Datang Kembali!"
        );

        formTitle.getStyle()
                .set("color", "#164e59")
                .set("font-size", "26px")
                .set("text-align", "center")
                .set("margin-top", "16px")
                .set("margin-bottom", "0")
                .set("text-align", "center");

        Paragraph description = new Paragraph(
                "Masuk untuk melanjutkan "
                + "rencana perjalananmu."
        );

        description.getStyle()
                .set("text-align", "center")
                .set("color", "#64748b")
                .set("font-size", "14px");

        // Input email
        emailField.setPlaceholder(
                "Masukkan alamat email"
        );

        emailField.setRequiredIndicatorVisible(true);
        emailField.setMaxLength(255);
        emailField.setWidthFull();
        emailField.getElement().setAttribute("autocomplete", "username");

        // Input password
        passwordField.setPlaceholder(
                "Masukkan password"
        );

        passwordField.setRequiredIndicatorVisible(true);
        passwordField.setWidthFull();
        passwordField.getElement().setAttribute("autocomplete", "current-password");

        // Tombol login
        loginButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        loginButton.setWidthFull();

        loginButton.getStyle()
                .set("background-color", "#2563eb")
                .set("color", "white")
                .set("font-weight", "600")
                .set("min-height", "44px")
                .set("border-radius", "10px")
                .set("cursor", "pointer");

        loginButton.addClickListener(
                event -> loginUser()
        );

        // Navigasi menuju halaman registrasi
        Span registerText = new Span(
                "Belum memiliki akun?"
        );

        Button registerButton = new Button(
                "Daftar Sekarang"
        );

        registerButton.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY
        );

        registerButton.addClickListener(
                event -> UI.getCurrent().navigate("register")
        );

        HorizontalLayout registerLayout =
                new HorizontalLayout(
                        registerText,
                        registerButton
                );

        registerLayout.setAlignItems(
                Alignment.CENTER
        );

        // Tombol kembali ke beranda
        Button backButton = new Button(
                "Kembali ke Beranda"
        );

        backButton.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY
        );

        backButton.addClickListener(
                event -> UI.getCurrent().navigate("")
        );

        // Container formulir
        VerticalLayout formCard =
                new VerticalLayout();

        formCard.setWidthFull();
        formCard.setMaxWidth("480px");
        formCard.setPadding(true);
        formCard.setSpacing(true);
        formCard.setAlignItems(Alignment.CENTER);

        formCard.getStyle()
                .set("background-color", "white")
                .set("border-radius", "20px")
                .set("padding", "clamp(20px, 4vw, 36px)")
                .set("border", "1px solid #dce8ed")
                .set("box-sizing", "border-box")
                .set(
                        "box-shadow",
                        "0 16px 45px rgba(15, 76, 89, 0.10)"
                );

        formCard.add(
                title,
                subtitle,
                formTitle,
                description,
                emailField,
                passwordField,
                loginButton,
                registerLayout,
                backButton
        );

        Span footer = new Span("\u00A9 2026 TRIPINAJA");

        footer.getStyle()
                .set("color", "#64748b")
                .set("font-size", "12px");

        add(formCard, footer);
    }

    // ==========================================
    // PROSES LOGIN PENGGUNA
    // ==========================================

    private void loginUser() {

        String email =
                emailField.getValue().trim();

        String password =
                passwordField.getValue();

        // Validasi input kosong
        if (email.isEmpty()
                || password.isEmpty()) {

            showError(
                    "Email dan password wajib diisi."
            );

            return;
        }

        // Validasi format email
        if (emailField.isInvalid()) {

            showError(
                    "Format email tidak valid."
            );

            return;
        }

        // Validasi batas password
        if (password.getBytes(
                StandardCharsets.UTF_8).length > 72
                || password.indexOf('\0') >= 0) {

            showError("Password tidak valid.");

            return;
        }

        loginButton.setEnabled(false);
        User issuedUser = null;
        boolean committed = false;

        try {
            VaadinSession session = VaadinSession.getCurrent();
            User previous = session.getAttribute(User.class);

            // Jangan mengganti sesi aktif tanpa mencabut token lama.
            if (previous != null && previous.hasAccessToken()) {
                try {
                    apiService.logout(previous.getAccessToken());
                } catch (ApiService.ApiException e) {
                    if (e.getStatusCode() != 401) {
                        throw e;
                    }
                }
            }
            if (previous != null) {
                previous.clearAuthentication();
            }
            session.setAttribute(User.class, null);

            // Login dan validasi token melalui backend.
            issuedUser = apiService.login(email, password);
            if (!issuedUser.hasAccessToken()) {
                throw new IOException("Token autentikasi tidak valid.");
            }

            User verifiedUser = apiService.getCurrentUser(
                    issuedUser.getAccessToken());

            if (verifiedUser.getId() != issuedUser.getId()
                    || !verifiedUser.getRole().equals(issuedUser.getRole())) {
                throw new IOException("Profil autentikasi tidak sesuai.");
            }

            // me.php tidak menerbitkan token baru.
            verifiedUser.setAccessToken(issuedUser.getAccessToken());
            verifiedUser.setTokenType(issuedUser.getTokenType());
            verifiedUser.setExpiresIn(issuedUser.getExpiresIn());

            // Pertahankan perlindungan terhadap session fixation.
            VaadinService.reinitializeSession(
                    VaadinService.getCurrentRequest());
            VaadinSession.getCurrent().setAttribute(User.class, verifiedUser);
            committed = true;

            Notification notification = Notification.show(
                    "Login berhasil! Selamat datang, "
                    + verifiedUser.getName() + ".",
                    5000, Notification.Position.TOP_CENTER);
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);

            if (verifiedUser.isTraveler()) {
                UI.getCurrent().navigate("traveler/dashboard");
            } else if (verifiedUser.isAdmin()) {
                UI.getCurrent().navigate("admin/dashboard");
            } else {
                verifiedUser.clearAuthentication();

                com.vaadin.flow.server.VaadinSession.getCurrent()
                        .setAttribute(
                            com.tripinaja.model.User.class,
                            null
                        );

                UI.getCurrent().navigate("login");
            }

        } catch (IOException e) {
            showError(e.getMessage() != null
                    ? e.getMessage()
                    : "Login gagal. Silakan coba kembali.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            showError("Proses login terganggu.");
        } finally {
            // Jika validasi gagal, usahakan mencabut token yang baru diterbitkan.
            if (issuedUser != null) {
                if (!committed && issuedUser.hasAccessToken()) {
                    try {
                        apiService.logout(issuedUser.getAccessToken());
                    } catch (IOException e) {
                        if (!(e instanceof ApiService.ApiException apiError)
                                || apiError.getStatusCode() != 401) {
                            showError("Pencabutan token belum terkonfirmasi.");
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        showError("Pencabutan token belum terkonfirmasi.");
                    }
                }
                issuedUser.clearAuthentication();
            }
            passwordField.clear();
            loginButton.setEnabled(true);
        }
    }

    // ==========================================
    // MENAMPILKAN NOTIFIKASI ERROR
    // ==========================================

    private void showError(String message) {

        Notification notification =
                Notification.show(
                        message,
                        4000,
                        Notification.Position.TOP_CENTER
                );

        notification.addThemeVariants(
                NotificationVariant.LUMO_ERROR
        );
    }
}
