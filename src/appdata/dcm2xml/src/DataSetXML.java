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
 *
 */

import java.io.CharArrayWriter;
import java.io.IOException;
import java.util.Iterator;

import org.xml.sax.ContentHandler;
import org.xml.sax.DTDHandler;
import org.xml.sax.EntityResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.AttributesImpl;

import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomGroup;
import jdcm.DicomSequence;
import jdcm.DicomSet;
import jdcm.StaticProperties;

public class DataSetXML implements XMLReader {

	private ContentHandler handler;
	private String uri = "";  // NamespaceURI	
	private AttributesImpl attrs = new AttributesImpl();
	private CharArrayWriter buffer;	
	private String syntaxTransfer;
	private boolean writeBinary = false;

	public DataSetXML() {	
		buffer = new CharArrayWriter();	
	}
	
	public void setWriteBinary(boolean writeBinary){
		this.writeBinary = writeBinary;
	}

	public void setContentHandler(ContentHandler handler) {
		this.handler = handler;
	}

	public ContentHandler getContentHandler() {
		return handler;
	}

	public void parse(InputSource is) throws IOException, SAXException {
		DSInputSource sis = (DSInputSource)is;
		DicomFile dicomFile = sis.getDicomFile();
		DicomSet dicomSet = dicomFile.getDicomSet();
		if (handler == null) {
			throw new SAXException("No XML ContentHandler");
		}
		handler.startDocument();
		handler.startElement(uri, "file-format", "file-format", attrs);		
		handler.ignorableWhitespace("\n".toCharArray(),0,1);

		DicomGroup metafile = dicomFile.getMetaFile();
		if (metafile != null){ 
			syntaxTransfer = metafile.getElement(0x0010).getValueAsString();
 		
			AttributesImpl attrs = new AttributesImpl();
			attrs.addAttribute(uri,"xfer","xfer","",StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);
			attrs.addAttribute(uri,"name","name","","LittleEndianExplicit");		
			handler.startElement(uri,"meta-header","meta-header", attrs);
			handler.ignorableWhitespace("\n".toCharArray(),0,1);
		
			for (Iterator<DicomElement> i = metafile.getDicomElements() ; i.hasNext() ;) {
				outputElement(i.next());
				handler.ignorableWhitespace("\n".toCharArray(),0,1);			
			}		
			handler.endElement(uri,"meta-header","meta-header");
			handler.ignorableWhitespace("\n".toCharArray(),0,1);
		} else { 
			syntaxTransfer = StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT;
		}
		
		if (dicomSet == null)
			return;

		attrs = new AttributesImpl();
		attrs.addAttribute(uri,"xfer","xfer","",syntaxTransfer);
		attrs.addAttribute(uri,"name","name","",syntaxTransfer);		
		handler.startElement(uri,"data-set","data-set", attrs);		
		handler.ignorableWhitespace("\n".toCharArray(),0,1);		
		/////
		DicomElement de; 
		for (Iterator<DicomElement> i = dicomSet.getDicomElements() ; i.hasNext() ;) {
			de = (DicomElement)i.next();
			if ((de.getGroup() == 0x7fe0) && (de.getElement() == 0x0010)){
				outputPixel(de);
			} else if (de.getVR().equals("SQ")){
				outputSequence(de);
			} else {
				outputElement(de);
			}
			handler.ignorableWhitespace("\n".toCharArray(),0,1);			
		}
		///////
		
		handler.endElement(uri, "data-set", "data-set");
		handler.ignorableWhitespace("\n".toCharArray(),0,1);
		handler.endElement(uri, "file-format", "file-format");
		handler.endDocument();
	}

	private String formatNum(String str,int space){
		int tmp = space - str.length();
		String result = "";
		for (int k = 0; k< tmp;k++){
			result += "0";
		}
		result +=  str;
		return result;
	}
	
	private String getTag(DicomElement de){
		return formatNum(Integer.toHexString(de.getGroup()),4)+","+formatNum(Integer.toHexString(de.getElement()),4);
	}
	
	private void outputElement(DicomElement de) throws SAXException {		
	   String text = de.getValueAsString();	
	   if (text.equals("(no value available)"))
	   		text = "";
	   AttributesImpl attrs = new AttributesImpl();
	   attrs.addAttribute(uri,"tag","tag","",getTag(de));
	   attrs.addAttribute(uri,"vr","vr","",de.getVR());
	   attrs.addAttribute(uri,"vm","vm","",Integer.toString(de.getVM()));
	   attrs.addAttribute(uri,"len","len","",Integer.toString(de.getValue().length));
	   attrs.addAttribute(uri,"name","name","",StaticProperties.getDescription(de.getGroup(),de.getElement()));
	   
	   
	   if (de.getVR().equals("OB") || de.getVR().equals("OW")){
		if (writeBinary){
			attrs.addAttribute(uri,"binary","binary","","yes");
		} else {
			attrs.addAttribute(uri,"binary","binary","","hidden");
		}
	   }
	   
	   int textLength = text.length();	
	   handler.startElement(uri,"element","element" /*"qName"*/, attrs);
	   
	   if (de.getVR().equals("OB") || de.getVR().equals("OW")){	
			outputRaw(de.getValue(),de.getVR());
	   } else {
			handler.characters(text.toCharArray(),0,textLength);
	   }
	   handler.endElement(uri, "element", "element");	
	}

	private void outputSequence(DicomElement de) throws SAXException {
		AttributesImpl attrs = new AttributesImpl();
		attrs.addAttribute(uri,"tag","tag","",getTag(de));
		attrs.addAttribute(uri,"vr","vr","",de.getVR());
		attrs.addAttribute(uri,"name","name","",StaticProperties.getDescription(de.getGroup(),de.getElement()));		
		handler.startElement(uri,"sequence","sequence" /*"qName"*/, attrs);
		handler.ignorableWhitespace("\n".toCharArray(),0,1);
		DicomSequence seq = de.getSequence();		
		int size = seq.size();

		for (int k = 0; k < size;k++){
			DicomSet ds = seq.getDicomSet(k);
			if (ds != null){			 
				outputItem(ds);
			}
		}			
		handler.endElement(uri, "sequence", "sequence");	
							
	}
	
	private void outputItem(DicomSet dicomSet)throws SAXException {
		AttributesImpl attrs = new AttributesImpl();
		attrs.addAttribute(uri,"len","len","",Integer.toString(dicomSet.getLength(syntaxTransfer)));		
		handler.startElement(uri,"item","item" /*"qName"*/, attrs);
		handler.ignorableWhitespace("\n".toCharArray(),0,1);
		DicomElement de; 
		for (Iterator<DicomElement> i = dicomSet.getDicomElements() ; i.hasNext() ;) {
			de = (DicomElement)i.next();
			if (de.getVR().equals("SQ")){
				outputSequence(de);
			} else {
				outputElement(de);
			}			
			handler.ignorableWhitespace("\n".toCharArray(),0,1);			
		}
		handler.endElement(uri, "item", "item");
		handler.ignorableWhitespace("\n".toCharArray(),0,1);
	}
	
	public void outputPixel(DicomElement de)throws SAXException{
		String vr = de.getVR();
		DicomSequence seq = de.getSequence();		
		if (seq == null) {
			byte[] value = de.getValue();
			AttributesImpl attrs = new AttributesImpl();
			attrs.addAttribute(uri,"tag","tag","",getTag(de));
			attrs.addAttribute(uri,"vr","vr","",de.getVR());
			attrs.addAttribute(uri,"vm","vm","",Integer.toString(de.getVM()));
			attrs.addAttribute(uri,"name","name","",StaticProperties.getDescription(de.getGroup(),de.getElement()));
			
			if (writeBinary)
				attrs.addAttribute(uri,"binary","binary","","yes");
			else 
				attrs.addAttribute(uri,"binary","binary","","hidden");
			
			attrs.addAttribute(uri,"len","len","",Integer.toString(value.length));
			handler.startElement(uri,"element","element" /*"qName"*/, attrs);
			outputRaw(value,vr);
			handler.endElement(uri, "element", "element");
				
		} else {
			
			int size = seq.size();
			AttributesImpl attrs = new AttributesImpl();
			attrs.addAttribute(uri,"tag","tag","",getTag(de));
			attrs.addAttribute(uri,"vr","vr","",de.getVR());
			attrs.addAttribute(uri,"name","name","",StaticProperties.getDescription(de.getGroup(),de.getElement()));
			attrs.addAttribute(uri,"card","card","",Integer.toString(size));
				
			handler.startElement(uri,"sequence","sequence" /*"qName"*/, attrs);
			handler.ignorableWhitespace("\n".toCharArray(),0,1);

			for (int k = 0; k < size;k++){			 
				outputItemPixel(seq.getFragment(k),vr);
			}			
			handler.endElement(uri, "sequence", "sequence");
		}			
	}
	
	public void outputRaw(byte[] pixel,String vr) throws SAXException{
		try {
			if (writeBinary){
			buffer.reset();
			if (vr.equals("OB")) {
				for (int k = 0; k< pixel.length;k++){
					buffer.write(formatNum(Integer.toHexString((0x000000FF & pixel[k])),2));
					buffer.write('\\');			
				}
			} else{ 
				for (int k = 0; k< pixel.length;k +=2){
					buffer.write(formatNum(Integer.toHexString((0x000000FF & pixel[k+1])),2));
					buffer.write(formatNum(Integer.toHexString((0x000000FF & pixel[k])),2));					
					buffer.write('\\');			
				}
			}
			}
		} catch(IOException e){
			e.printStackTrace();
		}
		handler.characters(buffer.toCharArray(),0,buffer.size());
	}
	
	public void outputItemPixel(byte[] pixel,String vr)throws SAXException{
		AttributesImpl attrs = new AttributesImpl();

		attrs.addAttribute(uri,"len","len","",Integer.toString(pixel.length));

		if (writeBinary){
			attrs.addAttribute(uri,"binary","binary","","yes");
		} else {
			attrs.addAttribute(uri,"binary","binary","","hidden");
		}

		handler.startElement(uri,"pixel-item","pixel-item" /*"qName"*/, attrs);
		handler.ignorableWhitespace("\n".toCharArray(),0,1);
		outputRaw(pixel,vr);

		handler.ignorableWhitespace("\n".toCharArray(),0,1);			
		handler.endElement(uri, "pixel-item", "pixel-item");
		handler.ignorableWhitespace("\n".toCharArray(),0,1);
		
	}
	
	
	public boolean getFeature(String arg0) throws SAXNotRecognizedException, SAXNotSupportedException {
		return false;
	}

	public void setFeature(String arg0, boolean arg1) throws SAXNotRecognizedException, SAXNotSupportedException {
	}

	public Object getProperty(String arg0) throws SAXNotRecognizedException, SAXNotSupportedException {
		return null;
	}

	public void setProperty(String arg0, Object arg1) throws SAXNotRecognizedException, SAXNotSupportedException {
	}

	public void setEntityResolver(EntityResolver arg0) {
	}

	public EntityResolver getEntityResolver() {
		return null;
	}

	public void setDTDHandler(DTDHandler arg0) {
	}

	public DTDHandler getDTDHandler() {
		return null;
	}

	public void setErrorHandler(ErrorHandler arg0) {
	}

	public ErrorHandler getErrorHandler() {
		return null;
	}

	public void parse(String is) throws IOException, SAXException {
	}		
}