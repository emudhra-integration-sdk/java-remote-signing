package com.emudhra.RDSA;

import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.net.ssl.X509TrustManager;

 final class DummyTrustManager implements X509TrustManager {

    public DummyTrustManager() {
    }

    public boolean isClientTrusted(X509Certificate cert[]) {
        return true;
    }

    public boolean isServerTrusted(X509Certificate cert[]) {
        return true;
    }

    @Override
    public X509Certificate[] getAcceptedIssuers() {
        return new X509Certificate[0];
    }

    @Override
    public void checkClientTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {

    }

    @Override
    public void checkServerTrusted(X509Certificate[] arg0, String arg1) throws CertificateException {

    }

}
