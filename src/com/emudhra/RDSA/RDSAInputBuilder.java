/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.emudhra.RDSA;

/**
 *
 * @author 20730
 */
public class RDSAInputBuilder extends RDSAInput {

    private RDSAInputBuilder(String docBase64) {
        super(docBase64);
        this.tickRequired = true;
    }

    public static RDSAInputBuilder builder(String docBase64) {

        return new RDSAInputBuilder(docBase64);
    }

    public RDSAInputBuilder setPdfPassword(String pdfPassword) {
        this.pdfPassword = pdfPassword;
        return this;
    }

    public RDSAInputBuilder setContentSearch(ContentSearch contentSearch) {
        this.contentSearch = contentSearch;
        return this;
    }

    public RDSAInputBuilder setSignedBy(String signedBy) {
        this.signedBy = signedBy;
        return this;
    }

    public RDSAInputBuilder setLocation(String location) {
        this.location = location;
        return this;
    }

    public RDSAInputBuilder setReason(String reason) {
        this.reason = reason;
        return this;
    }

    public RDSAInputBuilder setAppearanceType(Enums.AppearanceType appearanceType) {
        this.appearanceType = appearanceType;
        return this;
    }

    public RDSAInputBuilder setPageTobeSigned(Enums.Page pageTobeSigned) {
        this.pageTobeSigned = pageTobeSigned;
        return this;
    }

    public RDSAInputBuilder setCoordinates(Enums.Coordinates coordinates) {
        this.coordinates = coordinates;
        return this;
    }

    public RDSAInputBuilder setPageNumbers(String pageNumbers) {
        this.pageNumbers = pageNumbers;
        return this;
    }

    public RDSAInputBuilder setPageLevelCoordinates(String pageLevelCoordinates) {
        this.pageLevelCoordinates = pageLevelCoordinates;
        return this;
    }

    public RDSAInputBuilder setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
        return this;
    }

    public RDSAInputBuilder setIsBorderRequired(boolean isBorderRequired) {
        if (getAppearanceType() == Enums.AppearanceType.ColoredGraphic) {
            this.isBorderRequired = true;
        } else {
            this.isBorderRequired = isBorderRequired;
        }
        return this;
    }

    public RDSAInputBuilder setOneLiner(String oneLiner) {
        this.oneLiner = oneLiner;
        return this;
    }

    public RDSAInputBuilder setCustomContent(String customContent) {
        this.customContent = customContent;
        return this;
    }

    public RDSAInputBuilder setSignatureFontSize(int signatureFontSize) {
        this.signatureFontSize = signatureFontSize;
        return this;
    }

    public RDSAInputBuilder setAdvanceSignature(AdvanceSignature advanceSignature) {
        this.advanceSignature = advanceSignature;
        return this;
    }

    public RDSAInputBuilder setColoredGraphicInputs(ColoredGraphicInputs coloredGraphicInputs) {
        this.coloredGraphicInputs = coloredGraphicInputs;
        return this;
    }

    public RDSAInputBuilder setCustomStyle(CustomStyle customStyle) {
        this.customStyle = customStyle;
        return this;
    }

    public RDSAInputBuilder setTickRequired() {
        this.tickRequired = false;
        return this;
    }

    public RDSAInputBuilder setCertifiedByBar() {
        this.certifiedByBar = true;
        return this;
    }

    public RDSAInput build() {
        return this;
    }

}
