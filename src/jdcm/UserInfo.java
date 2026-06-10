/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2006/03/08 18:15:14 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/UserInfo.java,v $
 *
 *  CVS Revision:	$Revision: 1.11 $
 *  
 */

package jdcm;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;

final class UserInfo {
	private MaximunLength maximunLength;
    private ImplementationClass implementationClass;
    private ImplementationVersion implementationVersion;
	private OperationWindows operationWindows;
	private UserIdentityNegotiation userIdentityNegotiation;
	
	private HashMap<String,RoleSelection> vRoleSelection = null;
	private HashMap<String, ExtendedNegotiation> vExtendedNegotiation = null;
	private HashMap<String, CommonExtendedNegotiation> vCommonExtendedNegotiation = null;
	private HashMap<String, String> vAcceptedRoleSelection = null;

	// SCP
	UserInfo() {		
	}

	// SCU
	UserInfo(int maximunLength,String implementationClass,String implementationVersion,HashMap<String,String> vRoleSelection) {
		this.maximunLength = new MaximunLength(maximunLength);
		this.implementationClass = new ImplementationClass(implementationClass);
		this.implementationVersion = new ImplementationVersion(implementationVersion);
		//
		if (vRoleSelection != null){
			RoleSelection roleSelection;
			String SOPClassUID;
			String value;
			this.vRoleSelection = new HashMap<String,RoleSelection>();
			vAcceptedRoleSelection = new HashMap<String, String>();
			for (Iterator<String> i = vRoleSelection.keySet().iterator();i.hasNext();) {
				SOPClassUID = i.next();
				value = (String)vRoleSelection.get(SOPClassUID);
				try{
					roleSelection = new RoleSelection(SOPClassUID,value);
					this.vRoleSelection.put(SOPClassUID,roleSelection);
				} catch(IllegalArgumentException ex){
					StaticProperties.out.println(ex.getMessage());
				}
			}
		}
		//
	}
	
	String getImplementationClassPeer() {
		if (implementationClass != null){
			return implementationClass.getUIDPeer();
		} else {
			return "";			
		}
	}

	String getImplementationVersionPeer() {
		if (implementationVersion != null){
			return implementationVersion.getUIDPeer();			
		} else {
			return "";
		}
	}

	int getMaximunLengthPeer() {
		if (maximunLength != null){
			return maximunLength.getMaximunLengthPeer();
		} else {
			return 0;
		}
	}
	
	HashMap<String, RoleSelection> getVRoleSelection(){
		return vRoleSelection;
	}
	
	HashMap<String, String> getAcceptedRoleSelection() {
		return vAcceptedRoleSelection;
	}

	void readRQ(ReadBuffer readBuffer) throws IOException{
		int inLength = 0,type;

		if (readBuffer.read() == 0x50)
			readBuffer.read(); //reserved

		int length = readBuffer.read2Int();

		while(inLength < length) {
			type = readBuffer.read(); // type
			if (type == 0x51) {
				maximunLength = new MaximunLength();
				maximunLength.readRQ(readBuffer);
				inLength += maximunLength.getLength();
			} else if (type == 0x52) {
				implementationClass = new ImplementationClass();
				implementationClass.readRQ (readBuffer);
				inLength += implementationClass.getLengthPeer();
			} else if (type == 0x55){
				implementationVersion = new ImplementationVersion();
				implementationVersion.readRQ (readBuffer);
				inLength += implementationVersion.getLengthPeer();
			} else if (type == 0x53){
	    		operationWindows = new OperationWindows();
	    		operationWindows.readRQ (readBuffer);
	    		inLength += operationWindows.getLengthPeer();
	    	} else if (type == 0x54){
	    		if (vRoleSelection == null){
					vRoleSelection = new HashMap<String, RoleSelection>();
	    		}
				RoleSelection roleSelection = new RoleSelection();
	    		roleSelection.readRQ (readBuffer);
	    		inLength += roleSelection.getLengthPeer();
	    		vRoleSelection.put(roleSelection.getSOPClassUID(),roleSelection);
	    	} else if (type == 0x56){
	    		if (vExtendedNegotiation == null){
	    			vExtendedNegotiation = new HashMap<String, ExtendedNegotiation>();
	    		}
	    		ExtendedNegotiation extendedNegotiation = new ExtendedNegotiation();
	    		extendedNegotiation.readRQ(readBuffer);
	    		inLength += extendedNegotiation.getLengthPeer();
	    		vExtendedNegotiation.put(extendedNegotiation.getSOPClassUID(),extendedNegotiation);
	    	} else if (type == 0x57){
	    		if (vCommonExtendedNegotiation == null){
	    			vCommonExtendedNegotiation = new HashMap<String, CommonExtendedNegotiation>();
	    		}
	    		CommonExtendedNegotiation commonExtendedNegotiation = new CommonExtendedNegotiation();
	    		commonExtendedNegotiation.readRQ(readBuffer);
	    		inLength += commonExtendedNegotiation.getLengthPeer();
	    		vCommonExtendedNegotiation.put(commonExtendedNegotiation.getSOPClassUID(),commonExtendedNegotiation);
			} else if (type == 0x58){ 
				userIdentityNegotiation = new UserIdentityNegotiation();
				userIdentityNegotiation.readRQ (readBuffer);
	    		inLength += userIdentityNegotiation.getLengthPeer();
			} else {
	    		throw new IOException("Unknown User Information: "+Integer.toHexString(type)); 
	    	}
		}		
	}

	void writeRPS(WriteBuffer writeBuffer) throws IOException{		
		writeBuffer.write(0x50);
		writeBuffer.write(0x00);
		writeBuffer.write2Int(getLength()-4);
		
		if (maximunLength != null) 
			maximunLength.writeRPS(writeBuffer);

		if (implementationClass != null) 
			implementationClass.writeRPS(writeBuffer);

		if (implementationVersion != null) 
			implementationVersion.writeRPS(writeBuffer);
		
		if(vRoleSelection != null){
			for (Iterator<RoleSelection> i = vRoleSelection.values().iterator() ; i.hasNext() ;) {
				i.next().writeRPS(writeBuffer);
			}			
		}	
	}

	void writeRQ(WriteBuffer writeBuffer) throws IOException{
		writeBuffer.write(0x50);
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(getLength()-4);

		if (maximunLength != null) 
			maximunLength.writeRQ(writeBuffer);			

		if (implementationClass != null) 
			implementationClass.writeRQ(writeBuffer);

		if (implementationVersion != null) 
			implementationVersion.writeRQ(writeBuffer);
			
		if (vRoleSelection != null){
			for (Iterator<RoleSelection> i = vRoleSelection.values().iterator() ; i.hasNext() ;) {
				i.next().writeRQ(writeBuffer);
			}			
		}
	}

	void readRPS(ReadBuffer readBuffer) throws IOException {
		readBuffer.read ();
		readBuffer.read ();
		int length = readBuffer.read2Int ();
		
		int tmp = 0;
		while(length > tmp) {
			int type = readBuffer.read ();
			if (type == 0x51){
				if (maximunLength != null) {
					maximunLength.readRPS(readBuffer);			
					tmp += maximunLength.getLength ();
				}
			} else if (type == 0x52){
				if (implementationClass != null) {
					implementationClass.readRPS(readBuffer);
					tmp += implementationClass.getLengthPeer ();
				}
			} else if (type == 0x55){			
				if (implementationVersion != null) {
					implementationVersion.readRPS(readBuffer);
					tmp += implementationVersion.getLengthPeer ();
				}
			} else if (type ==  0x54){			
				RoleSelection roleSelection = new RoleSelection();
				roleSelection.readRPS(readBuffer);
				tmp += roleSelection.getLengthPeer ();
				String SOPClassUID =  roleSelection.getSOPClassUID();
				vRoleSelection.put(SOPClassUID,roleSelection);
				// TODO vAcceptedRoleSelection in proxy
				vAcceptedRoleSelection.put(SOPClassUID,roleSelection.getRole());
			} else {
				throw new IOException("Unknown User Information: "+Integer.toHexString(type));
			}
		}
	}

	int getLength() {
		int length = 4;

		if (maximunLength != null)
			length += maximunLength.getLength();

		if (implementationClass != null)
			length += implementationClass.getLength();

		if (implementationVersion != null)
			length += implementationVersion.getLength();

		if (vRoleSelection != null){
			for (Iterator<RoleSelection> i = vRoleSelection.values().iterator() ; i.hasNext() ;) {
				length += i.next().getLength();
			}			
		}

    	return length;		
	}

	int getLengthPeer() {
		int length = 4;

		if (maximunLength != null)
			length += maximunLength.getLength();

		if (implementationClass != null)
			length += implementationClass.getLengthPeer();

		if (implementationVersion != null)
			length += implementationVersion.getLengthPeer();


		if (vRoleSelection != null){
			for (Iterator<RoleSelection> i = vRoleSelection.values().iterator() ; i.hasNext() ;) {
				length += i.next().getLengthPeer();
			}			
		}
		
		if (operationWindows != null) 
			length += operationWindows.getLengthPeer();

		if (vExtendedNegotiation != null){
			for (Iterator<ExtendedNegotiation> i = vExtendedNegotiation.values().iterator() ; i.hasNext() ;) {
				length += i.next().getLengthPeer();
			}			
		}
		
		if (vCommonExtendedNegotiation != null){
			for (Iterator<CommonExtendedNegotiation> i = vCommonExtendedNegotiation.values().iterator() ; i.hasNext() ;) {
				length += i.next().getLengthPeer();
			}			
		}
		
		if (userIdentityNegotiation != null)
			length += userIdentityNegotiation.getLengthPeer();
		
		return length;		
	}

	public String toString() {
		String str = "User info: "+StaticProperties.ln;

		if (maximunLength != null)
			str += maximunLength.toString ()+StaticProperties.ln;

		if (implementationClass != null)
			str += implementationClass.toString ()+StaticProperties.ln;

		if (implementationVersion != null)
			str += implementationVersion.toString ()+StaticProperties.ln;

		if (vRoleSelection != null){
			for (Iterator<RoleSelection> i = vRoleSelection.values().iterator() ; i.hasNext() ;) {
				str += i.next().toString();
			}			
		}
		
		// Unsupported
		if (operationWindows != null)
			str += operationWindows.toString ()+StaticProperties.ln;
		
		if (vExtendedNegotiation != null){
			for (Iterator<ExtendedNegotiation> i = vExtendedNegotiation.values().iterator() ; i.hasNext() ;) {
				str += i.next().toString();
			}			
		}

		if (vCommonExtendedNegotiation != null){
			for (Iterator<CommonExtendedNegotiation> i = vCommonExtendedNegotiation.values().iterator() ; i.hasNext() ;) {
				str += i.next().toString();
			}			
		}
		
		if (userIdentityNegotiation != null)
			str += userIdentityNegotiation.toString() + StaticProperties.ln;
		
		return str;
	}	
}

final class OperationWindows{
	
	private int maxOpInvoked;
	private int maxOpPerformed;	

	// SCP
	public OperationWindows() {
	}

	public void readRQ(ReadBuffer readBuffer) throws IOException {
		readBuffer.read(); // reserved
		readBuffer.read2Int();
		maxOpInvoked =  readBuffer.read(); // MaxOp invoked
		maxOpPerformed = readBuffer.read(); // Max ope Performed	
	}

	public int getLengthPeer() {
		return 8;
	}

	public String toString() {
		String str = "Maximun operations Invoked        ["+maxOpInvoked+"]"+StaticProperties.ln;
		str += "Maximun operations Performed            ["+maxOpPerformed+"]";
		return str;
	}	
}

final class RoleSelection{
	private String SOPClassUID;
	private int SCURole;
	private int SCPRole;
	private int length;
	private int lengthPeer;
	
	// SCP
	RoleSelection() { 
	}

	// SCU
	RoleSelection(String SOPClassUID,String role){
		this.SOPClassUID = SOPClassUID;
		length = SOPClassUID.length() + 4;
		if (A_Associate.ROLE_SCU.equals(role)){
			SCURole = 1;SCPRole = 0;			
		} else if (A_Associate.ROLE_SCP.equals(role)){
			SCURole = 0;SCPRole = 1;			
		} else if (A_Associate.ROLE_BOTH.equals(role)){
			SCURole = 1;SCPRole = 1;
		} else {
			throw new IllegalArgumentException("Role no accepted: "+role);
		}
	}
	
	void readRQ(ReadBuffer readBuffer) throws IOException{
		int UIDlength;
		readBuffer.read(); // reserved
		lengthPeer = readBuffer.read2Int();//length  	
		UIDlength = readBuffer.read2Int(); //SOPClass UID length
		SOPClassUID = readBuffer.readString(UIDlength);
		SCURole = readBuffer.read();
		SCPRole = readBuffer.read();
		length = lengthPeer; 	
	}

	void writeRPS(WriteBuffer writeBuffer) throws IOException {
		int UIDlength = SOPClassUID.length();		
		writeBuffer.write(0x54); // type		
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(length);
		writeBuffer.write2Int(UIDlength);
		writeBuffer.writeString(SOPClassUID);
		writeBuffer.write(SCURole);
		writeBuffer.write(SCPRole);				
	}
	
	void writeRQ(WriteBuffer writeBuffer) throws IOException {
		int UIDlength = SOPClassUID.length();
		writeBuffer.write(0x54); // type		
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(UIDlength+4);
		writeBuffer.write2Int(UIDlength);
		writeBuffer.writeString(SOPClassUID);
		writeBuffer.write(SCURole);
		writeBuffer.write(SCPRole);		
	}

	void readRPS(ReadBuffer readBuffer) throws IOException {
		int UIDlength;
		readBuffer.read (); // reserved
		lengthPeer = readBuffer.read2Int ();
		UIDlength = readBuffer.read2Int();
		SOPClassUID = readBuffer.readString (UIDlength);

		SCURole = readBuffer.read (); // SCU role
		SCPRole = readBuffer.read (); // SCP role
	}

	int getLengthPeer(){
		return lengthPeer+4;
	}
	
	String getSOPClassUID() {
		return SOPClassUID;
	}

	int getLength(){
		return length+4;
	}		
	
	int getSCURole(){
		return SCURole;
	}
	
	int getSCPRole() {
		return SCPRole;
	}

	void setSCURole(int SCURole){
		this.SCURole = SCURole;
	}
	
	void setSCPRole(int SCPRole) {
		this.SCPRole = SCPRole; 
	}	

	String getRole(){
		if ((SCURole == 1) && (SCPRole == 0)){
			return A_Associate.ROLE_SCU;
		} else if ((SCURole == 0) && (SCPRole == 1)) {
			return A_Associate.ROLE_SCP;
		} else if ((SCURole == 1) && (SCPRole == 1)){
			return A_Associate.ROLE_BOTH;
		} else {
			return "";
		}		
	}
	
	public String toString() {
		String str = " Role                                   ["+StaticProperties.getUIDDescription(SOPClassUID)+"] "+getRole();
		return str;
	}
}

final class ExtendedNegotiation {
	private String SOPClassUID;
	private int lengthPeer;

	
	//SCP
	ExtendedNegotiation(){		
	}
	
	void readRQ(ReadBuffer readBuffer) throws IOException {
		int UIDlength;
		readBuffer.read(); // reserved
		lengthPeer = readBuffer.read2Int();//length  	
		UIDlength = readBuffer.read2Int(); //SOPClass UID length
		SOPClassUID = readBuffer.readString(UIDlength);
		readBuffer.readBytes(lengthPeer - UIDlength-2); // Unsupported Extended Negotiation
	}
	
	int getLengthPeer(){
		return lengthPeer+4;
	}

	String getSOPClassUID() {
		return SOPClassUID;
	}
	
	public String toString(){
		String str = " Extended Negotiation       ["+SOPClassUID+"]";
		return str;
	}
}

final class CommonExtendedNegotiation {
	private String SOPClassUID;
	private int lengthPeer;
	
	//SCP
	CommonExtendedNegotiation(){		
	}
	
	void readRQ(ReadBuffer readBuffer) throws IOException {
		int UIDlength;
		readBuffer.read(); // Sub-item-version
		lengthPeer = readBuffer.read2Int();//length
		UIDlength = readBuffer.read2Int(); //SOPClass UID length
		SOPClassUID = readBuffer.readString(UIDlength);
		readBuffer.readBytes(lengthPeer - UIDlength-2); // Unsupported Extended Negotiation		
	}
	
	int getLengthPeer(){
		return lengthPeer+4;
	}

	String getSOPClassUID() {
		return SOPClassUID;
	}
	
	public String toString(){
		String str = "Common Extended Negotiation       ["+SOPClassUID+"]";
		return str;
	}
}

final class UserIdentityNegotiation
{
	private int lengthPeer;
	private int userIndetityType;
	
	//SCP
	UserIdentityNegotiation() {		
	}
	
	void readRQ(ReadBuffer readBuffer) throws IOException {
		readBuffer.read(); // Sub-item-version
		lengthPeer = readBuffer.read2Int();//length
		userIndetityType = readBuffer.read();
		readBuffer.readBytes(lengthPeer-1);
	}
	
	int getLengthPeer(){
		return lengthPeer + 4;
	}
	
	public String toString(){
		String str = "User Identity Negotiation      Type ["+userIndetityType+"]";
		return str;
	}	
}