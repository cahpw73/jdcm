/*
 *  You can use this software in any form and  for any  purpose,  provided
 *  that  this  copyright  notice  and license appear on all copies of the
 *  software.
 *
 *  THIS SOFTWARE IS MADE AVAILABLE, AS IS, AND WITHOUT WARRANTY REGARDING
 *  THE SOFTWARE,  ITS  PERFORMANCE,  ITS  MERCHANTABILITY  OR FITNESS FOR
 *  ANY  PARTICULAR  USE,  FREEDOM  FROM  ANY  COMPUTER  DISEASES  OR  ITS
 *  CONFORMITY  TO  ANY  SPECIFICATION.  THE ENTIRE RISK AS TO QUALITY AND
 *  PERFORMANCE OF THE SOFTWARE IS WITH THE USER.
 *    
 */

package jdcm;

import java.io.IOException;

/**
 *	The <code>N_Get</code> class represents a N-GET DIMSE service.
 *	@see DimseService
 */
final public class N_Get extends DimseService{
	
	private String[] attributeList;
	private String requestedSOPClassUID;
	private String requestedSOPInstanceUID;
	private String affectedSOPInstanceUID;
	
	/**
	 * Constructs a new N_Get object for a specified association. 
	 * @param associate A not null A_Associate reference that represents an active association with a remote DICOM application entity.
	 */
	public N_Get(A_Associate associate) {
		super(associate);
	}
	
	N_Get(A_Associate associate,DicomGroup msgRQ,int presContextID) {
		super(associate,msgRQ,presContextID);
	}

	/**
	 * Sets the value of the Requested SOP Instance UID attribute in the message's command set.	 
	 * @param requestedSOPInstanceUID
	 */
	public void setRequestedSOPInstanceUID(String requestedSOPInstanceUID) {
		this.requestedSOPInstanceUID = requestedSOPInstanceUID;
	} 

	/**
	 * Retrieve the value of the Requested SOP Instance UID attribute in the message's command set.
	 */	
	public String getRequestedSOPInstanceUID() {
		return requestedSOPInstanceUID;
	} 
	
	
	public void setAttributeList(String[] attributeList) {
		this.attributeList = attributeList;
	}
	
	public String[] getAttributeList() {
		return attributeList;
	}

	/**
	 * Sets the value of the Requested SOP Class UID attribute in the message's command set.	 
	 * @param requestedSOPClassUID
	 */
	public void setRequestedSOPClassUID(String requestedSOPClassUID) {
		this.requestedSOPClassUID = requestedSOPClassUID;
	}

	/**
	 * Retrieve the value of the Requested SOP Class UID attribute in the message's command set.
	 */	
	public String getRequestedSOPClassUID() {
		return requestedSOPClassUID;
	}

	/**
	 * Sets the value of the Requested SOP Instance UID attribute in the message's command set.	 
	 * @param affectedSOPInstanceUID
	 */
	public void setAffectedSOPInstanceUID(String affectedSOPInstanceUID) {
		this.affectedSOPInstanceUID = affectedSOPInstanceUID;
	} 

	/**
	 * Retrieve the value of the Affected SOP Instance UID attribute in the message's command set.
	 */	
	public String getAffectedSOPInstanceUID() {
		return affectedSOPInstanceUID;
	}
	
	/**
	 * Receive a DIMSE N-GET-RQ message from the association partner.
	 */	
	public DicomSet readRQ() throws IOException {
		super.readRQ();
		
		DicomElement dicomElement = msgRQ.getElement(0x0003);
		if (dicomElement != null) 
			requestedSOPClassUID =  dicomElement.getValueAsString();
		
		dicomElement = msgRQ.getElement(0x1001);
		if (dicomElement != null) 
			requestedSOPInstanceUID =  dicomElement.getValueAsString();		
		return dicomSet;		
	}
	
	/**
	 * Send a DIMSE N-GET-RSP message to the association partner.
	 */	
	public void writeRPS(DicomSet dicomSet) throws IOException {
		if (messageIDBeingRespondedTo == -1)
			messageIDBeingRespondedTo = messageID;
		
		msgRPS = new DicomGroup(0x0000);
		
		if (affectedSOPClassUID != null)
			msgRPS.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		
		msgRPS.setElement(new DicomElement(0x0000,0x0100,"US",N_GET_RPS));
		msgRPS.setElement(new DicomElement(0x0000,0x0120,"US",messageIDBeingRespondedTo));
		
		if (dicomSet == null)
			msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		else
			msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0000));
		
		msgRPS.setElement(new DicomElement(0x0000,0x0900,"US",status));
		
		if (affectedSOPInstanceUID != null)
			msgRPS.setElement(new DicomElement(0x0000,0x1000,"UI",affectedSOPInstanceUID));

		msgRPS.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		super.writeRPS(dicomSet);		
	}

	/**
	 * Send a DIMSE N-GET-RQ message to the association partner.
	 * @param dicomSet 
	 */	
	public void writeRQ(DicomSet dicomSet) throws IOException {

		messageID = associate.getMessageID ();

		if (presContextID == -1)
			setPresContextID(requestedSOPClassUID); 
	
		msgRQ = new DicomGroup(0x0000);
		msgRQ.setElement(new DicomElement(0x0000,0x0003,"UI",requestedSOPClassUID));
		msgRQ.setElement(new DicomElement(0x0000,0x0100,"US",N_GET_RQ));
		msgRQ.setElement(new DicomElement(0x0000,0x0110,"US",messageID));
		msgRQ.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		msgRQ.setElement(new DicomElement(0x0000,0x1001,"UI",requestedSOPInstanceUID));		
		msgRQ.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);		
		super.writeRQ(dicomSet);		
	}
	

	/**
	 * Receive a DIMSE N-GET-RSP message from the association partner.
	 */	
	public DicomSet readRPS() throws IOException {
		super.readRPS();
		
		DicomElement dicomElement = msgRPS.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();

		dicomElement = msgRPS.getElement(0x1000);
		if (dicomElement != null) 
			affectedSOPInstanceUID =  dicomElement.getValueAsString();		
		
		return dicomSet;		
	}

	public String toString() {
		return super.toString();
	}	
}