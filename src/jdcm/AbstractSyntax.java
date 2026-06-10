/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2006/03/08 18:15:11 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/AbstractSyntax.java,v $
 *
 *  CVS Revision:	$Revision: 1.7 $
 *  
 */

package jdcm;

import java.io.IOException;

final class AbstractSyntax {

	private String uid;
	private int length;

	AbstractSyntax() {
	}

	AbstractSyntax(String uid) {
		this.uid = uid;
		length = uid.length();
	}

	String getUID(){
		return uid.trim();
	}

	void writeRQ(WriteBuffer writeBuffer) throws IOException{
		writeBuffer.write(0x30);
		writeBuffer.write(0x00);
		writeBuffer.write2Int(length);
		writeBuffer.writeString(uid);		
	}

	void readRQ(ReadBuffer readBuffer)  throws IOException {
		readBuffer.read(); // reserved
		length = readBuffer.read2Int();
		uid = readBuffer.readString(length);	
	}

	int getLength(){
		return length + 4;
	}

	public String toString() {
		return "AbstractSyntax	                        "+StaticProperties.getUIDDescription(uid)+StaticProperties.ln;
	}
}