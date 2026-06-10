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

import java.util.ArrayList;
import java.util.Iterator;
import java.io.IOException;

/**
 * <code>DicomSequence</code> class handle the sequence of data element with Value Representation SQ or pixel Data Element (0x7FE0,0x0010)in encapsulated format.  
 */
final public class DicomSequence{	
	
	private int length;
	private boolean undefLength;
	private ArrayList<DicomItem> ds = new ArrayList<DicomItem>();

	// Sequece SQ avec longeur definit
	DicomSequence(ReadBuffer input,int length,boolean defined) throws IOException{
		DicomItem dicomItem;
		this.undefLength = false;
		this.length = length;
		long inLength = 0;
		while(inLength < length) {			
			dicomItem = new DicomItem(input,false);
			ds.add(dicomItem);
			inLength += dicomItem.getLength(input.getSyntaxTransfer());
		}
	}

	// Sequece SQ avce longuer non definit
	DicomSequence(ReadBuffer input) throws IOException{
		DicomItem dicomItem;
		this.undefLength = true;
		length = 0;
		do {			
			dicomItem = new DicomItem(input,false);			
			ds.add(dicomItem);
			length += dicomItem.getLength(input.getSyntaxTransfer());
		} while (!dicomItem.isSequenceDelimitation());
	}

	// Element encapsullated
	DicomSequence(ReadBuffer input,int length,double encapsulated) throws IOException{
		DicomItem dicomItem;
		this.undefLength = true;
		length = 0;
		do {			
			dicomItem = new DicomItem(input,true);
			ds.add(dicomItem);
			length += dicomItem.getLength(input.getSyntaxTransfer());
		} while (!dicomItem.isSequenceDelimitation());
	}

	
	/**
	 * Constructs an sequence with single fragment of pixel data Item and an Sequence delimitation Item.
	 * @param fragment if fragment is null only Sequence Delimitation Item is created.
	 */
	public DicomSequence(byte[] fragment){
		undefLength = true;
		addSeqDelimitation();
		if (fragment != null){
			addFragment(fragment);			
		}
		
	}

	/**	
	 * Constructs an sequence with an ArrayList of fragment of pixel data Item and an Sequence delimitation Item.
	 * @param fragments if fragment is null only Sequence Delimitation Item is created.
	 */
	public DicomSequence(ArrayList<byte[]> fragments) {
		undefLength = true;
		addSeqDelimitation();				
		if (fragments != null){
			byte[] fragment = null;
			for (Iterator<byte[]> i = fragments.iterator(); i.hasNext();){
				fragment = (byte[]) i.next();
				addFragment(fragment);
			}			
		}
	}
	
	/**
	 * Constructs an sequence with an single Data Set Item.
	 * @param dicomSet
	 * @param undefLength if true length is undefined and Sequence Delimitation Item added.
	 */
	public DicomSequence(DicomSet dicomSet,boolean undefLength){
		this.undefLength = undefLength;
		if (undefLength){
			addSeqDelimitation();
		}
		if (dicomSet != null){
			addDicomSet((DicomSet) dicomSet);			
		}
	}
	
	/**
	 * Constructs an sequence with an ArrayList of Data Set Items.
	 * @param dicomSets
	 * @param undefLength if true length is undefined and Sequence Delimitation Item added.
	 */	
	public DicomSequence(ArrayList<DicomSet> dicomSets,boolean undefLength) {
		this.undefLength = undefLength;
		if (undefLength){
			addSeqDelimitation();
		}			
		if (dicomSets != null){
			DicomSet ds;
			for (Iterator<DicomSet> i = dicomSets.iterator();i.hasNext();) {
				ds = i.next();
				addDicomSet(ds);
			}			
		}
	}


	boolean isUndefLength(){
		return undefLength;
	}

	
	void setLength(String syntaxTransfer,boolean createGroupLength){		
		for (Iterator<DicomItem> i = ds.iterator() ; i.hasNext() ;) {
			i.next().setLength(syntaxTransfer,createGroupLength);
     	}
	}
	
	int getLength(String syntaxTransfer) {
		length = 0;
		DicomItem dicomItem;
		for (Iterator<DicomItem> i = ds.iterator() ; i.hasNext() ;) {
			dicomItem = i.next();
			length += dicomItem.getLength(syntaxTransfer);
		}
		return length; 
	}
	
	void write(WriteBuffer output)throws IOException{
		DicomItem dicomItem;
		for (Iterator<DicomItem> i = ds.iterator() ; i.hasNext() ;) {
			dicomItem = i.next();
			dicomItem.write(output);
		}
	}
	
	/**
	 * Retrieve an Data Set in this sequence. 
	 * @param index
	 */
	public DicomSet getDicomSet(int index) {
		DicomItem dicomItem = ds.get(index);
		return dicomItem.getDicomSet();
	}
	
	/**
	 * Retrieve an fragment of pixel data in this sequence. 
	 * @param index
	 */
	public byte[] getFragment(int index){
		DicomItem dicomItem = ds.get(index);
		return dicomItem.getFragment();
	} 
	
	/**
	 * Adds a fragment of pixel data to the sequence.
	 * @param fragment
	 */
	public void addFragment(byte[] fragment) {
		if (fragment == null)
			return;
		DicomItem dicomItem = new DicomItem(fragment);
		ds.add(size(),dicomItem);
	}	
	
	/**
	 * Add data set to the DicomSequence
	 * @param dicomSet
	 */
	public void addDicomSet(DicomSet dicomSet) {
		if (dicomSet == null)
			return;
		DicomItem dicomItem = new DicomItem(dicomSet);
		ds.add(size(),dicomItem);
	}
	
	/**
	 * Retrieve the number of items in this sequence. 
	 */
	public int size(){
		if (undefLength)			
			return ds.size()-1;
		else 
			return ds.size();
	}
	
	/**
	 * Retrieve an iterator over Data Sets or Fragments in this Dicom Sequence
	 * @return iterator
	 */
	public Iterator<Object> iterator(){
		DicomItem item;
		ArrayList<Object> aList = new ArrayList<Object>();
		int size = size();
		for (int k = 0; k < size; k++){
			item = (DicomItem)aList.get(k);
			if (item.getDicomSet() == null)
				aList.add(item.getFragment());
			else 
				aList.add(item.getDicomSet());
		}
		return aList.iterator();
	}
	
	
	void addSeqDelimitation(){
		DicomItem seqDelimitation = new DicomItem();
		ds.add(seqDelimitation);		
	}
	
	public String toString() {
		StringBuffer str = new StringBuffer();
		
		for (Iterator<DicomItem> i = ds.iterator() ; i.hasNext() ;) {
			str.append (i.next());
     	}
		return str.toString ();
	}
}