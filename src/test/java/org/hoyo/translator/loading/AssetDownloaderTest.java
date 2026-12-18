package org.hoyo.translator.loading;

import com.sun.net.httpserver.HttpServer;
import org.apache.hc.client5.http.impl.InMemoryDnsResolver;
import org.apache.hc.core5.util.Timeout;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AssetDownloaderTest {

    private static final String HOST = "assets.test";
    // Reserved for documentation (RFC 5737): nothing ever answers here.
    private static final String DEAD_ADDRESS = "192.0.2.1";
    private static final String LIVE_ADDRESS = "127.0.0.1";

    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(LIVE_ADDRESS, 0), 0);
        respond("/file.json", 200, "{\"name\":\"θ\"}");
        respond("/limited", 403, "rate limited");
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void usesTheNextAddressWhenTheFirstOneIsDead() throws IOException {
        byte[] body = downloaderFor(DEAD_ADDRESS, LIVE_ADDRESS).download(url("/file.json"));

        assertThat(new String(body, StandardCharsets.UTF_8)).isEqualTo("{\"name\":\"θ\"}");
    }

    @Test
    void failsWhenEveryAddressIsDead() {
        assertThatThrownBy(() -> downloaderFor(DEAD_ADDRESS).download(url("/file.json")))
                .isInstanceOf(IOException.class);
    }

    @Test
    void reportsTheStatusAndUrlWhenTheServerRefuses() {
        assertThatThrownBy(() -> downloaderFor(LIVE_ADDRESS).download(url("/limited")))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("HTTP 403")
                .hasMessageContaining(url("/limited"));
    }

    private AssetDownloader downloaderFor(String... addresses) throws IOException {
        InetAddress[] resolved = new InetAddress[addresses.length];
        for (int i = 0; i < addresses.length; i++) {
            resolved[i] = InetAddress.getByName(addresses[i]);
        }
        InMemoryDnsResolver dns = new InMemoryDnsResolver();
        dns.add(HOST, resolved);
        return new AssetDownloader(dns, Timeout.ofMilliseconds(500));
    }

    private String url(String path) {
        return "http://" + HOST + ":" + server.getAddress().getPort() + path;
    }

    private void respond(String path, int status, String body) {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        server.createContext(path, exchange -> {
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
    }
}
