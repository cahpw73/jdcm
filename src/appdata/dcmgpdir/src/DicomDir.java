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
import java.util.ArrayList;
import java.util.Iterator;

import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSequence;
import jdcm.DicomSet;
import jdcm.StaticProperties;



//This class is a specialized form of an DicomFile object.
//It encapsulates the special DICOMDIR file.
public class DicomDir extends DicomFile {

	private DicomRecord root;
	private int length = 0;
	//File Set ID default: <code>JDCM_MEDIA_DEMO</code>
	public static String FILE_SET_ID = "JDCM_MEDIA_DEMO";
	
	//Construct an DicomDir object
	public DicomDir(DicomSet dicomSet) throws IOException {
		super(dicomSet);
		setTransferSyntaxUID(StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);
		setAffectedSOPClassUID(StaticProperties.SOPClass_MediaStorageDirectoryStorage);
		setAffectedSOPInstanceUID("1.840.23856.36.45.3");
		
		root = new DicomRecord();		
		DicomSet rootds = new DicomSet();
		
		// File set ID
		DicomElement dicomElement = new DicomElement(0x0004,0x1130,"CS",FILE_SET_ID);
		rootds.setElement(dicomElement);

				
		// Offset of the first directory record
		dicomElement = new DicomElement(0x0004,0x1200,"UL",0);
		rootds.setElement(dicomElement);

		
		// Offset of the first directory record
		dicomElement = new DicomElement(0x0004,0x1202,"UL",0);
		rootds.setElement(dicomElement);
		
		// Offset of the first directory record
		dicomElement = new DicomElement(0x0004,0x1212,"US",0x0000);
		rootds.setElement(dicomElement);

		
		root.setDicomSet(rootds);
	}


	//Construct an DicomDir object for a specified DICOMDIR file
	// fileName A path that identifies the file that is to
	//contain this DICOMDIR.
	public DicomDir(String fileName) throws IOException{
		super(fileName);
		DicomElement dicomElement = dicomSet.getElement(0x0004,0x1220);
		DicomSequence dicomSequence = dicomElement.getSequence();
		DicomSet ds;
		root = new DicomRecord();
		readRoot(root);
		
		DicomRecord element;
		DicomRecord parent = root;
		int size = dicomSequence.size();	
		for (int k = 0; k < size; k++) {
			ds = dicomSequence.getDicomSet(k);
			element = new DicomRecord(ds);
			while(parent.getLevel() != (element.getLevel() -1)){
				parent = parent.getParent();
			}
			element.setParent(parent);
			parent.put(element.getKey(),element);
			parent = element;
		}
	}	


	private void readRoot(DicomRecord root){
		DicomElement de;
		DicomSet ds = new DicomSet();
		for (Iterator<DicomElement> i = dicomSet.getDicomElements() ; i.hasNext() ;) {
			de = i.next();
			if ((de.getGroup() != 0x0004) || (de.getElement() != 0x1220)) {
				ds.setElement(de);
			}			
		}
		root.setDicomSet(ds);
	}


	private void insertRoot(DicomRecord root) {
		Iterator<DicomRecord> i = root.values().iterator();
		if (!i.hasNext())
			return;

		DicomRecord dicomRecord = i.next();
		
		int offset = dicomRecord.getOffset();
		
		// Offset of the first directory record
		DicomElement dicomElement = new DicomElement(0x0004,0x1200,"UL",offset);
		dicomSet.setElement(dicomElement);
		
		while(i.hasNext()){
			dicomRecord = i.next();
		}
		offset = dicomRecord.getOffset();
		
		// Offset of the first directory record
		dicomElement = new DicomElement(0x0004,0x1202,"UL",offset);
		dicomSet.setElement(dicomElement);
	}

	
	private void insertOffset(DicomRecord DicomRecord){
		for (Iterator<DicomRecord> i = DicomRecord.values().iterator() ; i.hasNext() ;) {
			DicomRecord = i.next();
			DicomRecord.insertOffset();
			insertOffset(DicomRecord);
		}
	}
	
	private void recCalculateOffset(DicomRecord dicomRecord,String syntaxTransfert){
		DicomRecord lastRecord = null;
		for (Iterator<DicomRecord> i = dicomRecord.values().iterator() ; i.hasNext() ;) {
			dicomRecord = i.next();
			
			if (lastRecord != null){
				lastRecord.setNextRecord(dicomRecord);
			}
			lastRecord = dicomRecord;
			 
			dicomRecord.setOffset(length);
			length += 8; // ItemTag + ItemLength
			length += dicomRecord.getDicomSet().getLength(syntaxTransfert);
			recCalculateOffset(dicomRecord,syntaxTransfert);
		}
	}

	private void fillList(DicomRecord dr,ArrayList<DicomSet> list) {
		DicomRecord dr2;
		for (Iterator<DicomRecord> i = dr.values().iterator() ; i.hasNext() ;) {
			dr2 = i.next();
			list.add(dr2.getDicomSet());
			fillList(dr2,list);
		}		
	}



	//A reference to a root DICOMDIR record that is encapsulated
	// in an DicomRecord object.
	public DicomRecord getRoot(){
		return root;
	}

	//Write this DicomDir file object in file system.	
	public void write(String fileName)throws IOException{
		// Set root	
		if (root.getDicomSet() != null){	
			for (Iterator<DicomElement> i = root.getDicomSet().getDicomElements();i.hasNext();){
				dicomSet.setElement((DicomElement) i.next());
			}
		}
		//
		
		ArrayList<DicomSet> aList = new ArrayList<DicomSet>();
		fillList(root,aList);		
		DicomSequence ds = new DicomSequence(aList,false);
		
		DicomElement dicomElement = new DicomElement(0x0004,0x1220,"SQ",ds);
		dicomSet.setElement(dicomElement);

		//
		length = 132; // header
		length += metaFile.getLength(StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT); // metafile
		length += root.getDicomSet().getLength(StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT); // root
		length += 12; // SQ
		recCalculateOffset(root,StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);
		
		insertOffset(root);
		insertRoot(root);
		//		
		super.write(fileName);
	}
}