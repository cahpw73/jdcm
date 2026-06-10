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

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferShort;
import java.awt.image.DataBufferUShort;
import java.awt.image.PixelInterleavedSampleModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import jdcm.DicomElement;
import jdcm.DicomSet;
import jdcm.StaticProperties;


public class CodecJPEG implements DCMCodec{	
	private String toST;
	private int height;
	private int width;
	private int bitsStored;
	private int bitsAllocalted;
	private int samplesPerPixel;
	
	private DicomSet dicomSet;
	
	public CodecJPEG() {
	}

	private void setImageType(){
		DicomElement de = dicomSet.getElement(0x0008,0x0008);
		int size;
		if (de != null) {
			size = de.getVM();
			if (size < 2){
				size = 2;
			}
		} else
			size = 2;
			
		String[] val = new String[size];
		val[0] = "DERIVED";
		val[1] = "SECONDARY";
		
		if (size > 2) 
			val[2] = de.getValueAsString(2);
		if (size > 3)
			val[3] = de.getValueAsString(3);
				 

		de = new DicomElement(0x0008,0x0008,"CS",val);
		dicomSet.setElement(de); 		
	}
	
	public void init(DicomSet dicomSet,String fromST,String toST) throws IOException {	
		this.toST = toST;
		this.dicomSet = dicomSet;
		
		height = dicomSet.getElement(0x0028,0x0010).getValueAsInt();
		width = dicomSet.getElement(0x0028,0x0011).getValueAsInt();
		bitsStored = dicomSet.getElement(0x0028,0x0101).getValueAsInt();
		bitsAllocalted = dicomSet.getElement(0x0028,0x0100).getValueAsInt();
		samplesPerPixel = dicomSet.getElement(0x0028,0x0002).getValueAsInt();
		if (!(toST.equals(StaticProperties.TS_BIG_ENDIAN_EXPLICIT)
			  || toST.equals(StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT)
			  || toST.equals(StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT))){
			setImageType();
		}
	}
	
	public byte[] encode(byte[] frameRaw) throws IOException {
				
		if (bitsAllocalted != 8 && bitsAllocalted != 16){
			System.out.println("bitsAllocalted::  "+bitsAllocalted);
			return null;
		}
				
		
		byte[] compressRaw = null;
		if (samplesPerPixel == 1) {
			if (bitsStored > 8){
				// 16 Bits white
				compressRaw = compressMonocolor16bits(frameRaw,width,height);
			} else {
				compressRaw = compressMonocolor8bits(frameRaw,width,height);
			}			
		} else if(samplesPerPixel == 3) {
			int planarConfiguration = dicomSet.getElement(0x0028,0x0006).getValueAsInt();
			compressRaw = compressRGB24bits(frameRaw,width,height,planarConfiguration);
		} 

		return compressRaw;						
	}
	

	public byte[] decode(byte[] raw) throws IOException{
		byte[] decompressFrame = null;
		
		if (samplesPerPixel == 1) {
			decompressFrame = decompressMonocolor(raw);
		} else if(samplesPerPixel == 3) {
			decompressFrame = decompressRGB24bits(raw);
		} 
		return decompressFrame;				
	}
	
	public byte[] compressMonocolor8bits(byte[] raw,int width,int height)  throws IOException{
		BufferedImage buf = new BufferedImage(width,height,BufferedImage.TYPE_BYTE_GRAY); 
		int[] bandOffsets = { 0 };
		PixelInterleavedSampleModel sm;
		sm = new PixelInterleavedSampleModel(DataBuffer.TYPE_INT,width,height,1,1*width, bandOffsets);
		WritableRaster pattern = Raster.createWritableRaster(sm,new Point(0, 0));
		int[] bandValues = new int[1];
		
		//	   Set values for the pattern raster.
		for (int y = 0; y < pattern.getHeight(); y++) {
			for (int x = 0; x < pattern.getWidth(); x++) {
				bandValues[0] = raw[y*width+x];	
				pattern.setPixel(x, y, bandValues);
			}
		}	
		buf.setData(pattern);		
		return compress(buf);
	}	
	
	public byte[] compressMonocolor16bits(byte[] raw,int width,int height)  throws IOException{
		BufferedImage buf = new BufferedImage(width,height,BufferedImage.TYPE_USHORT_GRAY); 
		int[] bandOffsets = { 0 };		
		PixelInterleavedSampleModel sm;
		sm = new PixelInterleavedSampleModel(DataBuffer.TYPE_INT,width,height, 1, 1*width, bandOffsets);
		WritableRaster pattern = Raster.createWritableRaster(sm,new Point(0, 0));
		int[] bandValues = new int[1];
		
		for (int y = 0; y < pattern.getHeight(); y++) {
			for (int x = 0; x < pattern.getWidth(); x++) {
				bandValues[0] = raw[2*(y*width+x)+1];	
				pattern.setPixel(x, y, bandValues);
			}
		}
	
		buf.setData(pattern);
		return 	compress(buf);	
					
	}
	
	private byte[] compressRGB24bits(byte[] raw,int width,int height,int planarConfiguration) throws IOException {
		BufferedImage buf = new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB); 
		int[] bandOffsets = { 2, 1, 0 };		
		PixelInterleavedSampleModel sm;
		sm = new PixelInterleavedSampleModel(DataBuffer.TYPE_INT,width,height,3, 3*width, bandOffsets);	
		WritableRaster pattern = Raster.createWritableRaster(sm,new Point(0, 0));		
		int[] bandValues = new int[3];
		
		if (planarConfiguration == 1){
		// Planar 1
		int dim = width*height;
		for (int y = 0; y < pattern.getHeight(); y++) {
			for (int x = 0; x < pattern.getWidth(); x++) {
				bandValues[0] = raw[y*width+x];
				bandValues[1] = raw[y*width+x+dim];
				bandValues[2] = raw[y*width+x+dim*2];
				pattern.setPixel(x, y, bandValues);
			}
		}
		} else {

		for (int y = 0; y < pattern.getHeight(); y++) {
			for (int x = 0; x < pattern.getWidth(); x++) {
				bandValues[0] = raw[3*(y*width+x)];
				bandValues[1] = raw[3*(y*width+x)+1];
				bandValues[2] = raw[3*(y*width+x)+2];
				pattern.setPixel(x, y, bandValues);
			}
		}
		}	
		buf.setData(pattern);
		return compress(buf);
	}
	
	private byte[] compress(BufferedImage buf) throws IOException {
		File output = new File("output.tmp");
		ImageOutputStream ios = ImageIO.createImageOutputStream(output);
		
		Iterator<ImageWriter> writers;
		if (toST.equals(StaticProperties.TS_JPEG_2000) || toST.equals(StaticProperties.TS_JPEG_2000_LOSSLESS)){		
			writers = ImageIO.getImageWritersByFormatName("jpeg2000");
		} else {
			writers = ImageIO.getImageWritersByFormatName("jpeg");
		}
		
		ImageWriter writer = (ImageWriter)writers.next();
		ImageWriteParam param = writer.getDefaultWriteParam();
		param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
		
		if (toST.equals(StaticProperties.TS_JPEG_LOSSLESS)){
			param.setCompressionType("JPEG-LOSSLESS");		
		} else if (toST.equals(StaticProperties.TS_JPEG_PROCESS_2_4) || toST.equals(StaticProperties.TS_JPEG_PROCESS_1) || toST.equals(StaticProperties.TS_JPEG_PROCESS_14)){
			param.setCompressionType("JPEG");
		} else if (toST.equals(StaticProperties.TS_JPEG_LS_LOSSLESS) || toST.equals(StaticProperties.TS_JPEG_LS_LOSSY)) {
			param.setCompressionType("JPEG-LS");
		}
		
		writer.setOutput(ios);
		writer.write(null, new IIOImage(buf, null, null), param);
		
		FileInputStream fis  = new FileInputStream(output);
		int available = fis.available();
		byte[] b = new byte[available];
		fis.read(b);		
		return b;
	}
	public byte[] decompressMonocolor(byte[] raw) throws IOException {
		ByteArrayInputStream buf = new ByteArrayInputStream(raw);
		BufferedImage bi = ImageIO.read(buf);
		DataBuffer dataBuffer = bi.getData().getDataBuffer();
	
		byte[] data = null;
		if (dataBuffer instanceof DataBufferShort){
			//System.out.println("Short");
			short[] tmp = ((DataBufferShort)dataBuffer).getData();
			data = new byte[tmp.length*2];
			int pix;
			for (int k = 0; k< tmp.length; k++) {
			pix = tmp[k];
			int b1= pix & 0x000000ff;
			int b2= (pix >> 8)& 0x000000ff;
			data[2*k] =   (byte)b1;
			data[2*k+1] = (byte)b2;
			}	
		} else if (dataBuffer instanceof DataBufferUShort) {
			//System.out.println("UShort");
			short[] tmp = ((DataBufferUShort)dataBuffer).getData();
			data = new byte[tmp.length*2];
			int pix;
			for (int k = 0; k< tmp.length; k++) {
			pix = tmp[k];
			int b1= pix & 0x000000ff;
			int b2= (pix >> 8)& 0x000000ff;
			data[2*k] =   (byte)b1;
			data[2*k+1] = (byte)b2;
			}		
		} else if (dataBuffer instanceof DataBufferByte) {
			
			data = ((DataBufferByte)dataBuffer).getData();		
		} else {
			return null;
		}
		return data;
}
	
	private byte[] decompressRGB24bits(byte[] raw) throws IOException {
		ByteArrayInputStream buf = new ByteArrayInputStream(raw);	
		BufferedImage bi = ImageIO.read(buf);
		byte[] data = ((DataBufferByte)bi.getData().getDataBuffer()).getData();		
		return data;
	}
}