/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2006/03/08 18:15:13 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/ImplementationClass.java,v $
 *
 *  CVS Revision:	$Revision: 1.5 $
 *  
 */

package jdcm;

import java.io.IOException;

final class ImplementationClass {
	
	private String uidPeer;
	private String uid;
	private int lengthPeer;
	private	int length;	 	

	// SCP
	ImplementationClass() {
		uid = StaticProperties.IMPLEMENTATION_CLASS;
		length 	= uid.length ();
	}
	
	// SCU
	ImplementationClass(String uid) {
		this.uid = uid;
		length 	= uid.length (); 
	}

	void readRQ(ReadBuffer readBuffer) throws IOException {
		readBuffer.read(); // reserved
		lengthPeer = readBuffer.read2Int();
		uidPeer = readBuffer.readString(lengthPeer);
	}

	void writeRPS(WriteBuffer writeBuffer) throws IOException{
		writeBuffer.write(0x52); // type
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(length); // length
		writeBuffer.writeString(uid);		
	}

	void writeRQ(WriteBuffer writeBuffer) throws IOException{
		writeBuffer.write(0x52); // type
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(length); // length
		writeBuffer.writeString(uid);	
	}

	void readRPS(ReadBuffer readBuffer) throws IOException{
		readBuffer.read (); // reserved
		lengthPeer = readBuffer.read2Int ();
		uidPeer = readBuffer.readString(lengthPeer);
	}

	String getUIDPeer() {
		return uid;
	}
	
	int getLengthPeer() {
		return (4 + lengthPeer);
	}

	int getLength() {
		return (4 + length);
	}

	public String toString() {
		StringBuffer str = new StringBuffer();
		str.append ("Our  Implementation class UID          ["+uid+"]"+StaticProperties.ln);
		str.append ("Peer Implementation class UID          ["+uidPeer+"]");
		return str.toString();		
	}	
}