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

import java.io.IOException;
import java.util.HashMap;

import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSequence;
import jdcm.DicomSet;
import jdcm.StaticProperties;


public class Dcmconv extends HashMap<String,DCMCodec> {

	private static final long serialVersionUID = -1779423472157614060L;
	private DCMCodec imageCodec;

	void encode(DicomSet dicomSet,String fromST,String toST) throws IOException {
			byte[] raw = dicomSet.getElement(0x7FE0,0x0010).getValue();
			int height = dicomSet.getElement(0x0028,0x0010).getValueAsInt();
			int width = dicomSet.getElement(0x0028,0x0011).getValueAsInt();
			int bitsAllocated = dicomSet.getElement(0x0028,0x0100).getValueAsInt();
			int samplesPerPixel = dicomSet.getElement(0x0028,0x0002).getValueAsInt();

			int numFrames;
			DicomElement de = dicomSet.getElement(0x0028,0x0008);
			if (de != null){
				numFrames = de.getValueAsInt();	
			} else {
				numFrames = 1;
			}
						
			int bytesAllocated = bitsAllocated / 8; 
				
			DicomSequence nds = new DicomSequence(new byte[0]);
		
			int size = width*height*samplesPerPixel*bytesAllocated;
			int srcPos = 0;
			byte[] frameRaw = new byte[size];
			
			imageCodec.init(dicomSet,fromST,toST);
			for (int k = 0; k < numFrames; k++) {			
				System.arraycopy(raw,srcPos,frameRaw,0,size);
				srcPos += size; 	
				byte[] compressRaw = imageCodec.encode(frameRaw);						
				nds.addFragment(compressRaw);
			}
			
			String VR;
			if (bytesAllocated == 1){
				VR = "OB";
			} else { // bytesAllocated == 2
				VR = "OW";
			}
			DicomElement dicomElement = new DicomElement(0x7FE0,0x0010,VR,nds);
			dicomSet.setElement(dicomElement);
	}
	
	public void decode(DicomSet dicomSet,String fromST,String toST) throws IOException {
			DicomSequence ds = dicomSet.getElement(0x7FE0,0x0010).getSequence();
			int height = dicomSet.getElement(0x0028,0x0010).getValueAsInt();
			int width = dicomSet.getElement(0x0028,0x0011).getValueAsInt();
			int samplesPerPixel = dicomSet.getElement(0x0028,0x0002).getValueAsInt();
			int bitsAllocalted = dicomSet.getElement(0x0028,0x0100).getValueAsInt();
			int bytesAllocated = bitsAllocalted/8;

			int numFrames;
			DicomElement de = dicomSet.getElement(0x0028,0x0008);
			if (de != null){
				numFrames = de.getValueAsInt();	
			} else {
				numFrames = 1;
			} 

			int sizeFrame = height*width*samplesPerPixel*bytesAllocated;
			int size =  sizeFrame*numFrames;
		
			byte[] decompress = new byte[size];
			byte[] raw = null;
			byte[] decompressFrame = null;

			imageCodec.init(dicomSet,fromST,toST);		
			for (int k = 1; k < ds.size();k++) {
				raw = ds.getFragment(k);
				decompressFrame = imageCodec.decode(raw);
				System.arraycopy(decompressFrame,0,decompress,sizeFrame*(k-1),sizeFrame);
			}
			String VR = null;
			if (bytesAllocated == 1){
				VR = "OB";
			} else { // bytesPerSample == 2
				VR = "OW";
			}
			
			DicomElement dicomElement = new DicomElement(0x7FE0,0x0010,VR,decompress);
			dicomSet.setElement(dicomElement);
	}
	
			
	void compressRaw(DicomSet dicomSet,String fromST,String toST) throws IOException {
		imageCodec = (DCMCodec) get(toST); 
		if (imageCodec == null){
			throw new IOException("No encode registred for syntax transfer: ("+toST+")");
		}
		encode(dicomSet,fromST,toST);		
	}
	
	void uncompressRaw(DicomSet dicomSet,String fromST,String toST) throws IOException {		
		imageCodec = (DCMCodec) get(fromST);
		if (imageCodec == null){
			throw new IOException("No encode registred for syntax transfer: ("+toST+")");
		}		
		decode(dicomSet,fromST,toST);		
	}
	
	private boolean isUncompresedAndDeflated(String syntaxTransfer){
		if (StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT.equals(syntaxTransfer)) {
			return true;
		} else if (StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT.equals(syntaxTransfer)){
			return true;
		} else if (StaticProperties.TS_BIG_ENDIAN_EXPLICIT.equals(syntaxTransfer)){
			return true;
		} else if (StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT_DEFLATED.equals(syntaxTransfer)){
			return true;
		} else {
			return false;
		}
	}

	void convert(DicomSet dicomSet,String fromST,String toST)  throws IOException{
		
		if (fromST.equals(toST))
			return;
		

		if (isUncompresedAndDeflated(fromST) && isUncompresedAndDeflated(toST)) {
			;
		}else if (isUncompresedAndDeflated(fromST)){
			// Uncompressed -> compressed
			compressRaw(dicomSet,fromST,toST);
		}else if (isUncompresedAndDeflated(toST)) {
			//compressed --> uncompressed
			uncompressRaw(dicomSet,fromST,toST);
		} else {
			// compressed --> uncompressed and
			// Uncompressed -> compressed
			uncompressRaw(dicomSet,fromST,StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);				
			compressRaw(dicomSet,StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT,toST);				
		}
	}
	public static void helpMessage(){
		
		System.out.println("jdcm: dcmconv "+StaticProperties.IMPLEMENTATION_VERSION);
		System.out.println("");
		System.out.println("usage: dcmconv [options] dcmfile_in dcmfile_out");
		System.out.println("");
		System.out.println("parameters:");
		System.out.println("    dcmfile_in              DICOM input filename to be converted");
		System.out.println("    dcmfile_out             DICOM output file");
		System.out.println("");
		System.out.println("general options:");
		System.out.println("    --version               print version information and exit");
		System.out.println("    -v                      verbose mode, print processing details");
		System.out.println("output transfer syntax options:");
		System.out.println("    +t=                     write with same transfer syntax as input (default)");
		System.out.println("    +tELIT                  write with Explicit VR Little Endian");
		System.out.println("    +tEBIG                  write with Explicit VR Big Endian");
		System.out.println("    +tILIT                  write with Implicit VR Little Endian");
		System.out.println("    +tDEFL                  write with Deflated expl. VR Little Endian");
		System.out.println("    +tJPLY                  write with Baseline(1)");
		System.out.println("    +tJ2KI                  write with JPEG 2000 Image Compression (irreversible)");
		System.out.println("    +tJ2KR                  write with JPEG 2000 Image Compression (Reversible)");
		System.out.println("    +tJLSL                  write with JPEG-LS Lossless Image Compression");
		System.out.println("    +tJLSN                  write with JPEG-LS Lossy (Near-Lossless) Image Compression");
		System.out.println("    +tJPLL                  write with Lossless, hierar., first-order pred");

	}
	
	public static void main(String args[]) {
		String toST = null;
		String dcmfileIn = null;
		String dcmfileOut = null;
		
		CodecJPEG codecJPEG = new CodecJPEG(); 
		Dcmconv dcmConv = new Dcmconv();
		
		// JPEG 2000
		dcmConv.put(StaticProperties.TS_JPEG_2000,codecJPEG);
		dcmConv.put(StaticProperties.TS_JPEG_2000_LOSSLESS,codecJPEG);
			
		// JPEG LS
		dcmConv.put(StaticProperties.TS_JPEG_LS_LOSSLESS,codecJPEG);
		dcmConv.put(StaticProperties.TS_JPEG_LS_LOSSY,new CodecJPEG());
			
		// LOSSY
		dcmConv.put(StaticProperties.TS_JPEG_PROCESS_1,codecJPEG);
		dcmConv.put(StaticProperties.TS_JPEG_PROCESS_14,codecJPEG);
		dcmConv.put(StaticProperties.TS_JPEG_PROCESS_2_4,codecJPEG);
			
		// JPEG LOSSLESS
		dcmConv.put(StaticProperties.TS_JPEG_LOSSLESS,codecJPEG);

		//RLE
		dcmConv.put(StaticProperties.TS_RLE_LOSSLESS,new CodecRLE());
 
		try {
			int k = 0;
			boolean exit = false;

			while(!exit && k < args.length){
				if (args[k].equals("--version")) {
					System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
					System.exit(0);
				}else if (args[k].equals("-v")){					
					StaticProperties.VERBOSE = true;
					k++;
				} else if (args[k].equals("+tELIT")) {
					toST = StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT;
					k++;					
				} else if (args[k].equals("+tEBIG")) {
					toST = StaticProperties.TS_BIG_ENDIAN_EXPLICIT;
					k++;					
				} else if (args[k].equals("+tILIT")) {
					toST = StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT;
					k++;					
				} else if (args[k].equals("+tDEFL")) {
					toST = StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT_DEFLATED;
					k++;
				} else if (args[k].equals("+tJ2KI")) {				
					toST = StaticProperties.TS_JPEG_2000;
					k++;
				} else if (args[k].equals("+tJ2KR")) {
					toST = StaticProperties.TS_JPEG_2000_LOSSLESS;
					k++;
				} else if (args[k].equals("+tJLSL")){
					toST = StaticProperties.TS_JPEG_LS_LOSSLESS;
					k++;
				} else if (args[k].equals("+tJLSN")){
					toST = StaticProperties.TS_JPEG_LS_LOSSY;
					k++;
				} else if (args[k].equals("+tJPLL")){
					toST = StaticProperties.TS_JPEG_LOSSLESS;
					k++;					
				} else if (args[k].equals("+tJPLY")){
					toST = StaticProperties.TS_JPEG_PROCESS_1;
					k++;
				} else if (args[k].startsWith("+t=")){
					k++;
				} else if (args[k].startsWith("+t")){
					System.out.println("Unknown transfer syntax option: "+args[k]);
					helpMessage();	
					System.exit(0);		
				} else {
					exit = true;
				}
			}
				
			if (k < args.length) {
				dcmfileIn = args[k];
				k++;
			} else {
				helpMessage();
				System.exit(0);						
			}				
			
			if (k < args.length) {
				dcmfileOut = args[k];
			} else {
				helpMessage();
				System.exit(0);						
			}
				
			DicomFile dcmFile = new DicomFile(dcmfileIn);
			String fromST = dcmFile.getTransferSyntaxUID();			
			if (toST == null)
				toST = dcmFile.getTransferSyntaxUID();
			
			dcmConv.convert(dcmFile.getDicomSet(),fromST,toST);
			
			dcmFile.setTransferSyntaxUID(toST);
			dcmFile.write(dcmfileOut);
		} catch(Exception e) {
			e.printStackTrace();			
		}
	}
}