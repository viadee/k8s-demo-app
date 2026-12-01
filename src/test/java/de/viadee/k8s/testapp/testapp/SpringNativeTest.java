package de.viadee.k8s.testapp.testapp;

import de.viadee.k8s.testapp.K8sDemoApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = {K8sDemoApplication.class})
@AutoConfigureRestTestClient
public class SpringNativeTest {

    @LocalServerPort
    private int port;

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private SpringTemplateEngine templateEngine;

    @Test
    void mainPageAndAllResourcesAvailable() {
        // Load main page
        String baseUrl = "http://localhost:" + port + "/";
        String html = restTestClient.get().uri(baseUrl).exchange()
                .expectStatus().is2xxSuccessful().expectBody(String.class).returnResult().getResponseBody();
        assertThat(html).isNotNull();
        Set<String> resourcePaths = new HashSet<>();

        // Extract CSS links
        Pattern cssPattern = Pattern.compile("<link[^>]*rel=[\"']stylesheet[\"'][^>]*href=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
        Matcher cssMatcher = cssPattern.matcher(html);
        while (cssMatcher.find()) {
            resourcePaths.add(cssMatcher.group(1));
        }

        // Extract JS scripts
        Pattern jsPattern = Pattern.compile("<script[^>]*src=[\"']([^\"']+\\.js)[\"'][^>]*>", Pattern.CASE_INSENSITIVE);
        Matcher jsMatcher = jsPattern.matcher(html);
        while (jsMatcher.find()) {
            resourcePaths.add(jsMatcher.group(1));
        }

        assertThat(resourcePaths).isNotEmpty()
                .as("There should be at least one resource linked in the main page");

        assertThat(resourcePaths).anyMatch(resourcePath -> resourcePath.endsWith("/css/bootstrap.min.css"));
        assertThat(resourcePaths).anyMatch(resourcePath -> resourcePath.endsWith("/js/bootstrap.min.js"));
        // Print resource paths to the console
        System.out.println("Found resource paths:");
        for (String path : resourcePaths) {
            System.out.println(" - " + path);
        }

        // Check resources
        for (String path : resourcePaths) {
            restTestClient.get().uri(baseUrl + path).exchange().expectStatus().is2xxSuccessful();

        }
    }

    @Test
    void envPageAvailable() {
        // Load main page
        String baseUrl = "http://localhost:" + port + "/env";
        String html = restTestClient.get().uri(baseUrl).exchange()
                .expectStatus().is2xxSuccessful().expectBody(String.class).returnResult().getResponseBody();
        assertThat(html).isNotNull();
    }

    @Test
    @DisabledInNativeImage
    void welcomeAllowsHtmlButOtherValuesAreEscaped() {
        MockServletContext servletContext = new MockServletContext();
        var application = JakartaServletWebApplication.buildApplication(servletContext);
        WebContext context = new WebContext(application.buildExchange(
                new MockHttpServletRequest(servletContext), new MockHttpServletResponse()));
        context.setVariable("welcome_text", "<strong>Welcome</strong>");
        context.setVariable("hostname", "<script>host</script>");
        context.setVariable("counter_value", "1");
        context.setVariable("counter_created", "now");
        context.setVariable("jdbc_url", "<script>db</script>");
        context.setVariable("profiles", "<script>profile</script>");
        String html = templateEngine.process("k8s_index", context);
        assertThat(html).contains("<strong>Welcome</strong>")
                .contains("&lt;script&gt;host&lt;/script&gt;")
                .contains("&lt;script&gt;db&lt;/script&gt;")
                .contains("&lt;script&gt;profile&lt;/script&gt;");
    }
}