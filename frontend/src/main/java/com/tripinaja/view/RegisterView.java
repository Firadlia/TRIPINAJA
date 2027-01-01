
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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Route("register")
@PageTitle("Registrasi | TRIPINAJA")
public class RegisterView extends VerticalLayout {

    private final ApiService apiService = new ApiService();

    private final TextField nameField =
            new TextField("Nama Lengkap");

    private final EmailField emailField =
            new EmailField("Email");

    private final PasswordField passwordField =
            new PasswordField("Password");

    private final PasswordField confirmPasswordField =
            new PasswordField("Konfirmasi Password");

    private final Button registerButton =
            new Button("Daftar Sekarang");

    public RegisterView() {

        configureLayout();
        createRegistrationForm();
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
    // MEMBUAT FORM REGISTRASI
    // ==========================================

    private void createRegistrationForm() {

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

        H2 formTitle = new H2("Buat Akun Baru");

        formTitle.getStyle()
                .set("color", "#164e59")
                .set("font-size", "26px")
                .set("text-align", "center")
                .set("margin-top", "16px")
                .set("margin-bottom", "0");

        Paragraph description = new Paragraph(
                "Mulai rencanakan perjalanan impianmu "
                + "bersama TRIPINAJA."
        );

        description.getStyle()
                .set("text-align", "center")
                .set("color", "#64748b")
                .set("font-size", "14px");

        // Input nama
        nameField.setPlaceholder(
                "Masukkan nama lengkap"
        );

        nameField.setRequiredIndicatorVisible(true);
        nameField.setMaxLength(100);
        nameField.setWidthFull();
        nameField.getElement().setAttribute("autocomplete", "name");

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
                "Minimal 8 karakter"
        );

        passwordField.setRequiredIndicatorVisible(true);
        passwordField.setWidthFull();
        passwordField.getElement().setAttribute("autocomplete", "new-password");

        // Input konfirmasi password
        confirmPasswordField.setPlaceholder(
                "Masukkan kembali password"
        );

        confirmPasswordField.setRequiredIndicatorVisible(true);
        confirmPasswordField.setWidthFull();
        confirmPasswordField.getElement().setAttribute("autocomplete", "new-password");

        // Tombol registrasi
        registerButton.addThemeVariants(
                ButtonVariant.LUMO_PRIMARY
        );

        registerButton.setWidthFull();

        registerButton.getStyle()
                .set("background-color", "#2563eb")
                .set("color", "white")
                .set("font-weight", "600")
                .set("min-height", "44px")
                .set("border-radius", "10px")
                .set("cursor", "pointer");

        registerButton.addClickListener(
                event -> registerUser()
        );

        // Navigasi menuju halaman login
        Span loginText = new Span(
                "Sudah memiliki akun?"
        );

        Button loginButton = new Button("Masuk");

        loginButton.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY
        );

        loginButton.addClickListener(
                event -> UI.getCurrent().navigate("login")
        );

        HorizontalLayout loginLayout =
                new HorizontalLayout(
                        loginText,
                        loginButton
                );

        loginLayout.setAlignItems(Alignment.CENTER);

        // Tombol kembali ke halaman utama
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
        VerticalLayout formCard = new VerticalLayout();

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
                nameField,
                emailField,
                passwordField,
                confirmPasswordField,
                registerButton,
                loginLayout,
                backButton
        );

        Span footer = new Span("\u00A9 2026 TRIPINAJA");

        footer.getStyle()
                .set("color", "#64748b")
                .set("font-size", "12px");

        add(formCard, footer);
    }

    // ==========================================
    // PROSES REGISTRASI PENGGUNA
    // ==========================================

    private void registerUser() {

        String name = nameField.getValue().trim();
        String email = emailField.getValue().trim();
        String password = passwordField.getValue();

        String confirmPassword =
                confirmPasswordField.getValue();

        // Validasi input kosong
        if (name.isEmpty()
                || email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {

            showError("Semua field wajib diisi.");

            return;
        }

        // Validasi format email
        if (emailField.isInvalid()) {

            showError("Format email tidak valid.");

            return;
        }

        // Validasi panjang password
        if (password.codePointCount(
                0, password.length()) < 8) {

            showError(
                    "Password minimal 8 karakter."
            );

            return;
        }

        // Validasi batas bcrypt
        if (password.getBytes(
                StandardCharsets.UTF_8).length > 72
                || password.indexOf('\0') >= 0) {

            showError(
                    "Password maksimal 72 byte "
                    + "dan tidak boleh mengandung karakter null."
            );

            return;
        }

        // Validasi konfirmasi password
        if (!password.equals(confirmPassword)) {

            showError(
                    "Konfirmasi password tidak sesuai."
            );

            return;
        }

        registerButton.setEnabled(false);

        try {

            // Mengirim data ke backend PHP
            User user = apiService.register(
                    name,
                    email,
                    password,
                    confirmPassword
            );

            Notification notification =
                    Notification.show(
                            "Registrasi berhasil! Selamat datang, "
                            + user.getName()
                            + ". Silakan masuk.",
                            5000,
                            Notification.Position.TOP_CENTER
                    );

            notification.addThemeVariants(
                    NotificationVariant.LUMO_SUCCESS
            );

            clearForm();

            // LoginView akan dibuat pada tahap berikutnya.
            // Untuk sementara kembali ke halaman utama.
            UI.getCurrent().navigate("login");

        } catch (IOException e) {

            showError(
                    e.getMessage() != null
                    ? e.getMessage()
                    : "Registrasi gagal. Silakan coba kembali."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            showError(
                    "Proses registrasi terganggu."
            );

        } finally {

            registerButton.setEnabled(true);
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

    // ==========================================
    // MEMBERSIHKAN FORM
    // ==========================================

    private void clearForm() {

        nameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
    }
}
