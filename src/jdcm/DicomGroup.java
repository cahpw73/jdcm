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

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * This class encapsulates a group of data elements.
 * A group is a set of data elements which have 
 * the same group number in their (group, element) - pair.
 * 
 * @see DicomSet
 * @see DicomElement  
 */
final public class DicomGroup {

	private int group;
	private ArrayList<DicomElement> aList = new ArrayList<DicomElement>();
	
	/**
	 * Constructs an empty group set.
	 * @param group
	 */
	public DicomGroup(int group) {
		this.group = group;
	}

	DicomGroup(ReadBuffer input)  throws IOException {
		DicomElement dicomElement = new DicomElement(input);
		setElement(dicomElement);
		group = dicomElement.getGroup ();
		int length = dicomElement.getValueAsInt();	
		int inLength = 0;
		String syntaxTransfer = input.getSyntaxTransfer();

		while(inLength < length) {
			dicomElement = new DicomElement(input);
			setElement(dicomElement);
			inLength += dicomElement.getLength(syntaxTransfer);
		}
	}

	/**
	 * Retrieves the group number of the group set. 
	 */
	public int getGroup() {
		return group;
	}

	/**
	 * Set an data element in this group set.
	 *	@param dicomElement
	 */
	public void setElement(DicomElement dicomElement) {
		if (dicomElement == null)
			return;
		int index = aList.indexOf(getElement(dicomElement.getElement()));
		if (index != -1)
			aList.set(index,dicomElement);
		else {			
			int size = aList.size();
			for (int k = 0; k < size;k++){
				if (aList.get(k).getElement() > dicomElement.getElement()){
					aList.add(k,dicomElement);
					return;
				}
			}
			aList.add(dicomElement);
		}	
	}

	/**
	 * Retrieve an data element in this group set. 
	 * @param element
	 */
	public DicomElement getElement(int element) {
		DicomElement dicomElement;
		for (Iterator<DicomElement> i = aList.iterator() ; i.hasNext() ;) {
			dicomElement = i.next();
			if (dicomElement.getElement() == element){
				return dicomElement;
			}
		}
		return null;	
	}

	/**
	 * Retrieve the length of the group set.
	 * @param syntaxTransfer
	 */
	public int getLength(String syntaxTransfer) {
		DicomElement dicomElement;
		int length = 0;

		for (Iterator<DicomElement> i = aList.iterator() ; i.hasNext() ;) {
			dicomElement = i.next();
			length += dicomElement.getLength(syntaxTransfer);
		}

		return length;
	}
	
	/**
	 * Remove a specified element in this group set.
	 * @param element
	 */
	DicomElement removeElement(int element){
		DicomElement dicomElement = getElement (element);
		int index = aList.indexOf(dicomElement);
		if (index != -1){
			return aList.remove(index);
		} else {
			return null;
		}
	}

	/**
	 * This method will re-calculate the group length with syntax transfer supplied and create an group length attributes 
	 * 
	 * @param syntaxTransfer 
	 * @return group length
	 */		
	public int setLength(String syntaxTransfer){
		return setLength(syntaxTransfer,true);
	}
	
	int setLength(String syntaxTransfer,boolean createGroupLength) {
		DicomElement dicomElement,groupLength = null;
		int length = 0;
		for (Iterator<DicomElement> i = aList.iterator() ; i.hasNext() ;) {
			dicomElement = i.next();			
			if (dicomElement.getElement () == 0x0000)  {
				groupLength = dicomElement;
			} else {
				dicomElement.setLength(syntaxTransfer,createGroupLength);
				length += dicomElement.getLength(syntaxTransfer);
			}
		}
		if (groupLength != null) {
			groupLength.setValue(length);
		}	else {
			if (createGroupLength){
				groupLength = new DicomElement(group,0x0000,"UL",length);
				aList.add(0,groupLength);
			}
		}

		return length;
	}

	/**
	 * Retrieve an iterator of data elements in this data set.
	 */
	public Iterator<DicomElement> getDicomElements() {
		return aList.iterator();
	}

	void write(WriteBuffer output) {
		DicomElement dicomElement;
		for (Iterator<DicomElement> i = aList.iterator() ; i.hasNext() ;) {
			dicomElement = i.next();
			try {
				dicomElement.write(output);			
			} catch(IOException e) {
				StaticProperties.out.println("Failed write Dicom Element: ("+dicomElement.getGroup()+","+dicomElement.getElement()+")");
			}
		}		
	}
	
	ArrayList<DicomElement> getListGroups(){
		return aList;
	}
	
	
	public String toString() {
		StringBuffer str = new StringBuffer();
		for (Iterator<DicomElement> i = aList.iterator() ; i.hasNext() ;) {
			str.append(i.next());
     	}
     	return str.toString ();	
	}
}