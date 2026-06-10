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
 
import java.io.File;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import jdcm.DicomFile;
import jdcm.StaticProperties;
import org.xml.sax.helpers.DefaultHandler;


public class Xml2dcm  extends DefaultHandler{

	public Xml2dcm() {
	}
	
	public static void helpMessage(){
		System.out.println("jdcm: xml2dcm "+StaticProperties.IMPLEMENTATION_VERSION);
		System.out.println();
		System.out.println("usage: xml2dcm [options] xmlfile-in dcmfile-out");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    xmlfile-in              XML input filename to be converted");
		System.out.println("    dcmfile-out             DICOM output filename");
		System.out.println();
		System.out.println("general options:");
		System.out.println("    --version               print version information and exit");
		System.out.println("    -v                      verbose mode, print processing details");		
	}
	
	public static void main(String args[]) {
		String xmlfile = null;
		String dcmfile = null;
		
		try {
			int k = 0;
			boolean sortir = false;

			while(!sortir && k < args.length){
				if (args[k].equals("--version")) {
					System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
					System.exit(0);
				}if (args[k].equals("-v")){					
					StaticProperties.VERBOSE = true;
					k++;
				} else{					
					sortir = true;
				}
			}
				
			if (k < args.length) {
				xmlfile = args[k];
				k++;
			} else {
				helpMessage();
				System.exit(0);						
			}				

			if (k < args.length) {
				dcmfile = args[k];
			} else {
				helpMessage();
				System.exit(0);						
			}		
			
			// Use an instance of ourselves as the SAX event handler	
			XMLDataSet handler = new XMLDataSet();
			  
			// Use the default (non-validating) parser	
			SAXParserFactory factory = SAXParserFactory.newInstance();
			
			//Parse the input 	
			SAXParser saxParser = factory.newSAXParser();	
			saxParser.parse(new File(xmlfile), handler );
			
			DicomFile dicomFile = handler.getDicomFile();			
			dicomFile.write(dcmfile);
					
		} catch(Exception e) {
			e.printStackTrace();			
		}
	}
}