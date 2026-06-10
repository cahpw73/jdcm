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
import java.util.ArrayList;
import java.util.Iterator;


/**
 * This class encapsulates a DICOM service used by the DIMSE protocol. DICOM provides for two kinds
 * of DIMSE service messages: request messages sent by Service Class User (SCU) applications to Service
 * Class Provider (SCP) applications, and response messages sent by SCP applications in reply to received
 * request messages. In either case, you must instantiate a DimseService sub-class (C_Echo, C_Move, C_Find,C_Get,
 * C_Store, N_Action, N_Create, N_Delete, N_Event_Report, N_Get, N_Set) object to send to the remote application.
 * The exact contents of the command set and data set depend on the service class defined by the DICOM standard.
 *
 */

public class DimseService {

	public static final int PRIORITY_HIGH			=	0x0001;
	public static final int PRIORITY_MEDIUM			=	0x0000;
	public static final int PRIORITY_LOW			=	0x0002;
	
	public static final int STATUS_FAILED			=	0xA900;
	public static final int STATUS_SUCCESS			=	0x0000;
	public static final int STATUS_PENDING			=	0xFF00;
	
	// Command Field
	static int C_STORE_RQ					=	0x0001;
	static int C_STORE_RPS				= 	0x8001;

	static int C_ECHO_RQ					= 	0x0030;
	static int C_ECHO_RPS					= 	0x8030;
	
	static int C_FIND_RQ					=	0x0020;
	static int C_FIND_RPS					=	0x8020;
	
	static int C_MOVE_RQ				=	0x0021;
	static int C_MOVE_RPS					=	0x8021;
	static int C_GET_RQ					= 	0x0010;				static int C_GET_RPS					= 	0x8010;

	static int N_ACTION_RQ				= 	0x0130;
	static int N_ACTION_RPS 				= 	0x8130;

	static int N_CREATE_RQ 				= 	0x0140;
	static int N_CREATE_RPS 				= 	0x8140;

	static int N_DELETE_RQ  				= 	0x0150;
	static int N_DELETE_RPS 				=  	0x8150;

	static int N_EVENT_REPORT_RQ  		=	0x0100;
	static int N_EVENT_REPORT_RPS 		=	0x8100;

	static int N_GET_RQ 					= 	0x0110;
	static int N_GET_RPS 					= 	0x8110;

	static int N_SET_RQ 					= 	0x0120;
	static int N_SET_RPS 					= 	0x8120;

	static int C_CANCEL_RQ 				=	0x0FFF;
		
	int commandField					= 0;
	int messageID						= -1;
	int messageIDBeingRespondedTo 		= -1;
	int status							= STATUS_SUCCESS;
	int priority 						= PRIORITY_MEDIUM;
	int presContextID 					= -1;
	String affectedSOPClassUID;
	String syntaxTransferUID;
	DicomGroup msgRQ = null;
	DicomGroup msgRPS = null;
	DicomSet dicomSet = null;	
	A_Associate	associate;

	private int dataSetType;
	private InputBuffer inputBuffer;	
	private OutputBuffer outputBuffer;


	// protected SCU
	DimseService(A_Associate associate) {
		if (associate == null)
			new IllegalArgumentException("associate == null");		
		this.associate = associate;
		inputBuffer = associate.getInputBuffer();
		outputBuffer = associate.getOutputBuffer();		
	}
	
	// protected SCP
	DimseService(A_Associate associate,DicomGroup msgRQ,int presContextID){
		inputBuffer = associate.getInputBuffer();
		outputBuffer = associate.getOutputBuffer();
		this.msgRQ = msgRQ;
		this.presContextID = presContextID;
		 
		VPresContext vPresContext = associate.getVPresContext ();
		PresContext presContext = vPresContext.getPresContext (presContextID);
		if (presContext == null)
			new Exception("Presentation Context ["+presContextID+"] not exist");
		
		syntaxTransferUID = presContext.getAcceptedTransferSyntax().getUID();		
	}
	
	/**
	 *	Receive a DIMSE message response.
	 *	@return dicomSet data set in received DIMSE message
	 */
	DicomSet readRPS() throws IOException{
		ReadBuffer readBuffer= new ReadPDataLittleEndian(inputBuffer,StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		
		msgRQ = null;
		msgRPS = new DicomGroup(readBuffer);

		DicomElement dicomElement = msgRPS.getElement(0x0100);
		if (dicomElement != null)
			commandField = dicomElement.getValueAsInt();
		
		dicomElement = msgRPS.getElement(0x0800);
		if (dicomElement != null)
			dataSetType = dicomElement.getValueAsInt ();
		
		dicomElement = msgRPS.getElement(0x0900);
		if (dicomElement != null)
			status =   dicomElement.getValueAsInt ();

		dicomElement = msgRPS.getElement(0x0120);
		if (dicomElement != null)
			messageIDBeingRespondedTo =   dicomElement.getValueAsInt ();

		if (dataSetType != 0x0101) {
			if (StaticProperties.isLittleEndian (syntaxTransferUID)) {
				readBuffer = new ReadPDataLittleEndian(inputBuffer,syntaxTransferUID);
			} else {
				readBuffer = new ReadPDataBigEndian(inputBuffer,syntaxTransferUID);
			}
			dicomSet = new DicomSet(readBuffer,true);
		} else {
			dicomSet = null;
		}
		return dicomSet;
	}	
	
	/**
	 *	Send a DIMSE message request.
	 *	@param dicomSet data set in the DIMSE message request
	 */
	void writeRQ(DicomSet dicomSet) throws IOException{
		
		this.dicomSet = dicomSet;
		int length = msgRQ.getLength(StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);		
		WriteBuffer writeBuffer = new WritePDataLittleEndian(outputBuffer,StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		writeBuffer.setPresContextID(presContextID);
		writeBuffer.setDicomSetLength(length);
		writeBuffer.setCommand(true);						
		msgRQ.write(writeBuffer);
		
		if (dicomSet == null)
			return;
		
		if (StaticProperties.isLittleEndian (syntaxTransferUID)) {			
			writeBuffer = new WritePDataLittleEndian(outputBuffer,syntaxTransferUID);			
		}else {			
			writeBuffer = new WritePDataBigEndian(outputBuffer,syntaxTransferUID);
		}
		
		writeBuffer.setCommand(false);		
		writeBuffer.setPresContextID(presContextID);
		length  =  dicomSet.getLength(syntaxTransferUID);		
		writeBuffer.setDicomSetLength(length);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.print("[");
		dicomSet.write(writeBuffer);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println("]");
	}
	
	/**
	 *	Send a DIMSE message response.
	 *	@param dicomSet data set in the DIMSE Message
	 */
	void writeRPS(DicomSet dicomSet) throws IOException{
		this.dicomSet = dicomSet;
		msgRQ = null;
		int length = msgRPS.getLength(StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		WriteBuffer writeBuffer = new WritePDataLittleEndian(outputBuffer,StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		writeBuffer.setCommand(true);
		writeBuffer.setPresContextID(presContextID);
		writeBuffer.setDicomSetLength(length);
		msgRPS.write(writeBuffer);
		
		if (dicomSet == null)
			return;
			
		// Send dataSet
		length = dicomSet.getLength(syntaxTransferUID);
		if (StaticProperties.isLittleEndian (syntaxTransferUID)) {
			writeBuffer = new WritePDataLittleEndian(outputBuffer,syntaxTransferUID);
		} else {
			writeBuffer = new WritePDataBigEndian(outputBuffer,syntaxTransferUID);
		}
		writeBuffer.setCommand(false);
		writeBuffer.setPresContextID(presContextID);
		writeBuffer.setDicomSetLength(length);

		dicomSet.write(writeBuffer);		
	}
	
	/**
	 *	Receive a DIMSE message request.
	 *	@return data set the DIMSE message received
	 */
	DicomSet readRQ() throws IOException{
		
		if (msgRQ == null){			
			ReadBuffer readBuffer = new ReadPDataLittleEndian(associate.getInputBuffer(),StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
			msgRQ = new DicomGroup(readBuffer);
			presContextID = readBuffer.getPresContextID ();

			VPresContext vPresContext = associate.getVPresContext ();
			PresContext presContext = vPresContext.getPresContext (presContextID);
			affectedSOPClassUID = presContext.getSOPClassUID ();
			syntaxTransferUID = presContext.getAcceptedTransferSyntax().getUID();				
		}		

		DicomElement dicomElement = msgRQ.getElement(0x0100);
		if (dicomElement != null)
			commandField = dicomElement.getValueAsInt();
		
		dicomElement = msgRQ.getElement(0x0700);
		if (dicomElement != null)
			priority =   dicomElement.getValueAsInt ();
				
		dicomElement = msgRQ.getElement(0x0110);
		if (dicomElement != null)
			messageID =   dicomElement.getValueAsInt ();
		
		dicomElement = msgRQ.getElement(0x0800);
		if (dicomElement != null)
			dataSetType =   dicomElement.getValueAsInt ();
				
		if (dataSetType != 0x0101) {
			ReadBuffer readBuffer;
			if (StaticProperties.isLittleEndian (syntaxTransferUID)) {
				readBuffer = new ReadPDataLittleEndian(inputBuffer,syntaxTransferUID);
			} else {
				readBuffer = new ReadPDataBigEndian(inputBuffer,syntaxTransferUID);
			}
			if (StaticProperties.VERBOSE)
				StaticProperties.out.print("[");
			dicomSet = new DicomSet(readBuffer,true);
			if (StaticProperties.VERBOSE)
				StaticProperties.out.println("]");
		} else {
			dicomSet = null;
		}
		
		return dicomSet;	
	}

	/**
	 * Send a cancel message request.
	 */	
	public void writeCancelRQ(){
		msgRQ = new DicomGroup(0x0000);
		msgRQ.setElement(new DicomElement(0x0000,0x0100,"US",C_CANCEL_RQ)); // Command field
		msgRQ.setElement(new DicomElement(0x0000,0x0120,"US",messageIDBeingRespondedTo));
		msgRQ.setElement(new DicomElement(0x0000,0x0800,"US",0x0101));
		msgRQ.setLength (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);

		int length = msgRQ.getLength(StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);		
		WriteBuffer writeBuffer = new WritePDataLittleEndian(outputBuffer,StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		writeBuffer.setPresContextID(presContextID);
		writeBuffer.setDicomSetLength(length);
		writeBuffer.setCommand(true);		
		msgRQ.write(writeBuffer);		
	}
	
	/**
	 * Retrieves the command request associated with this DIMSE message.
	 */
	public DicomGroup getCommandRQ() {
		return msgRQ;
	}
	
	/**
	 * Retrieves the command response associated with this DIMSE message.
	 */
	public DicomGroup getCommandRPS() {
		return msgRPS;
	}
	
	/**
	 *	Retrieves the data set instance associated with this DIMSE message.
	 */
	public DicomSet getDicomSet() {
		return dicomSet;
	}

	/**
	 *	Retrieves the status attribute code from the message's command response set.
	 *	@return STATUS_FAILED, STATUS_PENDING, STATUS_SUCCESS
	 */
	public int getStatus() 	{
		return status;
	}
	
	/**
	 *	Set the status attribute in message's command response set.
	 *	@param status STATUS_FAILED, STATUS_PENDING, STATUS_SUCCESS
	 */
	public void setStatus(int status) {
		this.status = status;
	}
	
	/**
	 *	Retrieve the priority attribute from the message's command request set.
	 *	@return PRIORITY_LOW, PRIORITY_MEDIUM, PRIORITY_HIGH
	 */
	public int getPriority() {
		return priority;
	}
	
	/**
	 *	Set the priority attribute in message's command request set.
	 *	@param priority PRIORITY_LOW, PRIORITY_MEDIUM, PRIORITY_HIGH
	 */
	public void setPriority(int priority) {
		this.priority = priority;
	}
	
	/**
	 *	Set the presentation context ID in DIMSE messages.
	 */
	public void setPresContextID(int presContextID){
		this.presContextID = presContextID;
		PresContext presContext = associate.getVPresContext().getPresContext(presContextID);
		affectedSOPClassUID = presContext.getSOPClassUID();
		syntaxTransferUID = presContext.getAcceptedTransferSyntax ().getUID ();
	}
	
	/**
	 * Retrieve the presentation context ID in DIMSE messages.
	 */
	public int getPresContextID(){
		return presContextID;
	}
	
	/**
	 *	Set the message's ID attribute in the message's command request set.
	 */
	public void setMessageID(int messageID) {
		associate.setMessageID(messageID);
		this.messageID = messageID;
	}
	
	/**
	 * Retrieve the message's ID attribute from the message's command request set.
	 */
	public int getMessageID() {
		return messageID;
	}
	
	/**
	 *	Set the MessageIDBeingRespondedTo attribute in the message's command response set.
	 */
	public void setMessageIDBeingRespondedTo(int messageIDBeingRespondedTo){
		this.messageIDBeingRespondedTo = messageIDBeingRespondedTo;	
	}	
	
	/**
	 *	Retrieve the MessageIDBeingRespondedTo attribute from the message's command response set.
	 */
	public int getMessageIDBeingRespondedTo() {
		return messageIDBeingRespondedTo;
	}
	
	/**
	 *	Set the Affected SOP Class UID attribute in the message's command request set.
	 */
	public void setAffectedSOPClassUID(String affectedSOPClassUID) {
		this.affectedSOPClassUID = affectedSOPClassUID;
	}

	//Protected
	void setPresContextID(String SOPClassUID){
		if (SOPClassUID == null){
			StaticProperties.out.println("Warning:no SOP Class UID "+SOPClassUID);
			return;
		}
		ArrayList<PresContext> vpc = associate.getVPresContext().getPresContext (SOPClassUID);
		PresContext  presContext ;
		if (!vpc.isEmpty()) {
			for (Iterator<PresContext> i = vpc.iterator() ; i.hasNext() ;) {
				presContext = (PresContext) i.next();
				if (presContext.getStatus() == 0){
					syntaxTransferUID = presContext.getAcceptedTransferSyntax ().getUID ();
					presContextID = presContext.getPresContextID ();
					return;
				}
			}
			StaticProperties.out.println("Warning: Association no accepted Transfer Syntax ");			
		} else {
			StaticProperties.out.println("Warning: Association no accepted SOP Class UID "+SOPClassUID);
		}		
	}

	/**
	 *	Retrieve the Affected SOP Class UID attribute from the message's command request set.
	 */	
	public String getAffectedSOPClassUID() {
		return affectedSOPClassUID;
	}
	

	/**
	 * Retrieve the syntax transfer UID in this DIMSE messages.
	 */
	public String getTransferSyntaxUID() {
		return syntaxTransferUID;	
	}

	/**
	 * Set the syntax transfer UID in this DIMSE message
	 */
	public void setTransferSyntaxUID(String transferSyntaxUID) {
		this.syntaxTransferUID = transferSyntaxUID;	
	}

	/**
	 * Retrieve the DIMSE operation conveyed by this message 
	 */
	public int getCommandField(){
		return commandField;
	}
	
	public String toString() {		
		StringBuffer str = new StringBuffer("");
		
		
		if(msgRQ != null) { 
			str.append ("[DIMSE Command Request]"+StaticProperties.ln);
			str.append ("# Used TransferSyntax: Implicit VR, Little Endian"+StaticProperties.ln);
			str.append (msgRQ+StaticProperties.ln);
		}
		if (msgRPS != null) {
			str.append ("[DIMSE Command Response]"+StaticProperties.ln);
			str.append ("# Used TransferSyntax: Implicit VR, Little Endian"+StaticProperties.ln);			
			str.append (msgRPS+StaticProperties.ln);
		}				
		if (dicomSet != null) {
			str.append ("[DataSet]"+StaticProperties.ln);
			str.append ("# Used TransferSyntax: "+StaticProperties.getUIDDescription(syntaxTransferUID)+StaticProperties.ln);
			str.append (dicomSet+StaticProperties.ln);
		}


		return str.toString();
	}
}