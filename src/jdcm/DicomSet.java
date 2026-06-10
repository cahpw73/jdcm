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

import java.io.EOFException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/**
 *	This class encapsulates a DICOM DIMSE Data Set.
 *	
 *	@see DicomElement
 *	@see DicomGroup
 */

final public class DicomSet {

	private ArrayList<DicomGroup> aList = new ArrayList<DicomGroup>(); 
	
	/**
	 *	Constructs an empty data set.
	 */
	public DicomSet() {
	}
	
	DicomSet(ReadBuffer input) throws IOException {
		try {
			if (input.getSyntaxTransfer().equals(StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT_DEFLATED)) {
				CompressDeflate cd = new CompressDeflate();
				InputBuffer inputBuffer = cd.inflate(this,input,true);
				input =  new ReadMediaLittleEndian(inputBuffer,StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);			
			}
			
			DicomElement dicomElement;			
			while(true) {
				dicomElement = new DicomElement(input);
				setElement(dicomElement);				
			}
		} catch(EOFException e) {
			//e.printStackTrace();
		}
	}

	DicomSet(ReadBuffer input,boolean pdv) throws IOException {
		if (input.getSyntaxTransfer().equals(StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT_DEFLATED)) {
			try {
				CompressDeflate cd = new CompressDeflate();
				InputBuffer inputBuffer = cd.inflate(this,input);
				ReadBuffer in =  new ReadMediaLittleEndian(inputBuffer,StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);
				while(true) {
					DicomElement dicomElement = new DicomElement(in);
					setElement(dicomElement);					
				}				
			}catch(EOFException e){				
				//e.printStackTrace();				
			}
		} else {		
			boolean isLastPDV 	= false;
			int		restePDV 	= 1;
			DicomElement dicomElement;

			while(!isLastPDV || (restePDV > 0)) {
				dicomElement = new DicomElement(input);
				setElement(dicomElement);
				isLastPDV	= input.isLastPDV();
				restePDV	= input.getRestePDV(); 
			}
		}
	}

	/*
	 * length
	 */
	DicomSet(ReadBuffer input,int length) throws IOException {
		int inLength = 0;
		DicomElement dicomElement;
		String syntaxTransfer = input.getSyntaxTransfer();
		while(inLength < length) {
			dicomElement = new DicomElement(input);	
			setElement(dicomElement);
			inLength += dicomElement.getLength(syntaxTransfer);
		}	
	}

	/*
	* encapsulated delimiteur Tag
	*/
	DicomSet(ReadBuffer input,Integer integer) throws IOException{
		DicomElement dicomElement; 
		do{
			dicomElement = new DicomElement(input);
			setElement(dicomElement);		
		} while(!dicomElement.isItemDelimitation());
	}

	/**
	 * Adds an group to this data set.
	 * @param dicomGroup
	 */
	public void setGroup(DicomGroup dicomGroup) {
		if (dicomGroup == null)
			return;
		int index = aList.indexOf(getGroup(dicomGroup.getGroup()));
		if (index != -1){
			aList.set(index,dicomGroup);			
		} else{			
			int size = aList.size();
			for (int k = 0; k < size;k++){
				if (aList.get(k).getGroup() > dicomGroup.getGroup()){
					aList.add(k,dicomGroup);
					return;
				}
			}
			aList.add(dicomGroup);			
		}
	}

	void removeGroup(int group){
		DicomGroup dicomGroup;
		if ((dicomGroup = getGroup(group)) != null){
			aList.remove(dicomGroup);
		}
	}
	
	/**
	 * Removes the Data Element specified by his group and element
	 * @param group
	 * @param element
	 * @return the Data Element that was removed from the Data Set
	 */
	public DicomElement removeElement(int group,int element){
		DicomGroup dicomGroup = getGroup(group);
		if (dicomGroup == null)
			return null;
		
		DicomElement de = dicomGroup.removeElement(element);
		
		if (dicomGroup.getListGroups().isEmpty()){
			removeGroup(group);
		}
		return de;
	}

	/**
	 * Retrieve an group in this data set.
	 * @param group
	 */
	public DicomGroup getGroup(int group) {
		DicomGroup dicomGroup;		
		for (Iterator<DicomGroup> i = aList.iterator(); i.hasNext();) {
			dicomGroup = i.next();
			if (dicomGroup.getGroup() == group){
				return dicomGroup;
			}
		}
		return null;
	}
	
	/**
	 * Set an data element in this data set.
	 *	@param dicomElement
	 */

	public void setElement(DicomElement dicomElement) {

		if (dicomElement == null)
			return;

		int group = dicomElement.getGroup ();

		DicomGroup dicomGroup = getGroup(group);

		if (dicomGroup == null) {
			dicomGroup = new DicomGroup(group);
			dicomGroup.setElement (dicomElement);
			setGroup(dicomGroup);	
		} else {
			dicomGroup.setElement (dicomElement);
		}
	}
	
	
	/**
	 *  Retrieve an data element in this data set.
	 *  @param group
	 *  @param element
	 */
	public DicomElement getElement(int group,int element){
		DicomGroup dicomGroup;
		for (Iterator<DicomGroup> i = aList.iterator() ; i.hasNext() ;) {
			dicomGroup = i.next();
			if (dicomGroup.getGroup () == group) {
				return dicomGroup.getElement (element); 
			}
		}
		return null;		
	}

	/**
	 * Retrieve the length (size) of this data set
	 * @param syntaxTransfer
	 */
	public int getLength(String syntaxTransfer) {
		int length = 0;
		DicomGroup dicomGroup;
		for (Iterator<DicomGroup> i = aList.iterator() ; i.hasNext() ;) {
			dicomGroup = i.next();
			length += dicomGroup.getLength(syntaxTransfer);
		}
		return length;
	}

	/**
	 * Retrieve an iterator of data elements (DicomElement) in this data set. 
	 */
	public Iterator<DicomElement> getDicomElements() {
		ArrayList<DicomElement> aList = new ArrayList<DicomElement>();
		DicomGroup dicomGroup;
		
		for (Iterator<DicomGroup> i = this.aList.iterator() ; i.hasNext() ;) {
			dicomGroup = i.next();
			aList.addAll(dicomGroup.getListGroups());		
		}
		return aList.iterator();
	}
	
	/**
	 * Retrieve an iterator of data elements (DicomGroup) in this data set.
	 */
	public Iterator<DicomGroup> getDicomGroups(){
		return aList.iterator();
	}
	
	void write(WriteBuffer output) throws IOException{
		if (StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT_DEFLATED.equals(output.getSyntaxTransfer() )){
			CompressDeflate cd = new CompressDeflate();
			byte[] raw = cd.deflate(this);
			int delta; 
			if ((raw.length % 2) == 0)
				delta = 6;
			else 
				delta = 5;  
			output.setDicomSetLength(raw.length-delta);		
			output.writeBytes(raw,2,raw.length-delta);			
			return;
		}
		DicomGroup dicomGroup;
		for (Iterator<DicomGroup> i = aList.iterator() ; i.hasNext() ;) {
			dicomGroup = i.next();
			dicomGroup.write(output);
		}
	}
	

	void setLength(String syntaxTransfer,boolean createGroupLength){
		DicomGroup dicomGroup;		
		for (Iterator<DicomGroup> i = aList.iterator() ; i.hasNext() ;) {
			dicomGroup = i.next();
			dicomGroup.setLength(syntaxTransfer,createGroupLength);
		}
	}
	
	/**
	 *  Removes all of the Data elements from this data set.
	 */
	public void clear(){
		aList.clear();
	}
	
	public String toString() {
		StringBuffer str = new StringBuffer();
		for (Iterator<DicomGroup> i = aList.iterator() ; i.hasNext() ;) {
			str.append (i.next());
     	}
     	return str.toString();
	}
}