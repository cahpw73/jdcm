/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/03/28 14:11:19 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/WritePDataBigEndian.java,v $
 *
 *  CVS Revision:	$Revision: 1.8 $
 *  
 */

package jdcm;

import java.io.IOException;

class WritePDataBigEndian implements WriteBuffer {
	private OutputBuffer output;
	private String syntaxTransfer;	
	private boolean isEncapsulated;

	public WritePDataBigEndian(OutputBuffer output,String syntaxTransfer){
		this.output = output;
		this.syntaxTransfer = syntaxTransfer;
		isEncapsulated = StaticProperties.isEncapsulated(syntaxTransfer);		
		output.inPDU = 0;
		output.inPDV = 0;
	}

	public void write(int value) throws IOException{
		if (output.inPDU == 0) writePDUHead();
		if (output.inPDV == 0) writePDVHead();
		output.inPDU--;
		output.inPDV--;
		output.write(value);
	}

	public void writeBytes(byte[] value) throws IOException{
		writeBytes(value,0,value.length); 
	}

	public void writeBytes(byte[] value,int off,int length) throws IOException{		
		do {
			if (output.inPDU == 0) writePDUHead();
			if (output.inPDV == 0) writePDVHead();
			
			int delta;			
			if(length > output.inPDV) {
				delta =  output.inPDV;
			} else{
				delta = length;
			}			 
			output.write(value,off,delta);
			off += delta;				
			length -= delta;
			output.inPDU -= delta;
			output.inPDV -= delta;
		} while(length > 0);
	}
	
	public void writeString(String value) throws IOException{
		writeBytes(value.getBytes());
	}

	public void writeBytes(int value,int len) throws IOException{		
		byte[] by = new byte[len];
		for (int k = 0;k< len; k++)
			by[k] = (byte)value;
		writeBytes(by);		
	}

	public void write2Int(int value) throws IOException{
		int b1=value & 0x000000ff;
		int b2=(value >> 8) & 0x000000ff;
		write(b2);
		write(b1);
	}

	public void write4Int(int value) throws IOException{
		int b1=value & 0x000000ff;
		int b2=(value >> 8) & 0x000000ff;
		int b3=(value >> 16) & 0x000000ff;
		int b4=(value >> 24) & 0x000000ff;

		write(b4);
		write(b3);
		write(b2);
		write(b1);
	}

	public void write8Int(long value) throws IOException{
		int b1=(int) value & 0x000000ff;
		int b2=(int) (value >> 8) & 0x000000ff;
		int b3=(int) (value >> 16) & 0x000000ff;
		int b4=(int) (value >> 24) & 0x000000ff;
		int b5=(int) (value >> 32)& 0x000000ff;
		int b6=(int) (value >> 40) & 0x000000ff;
		int b7=(int) (value >> 48) & 0x000000ff;
		int b8=(int) (value >> 56) & 0x000000ff;

		write(b8);
		write(b7);
		write(b6);
		write(b5);
		write(b4);
		write(b3);
		write(b2);
		write(b1);		
	}

	private void writePDUHead() throws IOException{
		if (output.dicomSetLength + 12 > StaticProperties.MAXIMUN_LENGTH_PEER){
			output.PDULength = StaticProperties.MAXIMUN_LENGTH_PEER-6;
			output.PDVLength =  StaticProperties.MAXIMUN_LENGTH_PEER-10;			
			output.dicomSetLength = output.dicomSetLength - StaticProperties.MAXIMUN_LENGTH_PEER+12;
			setLast(false);		
		} else {
			output.PDULength = (int) output.dicomSetLength+6;
			output.PDVLength =  (int) output.dicomSetLength+2;
			setLast(true);		
		}

		output.write(0x04);
		output.write(0x00);
		int b1=output.PDULength & 0x000000ff;
		int b2=(output.PDULength >> 8) & 0x000000ff;
		int b3 =(output.PDULength >> 16) & 0x000000ff;
		int b4 =(output.PDULength >> 24) & 0x000000ff;

		output.write(b4);
		output.write(b3);
		output.write(b2);
		output.write(b1);
		
		output.inPDU = output.PDULength;
		writePDVHead();
	}

	private void writePDVHead() throws IOException{
		int b1 =	output.PDVLength & 0x000000ff;
		int b2 =	(output.PDVLength >> 8) & 0x000000ff;
		int b3 = 	(output.PDVLength >> 16) & 0x000000ff;
		int b4 =	(output.PDVLength >> 24) & 0x000000ff;

		output.write(b4);
		output.write(b3);
		output.write(b2);
		output.write(b1);
		
		output.write(output.presContextID);  // Presntation Context	
		output.write(output.controlHeader); // Control header
		output.inPDV = output.PDVLength -2;
		output.inPDU -= 6;
		if (StaticProperties.VERBOSE)
			StaticProperties.out.print("-");
	}	

	public boolean isEncapsulated(){
		return 	isEncapsulated;	
	}

	public void setDicomSetLength(long dicomSetLength){	
		output.dicomSetLength = dicomSetLength;
	}

	

	public void setPresContextID(int presContextID){
		output.presContextID = presContextID;
	}

	public String getSyntaxTransfer() {
		return syntaxTransfer;
	}

	public void setCommand(boolean command){
		if (command) 
			output.controlHeader |= 0x01;
		else 
			output.controlHeader &= 0x02;
	}

	public void setLast(boolean last){

		if (last) 
			output.controlHeader |= 0x02;
		else 
			output.controlHeader &= 0x01;
	}
}