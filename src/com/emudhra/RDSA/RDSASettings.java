/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.emudhra.RDSA;

import java.util.logging.Logger;

/**
 *
 * @author 21032
 */
public final class RDSASettings {

    private static final Logger LOGGER = RDSALoggerFactory.getLogger(RDSASettings.class);
    static String clientId;
    static boolean validLicence;
    static String validationError;
    static String RDSAURL;
    static boolean isProxyRequired;
    static int proxyPort;
    static String proxyIP;
    static String proxyUserName;
    static String proxyPassword;
    private static boolean isProxyRequireAuth;
    private static boolean normalFeature;
    private static boolean embossFeature;
    private static boolean customFeature;
    private static boolean searchLocationFeature;
    private static boolean advancedFeature;


    public static String getClientId() {
        return clientId;
    }

    protected static void setClientId(String clientId) {
        RDSASettings.clientId = clientId;
    }

    public static boolean isValidLicence() {
        return validLicence;
    }

    private static void setValidLicence(boolean validLicence) {
        RDSASettings.validLicence = validLicence;
    }

    public static String getValidationError() {
        return validationError;
    }

    protected static void setValidationError(String validationError) {
        RDSASettings.validationError = validationError;
    }

    public static String getRDSAURL() {
        return RDSAURL;
    }

    public static boolean isNormalFeature() {
        return normalFeature;
    }

    public static boolean isEmbossFeature() {
        return embossFeature;
    }

    public static boolean isCustomFeature() {
        return customFeature;
    }

    public static boolean isSearchLocationFeature() {
        return searchLocationFeature;
    }

    public static boolean isAdvancedFeature() {
        return advancedFeature;
    }

    protected static void setRDSAURL(String RDSAURL) {
        RDSASettings.RDSAURL = RDSAURL;
    }

    public static boolean isIsProxyRequired() {
        return isProxyRequired;
    }

    public static void setIsProxyRequired(boolean isProxyRequired) {
        RDSASettings.isProxyRequired = isProxyRequired;
    }

    public static int getProxyPort() {
        return proxyPort;
    }

    public static void setProxyPort(int proxyPort) {
        RDSASettings.proxyPort = proxyPort;
    }

    public static String getProxyIP() {
        return proxyIP;
    }

    public static void setProxyIP(String proxyIP) {
        RDSASettings.proxyIP = proxyIP;
    }

    public static String getProxyUserName() {
        return proxyUserName;
    }

    public static void setProxyUserName(String proxyUserName) {
        RDSASettings.proxyUserName = proxyUserName;
    }

    public static String getProxyPassword() {
        return proxyPassword;
    }

    public static void setProxyPassword(String proxyPassword) {
        RDSASettings.proxyPassword = proxyPassword;
    }

    public static boolean isIsProxyRequireAuth() {
        return isProxyRequireAuth;
    }

    public static void setIsProxyRequireAuth(boolean isProxyRequireAuth) {
        RDSASettings.isProxyRequireAuth = isProxyRequireAuth;
    }

    /**
     * Configures the SDK with the values that were previously read from the
     * license file. The licensing mechanism has been removed, so the caller
     * supplies these values directly via the {@link RemoteSigning} constructor.
     *
     * @param clientId the client identifier sent in the SignDocReq XML
     * @param rdsaUrl  the eSign API endpoint the request is posted to
     */
    static void configure(String clientId, String rdsaUrl) {
        if (RDSAUtility.isNullOrWhitespace(clientId)) {
            setValidLicence(false);
            validationError = "ClientID is mandatory";
            return;
        }
        if (RDSAUtility.isNullOrWhitespace(rdsaUrl)) {
            setValidLicence(false);
            validationError = "RDSA URL is mandatory";
            return;
        }
        RDSASettings.clientId = clientId;
        RDSASettings.RDSAURL = rdsaUrl;
        // All features are available now that licensing has been removed.
        normalFeature = true;
        embossFeature = true;
        customFeature = true;
        searchLocationFeature = true;
        advancedFeature = true;
        validationError = "";
        setValidLicence(true);
        LOGGER.info("RDSASettings configured. ClientID:" + clientId + " URL:" + rdsaUrl);
    }
}
