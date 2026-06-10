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
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSet;
import jdcm.StaticProperties;


public class Dcmgpdir {
	
	public Dcmgpdir() {
	}
	
	private static void helpMessage(){
		System.out.println("jdcm: dcmgpdir "+StaticProperties.IMPLEMENTATION_VERSION);		
		System.out.println();
		System.out.println("usage: dcmgpdir [options] dcmfile-in");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    dcmfile-in          referenced DICOM file or directory");
		System.out.println();
		System.out.println("general options:");			
		System.out.println("	-h                  print this help text and exit");
		System.out.println("    --version           print version information and exit");
		System.out.println();
		System.out.println("options:");
		System.out.println("    +D                  filename: string");
		System.out.println("                        generate specific DICOMDIR file");
		System.out.println("                        (default: DICOMDIR in current directory");
	}

	public void addFile(DicomRecord root,File file) throws IOException {
		String path = file.getName();
		DicomFile dicomFile = new DicomFile(file);
		DicomSet dicomSet = dicomFile.getDicomSet();
		
		DicomRecord elementPatient 		= GetElementPatient(root,dicomSet);
		DicomRecord elementStudy		= GetElementStudy(elementPatient,dicomSet);
		DicomRecord elementSerie		= GetElementSerie(elementStudy,dicomSet);
		GetElementImage(elementSerie,dicomSet,dicomFile.getTransferSyntaxUID(),path);	
	}

	private ArrayList<File> getFiles(File file) throws FileNotFoundException {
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
			try{
				@SuppressWarnings("unused")
				DicomFile dicomFile = new DicomFile(file);
				aList.add (file);				
			} catch(IOException e){
				System.out.println(file.getAbsolutePath()+" [Is not a valid Dicom File]");
			}
		}		
		return aList;		
	}

	public void buildDicomDir(DicomRecord root,File directory) throws FileNotFoundException {		
		ArrayList<File> aList = getFiles(directory);
		File file;
		for (Iterator<File> i = aList.iterator() ; i.hasNext() ;) {
			try{
				file = i.next();
				addFile(root,file);
			} catch(IOException e){	}
		}
	}

	public DicomRecord GetElementPatient(DicomRecord root, DicomSet dicomSet) {		
		String key;
		DicomElement de = dicomSet.getElement(0x0010,0x0020);
		if (de != null) {
			if (!de.getValueAsString().equals("")) {
				key = de.getValueAsString();
			} else {
				key = "UnknownPatient";
			}
		} else {
			key = "UnknownPatient";
		}				
		DicomRecord dicomRecord = root.get(key);
		
		if (dicomRecord == null) {
			DicomSet ds = new DicomSet(); 

			// Record in use flag
			ds.setElement(new DicomElement(0x0004,0x1410,"US",0xFFFF));

			// Specific character set
			ds.setElement(dicomSet.getElement(0x0008,0x0005));
			
			// Directory record type
			ds.setElement(new DicomElement(0x0004,0x1430,"CS","PATIENT"));
			
			// Patient name
			ds.setElement(dicomSet.getElement(0x0010,0x0010));
			
			// Patient ID	
			ds.setElement(dicomSet.getElement(0x0010,0x0020));
			
			dicomRecord = new DicomRecord(ds);
			root.put(key,dicomRecord);					
		}
		return dicomRecord;
	}

	private DicomRecord GetElementStudy(DicomRecord patientElement,DicomSet dicomSet) {
		String key;
		DicomElement de = dicomSet.getElement(0x0020,0x000D);
		if (de != null) {
			if (!de.getValueAsString().equals("")) {
				key = de.getValueAsString();
			} else {
				key = "UnknownStudy";
			}			
		} else {
			key = "UnknownStudy";
		}
		DicomRecord dicomRecord = patientElement.get(key);
		if (dicomRecord == null) {			
			DicomSet ds = new DicomSet();			
									
			// Record in use flag
			ds.setElement(new DicomElement(0x0004,0x1410,"US",0xFFFF));
			ds.setElement(new DicomElement(0x0004,0x1430,"CS","STUDY"));
			ds.setElement(dicomSet.getElement(0x0008,0x0005));			
			ds.setElement(dicomSet.getElement(0x0008,0x0020));
			ds.setElement(dicomSet.getElement(0x0008,0x0030));
			ds.setElement(dicomSet.getElement(0x0008,0x0050));
			ds.setElement(dicomSet.getElement(0x0008,0x1030));
			
			// Study Instance UID
			ds.setElement(dicomSet.getElement(0x0020,0x000D));			
			
			// Study ID
			ds.setElement(dicomSet.getElement(0x0020,0x0010));									

			dicomRecord = new DicomRecord(ds);			
			patientElement.put(key,dicomRecord);
		}
		return dicomRecord;		
	}

	private DicomRecord GetElementSerie(DicomRecord studyElement,DicomSet dicomSet) {
		String key;
		DicomElement de = dicomSet.getElement(0x0020,0x000E);		
		if (de != null) {
			if (!de.getValueAsString().equals("")) {
				key = de.getValueAsString();
			} else {
				key = "UnknownSerie";
			}			
		} else {
			key = "UnknownSerie";			
		}
		
		DicomRecord dicomRecord = studyElement.get(key);		
		if (dicomRecord == null) {

			DicomSet ds = new DicomSet();
			
			// Record in use flag
			ds.setElement(new DicomElement(0x0004,0x1410,"US",0xFFFF));			 
			ds.setElement(new DicomElement(0x0004,0x1430,"CS","SERIES"));			
			ds.setElement(dicomSet.getElement(0x0008,0x0005));
			ds.setElement(dicomSet.getElement(0x0008,0x0060));
			
			// Series Instance UID
			ds.setElement(dicomSet.getElement(0x0020,0x000E));
			
			// Series number
			ds.setElement(dicomSet.getElement(0x0020,0x0011));									

			dicomRecord = new DicomRecord(ds);			
			studyElement.put(key,dicomRecord);			
		} 
		return dicomRecord;		
	}


	private DicomRecord GetElementImage(DicomRecord serieElement,DicomSet dicomSet,String syntaxTransfer,String path) {
		DicomElement de = dicomSet.getElement(0x0008,0x0018);
		String key;
		if (de != null) {
			if (!de.getValueAsString().trim().equals("")) {
				key = de.getValueAsString();
			} else {
				key = "UnknownImage";
			}			
		} else {
			key = "UnknownImage";						
		}

		DicomRecord dicomRecord = serieElement.get(key);
		if (dicomRecord == null) {
			DicomSet ds = new DicomSet();
			
			// Record in use flag
			ds.setElement(new DicomElement(0x0004,0x1410,"US",0xFFFF));
			ds.setElement(new DicomElement(0x0004,0x1430,"CS","IMAGE"));
			ds.setElement(new DicomElement(0x0004,0x1500,"CS",path));
			
			de = dicomSet.getElement(0x0008,0x0016);
			if (de != null)
				ds.setElement(new DicomElement(0x0004,0x1510,"UI",de.getValueAsString()));
			
			de = dicomSet.getElement(0x0008,0x0018);
			if (de != null)
				ds.setElement(new DicomElement(0x0004,0x1511,"UI",de.getValueAsString()));

			ds.setElement(new DicomElement(0x0004,0x1512,"UI",syntaxTransfer));			
			ds.setElement(dicomSet.getElement(0x0008,0x0005));
			ds.setElement(dicomSet.getElement(0x0008,0x0008));
			ds.setElement(dicomSet.getElement(0x0020,0x0013));
			
			dicomRecord = new DicomRecord(ds);			
			serieElement.put(key,dicomRecord);
		}	
		return dicomRecord;
	}
	
	public static void main(String args[]) {
		String inputFilename = null;
		String outputFilename = "DICOMDIR";
		boolean sortir = false;
		int k = 0;

		try {
			while(!sortir && k < args.length){
				if (args[k].equals("-h")){
					StaticProperties.VERBOSE = true;
					k++;
				} else if (args[k].equals("--version")) {
					System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
					System.exit(0);
				} else if (args[k].equals("+D")) {
					outputFilename = args[k+1];
					k += 2;
				} else {
					sortir = true;
				}
			}
				
			if (k < args.length) {
				inputFilename = args[k];
				k++;
			} else {
				helpMessage();
				System.exit(0);			
			}
			
			DicomDir dicomDir = new DicomDir(new DicomSet());
			DicomRecord root = dicomDir.getRoot();
			File directory = new File(inputFilename);
			
			Dcmgpdir dcmgpdir = new Dcmgpdir();	
			ArrayList<File> aList = dcmgpdir.getFiles(directory);
			File file;
			for (Iterator<File> i = aList.iterator() ; i.hasNext() ;) {
				try{
					file = i.next();
					dcmgpdir.addFile(root,file);
				} catch(IOException e){}
			}			
			dicomDir.write(outputFilename);					
		} catch(Exception e){
			e.printStackTrace();
		}
	}
}