package co.remiges.tech.ipcheckservice.util;

import org.jboss.logging.Logger;

import inet.ipaddr.AddressStringException;
import inet.ipaddr.IPAddress;
import inet.ipaddr.IPAddressSeqRange;
import inet.ipaddr.IPAddressString;

/**
 * This utility class checks an IP to be present in the range of IP address passed.
 * @author bhavyag
 */
public class IpRangeCheckUtil {
	
	private static final Logger LOG = Logger.getLogger(IpRangeCheckUtil.class);

	private IpRangeCheckUtil() {
	}
	
	/**
	 * This method checks IP against a range of IP passed.
	 * @param validIpList : IP range against which the IP is to be checked
	 * @param ipToBeValidated : IP which needs to be validated agains the range.
	 * @return true if IP is within range else false.
	 */
	public static boolean checkIP(String validIpList, String ipToBeValidated) {
		boolean isValid=false;
		if(ipToBeValidated==null) {
			return isValid;
		}

		// Normalize the IP to be validated
		IPAddress normalizedInputIP = normalizeIP(ipToBeValidated);
		if(normalizedInputIP == null) {
			LOG.error("Invalid IP address to validate: " + ipToBeValidated);
			return false;
		}

		for(String ip:validIpList.split(",")) {
			ip = ip.trim(); // Remove any whitespace

			// Skip blank entries
			if(ip.isBlank()) {
				continue;
			}

			// Check for wildcard - allow all IPv4 addresses
			if(ip.equals("*.*.*.*")) {
				return true;
			}

			if(ip.contains("-")) {
				// Handle IP range
				try {
					if(IpRangeCheck(ip.split("-"), ipToBeValidated)) {
						return true;
					}
				} catch (AddressStringException e) {
					LOG.error("Invalid IP range ["+ip+"] :: "+e.getLocalizedMessage());
				}
			} else {
				// Handle single IP (both IPv4 and IPv6)
				IPAddress whitelistIP = normalizeIP(ip);
				if(whitelistIP != null) {
					LOG.debug("Comparing normalized IPs - Input:["+normalizedInputIP+"]||Whitelist:["+whitelistIP+"]");

					// Direct comparison
					if(normalizedInputIP.equals(whitelistIP)) {
						return true;
					}
					// Check for localhost equivalence (127.0.0.1 ↔ ::1)
					else if(isLocalhostEquivalent(normalizedInputIP, whitelistIP)) {
						LOG.debug("Matched via localhost equivalence");
						return true;
					}
				}
			}
		}
		return isValid;
	}

	/**
	 * Normalizes an IP address string to its canonical form
	 * @param ipString IP address string to normalize
	 * @return Normalized IPAddress object or null if invalid
	 */
	private static IPAddress normalizeIP(String ipString) {
		if(ipString == null || ipString.isBlank()) {
			return null;
		}
		try {
			IPAddressString addressString = new IPAddressString(ipString.trim());
			IPAddress address = addressString.toAddress();
			// IPAddress object itself represents the normalized form
			return address;
		} catch (AddressStringException e) {
			LOG.error("Failed to normalize IP ["+ipString+"] :: "+e.getLocalizedMessage());
		}
		return null;
	}

	/**
	 * Checks if two IP addresses are localhost equivalents
	 * Handles IPv4 127.0.0.1 ↔ IPv6 ::1 equivalence
	 * @param ip1 First IP address
	 * @param ip2 Second IP address
	 * @return true if both are localhost (even if different versions)
	 */
	private static boolean isLocalhostEquivalent(IPAddress ip1, IPAddress ip2) {
		if(ip1 == null || ip2 == null) {
			return false;
		}
		return ip1.isLoopback() && ip2.isLoopback();
	}
	
	private static boolean IpRangeCheck(String ipRange[], String input) throws AddressStringException {
		if(ipRange.length!=2) {
			LOG.error("Invalid Range defined");
			return false;
		}else {
			
			return checkIPIsInGivenRange(input, ipRange[0], ipRange[1]);
		}
	}
	
	private static boolean checkIPIsInGivenRange (String inputIP, String rangeStartIP, String rangeEndIP) throws AddressStringException {		
	    IPAddress startIPAddress = new IPAddressString(rangeStartIP).getAddress();	    
	    IPAddress endIPAddress = new IPAddressString(rangeEndIP).getAddress();
	    IPAddressSeqRange ipRange = startIPAddress.toSequentialRange(endIPAddress);
	    IPAddress inputIPAddress = new IPAddressString(inputIP).toAddress();
	    return ipRange.contains(inputIPAddress);
	}
}
