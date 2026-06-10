/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:51 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/ReadBuffer.java,v $
 *
 *  CVS Revision:	$Revision: 1.7 $
 *  
 */

package jdcm;

import java.io.IOException;

interface ReadBuffer {
	byte[] readBytes(int length) throws IOException;
	String readString(int length) throws IOException;
	int read() throws IOException;
	int read2Int() throws IOException;	
	int read4Int() throws IOException;	
	long read8Int() throws IOException;	
	String getSyntaxTransfer();
	int getPresContextID();
	boolean isCommand();
	boolean isLastPDV();
	int getRestePDV();
	int getLengtPDV();
	int available() throws IOException;
}