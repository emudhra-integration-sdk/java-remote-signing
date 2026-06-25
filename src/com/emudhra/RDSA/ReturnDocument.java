/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.emudhra.RDSA;

import com.emudhra.RDSA.Enums.DocumentType;
import com.google.gson.annotations.SerializedName;
import esign.text.pdf.PdfSignatureAppearance;
import java.io.ByteArrayOutputStream;

/**
 *
 * @author 20476
 */
public final class ReturnDocument {

    @SerializedName("signedDocument")
    private String signedDocument;
    @SerializedName("documentHash")
    private String documentHash;
    @SerializedName("docId")
    private int docId;
    @SerializedName("tempFilePath")
    private String tempFilePath;
    @SerializedName("errorMessage")
    private String errorMessage;
    @SerializedName("textHash")
    private String textHash;
    @SerializedName("docType")
    protected DocumentType docType;
    @SerializedName("errorCode")
    private String errorCode;
    @SerializedName("status")
    private int status;
    private boolean useMemoryStream;
    private ByteArrayOutputStream byteArrayOutputStream;

    private transient PdfSignatureAppearance signatureAppreance;

	 protected ReturnDocument(int docId, String tempFilePath, String documentHash, PdfSignatureAppearance signingPacket, boolean useMemoryStream, ByteArrayOutputStream os) {
        this.documentHash = documentHash;
        this.signatureAppreance = signingPacket;
        this.docId = docId;
        this.tempFilePath = tempFilePath;
        this.useMemoryStream = useMemoryStream;
        this.byteArrayOutputStream = os;
    }
    protected ReturnDocument(String documentHash, int docId, String tempFilePath, PdfSignatureAppearance signatureAppreance) {
        this.documentHash = documentHash;
        this.docId = docId;
        this.tempFilePath = tempFilePath;
        this.signatureAppreance = signatureAppreance;
    }

    protected ReturnDocument(String documentHash, int docId, String tempFilePath, PdfSignatureAppearance signatureAppreance, DocumentType docType) {
        this.documentHash = documentHash;
        this.docId = docId;
        this.tempFilePath = tempFilePath;
        this.signatureAppreance = signatureAppreance;
        this.docType = docType;
    }
    
    protected ReturnDocument(int docId, String textHash, DocumentType docType){
        this.docId = docId;
        this.docType = docType;
        this.textHash = textHash;
    }

    protected ReturnDocument(int docId, String errorCode, String errorMessage) {
        this.docId = docId;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    protected ReturnDocument(int status, String errorCode, String errorMessage, int docId) {
        this.docId = docId;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.status = status;
    }

    public PdfSignatureAppearance getSignatureAppreance() {
        return signatureAppreance;
    }

    /**
     * @param signatureAppreance
     */
    public void setSignatureAppreance(PdfSignatureAppearance signatureAppreance) {
        this.signatureAppreance = signatureAppreance;
    }

    public String getTempFilePath() {
        return tempFilePath;
    }

    protected void setTempFilePath(String tempFilePath) {
        this.tempFilePath = tempFilePath;
    }

    public String getSignedDocument() {
        return signedDocument;
    }

    /**
     * @return the documentHash
     */
    public String getDocumentHash() {
        return documentHash;
    }

    /**
     * @return the DocID
     */
    public int getDocId() {
        return docId;
    }

    /**
     * @param signedDocument the signedDocument to set
     */
    protected void setSignedDocument(String signedDocument) {
        this.signedDocument = signedDocument;
    }

    /**
     * @param documentHash the documentHash to set
     */
    protected void setDocumentHash(String documentHash) {
        this.documentHash = documentHash;
    }

    /**
     * @param docId the docId to set
     */
    protected void setDocId(int docId) {
        this.docId = docId;
    }

    /**
     * @return the errorMessage
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * @param errorMessage the errorMessage to set
     */
    protected void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * @return the errorCode
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * @param errorCode the errorCode to set
     */
    protected void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * @return the status
     */
    public int getStatus() {
        return status;
    }

    /**
     * @param status the Status to set
     */
    protected void setStatus(int status) {
        this.status = status;
    }

    public String getTextHash() {
        return textHash;
    }

    public void setTextHash(String textHash) {
        this.textHash = textHash;
    }

    public DocumentType getDocType() {
        return docType;
    }

    public void setDocType(DocumentType docType) {
        this.docType = docType;
    }

    public boolean isUseMemoryStream() {
        return useMemoryStream;
    }

    public void setUseMemoryStream(boolean useMemoryStream) {
        this.useMemoryStream = useMemoryStream;
    }

    public ByteArrayOutputStream getByteArrayOutputStream() {
        return byteArrayOutputStream;
    }

    public void setByteArrayOutputStream(ByteArrayOutputStream byteArrayOutputStream) {
        this.byteArrayOutputStream = byteArrayOutputStream;
    }
    
}
