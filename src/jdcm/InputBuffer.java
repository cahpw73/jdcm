/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:51 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/InputBuffer.java,v $
 *
 *  CVS Revision:	$Revision: 1.6 $
 *  
 */

package jdcm;

import java.io.IOException;
import java.io.InputStream;

final class InputBuffer {
	private InputStream input;	
	int syntaxTransfer;
	int presContextID;
	int inPDU = 0;
	int inPDV = 0;
	int lengthPDU = 0;
	int lengthPDV = 0;
	int controlHeader  = 0x03;

	InputBuffer(InputStream input){
		this.input = input;
	}

	String readString(int length)  throws IOException{
		byte[] strBytes = new byte[length];
		read(strBytes);
		for (int k = 0;k< length;k++){
			if ((strBytes[k] < 0x20) || (strBytes[k] > 0x7f))
				strBytes[k] = (byte)0x20;	
		}
		return new String(strBytes);
	}

	int getSyntaxTransfer() {
		return syntaxTransfer;
	}

	public int read()  throws IOException{
		return input.read();
	}
	
	public int read(byte[] b)  throws IOException{
		return read(b,0,b.length);
	}
	
	public int read(byte[] b, int off, int len)throws IOException {
		int length = len;
		int offLocal = off;
		int delta;				
		while(len > 0){
			delta = input.read(b,offLocal,len);
			offLocal += delta;
			len -= delta;
		}
		return length;
	} 
	public int available() throws IOException {
		return input.available();
	}
	
	public void close() throws IOException {
		input.close();
	}
}