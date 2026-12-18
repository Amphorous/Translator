package org.hoyo.translator.loading;

import org.apache.hc.client5.http.DnsResolver;
import org.apache.hc.client5.http.SystemDefaultDnsResolver;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.util.Timeout;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Downloads a file over HTTP. A host like raw.githubusercontent.com has several
 * addresses, and one of them can be unreachable from a given network. Java's own
 * HttpClient only tries the first address it is given, so one dead address failed
 * the whole download. Apache's client moves on to the next address instead.
 */
@Component
public class AssetDownloader {

    // Applies to each address in turn, so a dead one costs seconds, not a download.
    private static final Timeout CONNECT_TIMEOUT = Timeout.ofSeconds(3);
    // Longest silence allowed while waiting for data, not a limit on the whole download.
    private static final Timeout READ_TIMEOUT = Timeout.ofSeconds(60);

    private final CloseableHttpClient httpClient;

    public AssetDownloader() {
        this(SystemDefaultDnsResolver.INSTANCE, CONNECT_TIMEOUT);
    }

    AssetDownloader(DnsResolver dnsResolver, Timeout connectTimeout) {
        this.httpClient = HttpClients.custom()
                .setUserAgent("Mozilla/5.0")
                .setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                        .setDnsResolver(dnsResolver)
                        .setDefaultConnectionConfig(ConnectionConfig.custom()
                                .setConnectTimeout(connectTimeout)
                                .setSocketTimeout(READ_TIMEOUT)
                                .build())
                        .build())
                .build();
    }

    public byte[] download(String url) throws IOException {
        return httpClient.execute(new HttpGet(url), response -> {
            if (response.getCode() / 100 != 2) {
                throw new IOException("HTTP " + response.getCode() + " from " + url);
            }
            return EntityUtils.toByteArray(response.getEntity());
        });
    }
}
