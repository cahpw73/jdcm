/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:52 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/ReadMediaLittleEndian.java,v $
 *
 *  CVS Revision:	$Revision: 1.7 $
 *  
 */
 
package jdcm;

import java.io.IOException;

final class ReadMediaLittleEndian implements ReadBuffer {
	private InputBuffer input;
	private String syntaxTransfer;
	
	public ReadMediaLittleEndian(InputBuffer input,String syntaxTransfer){
		this.input = input;	
		this.syntaxTransfer = syntaxTransfer;
	}
	
	public byte[] readBytes(int length) throws IOException{
		byte[] bytes = new byte[length];
		input.read(bytes);
		return bytes;
	}

	public String readString(int length)  throws IOException{
		return input.readString(length);
	}

	public int read() throws IOException {
		return input.read();
	}

	public int read2Int()  throws IOException{
		int b1=input.read()&0x000000ff;
		int b2=input.read()&0x000000ff;
		return ((b2<<8) | b1);
	}
	
	public int read4Int()  throws IOException{
		int b1=input.read()&0x000000ff;
		int b2=input.read()&0x000000ff;
		int b3=input.read()&0x000000ff;
		int b4=input.read()&0x000000ff;		
		return ((b4<<24) | (b3<<16) | (b2<< 8) | b1);
	}
	
	public long read8Int() throws IOException{
		long b1=input.read();
		long b2=input.read();
		long b3=input.read();
		long b4=input.read();
		long b5=input.read();
		long b6=input.read();
		long b7=input.read();
		long b8=input.read();		
		return ((b8<< 56) | (b7<<48) | (b6<< 40) | (b5 << 32)| (b4<<24) | (b3<<16) | (b2<< 8) | b1);
	}	

	public boolean isLastPDV(){
		return false;
	}

	public int getPresContextID(){
		return 0;
	}
	
	public String getSyntaxTransfer() {
		return syntaxTransfer;
	}
	
	public boolean isCommand(){
		return false;
	}
	
	
	public int getRestePDV() {
		return input.inPDV;
	}

	public int available() throws IOException {
		return input.available();
	}

	public int getLengtPDV() {
		return 0;
	}		}