/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/03/28 14:11:19 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/ReadPDataLittleEndian.java,v $
 *
 *  CVS Revision:	$Revision: 1.11 $
 *  
 */

package jdcm;

import java.io.IOException;

final class ReadPDataLittleEndian implements ReadBuffer {
	private InputBuffer input;
	private String syntaxTransfer;
	private int off; 
	private byte b[];
	private boolean isEncapsulated;

	ReadPDataLittleEndian(InputBuffer input,String syntaxTransfer){
		this.input = input;
		this.syntaxTransfer = syntaxTransfer;	
		isEncapsulated = StaticProperties.isEncapsulated(syntaxTransfer);						
	}

	public byte[] readBytes(int length)  throws IOException{
		b = new byte[length];
		off =0;
		auxi(length);
		return b;
	}

	private void auxi(int length)  throws IOException{
		if (length <= 0)
			return;
		if (input.inPDU == 0) 
			readPDUHead();
		if (input.inPDV == 0)				
			readPDVHead();	

		if (length <= input.inPDV) {
			input.inPDV -= length;
			input.inPDU -= length;
			input.read(b,off,length);
			off += length;
			length = 0; 
		} else {			
			int auxu = input.inPDV;
			input.inPDU -= input.inPDV;
			input.read(b,off,input.inPDV);
			off += input.inPDV;
			input.inPDV = 0;				
			length -= auxu;
			auxi(length);
		}
	}


	public String readString(int length)  throws IOException{
		byte[] b = new byte[length];
		for (int k = 0;k < length;k++) {
			b[k] = (byte) read();
		}

		return new String(b);
	}

	public int read2Int() throws IOException{
		int b1=read();
		int b2=read();
		return ((b2<<8) | b1);
	}

	public int read4Int() throws IOException{
		int b1=read();
		int b2=read();
		int b3=read();
		int b4=read();		
		return ((b4<<24) | (b3<<16) | (b2<< 8) | b1);
	}

	public long read8Int() throws IOException{
		long b1=read();
		long b2=read();
		long b3=read();
		long b4=read();
		long b5=read();
		long b6=read();
		long b7=read();
		long b8=read();		
		return ((b8<< 56) | (b7<<48) | (b6<< 40) | (b5 << 32)| (b4<<24) | (b3<<16) | (b2<< 8) | b1);
	}	

	public int read() throws IOException{
		if (input.inPDU == 0)	readPDUHead();
		if (input.inPDV == 0)		readPDVHead();
		input.inPDU--;
		input.inPDV--;		
		return input.read();
	}

	public void readPDUHead() throws IOException{
		int head = input.read();// le PDU type es deja lu au debut

		if (head == 0x04) 
			input.read(); // reserved

		int b1=input.read();
		int b2=input.read();
		int b3=input.read();
		int b4=input.read();		

		input.lengthPDU =  ((b1<<24) | (b2<<16) | (b3<< 8) | b4);
		input.inPDU = input.lengthPDU;
	}

	public void readPDVHead() throws IOException{
		int b1=input.read();
		int b2=input.read();
		int b3=input.read();
		int b4=input.read();		

		input.lengthPDV =  ((b1<<24) | (b2<<16) | (b3<< 8) | b4);		

		input.presContextID = input.read(); // Pres Context ID
		input.controlHeader = input.read(); // message Control Header
		input.inPDV = input.lengthPDV -2;
		input.inPDU -= 6;
		if (StaticProperties.VERBOSE)
			StaticProperties.out.print("-");
	}

	public boolean isEncapsulated(){
		return 	isEncapsulated;	
	}

	public int getPresContextID(){
		return input.presContextID;
	}

	public String getSyntaxTransfer(){
		return syntaxTransfer;
	}


	public boolean isCommand(){
		return ((input.controlHeader & 0x01) == 0x01);
	}

	public boolean isLastPDV(){
		return ((input.controlHeader & 0x02) == 0x02);
	}

	public int getRestePDV() {
		return input.inPDV;
	}
	public int available() throws IOException {
		return input.available();
	}	
	
	public int getLengtPDV(){
		return input.lengthPDV;
	}
	
	public String toString() {
		String str = " dump PDVHead"+StaticProperties.ln;
		str += "input.inPDV "+input.inPDV+StaticProperties.ln;
		if (isLastPDV()) {
			str += "is Last PDV";
		} else {
			str += "is not Last PDV";
		}
		return str;
	}
}