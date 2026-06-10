/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/03/28 14:11:18 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/CompressDeflate.java,v $
 *
 *  CVS Revision:	$Revision: 1.4 $
 *  
 */
package jdcm;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import java.util.ArrayList;
import java.util.zip.DataFormatException;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

final class CompressDeflate{
	
	CompressDeflate() {		
	}

	InputBuffer inflate(DicomSet dicomSet,ReadBuffer input) throws IOException {
		ArrayList<byte[]> aList = new ArrayList<byte[]>();
		int length = 0;
		boolean isLastPDV 	= false;
		int restePDV;
		byte[] raw;

		do {
			raw = input.readBytes(1);
			aList.add(raw);
			length += raw.length;
			isLastPDV	= input.isLastPDV();
			restePDV	= input.getRestePDV();
			raw = input.readBytes(restePDV);
			aList.add(raw);
			length += raw.length;
			
		} while(!isLastPDV);
				
		byte[] dest = new byte[length+2];
		dest[0] = (byte)0x78;
		dest[1] = (byte)0x9C;
		int pos = 2;		 
		for (int k = 0; k< aList.size();k++) {
			raw = aList.get(k);
			System.arraycopy(raw,0,dest,pos,raw.length);
			pos += raw.length;
		}

		InputStream inputStream = new ByteArrayInputStream(dest); 	
		InflaterInputStream inflaterStream = new InflaterInputStream(inputStream) ;
		inputStream.close();
		InputBuffer inputBuffer = new InputBuffer(inflaterStream);
		return inputBuffer; 
	
	}
	InputBuffer inflate(DicomSet dicomSet,ReadBuffer input,boolean diff) throws IOException {
		try {
			int length = input.available();
			byte[] dest = new byte[length+2];
			dest[0] = (byte)0x78;
			dest[1] = (byte)0x9C;
			
			byte[] src = input.readBytes(length);
			System.arraycopy(src,0,dest,2,length);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();		
			int effec;
			Inflater de = new Inflater();
			de.setInput(dest);
			byte[] raw = new byte[1000];
		
			do{
				effec = de.inflate(raw);
				baos.write(raw,0,effec);
			}while(effec != 0);	

			byte[] result = baos.toByteArray();
			InputStream inputStream = new ByteArrayInputStream(result);
			InputBuffer inputBuffer = new InputBuffer(inputStream);		
			return inputBuffer; 
		} catch(DataFormatException e){
			e.printStackTrace();
			throw new IOException(e.getMessage());
		}
	}
		
	byte[] deflate (byte[] raw) throws IOException{
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		DeflaterOutputStream dos = new DeflaterOutputStream(baos); 
		dos.write(raw);
		dos.finish();
		byte[] comp = baos.toByteArray();
		dos.close();
		baos.close();
		return comp;
	}
	
	
	byte[] deflate(DicomSet dicomSet) throws IOException {		
		ByteArrayOutputStream baos = new ByteArrayOutputStream(); 
		OutputBuffer outputBuffer = new OutputBuffer(baos);
		WriteBuffer output = new WriteMediaLittleEndian(outputBuffer,StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);
		dicomSet.write(output);

		byte[] compressRaw = deflate(baos.toByteArray());
		
		baos.close();
		return compressRaw;		
	}
}