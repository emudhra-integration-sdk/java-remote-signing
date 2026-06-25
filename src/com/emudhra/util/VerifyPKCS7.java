package com.emudhra.util;


import com.emudhra.RDSA.RDSALoggerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Security;
import java.security.cert.CertSelector;
import java.security.cert.CertStore;
import java.security.cert.CertStoreException;
import java.security.cert.X509Certificate;
import java.util.Collection;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.emcastle.cms.CMSException;
import org.emcastle.cms.CMSSignedData;
import org.emcastle.cms.SignerInformation;
import org.emcastle.cms.SignerInformationStore;
import org.emcastle.jce.provider.emCastleProvider;

/**
 * @author 20323
 *
 *
 */

public class VerifyPKCS7 {

    private static Logger logger = RDSALoggerFactory.getLogger(VerifyPKCS7.class);

    public static boolean verify(byte[] signedBytes) {

        CMSSignedData cmsSignedData = null;
        boolean result = false;

        try {
            cmsSignedData = new CMSSignedData(signedBytes);

        } catch (CMSException e) {
            logger.warning("fault in generating bouncy castle's cms signed data");

        }

        CertStore certStore = null;
        try {
            Security.addProvider(new emCastleProvider());
            certStore = cmsSignedData.getCertificatesAndCRLs("Collection", "EM");

        } catch (NoSuchAlgorithmException e) {
            e.getLocalizedMessage();
        } catch (NoSuchProviderException e) {
            logger.warning(e.getLocalizedMessage());

        } catch (CMSException e) {
            logger.warning("couldn't verify with signature pkcs7bc");

        }

        SignerInformationStore signerStore = cmsSignedData.getSignerInfos();

        Collection<?> signers = signerStore.getSigners();

        Iterator<?> signersIterator = signers.iterator();

        while (signersIterator.hasNext()) {

            boolean verifiedStatus = false;
            X509Certificate cert = null;
            SignerInformation signer = (SignerInformation) signersIterator.next();

            Collection<?> certCollection = null;
            try {
                certCollection = certStore.getCertificates((CertSelector) signer.getSID());
            } catch (CertStoreException ex) {
                java.util.logging.Logger.getLogger(VerifyPKCS7.class.getName()).log(Level.SEVERE, null, ex);
            }

            if (certCollection.isEmpty()) {

            } else {
                Iterator<?> certIt = certCollection.iterator();
                while (certIt.hasNext()) {
                    cert = (X509Certificate) certIt.next();

                    try {
                        verifiedStatus = signer.verify(cert.getPublicKey(), "BC");
                        logger.severe("verifiedStatus ----->" + verifiedStatus);
                        if (verifiedStatus == true) {
                            result = true;
                        } else {
                            result = false;
                        }
                    } catch (NoSuchAlgorithmException e) {

                    } catch (NoSuchProviderException e) {

                    } catch (CMSException e) {

                    }
                }
            }

        }
        return result;
    }
}
