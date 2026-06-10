/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2006/03/08 18:15:13 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/MaximunLength.java,v $
 *
 *  CVS Revision:	$Revision: 1.7 $
 *  
 */

package jdcm;

import java.io.IOException;

final class MaximunLength {

	private int maximunLengthPeer;
	private int maximunLength;
	
	// SCP
	MaximunLength() {
		maximunLength = StaticProperties.MAXIMUN_LENGTH;
	}

	// SCU
	MaximunLength(int maximunLength) {
		this.maximunLength = maximunLength;
	}

	void readRQ(ReadBuffer readBuffer) throws IOException {
		readBuffer.read(); // reserved
		readBuffer.read2Int();
		maximunLengthPeer = readBuffer.read4Int(); //maxLength
		StaticProperties.MAXIMUN_LENGTH_PEER = maximunLengthPeer;	
	}

	void writeRPS(WriteBuffer writeBuffer) throws IOException{
		
		writeBuffer.write(0x51);
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(0x04); // length
		writeBuffer.write4Int(maximunLength); // Maximun Length
	}

	void writeRQ(WriteBuffer writeBuffer) throws IOException{
		writeBuffer.write(0x51);
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(0x04); // length
		writeBuffer.write4Int(maximunLength); // Maximun Length	
	}

	void readRPS(ReadBuffer readBuffer) throws IOException{
		readBuffer.read ();  //reserved
		readBuffer.read2Int ();	// length
		maximunLengthPeer = readBuffer.read4Int (); // maxLength
		StaticProperties.MAXIMUN_LENGTH_PEER = maximunLength;
	}

	int getMaximunLengthPeer(){
		return maximunLengthPeer;
	}

	int getLength(){
		return 8;
	}

	public String toString() {
		StringBuffer str = new StringBuffer();
		str.append ("Our Maximun Length                     ["+maximunLength+"]"+StaticProperties.ln);
		str.append ("Peer Maximun Length                    ["+maximunLengthPeer+"]");
		return str.toString();
		
	}
}