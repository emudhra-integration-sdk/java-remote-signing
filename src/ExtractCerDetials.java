import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.CertificateParsingException;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.emcastle.asn1.x509.GeneralName;
import org.emcastle.asn1.x509.X509Name;
import org.emcastle.jce.PrincipalUtil;
import org.emcastle.jce.X509Principal;
import org.emcastle.util.encoders.Base64;
import org.emcastle.x509.extension.X509ExtensionUtil;

/**
 * 
 * @author 20323
 *
 * 
 */
public class ExtractCerDetials {
	
	private static List<String> getEmailFromCert(X509Certificate cert) throws CertificateException, CertificateParsingException, CertificateEncodingException {
		  List<String> res=new ArrayList<String>();
		  X509Principal subject=PrincipalUtil.getSubjectX509Principal(cert);
		  Iterator<?> addressIt=subject.getValues(X509Name.EmailAddress).iterator();
		  while (addressIt.hasNext()) {
		    String address=(String)addressIt.next();
		    res.add(address);
		  }
		  Iterator<?> subjectAltNamesIt=X509ExtensionUtil.getSubjectAlternativeNames(cert).iterator();
		  while (subjectAltNamesIt.hasNext()) {
		    List<?> altName=(List<?>)subjectAltNamesIt.next();
		    int type=((Integer)altName.get(0)).intValue();
		    if (type == GeneralName.rfc822Name) {
		      String address=(String)altName.get(1);
		      res.add(address);
		    }
		  }
		  return res;
		}
		 
	
	public static void main(String[] args) throws NoSuchAlgorithmException, NoSuchProviderException, IOException, CertificateException {
		
		// Public Key
		String certificatedata = "MIIFOzCCBCOgAwIBAgIEAJkYYzANBgkqhkiG9w0BAQsFADBzMQswCQYDVQQGEwJJTjEYMBYGA1UEChMPZU11ZGhyYSBMaW1pdGVkMR0wGwYDVQQLExRDZXJ0aWZ5aW5nIEF1dGhvcml0eTErMCkGA1UEAxMiZS1NdWRocmEgU3ViIENBIGZvciBPVFAgQ2xhc3MgMjAxNDAeFw0xNjA0MjcwNjUzNTVaFw0xNjA0MjcwNzIzNTVaMIIBFTFKMEgGA1UELQNBADM5NjY2Mjk4YjcxYzk1ODQ3MWVmZGI1ZGIyMGFkZTcxNzY3YzZjODNhYjVkMjEzZDJlMzk3NmUxMTVhZGUwOWQxDzANBgNVBAgTBlB1bmphYjEPMA0GA1UEERMGMTQ1MDAxMUkwRwYDVQQUE0A4YTliNzBmOWVhOGI1NmMwNmM1NmM3MjhjNDVlYTZlMWFmMWRlOWE4ZmIzNmFhMmMzMzkwNmM5NTQ2OTJlZDE0MSkwJwYDVQRBEyBkMDJmM2I5N2NkZDY0M2U4OGVlYjUyZDZiNzNjNTNhMTERMA8GA1UEChMIUGVyc29uYWwxDzANBgNVBAMTBk11bmlzaDELMAkGA1UEBhMCSU4wggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCTpsP0e5lbCH5DxPE4dA8dAE/MyEikyPMvRr824fbRVbwbgLf7bfYHVOYI+N7IyDIk0CEL+oyeeK2AspWZozEtUcTPNxd92BXsD7dYBFCVbQIeEQzyPSam0hh/mx5D7fRTSlFM+tbh6dwX4TQ6pP+wFMZ/ix+BMeH4Y98pvuyzPQ3q+7ajeWKLWz5bu0anvOoGuf5ZLmoRvnt6yNC9BFAUTMOS/KWHNi/aycQa6fzENSQLKzuvPfBJYTKvK4BIAMSmsZ0+reSJhgrPgLmAjSRRZtLyw2piWZwQaNAIKCBbknajYq8TfNqDor2BYnbLXu8h32zHI/8emh0KTH8adGD7AgMBAAGjggExMIIBLTALBgNVHREEBDACgQAwEwYDVR0jBAwwCoAIT0+4spMhuV0wHQYDVR0OBBYEFEI5KmXAButcN8kbMK/zmpVrM3DCMA4GA1UdDwEB/wQEAwIGwDCBgQYDVR0gBHoweDAkBgdggmRkAgQBMBkwFwYIKwYBBQUHAgIwCxoJT1RQIENsYXNzMFAGB2CCZGQBCAIwRTBDBggrBgEFBQcCARY3aHR0cDovL3d3dy5lLW11ZGhyYS5jb20vcmVwb3NpdG9yeS9jcHMvZS1NdWRocmFfQ1BTLnBkZjBWBggrBgEFBQcBAQRKMEgwRgYIKwYBBQUHMAKGOmh0dHBzOi8vd3d3LmUtbXVkaHJhLmNvbS9yZXBvc2l0b3J5L2NhY2VydHMvRVNCU0NBMjAxNC5jcnQwDQYJKoZIhvcNAQELBQADggEBACxlzsRdli6S0bfSdx6BMRPTDoeJ6yt0iUr60qDerk4lh8+ipBKk/lvJ+r5ID5e/JJDiN7Et9NSakUlI3jdUhEQnWyyS7Hks/p+4qQyIlD12IFUMGl5Vr1kBWdzaYNNchRKAcz2oYgMaE/0TEDanZV9rzvB0AffvmtXfwBFoUyBfAQQxP2LUFJ8FghTvCLVeus3llSMhDzZmbYRtkbUafe6g2GTkysqax35MTtYg8R3dBtkbdyXpjJp5680UfG7UTbbghSy9wS77sE8zl7VzFxPXN/bspC3RCHutJyOhqrbFVk8vk/oZ/pMgCTcUF61Hhnd+io3Rj2mHsFy2Bwg0bL4=";
		
        byte[] cerdata=Base64.decode(certificatedata);
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        ByteArrayInputStream bin=new ByteArrayInputStream(cerdata);
        java.security.cert.Certificate cert = cf.generateCertificate(bin);
        SimpleDateFormat sdf = new SimpleDateFormat();
        
        // Extract user details from Public Key
        
        X509Name subjectName = new X509Name(((X509Certificate) cert).getSubjectDN().getName());
        String commonName = (subjectName.getValues(X509Name.CN).size() > 0) ? subjectName.getValues(X509Name.CN).get(0).toString() : "Could not be retrieved";
        String serialNumber = ((X509Certificate) cert).getSerialNumber().toString();
        String issuedDate = sdf.format(((X509Certificate) cert).getNotBefore());
        String expiryDate = sdf.format(((X509Certificate) cert).getNotAfter());
        X509Name issuerX509Name = new X509Name(((X509Certificate) cert).getIssuerDN().getName());
        String issuerCommonName = (issuerX509Name.getValues(X509Name.CN).size() > 0) ? issuerX509Name.getValues(X509Name.CN).get(0).toString() : null;
        String country = (subjectName.getValues(X509Name.C).size() > 0) ? subjectName.getValues(X509Name.C).get(0).toString() : null;
        List<String> email = getEmailFromCert((X509Certificate) cert);
        System.out.println("email :" + email.remove(0));
   
        System.out.println("subjectName : "+ subjectName);
        System.out.println("commonName : "+ commonName);
        System.out.println("serialNumber : "+ serialNumber);
        System.out.println("issuedDate : "+ issuedDate);
        System.out.println("expiryDate : "+ expiryDate);
        System.out.println("issuerX509Name : "+ issuerX509Name);
        System.out.println("issuerCommonName : "+ issuerCommonName);
        System.out.println("country : "+ country);
        System.out.println("email : "+ email);
	}
}
