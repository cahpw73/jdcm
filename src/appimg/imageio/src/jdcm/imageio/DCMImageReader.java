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

import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.WritableRaster;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

import javax.imageio.IIOException;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.spi.ImageReaderSpi;

import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSet;


public class DCMImageReader extends ImageReader {

	private DCMMetadata metadata = null;
  	private int numImages = 1;

	private int dataType;  
  	private int samplePerPixel;
  	private String photometricInterpretation;
	private int rows;
	private int columns;
	private int bitsAllocated;
	//private int bitsStored;
	private int highBit;
	private int pixelRepresentation;
	private int planarConfiguration;
	private byte[] redLUT, greenLUT, blueLUT, alphaLUT;  	

	// Type color
	public static int TYPE_MONOCOLOR1 = 1;
	public static int TYPE_MONOCOLOR2 = 2;
	public static int TYPE_PALETTE_COLOR = 3;
	public static int TYPE_RGB = 4;
	
	private DicomFile dicomFile;
	private DicomSet dicomSet;

	public DCMImageReader(ImageReaderSpi originatingProvider) {
		super(originatingProvider);
	}
	
	private void checkIndex(int imageIndex) {
		readHeader();
		if(imageIndex >= numImages) 
			throw new IndexOutOfBoundsException("bad index");
	}

	public int getWidth(int imageIndex) throws IIOException {
		checkIndex(imageIndex);
		readHeader();
		return columns;
	}

	public int getHeight(int imageIndex) throws IIOException {
		checkIndex(imageIndex);
		readHeader();		
		return rows;
	}

	public IIOMetadata getStreamMetadata() throws IIOException {
		return null;
	}
	
	public int getNumImages(boolean allowSearch) throws IOException {
		readHeader();
		return numImages;	
	}

	public void resetStreamSettings() {
		dicomSet = null;
		metadata = null;
	}
	
	public void setInput(Object input, boolean seekForwardOnly, boolean ignoreMetadata) {
		super.setInput(input, seekForwardOnly, ignoreMetadata);
		if (input == null) {
			dicomFile = null;
			return; 
		}
		
		if (input instanceof File) {
			try {
				dicomFile = new DicomFile((File)input);
			} catch(IOException e){
				throw new IllegalArgumentException("Unable to read Dicom file");
			}
		} else {
			throw new IllegalArgumentException("Bad input");
		}
		resetStreamSettings();
	}

  	public void reset() {
  		super.reset ();
  		resetStreamSettings();
  	}

	// Get MetaData
	public IIOMetadata getImageMetadata(int imageIndex) throws IIOException {
		if (metadata != null) 
			return metadata;					
		readHeader();
		metadata = new DCMMetadata(dicomFile.getDicomSet());		
		return metadata;
	}
  		
	public Iterator<ImageTypeSpecifier> getImageTypes(int imageIndex) throws IIOException{
	    boolean isSigned;
		
		checkIndex(imageIndex);
		readHeader();				
		
		if(pixelRepresentation == 0)
			isSigned = false;
		else 
			isSigned = true;
		
		dataType = DataBuffer.TYPE_BYTE;
		
		ArrayList<ImageTypeSpecifier> l = new ArrayList<ImageTypeSpecifier>();
		
		if (photometricInterpretation.equalsIgnoreCase("RGB")) {
			// Band Offesets
			int[] bandOffsets = new int[samplePerPixel];			
			for(int i = 0; i < samplePerPixel; i++) {
				bandOffsets[i] = i;
			}
			// Sampel per pixel			
			if(samplePerPixel > 3) {
				l.add(ImageTypeSpecifier.createInterleaved(ColorSpace.getInstance(ColorSpace.CS_sRGB), bandOffsets, dataType, true, false));
      		} else {
				l.add(ImageTypeSpecifier.createInterleaved(ColorSpace.getInstance(ColorSpace.CS_sRGB), bandOffsets, dataType, false, false));
			}			
		} else if (photometricInterpretation.equalsIgnoreCase("PALETTE COLOR")) {
			l.add(ImageTypeSpecifier.createIndexed(redLUT, greenLUT, blueLUT, alphaLUT, 8, dataType));			
		} else if (photometricInterpretation.equalsIgnoreCase ("MONOCHROME2") || photometricInterpretation.equalsIgnoreCase ("MONOCHROME1") ) {      	
			l.add(ImageTypeSpecifier.createGrayscale(8, dataType, isSigned));      	
		} else {		
			l.add(ImageTypeSpecifier.createGrayscale(8, dataType, isSigned));			
		}
		 
		return l.iterator ();
	}
		
	public BufferedImage read(int imageIndex, ImageReadParam param) throws IIOException {
    	readHeader();
		int[] destinationBands = null;
		// Get values from the ImageReadParam, if any
		if (param != null) {
			destinationBands = param.getDestinationBands();
		}
		
		BufferedImage dst = null;		
		try {
			dst = getDestination(param, getImageTypes(0), columns, rows);
			checkReadParamBandSettings(param, samplePerPixel, dst.getSampleModel().getNumBands());

			int pixelsPerRow = columns;
      		
      		// bandsOffests
            int[]bandOffsets = new int[samplePerPixel];            
			for(int i = 0; i < samplePerPixel; i++){
				bandOffsets[i] = i;
			}
									
			WritableRaster imRas =  dst.getWritableTile(0, 0);

			if(destinationBands != null) {
				imRas = imRas.createWritableChild(0, 0, imRas.getWidth(), imRas.getHeight(), 0, 0, destinationBands);
      		}
			

					
			//
			byte[] byteData 	= (byte[]) dicomSet.getElement(0x7fe0,0x0010).getValue();			
			// fix update count of pixels read
			int size = pixelsPerRow * rows;
			int offset = size*imageIndex;

			if (bitsAllocated == 8){
				if (samplePerPixel == 1) {
					byte[] newByteData = new byte[size];					
					for (int k = 0; k < size; k++) {
						newByteData[k] = byteData[k+offset];							
					}
					imRas.setDataElements(0, 0, pixelsPerRow, rows, newByteData);
				} else if ((planarConfiguration == 1) && (samplePerPixel == 3)){
					byte[] newByteData = new byte[size*3];					
					for (int k = 0; k < size; k++) {
						newByteData[3*k] = byteData[offset+k];
						newByteData[3*k+1] = byteData[offset+size+k];
						newByteData[3*k+2] = byteData[offset+2*size+k];
					}
					imRas.setDataElements(0, 0, pixelsPerRow, rows, newByteData);
				} else if((planarConfiguration == 0) && (samplePerPixel == 3)){
					byte[] newByteData = new byte[size*3];
					
					for (int k = 0; k < size; k++) {
						newByteData[3*k] = byteData[offset+3*k];
						newByteData[3*k+1] = byteData[offset+3*k+1];
						newByteData[3*k+2] = byteData[offset+3*k+2];							
					}
					imRas.setDataElements(0, 0, pixelsPerRow, rows, newByteData);					
				}
			} else if (bitsAllocated == 16){
				int tmp1,tmp2;
				double ko = Math.pow(2,7-highBit);
				byte[] newByteData = new byte[size];
				for (int k = 0;  k < size ;k++) {
					tmp1 = byteData[offset+k*2] & 0xFF;
					tmp2 = byteData[offset+k*2+1];
					tmp2 <<= 8;
					tmp2 &= 0xFF00;
					newByteData[k] = (byte)((tmp1 | tmp2) * ko);					
				}
				imRas.setDataElements(0, 0, pixelsPerRow, rows, newByteData);
			} else {
				throw new IOException("Unable to handle "+bitsAllocated+" bits Allocated"); 
			}

		} catch(Exception e) {
			e.printStackTrace ();
		}
    	return dst;
	}
	
	private void readHeader() {
		if (dicomSet != null) 
			return;
	
		if(dicomFile == null) 
			throw new IllegalStateException("No input stream");

		dicomSet = dicomFile.getDicomSet();
		
		DicomElement de = dicomSet.getElement(0x0028,0x002);
		if (de == null)
			throw new IllegalStateException("No samples per pixel in dicom file");
		samplePerPixel = de.getValueAsInt();
		
		de = dicomSet.getElement(0x0028,0x004);
		if (de == null)
			throw new IllegalStateException("No photometric interpretation in dicom file");
		photometricInterpretation = de.getValueAsString().trim();
		
		de = dicomSet.getElement(0x0028,0x0010);
		if (de == null)
			throw new IllegalStateException("No rows in dicom file");
		rows = de.getValueAsInt();
		
		de = dicomSet.getElement(0x0028,0x0011);
		if (de == null)
			throw new IllegalStateException("No columns in dicom file");
		columns = de.getValueAsInt();
		
		de = dicomSet.getElement(0x0028,0x0100);
		if (de == null)
			throw new IllegalStateException("No bits allocated in dicom file");		
		bitsAllocated = de.getValueAsInt();
		
		//bitsStored = dicomSet.getElement(0x0028,0x0101).getValueAsInt();		
		
		de = dicomSet.getElement(0x0028,0x0102);
		if (de == null)
			throw new IllegalStateException("No high bit in dicom file");		
		highBit = de.getValueAsInt();
		
		de = dicomSet.getElement(0x0028,0x0103);
		if (de == null)
			throw new IllegalStateException("No bits allocated in dicom file");			
		pixelRepresentation = de.getValueAsInt();
			
		// 
		if (dicomSet.getElement(0x0028,0x0008) != null){
			numImages = dicomSet.getElement(0x0028,0x0008).getValueAsInt();
		}else{ 
			numImages = 1;
		}
		//
		
		if (samplePerPixel > 1)
			planarConfiguration = dicomSet.getElement(0x0028,0x0006).getValueAsInt();
		else 
			planarConfiguration = 0;
		
		if (photometricInterpretation.equalsIgnoreCase("PALETTE COLOR")){
			
			//	RED
			redLUT		= new byte[256];
			de = dicomSet.getElement(0x0028,0x1101);
			int redLUTsize = de.getValueAsInt(0);
			if(redLUTsize == 0) redLUTsize = 65536;
			int redLUToffset = de.getValueAsInt(1);
			// GREEN
			greenLUT 	= new byte[256];
			de = dicomSet.getElement(0x0028,0x1102);
			int greenLUTsize = de.getValueAsInt(0);
			if(greenLUTsize == 0) greenLUTsize = 65536;
			int greenLUToffset = de.getValueAsInt(1);
			// BLUE
			blueLUT 	= new byte[256];
			de =  dicomSet.getElement(0x0028,0x1103);
			int blueLUTsize = de.getValueAsInt(0);
			if(blueLUTsize == 0) blueLUTsize = 65536;
			int blueLUToffset = de.getValueAsInt(1);
			int lutSize = redLUTsize;
			if(lutSize > greenLUTsize) lutSize = greenLUTsize;
			if(lutSize > blueLUTsize) lutSize = blueLUTsize;
			byte[] data;
			
			// RED
			data = dicomSet.getElement(0x0028,0x1201).getValue(); 
			  for(int i = redLUToffset; i < lutSize; i++)
				redLUT[i] = (byte)(data[(i-redLUToffset)*2+1]);
			
			for(int i = lutSize; i < 255; i++) redLUT[i] = (byte)0;
			for(int i = 0; i < redLUToffset; i++) redLUT[i] = redLUT[0];
						
			// GREEN
			data = dicomSet.getElement(0x0028,0x1202).getValue(); 
			  for(int i = greenLUToffset; i < lutSize; i++)
			  	greenLUT[i] = (byte)(data[(i-greenLUToffset)*2+1]);
			
			for(int i = lutSize; i < 255; i++) greenLUT[i] = (byte)0;
			for(int i = 0; i < greenLUToffset; i++) greenLUT[i] = greenLUT[0];
			
			// BLUE
			data = dicomSet.getElement(0x0028,0x1203).getValue(); 
			  for(int i = blueLUToffset; i < lutSize; i++)
				blueLUT[i] = (byte)(data[(i-blueLUToffset)*2+1]);
			
			for(int i = lutSize; i < 255; i++) blueLUT[i] = (byte)0;
			for(int i = 0; i < blueLUToffset; i++) blueLUT[i] = blueLUT[0];
			
			
			// ALPHA
			alphaLUT = new byte[256];
			for (int i = 0; i < 256;i++) {
				alphaLUT[i] = (byte) 127;
			}
		}
 	}
}