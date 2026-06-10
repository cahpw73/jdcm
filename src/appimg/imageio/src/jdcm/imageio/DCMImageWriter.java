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

import java.awt.Rectangle;
import javax.imageio.ImageWriter;
import javax.imageio.spi.ImageWriterSpi;
import javax.imageio.ImageWriteParam;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.IIOImage;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.IndexColorModel;
import java.io.File;
import java.io.IOException;

import jdcm.DicomFile;
import jdcm.DicomSet;
import jdcm.DicomElement;
import jdcm.StaticProperties;

public class DCMImageWriter extends ImageWriter {

	private DicomFile dicomFile;
	private DicomSet dicomSet;
	private File file;
	
	
	public DCMImageWriter(ImageWriterSpi originatingProvider) {
		super(originatingProvider);	
	}
	
	// Set Output
	public void setOutput(Object file) {
		super.setOutput (dicomFile);
		if (!(file instanceof File) || (file == null))
			throw new IllegalArgumentException("bad input");		
		this.file = (File)file;
	}
	
	public ImageWriteParam getDefaultWriterParam() {
		return new ImageWriteParam(getLocale());
	}
	
	public IIOMetadata getDefaultStreamMetadata(ImageWriteParam param) {
		return null;
	}
	
	public IIOMetadata getDefaultImageMetadata(ImageTypeSpecifier imageType, ImageWriteParam param) {
		return new DCMMetadata();
	}
	
	public IIOMetadata convertStreamMetadata(IIOMetadata inData,
											ImageWriteParam param) {
		return null;
	}
	
	public IIOMetadata convertImageMetadata(IIOMetadata inData,
											ImageTypeSpecifier imageType,
											ImageWriteParam param) {
		if (inData instanceof DCMMetadata) {
			return inData;
		} else {
			return null;
		} 
	}
	
	public void write (IIOMetadata streamMetadata,IIOImage image,ImageWriteParam param)  throws IOException {
		// Metadata
		DCMMetadata dcmMetaData = null;		
		if ((streamMetadata != null) && !(streamMetadata instanceof DCMMetadata)) {
			throw new IllegalArgumentException("streamMetadata != DcmImageMetadata" + this);
		}
		else if (streamMetadata == null) {
			dcmMetaData = DCMMetadata.getDefaultStreamMetadata(); //presently ignores dcmParam, just creates a dummy dataset
		}
		else {
			dcmMetaData = (DCMMetadata)streamMetadata;
		}
		dicomSet = dcmMetaData.getDicomSet();
		
		// get Rendered image
		BufferedImage bi = (BufferedImage) image.getRenderedImage();
		int dataType = bi.getType();
		
		// write as monocolor
		if ((dataType == BufferedImage.TYPE_BYTE_GRAY) || (dataType == BufferedImage.TYPE_USHORT_GRAY)){
			writeAsMonochrome(bi,dicomSet);
		// write as palette
		} else if ((bi.getColorModel() instanceof IndexColorModel)){
			writeAsPaletteColor(bi,dicomSet);
		// write as rgb
		} else {
			writeAsRGB(bi,dicomSet);
		}
		dicomFile = new DicomFile(dicomSet);
		dicomFile.setTransferSyntaxUID(StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		dicomFile.write(file.getAbsolutePath());
	}


	private void writeAsRGB(BufferedImage bi, DicomSet dicomSet) {
		
		Rectangle sourceRect = new Rectangle(bi.getWidth(), bi.getHeight());
		
		int width = sourceRect.width;
		int height = sourceRect.height;

		boolean signed = false;
		int bitsAllocd = 8;
		int bitsStored = 8;//forcing 8-bits per component!
		int highBit = 7;

		dicomSet.setElement(new DicomElement(0x0028,0x0010,"US",height));	// rows
		dicomSet.setElement(new DicomElement(0x0028,0x0011,"US",width));	// columns

		dicomSet.setElement(new DicomElement(0x0028,0x0002,"US",3));		//SamplesperPixel				
		dicomSet.setElement(new DicomElement(0x0028,0x0004,"CS","RGB"));	//PhotometricInterpretation
		dicomSet.setElement(new DicomElement(0x0028,0x0100,"US",bitsAllocd));		//BitsAllocated
				
		dicomSet.setElement(new DicomElement(0x0028,0x0101,"US",bitsStored));		//BitsStored			
		dicomSet.setElement(new DicomElement(0x0028,0x0102,"US",highBit));		//HighBit
				
		dicomSet.setElement(new DicomElement(0x0028,0x0103,"US",(signed) ? 1 : 0));		//PixelRepresentation
		dicomSet.setElement(new DicomElement(0x0028,0x0006,"US",0));		// Planar configuration
		 
		dicomSet.setElement(new DicomElement(0x0028,0x0034,"US",new int[]{1, 1}));
		

		 byte[] rgbOut = new byte[width * height * 3];
		 int[] pixels = bi.getRGB(sourceRect.x, sourceRect.y,
				 width, height,
				 (int[]) null, 0, width);
		 int ind = 0;

		 for (int i = 0; i < pixels.length; i++) {
			 rgbOut[ind++] = (byte) ((pixels[i] >> 16) & 0xff);
			 rgbOut[ind++] = (byte) ((pixels[i] >> 8) & 0xff);
			 rgbOut[ind++] = (byte) (pixels[i] & 0xff);
		 }
		DicomElement de = new DicomElement(0x7fe0,0x0010,"OB",rgbOut);
		dicomSet.setElement(de);
		
	}

	private void writeAsPaletteColor(BufferedImage bi, DicomSet dicomSet) {
		Rectangle sourceRect = new Rectangle(bi.getWidth(), bi.getHeight());

		//IllegalArgumentException thrown if sourceRect is empty
		if (sourceRect.isEmpty()) {
			throw new IllegalArgumentException("Source region is empty." + this);
		}

		ColorModel cm = bi.getColorModel();
		IndexColorModel icm;

		if (!(cm instanceof IndexColorModel)) {
			throw new IllegalArgumentException(
					"BufferedImage's ColorModel must be an IndexColorModel to represent"
					 + " as a \"PALETTE COLOR\" DICOM image");
		} else {
			icm = (IndexColorModel) cm;
		}

		//write palette
		final int maxPaletteSize = 65536;
		final int paletteSize = icm.getMapSize();
		final int paletteIndexSize = icm.getPixelSize();


		//sanity check on palette size
		if (paletteSize > maxPaletteSize) {
			throw new IllegalArgumentException(
					"BufferedImage contains a palette that is too large to be"
					 + " encoded as a DICOM Color LUT (" + paletteSize + ")");
		}

		//sanity check on pixel size (the index into palette)
		if (paletteIndexSize == 0 || paletteIndexSize > 16) {
			throw new UnsupportedOperationException("BufferedImages with a pixel size of "
					 + paletteIndexSize + " bits are not supported, only 1 to 16 bits are supported");
		}

		int width = sourceRect.width;
		int height = sourceRect.height;
		boolean signed = false;
		int bitsAllocd = (paletteIndexSize <= 8) ? 8 : 16;
		int bitsStored = bitsAllocd;
		int highBit = bitsStored - 1;


		dicomSet.setElement(new DicomElement(0x0028,0x0010,"US",height));	// rows
		dicomSet.setElement(new DicomElement(0x0028,0x0011,"US",width));	// columns
		dicomSet.setElement(new DicomElement(0x0028,0x0002,"US",1));		//SamplesperPixel				
		dicomSet.setElement(new DicomElement(0x0028,0x0004,"CS","PALETTE COLOR"));	//PhotometricInterpretation
		dicomSet.setElement(new DicomElement(0x0028,0x0100,"US",bitsAllocd));		//BitsAllocated				
		dicomSet.setElement(new DicomElement(0x0028,0x0101,"US",bitsStored));		//BitsStored			
		dicomSet.setElement(new DicomElement(0x0028,0x0102,"US",highBit));		//HighBit				
		dicomSet.setElement(new DicomElement(0x0028,0x0103,"US",(signed) ? 1 : 0));		//PixelRepresentation		 
		dicomSet.setElement(new DicomElement(0x0028,0x0034,"US",new int[]{1, 1}));

		//write palette descriptor
		byte[] rPalette;
		byte[] gPalette;
		byte[] bPalette;
		
		int[] descriptor = new int[3];
		descriptor[0] = (paletteSize == maxPaletteSize) ? 0 : paletteSize;
		descriptor[1] = 0; 
		descriptor[2] = 8;
		dicomSet.setElement(new DicomElement(0x0028,0x1101,"SS",descriptor));
		dicomSet.setElement(new DicomElement(0x0028,0x1102,"SS",descriptor));
		dicomSet.setElement(new DicomElement(0x0028,0x1103,"SS",descriptor));

		rPalette = new byte[paletteSize];
		gPalette = new byte[paletteSize];
		bPalette = new byte[paletteSize];


		icm.getReds(rPalette);
		icm.getGreens(gPalette);
		icm.getBlues(bPalette);

		// TODO something here
		dicomSet.setElement(new DicomElement(0x0028,0x1201,"OB",rPalette));
		dicomSet.setElement(new DicomElement(0x0028,0x1202,"OB",gPalette));
		dicomSet.setElement(new DicomElement(0x0028,0x1203,"OB",bPalette));
		
		//read pixels as int's, should be one sample per each pixel (palette index)
		int[] pixels = bi.getRaster().getPixels(sourceRect.x, sourceRect.y,
				width, height,
				(int[]) null);
		byte[] indOut;
		int ind = 0;
		//put pixeldata (must be OW if transfer syntax is Implicit VR/Little Endian)
		if (paletteIndexSize <= 8) {
			indOut = new byte[width * height];
			for (int i = 0; i < pixels.length; i++) {
				//indOut[i] = (byte) (pixels[(i % 2 == 0) ? i + 1 : i - 1] & 0xff);
				indOut[i] = (byte) (pixels[i] & 0xff);
			}
			dicomSet.setElement(new DicomElement(0x7fe0,0x0010,"OW",indOut));
			
		} else if (paletteIndexSize > 8 && paletteIndexSize <= 16) {
			indOut = new byte[width * height * 2];
			for (int i = 0; i < pixels.length; i++) {
				indOut[ind++] = (byte) ((pixels[i] >> 8) & 0xff);
				indOut[ind++] = (byte) (pixels[i] & 0xff);
			}
			dicomSet.setElement(new DicomElement(0x7fe0,0x0010,"OW",indOut));
		}

	}

	private void writeAsMonochrome(BufferedImage bi, DicomSet dicomSet) {
		
		Rectangle sourceRect = new Rectangle(bi.getWidth(), bi.getHeight());
		
		//IllegalArgumentException thrown if sourceRect is empty
		if (sourceRect.isEmpty()) {
			throw new IllegalArgumentException("Source region is empty." + this);
		}

		int dataType = bi.getType();
		int width = sourceRect.width;
		int height = sourceRect.height;
		boolean signed = false;
		int bitsAllocated = (dataType == BufferedImage.TYPE_BYTE_GRAY) ? 8 : 16;
		int bitsStored = bitsAllocated;
		int highBit = bitsStored - 1;

		dicomSet.setElement(new DicomElement(0x0028,0x0010,"US",height));	// rows
		dicomSet.setElement(new DicomElement(0x0028,0x0011,"US",width));	// columns		
		dicomSet.setElement(new DicomElement(0x0028,0x0002,"US",1));	// Samples per pixel
		dicomSet.setElement(new DicomElement(0x0028,0x0004,"CS","MONOCHROME2"));	// Samples per pixel
		dicomSet.setElement(new DicomElement(0x0028,0x0100,"US",bitsAllocated));	// Bits allocateds
		dicomSet.setElement(new DicomElement(0x0028,0x0101,"US",bitsStored));	// Bits stored
		dicomSet.setElement(new DicomElement(0x0028,0x0102,"US",highBit));	// High Bit
		dicomSet.setElement(new DicomElement(0x0028,0x0103,"US", (signed) ? 1 : 0));	// Pixel representation 
		dicomSet.setElement(new DicomElement(0x0028,0x0034,"US",new int[]{1, 1}));


		int max;// Type 1C, if vertical/horizontal != 1
		int min;// Type 1C, if vertical/horizontal != 1

		int value;
		int[] pixels = bi.getRaster().getPixels(sourceRect.x, sourceRect.y,width, height,(int[]) null);

		//find min/max
		min = max = pixels[0];
		for (int i = 1; i < pixels.length; i++) {
			value = pixels[i];
			if (value > max) {
				max = value;
			} else if (value < min) {
				min = value;
			}
		}

		//write pixels to byte buffer
		byte[] out;

		if (bitsAllocated == 8) {
			out = new byte[pixels.length];
			for (int i = 1; i < pixels.length-1; i++) {
				out[i] = (byte) (pixels[(i % 2 == 0) ? i + 1 : i - 1] & 0xff);
			}
		} else {//bitsAllocated == 16
			out = new byte[pixels.length * 2];
			for (int i = 1; i < pixels.length; ) {
				out[i++] = (byte) ((pixels[i] >> 8) & 0xff);
				out[i++] = (byte) (pixels[i] & 0xff);
			}
		}

		//set min/max pixel values
		dicomSet.setElement(new DicomElement(0x0028,0x0106,"SS",min));
		dicomSet.setElement(new DicomElement(0x0028,0x0107,"SS",max));

		float rs = 1;
		float ri = 0;

		dicomSet.setElement(new DicomElement(0x0028,0x1052,"DS",Float.toString(ri)));// Type 1C; ModalityLUTSequence is not present
		dicomSet.setElement(new DicomElement(0x0028,0x1053,"DS",Float.toString(rs)));// Type 1C; ModalityLUTSequence is not present
		dicomSet.setElement(new DicomElement(0x0028,0x1054,"LO","PIXELVALUE"));
		
		String[] wc = {Float.toString((rs * (max + min)) / 2 + ri)};
		dicomSet.setElement(new DicomElement(0x0028,0x1050,"DS",wc));
		String[] ww = {Float.toString((rs * (max - min)) / 2)};
		dicomSet.setElement(new DicomElement(0x0028,0x1051,"DS",ww));

		DicomElement de = new DicomElement(0x7fe0,0x0010,"OB",out);
		dicomSet.setElement(de);

	}
}