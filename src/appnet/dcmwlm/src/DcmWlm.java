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

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Properties;
import java.util.StringTokenizer;

import jdcm.A_Associate;
import jdcm.C_Echo;
import jdcm.C_Find;
import jdcm.DCMServer;
import jdcm.DicomElement;
import jdcm.DicomSet;
import jdcm.StaticProperties;

public class DcmWlm extends DCMServer {

	protected String informationModel;
	private static ArrayList<DicomSet> aList = new ArrayList<DicomSet>();
	private static boolean VERBOSE = false;
	
	public DcmWlm(Socket socket) throws IOException {
		super(socket);	
	}
	
	public static String[] split(String value) {
		StringTokenizer st = new StringTokenizer(value,",");
		String[] ge = new String[2];		
		ge[0] = st.nextToken();
		ge[1] = st.nextToken();		
		return ge;			
	}
	
	public static DicomSet readItem(Properties properties){
		DicomElement dicomElement;
		String key,value;
		String[] ge;
		int group,element;
		DicomSet dicomSet = new DicomSet();
		for (Enumeration<?> e = properties.keys() ; e.hasMoreElements() ;) {
			key = (String)e.nextElement();
			value =  properties.getProperty(key).trim();
			ge = split(key);
			group = Integer.parseInt(ge[0],16);
			element = Integer.parseInt(ge[1],16);
			dicomElement = new DicomElement(group,element,StaticProperties.getVR(group,element),value);
			dicomSet.setElement(dicomElement);
		}
		return dicomSet;
	}
	
	public static void initDB() throws IOException {
		DicomSet dicomSet;
		int k = 0;
		try{
			do {
				k++;
				FileInputStream fis = new FileInputStream("wklist"+k+".dump");					
				Properties property = new Properties();
				property.load(fis);
				dicomSet = readItem(property);
				aList.add(dicomSet);
			} while(true);
		} catch(FileNotFoundException e){}
	}
    
	private DicomSet readDicomSet(DicomSet dicomSetQ,DicomSet dicomSet){
		DicomSet dsr = new DicomSet();
		DicomElement de;
		for (Iterator<DicomElement> i = dicomSetQ.getDicomElements(); i.hasNext();){
			de = (DicomElement)i.next();
			dsr.setElement(dicomSet.getElement(de.getGroup(),de.getElement()));
		}
		return dsr;
	}
	
	private ArrayList<DicomSet> read(DicomSet dicomSetQ){
		DicomSet dicomSet;
		DicomSet dsr;
		ArrayList<DicomSet> raList = new ArrayList<DicomSet>();
		for (Iterator<DicomSet> i = aList.iterator();i.hasNext();){
			dicomSet = i.next();
			dsr = readDicomSet(dicomSetQ,dicomSet);
			raList.add(dsr);
		}
		return raList;
	}

	//incoming assocition
    public void A_Associate(A_Associate associate) throws IOException {
        associate.readRQ();                
        //Everything you need to know about the 
        //association is provided in the associate object
        if (VERBOSE){
        	System.out.println("CallingEntity "+associate.getCallingEntity());
        	System.out.println("CalledEntity  "+associate.getCalledEntity());
        }
        associate.writeRPS();
    }

    //Verification SCP (C-ECHO) 
    public void C_Echo(C_Echo cecho) throws IOException {
    	cecho.readRQ();
    	cecho.setStatus((short)0x0000);
    	cecho.writeRPS(null);		
    }

    // Find SCP
	public void C_Find(C_Find cfind)throws IOException {
		System.out.println("[C_Find]");
		int messageID = cfind.getMessageID();
		DicomSet dicomSet = cfind.readRQ();
		if (VERBOSE){
			System.out.println("RQ:");
			System.out.println(dicomSet);
		}
		informationModel = cfind.getAffectedSOPClassUID();
		
		ArrayList<DicomSet> aList = read(dicomSet);

		for (Iterator<DicomSet> i = aList.iterator(); i.hasNext() ;) {						
			dicomSet = i.next();
			if (VERBOSE)
				System.out.println(dicomSet);			
			cfind.setMessageIDBeingRespondedTo(messageID);			
			cfind.setStatus(C_Find.STATUS_PENDING);
			cfind.writeRPS(dicomSet);
		}
		cfind.setMessageIDBeingRespondedTo(messageID);
		cfind.setStatus(C_Find.STATUS_SUCCESS);
		cfind.writeRPS(null);
	}

	private static void helpMessage(){
		System.out.println("jdcm: dcmwlm "+StaticProperties.IMPLEMENTATION_VERSION);		
		System.out.println();
		System.out.println("usage: dcmwlm port");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    port                tcp/ip port number to listen on (default: 5555)");
		System.out.println();
		System.out.println("general options:");			
		System.out.println("    -h                  print this help text and exit");
		System.out.println("    --version           print version information and exit");
		System.out.println("    -v                  debug mode, print debug information");
		System.out.println();
		System.out.println("network options:");
		System.out.println("    -xf                 filename: string");
		System.out.println("                        use presentation Context from config file");		
		System.out.println("    -aet                aetitle: string");
		System.out.println("                        set my AE title (default: JDCM)");
		System.out.println("    -pdu                number of bytes: integer [4096..131072]");
		System.out.println("                        set max receive pdu to n bytes (default: 16384)");
	}

	public static void main(String[] args) {
		
		boolean exit 	= false;
		int port = 5555;
		StaticProperties.VERBOSE = true;
		String associateConf  = null;
		try{
			int k = 0;
			if (args.length != 0) {
				while(!exit && k < args.length){
					if (args[k].equals("-h")){
						DcmWlm.helpMessage();
						System.exit(0);						
					} else if (args[k].equals("--version")) {
						System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
						System.exit(0);
					} else if (args[k].equals("-v")){
						VERBOSE = true;
						k++;						
					} else if (args[k].equals("-aet")){
						StaticProperties.AET = args[k+1];
						k += 2;
					} else if (args[k].equals("-pdu")) {
						StaticProperties.MAXIMUN_LENGTH = Integer.parseInt(args[k+1]);
						k += 2;
					} else if (args[k].equals("-xf")){ 
						associateConf = args[k+1];
						k += 2;					
					} else {
						exit = true;
					}				
				}
				
				if ((StaticProperties.MAXIMUN_LENGTH > 131072) || (StaticProperties.MAXIMUN_LENGTH < 4096)){
					System.out.println("Invalid value for option -pdu");
					System.exit(0);
				}
					
				if (k < args.length) {
					port = Integer.parseInt(args[k]);			
					k++;
				}
			}

			if (associateConf != null)
				StaticProperties.setAssociateConf(associateConf);
			
			DcmWlm.initDB();
			
			DcmWlm	dcmWlm;
			Socket	socket;						
			ServerSocket	serverSocket=new ServerSocket(port);
		
			System.out.println("Listen connection on port: "+port);
			while(true) {			
				socket		= serverSocket.accept();				
				dcmWlm	= new DcmWlm(socket);
				dcmWlm.start();				
			}
		} catch (BindException e) {
			System.out.println("port "+port+" in use");			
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
