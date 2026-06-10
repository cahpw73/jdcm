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
 *	The <code>C_Store</code> class represents a C-STORE DIMSE service.
 *	@see DimseService
 */
final public class C_Store extends DimseService {

	private String affectedSOPInstanceUID;
	private String moveOriginatorAETitle = null;
	private int moveOriginatorMessageID = -1;
	
	/**
	 * Constructs a new C-STORE object for a specified association. 
	 * @param associate A not null A_Associate reference that represents an active association with a remote DICOM application entity.
	 */
	public C_Store(A_Associate associate) {
		super(associate);
	}

	C_Store(A_Associate associate,DicomGroup msgRQ,int presContextID) {
		super(associate,msgRQ,presContextID);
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
	 * Sets the Move Originator attribute in the command set.
	 * @param moveOriginatorAETitle
	 */
	public void setMoveOriginatorAETitle(String moveOriginatorAETitle){
		this.moveOriginatorAETitle = moveOriginatorAETitle;
	}
	
	/**
	 * Retrieve the Move Originator attribute in the command set.
	 */
	public String getMoveOriginatorAETitle(){
		return moveOriginatorAETitle;
	}
	
	/**
	 * Sets the Move Originator Message ID attribute in the command set.
	 * @param moveOriginatorMessageID
	 */
	public void setMoveOriginatorMessageID(int moveOriginatorMessageID){
		this.moveOriginatorMessageID = moveOriginatorMessageID;
	}
	
	/**
	 * Retrieve the Move Originator Message ID attribute in the command set.
	 */
	public int getMoveOriginatorMessageID(){
		return moveOriginatorMessageID;
	}
	

	/**
	 * Send a DIMSE C-STORE-RQ message to the association partner.
	 * @param dicomSet 
	 */
	public void writeRQ(DicomSet dicomSet) throws IOException {		

		messageID = associate.getMessageID ();

		if (affectedSOPInstanceUID == null)
			affectedSOPInstanceUID = dicomSet.getElement(0x0008,0x0018).getValueAsString();

		if (affectedSOPClassUID == null)
			affectedSOPClassUID = dicomSet.getElement(0x0008,0x0016).getValueAsString();
				
		if (presContextID == -1)
			setPresContextID(affectedSOPClassUID);
		
		msgRQ = new DicomGroup(0x0000);
		msgRQ.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRQ.setElement(new DicomElement(0x0000,0x0100,"US",C_STORE_RQ)); // Command field
		msgRQ.setElement(new DicomElement(0x0000,0x0110,"US",messageID));
		msgRQ.setElement(new DicomElement(0x0000,0x0700,"US",priority));
		msgRQ.setElement(new DicomElement(0x0000,0x0800,"US",0x0000));
		msgRQ.setElement(new DicomElement(0x0000,0x1000,"UI",affectedSOPInstanceUID));
		if (moveOriginatorAETitle != null) {
			msgRQ.setElement(new DicomElement(0x0000,0x1030,"AE",moveOriginatorAETitle));
		}
		if (moveOriginatorMessageID != -1){
			msgRQ.setElement(new DicomElement(0x0000,0x1031,"US",moveOriginatorMessageID));
		}		
		msgRQ.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		super.writeRQ(dicomSet);		
	}
	
	/**
	 * Receive a DIMSE C-STORE-RSP message from the association partner.
	 */	
	public DicomSet readRPS() throws IOException {
		super.readRPS();
		
		DicomElement dicomElement = msgRPS.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();

		// get affectedSOPInstance
		dicomElement = msgRPS.getElement(0x1000);
		if (dicomElement != null) 
			affectedSOPInstanceUID				=  dicomElement.getValueAsString();
		
		return null;
	}

	/**
	 * Receive a DIMSE C-STORE-RQ message from the association partner.
	 * @return contains a list of attributes to be matched.
	 */
	public DicomSet readRQ()  throws IOException{			
		super.readRQ();
		
		DicomElement dicomElement = msgRQ.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();
			
		dicomElement = msgRQ.getElement (0x1000);
		if (dicomElement != null)				
			affectedSOPInstanceUID = dicomElement.getValueAsString();
		
		dicomElement = msgRQ.getElement (0x1030);
		if (dicomElement != null) {
			moveOriginatorAETitle = dicomElement.getValueAsString();
		}
		dicomElement = msgRQ.getElement (0x1031);
		if (dicomElement != null) {
			moveOriginatorMessageID = dicomElement.getValueAsInt();
		}		
		return dicomSet;
	}

	/**
	 * Send a DIMSE C-STORE-RSP message to the association partner.
	 * @param dicomSet list of attributes.
	 */	
	public void writeRPS(DicomSet dicomSet) throws IOException {
		if (messageIDBeingRespondedTo == -1)
			messageIDBeingRespondedTo = messageID;

		msgRPS = new DicomGroup(0x0000);
		msgRPS.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRPS.setElement(new DicomElement(0x0000,0x0100,"US",C_STORE_RPS)); // Command field
		msgRPS.setElement(new DicomElement(0x0000,0x0120,"US",messageIDBeingRespondedTo));
		msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		msgRPS.setElement(new DicomElement(0x0000,0x0900,"US",status)); // status
		msgRPS.setElement(new DicomElement(0x0000,0x1000,"UI",affectedSOPInstanceUID));
		if (moveOriginatorAETitle != null) {
			msgRPS.setElement(new DicomElement(0x0000,0x1030,"AE",moveOriginatorAETitle));
		}
		if (moveOriginatorMessageID != -1){
			msgRPS.setElement(new DicomElement(0x0000,0x1031,"US",moveOriginatorMessageID));
		}				
		msgRPS.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);			
		super.writeRPS(dicomSet);	

	}
	
	/**
	 *	Write a DICOM part 10 file.
	 *	@param path 	Path file to write
	 */
	public void writeFile(String path) throws IOException{
		DicomFile dicomFile = new DicomFile(dicomSet);
		dicomFile.setTransferSyntaxUID(syntaxTransferUID);
		dicomFile.write(path);
	}

	public String toString() {
		return super.toString();
	}
}