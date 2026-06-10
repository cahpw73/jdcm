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


import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;

import jdcm.A_Associate;
import jdcm.A_Release;
import jdcm.C_Store;
import jdcm.DicomFile;
import jdcm.StaticProperties;

public class StoreSCU {

	public StoreSCU() {
	}

	public static void helpMessage() {
		System.out.println("jdcm: storescu "+StaticProperties.IMPLEMENTATION_VERSION);
		System.out.println();
		System.out.println("usage: storescu [options] peer port dcmfile_in");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    peer                    hostname of DICOM peer");
		System.out.println("    port                    tcp/ip port number of peer");
		System.out.println("    dcmfile_in              DICOM file(s) to be transmitted");
		System.out.println();
		System.out.println("general options:");
		System.out.println("    --version               print version information and exit");
		System.out.println("    -v                      verbose mode, print processing details");
		System.out.println("network options:");
		System.out.println("    -aet                    aetitle: string");
		System.out.println("                            set my calling AE title (default: JDCM)");
		System.out.println("    -aec                    aetitle: string");
		System.out.println("                            set called AE title of peer (default: ANY-SCP)");
		System.out.println("                            other network options:");
		System.out.println("    -pdu                    number of bytes: integer [4096..131072]");
		System.out.println("                            set max receive pdu to n bytes (default: 16384)");
	}
	
	public ArrayList<File> getFiles(File file) {
		ArrayList<File> aList = new ArrayList<File>();
		if (file.isDirectory()) {
			File[] files = file.listFiles ();
			for (int k = 0; k < files.length;k++) {
				aList.addAll(getFiles(files[k]));
			}
		} else {
			try{
				System.out.println(file);
				DicomFile dicomFile = new DicomFile(file);
				if ((dicomFile.getTransferSyntaxUID() != null) &&(dicomFile.getAffectedSOPClassUID() != null)){
					aList.add (file);
				}
			} catch(IOException e){
				System.out.println(file.getAbsolutePath()+" [Is not a valid Dicom File]");
			} catch(OutOfMemoryError ex){
				System.out.println(file.getAbsolutePath()+" [Is not a valid Dicom File] 2");
			}
		}		
		return aList;
	}
	
	public HashMap<String,String[]> getPresContext(ArrayList<File> aList) {
		HashMap<String,Set<String>> hashMap = new HashMap<String,Set<String>>();
		Set<String> set;
		for (Iterator<File> i = aList.iterator(); i.hasNext();) {
			try {
				DicomFile dicomFile = new DicomFile(i.next());
				String sopClass = dicomFile.getAffectedSOPClassUID ();				
				set = hashMap.get (sopClass);	
				if (set != null) {
					set.add (dicomFile.getTransferSyntaxUID());					
				} else {					
						set = new HashSet<String>();
						set.add (dicomFile.getTransferSyntaxUID());					
						hashMap.put(dicomFile.getAffectedSOPClassUID (),set);					
				}
			}catch(Exception e) {}	
		}
		
		String SOPClassUID;
		HashMap<String,String[]> hashMapResult = new HashMap<String,String[]>();
		for (Iterator<String> i = hashMap.keySet().iterator();i.hasNext();) {
			SOPClassUID = i.next();
			set =  hashMap.get(SOPClassUID);
			
			int k = 0;
			String[] str = new String[set.size()];
			for (Iterator<String> j = set.iterator();j.hasNext();){
				str[k] = j.next();
				k++;
			}
			hashMapResult.put(SOPClassUID,str);
		}
		return hashMapResult;
	}
	
	public static void main(String args[]) {
		
		int port				= 5555;
		String remoteAET		= "ANY-SCP";
		String fileSystem		= null;
		String peer 			= null;
		StaticProperties.VERBOSE	= false;
		StoreSCU storeSCU	= new StoreSCU();

		try {
			int k = 0;
			boolean sortir = false;
			
			while(!sortir && k < args.length){
				if (args[k].equals("--version")) {
					System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
					System.exit(0);
				}else if (args[k].equals("-v")){					
					StaticProperties.VERBOSE = true;
					k++;
				} else if (args[k].equals("-aet")){
					StaticProperties.AET = args[k+1];
					k += 2;
				} else if (args[k].equals ("-aec")) {
					remoteAET =args[k+1];
					k += 2;
				} else if (args[k].equals("-pdu")) {
					StaticProperties.MAXIMUN_LENGTH = Integer.parseInt(args[k+1]);
					k += 2;
				}else{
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

			if (k < args.length) {
				fileSystem = args[k];
			} else {
				helpMessage();
				System.exit(0);				
			}

			ArrayList<File> list = storeSCU.getFiles(new File(fileSystem));			
			HashMap<String, String[]> hashMap = storeSCU.getPresContext(list);
			if (hashMap.isEmpty()){
				System.out.println("Empty presentation context: no valid files");
				System.exit(0);
			}

			
    		Socket socket = new Socket(peer,port);
			A_Associate associate = new A_Associate(socket,StaticProperties.AET,remoteAET,hashMap,null);
			

			associate.writeRQ();
			if (StaticProperties.VERBOSE)	System.out.println(associate);			
			
			associate.readRPS();
			if (StaticProperties.VERBOSE)	System.out.println(associate);
			
			File file;
			C_Store store;
			for (Iterator<File> i = list.iterator() ; i.hasNext() ;) {
				try {
					store = new C_Store(associate);
					file = i.next();
							
					DicomFile dicomFile = new DicomFile(file);
					HashMap<String,String> acceptedPresContext = associate.getAcceptedPresContext();
					// if accepted abstract syntax					
					if (acceptedPresContext.containsKey(dicomFile.getAffectedSOPClassUID())){
						System.out.println("Send file: "+file);	
						store.setAffectedSOPClassUID(dicomFile.getAffectedSOPClassUID());					
						store.setAffectedSOPInstanceUID(dicomFile.getAffectedSOPInstanceUID());
						store.writeRQ(dicomFile.getDicomSet());
						store.readRPS();
						if (StaticProperties.VERBOSE)	System.out.println(store.getCommandRPS());						
					}					
				} catch(Exception ex) {
					ex.printStackTrace ();
				}
			}
			
			A_Release release = new A_Release(associate);
			release.writeRQ();
			release.readRPS();
			
			associate.close();
			socket.close();
    	} catch(Exception e) {
			e.printStackTrace();
			
    	}			
    	return;
	}
}