/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/13 13:24:51 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/PresContext.java,v $
 *
 *  CVS Revision:	$Revision: 1.11 $
 *  
 */

package jdcm;

import java.io.IOException;

final class PresContext {

	private int status = -1;
	private int	presContextID;	
	private VTransferSyntax vTransferSyntax;
	private AbstractSyntax abstractSyntax;	


	PresContext() {
		vTransferSyntax = new VTransferSyntax();
	}

	PresContext(int presContextID,String SOPClassUID,String[] transferSyntax){
		this.presContextID 	= presContextID;		
		abstractSyntax = new AbstractSyntax(SOPClassUID);
		vTransferSyntax = new VTransferSyntax(transferSyntax);		
	}
	
	String getSOPClassUID() {
		return abstractSyntax.getUID ();
	}

	int getPresContextID() {
		return presContextID;
	}

	VTransferSyntax getTransferSyntax() {
		return vTransferSyntax;
	}

	int getStatus() {
		return status;
	}

	void setStatus(int status) {
		this.status = status;
	}

	TransferSyntax getAcceptedTransferSyntax() {
		return vTransferSyntax.getAcceptedTransferSyntax();
	}


	void setAcceptedTransferSyntax(TransferSyntax acceptedTransferSyntax) {
		vTransferSyntax.setAcceptedTransferSyntax(acceptedTransferSyntax);
	}	

	void writeRQ(WriteBuffer writeBuffer) throws IOException{

		writeBuffer.write(0x20);
		writeBuffer.write(0x00);
		writeBuffer.write2Int(getLength()-4);
		writeBuffer.write(presContextID);
		writeBuffer.write(0x00);// reserved
		writeBuffer.write(0x00);// reserved
		writeBuffer.write(0x00);// reserved

		abstractSyntax.writeRQ(writeBuffer);
		vTransferSyntax.writeRQ(writeBuffer);
	}

	void readRPS(ReadBuffer readBuffer)  throws IOException {
		readBuffer.read(); // type
		readBuffer.read (); // reserved
		int length = readBuffer.read2Int (); // length
		presContextID = readBuffer.read (); // presContextID
		readBuffer.read (); // reserved
		status = readBuffer.read (); // reserved
		readBuffer.read (); // reserved
		if (status == 0) {
			vTransferSyntax.readRPS(readBuffer);				
		} else {
			readBuffer.readBytes(length-4);
		}
	}

	void readRQ(ReadBuffer readBuffer)  throws IOException {
		int type,inLength = 0,length = 0;

		readBuffer.read(); // reserved
		length = readBuffer.read2Int(); // length	
		presContextID = readBuffer.read(); // presContex ID
		readBuffer.read(); // reserved
		readBuffer.read(); //reserved 
		readBuffer.read(); // reserved

		inLength = 4;	
		type = readBuffer.read(); // type

		if (type == 0x30){
			abstractSyntax = new AbstractSyntax();
			abstractSyntax.readRQ (readBuffer);
			inLength += abstractSyntax.getLength();
		}

		vTransferSyntax.readRQ(readBuffer,length-inLength);
	}

	void writeRPS(WriteBuffer writeBuffer)  throws IOException{
		writeBuffer.write(0x21);
		writeBuffer.write(0x00); 
		writeBuffer.write2Int(getLength()-4);
		writeBuffer.write(presContextID);
		writeBuffer.write(0x00); 		
		writeBuffer.write(status);  // acceptance

		writeBuffer.write(0x00);  // reserved
		if (status == 0) {
			vTransferSyntax.writeRPS(writeBuffer);
	
		}
	}

    int getLength() {
		int length=8;

		if(A_Associate.TYPE == A_Associate.RQ) {
	    	length += abstractSyntax.getLength();
			length += vTransferSyntax.getLength ();	
	 	} else if ((A_Associate.TYPE == A_Associate.RPS) && (status == 0)){
			length += vTransferSyntax.getLength ();
	 	}

		return length;
    }

    // TODO prepeare RPS
	void prepareRPS() {				
		String absUID = abstractSyntax.getUID();
		
		String[] apc = (String[])AssociateConf.presContext.get(absUID);
		if (apc != null){
			vTransferSyntax.prepareRPS(apc);
			if (vTransferSyntax.getAcceptedTransferSyntax () != null) {
				status = 0x0000;
			} else {
				status = 0x0004;			
			}
		} else {
			// cannot accept abstract syntax
			vTransferSyntax.clear(); // is need?
			status = 0x0003;			
		}
	}


	public String toString() {
		StringBuffer str = new StringBuffer();
		str.append ("PresentationContext ID                  ["+presContextID+"]    ");
		
		if (A_Associate.TYPE == A_Associate.RQ) {
			str.append (StaticProperties.ln);			
			str.append (abstractSyntax);
			
		} else if (A_Associate.TYPE == A_Associate.RPS) {
			switch(status) {
				case 0:
					str.append ("Acceptance");
				break;
				case 1:
					str.append ("User rejection");
				break;
				case 2:
					str.append ("No reason");
				break;
				case 3:
					str.append ("Abstract syntax not supported");
				break;
				case 4:
					str.append ("Transfer syntaxes not supported");
				break;
				default:
					str.append("Unknown");
			}			
			str.append (StaticProperties.ln);
		}
		
		str.append (vTransferSyntax);
		str.append (StaticProperties.ln);		
		return str.toString ();
    }
}