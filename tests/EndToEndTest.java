package registration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end tests through the real HTTP interface (POST /add, /drop, GET /student).
 * Each test starts the web app on a free port with freshly loaded seed data.
 */
public class EndToEndTest {

    private HttpClient client;
    private String base;

    @BeforeEach
    void startServer() throws Exception {
        int port;
        try (ServerSocket s = new ServerSocket(0)) {
            port = s.getLocalPort();
        }
        new WebApp(DataLoader.load(Paths.get("data"))).start(port);
        base = "http://localhost:" + port;
        client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
    }

    /** POSTs a form and returns the 303 Location header. */
    private String post(String path, String studentId, String sectionId) throws IOException, InterruptedException {
        String body = "id=" + studentId + "&section=" + URLEncoder.encode(sectionId, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(303, resp.statusCode());
        return resp.headers().firstValue("Location").orElse("");
    }

    private String get(String path) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + path)).GET().build();
        return client.send(req, HttpResponse.BodyHandlers.ofString()).body();
    }

    private static String message(String location) {
        int i = location.indexOf("msg=");
        return i < 0 ? "" : URLDecoder.decode(location.substring(i + 4), StandardCharsets.UTF_8);
    }

    @Test @DisplayName("TC-E2E-01 R1.1: Sara builds a legal schedule of exactly 18 credits through the web interface")
    void saraReachesEighteenCreditsThroughTheInterface() throws Exception {
        String[] sections = {"IS1476-01", "IS1372-01", "IS1489-01", "IS1337-01", "IS1382-01", "IS1478-01"};
        String last = "";
        for (String s : sections) {
            last = post("/add", "440102", s);
        }
        assertTrue(last.contains("status=ok"));
    }

    @Test @DisplayName("TC-E2E-02 R4.2: touching sections IS1382-01 and IS1341-01 are accepted through the interface")
    void touchingSectionsAcceptedThroughTheInterface() throws Exception {
        post("/add", "440102", "IS1382-01");
        assertTrue(post("/add", "440102", "IS1341-01").contains("status=ok"));
    }

    @Test @DisplayName("TC-E2E-03 N1: a refusal shown to the student says which requirement was not met")
    void refusalMessageInInterfaceIsSpecific() throws Exception {
        String msg = message(post("/add", "440105", "IS1474-01"));
        assertFalse(msg.equals("Registration failed."));
    }

    @Test @DisplayName("TC-E2E-04 N1: a prerequisite refusal in the interface names the missing course")
    void prerequisiteRefusalInInterfaceNamesCourse() throws Exception {
        assertTrue(message(post("/add", "440105", "IS1474-01")).contains("IS1220"));
    }

    @Test @DisplayName("TC-E2E-05 R3.3: dropping through the interface updates the seat count shown to students")
    void dropUpdatesSeatsShownInPage() throws Exception {
        post("/add", "440102", "IS1476-02");
        post("/drop", "440102", "IS1476-02");
        assertTrue(get("/student?id=440104").contains("1 of 30"));
    }

    @Test @DisplayName("TC-E2E-06 N2: a registration attempt is answered within two seconds")
    void registrationRespondsWithinTwoSeconds() throws Exception {
        long t0 = System.nanoTime();
        post("/add", "440102", "IS1476-01");
        assertTrue((System.nanoTime() - t0) / 1_000_000 < 2000);
    }

    @Test @DisplayName("TC-E2E-07 R1: the schedule page shows the correct credit limit for a warning student")
    void pageShowsWarningLimitForWarningStudent() throws Exception {
        assertTrue(get("/student?id=440103").contains("limit this term: 12"));
    }
}
