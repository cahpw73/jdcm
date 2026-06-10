/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:51 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/OutputBuffer.java,v $
 *
 *  CVS Revision:	$Revision: 1.4 $
 *  
 */

package jdcm;

import java.io.IOException;
import java.io.OutputStream;

final class OutputBuffer  {	
	private OutputStream output;
	int presContextID;
	int inPDU = 0;
	int inPDV = 0;
	int PDULength = 0;
	int PDVLength = 0;
	int controlHeader  = 0x03;
	long dicomSetLength;

	OutputBuffer(OutputStream output){
		this.output = output;
	}

	public void write(int value) throws IOException{
		output.write(value);
	}
		
	void writeBytes(String value) throws IOException{
		output.write(value.getBytes()); 
	}
	
	public void write(byte[] value) throws IOException{
		output.write(value,0,value.length);
	}

	public void write(byte[] b, int off, int len)  throws IOException{
		output.write(b,off,len);
	}
	
	public void close() throws IOException {
		output.close();
	}
}