/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.emudhra.RDSA;

import com.emudhra.RDSA.Enums.Status;
import esign.text.BaseColor;
import esign.text.Chunk;
import esign.text.awt.PdfGraphics2D;
import esign.text.DocumentException;
import esign.text.Font;
import esign.text.Image;
import esign.text.ImgTemplate;
import esign.text.Paragraph;
import esign.text.Phrase;
import esign.text.Rectangle;
import esign.text.pdf.BaseFont;
import esign.text.pdf.ColumnText;
import esign.text.pdf.PdfContentByte;
import esign.text.pdf.PdfDate;
import esign.text.pdf.PdfName;
import esign.text.pdf.PdfReader;
import esign.text.pdf.PdfSignature;
import esign.text.pdf.PdfSignatureAppearance;
import esign.text.pdf.PdfStamper;
import esign.text.pdf.PdfTemplate;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.Security;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import org.apache.commons.io.IOUtils;
import org.emcastle.jce.provider.emCastleProvider;
import org.emcastle.util.encoders.Base64;
import org.emcastle.util.encoders.Hex;
import esign.text.pdf.PdfDictionary;
import esign.text.pdf.PdfString;
import esign.text.pdf.SignatureAppearanceCreator;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.logging.Logger;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;
import org.apache.batik.anim.dom.SAXSVGDocumentFactory;
import org.apache.batik.bridge.BridgeContext;
import org.apache.batik.bridge.DocumentLoader;
import org.apache.batik.bridge.GVTBuilder;
import org.apache.batik.bridge.UserAgent;
import org.apache.batik.bridge.UserAgentAdapter;
import org.apache.batik.gvt.GraphicsNode;
import org.apache.batik.util.XMLResourceDescriptor;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.svg.SVGDocument;

/**
 *
 * @author 20730
 */
public class RemoteSigning {

    private static Logger LOGGER;
    protected static String logFolder;
    protected static Enums.LogType logtype;

    public RemoteSigning(String clientId, String rdsaUrl) {
        RDSASettings.configure(clientId, rdsaUrl);
        RDSASettings.setIsProxyRequired(false);
    }

    public RemoteSigning(String clientId, String rdsaUrl, String proxyIP, int proxyPort) {
        RDSASettings.configure(clientId, rdsaUrl);
        RDSASettings.setIsProxyRequired(true);
        RDSASettings.setIsProxyRequireAuth(false);
        RDSASettings.setProxyIP(proxyIP);
        RDSASettings.setProxyPort(proxyPort);
    }

    public RemoteSigning(String clientId, String rdsaUrl, String proxyIP, int proxyPort, String proxyUserName, String proxyPassword) {
        RDSASettings.configure(clientId, rdsaUrl);
        if (RDSAUtility.isNullOrWhitespace(proxyIP)) {
            RDSASettings.setIsProxyRequired(false);
        } else {
            RDSASettings.setIsProxyRequired(true);
        }
        if (RDSAUtility.isNullOrWhitespace(proxyUserName) && RDSAUtility.isNullOrWhitespace(proxyPassword)) {
            RDSASettings.setIsProxyRequired(false);
        } else {
            RDSASettings.setIsProxyRequireAuth(true);
        }
        RDSASettings.setProxyIP(proxyIP);
        RDSASettings.setProxyPort(proxyPort);
        RDSASettings.setProxyUserName(proxyUserName);
        RDSASettings.setProxyPassword(proxyPassword);
    }

    public RemoteSigning(String clientId, String rdsaUrl, String proxyIP, int proxyPort, String proxyUserName, String proxyPassword, String logFolder, Enums.LogType logtype) {
        RDSASettings.configure(clientId, rdsaUrl);
        if (RDSAUtility.isNullOrWhitespace(proxyIP)) {
            RDSASettings.setIsProxyRequired(false);
        } else {

            RDSASettings.setProxyIP(proxyIP);
            RDSASettings.setProxyPort(proxyPort);
            RDSASettings.setIsProxyRequired(true);
        }
        if (RDSAUtility.isNullOrWhitespace(proxyUserName) && RDSAUtility.isNullOrWhitespace(proxyPassword)) {
            RDSASettings.setIsProxyRequired(false);
        } else {
            RDSASettings.setProxyUserName(proxyUserName);
            RDSASettings.setProxyPassword(proxyPassword);
            RDSASettings.setIsProxyRequireAuth(true);
        }

        RemoteSigning.logFolder = logFolder;
        RemoteSigning.logtype = logtype;
        LOGGER = RDSALoggerFactory.getLogger(RemoteSigning.class);
    }

    public ServiceReturn sign(String keyID, String accessKey, String transactionID, String tempFolder, List<RDSAInput> inputs) {
        ServiceReturn serviceReturnObj = new ServiceReturn();
        int contentEstimated = (int) (8192 * 2.5);
        boolean useMemoryStream = false;
        try {
            SimpleDateFormat tsFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
            Date now = new Date(System.currentTimeMillis());
            String timeStamp = tsFormat.format(now);
            if (RDSAUtility.isNullOrWhitespace(transactionID)) {
                transactionID = UUID.randomUUID().toString().replace("-", "");
            }
            serviceReturnObj.setTransactionID(transactionID);
            String organizationID = "";

            if (!RDSASettings.isValidLicence()) {
                serviceReturnObj.setErrorCode("RDSA-101");
                serviceReturnObj.setErrorMessage("Invalid configuration - " + RDSASettings.getValidationError());
                return serviceReturnObj;
            }
            if (RDSAUtility.isNullOrWhitespace(keyID)) {
                serviceReturnObj.setErrorCode("RDSA-102");
                serviceReturnObj.setErrorMessage("Invalid input KeyID is Mandatory");
                return serviceReturnObj;
            }
            if (RDSAUtility.isNullOrWhitespace(accessKey)) {
                serviceReturnObj.setErrorCode("RDSA-102");
                serviceReturnObj.setErrorMessage("Invalid input AccessKey is Mandatory");
                return serviceReturnObj;
            }
            if (inputs == null) {
                serviceReturnObj.setErrorCode("RDSA-103");
                serviceReturnObj.setErrorMessage("Invalid inputs cannot be null");
                return serviceReturnObj;
            }
            if (inputs.isEmpty()) {
                serviceReturnObj.setErrorCode("RDSA-103");
                serviceReturnObj.setErrorMessage("Inputs must contain at least one RDSAInput");
                return serviceReturnObj;
            }
            if (inputs.size() > 10) {
                serviceReturnObj.setErrorCode("RDSA-103");
                serviceReturnObj.setErrorMessage("Inputs can contain maximum of only 10 RDSAInput");
                return serviceReturnObj;
            }
//            if (RDSAUtility.isNullOrWhitespace(tempFolder)) {
//                serviceReturnObj.setErrorCode("RDSA-104");
//                serviceReturnObj.setErrorMessage("Temp folder path cannot be empty.");
//                return serviceReturnObj;
//            }
            if (RDSAUtility.isNullOrWhitespace(tempFolder)) {
                useMemoryStream = true;
            }
            if (!useMemoryStream) {
                File dir = new File(tempFolder);
                if (!dir.exists()) {
                    Files.createDirectories(Paths.get(tempFolder));
                }
            }
            ArrayList<ReturnDocument> returnDocuments = new ArrayList<>();
            organizationID = RDSASettings.getClientId();
            int docID = 1;
            for (RDSAInput input : inputs) {
//                if (input.getDocType() == Enums.DocumentType.PDF) {
                Enums.Page page = input.getPageTobeSigned();
                String pagenumber = input.getPageNumbers();
//                    String tempFilePath = tempFolder + File.separator + transactionID + "_" + docID + ".pdf";
                byte[] decodePDF = Base64.decode(input.getDocBase64());
                PdfReader reader = RDSAUtility.isNullOrWhitespace(input.getPdfPassword())
                        ? new PdfReader(decodePDF)
                        : new PdfReader(decodePDF, input.getPdfPassword().getBytes());
                try {

//                        FileOutputStream fos = new FileOutputStream(tempFilePath);
//                        PdfStamper stamper = PdfStamper.createSignature(reader, fos, '\0', null, true);
                    PdfStamper stamper;
                    String tempFilePath;
                    ByteArrayOutputStream bos = null;
                    if (useMemoryStream) {
                        tempFilePath = "";
                        bos = new ByteArrayOutputStream();
                        stamper = PdfStamper.createSignature(reader, bos, '\0', null, true);

                    } else {
                        tempFilePath = tempFolder + File.separator + transactionID + "_" + docID + ".sig";
                        FileOutputStream fos = new FileOutputStream(tempFilePath);
                        stamper = PdfStamper.createSignature(reader, fos, '\0', null, true);
                    }
                    PdfSignatureAppearance signatureAppearance = stamper.getSignatureAppearance();//appearance
                    Font font = new Font(Font.FontFamily.HELVETICA, input.signatureFontSize, Font.NORMAL);
                    if (input.getCustomStyle() != null) {
                        if (!RDSASettings.isCustomFeature()) {
                            serviceReturnObj.setErrorCode("RDSA-101");
                            serviceReturnObj.setErrorMessage("Invalid Licence - " + "for the requested feature.");
                            return serviceReturnObj;
                        }
                        font.setColor(input.getCustomStyle().getFontColor());
                    }
                    if (input.getContentSearch() != null) {
                        if (!RDSASettings.isSearchLocationFeature()) {
                            serviceReturnObj.setErrorCode("RDSA-101");
                            serviceReturnObj.setErrorMessage("Invalid Licence - " + "for the requested feature.");
                            return serviceReturnObj;
                        }
                        String codinate = "";
                        try {
                            codinate = TextCoordinates.getCoordinates(reader, input.getContentSearch().getSearchText(), input.getContentSearch().getOffset(), input.getContentSearch().getHeight(), input.getContentSearch().getWidth(), input.getContentSearch().getPosition());
                            input.pageLevelCoordinates(codinate);
                        } catch (Exception ex) {
                            serviceReturnObj.setErrorCode("RDSA-120");
                            serviceReturnObj.setErrorMessage("Unable to find content.");
                            return serviceReturnObj;
                        }
                        if (codinate.isEmpty()) {
                            serviceReturnObj.setErrorCode("RDSA-120");
                            serviceReturnObj.setErrorMessage("Unable to find content.");
                            return serviceReturnObj;
                        }

                    }
                    if (input.getPageTobeSigned() == Enums.Page.PAGE_LEVEL) {
                        //here validation need to be added
                        if (input.getContentSearch() != null) {
                            try {
                                input.pageLevelCoordinates(RDSAUtility.validatePageLevelCordinate(input.getPageLevelCoordinates(), true, reader));
                            } catch (Exception ex) {
                                serviceReturnObj.setErrorCode("RDSA-120");
                                serviceReturnObj.setErrorMessage("Unable to find content.");
                                return serviceReturnObj;
                            }
                        } else {
                            try {
                                String pageLevelCoordinates = input.getPageLevelCoordinates();
                                if (page.toString().equalsIgnoreCase("PAGE_LEVEL")) {
                                    pageLevelCoordinates = reformatPagelevelCoordinates(pageLevelCoordinates, reader.getNumberOfPages());
                                    input.pageLevelCoordinates(RDSAUtility.validatePageLevelCordinate(pageLevelCoordinates, false, reader));
                                }
                            } catch (Exception ex) {
                                serviceReturnObj.setErrorCode("RDSA-120");
                                serviceReturnObj.setErrorMessage("Invalid Coordinate.");
                                return serviceReturnObj;
                            }
                        }
                    }
                    if (input.getPageTobeSigned() == Enums.Page.PAGE_LEVEL) {
                        if (RDSAUtility.isNullOrEmpty(input.getPageLevelCoordinates())) {
                            serviceReturnObj.setErrorCode("RDSA-120");
                            serviceReturnObj.setErrorMessage("Unable to find content.");
                            return serviceReturnObj;
                        }
                    }

                    if (null != input.appearanceType) {
                        switch (input.appearanceType) { //changed to switch type
                            case OneLiner:
                                if (!RDSASettings.isCustomFeature()) {
                                    serviceReturnObj.setErrorCode("RDSA-101");
                                    serviceReturnObj.setErrorMessage("Invalid Licence - " + "for the requested feature.");
                                    return serviceReturnObj;
                                }
                                signatureAppearance.setLayer2Font(font);
                                signatureAppearance.setLayer2Text(input.oneLiner);
                                signatureAppearance.setAcro6Layers(input.isTickRequired());
                                signatureAppearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.DESCRIPTION);
                                break;
                            case CustomContent:
//                                signatureAppearance.TOP_SECTION = 0.0f;
                                signatureAppearance.setLayer2Font(font);
                                signatureAppearance.setLayer2Text(input.customContent);
                                signatureAppearance.setAcro6Layers(input.isTickRequired());
                                signatureAppearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.DESCRIPTION);
                                break;
                            case Standard:
                                StringBuilder layer2text = new StringBuilder();
                                layer2text.append("Digitally Signed.\n");
                                if (!RDSAUtility.isNullOrWhitespace(input.signedBy)) {
                                    layer2text.append("Name: ").append(input.signedBy).append("\n");
                                    signatureAppearance.setContact(input.signedBy);
                                }
                                if (!RDSAUtility.isNullOrWhitespace(input.reason)) {
                                    layer2text.append("Reason: ").append(input.reason).append("\n");
                                    signatureAppearance.setReason(input.reason);
                                }
                                if (!RDSAUtility.isNullOrWhitespace(input.location)) {
                                    layer2text.append("Location: ").append(input.location).append("\n");
                                    signatureAppearance.setLocation(input.location);
                                }
                                Calendar cal = Calendar.getInstance();
                                cal.add(Calendar.MINUTE, 1);
                                layer2text.append("Date: ").append(tsFormat.format(cal.getTime())).append("\n");
                                signatureAppearance.setSignDate(cal);
                                signatureAppearance.setLayer2Text(layer2text.toString());
                                signatureAppearance.setAcro6Layers(input.isTickRequired());
                                signatureAppearance.setLayer2Font(font);
                                break;
                            case SignatureImage:

                                if (!RDSASettings.isEmbossFeature()) {
                                    serviceReturnObj.setErrorCode("RDSA-101");
                                    serviceReturnObj.setErrorMessage("Invalid Licence - " + "for the requested feature.");
                                    return serviceReturnObj;
                                }
                                Image img = Image.getInstance(Base64.decode(input.signatureImage));
                                Image imgFinal = img;
                                signatureAppearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.GRAPHIC_AND_DESCRIPTION);
                                img.setAbsolutePosition(0, 0);
                                if (img.getHeight() != img.getWidth()) {
                                    float appearanceHeight = 280 * 0.57f;
                                    float appearanceWidth = 280 * 0.57f;
                                    img.scaleAbsolute(appearanceWidth, appearanceHeight);
                                    PdfTemplate templateTemp = PdfTemplate.createTemplate(stamper.getWriter(), appearanceWidth, appearanceHeight);
                                    templateTemp.addImage(img);
                                    imgFinal = Image.getInstance(templateTemp);
                                    imgFinal.setAbsolutePosition(2, 0);
                                    imgFinal.scaleAbsolute(appearanceWidth, appearanceHeight);
                                } else {
                                    img.scaleAbsolute(img.getWidth(), img.getHeight());
                                    PdfTemplate templateTemp = PdfTemplate.createTemplate(stamper.getWriter(), img.getWidth(), img.getHeight());
                                    templateTemp.addImage(img);
                                    imgFinal.setAbsolutePosition(2, 0);
                                    imgFinal.scaleAbsolute(img.getWidth(), img.getHeight());
                                }
                                signatureAppearance.setSignatureGraphic(imgFinal);
//                                    signatureAppearance.setLayer2Text("");
                                if (RDSAUtility.isNullOrWhitespace(input.getCustomContent())) {
                                    layer2text = new StringBuilder();
                                    layer2text.append("Digitally Signed.\n");
                                    if (!RDSAUtility.isNullOrWhitespace(input.signedBy)) {
                                        layer2text.append("Name: ").append(input.signedBy).append("\n");
                                        signatureAppearance.setContact(input.signedBy);
                                    }
                                    if (!RDSAUtility.isNullOrWhitespace(input.reason)) {
                                        layer2text.append("Reason: ").append(input.reason).append("\n");
                                        signatureAppearance.setReason(input.reason);
                                    }
                                    if (!RDSAUtility.isNullOrWhitespace(input.location)) {
                                        layer2text.append("Location: ").append(input.location).append("\n");
                                        signatureAppearance.setLocation(input.location);
                                    }
                                    cal = Calendar.getInstance();
                                    cal.add(Calendar.MINUTE, 1);
                                    layer2text.append("Date: ").append(tsFormat.format(cal.getTime())).append("\n");
                                    signatureAppearance.setSignDate(cal);
                                    signatureAppearance.setLayer2Font(font);
                                    signatureAppearance.setLayer2Text(layer2text.toString());

                                } else {
//                                    signatureAppearance.TOP_SECTION = 0.0f;
                                    signatureAppearance.setLayer2Font(font);
                                    signatureAppearance.setLayer2Text(input.customContent);
                                }
                                signatureAppearance.setAcro6Layers(input.isTickRequired());
                                break;
                            case ColoredGraphic:
                                if (!RDSASettings.isAdvancedFeature()) {
                                    serviceReturnObj.setErrorCode("RDSA-101");
                                    serviceReturnObj.setErrorMessage("Invalid Licence - " + "for the requested feature.");
                                    return serviceReturnObj;
                                }
                                PdfTemplate pdfTemplate1 = SignatureAppearanceCreator.createSignatureAppearance(stamper, input.signedBy, input.reason, input.location);
                                ImgTemplate imgTemplate1 = new ImgTemplate(pdfTemplate1);
                                signatureAppearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.GRAPHIC);
                                signatureAppearance.setSignatureGraphic((Image) imgTemplate1);
                                break;
                            case Advanced:
                                if (!RDSASettings.isAdvancedFeature()) {
                                    serviceReturnObj.setErrorCode("RDSA-101");
                                    serviceReturnObj.setErrorMessage("Invalid Licence - " + "for the requested feature.");
                                    return serviceReturnObj;
                                }
                                ImgTemplate imgTemplate;
                                if (input.getAdvanceSignature().getImageType() == Enums.ImageType.SVG) {
                                    String str;
                                    float f1;
                                    SVGDocument sVGDocument1;
                                    GraphicsNode graphicsNode;
                                    SAXSVGDocumentFactory sAXSVGDocumentFactory;
                                    SVGDocument sVGDocument2;
                                    UserAgentAdapter userAgentAdapter;
                                    BridgeContext bridgeContext;

                                    float f2;
                                    DocumentLoader documentLoader;
                                    GVTBuilder gVTBuilder;
                                    PdfGraphics2D pdfGraphics2D;
                                    str = new String(Base64.decode(input.getAdvanceSignature().getImagebase64()));
                                    str = str.replaceAll("(\\s+)font=\"(.*?)\"", "");
                                    str = str.replaceAll("fill='transparent'", "fill='none'");
                                    sAXSVGDocumentFactory = new SAXSVGDocumentFactory(XMLResourceDescriptor.getXMLParserClassName());
                                    sVGDocument2 = sAXSVGDocumentFactory.createSVGDocument("", new ByteArrayInputStream(str.getBytes()));
                                    f1 = Float.parseFloat("100px".replaceAll("[^0-9.,]", ""));
                                    f2 = Float.parseFloat("100px".replaceAll("[^0-9.,]", ""));
                                    sVGDocument1 = sVGDocument2;

                                    PdfTemplate pdfTemplate = PdfTemplate.createTemplate(stamper.getWriter(), f2, f1);
                                    userAgentAdapter = new UserAgentAdapter();
                                    documentLoader = new DocumentLoader((UserAgent) userAgentAdapter);
                                    bridgeContext = new BridgeContext((UserAgent) userAgentAdapter, documentLoader);
                                    bridgeContext.setDynamicState(2);
                                    gVTBuilder = new GVTBuilder();
                                    pdfGraphics2D = new PdfGraphics2D((PdfContentByte) pdfTemplate, pdfTemplate.getWidth(), pdfTemplate.getHeight());
                                    pdfGraphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                    graphicsNode = gVTBuilder.build(bridgeContext, (Document) sVGDocument1);

                                    graphicsNode.setTransform(AffineTransform.getScaleInstance(100, 100));
                                    graphicsNode.setPointerEventType(8);
                                    graphicsNode.paint((PdfGraphics2D) pdfGraphics2D);
                                    pdfGraphics2D.dispose();
                                    imgTemplate = new ImgTemplate(pdfTemplate);
                                } else {
                                    img = Image.getInstance(Base64.decode(input.getAdvanceSignature().getImagebase64()));
                                    imgFinal = img;
                                    img.setAbsolutePosition(0, 0);
                                    PdfTemplate templateTemp = PdfTemplate.createTemplate(stamper.getWriter(), img.getWidth(), img.getHeight());
                                    templateTemp.addImage(img);
                                    imgFinal = Image.getInstance(templateTemp);
                                    imgTemplate = new ImgTemplate(templateTemp);

                                }
                                signatureAppearance.setSignerName(input.getAdvanceSignature().getLeftSideText());
                                signatureAppearance.setLayer2Font(font);
                                signatureAppearance.setLayer2Text(input.getAdvanceSignature().getRightSideText());
                                signatureAppearance.setImageScale((float) 1);
                                signatureAppearance.setSignatureGraphic((Image) imgTemplate);
                                signatureAppearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.NAME_GRAPHIC_AND_DESCRIPTION);
                                signatureAppearance.setAcro6Layers(input.isTickRequired());
                                break;
                            case BackgroundImage:
                                if (!RDSASettings.isAdvancedFeature()) {
                                    serviceReturnObj.setErrorCode("RDSA-101");
                                    serviceReturnObj.setErrorMessage("Invalid Licence - " + "for the requested feature.");
                                    return serviceReturnObj;
                                }
                                Font fontbg = new Font(BaseFont.createFont(BaseFont.TIMES_ITALIC, BaseFont.CP1252, BaseFont.NOT_EMBEDDED), input.signatureFontSize);
                                Image image = Image.getInstance(Base64.decode(input.getSignatureImage()));
                                signatureAppearance.setImage(image);
                                signatureAppearance.setSignerName(input.getSignedBy());
                                signatureAppearance.setReason(input.getReason());
                                signatureAppearance.setLocation(input.getLocation());
                                signatureAppearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.DESCRIPTION);
                                signatureAppearance.setLayer2Font(fontbg);
                                break;
                            default:
                                break;
                        }
                    }
                    signatureAppearance.setCertificationLevel(input.isCertifiedByBar() ? PdfSignatureAppearance.CERTIFIED_NO_CHANGES_ALLOWED : PdfSignatureAppearance.NOT_CERTIFIED);
                    int[] pages = null;
                    ArrayList<Integer> ar;
                    String coord = null;
                    switch (page) {
                        case FIRST: {
                            pages = new int[1];
                            pages[0] = 1;
                        }
                        break;

                        case LAST: {
                            pages = new int[1];
                            pages[0] = reader.getNumberOfPages();
                        }
                        break;

                        case EVEN: {
                            ar = new ArrayList<>();
                            for (int i = 2; i <= reader.getNumberOfPages(); i = i + 2) {
                                ar.add(i);
                            }
                            pages = new int[ar.size()];
                            for (int j = 0; j < ar.size(); j++) {
                                pages[j] = (int) ar.get(j);
                            }
                        }
                        break;

                        case ODD: {
                            ar = new ArrayList<>();
                            for (int i = 1; i <= reader.getNumberOfPages(); i = i + 2) {
                                ar.add(i);

                            }
                            pages = new int[ar.size()];
                            for (int j = 0; j < ar.size(); j++) {
                                pages[j] = (int) ar.get(j);
                            }
                        }
                        break;

                        case ALL: {
                            ar = new ArrayList<>();
                            pages = new int[reader.getNumberOfPages()];
                            for (int i = 0; i < reader.getNumberOfPages(); i++) {
                                ar.add(i + 1);
                            }
                            for (int j = 0; j < pages.length; j++) {
                                pages[j] = (int) ar.get(j);
                            }

                        }
                        break;

                        case SPECIFY:
                            ar = new ArrayList<>();
                            String[] Pagelevel;
                            Pagelevel = pagenumber.split(",");
                            pages = new int[Pagelevel.length];
                            for (int j = 0; j < Pagelevel.length; j++) {
                                pages[j] = Integer.parseInt(Pagelevel[j]);
                            }
                            break;
                        default:
                            break;
                    }
                    if (!page.toString().equalsIgnoreCase("PAGE_LEVEL")) {
                        switch (input.getCoordinates()) {
                            case Top_Left:
                                coord = "25,725,145,785";
                                break;
                            case Top_Center:
                                coord = "225,725,345,785";
                                break;
                            case Top_Right:
                                coord = "425,725,545,785";
                                break;
                            case Middle_Left:
                                coord = "25,425,145,485";
                                break;
                            case Middle_Center:
                                coord = "225,425,345,485";
                                break;
                            case Middle_Right:
                                coord = "425,425,545,485";
                                break;
                            case Bottom_Left:
                                coord = "25,100,145,160";
                                break;
                            case Bottom_Center:
                                coord = "225,100,345,160";
                                break;
                            case Bottom_Right:
                                coord = "425,100,545,160";
                                break;
                            default:
                                coord = "exception in case";
                                break;
                        }
                    }
                    Rectangle rect;
                    List<Rectangle> rList = new ArrayList<>();
                    if (page.toString().equalsIgnoreCase("PAGE_LEVEL")) {
                        String pageLevelCoordinates = input.getPageLevelCoordinates();
                        pageLevelCoordinates = reformatPagelevelCoordinates(pageLevelCoordinates, reader.getNumberOfPages());
                        String[] pl = pageLevelCoordinates.split(";");
                        pages = new int[pl.length];
                        int y = 0;

                        for (String pl1 : pl) {
                            if ("".equals(pl1.trim())) {
                                continue;
                            }

                            if (!pl1.contains("-")) {
                                pl1 = y + "-" + pl1;
                            }
                            String[] newpages = pl1.split("-", 2);
                            String[] numbers = newpages[1].split(",");
                            float x11;
                            float y1;
                            float x2;
                            float y2;
                            try {
                                x11 = Float.valueOf(numbers[0]);
                                y1 = Float.valueOf(numbers[1]);
                                x2 = Float.valueOf(numbers[2]);
                                y2 = Float.valueOf(numbers[3]);
                            } catch (NumberFormatException ex) {
                                LOGGER.warning("" + ex);
                                LOGGER.warning("Entered into default coordinates - bottom,right");
                                x11 = 425;
                                y1 = 100;
                                x2 = 555;
                                y2 = 160;
                            }
                            pages[y] = Integer.parseInt(newpages[0]);
                            rect = new Rectangle(x11, y1, x2, y2);
                            rList.add(rect);
                            y++;
                            signatureAppearance.setVisibleSignature(rect, pages, null, rList);
                        }
                    } else {
                        String[] numbers1;
                        if (coord != null) {
                            numbers1 = coord.split(",");
                        } else {
                            numbers1 = new String[]{"1"};
                        }
                        float x11;
                        float y11;
                        float x21;
                        float y21;
                        try {
                            x11 = Float.valueOf(numbers1[0]);
                            y11 = Float.valueOf(numbers1[1]);
                            x21 = Float.valueOf(numbers1[2]);
                            y21 = Float.valueOf(numbers1[3]);
                        } catch (NumberFormatException ex) {
                            LOGGER.warning("" + ex);
                            LOGGER.warning("Entered into default coordinates - bottom,right");
                            x11 = 425;
                            y11 = 100;
                            x21 = 555;
                            y21 = 160;
                        }
                        rect = new Rectangle(x11, y11, x21, y21);
                        for (int t : pages) {
                            rList.add(rect);

                        }
                        signatureAppearance.setVisibleSignature(rect, pages, null, rList);

                    }
                    PdfSignature dic = new PdfSignature(PdfName.ADOBE_PPKLITE, PdfName.ADBE_PKCS7_DETACHED);
                    dic.setDate(new PdfDate(signatureAppearance.getSignDate()));
                    dic.setSignatureCreator("eMudhra");
                    if (signatureAppearance.getReason() != null) {
                        dic.setReason(signatureAppearance.getReason());
                    }
                    if (signatureAppearance.getLocation() != null) {
                        dic.setLocation(signatureAppearance.getLocation());
                    }
                    signatureAppearance.setCryptoDictionary(dic);

                    if (input.appearanceType == Enums.AppearanceType.ColoredGraphic) {
                        signatureAppearance.getAppearance(1);
                        PdfTemplate sigAppLayer2 = signatureAppearance.getLayer(2);
                        Rectangle BorderRect = sigAppLayer2.getBoundingBox();
                        sigAppLayer2.setRGBColorStroke(0, 0, 0); // Black color (RGB: 0, 0, 0)
                        sigAppLayer2.setLineWidth(1.0f); // Set the line width for the top border
                        sigAppLayer2.moveTo(BorderRect.getLeft(), BorderRect.getTop());
                        sigAppLayer2.lineTo(BorderRect.getRight(), BorderRect.getTop());
                        sigAppLayer2.stroke();

                        sigAppLayer2.setRGBColorStroke(0, 0, 0); // Black color (RGB: 0, 0, 0)
                        sigAppLayer2.setLineWidth(1.0f); // Set the line width for the bottom border
                        sigAppLayer2.moveTo(BorderRect.getLeft(), BorderRect.getBottom());
                        sigAppLayer2.lineTo(BorderRect.getRight(), BorderRect.getBottom());
                        sigAppLayer2.stroke();

                        if (input.coloredGraphicInputs != null) {
                            sigAppLayer2.setRGBColorStroke(input.coloredGraphicInputs.getRightBorder()[0], input.coloredGraphicInputs.getRightBorder()[1], input.coloredGraphicInputs.getRightBorder()[2]); // Violet color (RGB: 148, 0, 211)
                        } else {
                            sigAppLayer2.setRGBColorStroke(148, 0, 211); // Violet color (RGB: 148, 0, 211)
                        }
                        sigAppLayer2.setLineWidth(5.0f); // Increase the line width for the right border
                        sigAppLayer2.moveTo(BorderRect.getRight(), BorderRect.getBottom());
                        sigAppLayer2.lineTo(BorderRect.getRight(), BorderRect.getTop());
                        sigAppLayer2.stroke();

                        if (input.coloredGraphicInputs != null) {
                            sigAppLayer2.setRGBColorStroke(input.coloredGraphicInputs.getLeftBorder()[0], input.coloredGraphicInputs.getLeftBorder()[1], input.coloredGraphicInputs.getLeftBorder()[2]); // Orange color (RGB: 255, 165, 0)
                        } else {
                            sigAppLayer2.setRGBColorStroke(255, 165, 0); // Violet color (RGB: 148, 0, 211)
                        }
                        sigAppLayer2.setLineWidth(5.0f); // Increase the line width for the left border
                        sigAppLayer2.moveTo(BorderRect.getLeft(), BorderRect.getBottom());
                        sigAppLayer2.lineTo(BorderRect.getLeft(), BorderRect.getTop());
                        sigAppLayer2.stroke();
                    } else if (input.isBorderRequired) {
                        if (!RDSASettings.isCustomFeature()) {
                            serviceReturnObj.setErrorCode("RDSA-101");
                            serviceReturnObj.setErrorMessage("Invalid Licence - " + "for custom features");
                            return serviceReturnObj;
                        }
                        signatureAppearance.getAppearance(1);
                        PdfTemplate sigAppLayer2 = signatureAppearance.getLayer(2);
                        Rectangle BorderRect = sigAppLayer2.getBoundingBox();
                        sigAppLayer2.setRGBColorFill(255, 0, 0);
                        sigAppLayer2.setLineWidth(0.5f);
                        sigAppLayer2.rectangle(BorderRect.LEFT - 3f, BorderRect.BOTTOM - 1f, BorderRect.getWidth() - 2f, BorderRect.getHeight() - 2.5f);
                        sigAppLayer2.stroke();
                    }
                    HashMap<PdfName, Integer> exc = new HashMap<>();
                    exc.put(PdfName.CONTENTS, contentEstimated * 2 + 2);
                    signatureAppearance.preClose(exc);
                    InputStream is1 = signatureAppearance.getRangeStream();
                    byte[] data = IOUtils.toByteArray(is1);
                    Security.addProvider(new emCastleProvider());
                    MessageDigest digest = MessageDigest.getInstance("SHA256", "EM");
                    digest.update(data);
                    byte[] hash = digest.digest();
                    String hashData = new String(Base64.encode(hash));
                    byte[] hashdata = Base64.decode(hashData);
                    String hexHashDocument = Hex.toHexString(hashdata);
//                        ReturnDocument returnDocument = new ReturnDocument(hexHashDocument, docID, tempFilePath, signatureAppearance, input.getDocType());
                    ReturnDocument returnDocument = new ReturnDocument(docID, tempFilePath, hexHashDocument, signatureAppearance, useMemoryStream, bos);
                    returnDocuments.add(returnDocument);
                    docID++;

                } catch (DocumentException | IOException | NumberFormatException | NoSuchAlgorithmException | NoSuchProviderException e) {
                    LOGGER.warning("" + e);
                    returnDocuments.add(new ReturnDocument(0, "RDSA-105", "error while creating document hash - " + e.getLocalizedMessage()));
                }
//                } else {
//                    
//                        String tempFilePath = tempFolder + File.separator + transactionID + "_" + docID ;
//                        byte[] decodePDF = Base64.decode(input.getDocBase64());
////                        byte[] data = IOUtils.toByteArray(is1);
//                         FileOutputStream fos = new FileOutputStream(tempFilePath);
//                         fos.write(decodePDF);
//                         fos.flush();
//                         fos.close();
//                         
//                        Security.addProvider(new BouncyCastleProvider());
//                        MessageDigest digest = MessageDigest.getInstance("SHA256", "BC");
//                        digest.update(decodePDF);
//                        byte[] hash = digest.digest();
//                        String hashData = new String(Base64.encode(hash));
//                        byte[] hashdata = Base64.decode(hashData);
//                        String hexHashDocument = Hex.toHexString(hashdata);
//
//                        ReturnDocument returnDocument = new ReturnDocument(hexHashDocument, docID, tempFilePath, null, input.getDocType());
//                        returnDocuments.add(returnDocument);
//                        docID++;
//                    
//                }
            }
            if (RDSAUtility.allDocumentHaveError(returnDocuments)) {
                serviceReturnObj.setTransactionID(transactionID);
                serviceReturnObj.setErrorCode("RDSA-105");
                serviceReturnObj.setStatus(0);
                serviceReturnObj.setReturnDocuments(returnDocuments);
                serviceReturnObj.setErrorMessage("error while creating document hash");
                for (ReturnDocument rd : returnDocuments) {
                    if (!RDSAUtility.isNullOrEmpty(rd.getErrorMessage())) {
                        if (!rd.getErrorMessage().equalsIgnoreCase("error while creating document hash")) {
                            serviceReturnObj.setErrorMessage(rd.getErrorMessage());
                            break;
                        }
                    }
                }
                return serviceReturnObj;
            }
            String requestXML = RDSAUtility.generateRequestXML(returnDocuments, keyID, accessKey, transactionID, timeStamp);
            serviceReturnObj.setRequestXML(requestXML);
            String URLEncodedsignedRequestXML = URLEncoder.encode(requestXML, "UTF-8");
            String responseXML = "";
            try {
                responseXML = HttpsConnection.excutePostHttpsXml(RDSASettings.getRDSAURL(), URLEncodedsignedRequestXML, RDSASettings.getProxyIP(), RDSASettings.getProxyPort(), RDSASettings.isIsProxyRequired());
            } catch (Exception e) {
                serviceReturnObj.setErrorCode("RDSA-107");
                serviceReturnObj.setErrorMessage("Web exception while calling eSign API - " + e.getMessage());
                return serviceReturnObj;
            }

            if (responseXML.isEmpty()) {
                serviceReturnObj.setErrorCode("RDSA-108");
                serviceReturnObj.setErrorMessage("Empty response XML from API.");
                return serviceReturnObj;
            }
            serviceReturnObj.setResponseXML(responseXML);
            Document doc = RDSAUtility.convertStringToDocument(responseXML);
            if (doc == null) {
                serviceReturnObj.setErrorCode("RDSA-109");
                serviceReturnObj.setErrorMessage("Invalid ResponseXML");
                return serviceReturnObj;
            }
            XPath xPath = XPathFactory.newInstance().newXPath();
            String status = RDSAUtility.GetXpathValue(xPath, "/SignDocResp/@status", doc);
            ArrayList<ReturnDocument> docsToReturn = new ArrayList<>();
            if (!status.equals("1")) {
                for (ReturnDocument rd : returnDocuments) {
                    PdfDictionary dic2 = new PdfDictionary();
                    byte[] paddedSig = {1};
                    dic2.put(PdfName.CONTENTS, new PdfString(paddedSig).setHexWriting(true));
                    rd.getSignatureAppreance().close(dic2);
                }
                String errormessage = RDSAUtility.GetXpathValue(xPath, "/SignDocResp/@errorMessage", doc);
                String errorCode = RDSAUtility.GetXpathValue(xPath, "/SignDocResp/@errorCode", doc);
                serviceReturnObj.setErrorCode(errorCode);
                serviceReturnObj.setErrorMessage("Error in response XML " + errormessage);
                return serviceReturnObj;
            }
//            NodeList signatureNodes = doc.getElementsByTagName("DocSignatures");
//            if (signatureNodes.getLength() <= 0) {
//                serviceReturnObj.setErrorCode("RDSA-110");
//                serviceReturnObj.setErrorMessage("No DocSignature node in XML");
//                return serviceReturnObj;
//            }

            NodeList tempNodeList = doc.getElementsByTagName("DocSignatures");
            if (tempNodeList.getLength() <= 0) {
                throw new IllegalArgumentException("No document signatures found in response xml");
            }
            if (tempNodeList.item(0) == null) {
                throw new IllegalArgumentException("No document signatures found in response xml");
            }

            NodeList docSignatureNodes = tempNodeList.item(0).getChildNodes();
            for (int itrCount = 0; itrCount < docSignatureNodes.getLength(); itrCount++) {
                try {
                    Node signatureNode = docSignatureNodes.item(itrCount);
                    if (signatureNode.getNodeType() != Node.ELEMENT_NODE) {
                        continue;
                    }
                    Element sigElement = (Element) signatureNode;
                    String docIDd = sigElement.getAttribute("id");
                    String errorCode = sigElement.getAttribute("errorCode");
                    String errorMessage = sigElement.getAttribute("errorMessage");
                    int docId = 0;
                    if (RDSAUtility.tryParseInt(docIDd)) {
                        docId = Integer.parseInt(docIDd);
                    }
                    ReturnDocument returnDocument = RDSAUtility.getReturnDocumentById(docId, returnDocuments);
                    if (returnDocument == null) {
                        docsToReturn.add(new ReturnDocument(0, "RDSA-113", "Unable to get document from temp path", docId));
                        continue;
                    }
                    if (!RDSAUtility.isNullOrWhitespace(returnDocument.getErrorMessage())) {
                        docsToReturn.add(returnDocument);
                        continue;
                    }
                    if (!(errorCode.isEmpty() && errorMessage.isEmpty())) {
                        returnDocument.setErrorMessage(errorMessage);
                        returnDocument.setErrorCode(errorCode);
                        returnDocument.setStatus(0);
                        docsToReturn.add(returnDocument);
                    } else {
                        String PKCS7ResponseBase64 = RDSAUtility.getCharacterDataFromElement(sigElement);
//                        String signedHash = DocumentSignature.InnerText;
                        PdfSignatureAppearance pdfSignatureAppearance = returnDocument.getSignatureAppreance();
                        byte[] sigbytes = org.emcastle.util.encoders.Base64.decode(PKCS7ResponseBase64);
                        byte[] paddedSig = new byte[contentEstimated];
                        System.arraycopy(sigbytes, 0, paddedSig, 0, sigbytes.length);
                        PdfDictionary dic2 = new PdfDictionary();
                        dic2.put(PdfName.CONTENTS, new PdfString(paddedSig).setHexWriting(true));
                        pdfSignatureAppearance.close(dic2);
                        String signedPDFBase64;
                        if (useMemoryStream) {
                            signedPDFBase64 = Base64.toBase64String(returnDocument.getByteArrayOutputStream().toByteArray());
                        } else {
                            signedPDFBase64 = Base64.toBase64String(Files.readAllBytes(Paths.get(returnDocument.getTempFilePath())));
                        }
                        returnDocument.setSignedDocument(signedPDFBase64);
                        returnDocument.setStatus(Status.Success.getVal());
                        returnDocument.setSignatureAppreance(null);
                        docsToReturn.add(returnDocument);
                    }
                } catch (Exception e) {
                    try {
                        for (ReturnDocument rd : returnDocuments) {
                            PdfDictionary dic2 = new PdfDictionary();
                            byte[] paddedSig = {1};
                            dic2.put(PdfName.CONTENTS, new PdfString(paddedSig).setHexWriting(true));
                            rd.getSignatureAppreance().close(dic2);
                        }
                        LOGGER.warning("" + e);
                        docsToReturn.add(new ReturnDocument(Status.Failure.getVal(), "RDSA-113", "Unable to complete signature - " + e.getMessage() + e.toString()));
                    } catch (Exception ex) {
                        throw ex;
                    }
                    continue;
                }
            }
            serviceReturnObj.setReturnDocuments(docsToReturn);
            serviceReturnObj.setStatus(RDSAUtility.allDocumentHaveError(docsToReturn) ? Status.Failure.getVal() : Status.Success.getVal());

            return serviceReturnObj;
        } catch (Exception ex) {
//            ex.printStackTrace();
            LOGGER.warning("" + ex);

            serviceReturnObj.setErrorCode("RDSA-999");
            serviceReturnObj.setErrorMessage("Something went wrong : " + ex.getMessage());
            return serviceReturnObj;
        }
    }

    private static String reformatPagelevelCoordinates(String pageLevelCoordinates, int totalPages) {
        String[] plArray = pageLevelCoordinates.split(";");
        ArrayList<String> newPageLevel = new ArrayList<>();
        for (String pl : plArray) {
            if (pl.isEmpty()) {
                continue;
            }
            String pageNumber = pl.split("-")[0];
            String coordinates = pl.split("-")[1];
            switch (pageNumber.trim().toLowerCase()) {
                case "l": {
                    newPageLevel.add(totalPages + "-" + coordinates);
                    break;
                }
                case "all": {
                    for (int i = 1; i <= totalPages; i++) {
                        newPageLevel.add(i + "-" + coordinates);
                    }
                    break;
                }
                case "sl": {
                    newPageLevel.add((totalPages - 1) + "-" + coordinates);
                    break;
                }
                case "f": {
                    newPageLevel.add("1-" + coordinates);
                    break;
                }
                case "s": {
                    newPageLevel.add("2-" + coordinates);
                    break;
                }
                default:
                    newPageLevel.add(pl);
                    break;
            }
        }
        return String.join(";", newPageLevel);
    }
}
