/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2006/03/08 18:15:13 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/TransferSyntax.java,v $
 *
 *  CVS Revision:	$Revision: 1.7 $
 *  
 */

package jdcm;

import java.io.IOException;

final class TransferSyntax {

	private String uid;
	private int length;

	TransferSyntax() {
	}

	TransferSyntax(String uid) {
		this.uid = uid;
		length = uid.length();		
	}

	boolean equals(String uid){
		return (this.uid == uid);
	}

	String getUID(){
		return uid.trim();
	}

	int getLength(){
		return length +4;
	}

	void readRQ(ReadBuffer readBuffer) throws IOException {
		if (readBuffer.read() == 0x40)
			readBuffer.read(); // reserved

		length = readBuffer.read2Int();
		uid = readBuffer.readString(length);				
	}

	void writeRQ(WriteBuffer writeBuffer)  throws IOException{
		writeBuffer.write(0x40);
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(length); // length
		writeBuffer.writeString(uid);	
	}

	void readRPS(ReadBuffer readBuffer) throws IOException{
		readBuffer.read (); // type
		readBuffer.read ();
		length = readBuffer.read2Int ();
		uid = readBuffer.readString (length);
	}

	void writeRPS(WriteBuffer writeBuffer)  throws IOException {
		writeBuffer.write(0x40);
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(length); // length
		writeBuffer.writeString(uid);	
	}

	public String toString() {
		return "TransferSyntax                          "+StaticProperties.getUIDDescription(uid)+StaticProperties.ln;
	}
}