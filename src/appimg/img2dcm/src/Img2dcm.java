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

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.util.Iterator;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;

import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSequence;
import jdcm.DicomSet;
import jdcm.StaticProperties;
import jdcm.imageio.DCMMetadata;

public class Img2dcm{
	
	public Img2dcm() {
		
	}
	
	public void convertJPEG(BufferedImage image,String imgfile,String dcmfile,String metafile) throws Exception {
		
		int width = image.getWidth();
		int height = image.getHeight();
		int samplesPerPixel = image.getData().getNumBands();
		int bitsAllocalted = image.getSampleModel().getSampleSize(0);
		int bitsStored = bitsAllocalted;
		int highBit = bitsStored -1;
		 
		DicomSet dicomSet;
		if (metafile != null){ 	
		DCMMetadata metadata = new DCMMetadata(metafile);
			dicomSet = metadata.getDicomSet();
		} else {
			dicomSet = new DicomSet();
			
		}
		dicomSet.setElement(new DicomElement(0x0008,0x0018,"UI",StaticProperties.UIDGenerator()));
		dicomSet.setElement(new DicomElement(0x0008,0x0016,"UI",StaticProperties.SOPClass_SecondaryCaptureImageStorage));
		dicomSet.setElement(new DicomElement(0x0028,0x0002,"US",samplesPerPixel));	// Samples per pixel
		dicomSet.setElement(new DicomElement(0x0028,0x0010,"US",height));	// rows
		dicomSet.setElement(new DicomElement(0x0028,0x0011,"US",width));	// columns
				
		dicomSet.setElement(new DicomElement(0x0028,0x0100,"US",bitsAllocalted));	// Bits allocateds
		dicomSet.setElement(new DicomElement(0x0028,0x0101,"US",bitsStored));	// Bits stored
		dicomSet.setElement(new DicomElement(0x0028,0x0102,"US",highBit));	// High Bit
		dicomSet.setElement(new DicomElement(0x0028,0x0103,"US",0));	// Pixel representation 
		
		if (samplesPerPixel == 1){
			dicomSet.setElement(new DicomElement(0x0028,0x0004,"CS","MONOCHROME1"));	// Samples per pixel			
		} else if (samplesPerPixel == 3){
			dicomSet.setElement(new DicomElement(0x0028,0x0004,"CS","RGB"));	// Samples per pixel
			dicomSet.setElement(new DicomElement(0x0028,0x0006,"US",0));		// Planar configuration			
		}
 
		DicomFile dicomFile = new DicomFile(dicomSet);
		dicomFile.setTransferSyntaxUID(StaticProperties.TS_JPEG_PROCESS_1);
		
		FileInputStream fis = new FileInputStream(imgfile);
		int available = fis.available();
		byte[] raw = new byte[available];
		fis.read(raw);

		DicomSequence nds = new DicomSequence(new byte[] {0,0,0,0});
		nds.addFragment(raw);
		DicomElement dicomElement = new DicomElement(0x7FE0,0x0010,"SQ",nds);
		dicomSet.setElement(dicomElement);
		dicomFile.write(dcmfile);
	}
	
	
	public static void helpMessage() {
		System.out.println("jdcm: img2dcm "+StaticProperties.IMPLEMENTATION_VERSION);
		System.out.println();
		System.out.println("usage: img2dcm [options] imgfile-in dcmfile-out");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    imgfile-in              IMAGE (JPEG, BMP,...) filename to be converted");
		System.out.println("    dcmfile-out             DICOM output filename");
		System.out.println();
		System.out.println("general options:");
		System.out.println("    --version               print version information and exit");
		System.out.println("    -v                      verbose mode, print processing details");
		System.out.println();
		System.out.println("input options:");
		System.out.println("    +mf                     XML metafile to incorporate in DICOM file");
	}
		
	public static void main(String args[]) {
		String metafile = null;
		String imgfile = null;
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
				} if (args[k].equals("+mf")) {
					metafile = args[k+1]; 
					k += 2;
				} else{					
						sortir = true;
				}
			}
				
			if (k < args.length) {
				imgfile = args[k];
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

			DCMMetadata metadata = null;			
			if (metafile != null){
				metadata = new DCMMetadata(metafile);
			}
		 	
		 	File file = new File(imgfile);
			ImageInputStream iis = ImageIO.createImageInputStream(file);
			Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);			
			ImageReader ir = (ImageReader)readers.next();  
			
			if (ir.getFormatName().equals("jpeg")){
				Img2dcm img2dcm = new Img2dcm();
				BufferedImage bi = ImageIO.read(file);
				img2dcm.convertJPEG(bi,imgfile,dcmfile,metafile);
			} else {			
				BufferedImage bi = ImageIO.read(file);
				Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("dcm");
				ImageWriter writer = (ImageWriter)writers.next();
 
				File ios = new File(dcmfile);
				writer.setOutput(ios);
			
				writer.write(metadata,new IIOImage(bi,null,null),null);		
			}			
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
}