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

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;

import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;


/**
 *	The A_Associate class represents a connection established between two DICOM application entities.
 * 	It can be instantiated such that a specified A_Associate will serve the Service Class User (SCU) role and/or
 *	the Service Class Provider (SCP) role. The connection (known as an association) supports the exchange of
 *	network messages related to specifically negotiated DICOM services. 
 *  
 * @see A_Abort
 * @see A_Release
 */
 
final public class A_Associate {

	static	int	TYPE;
	static	int RQ = 1;
	static	int RPS = 2;
	boolean isPreparedRPS = false; 

	private A_Associate bridgeAssociate = null;
	private AppContext appContext;
	private VPresContext vPresContext;
	private UserInfo userInfo;
	private int messageID = 1;
	
	private InputStream input;
	private	OutputStream output;

	private String	callingEntity;
	private String	callingImplementationClassUID;
	private String	callingImplementationVersion;
	private int		callingMaximunLength;

	private String	calledEntity;		
	private String	calledImplementationClassUID;
	private String	calledImplementationVersion;
	private int		calledMaximunLength;
	
	private InputBuffer inputBuffer;
	private OutputBuffer outputBuffer;

	public static int ASSOCIATION_REJECTED = 0x03;
	public static int REJECTED_PERMANENT = 1;
	public static int REJECTED_TRANSIENT = 2;
	
	public static String ROLE_SCU = "SCU";
	public static String ROLE_SCP = "SCP";
	public static String ROLE_BOTH = "BOTH";

		
	// for SCP
	A_Associate(Socket socket) throws IOException {
		
		this.input 	= socket.getInputStream();
		this.output = socket.getOutputStream();
	
		inputBuffer = new InputBuffer(input);
		outputBuffer = new OutputBuffer(output);

		calledImplementationClassUID = StaticProperties.IMPLEMENTATION_CLASS;
		calledImplementationVersion = StaticProperties.IMPLEMENTATION_VERSION;
		calledMaximunLength = StaticProperties.MAXIMUN_LENGTH;
		
		appContext = new AppContext();
		vPresContext = new VPresContext();
		userInfo = new UserInfo();
	}
		
	/**
	 *	Construct association for request with presentation contexts and role selection in HashMap.
	 * 
	 *  @param socket	the socket connection
	 *  @param callingEntity	my calling AE Title 
	 *  @param calledEntity		called AE title of peer
	 *  @param vPresContext	 presentation context
	 *  @param vRoleSelection role selection 
	 * @throws IOException If an I/O error occurs 
	 */
	public A_Associate(Socket socket,String callingEntity,String calledEntity,HashMap<String, String[]> vPresContext,HashMap<String, String> vRoleSelection) throws IOException {
		
		this.input 	= socket.getInputStream();
		this.output = socket.getOutputStream();

		inputBuffer = new InputBuffer(input);
		outputBuffer = new OutputBuffer(output);
		
		String str = callingEntity+"                ";
		this.callingEntity = str.substring(0, 16);
		str = calledEntity+"                ";
		this.calledEntity = str.substring(0, 16);

		callingImplementationClassUID = StaticProperties.IMPLEMENTATION_CLASS;
		callingImplementationVersion = StaticProperties.IMPLEMENTATION_VERSION;
		callingMaximunLength = StaticProperties.MAXIMUN_LENGTH;
		
		appContext = new AppContext(StaticProperties.APPLICATION_CONTEXT);
		this.vPresContext = new VPresContext(vPresContext);		
		userInfo = new UserInfo(callingMaximunLength,callingImplementationClassUID,callingImplementationVersion,vRoleSelection);
	}
	
	/**
	 *  Construct association for request with presentation contexts and role selection in HashMap.
	 * 
	 *  @param socket	the socket connection
	 *  @param callingEntity	my calling AE Title 
	 *  @param calledEntity		called AE title of peer
	 *  @param vPresContext	 presentation context
	 *  @throws IOException If an I/O error occurs  
	 */
	public A_Associate(Socket socket,String callingEntity,String calledEntity,HashMap<String,String[]> vPresContext) throws IOException {
		this(socket,callingEntity,calledEntity,vPresContext,null);
	}
	
	/**
	 *	Construct a association for request with  abstractSyntaxUID and transferSyntax.
	 *
	 *	@param socket	the socket connection
	 *	@param callingEntity	my calling AE Title
	 *	@param calledEntity	called AE title of peer
	 *	@param abstractSyntaxUID
	 *	@param transferSyntaxUID
	 * @throws IOException If an I/O error occurs
	 */
	public A_Associate(Socket socket,String callingEntity,String calledEntity,String abstractSyntaxUID,String transferSyntaxUID) throws IOException {
		this.input 	= socket.getInputStream();
		this.output = socket.getOutputStream();
		inputBuffer = new InputBuffer(input);
		outputBuffer = new OutputBuffer(output);		
		
		
		String str = callingEntity+"                ";
		this.callingEntity = str.substring(0, 16);
		str = calledEntity+"                ";
		this.calledEntity = str.substring(0, 16);				

		callingImplementationClassUID = StaticProperties.IMPLEMENTATION_CLASS;
		callingImplementationVersion = StaticProperties.IMPLEMENTATION_VERSION;
		callingMaximunLength = StaticProperties.MAXIMUN_LENGTH;

		appContext = new AppContext(StaticProperties.APPLICATION_CONTEXT);
		String [] vTransferSyntax = new String[1];
		vTransferSyntax[0] = transferSyntaxUID;
		PresContext	presContext = new PresContext(1,abstractSyntaxUID,vTransferSyntax);
		vPresContext = new VPresContext(presContext);
		
		userInfo = new UserInfo(callingMaximunLength,callingImplementationClassUID,callingImplementationVersion,null);		
	}
	
	/**
	 * Construct a association for proxy association.
	 * 
	 * @param socket	the socket connection
	 * @param associate
	 * @throws IOException If an I/O error occurs
	 */
	public A_Associate(Socket socket,A_Associate associate) throws IOException {
		this.input = socket.getInputStream();
		this.output = socket.getOutputStream();
		this.bridgeAssociate = associate;
		
		inputBuffer = new InputBuffer(input);
		outputBuffer = new OutputBuffer(output);
		
		String str = associate.getCallingEntity()+"                ";
		this.callingEntity = str.substring(0, 16);
		str = associate.getCalledEntity()+"                ";
		this.calledEntity = str.substring(0, 16);
		
		appContext = new AppContext(associate.getAppContext().getAppContext());
		VTransferSyntax vts1 = null;
		String[] vts2 = null;
		//TransferSyntax ts1 = null;
		//TransferSyntax ts2 = null; 
		PresContext pc1 = null;
		PresContext pc2 = null;
		VPresContext vpc = associate.getVPresContext();
		vPresContext = new VPresContext();
		for (Iterator<PresContext> i = vpc.values().iterator() ; i.hasNext() ;) {
			pc1 = (PresContext) i.next();
			vts1 = pc1.getTransferSyntax();			

			vts2 = new String[vts1.size()];
			for (int k = 0; k < vts1.size(); k++) {
				vts2[k] = ((TransferSyntax) vts1.get(k)).getUID();
			}
			pc2 = new PresContext(pc1.getPresContextID(),pc1.getSOPClassUID(),vts2);
			vPresContext.addPresContext(pc2);
		}
		
		UserInfo ui = associate.getUserInfo();
		callingImplementationClassUID = ui.getImplementationClassPeer();
		callingImplementationVersion = ui.getImplementationVersionPeer();
		callingMaximunLength = ui.getMaximunLengthPeer();		
		
		// Role selection
		HashMap<String,RoleSelection> vrs1 = ui.getVRoleSelection();
		HashMap<String, String> vrs2;
		if (vrs1 == null){
			vrs2 = null;
		} else { 
			vrs2 = new HashMap<String, String>();
			RoleSelection rs1;
			
			for (Iterator<RoleSelection> i = vrs1.values().iterator() ; i.hasNext() ;) {
				rs1 = i.next();
				vrs2.put(rs1.getSOPClassUID(),rs1.getRole());
			}
		}
		userInfo = new UserInfo(callingMaximunLength,callingImplementationClassUID,callingImplementationVersion,vrs2);
	}

	/**
	 *	Sets the calling application entity title of this request.
	 */
	public void setCallingEntity(String callingEntity) {
		callingEntity = this.callingEntity;
	}

	/**
	 *	Retrieve the called application entity
	 *	title of this request
	 */
	public String getCallingEntity() {
		return callingEntity.trim();
	}

	/**
	 *	Retrieve the Implementation Class UID of the called application.
	 *	@return Implementation Class UID
	 */		
	public String getCallingImplementationClassUID() {
		return callingImplementationClassUID;
	}
	
	/**
	 *	Retrieve the Implementation Version of the called application.
	 *	@return Implementation Version Name
	 */
	public String getCallingImplementationVersion() {
		return callingImplementationVersion;
	}

	/**
	 * Retrieve the largest PDU size the local system is willing to receive
	 * @return Maximun PDU receive
	 */
	public String getCallingMaximunLength(){
		return Integer.toString(callingMaximunLength);
	}
	 	

	/**
	 *	Sets the called application entity title of this request.
	 */
	public void setCalledEntity(String calledEntity) {
		this.calledEntity = calledEntity;
	}
		
	/**
	 *	Retrieve the called application entity
	 *	title of this request
	 */
	public String getCalledEntity() {
		return calledEntity.trim();
	}

	/**
	 *	Retrieve the Implementation Class UID of the called application.
	 *	@return Implementation Class UID
	 */		
	public String getCalledImplementationClassUID() {
		return calledImplementationClassUID;
	}
	
	/**
	 *	Retrieve the Implementation Version of the called application.
	 *	@return Implementation Version Name
	 */
	public String getCalledImplementationVersion() {
		return calledImplementationVersion;
	}

	/**
	 * Retrieve the largest PDU size the local system is willing to receive
	 * @return Maximun PDU receive
	 */
	public String getCalledMaximunLength(){
		return Integer.toString(calledMaximunLength);
	}
	
	public HashMap<String,String> getAcceptedPresContext(){
		return vPresContext.getAcceptedPresContex();
	}
	
	public HashMap<String,String> getAcceptedRoleSelection(){
		return userInfo.getAcceptedRoleSelection();
	}
	
	/**
	 * Retrieve the first presentation context ID associate with this SOP Class or Meta Class
	 * @param SOPClassUID SOP Class UID or Meta SOP Class
	 * @return presentation ContextID number if the UID argument exists in the association -1 otherwise 
	 */
	public int getPresentationContextID(String SOPClassUID){
		ArrayList<PresContext> aLits = vPresContext.getPresContext(SOPClassUID);
		if (aLits.isEmpty())
			return -1;
		else
			return aLits.get(0).getPresContextID();
	}
	
	InputStream getInputStream() {
		return input;
	}
	
	OutputStream getOutputStream() {
		return output;
	}
	
	InputBuffer getInputBuffer() {
		return inputBuffer;			
	}
	
	OutputBuffer getOutputBuffer() {
		return outputBuffer;
	}
	
	VPresContext getVPresContext() {
		return vPresContext;
	}

	void setVPresContext(VPresContext vPresContext) {
		this.vPresContext = vPresContext;
	}
	
	void setAppContext(AppContext appContext) {
		this.appContext = appContext;
	}
	
	AppContext getAppContext() {
		return appContext;
	}
	
	void setUserInfo(UserInfo userInfo) {
		this.userInfo = userInfo;
	}
	
	UserInfo getUserInfo() {
		return userInfo;
	}
	
	int getMessageID() {
		return messageID++;
	}
	
	void setMessageID(int messageID){
		this.messageID = messageID;
	}
	
	String getFirstFINDInformationModel() throws IOException{
		String SOPClassUID;
		for (Iterator<PresContext> i = vPresContext.values().iterator() ; i.hasNext() ;) {
			 SOPClassUID = i.next().getSOPClassUID();
			 if (	SOPClassUID.equals(StaticProperties.SOPClass_ModalityWorklistInformationModelFIND) || 
					SOPClassUID.equals(StaticProperties.SOPClass_PatientStudyOnlyQueryRetrieveInformationModelFIND) ||
					SOPClassUID.equals(StaticProperties.SOPClass_StudyRootQueryRetrieveInformationModelFIND) || 
					SOPClassUID.equals(StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelFIND) ||
					SOPClassUID.equals(StaticProperties.SOPClass_GeneralPurposeWorklistInformationModelFIND)){ 
						return SOPClassUID; 
					}			 
		}
		throw new IOException("There are not FIND Information Model in association");
	}
	
	String getFirstMOVEInformationModel() throws IOException {
		String SOPClassUID;
		for (Iterator<PresContext> i = vPresContext.values().iterator() ; i.hasNext() ;) {
			 SOPClassUID = i.next().getSOPClassUID();
			 
			 if (	SOPClassUID.equals(StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelMOVE) ||
					SOPClassUID.equals(StaticProperties.SOPClass_StudyRootQueryRetrieveInformationModelMOVE) || 
					SOPClassUID.equals(StaticProperties.SOPClass_PatientStudyOnlyQueryRetrieveInformationModelMOVE))
			{
				return SOPClassUID;
			}			 
		}
		throw new IOException("There are not MOVE Information Model in association");		
	}
	
	String getFirstGETInformationModel() throws IOException {
		String SOPClassUID;
		for (Iterator<PresContext> i = vPresContext.values().iterator() ; i.hasNext() ;) {
			 SOPClassUID = ((PresContext) i.next()).getSOPClassUID();
			 if (	SOPClassUID.equals(StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelGET) ||
					SOPClassUID.equals(StaticProperties.SOPClass_StudyRootQueryRetrieveInformationModelGET) ||
					SOPClassUID.equals(StaticProperties.SOPClass_PatientStudyOnlyQueryRetrieveInformationModelGET))
			 {
				return SOPClassUID;
			 }
		}
		throw new IOException("There are not GET Information Model in association");		
	}
	
	
	/**
	 *	Write request association
	 *
	 *	@throws IOException If an I/O error occurs
	 */
	public void writeRQ() throws IOException {
		Macro.action1();
		TYPE = A_Associate.RQ;
		WriteBuffer writeBuffer = new WriteMediaBigEndian(outputBuffer,StaticProperties.TS_BIG_ENDIAN_EXPLICIT);		
		writeBuffer.write(0x01); // type
		writeBuffer.write(0x00);

		writeBuffer.write4Int(getLength()-6);	// 
		writeBuffer.write2Int(0x01);			// reserved
		writeBuffer.write2Int(0x00);			// version protocol
				
		writeBuffer.writeString(calledEntity);	//
		writeBuffer.writeString(callingEntity);		//
		writeBuffer.writeBytes(0x00,32);				
		
		appContext.writeRQ(writeBuffer);
		vPresContext.writeRQ(writeBuffer);
		userInfo.writeRQ(writeBuffer);
	}	

	/**
	 *	Read reponse association 
	 *
	 *	@return ASSOCIATION_REJECTED if the association is not accepted	
	 *	@throws IOException If an I/O error occurs
	 */
	public int readRPS() throws IOException {
		TYPE = A_Associate.RPS;		ReadBuffer readBuffer = new ReadMediaBigEndian(inputBuffer,StaticProperties.TS_BIG_ENDIAN_EXPLICIT);		int PDUType = readBuffer.read (); // type		if (PDUType == 0x02) {			readBuffer.read (); // reserved					readBuffer.read4Int (); // length			readBuffer.read ();	// reserved			readBuffer.read ();	// reserved			readBuffer.readBytes (2); // reserved					calledEntity = readBuffer.readString (16);			callingEntity = readBuffer.readString (16);			readBuffer.readBytes (32);					appContext.readRPS (readBuffer);			vPresContext.readRPS (readBuffer);					userInfo.readRPS (readBuffer);
			
			calledImplementationVersion = userInfo.getImplementationVersionPeer();
			calledImplementationClassUID = userInfo.getImplementationClassPeer(); 
			calledMaximunLength = userInfo.getMaximunLengthPeer();
			StaticProperties.MAXIMUN_LENGTH_PEER = calledMaximunLength;

			if (bridgeAssociate != null){
				bridgeAssociate.setAppContext(new AppContext(appContext.getAppContext()));				
				PresContext pc1 = null;
				PresContext pc2 = null;
				VPresContext vpc = bridgeAssociate.getVPresContext();
				for (Iterator<PresContext> i = vPresContext.values().iterator() ; i.hasNext() ;) {
					pc1 = i.next();
					pc2 = vpc.getPresContext(pc1.getPresContextID());
					pc2.setStatus(pc1.getStatus());
					if (pc1.getStatus() == 0) {
						pc2.setAcceptedTransferSyntax(pc1.getAcceptedTransferSyntax());
					}
				}
				///
				HashMap<String, String> vrs2;
				HashMap<String,RoleSelection> vrs1 = userInfo.getVRoleSelection();
				if (vrs1 == null) {
					vrs2 = null;
				} else {
					vrs2 = new HashMap<String, String>();	
					for (Iterator<RoleSelection> i = vrs1.values().iterator() ; i.hasNext() ;) {				
						RoleSelection rs = i.next();
						vrs2.put(rs.getSOPClassUID(),rs.getRole());
					}
				}
				////
				bridgeAssociate.setUserInfo(new UserInfo(calledMaximunLength,calledImplementationClassUID,calledImplementationVersion,vrs2));
				bridgeAssociate.isPreparedRPS = true;	
			}		} else if (PDUType == 0x03){						A_AssociateRJ associateRJ = new A_AssociateRJ(this);			associateRJ.readRQ();			if (StaticProperties.VERBOSE)				StaticProperties.out.println(associateRJ);
				
			if (bridgeAssociate != null) {
				associateRJ = new A_AssociateRJ(bridgeAssociate);
				associateRJ.writeRQ();
			}		} else {
			throw new IOException("Unknown Upper Layer Service: "+Integer.toHexString(PDUType));
		}
		return PDUType;
	}
	
	/**
	 *	Read incoming association
	 *	@throws IOException If an I/O error occurs
	 */
	public void readRQ() throws IOException {
		TYPE = A_Associate.RQ;
		ReadBuffer readBuffer = new ReadMediaBigEndian(inputBuffer,StaticProperties.TS_BIG_ENDIAN_EXPLICIT);
		int inLength = 68;
		int PDULength;

		// 
		readBuffer.read();				
		
		PDULength = readBuffer.read4Int(); // length
		readBuffer.read2Int(); // protocol version
		readBuffer.read2Int(); // reserved
			
		calledEntity = readBuffer.readString(16);
		callingEntity = readBuffer.readString(16);			
						
		readBuffer.readBytes(32);

		appContext.readRQ (readBuffer);
			
		
		inLength += appContext.getLength();				
		try {

			int type = 0;
			while(inLength < PDULength){
				type = readBuffer.read();	
	    		if ((type == 0x20) || (type == 0x21)) {
					PresContext presContext = new PresContext();
	    			presContext.readRQ(readBuffer);
					vPresContext.addPresContext(presContext);
					inLength += presContext.getLength();											
	    		}  else if (type == 0x50){	    				
	    			userInfo.readRQ (readBuffer);
					inLength += userInfo.getLengthPeer();
					
					callingImplementationVersion = userInfo.getImplementationVersionPeer();
					callingImplementationClassUID = userInfo.getImplementationClassPeer();
					callingMaximunLength = userInfo.getMaximunLengthPeer();						
				} else {
					throw new IOException("Unknown Item Type: "+Integer.toHexString(type));
				}
			}
		} catch(IOException e){
			e.printStackTrace ();			
		}
	}
	
	/**
	 *	Write reponse association
	 *	@throws IOException If an I/O error occurs
	 */
	public void writeRPS() throws IOException {
		TYPE = A_Associate.RPS;
		
		if(!isPreparedRPS)
			vPresContext.prepareRPS();
			
		WriteBuffer writeBuffer = new WriteMediaBigEndian(outputBuffer,StaticProperties.TS_BIG_ENDIAN_EXPLICIT);
		writeBuffer.write(0x02);
		writeBuffer.write(0x00);
	
		writeBuffer.write4Int(getLength()-6);
		writeBuffer.write(0x00);
		writeBuffer.write(0x01); 
		writeBuffer.writeBytes(0x00,2);

		writeBuffer.writeString(calledEntity);
		writeBuffer.writeString(callingEntity);

		writeBuffer.writeBytes(0x00,32);

		if (appContext != null) 
			appContext.writeRPS(writeBuffer);
		
		vPresContext.writeRPS (writeBuffer);
		
		if (userInfo != null)	
			userInfo.writeRPS(writeBuffer);		
	}
	
	int getLength(){
		int length = 1+1+4+2+2+16+16+32;

		if (appContext != null)
		{
			length += appContext.getLength();			
		}
				
		length += vPresContext.getLength();

		if (userInfo != null) 
		{
			length += userInfo.getLength();
		}

		return length;
    } 


	
	/**
	 * 	Reject an association request sent by a remote association requester application.
	 * 
	 * 	@param result 
	 * <p>One of the following values shall be used:</p>
	 * <ul>
	 * 	<li>1 - REJECTED_PERMANENT
	 * 	<li>2 - REJECTED_TRANSIENT
	 * </ul>
	 * 	@param reason
	 * 	<p>Reason specifies why the association is being rejected. 
	 * 					it shall take one of the following:</p>
	 * <ul>
	 * 	<li>1 - NO_REASON_GIVEN
	 * 	<li>2 - APPLICATION_CONTEXT_NOT_SUPPORTED
	 * 	<li>3 - CALLING_AET_NOT_RECOGNIZED
	 * 	<li>7 - CALLED_AET_NOT_RECOGNIZED
	 * </ul>
	 */
	public void reject(int result,int reason) {
		try {
			A_AssociateRJ associateRJ = new A_AssociateRJ(this);
			associateRJ.setResult(result);
			associateRJ.setSource(1);
			associateRJ.setReason(reason);			
			associateRJ.writeRQ();
		}catch(IOException e){
			e.printStackTrace();
		}	
	}
	
	/**
	 *	Close stream
	 *  @throws IOException If an I/O error occurs
	 */
	public void close() throws IOException {
		input.close();
		output.close();
	}


	public String toString() {	
		StringBuffer str = new StringBuffer();

		if (TYPE == A_Associate.RQ) {
			str.append ("[Association RQ]"+StaticProperties.ln);						
			str.append ("Request Parameters"+StaticProperties.ln);
		} else {
			str.append ("[Association RPS]"+StaticProperties.ln+StaticProperties.ln);
			str.append ("Association Parameters Negotiated      "+StaticProperties.ln);
		}

		str.append ("Calling Application Name:               "+callingEntity+StaticProperties.ln);
		str.append ("Called Application Name:                "+calledEntity+StaticProperties.ln+StaticProperties.ln);
		
		if (appContext != null)
			str.append (appContext+StaticProperties.ln);
		
		if (vPresContext != null)
			str.append (vPresContext+StaticProperties.ln);
				
		if (userInfo != null)
			str.append (userInfo+StaticProperties.ln);
		
		return str.toString ();		
	}
}