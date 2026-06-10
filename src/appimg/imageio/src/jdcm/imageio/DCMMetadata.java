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

import org.w3c.dom.Node;

import javax.imageio.metadata.IIOInvalidTreeException;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;

import jdcm.DicomElement;
import jdcm.DicomSet;
import jdcm.StaticProperties;

public class DCMMetadata extends IIOMetadata {

	static final boolean standarMetadataFormatSupported = false;
	static final String nativeMetadataFormatName = "jdcm.imageio.DCMMetadata_1.0";
	static final String nativeMetadataFormatClassName = "jdcm.imageio.DCMMetadata";
	static final String[] extraMetadataFormatNames = null;
	static final String[] extraMetadataFormatClassNames = null;
	
	private DicomSet dicomSet; 
	
	private SimpleDateFormat dateFormatter,timeFormatter;
	
	public DCMMetadata(DicomSet dicomSet){
		super(standarMetadataFormatSupported,
				nativeMetadataFormatName,
				nativeMetadataFormatClassName,
				extraMetadataFormatNames,
				extraMetadataFormatClassNames);
		this.dicomSet = dicomSet;		
	}
	
	public DCMMetadata() {
		super(standarMetadataFormatSupported,
				nativeMetadataFormatName,
				nativeMetadataFormatClassName,
				extraMetadataFormatNames,
				extraMetadataFormatClassNames);
				
		dicomSet = new DicomSet();		
		// Patient Module
		dicomSet.setElement(new DicomElement(0x0010,0x0010,"PN","ANONYMOUS"));		
		dicomSet.setElement(new DicomElement(0x0010,0x0020,"LO","PatientID"));

		
		dicomSet.setElement(new DicomElement(0x0010,0x0040,"CS","O"));

		dateFormatter = new SimpleDateFormat ("yyyyMMdd",Locale.US);
		timeFormatter = new SimpleDateFormat ("HHmmss",Locale.US);		
		Date date = new Date();
		
		// Study Module
		dicomSet.setElement(new DicomElement(0x0008,0x0020,"DA",dateFormatter.format(date)));
		dicomSet.setElement(new DicomElement(0x0008,0x0030,"TM",timeFormatter.format(date)));
		dicomSet.setElement(new DicomElement(0x0008,0x1030,"LO","Study description"));
		dicomSet.setElement(new DicomElement(0x0008,0x0050,"SH"," Accession Number"));
		
		// Series Module
		dicomSet.setElement(new DicomElement(0x0008,0x0021,"DA",dateFormatter.format(date)));
		dicomSet.setElement(new DicomElement(0x0008,0x103e,"LO","Series Description"));
		
		// Referring Physician's Name
		dicomSet.setElement(new DicomElement(0x0010,0x0030,"DA",""));
		
		// SOP Class
		dicomSet.setElement(new DicomElement(0x0008,0x0016,"UI",StaticProperties.SOPClass_SecondaryCaptureImageStorage));
		dicomSet.setElement(new DicomElement(0x0008,0x0064,"CS","DV"));		//conversion type	
		dicomSet.setElement(new DicomElement(0x0008,0x0060,"CS","OT"));		// Modality
		dicomSet.setElement(new DicomElement(0x0008,0x0070,"LO","JDCM"));	//

		dicomSet.setElement(new DicomElement(0x0020,0x000D,"UI",StaticProperties.UIDGenerator())); //studyInstanceUID		
		dicomSet.setElement(new DicomElement(0x0020,0x000E,"UI",StaticProperties.UIDGenerator())); //seriesInstanceUID
		dicomSet.setElement(new DicomElement(0x0020,0x0010,"SH","studyID")); //studyID 
		dicomSet.setElement(new DicomElement(0x0020,0x0011,"IS",1)); // seriesNumber
		dicomSet.setElement(new DicomElement(0x0008,0x0018,"UI",StaticProperties.UIDGenerator()));//imageInstanceUID
		dicomSet.setElement(new DicomElement(0x0020,0x0013,"IS",23)); //imageNumber

	}
	
	public DCMMetadata(String fileName) throws IOException {
		try {	
			// Use an instance of ourselves as the SAX event handler	
			XMLDataSet handler = new XMLDataSet();			  
			// Use the default (non-validating) parser	
			SAXParserFactory factory = SAXParserFactory.newInstance();			
			//Parse the input 	
			SAXParser saxParser = factory.newSAXParser();	
			saxParser.parse(new File(fileName), handler);
			handler.getDicomFile();
			dicomSet = handler.getDicomFile().getDicomSet();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static DCMMetadata getDefaultStreamMetadata(){
		return new DCMMetadata();
	}
			
	public Node getAsTree(String formatName) {
    	if(!formatName.equals(nativeMetadataFormatName))
			throw new IllegalArgumentException("Bad format name!");			
		IIOMetadataNode root = new IIOMetadataNode(nativeMetadataFormatName);	 
//		Add a child to the root node for each keyword/value pair
	 	DicomElement de = null;
	 	String tag;				
		for (Iterator<DicomElement> i = dicomSet.getDicomElements() ; i.hasNext() ;) {
			IIOMetadataNode node = new IIOMetadataNode("element");
			de = i.next();
			tag = de.getGroup()+","+de.getElement();
			node.setAttribute("tag",tag);
			node.setAttribute("value",de.getValueAsString());
			root.appendChild(node);
		 }
    	return root;
    	
	}
	
	public DicomSet getDicomSet(){
		return dicomSet;
	}

	public void setDicomSet(DicomSet dicomSet) {
		this.dicomSet = dicomSet;
	}	
	
	// reset metadata
	public void reset() {
	}
	
	// modified metadata
	public boolean isReadOnly() {
		return false;
	}
	
	public void mergeTree(String formatName,Node root) throws IIOInvalidTreeException {
		if(!formatName.equals(nativeMetadataFormatName)) 
			throw new IllegalArgumentException("Bad format name!");
    
    	Node node = root;
		if(!node.getNodeName().equals(nativeMetadataFormatName)) 
			throw new IIOInvalidTreeException("Root must be " + nativeMetadataFormatName, node);
	}
}