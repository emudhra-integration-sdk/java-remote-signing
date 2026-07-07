/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.emudhra.RDSA;

import com.emudhra.RDSA.Enums.AppearanceType;
import com.emudhra.RDSA.Enums.Coordinates;
import com.emudhra.RDSA.Enums.Page;
import com.google.gson.annotations.SerializedName;

/**
 *
 * @author 21032
 */
public class RDSAInput {

    @SerializedName("docBase64")
    protected String docBase64;
    @SerializedName("pdfPassword")
    protected String pdfPassword;
    @SerializedName("certifiedByBar")
    public boolean certifiedByBar= false;
    @SerializedName("searchString")
    protected ContentSearch contentSearch;
    @SerializedName("signedBy")
    protected String signedBy;
    @SerializedName("location")
    protected String location;
    @SerializedName("reason")
    protected String reason;
    @SerializedName("appearanceType")
    protected AppearanceType appearanceType;
    @SerializedName("pageTobeSigned")
    protected Page pageTobeSigned;
    @SerializedName("coordinates")
    protected Coordinates coordinates;
    @SerializedName("pageNumbers")
    protected String pageNumbers;
    @SerializedName("pageLevelCoordinates")
    protected String pageLevelCoordinates;
    @SerializedName("signatureImage")
    protected String signatureImage;
    @SerializedName("isBorderRequired")
    protected boolean isBorderRequired;
    @SerializedName("oneLiner")
    protected String oneLiner;
    @SerializedName("customContent")
    protected String customContent;
    @SerializedName("signatureFontSize")
    protected int signatureFontSize;
    @SerializedName("advanceSignature")
    protected AdvanceSignature advanceSignature;
    @SerializedName("customStyle")
    protected CustomStyle customStyle;
    @SerializedName("tickRequired")
    protected boolean tickRequired;
    @SerializedName("coloredGraphicInputs")
    protected ColoredGraphicInputs coloredGraphicInputs;
    

    protected RDSAInput(String docBase64) {
        this.docBase64 = docBase64;
    }

    public RDSAInput(String docBase64, Page pageToBeSigned, Coordinates coordinates, String signatureImage) {
        this(docBase64, "", "", "", "", pageToBeSigned, coordinates, "", "", AppearanceType.SignatureImage, signatureImage, false, "");
    }

    public RDSAInput(String docBase64, Coordinates coordinates, String pageNumbers, String signatureImage) {
        this(docBase64, "", "", "", "", Page.SPECIFY, coordinates, pageNumbers, "", AppearanceType.SignatureImage, signatureImage, false, "");
    }

    public RDSAInput(String docBase64, String pageLevelCoordinates, String signatureImage) {
        this(docBase64, "", "", "", "", Page.PAGE_LEVEL, Coordinates.Top_Left, "", pageLevelCoordinates, AppearanceType.SignatureImage, signatureImage, false, "");
    }

    public RDSAInput(String docBase64, String oneLiner, Page pageToBeSigned, Coordinates coordinates, boolean isBorderRequired) {
        this(docBase64, "", "", "", oneLiner, pageToBeSigned, coordinates, "", "", AppearanceType.OneLiner, "", isBorderRequired, "", 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, String oneLiner, Page pageToBeSigned, Coordinates coordinates, boolean isBorderRequired, int signatureFontSize) {
        this(docBase64, "", "", "", oneLiner, pageToBeSigned, coordinates, "", "", AppearanceType.OneLiner, "", isBorderRequired, "", signatureFontSize, null, null, null, null);
    }

    public RDSAInput(String docBase64, Page pageToBeSigned, Coordinates coordinates, boolean isBorderRequired, String customContent) {
        this(docBase64, "", "", "", "", pageToBeSigned, coordinates, "", "", AppearanceType.CustomContent, "", isBorderRequired, customContent, 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, Page pageToBeSigned, Coordinates coordinates, boolean isBorderRequired, String customContent, int signatureFontSize) {
        this(docBase64, "", "", "", "", pageToBeSigned, coordinates, "", "", AppearanceType.CustomContent, "", isBorderRequired, customContent, signatureFontSize, null, null, null, null);
    }

    public RDSAInput(String docBase64, String oneLiner, Coordinates coordinates, String pageNumbers, boolean isBorderRequired) {
        this(docBase64, "", "", "", oneLiner, Page.SPECIFY, coordinates, pageNumbers, "", AppearanceType.OneLiner, "", isBorderRequired, "", 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, String oneLiner, Coordinates coordinates, String pageNumbers, boolean isBorderRequired, int signatureFontSize) {
        this(docBase64, "", "", "", oneLiner, Page.SPECIFY, coordinates, pageNumbers, "", AppearanceType.OneLiner, "", isBorderRequired, "", signatureFontSize, null, null, null, null);
    }

    public RDSAInput(String docBase64, Coordinates coordinates, String pageNumbers, boolean isBorderRequired, String customContent) {
        this(docBase64, "", "", "", "", Page.SPECIFY, coordinates, pageNumbers, "", AppearanceType.CustomContent, "", isBorderRequired, customContent, 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, Coordinates coordinates, String pageNumbers, boolean isBorderRequired, String customContent, int signatureFontSize) {
        this(docBase64, "", "", "", "", Page.SPECIFY, coordinates, pageNumbers, "", AppearanceType.CustomContent, "", isBorderRequired, customContent, signatureFontSize, null, null, null, null);
    }

    public RDSAInput(String docBase64, String oneLiner, String pageLevelCoordinates, boolean isBorderRequired) {
        this(docBase64, "", "", "", oneLiner, Page.PAGE_LEVEL, Coordinates.Top_Left, "", pageLevelCoordinates, AppearanceType.OneLiner, "", isBorderRequired, "", 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, String oneLiner, String pageLevelCoordinates, boolean isBorderRequired, int signatureFontSize) {
        this(docBase64, "", "", "", oneLiner, Page.PAGE_LEVEL, Coordinates.Top_Left, "", pageLevelCoordinates, AppearanceType.OneLiner, "", isBorderRequired, "", signatureFontSize, null, null, null, null);
    }

    public RDSAInput(String docBase64, String pageLevelCoordinates, boolean isBorderRequired, String customContent) {
        this(docBase64, "", "", "", "", Page.PAGE_LEVEL, Coordinates.Top_Left, "", pageLevelCoordinates, AppearanceType.CustomContent, "", isBorderRequired, customContent, 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, String pageLevelCoordinates, boolean isBorderRequired, String customContent, int signatureFontSize) {
        this(docBase64, "", "", "", "", Page.PAGE_LEVEL, Coordinates.Top_Left, "", pageLevelCoordinates, AppearanceType.CustomContent, "", isBorderRequired, customContent, signatureFontSize, null, null, null, null);
    }

    public RDSAInput(String docBase64, String signedBy, String reason, String location, Page pageToBeSigned, Coordinates coordinates, boolean isBorderRequired) {
        this(docBase64, location, reason, signedBy, "", pageToBeSigned, coordinates, "", "", AppearanceType.Standard, "", isBorderRequired, "", 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, String signedBy, String reason, String location, Page pageToBeSigned, Coordinates coordinates, boolean isBorderRequired, int signatureFontSize) {
        this(docBase64, location, reason, signedBy, "", pageToBeSigned, coordinates, "", "", AppearanceType.Standard, "", isBorderRequired, "", signatureFontSize, null, null, null, null);
    }

    public RDSAInput(String docBase64, String signedBy, String reason, String location, Coordinates coordinates, String pageNumbers, boolean isBorderRequired) {
        this(docBase64, location, reason, signedBy, "", Page.SPECIFY, coordinates, pageNumbers, "", AppearanceType.Standard, "", isBorderRequired, "", 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, String signedBy, String reason, String location, Coordinates coordinates, String pageNumbers, boolean isBorderRequired, int signatureFontSize) {
        this(docBase64, location, reason, signedBy, "", Page.SPECIFY, coordinates, pageNumbers, "", AppearanceType.Standard, "", isBorderRequired, "", signatureFontSize, null, null, null, null);
    }

    public RDSAInput(String docBase64, String signedBy, String reason, String location, String pageLevelCoordinates, boolean isBorderRequired) {
        this(docBase64, location, reason, signedBy, "", Page.PAGE_LEVEL, Coordinates.Top_Left, "", pageLevelCoordinates, AppearanceType.Standard, "", isBorderRequired, "", 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, String signedBy, String reason, String location, String pageLevelCoordinates, boolean isBorderRequired, int signatureFontSize) {
        this(docBase64, location, reason, signedBy, "", Page.PAGE_LEVEL, Coordinates.Top_Left, "", pageLevelCoordinates, AppearanceType.Standard, "", isBorderRequired, "", signatureFontSize, null, null, null, null);
    }

    private RDSAInput(String docBase64, String signedBy, String reason, String location, String oneLiner, Page pageTobeSigned, Coordinates coordinates, String pageNumbers, String pageLevelCoordinates, AppearanceType appearanceType, String signatureImage, boolean isBorderRequired, String customContent) {
        this(docBase64, signedBy, reason, location, oneLiner, pageTobeSigned, coordinates, pageNumbers, pageLevelCoordinates, appearanceType, signatureImage, isBorderRequired, customContent, 8, null, null, null, null);
    }

    public RDSAInput(String docBase64, String signedBy, String reason, String location, AppearanceType appearanceType, String signatureImage, boolean isBorderRequired, String customContent, ContentSearch searchString) {
        this(docBase64, signedBy, reason, location, "", Page.PAGE_LEVEL, Coordinates.Top_Left, "", "", appearanceType, signatureImage, isBorderRequired, customContent, 8, searchString, null, null, null);
    }

    public RDSAInput(String docBase64, String signedBy, String reason, String location, String oneLiner, Page pageTobeSigned, Coordinates coordinates, String pageNumbers, String pageLevelCoordinates, AppearanceType appearanceType, String signatureImage, boolean isBorderRequired, String customContent, CustomStyle customStyle, int signatureFontSize, ContentSearch contentSearch, AdvanceSignature advanceSignature) {
        this(docBase64, signedBy, reason, location, oneLiner, pageTobeSigned, coordinates, pageNumbers, pageLevelCoordinates, appearanceType, signatureImage, isBorderRequired, customContent, signatureFontSize, contentSearch, advanceSignature, null, customStyle);
    }

    private RDSAInput(String docBase64, String signedBy, String reason, String location, String oneLiner, Page pageTobeSigned, Coordinates coordinates, String pageNumbers, String pageLevelCoordinates, AppearanceType appearanceType, String signatureImage, boolean isBorderRequired, String customContent, int signatureFontSize, ContentSearch contentSearch, AdvanceSignature advanceSignature, ColoredGraphicInputs coloredGraphicInputs, CustomStyle customStyle) {
        this.coordinates = coordinates;
        this.docBase64 = docBase64;
        this.location = location;
        this.pageTobeSigned = pageTobeSigned;
        this.pageLevelCoordinates = pageLevelCoordinates;
        this.pageNumbers = pageNumbers;
        this.reason = reason;
        this.signedBy = signedBy;
        this.appearanceType = appearanceType;
        this.signatureImage = signatureImage;
        this.isBorderRequired = isBorderRequired;
        this.oneLiner = oneLiner;
        this.customContent = customContent;
        this.signatureFontSize = signatureFontSize;
        this.contentSearch = contentSearch;
        this.advanceSignature = advanceSignature;
        this.coloredGraphicInputs = coloredGraphicInputs;
        this.customStyle = customStyle;
        this.tickRequired = true;
        this.certifiedByBar = false;
    }

    public String getDocBase64() {
        return docBase64;
    }

    public String getPdfPassword() {
        return pdfPassword;
    }

    public String getSignedBy() {
        return signedBy;
    }

    protected void pageLevelCoordinates(String pageLevelCoordinates) {
        this.pageLevelCoordinates = pageLevelCoordinates;
        this.pageTobeSigned = Page.PAGE_LEVEL;
    }

    public CustomStyle getCustomStyle() {
        return customStyle;
    }

    public String getLocation() {
        return location;
    }

    public String getReason() {
        return reason;
    }

    public AppearanceType getAppearanceType() {
        return appearanceType;
    }

    public Page getPageTobeSigned() {
        return pageTobeSigned;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public String getPageNumbers() {
        return pageNumbers;
    }

    public String getPageLevelCoordinates() {
        return pageLevelCoordinates;
    }

    public String getSignatureImage() {
        return signatureImage;
    }

    public boolean isIsBorderRequired() {
        return isBorderRequired;
    }

    public String getOneLiner() {
        return oneLiner;
    }

    public String getCustomContent() {
        return customContent;
    }

    public int getSignatureFontSize() {
        return signatureFontSize;
    }

    public ContentSearch getContentSearch() {
        return contentSearch;
    }

    public AdvanceSignature getAdvanceSignature() {
        return advanceSignature;
    }

    public ColoredGraphicInputs getColoredGraphicInputs() {
        return coloredGraphicInputs;
    }

    public boolean isTickRequired() {
        return tickRequired;
    }

    public boolean isCertifiedByBar() {
        return certifiedByBar;
    }
    
    
}
