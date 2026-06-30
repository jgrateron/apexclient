package com.apexclient.protocol.model;

/**
 * Granular timing breakdown for an HTTP request.
 * All values are in milliseconds.
 */
public class TimingBreakdown {

    private long dnsStartMs;
    private long dnsMs;
    private long tcpMs;
    private long tlsMs;
    private long requestSendMs;
    private long ttfbMs;
    private long contentTransferMs;
    private long totalMs;

    // TLS metadata (populated for HTTPS connections)
    private String tlsVersion;
    private String tlsCipher;
    private int tlsCertificates;

    public long getDnsStartMs() { return dnsStartMs; }
    public void setDnsStartMs(long dnsStartMs) { this.dnsStartMs = dnsStartMs; }

    public long getDnsMs() { return dnsMs; }
    public void setDnsMs(long dnsMs) { this.dnsMs = dnsMs; }

    public long getTcpMs() { return tcpMs; }
    public void setTcpMs(long tcpMs) { this.tcpMs = tcpMs; }

    public long getTlsMs() { return tlsMs; }
    public void setTlsMs(long tlsMs) { this.tlsMs = tlsMs; }

    public long getRequestSendMs() { return requestSendMs; }
    public void setRequestSendMs(long requestSendMs) { this.requestSendMs = requestSendMs; }

    public long getTtfbMs() { return ttfbMs; }
    public void setTtfbMs(long ttfbMs) { this.ttfbMs = ttfbMs; }

    public long getContentTransferMs() { return contentTransferMs; }
    public void setContentTransferMs(long contentTransferMs) { this.contentTransferMs = contentTransferMs; }

    public long getTotalMs() { return totalMs; }
    public void setTotalMs(long totalMs) { this.totalMs = totalMs; }

    public String getTlsVersion() { return tlsVersion; }
    public void setTlsVersion(String tlsVersion) { this.tlsVersion = tlsVersion; }

    public String getTlsCipher() { return tlsCipher; }
    public void setTlsCipher(String tlsCipher) { this.tlsCipher = tlsCipher; }

    public int getTlsCertificates() { return tlsCertificates; }
    public void setTlsCertificates(int tlsCertificates) { this.tlsCertificates = tlsCertificates; }
}
