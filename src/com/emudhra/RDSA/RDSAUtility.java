/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.emudhra.RDSA;

import esign.text.Rectangle;
import esign.text.pdf.PdfReader;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.security.Security;
import java.util.ArrayList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import org.emcastle.jce.provider.emCastleProvider;
import org.emcastle.util.encoders.Base64;
import org.emcastle.util.encoders.Hex;
import org.w3c.dom.Attr;
import org.w3c.dom.CharacterData;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;

/**
 *
 * @author 20476
 */
public final class RDSAUtility {
    
    public static boolean isNullOrEmpty(String str) {
        return !(str != null && !str.isEmpty());
    }
    
    protected static boolean isNullOrWhitespace(String s) {
        return isNullOrEmpty(s) ? true : isNullOrEmpty(s.trim());
    }
    
    protected static String GetXpathValue(XPath xPath, String RequestPath, Document doc) throws XPathExpressionException {
        String XpathValue = xPath.compile(RequestPath).evaluate(doc);
        xPath.reset();
        return XpathValue;
    }
    
    protected static String getCharacterDataFromElement(Element node) {
        Node child = node.getFirstChild();
        if (child instanceof CharacterData) {
            CharacterData cd = (CharacterData) child;
            return cd.getData();
        }
        return "";
    }
    
    protected static Document convertStringToDocument(String xmlStr) throws Exception {
        Document doc = null;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder;
            builder = factory.newDocumentBuilder();
            doc = builder.parse(new InputSource(new StringReader(xmlStr)));
        } catch (Exception e) {
            throw e;
        }
        return doc;
    }
    
    protected static String convertDocumentToString(Document doc, boolean omitXMLDeclaration) throws TransformerException {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer;
        try {
            transformer = tf.newTransformer();
            StringWriter writer = new StringWriter();
            if (omitXMLDeclaration) {
                transformer.setOutputProperty("omit-xml-declaration", "yes");
            }
            transformer.transform(new DOMSource(doc), new StreamResult(writer));
            String output = writer.getBuffer().toString();
            return output;
        } catch (TransformerException e) {
            throw e;
        }
    }
    protected static boolean allDocumentHaveError(ArrayList<ReturnDocument> returnDocuments) {
        boolean docsWithError = false;
        try {
            for (ReturnDocument r : returnDocuments) {
                if (!isNullOrWhitespace(r.getErrorMessage())) {
                    docsWithError = true;
                }
            }
        } catch (Exception e) {
            docsWithError = true;
        }
        return  docsWithError;
    }
    protected  static String validatePageLevelCordinate(String pagelevelCoordinate,boolean isContentSearch, PdfReader reader) throws Exception{
        String[] cords = pagelevelCoordinate.split(";");
        for(String cord : cords){
            String[] signature = cord.split("-");
            int pageNumber = Integer.parseInt(signature[0]);
            String position = signature[1];
            String[] rect = position.split(",");
            int x1 = Integer.parseInt(rect[0]);
            int y1 = Integer.parseInt(rect[1]);
            int x2 = Integer.parseInt(rect[2]);
            int y2 = Integer.parseInt(rect[3]);
            Rectangle r = reader.getPageSizeWithRotation(pageNumber);
            if(isContentSearch){
            if(!(r.getWidth()>=x1 && r.getWidth()>=x2 && r.getHeight()>=y1 && r.getHeight()>=y2)){
                int x = pagelevelCoordinate.indexOf(cord)+cord.length()+1;
                if(x >= pagelevelCoordinate.length())
                   pagelevelCoordinate= pagelevelCoordinate.replace(cord, "");
                else
                   pagelevelCoordinate= pagelevelCoordinate.replace(cord+";", "");
            }
            }else{
            if(!(r.getWidth()>=x1 && r.getWidth()>=x2 && r.getHeight()>=y1 && r.getHeight()>=y2)){
                throw new Exception("Invalid coordinates");
            }
            
            }
            
        }
        return pagelevelCoordinate;
    }
    protected static String createSha256Hash(String text) throws Exception {
        byte[] data = text.getBytes("UTF-8");
        Security.addProvider(new emCastleProvider());
        MessageDigest digest = MessageDigest.getInstance("SHA256", "EM");
        digest.update(data);
        byte[] hash = digest.digest();
        String hashData = new String(Base64.encode(hash));
        byte[] hashdata = Base64.decode(hashData);
        String hexHashDocument = Hex.toHexString(hashdata);
        return hexHashDocument;
    }
    
    
    protected static boolean tryParseInt(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    protected static ReturnDocument getReturnDocumentById(int id, ArrayList<ReturnDocument> returnDocuments) {
        try {
            for (ReturnDocument r : returnDocuments) {
                if (r.getDocId() == id) {
                    return r;
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
    
    protected static String generateRequestXML(ArrayList<ReturnDocument> returnDocuments, String keyId, String accessKey, String transactionId, String ts) throws Exception {
        try {
            String returnDocXML = getReturnDocXML(returnDocuments);
            String returnDocXMLBase64 = Base64.toBase64String(returnDocXML.getBytes("UTF-8"));
            DocumentBuilderFactory documentFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = documentFactory.newDocumentBuilder();
            Document document = documentBuilder.newDocument();
            Element eSignTag = document.createElement("SignDocReq");
            
            Attr sessionKey = document.createAttribute("sessionKey");
            sessionKey.setValue("");
            eSignTag.setAttributeNode(sessionKey);
            
            Attr verAttr = document.createAttribute("version");
            verAttr.setValue("1.0");
            eSignTag.setAttributeNode(verAttr);
            
            Attr txnAttr = document.createAttribute("txn");
            txnAttr.setValue(transactionId);
            eSignTag.setAttributeNode(txnAttr);
            
            Attr tsAttr = document.createAttribute("ts");
            tsAttr.setValue(ts);
            eSignTag.setAttributeNode(tsAttr);
            
            Attr accessKeyAttr = document.createAttribute("accessKeyhash");
            accessKeyAttr.setValue(createSha256Hash(transactionId + accessKey + returnDocXMLBase64));
            eSignTag.setAttributeNode(accessKeyAttr);
            
            Attr keyIDAttr = document.createAttribute("keyID");
            keyIDAttr.setValue(keyId);
            eSignTag.setAttributeNode(keyIDAttr);
            
            Attr clientIdAttr = document.createAttribute("clientID");
            clientIdAttr.setValue(RDSASettings.clientId);
            eSignTag.setAttributeNode(clientIdAttr);
            
            Element docsTag = document.createElement("Docs");
            docsTag.appendChild(document.createTextNode(returnDocXMLBase64));
            eSignTag.appendChild(docsTag);
            document.appendChild(eSignTag);
            String outXML = convertDocumentToString(document, false);
            return outXML;
        } catch (Exception e) {
            throw e;
        }
    }
    
    protected static String getReturnDocXML(ArrayList<ReturnDocument> returnDocuments) throws Exception {
        String returnXML = "";
        try {
            DocumentBuilderFactory documentFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = documentFactory.newDocumentBuilder();
            Document document = documentBuilder.newDocument();
            Element base64 = document.createElement("Base64");
            for (ReturnDocument returnDocument : returnDocuments) {
                if (returnDocument.getDocId() == 0) {
                    continue;
                }
                Element inputHashTag = document.createElement("InputHash");
                
                Attr hashAlgorithmAttr = document.createAttribute("hashAlgorithm");
                hashAlgorithmAttr.setValue("SHA256");
                inputHashTag.setAttributeNode(hashAlgorithmAttr);
                
                Attr responseSigTypeAttr = document.createAttribute("responseSigType");
                responseSigTypeAttr.setValue("pkcs7");
                inputHashTag.setAttributeNode(responseSigTypeAttr);
                
                Attr idAttr = document.createAttribute("id");
                idAttr.setValue(Integer.toString(returnDocument.getDocId()));
                inputHashTag.setAttributeNode(idAttr);
                
                inputHashTag.appendChild(document.createTextNode(returnDocument.getDocumentHash()));
                base64.appendChild(inputHashTag);
            }
            document.appendChild(base64);
            returnXML = convertDocumentToString(document, true);
        } catch (Exception e) {
            throw e;
        }
        return returnXML;
    }
    
    protected static String excutePostHttp(String targetURL, String urlParameters) throws Exception {
        URL url;
        HttpURLConnection connection = null;
        try {

            //Create posttohttpurlconnection
            url = new URL(targetURL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            connection.setRequestProperty("Content-Length", "" + Integer.toString(urlParameters.getBytes().length));
            connection.setRequestProperty("Content-Language", "en-US");
            connection.setUseCaches(false);
            connection.setDoInput(true);
            connection.setDoOutput(true);

            //Send request
            DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
            wr.writeBytes(urlParameters);
            wr.flush();
            wr.close();

            //Get Response	
            InputStream is = connection.getInputStream();
            BufferedReader rd = new BufferedReader(new InputStreamReader(is));
            String line;
            StringBuffer response = new StringBuffer();
            while ((line = rd.readLine()) != null) {
                response.append(line);
                response.append('\r');
            }
            rd.close();
            return response.toString();
            
        } catch (Exception e) {
            return "";
            
        } finally {
            
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
