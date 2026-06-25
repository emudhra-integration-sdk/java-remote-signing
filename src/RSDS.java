
import com.emudhra.RDSA.AdvanceSignature;
import com.emudhra.RDSA.ColoredGraphicInputs;
import com.emudhra.RDSA.Enums;
import com.emudhra.RDSA.RDSAInput;
import com.emudhra.RDSA.RDSAInputBuilder;
import com.emudhra.RDSA.RemoteSigning;
import com.emudhra.RDSA.ReturnDocument;
import com.emudhra.RDSA.ServiceReturn;
import esign.text.pdf.codec.Base64;
import java.awt.Desktop;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.UUID;

public class RSDS {

    // 1001
    public static void main(String[] args) {

        // Configuration
        // Values previously read from the license file are now supplied directly.
        String clientId = "your-client-id";
        String rdsaUrl = "https://your-esign-api-endpoint";
        String KeyID = "YfMGUiqd";
        String accessKey = "e78648f7d1ab454d8ba81feab6387e09";
        String docBase64 = getBase64Document("D:\\3test pdfs\\Test.pdf");
        String ImageBase64 = getBase64Img("C:\\Users\\21701\\Downloads\\MicrosoftTeams-image (3).png");
//        String ImageBase64 = getBase64Img("D:\\source\\eMudhra_Demo_Portal\\eSignASPDemoV2\\src\\main\\resources\\static\\images\\emudhra-logo111.png");
//        String ImageBase64 = getBase64Img("D:\\env\\eSign\\emudhra-logo.png");
        String saveDir = "C:\\Users\\21701\\Downloads\\testing\\";

        int[] rightBorder = {0, 0, 0};
        int[] leftBorder = {0, 0, 0};
        ColoredGraphicInputs coloredGraphicInputs = new ColoredGraphicInputs();
        coloredGraphicInputs.setLeftBorder(leftBorder);
        coloredGraphicInputs.setRightBorder(rightBorder);
        AdvanceSignature advanceSignature = new AdvanceSignature();
        advanceSignature.setImagebase64(ImageBase64);
        advanceSignature.setLeftSideText("hewuhef");
        advanceSignature.setRightSideText("dcijcn");
        // Input setup
        RDSAInput Input = RDSAInputBuilder.builder(docBase64)
                .setAppearanceType(Enums.AppearanceType.BackgroundImage)
                .setSignatureImage(ImageBase64)
                .setSignedBy("Abhishek Bs")
                .setReason("Invoice Signing")
                .setLocation("Bengaluru, India")
                .setPageTobeSigned(Enums.Page.ALL)
                .setCoordinates(Enums.Coordinates.Top_Center)
                .setColoredGraphicInputs(coloredGraphicInputs)
                .setIsBorderRequired(true)
                .setAdvanceSignature(advanceSignature)
                                .setPageLevelCoordinates("1-207,633,377,703")
                .build();

        ArrayList<RDSAInput> Input1 = new ArrayList<>();
        Input1.add(Input);

        String txnID = UUID.randomUUID().toString().replace("-", "");
        RemoteSigning signing = new RemoteSigning(clientId, rdsaUrl);

        ServiceReturn serviceReturn = signing.sign(KeyID, accessKey, txnID, "", Input1);

        //Saving signed pdf
        File saveInDir = new File(saveDir);
        if (!saveInDir.exists()) {
            saveInDir.mkdirs();
            System.out.println("featureType Folder Created");
        }

        if (serviceReturn.getStatus() == 1) {
            int i = 0;
            for (ReturnDocument returnDocument : serviceReturn.getReturnDocuments()) {
                if (returnDocument.getStatus() == 1) {
                    try (FileOutputStream fos = new FileOutputStream(saveDir + txnID + "_" + i + ".pdf");) {
                        fos.write(Base64.decode(returnDocument.getSignedDocument()));
                    } catch (IOException e) {
                        e.printStackTrace();
                    } finally {
                        try {
                            Desktop.getDesktop().open(new File(saveDir + txnID + "_" + i + ".pdf"));
                        } catch (IOException ex) {
                            System.err.println(ex);

                        }
                    }
                    i++;

                } else {
                    System.out.println(returnDocument.getErrorMessage());

                }
            }

        } else {
            System.out.println(serviceReturn.getErrorMessage());

        }
    }

    //Supporting method
    public static String getBase64Document(String path) {
        String docBase64 = "";
        try {
            File file = new File(path);
            InputStream inputStream = new FileInputStream(file);
            byte[] documentBytes = new byte[(int) file.length()];
            inputStream.read(documentBytes);
            docBase64 = Base64.encodeBytes(documentBytes);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return docBase64;
    }

    public static String getBase64Img(String path) {
        byte[] buf = null;
        String apperanceBackgroundImage = "";
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(path))) {
            int numByte = in.available();
            buf = new byte[numByte];
            in.read(buf);
            apperanceBackgroundImage = Base64.encodeBytes(buf);

        } catch (FileNotFoundException ex) {
            System.out.println(ex);;
        } catch (IOException ex) {
            System.out.println(ex);;
        }
        return apperanceBackgroundImage;
    }

}
