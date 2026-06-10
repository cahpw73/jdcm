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
 *	The <code>C_Move</code> class represents a C-MOVE DIMSE service.
 *	@see DimseService
 */
final public class C_Move extends DimseService {

	private int subOpCompletedSuccessfully = -1;
	private int subOpRemaining = -1;
	private int subOpFailed = -1;
	private int subOpWarnings = 1;
	private String cstoreSubOp;
			
	/**
	 * Constructs a new C-MOVE object for a specified association. 
	 * @param associate A not null A_Associate reference that represents an active association with a remote DICOM application entity.
	 */	
	public C_Move(A_Associate associate)  throws IOException {
		super(associate);
		setAffectedSOPClassUID(associate.getFirstMOVEInformationModel());
	}
	

	C_Move(A_Associate associate,DicomGroup msgRQ,int presContextID) throws IOException {
		super(associate,msgRQ,presContextID);
	}
		
	/**
	* Set the number of C-STORE sub-operations associated with this operation
	* which have completed successfully. This parameter is uded in C-MOVE-RSP message's command set.
	* @param  subOpCompletedSuccessfully
	**/	
	public void setSubOpCompletedSuccessfully(int subOpCompletedSuccessfully) {
		this.subOpCompletedSuccessfully = subOpCompletedSuccessfully;
	}
	
	/**
	* Retrieve the number of C-STORE sub-operations associated with this operation
	* which have completed successfully. This parameter is uded in C-MOVE-RSP message's command set.  
	*/
	public int getSubOpCompletedSuccessfully() {
		return subOpCompletedSuccessfully;
	}
	
	/**
	 * Set the number of remaining C-STORE sub-operations yet to be invoked for the operation.
	 * This parameter is uded in C-MOVE-RSP message's command set.
	 * @param subOpRemaining
	 */
	public void setSubOpRemaining(int subOpRemaining) {
		this.subOpRemaining = subOpRemaining;
	}
	
	/**
	 * Retrieve the number of remaining C-STORE sub-operations yet to be invoked for the operation.
	 * This parameter is uded in C-MOVE-RSP message's command set.
	 */
	public int getSubOpRemaining() {
		return subOpRemaining;
	}
	
	/**
	* Retrieve the number of failed C-STORE sub-operations for the C-GET request being processed.
	* This parameter is uded in C-MOVE-RSP message's command set.
	*/
	public int getSubOpFailed() {
		return subOpFailed;
	}
	
	/**
	* Set the number of failed C-STORE sub-operations for the C-GET request being processed.
	* This parameter is uded in C-MOVE-RSP message's command set.
	* @param subOpFailed	 
	*/
	public void setSubOpFailed(int subOpFailed) {
		this.subOpFailed = subOpFailed;
	}
	
	/**
	* Set the number of C-STORE sub-operations associated with this operation which have generated warning responses.
	* This parameter is uded in C-MOVE-RSP message's command set.
	* @param subOpWarnings
	*/
	public void setSubOpWarnings(int subOpWarnings) {
		this.subOpWarnings = subOpWarnings;
	}
	
	/**
	* Retrieve the number of C-STORE sub-operations associated with this operation which have generated warning responses.
	* This parameter is uded in C-MOVE-RSP message's command set.
	*/
	public int getSubOpWarnings() {
		return subOpWarnings;
	}
	
	/**
	 * Set the destination DICOM Application Entity for which C-STORE sub-operations are being performed.
	 *  This parameter is uded in C-MOVE-RQ message's command set. 
	 * @param cstoreSubOp
	 */
	public void setCstoreSubOp(String cstoreSubOp) {
		this.cstoreSubOp = cstoreSubOp;
	}

	/**
	 * Retrieve the destination DICOM Application Entity for which C-STORE sub-operations are being performed.
	 * This parameter is uded in C-MOVE-RQ message's command set. 
	 */
	public String getCstoreSubOp() {
		return cstoreSubOp;
	}
	
	/**
	 * Receive a DIMSE C-MOVE-RQ message from the association partner.
	 * @return contains a list of attributes to be matched.
	 */		
	public DicomSet readRQ()  throws IOException{
		super.readRQ();
		DicomElement dicomElement = msgRQ.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();
		
		dicomElement	= msgRQ.getElement (0x0600);				
		if (dicomElement != null) 
			cstoreSubOp = dicomElement.getValueAsString ();
		return dicomSet;
	}

	/**
	 * Send a DIMSE C-MOVE-RSP message to the association partner.
	 * @param dicomSet
	 */		
	public void writeRPS(DicomSet dicomSet)  throws IOException{
		if (messageIDBeingRespondedTo == -1)
			messageIDBeingRespondedTo = messageID;
		
		msgRPS = new DicomGroup(0x0000);
		msgRPS.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRPS.setElement(new DicomElement(0x0000,0x0100,"US",C_MOVE_RPS));
		msgRPS.setElement(new DicomElement(0x0000,0x0120,"US",messageIDBeingRespondedTo));
		
		if (dicomSet == null) 
			msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		else 
			msgRPS.setElement(new DicomElement(0x0000,0x0800,"US",0x0000));
			
		msgRPS.setElement(new DicomElement(0x0000,0x0900,"US",status));
		
		if (subOpRemaining != -1)
			msgRPS.setElement(new DicomElement(0x0000,0x1020,"US",subOpRemaining));
		
		if (subOpCompletedSuccessfully != -1)
			msgRPS.setElement(new DicomElement(0x0000,0x1021,"US",subOpCompletedSuccessfully));
			
		if (subOpFailed != -1)			
			msgRPS.setElement(new DicomElement(0x0000,0x1022,"US",subOpFailed));
			
		if (subOpWarnings != -1) 
			msgRPS.setElement(new DicomElement(0x0000,0x1023,"US",subOpWarnings));	
		
		msgRPS.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		super.writeRPS(dicomSet);
	}

	/**
	 * Receive a DIMSE C-MOVE-RSP message from the association partner.
	 */	
	public DicomSet readRPS() throws IOException{
		super.readRPS();
		
		DicomElement dicomElement = msgRPS.getElement(0x0002);
		if (dicomElement != null)
			affectedSOPClassUID =   dicomElement.getValueAsString();

		// get subOpRemaining
		dicomElement = msgRPS.getElement(0x1020);
		if (dicomElement != null) 
			subOpRemaining				=  dicomElement.getValueAsInt();
		
		// get subOpCompletedSuccessfully
		dicomElement = msgRPS.getElement(0x1021);
		if (dicomElement != null) 
			subOpCompletedSuccessfully 	=  dicomElement.getValueAsInt();
		
		// get subOpFailed
		dicomElement = msgRPS.getElement(0x1022);
		if (dicomElement != null) 
			subOpFailed					=  dicomElement.getValueAsInt();
		
		// get subOpWarnings
		dicomElement = msgRPS.getElement(0x1023);
		if (dicomElement != null) 
			subOpWarnings				=  dicomElement.getValueAsInt();

		return dicomSet;	
	}
	
	/**
	 * Send a DIMSE C-MOVE-RQ message to the association partner.
	 * @param dicomSet list of attributes to be matched.  
	 */
	public void writeRQ(DicomSet dicomSet) throws IOException{

		messageID = associate.getMessageID ();
		
		if (affectedSOPClassUID == null)
			affectedSOPClassUID = associate.getFirstMOVEInformationModel();

		if (presContextID == -1)
			setPresContextID(affectedSOPClassUID); 

		msgRQ = new DicomGroup(0x0000);
		msgRQ.setElement(new DicomElement(0x0000,0x0002,"UI",affectedSOPClassUID));
		msgRQ.setElement(new DicomElement(0x0000,0x0100,"US",C_MOVE_RQ));
		msgRQ.setElement(new DicomElement(0x0000,0x0110,"US",messageID));
		msgRQ.setElement(new DicomElement(0x0000,0x0700,"US",priority));
		msgRQ.setElement(new DicomElement(0x0000,0x0800,"US",0x0000));
		msgRQ.setElement(new DicomElement(0x0000,0x0600,"AE",cstoreSubOp));
		msgRQ.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);		
		super.writeRQ(dicomSet);		
	}
	

	public String toString() {
		return super.toString();		
	}
}