/*

 *
 *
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
 *	The <code>C_Find</code> class represents a C-FIND DIMSE service.
 *	@see DimseService
 */
final public class C_Find extends DimseService{
		
	/**
	 * Constructs a new C-FIND object for a specified association. 
	 * @param associate A not null A_Associate reference that represents an active association with a remote DICOM application entity.
	 */
	public C_Find(A_Associate associate) throws IOException {
		super(associate);		
	}
	

	C_Find(A_Associate associate,DicomGroup msgRQ,int presContextID) throws IOException {
		super(associate,msgRQ,presContextID);
	}

	/**
	 * Receive a DIMSE C-FIND-RQ message from the association partner.
	 * @return contains a list of attributes to be matched.
	 */	
	public DicomSet readRQ() throws IOException{		
		super.readRQ();

		DicomElement dicomElement = msgRQ.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();
		
		return dicomSet;
	}

	/**
	 * Send a DIMSE C-FIND-RSP message to the association partner.
	 * @param dicomSet list of attributes.
	 */	
	public void writeRPS(DicomSet dicomSet) throws IOException{
		if (messageIDBeingRespondedTo == -1)
			messageIDBeingRespondedTo = messageID;

		msgRPS = new DicomGroup(0x0000);
		msgRPS.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRPS.setElement(new DicomElement(0x0000,0x0100,"US",C_FIND_RPS));
		msgRPS.setElement(new DicomElement(0x0000,0x0120,"US",messageIDBeingRespondedTo));
		
		if (dicomSet == null) {
			msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		} else {
			msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0000));
		}
		
		msgRPS.setElement(new DicomElement(0x0000,0x0900,"US",status));
		msgRPS.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		super.writeRPS(dicomSet);		
	}
	
	/**
	 * Send a DIMSE C-FIND-RQ message to the association partner.
	 * @param dicomSet list of attributes to be matched.  
	 */
	public void writeRQ(DicomSet dicomSet) throws IOException{
		
		messageID = associate.getMessageID ();
		
		if (affectedSOPClassUID == null)
			affectedSOPClassUID = associate.getFirstFINDInformationModel();

		if (presContextID == -1)
			setPresContextID(affectedSOPClassUID); 
			
		msgRQ = new DicomGroup(0x0000);
		msgRQ.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRQ.setElement(new DicomElement(0x0000,0x0100,"US",C_FIND_RQ)); // Command field
		msgRQ.setElement(new DicomElement(0x0000,0x0110,"US",messageID));
		msgRQ.setElement(new DicomElement(0x0000,0x0700,"US",priority));
		msgRQ.setElement(new DicomElement(0x0000,0x0800,"US",0x0000));
		msgRQ.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		
		super.writeRQ(dicomSet);
	}
			
	/**
	 * Receive a DIMSE C-FIND-RSP message from the association partner.
	 * @return contains a list of attributes.
	 */
	public DicomSet readRPS() throws IOException{
		super.readRPS();
		
		DicomElement dicomElement = msgRPS.getElement(0x0002);		
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();
		
		return dicomSet;
	}	
	

	public String toString() {
		return super.toString();		
	}	
}