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
 
import java.io.IOException;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.StringTokenizer;
import java.util.Enumeration;
import java.util.Properties;
import java.net.Socket;

import jdcm.*;

public class MoveSCU {
	
	private static String informationModel; 
	private static String peer;
	private static int port;
	private static String dcmFile; 
	private static Properties properties;
	
	public MoveSCU() throws IOException {
		properties = new Properties();
		FileInputStream input = new FileInputStream(dcmFile);
		properties.load(input); 
	}
	
	public String[] split(String value) {
		StringTokenizer st = new StringTokenizer(value,",");
		String[] ge = new String[2];		
		ge[0] = st.nextToken();
		ge[1] = st.nextToken();		
		return ge;			
	}
	
	public DicomSet getDataSetQuery(){
		DicomElement dicomElement;
		String key,value;
		String[] ge;
		int group,element;
		DicomSet dicomSet = new DicomSet();
		for (Enumeration<Object> e = properties.keys() ; e.hasMoreElements() ;) {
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
	
	public static void helpMessage(){
		
		System.out.println("jdcm: movescu "+StaticProperties.IMPLEMENTATION_VERSION);
		System.out.println("");
		System.out.println("usage: movescu [options] peer port dcmfile_in");
		System.out.println("");
		System.out.println("parameters:");
		System.out.println("    peer                    hostname of DICOM peer");
		System.out.println("    port                    tcp/ip port number of peer");
		System.out.println("    dcmfile_in              DICOM query file");
		System.out.println("");
		System.out.println("    general options:");
		System.out.println("    --version               print version information and exit");
		System.out.println("    -v                      verbose mode, print processing details");
		System.out.println("network options:");
		System.out.println("    query information model:");
		System.out.println("    -P                      use patient root information model (default)");
		System.out.println("    -S                      use study root information model");
		System.out.println("    -O                      use patient/study only information model");
		System.out.println("    application entity titles:");
		System.out.println("    -aet                    aetitle: string");
		System.out.println("                            set my calling AE title (default: JDCM)");
		System.out.println("    -aec                    aetitle: string");
		System.out.println("                            set called AE title of peer (default: ANY-SCP)");
		System.out.println("    -aem                    aetitle: string");
		System.out.println("                            set move destinat. AE title (default: MOVESCU)");
		System.out.println("    other network options:");
		System.out.println("    -pdu                    number of bytes: integer [4096..131072]");
		System.out.println("                            set max receive pdu to n bytes (default: 16384)");
										 		
	}		
	
	public static void main(String args[]) {
		
		int k = 0;
		boolean sortir = false;
		String remoteAET = "ANY-SCP";
		String moveAET = "MOVESCU";
		StaticProperties.VERBOSE = false;
		
		try {
			while(!sortir && k < args.length){
				if (args[k].equals("-v")){
					StaticProperties.VERBOSE = true;
					k++;
				}  else if (args[k].equals ("-P")){
					k++;
					informationModel = StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelMOVE;
				} else if (args[k].equals ("-S")) {
					k++;	
					informationModel = StaticProperties.SOPClass_StudyRootQueryRetrieveInformationModelMOVE;
				} else if (args[k].equals ("-O")) {
					k++;		
					informationModel = StaticProperties.SOPClass_PatientStudyOnlyQueryRetrieveInformationModelMOVE;				
				}  else if (args[k].equals("-aet")){
					StaticProperties.AET = args[k+1];
					k += 2;
				} else if (args[k].equals ("-aec")) {
					remoteAET =args[k+1];
					k += 2;
				}else if (args[k].equals("-aem")){
					moveAET =args[k+1];
					k += 2;
				} else if (args[k].equals("-pdu)")) {
					StaticProperties.MAXIMUN_LENGTH = Integer.parseInt(args[k+1]);
					k += 2;
				}else  {
					sortir = true;
				}
			}

			if ((StaticProperties.MAXIMUN_LENGTH > 131072) || (StaticProperties.MAXIMUN_LENGTH < 4096)){
				System.out.println("Invalid value for option -pdu");
				System.exit(0);
			}
				
			if (k < args.length) {
				peer = args[k];
				k++;
			} else {
				helpMessage();
				System.exit(0);			
			}

			if (k < args.length) {
				port = Integer.parseInt (args[k]);
				k++;
			} else {
				helpMessage();
				System.exit(0);			
			}
				
			if (k < args.length){
				dcmFile = args[k];
			} else {
				helpMessage();
				System.exit(0);				
			}
		
			MoveSCU moveSCU = new MoveSCU();	
			Socket socket = new Socket(peer,port);
			HashMap<String, String[]> hashMap = new HashMap<String, String[]>();
			
			hashMap.put(informationModel,new String[]{StaticProperties.TS_BIG_ENDIAN_EXPLICIT,
					   									StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT,
														StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT});
			A_Associate associate = new A_Associate(socket,StaticProperties.AET,remoteAET,hashMap,null);
			associate.writeRQ();
			
			if ((associate.readRPS() == A_Associate.ASSOCIATION_REJECTED)
				||!associate.getAcceptedPresContext().containsKey(informationModel)){			
					
				A_Release release = new A_Release(associate);
				release.writeRQ();
				release.readRPS();
					
				associate.close();
				socket.close();
				return;
			}
				
			C_Move move = new C_Move(associate);
			move.setAffectedSOPClassUID(informationModel);		
			DicomSet dicomSet = moveSCU.getDataSetQuery();  
			
			move.setCstoreSubOp (moveAET);			
			move.writeRQ(dicomSet);
			
			int status;
			do {
				move.readRPS();				
				status = move.getStatus();
				if (StaticProperties.VERBOSE){		
					System.out.println();
					System.out.println(move.getCommandRPS());
				}
			} while(status == 0xFF00);
			
			A_Release release = new A_Release(associate);
			release.writeRQ();
			release.readRPS();
				
			associate.close();
			socket.close();
    	} catch(Exception e) {
    		e.printStackTrace();
    	}			
	}
}
