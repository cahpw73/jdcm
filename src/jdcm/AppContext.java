/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:51 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/AppContext.java,v $
 *
 *  CVS Revision:	$Revision: 1.6 $
 *  
 */

package jdcm;

import java.io.IOException;

final class AppContext {
	private String uid;
	private int length;

	AppContext() {
	}

	AppContext(String uid) {
    	this.uid = uid;
    	length = uid.length();
    }

	void writeRQ(WriteBuffer writeBuffer)  throws IOException{
		writeBuffer.write(0x10);
		writeBuffer.write(0x00);
		writeBuffer.write2Int(length);
		writeBuffer.writeString(uid);			
	}

	void readRPS(ReadBuffer readBuffer)  throws IOException{
		readBuffer.read(); // type
		readBuffer.read (); // reserved
		length = readBuffer.read2Int (); // length
		uid = readBuffer.readString (length);
	}

	void readRQ(ReadBuffer readBuffer) throws IOException {
		readBuffer.read(); // type
		readBuffer.read (); // reserved
		length = readBuffer.read2Int (); // length
		uid = readBuffer.readString (length);		
	}

	void writeRPS(WriteBuffer writeBuffer)  throws IOException{
		writeBuffer.write(0x10);
		writeBuffer.write(0x00);
		writeBuffer.write2Int(length);
		writeBuffer.writeString(uid);		
	}

	int getLength(){
		return length+4;
	}

	String getAppContext(){
		return uid.trim();
	}
	
	public String toString() {
		return "Application Context                     ["+ uid+"]"+StaticProperties.ln;
	}
}