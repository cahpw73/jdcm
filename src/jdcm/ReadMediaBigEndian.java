/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:51 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/ReadMediaBigEndian.java,v $
 *
 *  CVS Revision:	$Revision: 1.7 $
 *  
 */
 
package jdcm;

import java.io.IOException;

final class ReadMediaBigEndian implements ReadBuffer {
	
	private InputBuffer input;
	private String syntaxTransfer;
	
	public ReadMediaBigEndian(InputBuffer input,String syntaxTransfer){
		this.input = input;	
		this.syntaxTransfer = syntaxTransfer;
	}
	
	public byte[] readBytes(int length)  throws IOException{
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
	
	public int read2Int() throws IOException{
		int b1=input.read()&0x000000ff;
		int b2=input.read()&0x000000ff;
		return ((b1<<8) | b2);
	}
	
	public int read4Int() throws IOException{
		int b1=input.read()&0x000000ff;
		int b2=input.read()&0x000000ff;
		int b3=input.read()&0x000000ff;
		int b4=input.read()&0x000000ff;		
		return ((b1<<24) | (b2<<16) | (b3<< 8) | b4)& 0xffffffff;
	}
	
	public long read8Int() throws IOException{
		long b1=input.read()&0x000000ff;
		long b2=input.read()&0x000000ff;
		long b3=input.read()&0x000000ff;
		long b4=input.read()&0x000000ff;
		long b5=input.read()&0x000000ff;
		long b6=input.read()&0x000000ff;
		long b7=input.read()&0x000000ff;
		long b8=input.read()&0x000000ff;		
		return ((b1<< 56) | (b2<<48) | (b3<< 40) | (b4 << 32)| (b5<<24) | (b6<<16) | (b7<< 8) | b8);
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
	}	
}