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
import java.io.FileOutputStream;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;

import jdcm.DicomFile;
import jdcm.DicomSequence;
import jdcm.DicomSet;
import jdcm.StaticProperties;

public class Dcm2img{
	
	public static void helpMessage() {
		System.out.println("jdcm: dcm2img "+StaticProperties.IMPLEMENTATION_VERSION);
		System.out.println();
		System.out.println("usage: dcm2img [options] dcmfile-in imgfile-out");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    dcmfile-in              DICOM input filename to be converted");
		System.out.println("    imgfile-out             IMAGE output filename");
		System.out.println();
		System.out.println("general options:");
		System.out.println("    --version               print version information and exit");
		System.out.println("    -v                      verbose mode, print processing details");
	}
	
	static boolean isCompresedSyntaxTransfert(String syntaxTransfer){
		if (syntaxTransfer.equals(StaticProperties.TS_JPEG_PROCESS_1)) {
			return true;
		} if (syntaxTransfer.equals(StaticProperties.TS_JPEG_LOSSLESS)) {
			return true;
		} else {
			return false;
		}
	}
	
	public static void main(String args[]) {
		try {
			String imgfile = null, dcmfile = null;
			int k = 0;
			boolean sortir = false;
			

			while(!sortir && k < args.length){
				if (args[k].equals("--version")) {
					System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
					System.exit(0);
				}else if (args[k].equals("-v")){					
					StaticProperties.VERBOSE = true;
					k++;
				} else{					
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
				imgfile = args[k];
			} else {
				helpMessage();
				System.exit(0);
			}
			
			DicomFile dcmFile = new DicomFile(dcmfile);
			if (!isCompresedSyntaxTransfert(dcmFile.getTransferSyntaxUID())) {
				Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("dcm");
				ImageReader reader = (ImageReader)readers.next();	
				reader.setInput(new File(dcmfile), true);
			
				File f = new File(imgfile+".jpg");
				ImageIO.write(reader.read(0), "jpg", f);	
			} else {

				DicomSet ds = dcmFile.getDicomSet();
				DicomSequence dSeq = ds.getElement(0x7fe0,0x0010).getSequence();
				for (int i = 1; i < dSeq.size();i++){
					byte[] raw = dSeq.getFragment(i);
					FileOutputStream fos = new FileOutputStream(imgfile+i+".jpg");
					fos.write(raw);
					fos.close();
				}
				System.out.println();
			}
		} catch(Exception e){
			e.printStackTrace();
		}
	}
}