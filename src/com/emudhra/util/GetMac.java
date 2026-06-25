package com.emudhra.util;

import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
/**
 * @author 20323
 *
 * 
 */
public class GetMac
{
   public static String getMac()
   {
		
	   String macaddress = "";
       try {
           Enumeration<NetworkInterface> networks = NetworkInterface.getNetworkInterfaces();
           while (networks.hasMoreElements()) {
               NetworkInterface network = networks.nextElement();
               byte[] mac = network.getHardwareAddress();
               if (mac != null) {
                   StringBuilder sb = new StringBuilder();
                   for (int i = 0; i < mac.length; i++) {
                       sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
                   }
                   macaddress = macaddress + sb.toString() + "\n";
               }
           }
       } catch (SocketException e) {
           e.printStackTrace();
       }
		return macaddress;
	}
}
