package com.apexclient.protocol.rest;

import com.apexclient.protocol.model.TimingBreakdown;
import okhttp3.Call;
import okhttp3.Connection;
import okhttp3.EventListener;
import okhttp3.Handshake;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.List;

@Component
public class RestTimingEventListener extends EventListener {

    private final ThreadLocal<TimingBreakdown> currentTiming = new ThreadLocal<>();
    private final ThreadLocal<Long> callStart = new ThreadLocal<>();
    private final ThreadLocal<Long> dnsStart = new ThreadLocal<>();
    private final ThreadLocal<Long> connectStart = new ThreadLocal<>();
    private final ThreadLocal<Long> tlsStart = new ThreadLocal<>();
    private final ThreadLocal<Long> requestBodyStart = new ThreadLocal<>();
    private final ThreadLocal<Long> responseHeadersStart = new ThreadLocal<>();
    private final ThreadLocal<Long> responseBodyStart = new ThreadLocal<>();

    public TimingBreakdown getLastTiming() {
        return currentTiming.get();
    }

    @Override
    public void callStart(@NotNull Call call) {
        long now = System.nanoTime();
        callStart.set(now);
        currentTiming.set(new TimingBreakdown());
    }

    @Override
    public void dnsStart(@NotNull Call call, @NotNull String domainName) {
        dnsStart.set(System.nanoTime());
        if (currentTiming.get() != null) {
            currentTiming.get().setDnsStartMs(toMs(dnsStart.get() - (callStart.get() != null ? callStart.get() : dnsStart.get())));
        }
    }

    @Override
    public void dnsEnd(@NotNull Call call, @NotNull String domainName, @NotNull List<InetAddress> inetAddressList) {
        Long start = dnsStart.get();
        TimingBreakdown timing = currentTiming.get();
        if (start != null && timing != null) {
            timing.setDnsMs(toMs(System.nanoTime() - start));
        }
    }

    @Override
    public void connectStart(@NotNull Call call, @NotNull InetSocketAddress inetSocketAddress, @NotNull java.net.Proxy proxy) {
        connectStart.set(System.nanoTime());
    }

    @Override
    public void connectEnd(@NotNull Call call, @NotNull InetSocketAddress inetSocketAddress, @NotNull java.net.Proxy proxy, Protocol protocol) {
        Long start = connectStart.get();
        TimingBreakdown timing = currentTiming.get();
        if (start != null && timing != null) {
            timing.setTcpMs(toMs(System.nanoTime() - start));
        }
    }

    @Override
    public void secureConnectStart(@NotNull Call call) {
        tlsStart.set(System.nanoTime());
    }

    @Override
    public void secureConnectEnd(@NotNull Call call, Handshake handshake) {
        Long start = tlsStart.get();
        TimingBreakdown timing = currentTiming.get();
        if (start != null && timing != null) {
            timing.setTlsMs(toMs(System.nanoTime() - start));
        }
        if (handshake != null && timing != null) {
            timing.setTlsVersion(handshake.tlsVersion() != null ? handshake.tlsVersion().javaName() : "N/A");
            timing.setTlsCipher(handshake.cipherSuite() != null ? handshake.cipherSuite().javaName() : "N/A");
            timing.setTlsCertificates(handshake.peerCertificates() != null ? handshake.peerCertificates().size() : 0);
        }
    }

    @Override
    public void requestHeadersStart(@NotNull Call call) {
        // Headers sent — TTFB count starts after full request is sent
    }

    @Override
    public void requestBodyStart(@NotNull Call call) {
        requestBodyStart.set(System.nanoTime());
    }

    @Override
    public void requestBodyEnd(@NotNull Call call, long byteCount) {
        TimingBreakdown timing = currentTiming.get();
        Long reqBodyStart = requestBodyStart.get();
        if (timing != null && reqBodyStart != null) {
            timing.setRequestSendMs(toMs(System.nanoTime() - reqBodyStart));
        }
        // Mark the start of waiting for response (TTFB)
        responseHeadersStart.set(System.nanoTime());
    }

    @Override
    public void responseHeadersStart(@NotNull Call call) {
        // For tracking purposes
    }

    @Override
    public void responseHeadersEnd(@NotNull Call call, @NotNull Response response) {
        TimingBreakdown timing = currentTiming.get();
        Long start = responseHeadersStart.get();
        if (timing != null && start != null) {
            timing.setTtfbMs(toMs(System.nanoTime() - start));
        }
        responseBodyStart.set(System.nanoTime());
    }

    @Override
    public void responseBodyEnd(@NotNull Call call, long byteCount) {
        TimingBreakdown timing = currentTiming.get();
        Long start = responseBodyStart.get();
        if (timing != null && start != null) {
            timing.setContentTransferMs(toMs(System.nanoTime() - start));
        }
    }

    @Override
    public void callEnd(@NotNull Call call) {
        Long start = callStart.get();
        TimingBreakdown timing = currentTiming.get();
        if (timing != null && start != null) {
            timing.setTotalMs(toMs(System.nanoTime() - start));
        }
    }

    @Override
    public void callFailed(@NotNull Call call, @NotNull IOException ioe) {
        Long start = callStart.get();
        TimingBreakdown timing = currentTiming.get();
        if (timing != null && start != null) {
            timing.setTotalMs(toMs(System.nanoTime() - start));
        }
    }

    private long toMs(long nanos) {
        return Math.max(0, nanos / 1_000_000);
    }
}
