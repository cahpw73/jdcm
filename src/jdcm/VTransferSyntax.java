/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:52 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/VTransferSyntax.java,v $
 *
 *  CVS Revision:	$Revision: 1.8 $
 *  
 */

package jdcm;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

final class VTransferSyntax extends ArrayList<TransferSyntax> {

	private static final long serialVersionUID = 1L;
	private TransferSyntax acceptedTransferSyntax = null;
	
	// SCP
	VTransferSyntax() {
	}
	
	//SCU
	VTransferSyntax(String[] vTransferSyntax) {
		TransferSyntax transferSyntax;		
		for (int k = 0; k < vTransferSyntax.length;k++) {
			transferSyntax = new TransferSyntax(vTransferSyntax[k]);
			add(transferSyntax);			
		}
	}
	
	void writeRQ(WriteBuffer writeBuffer)  throws IOException {
		for (Iterator<TransferSyntax> i = iterator() ; i.hasNext() ;) {
			((TransferSyntax) i.next()).writeRQ (writeBuffer);
		}
	}

	void readRPS(ReadBuffer readBuffer)  throws IOException {
		acceptedTransferSyntax = new TransferSyntax();
		acceptedTransferSyntax.readRPS(readBuffer);		
	}

	void readRQ(ReadBuffer readBuffer,int length)  throws IOException {
		int inLength = 0;
		TransferSyntax transferSyntax;

		while(inLength < length) {
			transferSyntax = new TransferSyntax();
			transferSyntax.readRQ (readBuffer);
			inLength += addTransferSyntax (transferSyntax);
		}
	}

	void writeRPS(WriteBuffer writeBuffer)  throws IOException {
		if (acceptedTransferSyntax != null)
			acceptedTransferSyntax.writeRPS(writeBuffer);
	}

	int getLength() {
		int length = 0;
		
		if (A_Associate.TYPE == A_Associate.RQ){
			TransferSyntax transferSyntax;
			for (Iterator<TransferSyntax> e = iterator() ; e.hasNext() ;) {
				transferSyntax = (TransferSyntax) e.next();
				length += transferSyntax.getLength();			
			}
		} else if (A_Associate.TYPE == A_Associate.RPS){
			length += acceptedTransferSyntax.getLength();
		}
		return length;
	}

	int addTransferSyntax(TransferSyntax transferSyntax) {
		int length = transferSyntax.getLength ();
		add(transferSyntax);
		return length;
	}

	TransferSyntax getAcceptedTransferSyntax(){
		return 	acceptedTransferSyntax;
	}
	
	void setAcceptedTransferSyntax(TransferSyntax acceptedTransferSyntax) {
		this.acceptedTransferSyntax = acceptedTransferSyntax;
	}
	
	void prepareRPS(String[] vTransferSyntax){
		TransferSyntax ts;
		for (int k = 0; k < vTransferSyntax.length; k++){
			String tmp = vTransferSyntax[k];
			for (Iterator<TransferSyntax> i = iterator();i.hasNext();) {
				ts = (TransferSyntax) i.next();
				if (tmp.equals(ts.getUID())){
					acceptedTransferSyntax = ts;
				}
			}
		}
	}
	
	public String toString() {
		StringBuffer str = new StringBuffer();
		
		if (A_Associate.TYPE == A_Associate.RQ) {
			TransferSyntax transferSyntax;		
			for (Iterator<TransferSyntax> i = iterator() ; i.hasNext() ;) {
				transferSyntax = (TransferSyntax) i.next();
				str.append (transferSyntax);
			}
		} else if (A_Associate.TYPE == A_Associate.RPS){
			if (acceptedTransferSyntax != null){
				str.append (acceptedTransferSyntax);
			}else {
				str.append(StaticProperties.ln);
			}
		}
		return 	str.toString ();	
	}
}