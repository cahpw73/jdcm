/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:52 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/WriteMediaBigEndian.java,v $
 *
 *  CVS Revision:	$Revision: 1.5 $
 *  
 */

package jdcm;

import java.io.IOException;

class WriteMediaBigEndian implements WriteBuffer {

	private OutputBuffer output;
	private String syntaxTransfer;	

	public WriteMediaBigEndian(OutputBuffer output,String syntaxTransfer){
		this.output = output;
		this.syntaxTransfer = syntaxTransfer;
	}

	public void writeBytes(byte[] value) throws IOException{
		output.write(value);
	}
	
	public void writeBytes(byte[] value,int off,int len) throws IOException{
		output.write(value,off,len);
	}
	
	public void writeBytes(int value,int len) throws IOException{
		byte[] by = new byte[len];
		for (int k = 0;k< len; k++)
			by[k] = (byte)value;
		writeBytes(by);
	}

	public void writeString(String value)  throws IOException{
		output.write(value.getBytes());
			
	}

	public void write(int value) throws IOException {
		output.write(value);
	}

	public void write2Int(int value)  throws IOException{
		int b1=value & 0x000000ff;
		int b2=(value >> 8) & 0x000000ff;
		output.write(b2);
		output.write(b1);
	}

	public void write4Int(int value)  throws IOException{
		int b1 =value & 0x000000ff;
		int b2 =(value >> 8) & 0x000000ff;
		int b3 =(value >> 16) & 0x000000ff;
		int b4 =(value >> 24) & 0x000000ff;
		output.write(b4);
		output.write(b3);
		output.write(b2);
		output.write(b1);
	}

	public void write8Int(long value)  throws IOException{
		int b1 = (int)value & 0x000000ff;
		int b2 = (int)(value >> 8) & 0x000000ff;
		int b3 = (int)(value >> 16) & 0x000000ff;
		int b4 = (int)(value >> 24) & 0x000000ff;
		int b5 = (int)(value >> 32) & 0x000000ff;
		int b6 = (int)(value >> 40) & 0x000000ff;
		int b7 = (int)(value >> 48) & 0x000000ff;
		int b8 = (int)(value >> 56) & 0x000000ff;

		output.write(b8);
		output.write(b7);
		output.write(b6);
		output.write(b5);		
		output.write(b4);
		output.write(b3);
		output.write(b2);
		output.write(b1);		
	}

	public void setDicomSetLength(long dicomSetLength){
	}

	public void setPresContextID(int presContextID){	
	}

	public String getSyntaxTransfer() {
		return syntaxTransfer;
	}

	public void setCommand(boolean command){
	}

	public void setLast(boolean last){
	}
}