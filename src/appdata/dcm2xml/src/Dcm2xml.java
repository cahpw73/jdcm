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

import java.io.FileOutputStream;
import java.io.OutputStream;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamResult;
import jdcm.DicomFile;
import jdcm.StaticProperties;

public class Dcm2xml {
	
	public Dcm2xml() {		
	}

	public static void helpMessage() {
		System.out.println("jdcm: dcm2xml "+StaticProperties.IMPLEMENTATION_VERSION);
		System.out.println();
		System.out.println("usage: dcm2xml [options] dcmfile-in xmlfile-out");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    dcmfile-in              DICOM input filename to be converted");
		System.out.println("    xmlfile-out             XML output filename(default stdout)");
		System.out.println();
		System.out.println("general options:");
		System.out.println("    --version               print version information and exit");
		System.out.println("    -v                      verbose mode, print processing details");
		System.out.println("output options:");
		System.out.println("    +Wb                     write binary data of OB and OW elements");		System.out.println("                            (default off)");
	}
		
	public static void main(String args[]) {
		String dcmfile = null;
		String xmlfile = null;
		boolean writeBinary = false;
		
		try {
			int k = 0;
			boolean sortir = false;

			while(!sortir && k < args.length){
				if (args[k].equals("--version")) {
					System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
					System.exit(0);
				}else if (args[k].equals("-v")){					
					StaticProperties.VERBOSE = true;
					k++;
				} else if (args[k].equals("+Wb")){
					writeBinary = true;
					k++;
				} else {					
					sortir = true;
				}
			}
				
			if (k < args.length) {
				dcmfile = args[k];
				k++;
			} else {
				helpMessage();
				System.exit(0);						
			}				

			if (k < args.length) {
				xmlfile = args[k];
			}			
			
			OutputStream outputStream;
			
			if (xmlfile == null){
				outputStream = System.out;
			} else 
				outputStream  = new FileOutputStream(xmlfile);
			
			// Create reader and source objects
			DicomFile dicomFile = new DicomFile(dcmfile);
			DataSetXML sxreader = new DataSetXML();
			sxreader.setWriteBinary(writeBinary);
			DSInputSource sis = new DSInputSource(dicomFile);			
			
			// Create SAX source and StreamResult for transform
			SAXSource source = new SAXSource(sxreader, sis);
			StreamResult result = new StreamResult(outputStream);

			// Create XSLT transformer
			TransformerFactory tf = TransformerFactory.newInstance();
			Transformer t;
			t = tf.newTransformer();
			// Do transform
			t.transform(source, result);
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
}