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

package jdcm.imageio;

import java.io.CharArrayWriter;
import java.util.ArrayList;
import java.util.StringTokenizer;

import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSequence;
import jdcm.DicomSet;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public class XMLDataSet extends DefaultHandler{

	private DicomSet dicomSet;
	private DicomElement dicomElement = null;
	private int group,element;
	private String vr;

	private String eName;
	private DicomSequence dicomSequence;		
	private int level;
	private ArrayList<Object> levelDicomSets;
	private CharArrayWriter buffer;
	private String vrSequence;
	private String transferSyntaxUID;
		
	public XMLDataSet(){
		DicomSet dicomSet = new DicomSet();
		levelDicomSets = new ArrayList<Object>();		
		level = 0;
		levelDicomSets.add(dicomSet);
		buffer = new CharArrayWriter();
	}

	public void parseIntValue(char buf[]) {		
		String str = new String(buf);
		StringTokenizer st = new StringTokenizer(str,"\\");
		int size = st.countTokens();		
		int[] arrayInt = new int[size];
		for (int k = 0; k < size;k++) {
			arrayInt[k] = Integer.parseInt(st.nextToken());
		}
		dicomElement = new DicomElement(group,element,vr,arrayInt);	
	}
	
	public void parseStrValue(char buf[]){
		String str = new String(buf);
		StringTokenizer st = new StringTokenizer(str,"\\");
		int size = st.countTokens();		
		String[] arrayStr = new String[size];
		for (int k = 0; k < size;k++) {
			arrayStr[k] = st.nextToken();
		}
		dicomElement = new DicomElement(group,element,vr,arrayStr);				
	}
	
	public void parseDoubleValue(char buf[]){
		String str = new String(buf);
		StringTokenizer st = new StringTokenizer(str,"\\");
		int size = st.countTokens();		
		double[] arrayDou = new double[size];
		for (int k = 0; k < size;k++) {
			arrayDou[k] = Double.parseDouble(st.nextToken());
		}
		dicomElement = new DicomElement(group,element,vr,arrayDou);		
	}
	
	public void parseOWValue(char buf[]){
		String str= null;
		int count = 0;
		int len = buf.length;
		int length = ((len + 1) / 5)*2; 
		byte[] raw = new byte[length];
		for (int k = 0; k <len;k += 5){
			str = new String(buf,k,4);
			int intValue = Integer.parseInt(str,16);
			int b1 = intValue & 0x000000FF;
			int b2 = (intValue >> 8)& 0x000000FF;				
			raw[count] = (byte)b1;
			raw[count+1] = (byte)b2;
			count += 2;
		}
		dicomElement = new DicomElement(group,element,vr,raw);
	}

	public void parseOBValue(char buf[]){
		String str= null;
		int count = 0;
		int len = buf.length;
		int length = (len + 1) / 3; 
		byte[] raw = new byte[length];
		for (int k = 0; k < len;k += 3){
			str = new String(buf,k,2);
			int intValue = 0;
			try {
				intValue = Integer.parseInt(str,16);
			} catch(NumberFormatException e){;}
			int b1 = intValue & 0x000000FF;
			raw[count] = (byte)b1;
			count++;
		}
		dicomElement = new DicomElement(group,element,vr,raw);
	}
	
	private byte[] parseOBPixel(char buf[]) {
		String str= null;
		int count = 0;
		int len = buf.length;
		int length = (len + 1) / 3; 
		byte[] raw = new byte[length];
		for (int k = 0; k < len;k += 3){
			str = new String(buf,k,2);
			int intValue = Integer.parseInt(str,16);
			int b1 = intValue & 0x000000FF;
			raw[count] = (byte)b1;
			count++;
		}		
		return raw;
	}
	
	private byte[] parseATValue(char buf[]){
		//(0018,1065)
		String str = new String(buf);
		int group = Integer.parseInt(str.substring(1,5),16);
		int element = Integer.parseInt(str.substring(6,10),16);
		byte[] value = new byte[4];
		value[0] = (byte) group;
		value[1] = (byte)(group >> 8);
		value[2] = (byte)(element);
		value[3] = (byte)(element >> 8);
		
		return value;
	}
	
	private byte[] parseOWPixel(char buf[]) {
		String str= null;
		int count = 0;
		int len = buf.length;
		int length = ((len + 1) / 5)*2; 
		byte[] raw = new byte[length];
		for (int k = 0; k <len;k += 5){
			str = new String(buf,k,4);
			int intValue = Integer.parseInt(str,16);
			int b1 = intValue & 0x000000FF;
			int b2 = (intValue >> 8)& 0x000000FF;				
			raw[count] = (byte)b1;
			raw[count+1] = (byte)b2;
			count += 2;
		}
		return raw;
	}
	
	private void getAttributes(String namespaceURI,String sName,String qName,Attributes attrs) throws SAXException	{
		String value;		
		if (attrs != null) {	
			for (int i = 0; i < attrs.getLength(); i++) {
			 String aName = attrs.getLocalName(i); // Attr name	
			 if ("".equals(aName)) 
				aName = attrs.getQName(i);
			 value = attrs.getValue(i);	
			 
			 if (aName.equals("tag")){
				int index = value.indexOf(",");
				group = Integer.parseInt(value.substring(0,index),16);
				element = Integer.parseInt(value.substring(index+1),16);						 	
			 } else if (aName.equals("vr")) {
				vr = value;
			 }			 
		  }	
	   }
	}

	public void startElement(String namespaceURI,String sName,String qName,Attributes attrs) throws SAXException	{	
		eName = sName;	
		if ("".equals(eName)) 
			eName = qName;		
		buffer.reset();
		
		if (eName.equals("data-set")){
			String value;
			if (attrs != null) {	
				for (int i = 0; i < attrs.getLength(); i++) {
				 String aName = attrs.getLocalName(i); // Attr name	
				 if ("".equals(aName)) 
					aName = attrs.getQName(i);
				 	value = attrs.getValue(i);			 
				 if (aName.equals("xfer")){
					transferSyntaxUID = value;
				 }			 
			  }	
		   }			
		} else if (eName.equals("sequence")){
 			getAttributes(namespaceURI,sName,qName,attrs);
 			vrSequence = vr;
 			if (vr.equals("SQ")){	
				dicomSequence = new DicomSequence((DicomSet)null,false);
			} else {
				dicomSequence = new DicomSequence((byte[])null);				
			}
			dicomElement = new DicomElement(group,element,vrSequence,dicomSequence);				
			level++;
			if (level < levelDicomSets.size()) {
				levelDicomSets.set(level,dicomElement);
			} else {
				levelDicomSets.add(dicomElement);				
			}	
		} else if (eName.equals("item")){
			dicomSet = new DicomSet();
			level++;
			if (level < levelDicomSets.size()) {
				levelDicomSets.set(level,dicomSet);
			} else {
				levelDicomSets.add(dicomSet);
			}			
		} else if (eName.equals("pixel-item")){
			
		}else if (eName.equals("element")) {
			getAttributes(namespaceURI,sName,qName,attrs);
		}
	}
	
	public void characters(char buf[], int offset, int len)	throws SAXException	{
		buffer.write(buf,offset,len);		
	}

	public void endElement(String namespaceURI,String sName,String qName) throws SAXException{
		String pName = sName;	
		if ("".equals(pName)) 
		pName = qName;
		buffer.close();
		
		if (pName.equals("sequence")){		
			DicomElement de = (DicomElement)levelDicomSets.get(level);
			dicomSequence = dicomElement.getSequence();
			dicomElement = new DicomElement(de.getGroup(),de.getElement(),de.getVR(),dicomSequence);
			level--;
			dicomSet = (DicomSet)levelDicomSets.get(level);
			dicomSet.setElement(dicomElement);
		} else if (pName.equals("item")){
			dicomSet = (DicomSet)levelDicomSets.get(level);
			level--;
			dicomElement = (DicomElement)levelDicomSets.get(level);
			dicomSequence = dicomElement.getSequence();			
			dicomSequence.addDicomSet(dicomSet);
									
		} else if (pName.equals("pixel-item")) {
			dicomElement = (DicomElement)levelDicomSets.get(level);
			dicomSequence = dicomElement.getSequence();
			if (vrSequence.equals("OB")){
				dicomSequence.addFragment(parseOBPixel(buffer.toCharArray()));
			} else if (vrSequence.equals("OW")) {
				dicomSequence.addFragment(parseOWPixel(buffer.toCharArray()));				
			}
		}else if (pName.equals("element")) {
		
			String strValue = buffer.toString();
			if (strValue == null)
				return;
			if (strValue.trim().equals(""))
				return;				
			if (vr.equals("SL") || vr.equals("UL") || vr.equals("IS") || vr.equals("US") || vr.equals("SS")) {
				parseIntValue(buffer.toCharArray());
		   } else if (vr.equals("AE") || vr.equals("AS") || vr.equals("CS") || vr.equals("DS")|| vr.equals("IS")|| vr.equals("LO")|| vr.equals("LT")|| vr.equals("PN")|| vr.equals("SH")|| vr.equals("SS")|| vr.equals("ST")|| vr.equals("UI")|| vr.equals("UN")|| vr.equals("UT")|| vr.equals("DT")|| vr.equals("DA")|| vr.equals("TM")) {
				parseStrValue(buffer.toCharArray());
		   } else if (vr.equals("FL") || vr.equals("FD")){
		   		parseDoubleValue(buffer.toCharArray());
		   } else if ( vr.equals("OW")){
			   parseOWValue(buffer.toCharArray());
		   } else if (vr.equals("OB")) {
				parseOBValue(buffer.toCharArray());
		   } else if (vr.equals("AT")){
		   		parseATValue(buffer.toCharArray());
		   } else {
		   		//OF or Unknow
				parseOBValue(buffer.toCharArray());
				
		   }
		   
			dicomSet = (DicomSet)levelDicomSets.get(level);
			if (group != 2){
			dicomSet.setElement(dicomElement);
			}
		}
	}
	
	public DicomFile getDicomFile(){
		DicomFile dicomFile = new DicomFile(dicomSet);
		return dicomFile;
	}
	
	public String getTransferSyntaxUID(){
		return transferSyntaxUID;
	}
}