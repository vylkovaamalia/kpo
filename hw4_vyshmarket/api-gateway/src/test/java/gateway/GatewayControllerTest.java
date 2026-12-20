package gateway;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GatewayControllerTest {
    private static final String USER = "X-User-Id";
    private static final String ID = UUID.randomUUID().toString();
    private HttpServer orders;
    private HttpServer payments;
    private MockMvc mvc;

    @BeforeEach
    void start() throws IOException {
        orders = server("/orders");
        payments = server("/accounts");
        mvc = MockMvcBuilders.standaloneSetup(new GatewayController(url(orders), url(payments))).build();
    }

    private String url(HttpServer server) {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private HttpServer server(String prefix) throws IOException {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext(prefix, exchange -> {
            String path = exchange.getRequestURI().getPath();
            String user = exchange.getRequestHeaders().getFirst(USER);
            int code = exchange.getRequestMethod().equals("GET") ? 200 : 201;
            if (path.endsWith("top-up")) code = 200;
            if ("missing".equals(user)) code = 404;
            if (path.equals("/orders") && code == 201) {
                exchange.getResponseHeaders().set("Location", "/orders/" + ID);
            }
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] data = (user + path + body).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(code, data.length);
            exchange.getResponseBody().write(data);
            exchange.close();
        });
        server.start();
        return server;
    }

    @AfterEach
    void stop() {
        orders.stop(0);
        payments.stop(0);
    }

    @Test
    void accountsRoutes() throws Exception {
        mvc.perform(post("/accounts").header(USER, "a")).andExpect(status().isCreated())
                .andExpect(content().string("a/accounts"));
        String json = "{\"amount\":100}";
        mvc.perform(post("/accounts/top-up").header(USER, "a").contentType("application/json").content(json))
                .andExpect(status().isOk()).andExpect(content().string("a/accounts/top-up" + json));
        mvc.perform(get("/accounts/balance").header(USER, "a"))
                .andExpect(status().isOk()).andExpect(content().string("a/accounts/balance"));
    }

    @Test
    void ordersRoutes() throws Exception {
        String json = "{\"amount\":100,\"description\":\"Book\"}";
        mvc.perform(post("/orders").header(USER, "b").contentType("application/json").content(json))
                .andExpect(status().isCreated()).andExpect(header().string("Location", "/orders/" + ID))
                .andExpect(content().string("b/orders" + json));
        mvc.perform(get("/orders").header(USER, "b")).andExpect(content().string("b/orders"));
        mvc.perform(get("/orders/" + ID).header(USER, "b"))
                .andExpect(content().string("b/orders/" + ID));
    }

    @Test
    void preservesError() throws Exception {
        mvc.perform(get("/accounts/balance").header(USER, "missing"))
                .andExpect(status().isNotFound()).andExpect(content().string("missing/accounts/balance"));
    }

    @Test
    void requiresUser() throws Exception {
        mvc.perform(get("/orders")).andExpect(status().isBadRequest());
    }
}
