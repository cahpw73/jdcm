/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2006/03/08 18:15:13 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/ImplementationVersion.java,v $
 *
 *  CVS Revision:	$Revision: 1.6 $
 *  
 */

package jdcm;

import java.io.IOException;

final class ImplementationVersion
{
	private String uid;
	private int length;
	private String uidPeer;
	private int lengthPeer;

	// SCP
	ImplementationVersion() {
		uid = StaticProperties.IMPLEMENTATION_VERSION;
		length 	= uid.length ();		
	}

	ImplementationVersion(String uid) {
		this.uid = uid;
		length = uid.length();
	}

	void readRQ(ReadBuffer readBuffer) throws IOException{
		readBuffer.read();
		lengthPeer = readBuffer.read2Int();
		uidPeer = readBuffer.readString(lengthPeer);		
	}

	void writeRPS(WriteBuffer writeBuffer) throws IOException{
		writeBuffer.write(0x55); // type
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(length); // length
		writeBuffer.writeString(uid);		
	}

	void writeRQ(WriteBuffer writeBuffer) throws IOException{
		writeBuffer.write(0x55); // type
		writeBuffer.write(0x00); // reserved
		writeBuffer.write2Int(length); // length
		writeBuffer.writeString(uid);	
	}

	void readRPS(ReadBuffer readBuffer) throws IOException{
		readBuffer.read (); // reserved
		lengthPeer = readBuffer.read2Int ();  // length
		uidPeer = readBuffer.readString (lengthPeer); // versionUID
	}

	String getUIDPeer(){
		return uidPeer;
	}

	int getLengthPeer(){
		return lengthPeer+4;
	}

	int getLength(){
		return length+4;
	}
	public String toString() {
		StringBuffer str = new StringBuffer();
		str.append ("Our Implementation Version UID         ["+uid+"]"+StaticProperties.ln);
		str.append ("Peer Implementation Version UID        ["+uidPeer+"]");
		return str.toString();
	}	
}