package com.tripinaja.service;
import com.tripinaja.model.Destination;
import com.tripinaja.model.Accommodation;
import com.tripinaja.model.Transport;
import com.tripinaja.model.Province;
import com.tripinaja.model.User;
import com.tripinaja.model.Itinerary;
import com.tripinaja.model.ItineraryDay;
import com.tripinaja.model.BudgetSummary;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.io.IOException;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

public class ApiService {

    // Backend development
    private static final String BASE_URL = resolveBaseUrl();

    private static String resolveBaseUrl() {
        String configured = System.getenv("TRIPINAJA_BACKEND_URL");

        if (configured == null || configured.isBlank()) {
            return "http://127.0.0.1:8001/";
        }

        configured = configured.trim();

        return configured.endsWith("/")
                ? configured
                : configured + "/";
    }

    private final HttpClient client;
    private final ObjectMapper objectMapper;

    public ApiService() {

        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        objectMapper = new ObjectMapper();
    }

    // ==========================================
    // HEALTH CHECK
    // ==========================================

    public String checkBackend()
            throws IOException, InterruptedException {

        return sendGetRequest("health.php");
    }

    // ==========================================
    // GET ALL DESTINATIONS
    // ==========================================

    public List<Destination> getDestinations()
            throws IOException, InterruptedException {

        return getDestinations(Map.of());
    }

    // ==========================================
    // SEARCH AND FILTER DESTINATIONS
    // ==========================================

    public List<Destination> getDestinations(
            Map<String, String> filters)
            throws IOException, InterruptedException {

        String endpoint = "api/destinations.php"
                + buildQueryString(filters);

        JsonNode data = getResponseData(endpoint);

        if (!data.isArray()) {

            throw new IOException(
                    "Format data destinasi tidak valid."
            );
        }

        List<Destination> destinations =
                new ArrayList<>();

        for (JsonNode item : data) {

            destinations.add(
                    parseDestination(item)
            );
        }

        return destinations;
    }

    // ==========================================
    // GET DESTINATION DETAIL
    // ==========================================

    public Destination getDestinationById(int id)
            throws IOException, InterruptedException {

        if (id <= 0) {

            throw new IOException(
                    "ID destinasi tidak valid."
            );
        }

        JsonNode data = getResponseData(
                "api/destinations.php?id=" + id
        );

        if (!data.isObject()) {

            throw new IOException(
                    "Format detail destinasi tidak valid."
            );
        }

        return parseDestination(data);
    }

    // ==========================================
    // PARSE DESTINATION RESPONSE
    // ==========================================

    private Destination parseDestination(JsonNode item)
            throws IOException {

        try {

            Destination destination =
                    new Destination();

            destination.setDestinasiId(
                    item.path("destinasi_id").asInt()
            );

            destination.setProvinceId(
                    item.path("province_id").isNull()
                    || item.path("province_id").isMissingNode()
                    ? null
                    : item.path("province_id").asInt()
            );

            destination.setProvinceName(
                    getNullableText(item, "province_name")
            );

            destination.setName(
                    item.path("name").asText()
            );

            destination.setLokasi(
                    item.path("lokasi").asText()
            );

            destination.setDeskripsi(
                    getNullableText(item, "deskripsi")
            );

            destination.setHarga(
                    getNullableDecimal(item, "harga")
            );

            destination.setRating(
                    getNullableDecimal(item, "rating")
            );

            if (destination.getDestinasiId() <= 0
                    || destination.getName().isBlank()) {

                throw new IOException(
                        "Data destinasi tidak valid."
                );
            }

            return destination;

        } catch (RuntimeException e) {

            throw new IOException(
                    "Gagal memproses JSON destinasi.",
                    e
            );
        }
    }

    // ==========================================
    // GET ALL PROVINCES
    // ==========================================

    public List<Province> getProvinces()
            throws IOException, InterruptedException {

        JsonNode data = getResponseData(
                "api/provinces.php"
        );

        if (!data.isArray()) {

            throw new IOException(
                    "Format data provinsi tidak valid."
            );
        }

        List<Province> provinces =
                new ArrayList<>();

        for (JsonNode item : data) {

            Province province = new Province();

            province.setProvinceId(
                    item.path("province_id").asInt()
            );

            province.setName(
                    item.path("name").asText()
            );

            province.setDeskripsi(
                    getNullableText(item, "deskripsi")
            );

            if (province.getProvinceId() <= 0
                    || province.getName().isBlank()) {

                throw new IOException(
                        "Data provinsi tidak valid."
                );
            }

            provinces.add(province);
        }

        return provinces;
    }

    // ==========================================
    // BUILD QUERY STRING
    // ==========================================

    private String buildQueryString(
            Map<String, String> parameters) {

        if (parameters == null
                || parameters.isEmpty()) {

            return "";
        }

        StringJoiner query =
                new StringJoiner("&");

        for (Map.Entry<String, String> entry
                : parameters.entrySet()) {

            String value = entry.getValue();

            if (value == null || value.isBlank()) {
                continue;
            }

            String key = URLEncoder.encode(
                    entry.getKey(),
                    StandardCharsets.UTF_8
            );

            String encodedValue = URLEncoder.encode(
                    value,
                    StandardCharsets.UTF_8
            );

            query.add(key + "=" + encodedValue);
        }

        return query.length() == 0
                ? ""
                : "?" + query;
    }

    // ==========================================
    // JSON RESPONSE HELPER
    // ==========================================

    private JsonNode getResponseData(String endpoint)
            throws IOException, InterruptedException {

        String response = sendGetRequest(endpoint);

        try {

            JsonNode root =
                    objectMapper.readTree(response);

            if (root == null || !root.isObject()) {

                throw new IOException(
                        "Format respons backend tidak valid."
                );
            }

            if (!"success".equals(
                    root.path("status").asText())) {

                throw new IOException(
                        root.path("message").asText()
                );
            }

            JsonNode data = root.path("data");

            if (data.isMissingNode() || data.isNull()) {

                throw new IOException(
                        "Data respons tidak tersedia."
                );
            }

            return data;

        } catch (RuntimeException e) {

            throw new IOException(
                    "Gagal memproses respons JSON.",
                    e
            );
        }
    }

    private String getNullableText(
            JsonNode item,
            String field) {

        JsonNode value = item.path(field);

        return value.isNull() || value.isMissingNode()
                ? null
                : value.asText();
    }

    private BigDecimal getNullableDecimal(
            JsonNode item,
            String field) {

        JsonNode value = item.path(field);

        return value.isNull() || value.isMissingNode()
                ? null
                : new BigDecimal(value.asText());
    }

    // ==========================================
    // USER REGISTRATION
    // ==========================================

    public User register(
            String name,
            String email,
            String password,
            String confirmPassword)
            throws IOException, InterruptedException {

        Map<String, String> requestData = Map.of(
                "name", name,
                "email", email,
                "password", password,
                "confirm_password", confirmPassword
        );

        JsonNode response = sendPostRequest(
                "api/register.php",
                requestData,
                201
        );

        return parseUserResponse(response);
    }

    // ==========================================
    // USER LOGIN
    // ==========================================

    public User login(
            String email,
            String password)
            throws IOException, InterruptedException {

        Map<String, String> requestData = Map.of(
                "email", email,
                "password", password
        );

        JsonNode response = sendPostRequest(
                "api/login.php",
                requestData,
                200
        );

        User user = parseUserResponse(response);
        JsonNode data = response.path("data");
        String token = getNullableText(data, "access_token");
        String type = getNullableText(data, "token_type");
        long expires = data.path("expires_in").asLong();
        if (token == null || !token.matches("[a-f0-9]{64}")
                || !"Bearer".equalsIgnoreCase(type) || expires <= 0) {
            throw new IOException("Respons token autentikasi tidak valid.");
        }
        user.setAccessToken(token);
        user.setTokenType(type);
        user.setExpiresIn(expires);
        return user;
    }

    // ==========================================
    // AUTHENTICATED PROFILE AND LOGOUT
    // ==========================================

    public User getCurrentUser(String accessToken)
            throws IOException, InterruptedException {
        return parseUserResponse(sendAuthenticatedRequest(
                "api/me.php", accessToken, false));
    }

    public void logout(String accessToken)
            throws IOException, InterruptedException {
        sendAuthenticatedRequest("api/logout.php", accessToken, true);
    }


    // ==========================================
    // TRAVELER PROFILE API
    // ==========================================

    // ==========================================
    // SMART ITINERARY RECOMMENDATION API
    // ==========================================

    // ==========================================
    // SAVE SMART RECOMMENDATION
    // ==========================================

    // ==========================================
    // ADMIN DASHBOARD API
    // ==========================================

    // ==========================================
    // ADMIN MANAGEMENT API
    // ==========================================

    private JsonNode adminManagementRequest(
            String endpoint,
            String method,
            java.util.Map<String, Object> requestData,
            String accessToken
    ) throws IOException, InterruptedException {

        if (accessToken == null
                || !accessToken.matches("[a-f0-9]{64}")) {

            throw new ApiException(
                    401,
                    "Token autentikasi tidak valid."
            );
        }

        if (!java.util.Set.of(
                "admin_destinations.php",
                "admin_accommodations.php",
                "admin_transports.php",
                "admin_users.php"
        ).contains(endpoint)) {

            throw new IllegalArgumentException(
                    "Endpoint Admin tidak valid."
            );
        }

        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                .uri(URI.create(
                        BASE_URL + "api/" + endpoint
                ))
                .header("Accept", "application/json")
                .header(
                        "Authorization",
                        "Bearer " + accessToken
                )
                .timeout(Duration.ofSeconds(10));

        if ("GET".equals(method)) {

            builder.GET();

        } else {

            if (!java.util.Set.of(
                    "POST", "PUT", "DELETE"
            ).contains(method)
                    || requestData == null) {

                throw new IllegalArgumentException(
                        "Request Admin tidak valid."
                );
            }

            String json = objectMapper
                    .writeValueAsString(requestData);

            builder.header(
                    "Content-Type",
                    "application/json"
            );

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(json)
            );
        }

        HttpResponse<String> response = client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );

        JsonNode body = objectMapper.readTree(
                response.body()
        );

        int status = response.statusCode();

        if (status < 200
                || status >= 300
                || body == null
                || !"success".equals(
                        body.path("status").asText()
                )) {

            String message = body == null
                    ? "Respons server tidak valid."
                    : body.path("message").asText(
                            "Gagal memproses data Admin."
                    );

            throw new ApiException(status, message);
        }

        JsonNode data = body.path("data");

        if (!data.isObject()) {
            throw new IOException(
                    "Format respons Admin tidak valid."
            );
        }

        return data;
    }

    // ==========================================
    // ADMIN DESTINATIONS
    // ==========================================

    public JsonNode getAdminDestinations(
            String accessToken
    ) throws IOException, InterruptedException {

        return adminManagementRequest(
                "admin_destinations.php",
                "GET",
                null,
                accessToken
        );
    }

    public JsonNode createAdminDestination(
            int provinceId,
            String name,
            String location,
            String description,
            java.math.BigDecimal price,
            java.math.BigDecimal rating,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("province_id", provinceId);
        data.put("name", name);
        data.put("lokasi", location);
        data.put("deskripsi", description);
        data.put("harga", price.toPlainString());
        data.put("rating", rating.toPlainString());

        return adminManagementRequest(
                "admin_destinations.php",
                "POST",
                data,
                accessToken
        );
    }

    public JsonNode updateAdminDestination(
            int destinationId,
            int provinceId,
            String name,
            String location,
            String description,
            java.math.BigDecimal price,
            java.math.BigDecimal rating,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("destinasi_id", destinationId);
        data.put("province_id", provinceId);
        data.put("name", name);
        data.put("lokasi", location);
        data.put("deskripsi", description);
        data.put("harga", price.toPlainString());
        data.put("rating", rating.toPlainString());

        return adminManagementRequest(
                "admin_destinations.php",
                "PUT",
                data,
                accessToken
        );
    }

    public JsonNode deleteAdminDestination(
            int destinationId,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("destinasi_id", destinationId);

        return adminManagementRequest(
                "admin_destinations.php",
                "DELETE",
                data,
                accessToken
        );
    }

    public JsonNode getAdminDashboard(
            String accessToken
    ) throws IOException, InterruptedException {

        if (accessToken == null
                || !accessToken.matches("[a-f0-9]{64}")) {

            throw new ApiException(
                    401,
                    "Token autentikasi tidak valid."
            );
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        BASE_URL + "api/admin_dashboard.php"
                ))
                .header("Accept", "application/json")
                .header(
                        "Authorization",
                        "Bearer " + accessToken
                )
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        JsonNode body = objectMapper.readTree(
                response.body()
        );

        if (response.statusCode() != 200
                || body == null
                || !"success".equals(
                        body.path("status").asText()
                )) {

            String message = body == null
                    ? "Respons server tidak valid."
                    : body.path("message").asText(
                            "Gagal mengambil statistik Admin."
                    );

            throw new ApiException(
                    response.statusCode(),
                    message
            );
        }

        JsonNode data = body.path("data");

        if (!data.isObject()
                || !data.path("statistics").isObject()
                || !data.path("admin").isObject()) {

            throw new IOException(
                    "Format data dashboard Admin tidak valid."
            );
        }

        return data;
    }

    public JsonNode saveRecommendation(
            String title,
            JsonNode recommendation,
            String accessToken)
            throws IOException, InterruptedException {

        if (accessToken == null
                || !accessToken.matches("[a-f0-9]{64}")) {

            throw new ApiException(
                    401,
                    "Token autentikasi tidak valid."
            );
        }

        if (title == null || title.isBlank()
                || title.codePointCount(
                        0, title.length()) > 150) {

            throw new IOException(
                    "Judul itinerary tidak valid."
            );
        }

        if (recommendation == null
                || !recommendation.isObject()
                || !recommendation.path("within_budget")
                        .asBoolean(false)
                || !recommendation.path("days").isArray()) {

            throw new IOException(
                    "Buat rekomendasi terlebih dahulu."
            );
        }

        List<Integer> destinationIds =
                new ArrayList<>();

        for (JsonNode day :
                recommendation.path("days")) {

            int destinationId = day.path("destination")
                    .path("destinasi_id").asInt();

            if (destinationId <= 0) {

                throw new IOException(
                        "ID destinasi tidak valid."
                );
            }

            destinationIds.add(destinationId);
        }

        JsonNode accommodation =
                recommendation.path("accommodation");

        Integer accommodationId =
                accommodation.isObject()
                ? accommodation.path("accommodation_id")
                        .asInt()
                : null;

        int transportId =
                recommendation.path("transport")
                        .path("transport_id").asInt();

        Map<String, Object> expectedPlan =
                new java.util.HashMap<>();

        expectedPlan.put(
                "destination_ids", destinationIds
        );

        expectedPlan.put(
                "accommodation_id", accommodationId
        );

        expectedPlan.put(
                "transport_id", transportId
        );

        expectedPlan.put(
                "total_cost",
                recommendation.path("total_cost").asText()
        );

        Map<String, Object> payload =
                new java.util.HashMap<>();

        payload.put("title", title.strip());

        payload.put(
                "province_id",
                recommendation.path("province_id").asInt()
        );

        payload.put(
                "duration",
                recommendation.path("duration").asInt()
        );

        payload.put(
                "budget",
                new BigDecimal(
                        recommendation.path("budget")
                                .asText()
                ).longValueExact()
        );

        payload.put(
                "preference",
                recommendation.path("preference")
                        .asText("")
        );

        payload.put(
                "expected_plan", expectedPlan
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        BASE_URL
                        + "api/recommendation_save.php"
                ))
                .header("Accept", "application/json")
                .header(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                )
                .header(
                        "Authorization",
                        "Bearer " + accessToken
                )
                .timeout(Duration.ofSeconds(20))
                .POST(
                        HttpRequest.BodyPublishers.ofString(
                                objectMapper.writeValueAsString(
                                        payload
                                )
                        )
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        JsonNode root;

        try {

            root = objectMapper.readTree(
                    response.body()
            );

        } catch (Exception e) {

            throw new IOException(
                    "Respons penyimpanan tidak valid.",
                    e
            );
        }

        if (root == null || !root.isObject()) {

            throw new IOException(
                    "Respons penyimpanan tidak lengkap."
            );
        }

        if (response.statusCode() != 200
                && response.statusCode() != 201) {

            throw new ApiException(
                    response.statusCode(),
                    root.path("message").asText(
                            "Rekomendasi gagal disimpan."
                    )
            );
        }

        if (!"success".equals(
                root.path("status").asText())) {

            throw new IOException(
                    "Penyimpanan belum dapat dikonfirmasi."
            );
        }

        JsonNode data = root.path("data");

        if (!data.isObject()
                || data.path("itinerary_id").asInt() <= 0) {

            throw new IOException(
                    "ID itinerary hasil penyimpanan tidak valid."
            );
        }

        return data;
    }


    public JsonNode generateRecommendation(
            int provinceId,
            int duration,
            long budget,
            String preference,
            String accessToken)
            throws IOException, InterruptedException {

        if (accessToken == null
                || !accessToken.matches("[a-f0-9]{64}")) {

            throw new ApiException(
                    401,
                    "Token autentikasi tidak valid."
            );
        }

        if (provinceId <= 0
                || duration < 1
                || duration > 30
                || budget < 1
                || budget > 1000000000L) {

            throw new IllegalArgumentException(
                    "Provinsi, durasi, atau budget tidak valid."
            );
        }

        Map<String, Object> requestData =
                new java.util.HashMap<>();

        requestData.put("province_id", provinceId);
        requestData.put("duration", duration);
        requestData.put("budget", budget);

        if (preference != null) {
            requestData.put("preference", preference);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        BASE_URL + "api/recommendations.php"
                ))
                .header("Accept", "application/json")
                .header(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                )
                .header(
                        "Authorization",
                        "Bearer " + accessToken
                )
                .timeout(Duration.ofSeconds(15))
                .POST(
                        HttpRequest.BodyPublishers.ofString(
                                objectMapper.writeValueAsString(
                                        requestData
                                )
                        )
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        JsonNode root;

        try {

            root = objectMapper.readTree(response.body());

        } catch (Exception e) {

            if (response.statusCode() != 200) {

                throw new ApiException(
                        response.statusCode(),
                        "Request rekomendasi gagal."
                );
            }

            throw new IOException(
                    "Respons rekomendasi bukan JSON valid.",
                    e
            );
        }

        if (root == null || !root.isObject()) {

            throw new IOException(
                    "Format respons rekomendasi tidak valid."
            );
        }

        if (response.statusCode() != 200) {

            throw new ApiException(
                    response.statusCode(),
                    root.path("message").asText(
                            "Rekomendasi gagal dibuat."
                    )
            );
        }

        if (!"success".equals(
                root.path("status").asText())) {

            throw new IOException(
                    root.path("message").asText(
                            "Rekomendasi gagal dibuat."
                    )
            );
        }

        JsonNode data = root.path("data");

        if (!data.isObject()
                || !data.path("days").isArray()
                || data.path("days").size() != duration
                || !data.path("within_budget").asBoolean(false)) {

            throw new IOException(
                    "Data rekomendasi tidak lengkap atau tidak valid."
            );
        }

        return data;
    }


    public JsonNode getTravelerProfile(String accessToken)
            throws IOException, InterruptedException {

        return sendProfileRequest(
                "GET",
                null,
                accessToken
        ).path("data");
    }

    public JsonNode updateTravelerProfile(
            String name,
            String email,
            String preference,
            String accessToken)
            throws IOException, InterruptedException {

        Map<String, String> requestData = Map.of(
                "name", name,
                "email", email,
                "preference", preference == null ? "" : preference
        );

        return sendProfileRequest(
                "PUT",
                requestData,
                accessToken
        ).path("data");
    }

    public void changeTravelerPassword(
            String currentPassword,
            String newPassword,
            String confirmPassword,
            String accessToken)
            throws IOException, InterruptedException {

        Map<String, String> requestData = Map.of(
                "current_password", currentPassword,
                "new_password", newPassword,
                "confirm_password", confirmPassword
        );

        sendProfileRequest(
                "PATCH",
                requestData,
                accessToken
        );
    }

    private JsonNode sendProfileRequest(
            String method,
            Map<String, String> requestData,
            String accessToken)
            throws IOException, InterruptedException {

        if (accessToken == null
                || !accessToken.matches("[a-f0-9]{64}")) {

            throw new ApiException(
                    401,
                    "Token autentikasi tidak valid."
            );
        }

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(
                        BASE_URL + "api/traveler_profile.php"
                ))
                .header("Accept", "application/json")
                .header(
                        "Authorization",
                        "Bearer " + accessToken
                )
                .timeout(Duration.ofSeconds(10));

        if ("GET".equals(method)) {

            builder.GET();

        } else {

            builder.header(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(
                            objectMapper.writeValueAsString(requestData)
                    )
            );
        }

        HttpResponse<String> response = client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );

        JsonNode root;

        try {
            root = objectMapper.readTree(response.body());
        } catch (Exception e) {

            if (response.statusCode() != 200) {
                throw new ApiException(
                        response.statusCode(),
                        "Request profil gagal."
                );
            }

            throw new IOException(
                    "Respons profil bukan JSON yang valid.",
                    e
            );
        }

        if (root == null || !root.isObject()) {
            throw new IOException(
                    "Format respons profil tidak valid."
            );
        }

        if (response.statusCode() != 200) {

            throw new ApiException(
                    response.statusCode(),
                    root.path("message").asText(
                            "Request profil gagal."
                    )
            );
        }

        if (!"success".equals(
                root.path("status").asText())) {

            throw new IOException(
                    "Respons backend profil tidak valid."
            );
        }

        if (!"PATCH".equals(method)) {

            JsonNode data = root.path("data");

            if (!data.isObject()
                    || data.path("id").asInt() <= 0
                    || !"traveler".equals(
                            data.path("role").asText())
                    || !data.path("name").isTextual()
                    || !data.path("email").isTextual()) {

                throw new IOException(
                        "Data profil traveler tidak valid."
                );
            }
        }

        return root;
    }

    public static class ApiException extends IOException {
        private final int statusCode;

        public ApiException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }

        public int getStatusCode() {
            return statusCode;
        }
    }

    private JsonNode sendAuthenticatedRequest(
            String endpoint, String accessToken, boolean post)
            throws IOException, InterruptedException {
        if (accessToken == null || !accessToken.matches("[a-f0-9]{64}")) {
            throw new ApiException(401, "Token autentikasi tidak valid.");
        }
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .timeout(Duration.ofSeconds(10));
        if (post) {
            builder.POST(HttpRequest.BodyPublishers.noBody());
        } else {
            builder.GET();
        }
        HttpResponse<String> response = client.send(builder.build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 401) {
            throw new ApiException(401, "Sesi tidak valid atau telah kedaluwarsa.");
        }
        if (response.statusCode() == 403) {
            throw new ApiException(403, "Akses tidak diizinkan.");
        }
        if (response.statusCode() != 200) {
            throw new ApiException(response.statusCode(),
                    "Request gagal. HTTP " + response.statusCode());
        }
        JsonNode root;
        try {
            root = objectMapper.readTree(response.body());
        } catch (RuntimeException e) {
            throw new IOException("Respons backend bukan JSON yang valid.", e);
        }
        if (root == null || !root.isObject()
                || !"success".equals(root.path("status").asText())) {
            throw new IOException("Respons autentikasi backend tidak valid.");
        }
        return root;
    }

    // ==========================================
    // ITINERARY API
    // ==========================================

    public List<Itinerary> getItineraries(String accessToken)
            throws IOException, InterruptedException {
        JsonNode data = sendAuthenticatedRequest(
                "api/itineraries.php", accessToken, false).path("data");
        if (!data.isArray()) {
            throw new IOException("Format daftar itinerary tidak valid.");
        }
        List<Itinerary> items = new ArrayList<>();
        for (JsonNode item : data) {
            items.add(parseItinerary(item, false, false));
        }
        return items;
    }

    public Itinerary getItineraryById(int id, String accessToken)
            throws IOException, InterruptedException {
        if (id <= 0) {
            throw new IOException("ID itinerary tidak valid.");
        }
        JsonNode data = sendAuthenticatedRequest(
                "api/itineraries.php?id=" + id, accessToken, false).path("data");
        Itinerary item = parseItinerary(data, true, true);
        if (item.getItineraryId() != id) {
            throw new IOException("ID itinerary pada respons tidak sesuai.");
        }
        return item;
    }

    public Itinerary createItinerary(String title, int totalHari,
            String accessToken) throws IOException, InterruptedException {
        if (title == null || title.isBlank()) {
            throw new IOException("Judul itinerary wajib diisi.");
        }
        title = title.strip();
        if (title.codePointCount(0, title.length()) > 150) {
            throw new IOException("Judul maksimal 150 karakter.");
        }
        if (totalHari < 1 || totalHari > 30) {
            throw new IOException("Durasi perjalanan harus 1 sampai 30 hari.");
        }
        JsonNode root = sendAuthenticatedJsonPost("api/itineraries.php",
                accessToken, Map.of("title", title, "total_hari", totalHari), 201);
        return parseItinerary(root.path("data"), true, false);
    }

    private JsonNode sendAuthenticatedJsonPost(String endpoint,
            String accessToken, Map<String, Object> requestData, int expectedStatus)
            throws IOException, InterruptedException {
        if (accessToken == null || !accessToken.matches("[a-f0-9]{64}")) {
            throw new ApiException(401, "Token autentikasi tidak valid.");
        }
        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(requestData);
        } catch (RuntimeException e) {
            throw new IOException("Gagal membuat request JSON.", e);
        }
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());
        int status = response.statusCode();
        if (status == 401) {
            throw new ApiException(401, "Sesi tidak valid atau telah kedaluwarsa.");
        }
        if (status == 403) {
            throw new ApiException(403, "Akses tidak diizinkan.");
        }
        if (status != expectedStatus) {
            String message = "Request gagal. HTTP " + status;
            if (status == 400) {
                try {
                    JsonNode error = objectMapper.readTree(response.body());
                    String detail = getNullableText(error, "message");
                    if (detail != null && !detail.isBlank()) {
                        message = detail;
                    }
                } catch (RuntimeException ignored) {
                    // Gunakan pesan HTTP standar.
                }
            }
            throw new ApiException(status, message);
        }
        JsonNode root;
        try {
            root = objectMapper.readTree(response.body());
        } catch (RuntimeException e) {
            throw new IOException("Respons backend bukan JSON yang valid.", e);
        }
        if (root == null || !root.isObject()
                || !"success".equals(root.path("status").asText())) {
            throw new IOException("Respons pembuatan itinerary tidak valid.");
        }
        return root;
    }

    // ==========================================
    // ITINERARY V2 DESTINATION MANAGEMENT
    // ==========================================

    public BigDecimal addItineraryDestination(int dayId, int destinasiId,
            String accessToken) throws IOException, InterruptedException {
        return changeItineraryDestination(dayId, destinasiId, accessToken,
                "POST", 201);
    }

    public BigDecimal removeItineraryDestination(int dayId, int destinasiId,
            String accessToken) throws IOException, InterruptedException {
        return changeItineraryDestination(dayId, destinasiId, accessToken,
                "DELETE", 200);
    }

    private BigDecimal changeItineraryDestination(int dayId, int destinasiId,
            String accessToken, String method, int expectedStatus)
            throws IOException, InterruptedException {
        if (dayId <= 0 || destinasiId <= 0) {
            throw new IOException("ID hari atau destinasi tidak valid.");
        }
        if (accessToken == null || !accessToken.matches("[a-f0-9]{64}")) {
            throw new ApiException(401, "Token autentikasi tidak valid.");
        }
        String body = objectMapper.writeValueAsString(Map.of(
                "day_id", dayId, "destinasi_id", destinasiId));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "api/itinerary_destinations.php"))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .timeout(Duration.ofSeconds(10))
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString());
        int status = response.statusCode();
        if (status != expectedStatus) {
            String message = switch (status) {
                case 400 -> "Data permintaan tidak valid.";
                case 401 -> "Sesi tidak valid atau telah kedaluwarsa.";
                case 403 -> "Akses tidak diizinkan.";
                case 404 -> "Hari atau destinasi tidak ditemukan atau tidak dapat diakses.";
                case 409 -> "Destinasi sudah terdaftar atau terjadi konflik data.";
                default -> "Request gagal. HTTP " + status;
            };
            throw new ApiException(status, message);
        }
        try {
            JsonNode root = objectMapper.readTree(response.body());
            if (root == null || !root.isObject()
                    || !"success".equals(root.path("status").asText())) {
                throw new IOException("Respons perubahan destinasi tidak valid.");
            }
            JsonNode data = root.path("data");
            BigDecimal total = getNullableDecimal(data, "total_biaya");
            if (!data.isObject() || data.path("itinerary_id").asInt() <= 0
                    || data.path("day_id").asInt() != dayId
                    || data.path("destinasi_id").asInt() != destinasiId
                    || total == null || total.signum() < 0) {
                throw new IOException("Data respons perubahan destinasi tidak sesuai.");
            }
            return total;
        } catch (RuntimeException e) {
            throw new IOException("Gagal memproses respons perubahan destinasi.", e);
        }
    }

    // ITINERARY V3 - ACCOMMODATION MANAGEMENT
    public List<Accommodation> getAccommodations()
            throws IOException, InterruptedException {
        return getAccommodations(Map.of());
    }

    public List<Accommodation> getAccommodations(Map<String, String> filters)
            throws IOException, InterruptedException {
        JsonNode data = getResponseData("api/accommodations.php" + buildQueryString(filters));
        if (!data.isArray()) throw new IOException("Format katalog akomodasi tidak valid.");
        List<Accommodation> items = new ArrayList<>();
        for (JsonNode item : data) items.add(parseAccommodation(item));
        return items;
    }

    public Accommodation getAccommodationById(int id)
            throws IOException, InterruptedException {
        if (id <= 0) throw new IOException("ID akomodasi tidak valid.");
        Accommodation item = parseAccommodation(getResponseData("api/accommodations.php?id=" + id));
        if (item.getAccommodationId() != id) throw new IOException("ID akomodasi tidak sesuai.");
        return item;
    }

    private Accommodation parseAccommodation(JsonNode item) throws IOException {
        try {
            if (!item.isObject()) throw new IOException("Format akomodasi tidak valid.");
            int id = item.path("accommodation_id").asInt();
            Integer province = item.path("province_id").isNull() || item.path("province_id").isMissingNode()
                    ? null : item.path("province_id").asInt();
            String name = getNullableText(item, "name");
            String lokasi = getNullableText(item, "lokasi");
            BigDecimal price = getNullableDecimal(item, "harga_per_malam");
            BigDecimal rating = getNullableDecimal(item, "rating");
            String availability = item.path("status_ketersediaan").asText();
            if (id <= 0 || (province != null && province <= 0) || name == null || name.isBlank()
                    || lokasi == null || lokasi.isBlank() || price == null || price.signum() < 0
                    || rating == null || rating.signum() < 0 || rating.compareTo(BigDecimal.valueOf(5)) > 0
                    || !("0".equals(availability) || "1".equals(availability))) {
                throw new IOException("Data akomodasi tidak valid.");
            }
            return new Accommodation(id, province, name, lokasi, price, rating, Integer.parseInt(availability));
        } catch (RuntimeException e) {
            throw new IOException("Gagal memproses JSON akomodasi.", e);
        }
    }

    public BigDecimal setItineraryAccommodation(int dayId, int accommodationId,
            int jumlahMalam, String accessToken) throws IOException, InterruptedException {
        if (dayId <= 0 || accommodationId <= 0 || jumlahMalam < 1 || jumlahMalam > 29) {
            throw new IOException("ID atau jumlah malam tidak valid.");
        }
        return changeItineraryAccommodation(dayId, accommodationId, jumlahMalam, accessToken, false);
    }

    public BigDecimal removeItineraryAccommodation(int dayId, String accessToken)
            throws IOException, InterruptedException {
        if (dayId <= 0) throw new IOException("ID hari tidak valid.");
        return changeItineraryAccommodation(dayId, 0, 0, accessToken, true);
    }

    private BigDecimal changeItineraryAccommodation(int dayId, int accommodationId,
            int jumlahMalam, String accessToken, boolean remove) throws IOException, InterruptedException {
        if (accessToken == null || !accessToken.matches("[a-f0-9]{64}")) {
            throw new ApiException(401, "Token autentikasi tidak valid.");
        }
        Map<String, Object> payload = remove ? Map.of("day_id", dayId)
                : Map.of("day_id", dayId, "accommodation_id", accommodationId, "jumlah_malam", jumlahMalam);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "api/itinerary_accommodations.php"))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .timeout(Duration.ofSeconds(10))
                .method(remove ? "DELETE" : "POST", HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int status = response.statusCode();
        if (status != 200 && (remove || status != 201)) {
            String message = switch (status) {
                case 400 -> "Data permintaan tidak valid.";
                case 401 -> "Sesi tidak valid atau telah kedaluwarsa.";
                case 403 -> "Akses tidak diizinkan.";
                case 404 -> "Hari atau akomodasi tidak ditemukan atau tidak dapat diakses.";
                case 409 -> "Akomodasi tidak tersedia atau terjadi konflik jumlah malam.";
                default -> "Request gagal. HTTP " + status;
            };
            if (status == 400 || status == 409) {
                try {
                    String detail = getNullableText(objectMapper.readTree(response.body()), "message");
                    if (detail != null && !detail.isBlank()) message = detail;
                } catch (RuntimeException ignored) { }
            }
            throw new ApiException(status, message);
        }
        try {
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode data = root.path("data");
            String action = data.path("action").asText();
            BigDecimal total = getNullableDecimal(data, "total_biaya");
            BigDecimal cost = getNullableDecimal(data, "biaya_akomodasi");
            if (!"success".equals(root.path("status").asText()) || !data.isObject()
                    || data.path("itinerary_id").asInt() <= 0 || data.path("day_id").asInt() != dayId
                    || data.path("jumlah_malam").asInt(-1) != jumlahMalam
                    || total == null || total.signum() < 0 || cost == null || cost.signum() < 0) {
                throw new IOException("Respons perubahan akomodasi tidak sesuai.");
            }
            if (remove) {
                if (!"removed".equals(action) || !data.path("accommodation_id").isNull()
                        || !data.path("accommodation").isNull() || cost.signum() != 0) {
                    throw new IOException("Respons penghapusan akomodasi tidak valid.");
                }
            } else {
                Accommodation selected = parseAccommodation(data.path("accommodation"));
                boolean validAction = status == 201 ? "added".equals(action)
                        : List.of("updated", "replaced", "unchanged").contains(action);
                if (!validAction || data.path("accommodation_id").asInt() != accommodationId
                        || selected.getAccommodationId() != accommodationId
                        || selected.calculateTotalCost(jumlahMalam).compareTo(cost) != 0) {
                    throw new IOException("Respons penyimpanan akomodasi tidak valid.");
                }
            }
            return total;
        } catch (RuntimeException e) {
            throw new IOException("Gagal memproses respons perubahan akomodasi.", e);
        }
    }

    // ==========================================
    // ITINERARY V4 - TRANSPORTATION MANAGEMENT
    // ==========================================

    public List<Transport> getTransports()
            throws IOException, InterruptedException {
        return getTransports(Map.of());
    }

    public List<Transport> getTransports(Map<String, String> filters)
            throws IOException, InterruptedException {
        JsonNode data = getResponseData("api/transports.php" + buildQueryString(filters));
        if (!data.isArray()) throw new IOException("Format katalog transportasi tidak valid.");
        List<Transport> items = new ArrayList<>();
        for (JsonNode item : data) items.add(parseTransport(item));
        return items;
    }

    public Transport getTransportById(int id)
            throws IOException, InterruptedException {
        if (id <= 0) throw new IOException("ID transportasi tidak valid.");
        Transport item = parseTransport(getResponseData("api/transports.php?id=" + id));
        if (item.getTransportId() != id) throw new IOException("ID transportasi tidak sesuai.");
        return item;
    }

    private Transport parseTransport(JsonNode item) throws IOException {
        try {
            if (!item.isObject()) throw new IOException("Format transportasi tidak valid.");
            int id = item.path("transport_id").asInt();
            Integer province = item.path("province_id").isNull() || item.path("province_id").isMissingNode()
                    ? null : item.path("province_id").asInt();
            String jenis = getNullableText(item, "jenis");
            String provider = getNullableText(item, "provider");
            BigDecimal price = getNullableDecimal(item, "harga");
            if (id <= 0 || (province != null && province <= 0)
                    || jenis == null || jenis.isBlank() || provider == null || provider.isBlank()
                    || price == null || price.signum() < 0) {
                throw new IOException("Data transportasi tidak valid.");
            }
            return new Transport(id, province, jenis, provider, price);
        } catch (RuntimeException e) {
            throw new IOException("Gagal memproses JSON transportasi.", e);
        }
    }

    public BigDecimal addItineraryTransport(int dayId, int transportId, String accessToken)
            throws IOException, InterruptedException {
        return changeItineraryTransport(dayId, transportId, accessToken, "POST", 201);
    }

    public BigDecimal removeItineraryTransport(int dayId, int transportId, String accessToken)
            throws IOException, InterruptedException {
        return changeItineraryTransport(dayId, transportId, accessToken, "DELETE", 200);
    }

    private BigDecimal changeItineraryTransport(int dayId, int transportId,
            String accessToken, String method, int expectedStatus)
            throws IOException, InterruptedException {
        if (dayId <= 0 || transportId <= 0) {
            throw new IOException("ID hari atau transportasi tidak valid.");
        }
        if (accessToken == null || !accessToken.matches("[a-f0-9]{64}")) {
            throw new ApiException(401, "Token autentikasi tidak valid.");
        }
        String body = objectMapper.writeValueAsString(Map.of(
                "day_id", dayId, "transport_id", transportId));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "api/itinerary_transports.php"))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .timeout(Duration.ofSeconds(10))
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int status = response.statusCode();
        if (status != expectedStatus) {
            String message = switch (status) {
                case 400 -> "Data permintaan tidak valid.";
                case 401 -> "Sesi tidak valid atau telah kedaluwarsa.";
                case 403 -> "Akses tidak diizinkan.";
                case 404 -> "Hari atau transportasi tidak ditemukan atau tidak dapat diakses.";
                case 409 -> "Transportasi sudah terdaftar atau terjadi konflik data.";
                default -> "Request gagal. HTTP " + status;
            };
            throw new ApiException(status, message);
        }
        try {
            JsonNode root = objectMapper.readTree(response.body());
            if (root == null || !root.isObject() || !"success".equals(root.path("status").asText())) {
                throw new IOException("Respons perubahan transportasi tidak valid.");
            }
            JsonNode data = root.path("data");
            BigDecimal total = getNullableDecimal(data, "total_biaya");
            if (!data.isObject() || data.path("itinerary_id").asInt() <= 0
                    || data.path("day_id").asInt() != dayId
                    || data.path("transport_id").asInt() != transportId
                    || total == null || total.signum() < 0) {
                throw new IOException("Data respons perubahan transportasi tidak sesuai.");
            }
            if ("POST".equals(method)) {
                Transport selected = parseTransport(data.path("transport"));
                BigDecimal cost = getNullableDecimal(data, "biaya_transportasi");
                if (!"added".equals(data.path("action").asText())
                        || selected.getTransportId() != transportId || cost == null
                        || cost.compareTo(selected.getHarga()) != 0) {
                    throw new IOException("Respons penambahan transportasi tidak valid.");
                }
            }
            return total;
        } catch (RuntimeException e) {
            throw new IOException("Gagal memproses respons perubahan transportasi.", e);
        }
    }

    // ==========================================
    // ITINERARY V5 - DAILY TRAVEL NOTES
    // ==========================================

    public static final int MAX_NOTE_LENGTH = 2000;

    public String saveItineraryNote(int dayId, String note, String accessToken)
            throws IOException, InterruptedException {
        if (note == null || note.isBlank()) {
            throw new IOException("Catatan perjalanan wajib diisi.");
        }
        note = note.strip();
        if (note.codePointCount(0, note.length()) > MAX_NOTE_LENGTH) {
            throw new IOException("Catatan maksimal 2000 karakter.");
        }
        return changeItineraryNote(dayId, note, accessToken, false);
    }

    public String removeItineraryNote(int dayId, String accessToken)
            throws IOException, InterruptedException {
        return changeItineraryNote(dayId, null, accessToken, true);
    }

    private String changeItineraryNote(int dayId, String note,
            String accessToken, boolean remove)
            throws IOException, InterruptedException {
        if (dayId <= 0) throw new IOException("ID hari tidak valid.");
        if (accessToken == null || !accessToken.matches("[a-f0-9]{64}")) {
            throw new ApiException(401, "Token autentikasi tidak valid.");
        }
        Map<String, Object> payload = remove ? Map.of("day_id", dayId)
                : Map.of("day_id", dayId, "catatan", note);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "api/itinerary_notes.php"))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Authorization", "Bearer " + accessToken)
                .timeout(Duration.ofSeconds(10))
                .method(remove ? "DELETE" : "POST", HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(payload), StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        int status = response.statusCode();
        if (status != 200 && (remove || status != 201)) {
            String message = switch (status) {
                case 400 -> "Catatan atau ID hari tidak valid.";
                case 401 -> "Sesi tidak valid atau telah kedaluwarsa.";
                case 403 -> "Akses tidak diizinkan.";
                case 404 -> "Hari atau catatan tidak ditemukan atau tidak dapat diakses.";
                default -> "Request gagal. HTTP " + status;
            };
            throw new ApiException(status, message);
        }
        try {
            JsonNode root = objectMapper.readTree(response.body());
            if (root == null || !root.isObject()
                    || !"success".equals(root.path("status").asText())) {
                throw new IOException("Respons perubahan catatan tidak valid.");
            }
            JsonNode data = root.path("data");
            String action = data.path("action").asText();
            BigDecimal total = getNullableDecimal(data, "total_biaya");
            int length = data.path("note_length").asInt(-1);
            if (!data.isObject() || data.path("itinerary_id").asInt() <= 0
                    || data.path("day_id").asInt() != dayId
                    || data.path("hari_ke").asInt() <= 0
                    || total == null || total.signum() < 0) {
                throw new IOException("Data respons perubahan catatan tidak sesuai.");
            }
            if (remove) {
                if (!"removed".equals(action) || !data.path("catatan").isNull()
                        || length != 0) {
                    throw new IOException("Respons penghapusan catatan tidak valid.");
                }
            } else {
                boolean validAction = status == 201 ? "added".equals(action)
                        : List.of("updated", "unchanged").contains(action);
                if (!validAction || !data.path("catatan").isTextual()
                        || !note.equals(data.path("catatan").asText())
                        || length != note.codePointCount(0, note.length())) {
                    throw new IOException("Respons penyimpanan catatan tidak valid.");
                }
            }
            return action;
        } catch (RuntimeException e) {
            throw new IOException("Gagal memproses respons perubahan catatan.", e);
        }
    }

    // ==========================================
    // ITINERARY V6 - BUDGET MANAGEMENT
    // ==========================================

    public static final BigDecimal MAX_BUDGET =
            new BigDecimal("9999999999999.99");

    public BudgetSummary getBudgetSummary(
            int itineraryId,
            String accessToken
    ) throws IOException, InterruptedException {

        if (itineraryId <= 0) {
            throw new IOException(
                    "ID itinerary tidak valid."
            );
        }

        JsonNode root = sendAuthenticatedRequest(
                "api/itinerary_budgets.php?id=" + itineraryId,
                accessToken,
                false
        );

        return parseBudgetSummary(
                root.path("data"),
                itineraryId
        );
    }

    public BudgetSummary setItineraryBudget(
            int itineraryId,
            BigDecimal budget,
            String accessToken
    ) throws IOException, InterruptedException {

        if (budget == null
                || budget.signum() < 0
                || budget.compareTo(MAX_BUDGET) > 0
                || budget.stripTrailingZeros().scale() > 2) {

            throw new IOException(
                    "Nominal anggaran tidak valid."
            );
        }

        BigDecimal normalized = budget.setScale(
                2,
                java.math.RoundingMode.UNNECESSARY
        );

        return changeItineraryBudget(
                itineraryId,
                normalized,
                accessToken,
                false
        );
    }

    public BudgetSummary removeItineraryBudget(
            int itineraryId,
            String accessToken
    ) throws IOException, InterruptedException {

        return changeItineraryBudget(
                itineraryId,
                null,
                accessToken,
                true
        );
    }

    private BudgetSummary changeItineraryBudget(
            int itineraryId,
            BigDecimal budget,
            String accessToken,
            boolean remove
    ) throws IOException, InterruptedException {

        if (itineraryId <= 0) {
            throw new IOException(
                    "ID itinerary tidak valid."
            );
        }

        if (accessToken == null
                || !accessToken.matches("[a-f0-9]{64}")) {

            throw new ApiException(
                    401,
                    "Token autentikasi tidak valid."
            );
        }

        Map<String, Object> payload = remove
                ? Map.of(
                        "itinerary_id", itineraryId
                )
                : Map.of(
                        "itinerary_id", itineraryId,
                        "budget", budget.toPlainString()
                );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        BASE_URL + "api/itinerary_budgets.php"
                ))
                .header("Accept", "application/json")
                .header(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                )
                .header(
                        "Authorization",
                        "Bearer " + accessToken
                )
                .timeout(Duration.ofSeconds(10))
                .method(
                        remove ? "DELETE" : "POST",
                        HttpRequest.BodyPublishers.ofString(
                                objectMapper.writeValueAsString(payload),
                                StandardCharsets.UTF_8
                        )
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                )
        );

        int status = response.statusCode();

        if (status != 200 && (remove || status != 201)) {

            String message = switch (status) {

                case 400 ->
                    "Nominal anggaran atau permintaan tidak valid.";

                case 401 ->
                    "Sesi tidak valid atau telah kedaluwarsa.";

                case 403 ->
                    "Akses tidak diizinkan.";

                case 404 ->
                    "Itinerary tidak ditemukan atau tidak dapat diakses.";

                default ->
                    "Request gagal. HTTP " + status;
            };

            if (status == 400) {
                try {
                    String detail = getNullableText(
                            objectMapper.readTree(response.body()),
                            "message"
                    );

                    if (detail != null && !detail.isBlank()) {
                        message = detail;
                    }

                } catch (RuntimeException ignored) {
                    // Gunakan pesan standar.
                }
            }

            throw new ApiException(status, message);
        }

        try {

            JsonNode root = objectMapper.readTree(
                    response.body()
            );

            if (root == null || !root.isObject()
                    || !"success".equals(
                            root.path("status").asText()
                    )) {

                throw new IOException(
                        "Respons perubahan anggaran tidak valid."
                );
            }

            JsonNode data = root.path("data");

            BudgetSummary summary = parseBudgetSummary(
                    data,
                    itineraryId
            );

            String action = data.path("action").asText();

            if (remove) {

                if (!List.of("removed", "unchanged").contains(action)
                        || summary.hasBudget()
                        || summary.getBudget().signum() != 0) {

                    throw new IOException(
                            "Respons penghapusan anggaran tidak sesuai."
                    );
                }

            } else {

                boolean validAction = status == 201
                        ? "added".equals(action)
                        : List.of(
                                "updated",
                                "unchanged",
                                "removed"
                        ).contains(action);

                if (!validAction
                        || summary.getBudget().compareTo(budget) != 0
                        || ("removed".equals(action) && summary.hasBudget())
                        || (("added".equals(action) || "updated".equals(action))
                            && !summary.hasBudget())) {

                    throw new IOException(
                            "Respons penyimpanan anggaran tidak sesuai."
                    );
                }
            }

            return summary;

        } catch (RuntimeException e) {

            throw new IOException(
                    "Gagal memproses respons perubahan anggaran.",
                    e
            );
        }
    }

    private BudgetSummary parseBudgetSummary(
            JsonNode data,
            int expectedItineraryId
    ) throws IOException {

        if (data == null || !data.isObject()) {

            throw new IOException(
                    "Format ringkasan anggaran tidak valid."
            );
        }

        try {

            BudgetSummary summary = new BudgetSummary();

            summary.setItineraryId(
                    data.path("itinerary_id").asInt()
            );

            summary.setTravelerId(
                    data.path("traveler_id").asInt()
            );

            summary.setTitle(
                    getNullableText(data, "title")
            );

            summary.setTotalHari(
                    data.path("total_hari").asInt()
            );

            summary.setBudget(
                    getNullableDecimal(data, "budget")
            );

            summary.setTotalBiaya(
                    getNullableDecimal(data, "total_biaya")
            );

            summary.setRemainingBudget(
                    getNullableDecimal(data, "remaining_budget")
            );

            summary.setOverBudgetAmount(
                    getNullableDecimal(data, "over_budget_amount")
            );

            summary.setUsagePercentage(
                    getNullableDecimal(data, "usage_percentage")
            );

            summary.setBudgetStatus(
                    getNullableText(data, "budget_status")
            );

            JsonNode hasBudgetNode = data.path("has_budget");

            if (!hasBudgetNode.isBoolean()) {

                throw new IOException(
                        "Indikator anggaran tidak valid."
                );
            }

            summary.setHasBudget(
                    hasBudgetNode.asBoolean()
            );

            BigDecimal budget = summary.getBudget();
            BigDecimal cost = summary.getTotalBiaya();
            BigDecimal remaining = summary.getRemainingBudget();
            BigDecimal over = summary.getOverBudgetAmount();
            BigDecimal usage = summary.getUsagePercentage();

            if (summary.getItineraryId() != expectedItineraryId
                    || summary.getTravelerId() <= 0
                    || summary.getTitle() == null
                    || summary.getTitle().isBlank()
                    || summary.getTotalHari() < 1
                    || summary.getTotalHari() > 30
                    || budget == null
                    || budget.signum() < 0
                    || budget.compareTo(MAX_BUDGET) > 0
                    || budget.stripTrailingZeros().scale() > 2
                    || cost == null
                    || cost.signum() < 0
                    || cost.compareTo(MAX_BUDGET) > 0
                    || cost.stripTrailingZeros().scale() > 2
                    || over == null
                    || over.signum() < 0
                    || summary.getBudgetStatus() == null) {

                throw new IOException(
                        "Data ringkasan anggaran tidak valid."
                );
            }

            if (summary.hasBudget() != (budget.signum() > 0)) {

                throw new IOException(
                        "Indikator anggaran tidak konsisten."
                );
            }

            if (budget.signum() == 0) {

                if (!summary.isBudgetNotSet()
                        || !data.path("remaining_budget").isNull()
                        || !data.path("usage_percentage").isNull()
                        || remaining != null
                        || usage != null
                        || over.signum() != 0) {

                    throw new IOException(
                            "Status anggaran kosong tidak konsisten."
                    );
                }

            } else {

                BigDecimal expectedRemaining =
                        budget.subtract(cost);

                BigDecimal expectedOver =
                        cost.subtract(budget)
                                .max(BigDecimal.ZERO);

                BigDecimal expectedUsage =
                        cost.multiply(BigDecimal.valueOf(100))
                                .divide(
                                        budget,
                                        2,
                                        java.math.RoundingMode.HALF_UP
                                );

                String expectedStatus =
                        expectedRemaining.signum() < 0
                        ? BudgetSummary.OVER_BUDGET
                        : expectedRemaining.signum() == 0
                        ? BudgetSummary.EXACT_BUDGET
                        : BudgetSummary.WITHIN_BUDGET;

                // PHP calculates the percentage using floating point.
                // Allow a small tolerance for extreme decimal values.
                BigDecimal usageTolerance =
                        expectedUsage.abs()
                                .multiply(new BigDecimal("0.000000000000001"))
                                .max(new BigDecimal("0.01"));

                if (remaining == null
                        || remaining.compareTo(expectedRemaining) != 0
                        || over.compareTo(expectedOver) != 0
                        || usage == null
                        || usage.signum() < 0
                        || usage.subtract(expectedUsage).abs()
                                .compareTo(usageTolerance) > 0
                        || !expectedStatus.equals(
                                summary.getBudgetStatus()
                        )) {

                    throw new IOException(
                            "Perhitungan ringkasan anggaran tidak konsisten."
                    );
                }
            }

            return summary;

        } catch (RuntimeException e) {

            throw new IOException(
                    "Gagal memproses JSON ringkasan anggaran.",
                    e
            );
        }
    }

    private Itinerary parseItinerary(JsonNode item, boolean requireDays, boolean requireDestinations)
            throws IOException {
        if (!item.isObject()) {
            throw new IOException("Format data itinerary tidak valid.");
        }
        try {
            Itinerary itinerary = new Itinerary();
            itinerary.setItineraryId(item.path("itinerary_id").asInt());
            itinerary.setTravelerId(item.path("traveler_id").asInt());
            itinerary.setTitle(getNullableText(item, "title"));
            itinerary.setTotalHari(item.path("total_hari").asInt());
            BigDecimal cost = getNullableDecimal(item, "total_biaya");
            if (itinerary.getItineraryId() <= 0 || itinerary.getTravelerId() <= 0
                    || itinerary.getTitle() == null || itinerary.getTitle().isBlank()
                    || itinerary.getTotalHari() < 1 || itinerary.getTotalHari() > 30
                    || cost == null || cost.signum() < 0) {
                throw new IOException("Data itinerary tidak valid.");
            }
            itinerary.setTotalBiaya(cost);
            JsonNode days = item.path("days");
            if (days.isArray()) {
                int expectedDay = 1;
                for (JsonNode day : days) {
                    ItineraryDay parsed = parseItineraryDay(day, requireDestinations);
                    if (parsed.getItineraryId() != itinerary.getItineraryId()
                            || parsed.getHariKe() != expectedDay++) {
                        throw new IOException("Urutan atau pemilik rincian hari tidak sesuai.");
                    }
                    itinerary.addDay(parsed);
                }
                if (itinerary.getDayCount() != itinerary.getTotalHari()) {
                    throw new IOException("Jumlah rincian hari tidak sesuai durasi.");
                }
            } else if (requireDays || !days.isMissingNode()) {
                throw new IOException("Rincian hari itinerary tidak tersedia atau tidak valid.");
            }
            return itinerary;
        } catch (RuntimeException e) {
            throw new IOException("Gagal memproses JSON itinerary.", e);
        }
    }

    private ItineraryDay parseItineraryDay(JsonNode item, boolean requireDestinations) throws IOException {
        if (!item.isObject()) {
            throw new IOException("Format rincian hari tidak valid.");
        }
        ItineraryDay day = new ItineraryDay();
        day.setDayId(item.path("day_id").asInt());
        day.setItineraryId(item.path("itinerary_id").asInt());
        day.setHariKe(item.path("hari_ke").asInt());
        day.setCatatan(getNullableText(item, "catatan"));
        day.setJumlahMalam(item.path("jumlah_malam").asInt());
        JsonNode accommodation = item.path("accommodation_id");
        day.setAccommodationId(accommodation.isNull() || accommodation.isMissingNode()
                ? null : accommodation.asInt());
        if (day.getDayId() <= 0 || day.getItineraryId() <= 0 || day.getHariKe() <= 0
                || day.getJumlahMalam() < 0
                || (day.getAccommodationId() != null && day.getAccommodationId() <= 0)
                || (!day.hasAccommodation() && day.getJumlahMalam() != 0)) {
            throw new IOException("Data rincian hari tidak valid.");
        }
        // V3: detail akomodasi harus konsisten dengan ID dan jumlah malam.
        JsonNode accommodationDetail = item.path("accommodation");
        if (day.hasAccommodation()) {
            if (day.getJumlahMalam() < 1 || day.getJumlahMalam() > 29) {
                throw new IOException("Jumlah malam akomodasi tidak valid.");
            }
            if (accommodationDetail.isObject()) {
                Accommodation parsed = parseAccommodation(accommodationDetail);
                if (parsed.getAccommodationId() != day.getAccommodationId()) {
                    throw new IOException("ID detail akomodasi tidak sesuai.");
                }
                day.setAccommodation(parsed);
            } else if (requireDestinations || !accommodationDetail.isMissingNode()) {
                throw new IOException("Detail akomodasi tidak tersedia.");
            }
        } else if (!accommodationDetail.isNull()
                && (requireDestinations || !accommodationDetail.isMissingNode())) {
            throw new IOException("Detail akomodasi tidak konsisten.");
        }
        JsonNode destinations = item.path("destinations");
        if (!destinations.isMissingNode() || requireDestinations) {
            if (!destinations.isArray()) {
                throw new IOException("Daftar destinasi harian tidak valid.");
            }
            for (JsonNode node : destinations) {
                Destination destination = parseDestination(node);
                if (destination.getHarga() == null || destination.getHarga().signum() < 0
                        || day.containsDestination(destination.getDestinasiId())) {
                    throw new IOException("Data destinasi harian tidak valid.");
                }
                day.addDestination(destination);
            }
        }
        // V4: detail itinerary wajib memuat daftar transportasi, termasuk array kosong.
        // Respons pembuatan itinerary boleh belum memuat daftar tersebut.
        JsonNode transports = item.path("transports");
        if (!transports.isMissingNode() || requireDestinations) {
            if (!transports.isArray()) {
                throw new IOException("Daftar transportasi harian tidak valid.");
            }
            for (JsonNode node : transports) {
                Transport transport = parseTransport(node);
                if (day.containsTransport(transport.getTransportId())) {
                    throw new IOException("Duplikasi transportasi harian.");
                }
                day.addTransport(transport);
            }
        }
        return day;
    }

    // ==========================================
    // PARSE USER RESPONSE
    // ==========================================

    private User parseUserResponse(JsonNode root)
            throws IOException {

        JsonNode data = root.path("data");

        if (!data.isObject()) {

            throw new IOException(
                    "Format data pengguna tidak valid."
            );
        }

        User user = new User();

        user.setId(
                data.path("id").asInt()
        );

        user.setName(
                data.path("name").asText()
        );

        user.setEmail(
                data.path("email").asText()
        );

        user.setRole(
                data.path("role").asText()
        );

        user.setAccountType(
                data.path("account_type").isNull()
                || data.path("account_type").isMissingNode()
                ? null
                : data.path("account_type").asText()
        );

        user.setAdminLevel(
                data.path("admin_level").isNull()
                || data.path("admin_level").isMissingNode()
                ? null
                : data.path("admin_level").asInt()
        );

        if (user.getId() <= 0
                || user.getName().isBlank()
                || user.getEmail().isBlank()
                || (!user.isTraveler() && !user.isAdmin())) {

            throw new IOException(
                    "Profil pengguna tidak valid."
            );
        }

        return user;
    }

    // ==========================================
    // HTTP GET REQUEST
    // ==========================================

    private String sendGetRequest(String endpoint)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() == 200) {

            return response.body();
        }

        String message = "HTTP Error: "
                + response.statusCode();

        try {

            JsonNode root = objectMapper.readTree(
                    response.body()
            );

            if (root != null && root.isObject()) {

                String backendMessage =
                        root.path("message").asText();

                if (!backendMessage.isBlank()) {
                    message = backendMessage;
                }
            }

        } catch (RuntimeException ignored) {
            // Gunakan pesan HTTP jika respons bukan JSON
        }

        throw new IOException(message);
    }

    // ==========================================
    // HTTP POST REQUEST
    // ==========================================

    private JsonNode sendPostRequest(
            String endpoint,
            Map<String, String> requestData,
            int expectedStatus)
            throws IOException, InterruptedException {

        String jsonBody;

        try {

            jsonBody = objectMapper.writeValueAsString(
                    requestData
            );

        } catch (RuntimeException e) {

            throw new IOException(
                    "Gagal membuat request JSON.",
                    e
            );
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(
                        HttpRequest.BodyPublishers.ofString(
                                jsonBody
                        )
                )
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        JsonNode root;

        try {

            root = objectMapper.readTree(
                    response.body()
            );

        } catch (RuntimeException e) {

            throw new IOException(
                    "Respons backend bukan JSON yang valid.",
                    e
            );
        }

        if (root == null || !root.isObject()) {

            throw new IOException(
                    "Format respons backend tidak valid."
            );
        }

        if (response.statusCode() != expectedStatus
                || !"success".equals(
                        root.path("status").asText())) {

            String message = root.path("message").asText();

            if (message.isBlank()) {

                message = "Request gagal. HTTP "
                        + response.statusCode();
            }

            throw new IOException(message);
        }

        return root;
    }

    public String manageItinerary(int id, String title, int days,
            String token, boolean remove) throws IOException, InterruptedException {
        if (id <= 0) throw new IOException("ID itinerary tidak valid.");
        if (token == null || !token.matches("[a-f0-9]{64}"))
            throw new ApiException(401, "Sesi tidak valid.");
        Map<String, Object> payload = remove ? Map.of("itinerary_id", id)
                : Map.of("itinerary_id", id, "title", title, "total_hari", days);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "api/itinerary_management.php"))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Authorization", "Bearer " + token)
                .timeout(Duration.ofSeconds(10))
                .method(remove ? "DELETE" : "PUT", HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(payload), StandardCharsets.UTF_8)).build();
        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        int status = response.statusCode();
        if (status != 200) {
            String message = "Permintaan gagal. HTTP " + status;
            if (status == 400 || status == 409 || status == 404) {
                try {
                    String detail = getNullableText(objectMapper.readTree(response.body()), "message");
                    if (detail != null && !detail.isBlank()) message = detail;
                } catch (RuntimeException ignored) { }
            }
            throw new ApiException(status, message);
        }
        JsonNode root = objectMapper.readTree(response.body());
        JsonNode data = root.path("data");
        String action = data.path("action").asText();
        if (!"success".equals(root.path("status").asText()) || data.path("itinerary_id").asInt() != id
                || (remove ? !"deleted".equals(action) : !("updated".equals(action) || "unchanged".equals(action))))
            throw new IOException("Respons pengelolaan itinerary tidak valid.");
        return action;
    }


    public JsonNode getAdminAccommodations(
            String accessToken
    ) throws IOException, InterruptedException {

        return adminManagementRequest(
                "admin_accommodations.php",
                "GET",
                null,
                accessToken
        );
    }

    public JsonNode createAdminAccommodation(
            int provinceId,
            String name,
            String location,
            int availability,
            java.math.BigDecimal price,
            java.math.BigDecimal rating,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("province_id", provinceId);
        data.put("name", name);
        data.put("lokasi", location);
        data.put("status_ketersediaan", availability);
        data.put("harga_per_malam", price.toPlainString());
        data.put("rating", rating.toPlainString());

        return adminManagementRequest(
                "admin_accommodations.php",
                "POST",
                data,
                accessToken
        );
    }

    public JsonNode updateAdminAccommodation(
            int accommodationId,
            int provinceId,
            String name,
            String location,
            int availability,
            java.math.BigDecimal price,
            java.math.BigDecimal rating,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("accommodation_id", accommodationId);
        data.put("province_id", provinceId);
        data.put("name", name);
        data.put("lokasi", location);
        data.put("status_ketersediaan", availability);
        data.put("harga_per_malam", price.toPlainString());
        data.put("rating", rating.toPlainString());

        return adminManagementRequest(
                "admin_accommodations.php",
                "PUT",
                data,
                accessToken
        );
    }

    public JsonNode deleteAdminAccommodation(
            int accommodationId,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("accommodation_id", accommodationId);

        return adminManagementRequest(
                "admin_accommodations.php",
                "DELETE",
                data,
                accessToken
        );
    }


    public JsonNode getAdminTransports(
            String accessToken
    ) throws IOException, InterruptedException {

        return adminManagementRequest(
                "admin_transports.php",
                "GET",
                null,
                accessToken
        );
    }

    public JsonNode createAdminTransport(
            int provinceId,
            String type,
            String provider,
            java.math.BigDecimal price,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("province_id", provinceId);
        data.put("jenis", type);
        data.put("provider", provider);
        data.put("harga", price.toPlainString());

        return adminManagementRequest(
                "admin_transports.php",
                "POST",
                data,
                accessToken
        );
    }

    public JsonNode updateAdminTransport(
            int transportId,
            int provinceId,
            String type,
            String provider,
            java.math.BigDecimal price,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("transport_id", transportId);
        data.put("province_id", provinceId);
        data.put("jenis", type);
        data.put("provider", provider);
        data.put("harga", price.toPlainString());

        return adminManagementRequest(
                "admin_transports.php",
                "PUT",
                data,
                accessToken
        );
    }

    public JsonNode deleteAdminTransport(
            int transportId,
            String accessToken
    ) throws IOException, InterruptedException {

        java.util.Map<String, Object> data =
                new java.util.LinkedHashMap<>();

        data.put("transport_id", transportId);

        return adminManagementRequest(
                "admin_transports.php",
                "DELETE",
                data,
                accessToken
        );
    }


    public JsonNode getAdminUsers(
            String accessToken
    ) throws IOException, InterruptedException {

        return adminManagementRequest(
                "admin_users.php",
                "GET",
                null,
                accessToken
        );
    }

}
