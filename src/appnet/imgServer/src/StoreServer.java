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
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.Locale;
import java.util.Properties;

import jdcm.A_Abort;
import jdcm.A_Release;
import jdcm.C_Echo;
import jdcm.C_Store;
import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSet;
import jdcm.StaticProperties;

class DcmDir {

	private SimpleDateFormat dateFormatter,timeFormatter;
	private Calendar calendar;	
	private int countDiff;

	DcmDir() {
		dateFormatter = new SimpleDateFormat ("ddMMMMMyyyy",Locale.US);
		timeFormatter = new SimpleDateFormat ("HH'h'mm'm'ss's'",Locale.US);
		calendar = Calendar.getInstance();		
		countDiff = 1;				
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
				str = "???";
				return str;
			}
		
			int length = str.length();		
			if (length < 8)	{
				return str;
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
	
	public DicomRecord GetElementPatient(DicomRecord root, DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement de = dicomSet.getElement(0x0010,0x0020);
		String key;
		if (de != null) {
			if (!de.getValueAsString().trim().equals("")) {
				key = de.getValueAsString();
			} else {
				key = "UnknownPatient";
			}
		} else {
			key = "UnknownPatient";
		}
		
		dicomRecord = root.getChild(key);
		
		if (dicomRecord == null) {
			DicomSet ds = new DicomSet();
			ds.setElement(de);

			de = new DicomElement(0x0004,0x1430,"CS","PATIENT");
			ds.setElement(de);
			
			de = dicomSet.getElement(0x0010,0x0010);
			ds.setElement(de);
			
			String referencedFileID;
			if (de != null) {
				referencedFileID = filtre(de.getValueAsString());
				if ((referencedFileID == null) || (referencedFileID.trim().equals("")))
				referencedFileID = "Anonymous";
			} else {
				referencedFileID = "Anonymous";
			}
			
			ds.setElement(new DicomElement(0x0004,0x1500,"CS",referencedFileID));
			dicomRecord = new DicomRecord(key,ds,DicomRecord.LEVEL_PATIENT);
			root.put(key,dicomRecord);
		}
		return dicomRecord;
	}

	public DicomRecord GetElementStudy(DicomRecord patientElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement de = dicomSet.getElement(0x0020,0x000D);

		String key;
		if (de != null) {
			if (!de.getValueAsString().trim().equals("")) {
				key = de.getValueAsString();
			} else {
				key = StaticProperties.IMPLEMENTATION_CLASS;
			}			
		} else {
			key = StaticProperties.IMPLEMENTATION_CLASS;			
		}

		dicomRecord = patientElement.getChild(key);
		if (dicomRecord == null) {
			DicomSet ds = new DicomSet();

			// Study UID
			ds.setElement(de);

			de = new DicomElement(0x0004,0x1430,"CS","STUDY");
			ds.setElement(de);
						
			//Study description
			String studyDescription;
			de = dicomSet.getElement(0x0008,0x1030);
			if (de != null){
				studyDescription = filtre(de.getValueAsString());
			} else
				studyDescription = "study";
			
			//Study date
			String studyDate;
			
			de = dicomSet.getElement(0x0008,0x0020);
			if (de != null)
				studyDate = formatDate(de.getValueAsString());
			else 
				studyDate = "noDate";
			
			ds.setElement(de);
					
			//Study time
			String studyTime;
			de = dicomSet.getElement(0x0008,0x0030);
			if (de != null)
				studyTime = formatTime(de.getValueAsString());
			else
				studyTime = "noTime";
				
			ds.setElement(de);
						
			String referencedFileID = patientElement.getReferencedFileID()+File.separatorChar+studyDescription+"-"+studyDate+"-"+studyTime;						
			if (patientElement.containsValue(referencedFileID)) {
				referencedFileID += "-"+countDiff;
				countDiff++;
			}			
			ds.setElement(new DicomElement(0x0004,0x1500,"CS",referencedFileID));
			
			de = dicomSet.getElement(0x0008,0x0050);
			ds.setElement(de);
			
			de = dicomSet.getElement(0x0020,0x0010);
			ds.setElement(de);
			
			dicomRecord = new DicomRecord(key,ds,DicomRecord.LEVEL_STUDY);
			patientElement.put(key,dicomRecord);
		}
		return dicomRecord;
	}

	public DicomRecord GetElementSerie(DicomRecord studyElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement de = dicomSet.getElement(0x0020,0x000E);
		
		String key;		
		if (de != null) {
			if (!de.getValueAsString().trim().equals("")) {
				key = de.getValueAsString();
			} else {
				key = StaticProperties.IMPLEMENTATION_CLASS+".1";;
			}			
		} else {
			key = StaticProperties.IMPLEMENTATION_CLASS+".1";;			
		}						

		dicomRecord = studyElement.getChild(key);
		
		if (dicomRecord == null) {
			
			//key 
			DicomSet ds = new DicomSet();			
			ds.setElement(de);
			
			de = new DicomElement(0x0004,0x1430,"CS","SERIES");
			ds.setElement(de);
			
			//Modality
			de = dicomSet.getElement(0x0008,0x0060);			
			String modality = de.getValueAsString();
			ds.setElement(de);
			
			
			//Serie number
			String serieNumber;
			de = dicomSet.getElement(0x0020,0x0011);
			if (de != null)
				serieNumber = format(de.getValueAsString());
			else
				serieNumber = "0000";
			ds.setElement(de);
			
			
			//Serie description
			String serieDescription;			
			de = dicomSet.getElement(0x0008,0x103E);
			if (de != null)
				serieDescription = filtre(de.getValueAsString());
			else
				serieDescription = "series";

			
			//referencedFileID
			String referencedFileID = studyElement.getReferencedFileID()+File.separatorChar+modality+"-"+serieDescription+"-"+serieNumber;					
			if (studyElement.containsValue(referencedFileID)) {
				referencedFileID += "-"+countDiff;
				countDiff++;
			}
			ds.setElement(new DicomElement(0x0004,0x1500,"CS",referencedFileID));
			dicomRecord = new DicomRecord(key,ds,DicomRecord.LEVEL_SERIES);			
			studyElement.put(key,dicomRecord);
		} 
		return dicomRecord;
	}	

	public DicomRecord GetElementImage(DicomRecord serieElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement de = dicomSet.getElement(0x0008,0x0018);
		
		String key;
		if (de != null) {
			if (!de.getValueAsString().trim().equals("")) {
				key = de.getValueAsString();
			} else {
				key = StaticProperties.IMPLEMENTATION_CLASS+".1.1";
			}			
		} else {
			key = StaticProperties.IMPLEMENTATION_CLASS+".1.1";						
		}
		
		DicomSet ds = new DicomSet();
		//key		
		ds.setElement(new DicomElement(0x0004,0x1511,"UI",de.getValueAsString()));
		de = new DicomElement(0x0004,0x1430,"CS","IMAGE");
		ds.setElement(de);
		
		//modality
		String modality = dicomSet.getElement(0x0008,0x0060).getValueAsString();
				
		//image number		
		String imageNumber;		
		de = dicomSet.getElement(0x0020,0x0013);
		if (de != null)
			imageNumber = format(de.getValueAsString());
		else
			imageNumber = "0000";
		ds.setElement(de);
		
		//Serie number
		String serieNumber;		
		de = dicomSet.getElement(0x0020,0x0011);
		if (de != null)
			serieNumber = format(de.getValueAsString());
		else 
			serieNumber = "0000";
			
		//fileName
		String referencedFileID = serieElement.getReferencedFileID()+File.separatorChar+modality+"-"+serieNumber+"-"+imageNumber+".dcm";		
		if (serieElement.containsValue(referencedFileID)) {
			referencedFileID = modality+"-"+serieNumber+"-"+imageNumber+"-"+countDiff+".dcm";
			countDiff++;
		}
		ds.setElement(new DicomElement(0x0004,0x1500,"CS",referencedFileID));

		dicomRecord = new DicomRecord(key,ds,DicomRecord.LEVEL_IMAGE);
		serieElement.put(key,dicomRecord);
		return dicomRecord;
	}

	public void addFile(DicomRecord root,File file) throws IOException {
		DicomFile dicomFile = new DicomFile(file);
		DicomSet dicomSet = dicomFile.getDicomSet();

		DicomRecord elementPatient 		= GetElementPatient(root,dicomSet);
		DicomRecord elementStudy		= GetElementStudy(elementPatient,dicomSet);
		DicomRecord elementSerie		= GetElementSerie(elementStudy,dicomSet);
										GetElementImage(elementSerie,dicomSet);
	}

	private ArrayList<File> getFiles(File file) throws IOException {
		if (!file.exists()){
			throw new FileNotFoundException(file.getAbsolutePath()+" [Directory not found]");
		}
		ArrayList<File> aList = new ArrayList<File>();
		if (file.isDirectory()) {
			File[] files = file.listFiles ();
			for (int k = 0; k < files.length;k++) {
				aList.addAll(getFiles(files[k]));
			}
		} else {
			try {
				@SuppressWarnings("unused")
				DicomFile dicomFile = new DicomFile(file);			
				aList.add (file);				
			} catch(IOException e){
				System.out.println(file.getAbsolutePath()+" [Is not a valid Dicom File]");
			}
			
		}
		return aList;		
	}

	public static DicomDir createDicomDir(File directory) throws IOException{
		DicomDir dicomDir = new DicomDir(new DicomSet());
		DicomRecord root = dicomDir.getRoot();
		DcmDir dcmDir = new DcmDir();	
		ArrayList<File> aList = dcmDir.getFiles(directory);
		File file;
		for (Iterator<File> i = aList.iterator() ; i.hasNext() ;) {
			try {
				file = i.next();
				dcmDir.addFile(root,file);
			} catch(IOException e) {}
		}
		return dicomDir;
	}
}

public class StoreServer extends QRServer {

	//private A_Associate associate;
	static String indexFile = "index.dcm";
 
	private static int port;
	private static String fileProperties;
	private DcmDir dcmDir;

	
	public StoreServer(Socket socket,DicomDir dicomDir) throws IOException {
		super(socket,dicomDir);
		dcmDir = new DcmDir();
	}
	
	
	public static void init() throws Exception {
		properties = new Properties();
		FileInputStream input = new FileInputStream(fileProperties);
		properties.load(input);
		String str = properties.getProperty("PORT");
		if (str == null)
			port = 5555;
		else {
			port = Integer.parseInt(str); 
		}
		str = properties.getProperty("MaxPDUSize");
		if (str != null)
			StaticProperties.MAXIMUN_LENGTH = Integer.parseInt(str);

		repositoryDirectory = properties.getProperty("STORAGE_AREA");
		indexFile = "index.dcm"; 
	}
	
	public void A_Release(A_Release release) throws IOException {
		try {
			release.readRQ ();
			if (StaticProperties.VERBOSE) {
				System.out.println(release);
			}
			release.writeRPS ();
		} catch(Exception e){
			System.out.println("Release");
		}
		dicomDir.write(indexFile);		
	}

	public void A_Abort(A_Abort abort) throws IOException {
		try {
			abort.readRQ ();
			if (StaticProperties.VERBOSE) {
				System.out.println(abort);
			}						
		} catch(Exception e){
			System.out.println("Abort");
		}
		dicomDir.write(indexFile);		
	}
	
	public void C_Echo(C_Echo cecho) throws IOException {
		cecho.readRQ();
		cecho.setStatus(0x0000);
		cecho.writeRPS(null);
		if (StaticProperties.VERBOSE)
			System.out.println(cecho);		
	}
	
	public void C_Store(C_Store cstore) throws IOException {		
		DicomSet dicomSet = cstore.readRQ();
		
		DicomRecord elementPatient 	= dcmDir.GetElementPatient(root,dicomSet);
		DicomRecord elementStudy	= dcmDir.GetElementStudy(elementPatient,dicomSet);
		DicomRecord elementSerie	= dcmDir.GetElementSerie(elementStudy,dicomSet);
		DicomRecord elementImage	= dcmDir.GetElementImage(elementSerie,dicomSet);
		
		String serieName			= elementSerie.getReferencedFileID();
		String imageName			= elementImage.getReferencedFileID();
			
		new File(repositoryDirectory+File.separatorChar+serieName).mkdirs();			
		String dirpath = repositoryDirectory+File.separatorChar+imageName;
		
		try {			
			cstore.writeFile(dirpath); 
			cstore.setStatus(0x0000);
			System.out.println("** "+dirpath);
		} catch(IOException e) {
			e.printStackTrace();
			System.out.println("Failed received stream ");
			cstore.setStatus(0xA700);
		}
		cstore.writeRPS(null);
		
		if (StaticProperties.VERBOSE)
			System.out.println(cstore);
	}

	public static void main(String[] args) {
		port = 3333;
		try {			
			if (args.length >= 1){
				fileProperties = args[0];
			} else{
				fileProperties = "confServer.txt";
			}
 
			StoreServer.init();
			StaticProperties.VERBOSE = true;
			
			DicomDir dicomDir;
			if (new File(indexFile).exists()){
				dicomDir = new DicomDir(indexFile);
			} else {
				File directory = new File(repositoryDirectory);
				if (!directory.exists())
					directory.mkdirs();
				dicomDir = DcmDir.createDicomDir(directory);
			}
			
			StoreServer		imgServer;
			Socket			socket;
			ServerSocket	serverSocket=new ServerSocket(port);
			
			System.out.println("Listen connection on port: "+port);
			while(true) {
				socket		= serverSocket.accept();				
				imgServer	= new StoreServer(socket,dicomDir);
				imgServer.start();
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