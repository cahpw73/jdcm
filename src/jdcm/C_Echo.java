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
 *	The <code>C_Echo</code> class represents a C-ECHO DIMSE service.
 *	@see DimseService
 */
final public class C_Echo extends DimseService {
	
	/**
	 *	Constructs a new C-ECHO object for a specified association. 
	 * @param associate A not null A_Associate reference that represents an active association with a remote DICOM application entity.
	 */
	public C_Echo(A_Associate associate) throws IOException {
		super(associate);
	}
	
	C_Echo(A_Associate associate,DicomGroup msgRQ,int presContextID) {
		super(associate,msgRQ,presContextID);
	}
	
	/**
	 * Receive a DIMSE C-ECHO-RQ message from the association partner.
	 * @return is always null
	 */	
	public DicomSet readRQ() throws IOException  {
		super.readRQ();
		
		DicomElement dicomElement = msgRQ.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();
				
		return null;
	}
	
	/**
	 * Send a DIMSE C-ECHO-RSP message to the association partner.
	 * @param dicomSet is always null  
	 */
	public void writeRPS(DicomSet dicomSet) throws IOException {
		if (messageIDBeingRespondedTo == -1)
			messageIDBeingRespondedTo = messageID;
				
		msgRPS = new DicomGroup(0x0000);		
		msgRPS.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRPS.setElement(new DicomElement(0x0000,0x0100,"US",C_ECHO_RPS)); // Command field		
		msgRPS.setElement(new DicomElement(0x0000,0x0120,"US",messageIDBeingRespondedTo));
		msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		msgRPS.setElement(new DicomElement(0x0000,0x0900,"US",status));
		msgRPS.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);		
		super.writeRPS(dicomSet);				
	}

	/**
	 * Send a DIMSE C-ECHO-RQ message to the association partner.
	 * @param dicomSet is always null
	 */	
	public void writeRQ(DicomSet dicomSet) throws IOException {
		messageID = associate.getMessageID ();

		affectedSOPClassUID = StaticProperties.SOPClass_Verification;
			
		if (presContextID == -1)
			setPresContextID(affectedSOPClassUID); 
		
		msgRQ = new DicomGroup(0x0000);
		msgRQ.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRQ.setElement(new DicomElement(0x0000,0x0100,"US",C_ECHO_RQ)); // Command field
		msgRQ.setElement(new DicomElement(0x0000,0x0110,"US",messageID));
		msgRQ.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));		
		msgRQ.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		super.writeRQ(dicomSet);
	}
	
	/**
	 * Receive a DIMSE C-ECHO-RSP message from the association partner.
	 */	
	public DicomSet readRPS() throws IOException {
		super.readRPS();

		DicomElement dicomElement = msgRPS.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();
		
		return null;
	}
	
	public String toString() {
		return super.toString();	
	}	
}