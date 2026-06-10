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
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import jdcm.A_Associate;
import jdcm.C_Echo;
import jdcm.C_Store;
import jdcm.DCMServer;
import jdcm.DicomElement;
import jdcm.DicomSet;
import jdcm.StaticProperties;



public class StoreSCP extends DCMServer {
	private static boolean anonyme = true;
	private SimpleDateFormat dateFormatter,timeFormatter;
	private Calendar calendar;
	private DicomRecord root; 
	private int countDiff;
	private static String repositoryDirectory = "";
	
	public StoreSCP(Socket socket) throws IOException {	
		super(socket);
		
		dateFormatter = new SimpleDateFormat ("ddMMMMMyyyy",Locale.US);
		timeFormatter = new SimpleDateFormat ("HH'h'mm'm'ss's'",Locale.US);
		calendar = Calendar.getInstance();

		countDiff = 1;		
	}


	public void A_Associate(A_Associate associate) throws IOException {
		associate.readRQ();
		if (StaticProperties.VERBOSE)	
			StaticProperties.out.println(associate);
		
		String callingEntity	= associate.getCallingEntity();
		String calledEntity	= associate.getCalledEntity();
		associate.writeRPS();

		root = new DicomRecord(callingEntity,calledEntity,DicomRecord.LEVEL_ROOT);		
		if (StaticProperties.VERBOSE)	
			StaticProperties.out.println(associate);
		
	}
	
	public void C_Echo(C_Echo cecho) throws IOException {
		cecho.readRQ();
		cecho.setStatus((short)0x0000);
		cecho.writeRPS(null);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cecho);		
	}

	private void anonymizing(DicomSet dicomSet) {		
		byte[] value;
		int length;

		if (dicomSet != null) {				
			DicomElement patientName = dicomSet.getElement(0x0010,0x0010);
			if (patientName != null) {
				value = patientName.getValue ();
				length = value.length;
				for (int k = 0;k<length;k++)
					value[k] = 32;				
			}
		}
	}
	
	public void C_Store(C_Store cstore) throws IOException {		
		DicomSet dicomSet = cstore.readRQ();
		
		DicomRecord elementPatient 	= GetElementPatient(root,dicomSet);
		DicomRecord elementStudy	= GetElementStudy(elementPatient,dicomSet);
		DicomRecord elementSerie	= GetElementSerie(elementStudy,dicomSet);
		DicomRecord elementImage	= GetElementImage(elementSerie,dicomSet);
		
		String callingEntity		= root.getReferencedFileID();
		String patientName			= elementPatient.getReferencedFileID();
		String studyName			= elementStudy.getReferencedFileID();
		String serieName			= elementSerie.getReferencedFileID();
		String imageName			= elementImage.getReferencedFileID();
			
		String dirpath = repositoryDirectory+callingEntity+File.separatorChar+patientName+File.separatorChar+studyName+File.separatorChar+serieName;
		new File(dirpath).mkdirs();
			
		dirpath += File.separatorChar+imageName;
		
		try {
			if (anonyme)
				anonymizing(dicomSet);
			
			cstore.writeFile(dirpath);
			cstore.setStatus(0x0000);
			System.out.println("** "+dirpath);			
		} catch(IOException e) {
			e.printStackTrace();
			System.out.println("Failed received stream ");
			cstore.setStatus(0xA700);
		}
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println(cstore);
		cstore.writeRPS(null);
	}
	
	private String format(String str){
		if (str == null) str = "";
		int length = str.length();
		if (length >= 4)
			return str;
		else {
			int size = 4-length;
			char[] zero = new char[size];
			for(int k = 0;k< size;k++){
				zero[k] = '0';
			}
			return (new String(zero)).concat(str);
		}
	}
	
	private String formatDate(String str){
		
		try {
			if (str == null){
				str = "noDate";
				return str;
			}
		
			int length = str.length();		
			if (length < 8)	{
				return "noDate";
			}
				
			int year 	= Integer.parseInt(str.substring(0,4));
			int month 	= Integer.parseInt(str.substring(4,6));
			int day		= Integer.parseInt(str.substring(6,8));			
		
			calendar.set(year,month,day);
		
			str = dateFormatter.format(calendar.getTime());
		} catch(Exception e) {
			str = "noDate";
		}
		return str;
	}
	
	private String formatTime(String str){
		try {
			int hours = 0,min = 0,sec = 0;
		
			if (str == null)
			{
				str = "???";
				return str;
			}
		
			int length = str.length();
			if (length >= 4)
			{
				hours = Integer.parseInt(str.substring(0,2));
				min = Integer.parseInt(str.substring(2,4));
				if (length >= 6)
					sec = Integer.parseInt(str.substring(4,6));
				else
					sec = 0;
			}
		
			calendar.set(2000,1,1,hours,min,sec);
			str = timeFormatter.format(calendar.getTime());
		} catch(Exception e) {
			str = "noDate";
		}
		return str;
	}

	private String filtre(String str) {
		str = str.replace('^',' ');
		str = str.replace('/',' ');
		str = str.replace('\\',' ');
		str = str.replace(':',' ');
		str = str.replace('*',' ');
		str = str.replace('?',' ');
		str = str.replace('"',' ');
		str = str.replace('<',' ');
		str = str.replace('>',' ');
		str = str.replace('|',' ');
		str = str.replace('.',' ');		
		str = str.trim();
		str = str.replace(' ','-');
		return str;
	}
	
	private DicomRecord GetElementPatient(DicomRecord root, DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement dicomElement = dicomSet.getElement(0x0010,0x0020);
		
		String key;
		if (dicomElement != null) {
			if (!dicomElement.getValueAsString().trim().equals("")) {
				key = dicomElement.getValueAsString();
			} else {
				key = "UnknownPatient";
			}
		} else {
			key = "UnknownPatient";
		}
		
		dicomRecord = (DicomRecord) root.get(key);
		
		if (dicomRecord == null) {
			String patientLabelName;
			dicomElement = dicomSet.getElement(0x0010,0x0010);
			if (dicomElement != null) {
				patientLabelName = filtre(dicomElement.getValueAsString());
				if ((patientLabelName == null) || (patientLabelName.trim().equals("")))
					patientLabelName = "Anonymous";
			} else {
				patientLabelName = "Anonymous";
			}
			
			dicomRecord = new DicomRecord(key,patientLabelName,DicomRecord.LEVEL_PATIENT);
			root.put(key,dicomRecord);			
		}
		return dicomRecord;
	}
	
	private DicomRecord GetElementStudy(DicomRecord patientElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement dicomElement = dicomSet.getElement(0x0020,0x000D);

		String key;
		if (dicomElement != null) {
			if (!dicomElement.getValueAsString().trim().equals("")) {
				key = dicomElement.getValueAsString();
			} else {
				key = "UnknownStudy";
			}			
		} else {
			key = "UnknownStudy";			
		}

		dicomRecord = (DicomRecord) patientElement.get(key);
		if (dicomRecord == null) {
			String studyLabelName;
			
			//Get study description
			String studyDescription;
			dicomElement = dicomSet.getElement(0x0008,0x1030);
			if (dicomElement != null){
				studyDescription = filtre(dicomElement.getValueAsString());
			} else
				studyDescription = "study";
				
			// Get Study date
			String studyDate;
			
			dicomElement = dicomSet.getElement(0x0008,0x0020);
			if (dicomElement != null)
				studyDate = formatDate(dicomElement.getValueAsString());
			else 
				studyDate = "noDate";
					
				// Get study time
			String studyTime;
			dicomElement = dicomSet.getElement(0x0008,0x0030);
			if (dicomElement != null)
				studyTime = formatTime(dicomElement.getValueAsString());
			else
				studyTime = "noTime";
			
			studyLabelName = studyDescription+"-"+studyDate+"-"+studyTime;			
						
			if (patientElement.containsValue(studyLabelName)) {
				studyLabelName += "-"+countDiff;
				countDiff++;
			}
			
			dicomRecord = new DicomRecord(key,studyLabelName,DicomRecord.LEVEL_STUDY);
			patientElement.put(key,dicomRecord);
		}
		return dicomRecord;		
				
	}
	
	private DicomRecord GetElementSerie(DicomRecord studyElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement dicomElement = dicomSet.getElement(0x0020,0x000E);
		
		String key;		
		if (dicomElement != null) {
			if (!dicomElement.getValueAsString().trim().equals("")) {
				key = dicomElement.getValueAsString();
			} else {
				key = "UnknownSerie";
			}			
		} else {
			key = "UnknownSerie";			
		}						

		dicomRecord = (DicomRecord) studyElement.get(key);
		
		if (dicomRecord == null) {
			String serieLabelName;
			
			// Get Modality
			String iType = dicomSet.getElement(0x0008,0x0060).getValueAsString();

			// Get serie number
			String serieNumber;
			dicomElement = dicomSet.getElement(0x0020,0x0011);
			if (dicomElement != null)
				serieNumber = format(dicomElement.getValueAsString());
			else
				serieNumber = "0000";
			
			// Get serie description
			String serieDescription;			
			dicomElement = dicomSet.getElement(0x0008,0x103E);
			if (dicomElement != null)
				serieDescription = filtre(dicomElement.getValueAsString());
			else
				serieDescription = "series";

			//Get serie fileName
			serieLabelName = iType+"-"+serieDescription+"-"+serieNumber;	
					
			if (studyElement.containsValue(serieLabelName)) {
				serieLabelName += "-"+countDiff;
				countDiff++;
			}
			
			dicomRecord = new DicomRecord(key,serieLabelName,DicomRecord.LEVEL_SERIES);			
			studyElement.put(key,dicomRecord);
		} 
		return dicomRecord;		
	}	

	private DicomRecord GetElementImage(DicomRecord serieElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement dicomElement = dicomSet.getElement(0x0008,0x0018);
		
		String key;
		if (dicomElement != null) {
			if (!dicomElement.getValueAsString().trim().equals("")) {
				key = dicomElement.getValueAsString();
			} else {
				key = "UnknownImage";
			}			
		} else {
			key = "UnknownImage";						
		}
		
		String imageLabelName;
		// Get modality
		String iType = dicomSet.getElement(0x0008,0x0060).getValueAsString();
				
		// Get image number		
		String imageNumber;		
		dicomElement = dicomSet.getElement(0x0020,0x0013);
		if (dicomElement != null)
			imageNumber = format(dicomElement.getValueAsString());
		else
			imageNumber = "0000";

		// Get serie number
		String serieNumber;		
		dicomElement = dicomSet.getElement(0x0020,0x0011);
		if (dicomElement != null)
			serieNumber = format(dicomElement.getValueAsString());
		else
			serieNumber = "0000";
			
		// image fileName
		imageLabelName = iType+"-"+serieNumber+"-"+imageNumber+".dcm";
		if (serieElement.containsValue(imageLabelName)) {
			imageLabelName = iType+"-"+serieNumber+"-"+imageNumber+"-"+countDiff+".dcm";
			countDiff++;
		}
			
		dicomRecord = new DicomRecord(key,imageLabelName,DicomRecord.LEVEL_IMAGE);
		
		serieElement.put(key,dicomRecord);
		return dicomRecord;
	}
	
	private static void helpMessage(){
		System.out.println("jdcm: storescp "+StaticProperties.IMPLEMENTATION_VERSION);		
		System.out.println();
		System.out.println("usage: storescp [options] [port] [directory]");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    port                tcp/ip port number to listen on (default: 5555)");
		System.out.println("    directory           repository directory (default: current directory)");
		System.out.println();
		System.out.println("general options:");			
		System.out.println("    -h                  print this help text and exit");
		System.out.println("    --version           print version information and exit");
		System.out.println("    -v                  debug mode, print debug information");
		System.out.println();
		System.out.println("anonymous:");
		System.out.println("    -i                  print info patient in files (default anonymous)");
		System.out.println();		
		System.out.println("network options:");
		System.out.println("    -xf                 filename: string");
		System.out.println("                        use presentation Context from config file ");
		System.out.println("    -pd                 filename: string");
		System.out.println("                        use private dictionary from file");
		System.out.println("    -out                filename: string");
		System.out.println("                        write vervose information to external file");
		System.out.println("    -aet                aetitle: string");
		System.out.println("                        set my AE title (default: JDCM)");
		System.out.println("    -pdu                number of bytes: integer [4096..131072]");
		System.out.println("                        set max receive pdu to n bytes (default: 16384)");
		System.out.println();
		System.out.println("SAMPLE:");
		System.out.println("java StoreSCP storescp.jar;jdcm.jar 4466 C:/");
		
	}
	
	
	
	public static void main(String[] args){
				
		boolean exit 	= false;
		int port = 5555;
		 
		String associateConf = null;
		String privateDictionary = null;
		try{ 
						
			int k = 0;
			if (args.length != 0) {
				while(!exit && k < args.length){
					if (args[k].equals("-h")){
						StoreSCP.helpMessage();
						System.exit(0);						
					} else if (args[k].equals("--version")) {
						System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
						System.exit(0);
					} else if (args[k].equals("-v")){
						StaticProperties.VERBOSE = true;
						k++;						
					} else if (args[k].equals("-i")){
						anonyme = false;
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
					} else if (args[k].equals("-pd"))
					{
						privateDictionary = args[k+1];
						k += 2;						
					} else if (args[k].equals("-out"))
					{
						k += 2;
					}
					else {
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
				
				if (k < args.length) {
					repositoryDirectory = args[k];
					if (!(repositoryDirectory.endsWith("/") || repositoryDirectory.endsWith("\\")))
						repositoryDirectory += "/";
					
					File directory = new File(repositoryDirectory);
					if(!directory.isDirectory()){
						System.out.println(repositoryDirectory+" Is not a directory!, use current directory");
						repositoryDirectory = "";
					} 
					k++;
				}
			}
			
			if (associateConf != null)
				StaticProperties.setAssociateConf(associateConf);
			
			if (privateDictionary != null)
				StaticProperties.setPrivateDictionary(privateDictionary);
			
			//if (outFile != null)
			//	StaticProperties.out = new PrintStream(outFile);
				
			
			StoreSCP		storeSCP;
			Socket			socket;
			ServerSocket	serverSocket=new ServerSocket(port);
			
			StaticProperties.out.println("Listen connection on port: "+port);
			while(true) {				
				socket		= serverSocket.accept();				
				storeSCP	= new StoreSCP(socket);
				storeSCP.start();				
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