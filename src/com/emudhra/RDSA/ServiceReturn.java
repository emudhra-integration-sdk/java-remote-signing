/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.emudhra.RDSA;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;

/**
 *
 * @author 20476
 */
public final class ServiceReturn {

    /**
     * @return the preSignedTempFile
     */
    public String getPreSignedTempFile() {
        return preSignedTempFile;
    }

    /**
     * @param preSignedTempFile the preSignedTempFile to set
     */
    protected void setPreSignedTempFile(String preSignedTempFile) {
        this.preSignedTempFile = preSignedTempFile;
    }

    @SerializedName("transactionID")
    private String transactionID;
    @SerializedName("preSignedTempFile")
    private String preSignedTempFile;
    @SerializedName("requestXML")
    private String requestXML;
    @SerializedName("responseXML")
    private String responseXML;
    @SerializedName("status")
    private int status = 0;
    @SerializedName("responseCode")
    private String responseCode;
    @SerializedName("errorCode")
    private String errorCode;
    @SerializedName("errorMessage")
    private String errorMessage;
    @SerializedName("returnDocuments")
    private ArrayList<ReturnDocument> returnDocuments;

    /**
     * @return the transactionID
     */
    public String getTransactionID() {
        return transactionID;
    }

    /**
     * @param transactionID the transactionID to set
     */
    protected void setTransactionID(String transactionID) {
        this.transactionID = transactionID;
    }

    /**
     * @return the requestXML
     */
    public String getRequestXML() {
        return requestXML;
    }

    /**
     * @param requestXML the requestXML to set
     */
    protected void setRequestXML(String requestXML) {
        this.requestXML = requestXML;
    }

    /**
     * @return the responseXML
     */
    public String getResponseXML() {
        return responseXML;
    }

    /**
     * @param responseXML the responseXML to set
     */
    protected void setResponseXML(String responseXML) {
        this.responseXML = responseXML;
    }

    /**
     * @return the status
     */
    public int getStatus() {
        return status;
    }

    /**
     * @param status the status to set
     */
    protected void setStatus(int status) {
        this.status = status;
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
     * @return the responseCode
     */
    public String getResponseCode() {
        return responseCode;
    }

    /**
     * @param responseCode the responseCode to set
     */
    protected void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    /**
     * @return the returnDocuments
     */
    public ArrayList<ReturnDocument> getReturnDocuments() {
        return returnDocuments;
    }

    /**
     * @param returnDocuments the returnDocuments to set
     */
    protected void setReturnDocuments(ArrayList<ReturnDocument> returnDocuments) {
        this.returnDocuments = returnDocuments;
    }
}
