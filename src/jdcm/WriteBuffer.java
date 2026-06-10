/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:52 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/WriteBuffer.java,v $
 *
 *  CVS Revision:	$Revision: 1.6 $
 *  
 */

package jdcm;

import java.io.IOException;

interface WriteBuffer {
	void writeBytes(byte[] value) throws IOException;
	void writeBytes(byte[] value,int off,int len) throws IOException;
	void writeString(String value) throws IOException;
	void writeBytes(int value,int len) throws IOException;
	void write(int value) throws IOException;	
	void write2Int(int value) throws IOException;	
	void write4Int(int value) throws IOException;	
	void write8Int(long value) throws IOException;
	String getSyntaxTransfer();
	void setDicomSetLength(long dicomSetLength);
	void setPresContextID(int presContextID);
	void setCommand(boolean command);
	void setLast(boolean last);
}