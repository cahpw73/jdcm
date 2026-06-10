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

import java.util.HashMap;
import java.util.Iterator;

import jdcm.DicomElement;
import jdcm.DicomSet;

class DicomRecord extends HashMap<String,DicomRecord>{
	
	private static final long serialVersionUID = 1L;
	private DicomRecord nextRecord;
	private DicomSet dicomSet;
	private DicomRecord parent;
	private int level;
	private String key;
	private int offset;
		
	public final static int LEVEL_ROOT		= 0;
	public final static int LEVEL_PATIENT	= 1;
	public final static int LEVEL_STUDY		= 2;
	public final static int LEVEL_SERIES	= 3;
	public final static int LEVEL_IMAGE		= 4;
	private String referencedFileID;

	DicomRecord(){
		level = LEVEL_ROOT;
	}

	//Constructs an Directory Record with Key, Referenced File ID and Level.
	public DicomRecord(String key,String referencedFileID,int level){
		this.key = key;
		this.level = level;
		this.referencedFileID = referencedFileID;
		dicomSet = new DicomSet();
		dicomSet.setElement(new DicomElement(0x0004,0x1500,"CS",referencedFileID));

		switch(level){
			case LEVEL_PATIENT:
				dicomSet.setElement(new DicomElement(0x0004,0x1430,"CS","PATIENT"));
				dicomSet.setElement(new DicomElement(0x0010,0x0020,"CS",key));			
			break;
			case LEVEL_STUDY:
				dicomSet.setElement(new DicomElement(0x0004,0x1430,"CS","STUDY"));
				dicomSet.setElement(new DicomElement(0x0020,0x000D,"UI",key));			
			break;
			case LEVEL_SERIES:
				dicomSet.setElement(new DicomElement(0x0004,0x1430,"CS","SERIES"));
				dicomSet.setElement(new DicomElement(0x0020,0x000E,"UI",key));
			break;
			case LEVEL_IMAGE:
				dicomSet.setElement(new DicomElement(0x0004,0x1430,"CS","IMAGE"));
				dicomSet.setElement(new DicomElement(0x0004,0x1511,"UI",key));
			break;			
		}		
	}

	// Constructs an Directory Record with Key, Data Set and Level.
	public DicomRecord(String key,DicomSet ds,int level) {
		this.dicomSet = ds;
		this.key 	= key;
		this.level 	= level;
		
		DicomElement de = dicomSet.getElement(0x0004,0x1500);
		if (de != null)
			referencedFileID = de.getValueAsString();
		
		dicomSet.setElement(new DicomElement(0x0004,0x1500,"CS",referencedFileID));
		switch(level){
			case LEVEL_PATIENT:
				dicomSet.setElement(new DicomElement(0x0004,0x1430,"CS","PATIENT"));
				dicomSet.setElement(new DicomElement(0x0010,0x0020,"CS",key));			
			break;
			case LEVEL_STUDY:
				dicomSet.setElement(new DicomElement(0x0004,0x1430,"CS","STUDY"));
				dicomSet.setElement(new DicomElement(0x0020,0x000D,"UI",key));			
			break;
			case LEVEL_SERIES:
				dicomSet.setElement(new DicomElement(0x0004,0x1430,"CS","SERIES"));
				dicomSet.setElement(new DicomElement(0x0020,0x000E,"UI",key));
			break;
			case LEVEL_IMAGE:
				dicomSet.setElement(new DicomElement(0x0004,0x1430,"CS","IMAGE"));
				dicomSet.setElement(new DicomElement(0x0004,0x1511,"UI",key));
			break;
		}
	}

	// Constructs an Directory Record with Data Set
	public DicomRecord(DicomSet dicomSet) {
		this.dicomSet = dicomSet;

		// Offset of the first directory record
		dicomSet.setElement(new DicomElement(0x0004,0x1400,"UL",0));
		// Offset of the first directory record
		dicomSet.setElement(new DicomElement(0x0004,0x1420,"UL",0));

		DicomElement de = dicomSet.getElement(0x0004,0x1500);
		if (de != null)
			referencedFileID = de.getValueAsString();
		
		String value = dicomSet.getElement(0x0004,0x1430).getValueAsString();
		
		if ("PATIENT".equals(value)){
			de = dicomSet.getElement(0x0010,0x0020);
			if (de != null) {
				if (!de.getValueAsString().equals("")) {
					key = de.getValueAsString();
				} else {
					key = "UnknownPatient";
				}
			} else {
				key = "UnknownPatient";
			}			
			level = LEVEL_PATIENT;	
			
		} else if ("STUDY".equals(value)) {
			
			de = dicomSet.getElement(0x0020,0x000D);	
			if (de != null) {
				if (!de.getValueAsString().equals("")) {
					key = de.getValueAsString();
				} else {
					key = "UnknownStudy";
				}			
			} else {
				key = "UnknownStudy";
			}
			
			level = LEVEL_STUDY;
			
		}else if ("SERIES".equals(value)) {
			
			de = dicomSet.getElement(0x0020,0x000E);		
			if (de != null) {
				if (!de.getValueAsString().equals("")) {
					key = de.getValueAsString();
				} else {
					key = "UnknownSerie";
				}			
			} else {
				key = "UnknownSerie";			
			}
			level = LEVEL_SERIES;
			
		}else if ("IMAGE".equals(value)) {
			
			de = dicomSet.getElement(0x0004,0x1511);
			if (de != null) {
				if (!de.getValueAsString().trim().equals("")) {
					key = de.getValueAsString();
				} else {
					key = "UnknownImage";
				}			
			} else {
				key = "UnknownImage";						
			}			
			level = LEVEL_IMAGE;
		}		
	}

	void setLevel(int level){
		this.level = level;
	}
	
	int getLevel() {
		return level;
	}
	
	int getOffset() {
		return offset;	
	}
	
	void setOffset(int offset){
		this.offset = offset;
	}
	
	void insertOffset() {
		int offset;
		if (!values().isEmpty()){
			offset = values().iterator().next().getOffset();
			DicomElement de = new DicomElement(0x0004,0x1420,"UL",offset);
			dicomSet.setElement(de);
		}
		if (nextRecord != null){
			offset = nextRecord.getOffset();
			DicomElement de = new DicomElement(0x0004,0x1400,"UL",offset);
			dicomSet.setElement(de);			
		}		
	}

	String getKey() {
		return key;		
	}

	// Retrieve Referenced File ID.

	public String getReferencedFileID() {
		return referencedFileID;
	}

	void setNextRecord(DicomRecord nextRecord) {
		this.nextRecord = nextRecord;
	}
	
	//Retrieve Data Set in this record
	public DicomSet getDicomSet() {
		return dicomSet;
	}
	
	//Set a Data Set in this record.

	public void setDicomSet(DicomSet dicomSet) {
		this.dicomSet = dicomSet;
	}
	
	// Reference to lower level directory records.
	public Iterator<DicomRecord> getChilds(){
		return values().iterator();
	}

	// Reference to lower level directory record.
	public DicomRecord getChild(String key) {
		return get(key);
	}	
	
	void setParent(DicomRecord parent){
		this.parent = parent;
	}

	// Reference to parent directory record 	
	public DicomRecord getParent(){
		return parent;
	}
}