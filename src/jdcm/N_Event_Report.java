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
 *	The <code>N_Event_Report</code> class represents a N-EVENT-REPORT DIMSE service.
 *	@see DimseService
 */
final public class N_Event_Report extends DimseService{
	
	private int eventTypeID = -1;
	private String affectedSOPInstanceUID;
	
	/**
	 * Constructs a new C_Event_Report object for a specified association. 
	 * @param associate A not null A_Associate reference that represents an active association with a remote DICOM application entity.
	 */
	public N_Event_Report(A_Associate associate) {
		super(associate);
	}

	N_Event_Report(A_Associate associate,DicomGroup msgRQ,int presContextID){
		super(associate,msgRQ,presContextID);		
	}

	/**
	 * Set the event TypeID.
	 * This parameter is uded in N-EVENT-REPORT-RQ and N-EVENT-REPORT-RPS message's command set. 
	 * @param eventTypeID
	 */
	public void setEventTypeID(int eventTypeID) {
		this.eventTypeID = eventTypeID;
	}
	

	/**
	 * Retrieve the destination DICOM Application Entity for which C-STORE sub-operations are being performed.
	 * This parameter is uded in N-EVENT-REPORT-RQ and N-EVENT-REPORT-RPS message's command set. 
	 */	
	public int getEventTypeID() {
		return eventTypeID;
	}
	
	/**
	 * Sets the value of the Affected SOP Instance UID attribute in the message's command set.	 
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
	 * Receive a DIMSE N-EVENT-REPORT-RQ message from the association partner.
	 */		
	public DicomSet readRQ() throws IOException {
		super.readRQ();
		
		DicomElement dicomElement = msgRQ.getElement(0x0002);
		if (dicomElement != null) 
			affectedSOPClassUID =  dicomElement.getValueAsString();
		
		dicomElement = msgRQ.getElement(0x1000);
		if (dicomElement != null) 
			affectedSOPInstanceUID =  dicomElement.getValueAsString();
		
		dicomElement = msgRQ.getElement(0x1002);
		if (dicomElement != null) 
			eventTypeID 	=  dicomElement.getValueAsInt();		
		return dicomSet;
	}

	/**
	 * Send a DIMSE N-EVENT-REPORT-RSP message to the association partner.
	 */	
	public void writeRPS(DicomSet dicomSet) throws IOException {
		if (messageIDBeingRespondedTo == -1)
			messageIDBeingRespondedTo = messageID;
		
		msgRPS = new DicomGroup(0x0000);		
		if (affectedSOPClassUID != null)
			msgRPS.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
					
		msgRPS.setElement(new DicomElement(0x0000,0x0100,"US",N_EVENT_REPORT_RPS));
		msgRPS.setElement(new DicomElement(0x0000,0x0120,"US",messageIDBeingRespondedTo));
		
		if (dicomSet == null)
			msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		else
			msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0000));
		
		msgRPS.setElement(new DicomElement(0x0000,0x0900,"US",status));
		
		if (affectedSOPClassUID != null)		
			msgRPS.setElement(new DicomElement(0x0000,0x1000,"UI",affectedSOPInstanceUID));
		
		if (eventTypeID != -1)		
			msgRPS.setElement(new DicomElement(0x0000,0x1002,"US",eventTypeID));
		
		msgRPS.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		super.writeRPS(dicomSet);		
	}

	/**
	 * Send a DIMSE N-EVENT-REPORT-RQ message to the association partner.
	 * @param dicomSet 
	 */	
	public void writeRQ(DicomSet dicomSet) throws IOException {

		messageID = associate.getMessageID ();

		if (presContextID == -1)
			setPresContextID(affectedSOPClassUID); 
			
		msgRQ = new DicomGroup(0x0000);
		msgRQ.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRQ.setElement(new DicomElement(0x0000,0x0100,"US",N_EVENT_REPORT_RQ)); // Command field
		msgRQ.setElement(new DicomElement(0x0000,0x0110,"US",messageID));
		if (dicomSet == null) {
			msgRQ.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		} else {
			msgRQ.setElement(new DicomElement(0x0000,0x0800,"US",0x0000));
		}
		msgRQ.setElement(new DicomElement(0x0000,0x1000,"UI",affectedSOPInstanceUID));
		msgRQ.setElement(new DicomElement(0x0000,0x1002,"US",eventTypeID));		
		msgRQ.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);		
		super.writeRQ(dicomSet);	
	}
	
	/**
	 * Receive a DIMSE N-EVENT-REPORT-RSP message from the association partner.
	 */		
	public DicomSet readRPS() throws IOException {
		super.readRPS();
		
		DicomElement dicomElement = msgRPS.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();
		
		dicomElement = msgRQ.getElement(0x1000);
		if (dicomElement != null) 
			affectedSOPInstanceUID =  dicomElement.getValueAsString();

		dicomElement = msgRQ.getElement(0x1002);
		if (dicomElement != null) 
			eventTypeID 	=  dicomElement.getValueAsInt();		
					
		return dicomSet;
	}

	public String toString() {
		return super.toString();
	}
}