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

import java.io.InputStream;
import java.io.IOException;
import java.net.Socket;


/**
 * 
 * When an application acts as an receiver SCP, it waits for incoming TCP/IP connections
 * at a certain port number and devotes a DCMServer thread to every incoming connection.
 * The service provided is implemented in the methods <code>(C_Store, C_Find, C_Move, C_Get,
 * N_Action, N_Create, N_Delete, N_Get, N_Event_Report)</code> defined by a sub-class that
 * override the DCMServer methods. 	
 * <p>	
 * The general pattern for a service method is to extract information from the request,
 * access external resources, and then populate the response based on that information. 
 *
 *	@see DimseService
 *	@see A_Associate
 *	@see A_Release
 *	@see A_Abort
 */
 
public class DCMServer extends Thread {
	
	private 	A_Associate 	associate;
	private 	A_Release		release;
	private		A_Abort			abort;
	private		Socket			socket;
	private 	InputStream		input;
	
	protected DCMServer(Socket socket) throws IOException {
		this.socket = socket;
		input = socket.getInputStream ();
	}
	
	/**
	 * Override this methode to retrieve association information
	 */
	public void A_Associate(A_Associate associate) throws IOException {
		associate.readRQ ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(associate);		
		associate.writeRPS ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(associate);
	}

	/**
	 * Override this methode to retrieve release information
	 */
	public void A_Release(A_Release release) throws IOException {
		try {
			release.readRQ ();
			release.writeRPS ();
			if (StaticProperties.VERBOSE)
				StaticProperties.out.println(release);					} catch(Exception e){
			if (StaticProperties.VERBOSE)
				StaticProperties.out.println(e.getMessage());
		}
	}

	/**
	 * Override this methode to retrieve abort information
	 */	
	public void A_Abort(A_Abort abort) throws IOException {
		try {
			abort.readRQ ();
			if (StaticProperties.VERBOSE)
				StaticProperties.out.println(abort);
		} catch(Exception e){
			if (StaticProperties.VERBOSE)
				StaticProperties.out.println(e.getMessage());
		}
	}
	
	/**
	 * Override this methode to support DIMSE C-ECHO requests 
	 */
	public void C_Echo(C_Echo cecho) throws IOException {	
		cecho.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cecho);		
		cecho.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cecho);		
	}
	
	/**
	 * Override this methode to support DIMSE C-STORE requests 
	 */
	public void C_Store(C_Store cstore) throws IOException {		
		cstore.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cstore);		
		cstore.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cstore);		
	}

	/**
	 * Override this methode to support DIMSE C-MOVE requests 
	 */	
	public void C_Move(C_Move cmove) throws IOException {
		cmove.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cmove);		
		cmove.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cmove);
	}

	/**
	 * Override this methode to support DIMSE C-FIND requests 
	 */		
	public void C_Find(C_Find cfind) throws IOException {
		cfind.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cfind);		
		cfind.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cfind);		
	}

	/**
	 * Override this methode to support DIMSE C-GET requests 
	 */			
	public void C_Get(C_Get cget) throws IOException {
		cget.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cget);		
		cget.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cget);				
	}		
	
	/**
	 * Override this methode to support DIMSE C-CANCEL requests 
	 */			
	public void C_Cancel(DimseService dimseService) throws IOException{
		dimseService.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(dimseService);
	}

	/**
	 * Override this methode to support DIMSE N-EVENT-REPORT requests 
	 */	
	public void N_Event_Report(N_Event_Report neventReport) throws IOException {
		neventReport.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(neventReport);		
		neventReport.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(neventReport);
	}
	
	/**
	 * Override this methode to support DIMSE N-GET requests 
	 */	
	public void N_Get(N_Get nget) throws IOException {
		nget.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(nget);				
		nget.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(nget);
	}

	/**
	 * Override this methode to support DIMSE N-SET requests 
	 */	
	public void N_Set(N_Set nset) throws IOException {
		nset.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(nset);		
		nset.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(nset);
	}
	
	/**
	 * Override this methode to support DIMSE N-ACTION requests 
	 */	
	public void N_Action(N_Action naction) throws IOException {
		naction.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(naction);		
		naction.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(naction);
	}
	
	/**
	 * Override this methode to support DIMSE N-CREATE requests 
	 */		
	public void N_Create(N_Create ncreate) throws IOException {
		ncreate.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(ncreate);		
		ncreate.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(ncreate);
	}

	/**
	 * Override this methode to support DIMSE N-DELETE requests 
	 */		
	public void N_Delete(N_Delete ndelete) throws IOException {
		ndelete.readRQ();
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(ndelete);		
		ndelete.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(ndelete);
	}
	
	private void auxDimseService() throws IOException {
		if (associate == null) 
			throw new IOException();
			
		ReadBuffer readBuffer = new ReadPDataLittleEndian(associate.getInputBuffer(),StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		DicomGroup msgRQ = new DicomGroup(readBuffer);
		int presContextID = readBuffer.getPresContextID ();		
		dimseService(associate,msgRQ,presContextID);		
	}
	
	private void dimseService(A_Associate associate,DicomGroup msgRQ,int presContextID) throws IOException {
		int IDCommand = msgRQ.getElement(0x0100).getValueAsInt();
		

		switch (IDCommand) {
			case 0x0001:
				C_Store cstore = new C_Store(associate,msgRQ,presContextID);
				C_Store(cstore);			
			break;
			
			case 0x0030:
				C_Echo cecho = new C_Echo(associate,msgRQ,presContextID);
				C_Echo(cecho);
			break;
						
			case 0x0020:
				C_Find cfind = new C_Find(associate,msgRQ,presContextID);
				C_Find(cfind);			
			break;
						
			case 0x0021:
				C_Move move = new C_Move(associate,msgRQ,presContextID);
				C_Move(move);			
			break;
			
			case 0x0010:
				C_Get get = new C_Get(associate,msgRQ,presContextID);
				C_Get(get);	
			break;
						
			case 0x0FFF:
				DimseService dimseService = new DimseService(associate,msgRQ,presContextID);
				C_Cancel(dimseService);	
			break;
			case 0x0100:
				N_Event_Report neventReport = new N_Event_Report(associate,msgRQ,presContextID);
				N_Event_Report(neventReport);			
			break;
						
			case 0x0110:
				N_Get nget  = new N_Get(associate,msgRQ,presContextID);
				N_Get(nget);			
			break;
						
			case 0x0120:
				N_Set nset = new N_Set(associate,msgRQ,presContextID);
				N_Set(nset);			
			break;
						
			case 0x0130:
				N_Action naction = new N_Action(associate,msgRQ,presContextID);
				N_Action(naction);			
			break;
						
			case 0x0140:
				N_Create ncreate = new N_Create(associate,msgRQ,presContextID);
				N_Create(ncreate);
			break;
						
			case 0x0150:
				N_Delete ndelete = new N_Delete(associate,msgRQ,presContextID);
				N_Delete(ndelete);			
			break;

			default:
				throw new IOException("Unknown DIMSE Service: "+Integer.toHexString(IDCommand));		
		}			
	}
	
	
	public void run() {
		boolean exit = false;
		try {
			while(!exit) {				
				int type = input.read();				
 				switch (type) {
 					case 0x01:
 						associate = new A_Associate(socket);
						A_Associate(associate);
						exit = false;
 						break;
 					case 0x04:
						auxDimseService();
 						exit = false;
 						break;
              		case 0x05:
              			release = new A_Release(associate);
              			A_Release(release);
              			exit = true;
              			break;      
              		case 0x07:
						abort = new A_Abort(associate);
						A_Abort(abort);
						exit = true;						break;
					default:
						throw new IOException("Unknown Upper Layer Service: "+Integer.toHexString(type));
 				}
			}		
		} catch(IOException e) {			
			e.printStackTrace();			
 		}
 		try {
 			associate.close();				socket.close();
 		} catch(Exception e) { 			e.printStackTrace(); 		}
	}
}