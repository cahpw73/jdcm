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
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Properties;
import java.util.StringTokenizer;

import jdcm.A_Associate;
import jdcm.A_Release;
import jdcm.C_Get;
import jdcm.C_Store;
import jdcm.DicomElement;
import jdcm.DicomSet;
import jdcm.StaticProperties;

public class GetSCU {
	
	private static String informationModel;
	private static String remoteAET; 
	private static String peer;
	private static int port;
	private static String dcmFile; 
	private static Properties properties;
	
	public GetSCU() throws IOException {
		properties = new Properties();
		InputStream input = new FileInputStream(dcmFile);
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

	public static void helpMessage() {
		System.out.println("jdcm: getscu "+StaticProperties.IMPLEMENTATION_VERSION);
		System.out.println();
		System.out.println("usage: getscu [options] peer port dcmfile_in");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    peer                    hostname of DICOM peer");
		System.out.println("    port                    tcp/ip port number of peer");
		System.out.println("    dcmfile_in              DICOM query file");
		System.out.println();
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
		System.out.println("other network options:");
		System.out.println("    -pdu                    number of bytes: integer [4096..131072]");
		System.out.println("                            set max receive pdu to n bytes (default: 16384)");
	}
	
	public static void main(String args[]) {
		StaticProperties.VERBOSE = false;
		GetSCU getSCU;		
		remoteAET = "ANY-SCP"; 
		try {			
			boolean exit = false;
			int k = 0;
			
			informationModel = StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelGET;
			
			while(!exit && k < args.length){
				if (args[k].equals("-v")){
					StaticProperties.VERBOSE = true;
					k++;
				} else if (args[k].equals ("-P")){
					k++;
					informationModel = StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelGET;
				} else if (args[k].equals ("-S")) {
					k++;	
					informationModel = StaticProperties.SOPClass_StudyRootQueryRetrieveInformationModelGET;
				} else if (args[k].equals ("-O")) {
					k++;		
					informationModel = StaticProperties.SOPClass_PatientStudyOnlyQueryRetrieveInformationModelGET;				
				}  else if (args[k].equals("-aet")){
					StaticProperties.AET = args[k+1];
					k += 2;
				} else if (args[k].equals ("-aec")) {
					remoteAET =args[k+1];
					k += 2;
				} else if (args[k].equals("-pdu")) {
					StaticProperties.MAXIMUN_LENGTH = Integer.parseInt(args[k+1]);
					k += 2;
				}else if (args[k].equals("--version")) {					
					System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
					System.exit(0);	
				}else {
					exit = true;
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
			
			getSCU = new GetSCU();
			
    		Socket socket = new Socket(peer,port);
    		

    		String[] syntaxTransfer = new String[3];
    		syntaxTransfer[0] = StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT;
    		syntaxTransfer[1] = StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT;
    		syntaxTransfer[2] = StaticProperties.TS_BIG_ENDIAN_EXPLICIT;
    		
    		HashMap<String, String[]> vPresContext = new HashMap<String, String[]>();
    		vPresContext.put(informationModel,syntaxTransfer);
    		vPresContext.put(StaticProperties.SOPClass_MRImageStorage,syntaxTransfer);  //MRImageStorage
    		vPresContext.put(StaticProperties.SOPClass_UltrasoundMultiframeImageStorage,syntaxTransfer); //MRImageStorage
    		vPresContext.put(StaticProperties.SOPClass_CTImageStorage,syntaxTransfer);   //CTImageStorage
    		vPresContext.put(StaticProperties.SOPClass_EnhancedMRImageStorage,syntaxTransfer);   //EnhancedMRImageStorage
    		vPresContext.put(StaticProperties.SOPClass_MRSpectroscopyStorage,syntaxTransfer);   //MRSpectroscopyStorage
    		vPresContext.put(StaticProperties.SOPClass_UltrasoundImageStorage,syntaxTransfer);   //UltrasoundImageStorage
    		vPresContext.put(StaticProperties.SOPClass_SecondaryCaptureImageStorage,syntaxTransfer);   //SecondaryCaptureImageStorage
    		vPresContext.put(StaticProperties.SOPClass_RTImageStorage,syntaxTransfer);   //RTImageStorage
    		vPresContext.put(StaticProperties.SOPClass_PositronEmissionTomographyImageStorage,syntaxTransfer);   //PETImageStorage
    		vPresContext.put(StaticProperties.SOPClass_MammographyCADSR,syntaxTransfer);   //MammographyCADSR
    		vPresContext.put(StaticProperties.SOPClass_NuclearMedicineImageStorage,syntaxTransfer);   //MammographyCADSR

    		vPresContext.put(StaticProperties.SOPClass_GrayscaleSoftcopyPresentationStateStorage,syntaxTransfer);
    		
    		
    		HashMap<String, String> role = new HashMap<String, String>();
    		role.put(StaticProperties.SOPClass_MRImageStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_UltrasoundMultiframeImageStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_CTImageStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_EnhancedMRImageStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_MRSpectroscopyStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_MRSpectroscopyStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_UltrasoundImageStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_SecondaryCaptureImageStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_RTImageStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_PositronEmissionTomographyImageStorage,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_MammographyCADSR,A_Associate.ROLE_SCP);
    		role.put(StaticProperties.SOPClass_NuclearMedicineImageStorage,A_Associate.ROLE_SCP);
    		
    		
			A_Associate associate = new A_Associate(socket,StaticProperties.AET,remoteAET,vPresContext,role);
			
			associate.writeRQ();
			if (StaticProperties.VERBOSE)	System.out.println(associate);	
			
			if (associate.readRPS() == A_Associate.ASSOCIATION_REJECTED)			
				return;
			
			if (StaticProperties.VERBOSE)	System.out.println(associate);	
			
			C_Get get = new C_Get(associate);
			DicomSet dicomSetQuery = getSCU.getDataSetQuery();
			get.setAffectedSOPClassUID(informationModel);
			get.writeRQ(dicomSetQuery);
			C_Store store;
			int commandField;
			do {
				store = new C_Store(associate);
				commandField = store.getCommandField();
				if (commandField == 1){
					store.writeFile(store.getAffectedSOPInstanceUID()+".dcm");					
					store.writeRPS(null);
					get.readRPS ();
					if (StaticProperties.VERBOSE){
						System.out.println();
						System.out.println(get.getCommandRPS());					
					}
				}
			} while(commandField == 1);
			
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