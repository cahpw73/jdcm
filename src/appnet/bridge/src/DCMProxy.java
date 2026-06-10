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

import java.net.BindException;
import java.net.ConnectException;
import java.net.Socket;
import java.net.ServerSocket;
import java.net.SocketException;
import java.io.IOException;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Properties;

import jdcm.A_Abort;
import jdcm.A_Associate;
import jdcm.A_Release;
import jdcm.C_Echo;
import jdcm.C_Find;
import jdcm.C_Get;
import jdcm.C_Move;
import jdcm.C_Store;
import jdcm.DCMServer;
import jdcm.DicomSet;
import jdcm.DimseService;
import jdcm.N_Action;
import jdcm.N_Create;
import jdcm.N_Delete;
import jdcm.N_Event_Report;
import jdcm.N_Get;
import jdcm.N_Set;
import jdcm.StaticProperties;


public class DCMProxy extends DCMServer {
	
	private A_Associate associateRQ;
	private A_Associate associate;
	private static Properties properties; 
	private static int proxyPort;
	private static HashMap<String, String> links;
	private static String fileProperties;
	private static Socket socketRQ;
	
	private static String[] split(String value){
		String[] str = new String[2];
		int index = value.indexOf(',');
		str[0] = value.substring(0,index);
		str[1] = value.substring(index+1,value.length());
		return str; 
	}
	
	public static void init() throws Exception {
		properties = new Properties();
		FileInputStream input = new FileInputStream(fileProperties);
		properties.load(input);
		proxyPort = Integer.parseInt(properties.getProperty("PROXY_PORT"));
		
		links = new HashMap<String, String>();		
		String value;
		int k = 1;
		String str[];
		do{
			value = properties.getProperty("LINK"+k);
			if(value != null){
				str = split(value);				
				links.put(str[0],str[1]);
			}
			
			k++;
		}while(value != null);		
	} 
	
	public DCMProxy(Socket socket) throws IOException {
		super(socket);
	}
	
	public void A_Associate(A_Associate associate) throws IOException {
		System.out.println();
		System.out.println("[A_Associate]");
		this.associate = associate;
		associate.readRQ();
		System.out.println("calling "+associate.getCallingEntity());
		System.out.println("called "+associate.getCalledEntity());
		
		
		System.out.println(links);
		String value = links.get(associate.getCallingEntity().toUpperCase());
		System.out.println("valueRQ "+value);
		if (value == null){
			associate.reject(A_Associate.REJECTED_PERMANENT,1);//A_Associate.REASON_NO_REASON_GIVEN);
			return;
		}
		String add = (String)properties.get(value);		
		String[] str = split(add);
		String host = str[0]; 
		int port =  Integer.parseInt(str[1]);
		
		try{
			socketRQ = new Socket(host,port);
			associateRQ = new A_Associate(socketRQ,associate);
			associateRQ.writeRQ();
			
			associateRQ.readRPS();		
			associate.writeRPS();
			System.out.println(associate);		
		} catch(ConnectException e) {
			e.printStackTrace();
			associate.reject(0,0);
		}
	}

	public void A_Release(A_Release release) throws IOException {
		System.out.println();
		System.out.println("[A_Release]");
		
		try {
			release.readRQ ();
			
			A_Release releaseRQ = new A_Release(associateRQ);			
			releaseRQ.writeRQ ();
			releaseRQ.readRPS ();
			
			release.writeRPS ();
		} catch(IOException e) {
			//e.printStackTrace ();
		}
		associateRQ.close ();
		socketRQ.close();
	}
	
	public void A_Abort(A_Abort abort) throws IOException {
		System.out.println();
		System.out.println("[A_Abort]");
		try {			
			abort.readRQ();					
			A_Abort abortRQ = new A_Abort(associateRQ);
			abortRQ.writeRQ ();
			abortRQ.setReason(abort.getReason());
			abortRQ.setSource(abort.getSource());
			
			
		} catch(IOException e) {
			e.printStackTrace ();
		}
		associateRQ.close ();
		socketRQ.close();	
	}
	
	public void C_Echo(DimseService dimseService) throws IOException {
		System.out.println("[C_Echo]");
		
		C_Echo echo = (C_Echo) dimseService;
		C_Echo echoRQ = new C_Echo(associateRQ);
		echoRQ.setPresContextID(echo.getPresContextID());
		echoRQ.setMessageID(echo.getMessageID());
		echoRQ.setAffectedSOPClassUID(echo.getAffectedSOPClassUID());
		echoRQ.writeRQ (null);
		
		echoRQ.readRPS ();
		echo.setMessageIDBeingRespondedTo(echoRQ.getMessageIDBeingRespondedTo());
		echo.setStatus(echoRQ.getStatus());
		echo.writeRPS(null);
	}
	
	public void C_Store(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[C_Store]");
		
		C_Store store = (C_Store) dimseService;
		DicomSet dicomSet = store.readRQ();
		C_Store storeRQ = new C_Store(associateRQ);
		storeRQ.setPresContextID(store.getPresContextID());
		
		storeRQ.setMessageID(store.getMessageID());
		storeRQ.setAffectedSOPClassUID(store.getAffectedSOPClassUID());
		storeRQ.setAffectedSOPInstanceUID(store.getAffectedSOPInstanceUID());		
		storeRQ.setPriority(store.getPriority());
		storeRQ.setMoveOriginatorAETitle(store.getMoveOriginatorAETitle());
		storeRQ.setMoveOriginatorMessageID(store.getMoveOriginatorMessageID());
		storeRQ.writeRQ (dicomSet);
		
		storeRQ.readRPS ();
		store.setStatus(storeRQ.getStatus());
		store.writeRPS(null);
	}
	
	public void C_Move(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[C_Move]");
		
		C_Move move			= (C_Move) dimseService;
		DicomSet dicomSet = move.readRQ();	
		
		C_Move moveRQ = new C_Move(associateRQ);
		moveRQ.setPresContextID(move.getPresContextID());
		moveRQ.setMessageID(move.getMessageID());
		moveRQ.setAffectedSOPClassUID(move.getAffectedSOPClassUID());
		moveRQ.setPriority(move.getPriority());		
		moveRQ.setCstoreSubOp (move.getCstoreSubOp());		
		moveRQ.writeRQ (dicomSet);
		
		int 	subOpRemaining;
		do {
			dicomSet = moveRQ.readRPS ();
			subOpRemaining	= moveRQ.getSubOpRemaining();
									
			move.setStatus (moveRQ.getStatus ());
			move.setMessageIDBeingRespondedTo(moveRQ.getMessageIDBeingRespondedTo());			
			move.setSubOpCompletedSuccessfully(moveRQ.getSubOpCompletedSuccessfully());
			move.setSubOpRemaining(subOpRemaining);
			move.setSubOpFailed(moveRQ.getSubOpFailed());
			move.setSubOpWarnings(moveRQ.getSubOpWarnings());			
			move.writeRPS(dicomSet);			
		} while(subOpRemaining != 0);
	}
	
	public void C_Find(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[C_Find]");
		
		C_Find find = (C_Find)dimseService;
		DicomSet dicomSet = find.readRQ();
		
		C_Find findRQ = new C_Find(associateRQ);
		findRQ.setPresContextID(find.getPresContextID());
		findRQ.setMessageID(find.getMessageID());
		findRQ.setAffectedSOPClassUID(find.getAffectedSOPClassUID());
		findRQ.setPriority(find.getPriority());
		
		findRQ.writeRQ (dicomSet);
		
		int status;		
		do{
			dicomSet = findRQ.readRPS();
			status = findRQ.getStatus ();			
			find.setStatus (status);
			find.setMessageIDBeingRespondedTo(findRQ.getMessageIDBeingRespondedTo());			
			find.writeRPS(dicomSet);
			
			System.out.println();
			System.out.println(dicomSet);
			System.out.println("status: "+status);
		} while(status != 0);
	}

	public void C_Get(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[C_Get]");
		
		C_Get get = (C_Get)dimseService;
		DicomSet dicomSet = get.readRQ();
		
		C_Get getRQ = new C_Get(associateRQ);
		getRQ.setPresContextID(get.getPresContextID());
		getRQ.setMessageID(get.getMessageID());
		getRQ.setAffectedSOPClassUID(get.getAffectedSOPClassUID());
		getRQ.setPriority(get.getPriority());
		getRQ.writeRQ (dicomSet);
		
		int remaining;		
		do{
			
			C_Store store = new C_Store(associateRQ);
			dicomSet = store.readRQ();
			
			C_Store storeRQ = new C_Store(associate);
			storeRQ.writeRQ(dicomSet);
			storeRQ.readRPS();
			
			store.writeRPS(null);
			
			dicomSet = getRQ.readRPS();
			
			get.setMessageIDBeingRespondedTo(getRQ.getMessageIDBeingRespondedTo());
			get.setStatus(getRQ.getStatus());
			remaining = getRQ.getSubOpRemaining();			
			get.setSubOpRemaining(remaining);
			get.setSubOpCompletedSuccessfully(getRQ.getSubOpCompletedSuccessfully());
			get.setSubOpFailed(getRQ.getSubOpFailed());
			get.setSubOpWarnings(getRQ.getSubOpWarnings());
			
			get.writeRPS(dicomSet);
		} while(remaining != 0);
		getRQ.readRPS();
		get.writeRPS(null);
	
	}
	
	public void N_Event_Report(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[N_Event_Report]");
		
		N_Event_Report eventReport = (N_Event_Report) dimseService;
		DicomSet dicomSet = eventReport.readRQ();
		N_Event_Report eventReportRQ = new N_Event_Report(associateRQ);
		eventReportRQ.setPresContextID(eventReport.getPresContextID());
		eventReportRQ.setMessageID(eventReport.getMessageID());
		eventReportRQ.setAffectedSOPClassUID(eventReport.getAffectedSOPClassUID());
		eventReportRQ.setAffectedSOPInstanceUID(eventReport.getAffectedSOPInstanceUID());
		eventReportRQ.setEventTypeID(eventReport.getEventTypeID());
		eventReportRQ.writeRQ (dicomSet);
		
		dicomSet = eventReportRQ.readRPS ();
		eventReport.setMessageIDBeingRespondedTo(eventReportRQ.getMessageIDBeingRespondedTo());
		eventReport.setEventTypeID(eventReport.getEventTypeID());
		eventReport.setStatus(eventReportRQ.getStatus());
		eventReport.writeRPS(dicomSet);
	}
	
	/**
	 * Override this methode to support DIMSE N-GET requests 
	 */	
	public void N_Get(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[N_Get]");
		
		N_Get get = (N_Get) dimseService;
		DicomSet dicomSet = get.readRQ();
		N_Get getRQ = new N_Get(associateRQ);
		getRQ.setPresContextID(get.getPresContextID());
		getRQ.setMessageID(get.getMessageID());
		getRQ.setRequestedSOPClassUID(get.getRequestedSOPClassUID());
		getRQ.setRequestedSOPInstanceUID(get.getRequestedSOPInstanceUID());
		getRQ.setAttributeList(get.getAttributeList());
		getRQ.writeRQ (null);
		
		dicomSet = getRQ.readRPS ();
		get.setMessageIDBeingRespondedTo(getRQ.getMessageIDBeingRespondedTo());
		get.setAffectedSOPClassUID(getRQ.getAffectedSOPClassUID());
		get.setAffectedSOPInstanceUID(getRQ.getAffectedSOPInstanceUID());
		get.setStatus(getRQ.getStatus());
		get.writeRPS(dicomSet);
	}

	/**
	 * Override this methode to support DIMSE N-SET requests 
	 */	
	public void N_Set(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[N_Set]");
		
		N_Set set = (N_Set) dimseService;
		DicomSet dicomSet = set.readRQ();
		N_Set setRQ = new N_Set(associateRQ);
		setRQ.setPresContextID(set.getPresContextID());
		
		setRQ.setMessageID(set.getMessageID());
		setRQ.setRequestedSOPClassUID(set.getRequestedSOPClassUID());
		setRQ.setRequestedSOPInstanceUID(set.getRequestedSOPInstanceUID());	
		setRQ.writeRQ (dicomSet);
		
		dicomSet = setRQ.readRPS ();
		set.setMessageIDBeingRespondedTo(setRQ.getMessageIDBeingRespondedTo());
		set.setAffectedSOPClassUID(setRQ.getAffectedSOPClassUID());
		set.setAffectedSOPInstanceUID(setRQ.getAffectedSOPInstanceUID());
		set.setStatus(setRQ.getStatus());
		set.writeRPS(dicomSet);
	}
	
	/**
	 * Override this methode to support DIMSE N-ACTION requests 
	 */	
	public void N_Action(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[N_Action]");
		
		N_Action action = (N_Action) dimseService;
		DicomSet dicomSet = action.readRQ();
		
		N_Action actionRQ = new N_Action(associateRQ);
		actionRQ.setPresContextID(action.getPresContextID());

		actionRQ.setMessageID(action.getMessageID());
		actionRQ.setRequestedSOPClassUID(action.getRequestedSOPClassUID());
		actionRQ.setRequestedSOPInstanceUID(action.getRequestedSOPInstanceUID());
		actionRQ.setActionTypeID(action.getActionTypeID());	
		actionRQ.writeRQ (dicomSet);
		
		dicomSet = actionRQ.readRPS ();
		action.setMessageIDBeingRespondedTo(actionRQ.getMessageIDBeingRespondedTo());
		action.setActionTypeID(actionRQ.getActionTypeID());
		action.setAffectedSOPClassUID(actionRQ.getAffectedSOPClassUID());
		action.setAffectedSOPInstanceUID(actionRQ.getAffectedSOPInstanceUID());
		action.setStatus(action.getStatus());
		action.writeRPS(dicomSet);
	}
	
	/**
	 * Override this methode to support DIMSE N-CREATE requests 
	 */		
	public void N_Create(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[N_Create]");
		
		N_Create create = (N_Create) dimseService;
		DicomSet dicomSet = create.readRQ();
		N_Create createRQ = new N_Create(associateRQ);
		createRQ.setPresContextID(create.getPresContextID());
		createRQ.setMessageID(create.getMessageID());
		createRQ.setAffectedSOPClassUID(create.getAffectedSOPClassUID());
		createRQ.setAffectedSOPInstanceUID(create.getAffectedSOPInstanceUID());		
		createRQ.writeRQ (dicomSet);
		
		
		dicomSet = createRQ.readRPS ();
		create.setMessageIDBeingRespondedTo(createRQ.getMessageIDBeingRespondedTo());
		create.setAffectedSOPClassUID(createRQ.getAffectedSOPClassUID());
		create.setAffectedSOPInstanceUID(createRQ.getAffectedSOPInstanceUID());		
		create.setStatus(createRQ.getStatus());		
		create.writeRPS(dicomSet);
	}

	/**
	 * Override this methode to support DIMSE N-DELETE requests 
	 */		
	public void N_Delete(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[N_Delete]");
		
		N_Delete delete = (N_Delete) dimseService;
		delete.readRQ();
		N_Delete deleteRQ = new N_Delete(associateRQ);
		deleteRQ.setPresContextID(delete.getPresContextID());
		deleteRQ.setMessageID(delete.getMessageID());				
		deleteRQ.setRequestedSOPClassUID(delete.getRequestedSOPClassUID());
		deleteRQ.setRequestedSOPInstanceUID(delete.getRequestedSOPInstanceUID());
		deleteRQ.writeRQ (null);
		
		deleteRQ.readRPS ();
		deleteRQ.setMessageIDBeingRespondedTo(delete.getMessageIDBeingRespondedTo());
		deleteRQ.setAffectedSOPClassUID(delete.getAffectedSOPClassUID());
		deleteRQ.setAffectedSOPInstanceUID(delete.getAffectedSOPInstanceUID());
		deleteRQ.setStatus(delete.getStatus());
		delete.writeRPS(null);
	}
	
	public void C_Cancel(DimseService dimseService){		
		System.out.println("C_CancelRQ");
		dimseService.writeCancelRQ();
	}
		
	public static void main(String[] args) {
		try {			
			DCMProxy		dcmProxy;
			Socket			socket;
			StaticProperties.VERBOSE = true;
			
			if (args.length >= 1){
				fileProperties = args[0];
			} else{
				fileProperties = "confproxy.txt";
			}
			DCMProxy.init();
			ServerSocket	serverSocket=new ServerSocket(proxyPort);
			
			System.out.println("Listen connection on port: "+proxyPort);
			while(true) {
				socket		= serverSocket.accept();				
				dcmProxy	= new DCMProxy(socket);
				dcmProxy.start();
			}
		} catch (BindException e) {
			System.out.println("port "+proxyPort+" in use");			
		} catch (SocketException e) {
			System.out.println("socket error occurred");			
		}catch(IOException e){
			System.out.println(e.getMessage());			
			System.out.println("***** Connection closed");
		} catch(Exception e){
			e.printStackTrace();			
		}
	}
}