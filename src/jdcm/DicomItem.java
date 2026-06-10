/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2006/03/08 18:15:12 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/DicomItem.java,v $
 *
 *  CVS Revision:	$Revision: 1.14 $
 *  
 */
 
package jdcm;

import java.io.IOException;

final class DicomItem {		

	private int length;
	private int group;
	private int element;
	private boolean encapsulated = false;
	private boolean sequenceDelimitation = false;
	private boolean undefined = false;
	private byte[] value = null;
	private DicomSet dicomSet = null;
		
	DicomItem(ReadBuffer input,boolean encapsulated) throws IOException{
		group = input.read2Int();  // groupe
		element = input.read2Int();  // element		
		length = input.read4Int();  // length du dadat Set 
		
		if ((group == 0xFFFE) && (element == 0xE0DD))
			sequenceDelimitation = true;
		
		this.encapsulated = encapsulated;
		
		if (!sequenceDelimitation){
			if (encapsulated){
				value = input.readBytes(length);			
			} else {
				if (length == 0xFFFFFFFF){
					undefined = true;
					dicomSet = new DicomSet(input, Integer.valueOf(0)); // length undefined					
				}else{ 
					dicomSet = new DicomSet(input,length);
				}
			}
		}
	}

	DicomItem(byte[] fragment) {
		group = 0xfffe;
		element = 0xe000;
		length = fragment.length;
		value = fragment;
		encapsulated = true;
		undefined = false;
	}

	DicomItem(DicomSet dicomSet) {
		group = 0xfffe;
		element = 0xe000;		
		this.dicomSet = dicomSet;
		encapsulated = false;
		undefined = false;
	}

	DicomItem() {
		group = 0xfffe;
		element = 0xe0dd;
		length = 0;
		encapsulated = true;
		value = new byte[0];
		undefined = false;
	}
	
	
	boolean isEncapsulated() {
		return encapsulated;
	}

	boolean isSequenceDelimitation(){
		return sequenceDelimitation;	
	}
	
	DicomSet getDicomSet(){
		return dicomSet; 
	}
	
	byte[] getFragment() {
		return value;
	}
	
	void write(WriteBuffer output) throws IOException{
		output.write2Int(group);
		output.write2Int(element);
		
		
		if (sequenceDelimitation){
			output.write4Int(0x0000);
			return;
		}
		
		if (encapsulated){
			output.write4Int(value.length);
			output.writeBytes(value);
		} else {
			if (undefined){
				output.write4Int(0xFFFFFFFF);
			} else{
				output.write4Int(dicomSet.getLength(output.getSyntaxTransfer()));
			}
			dicomSet.write(output);
		}
	}

	void setLength(String syntaxTransfer,boolean createGroupLength){
		if (!sequenceDelimitation){
			if (!encapsulated){
				dicomSet.setLength(syntaxTransfer,createGroupLength);
			}
		}
	}

	long getLength(String syntaxTransfer){
		if (sequenceDelimitation)
			return 8;
		
		if (encapsulated)
			return value.length+8;
		else 
			return dicomSet.getLength(syntaxTransfer) + 8;
	}	

	public String toString() {
		StringBuffer str = new StringBuffer();
		
		if (isSequenceDelimitation()) {
			str.append("(fffe,e0dd)"). append(DicomElement.formatString("     na (SequenceDelimitationItem)"," ",65,1));
			str.append("# ").append(length).append(" ").append(StaticProperties.getDescription(group,element));			
		} else {
			str.append("(fffe,e000)");
			if (length == -1){
				str.append(DicomElement.formatString("     na (Item with undefined length)"," ",65,1));
				str.append("# ").append("u/l").append(" ").append(StaticProperties.getDescription(group,element)).append(StaticProperties.ln);	
			} else {
				if (encapsulated){
					str.append(DicomElement.formatString(" pixel (encapsulated)"," ",65,1));
				} else{
					str.append(DicomElement.formatString("     na (Item with explicit length)"," ",65,1));					
				} 					
				str.append("# ").append(length).append(" ").append(StaticProperties.getDescription(group,element)).append(StaticProperties.ln);	
				
			}
			
			if (dicomSet != null) {
				str.append (dicomSet);
			}			
		}
		return str.toString();
	}
}