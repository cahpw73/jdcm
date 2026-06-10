/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2005/04/17 01:44:17 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/VPresContext.java,v $
 *
 *  CVS Revision:	$Revision: 1.12 $
 *  
 */

package jdcm;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.TreeMap;


final class VPresContext extends TreeMap<Integer,PresContext>  {

	private static final long serialVersionUID = 1L;
	
	private int length;
	private HashMap<String, String> vAcceptedPresContex;

	//SCP
	VPresContext() {
	}

	//SCU
	VPresContext(PresContext presContext) {
		addPresContext(presContext);
		vAcceptedPresContex = new HashMap<String, String>();
	}

	// SCU
	VPresContext(HashMap<String,String[]> hashMap){
		PresContext presContext;
		int presContextID = 1;
		String SOPClass;
		for (Iterator<String> i = hashMap.keySet().iterator() ; i.hasNext() ;){
			SOPClass = i.next();			
			String[] transferSyntax = hashMap.get(SOPClass);
			// TODO if trasfer[k] = null
			if ((SOPClass != null) && (transferSyntax != null)){
				presContext = new PresContext(presContextID,SOPClass,transferSyntax);
				addPresContext(presContext);
				presContextID += 2;	
			}
		}
		vAcceptedPresContex = new HashMap<String, String>();
	}
	
	// equals to readRQ
	int addPresContext(PresContext presContext) {
		int presContextID = presContext.getPresContextID();
		put(Integer.valueOf(presContextID),presContext);
		length += presContext.getLength ();
		return length;
	}

	PresContext getPresContext(int ID) {
		return (PresContext) get(Integer.valueOf(ID));
	}

	
	void writeRQ(WriteBuffer writeBuffer) throws IOException {
		for (Iterator<PresContext> i = values().iterator() ; i.hasNext() ;) {
			i.next().writeRQ (writeBuffer);
		}	
	}

	ArrayList<PresContext> getPresContext(String SOPClassUID) {
		ArrayList<PresContext> aListSOPClass = new ArrayList<PresContext>();
		PresContext presContext;
		for (Iterator<PresContext> i = values().iterator() ; i.hasNext() ;) {
			presContext = i.next();
			if (presContext.getSOPClassUID ().equals (SOPClassUID)){
				aListSOPClass.add(presContext);
			}
		}
		return aListSOPClass;
	}
	
	HashMap<String, String> getAcceptedPresContex(){
		return vAcceptedPresContex;
	}
	
	void readRPS(ReadBuffer readBuffer) throws IOException {
		PresContext presContext;
		for (Iterator<PresContext> i = values().iterator() ; i.hasNext() ;) {
			presContext = i.next();
			presContext.readRPS (readBuffer);
			if (vAcceptedPresContex != null){ // if not proxy
				if (presContext.getAcceptedTransferSyntax() != null)
					vAcceptedPresContex.put(presContext.getSOPClassUID(),presContext.getAcceptedTransferSyntax().getUID());
			}
		}
	}

	void writeRPS(WriteBuffer writeBuffer) throws IOException {
		for (Iterator<PresContext> i = values().iterator() ; i.hasNext() ;) {
			i.next().writeRPS (writeBuffer);
		}
	}

	int getLength() {
		int length = 0;
		for (Iterator<PresContext> i = values().iterator() ; i.hasNext() ;) {
			length += i.next().getLength();
		}
		return length;
	}

	void prepareRPS() {
		for (Iterator<PresContext> i = values().iterator() ; i.hasNext() ;) {
			i.next().prepareRPS();
		}
	}

	public String toString() {
		String str = "Presentation ContextList:              "+StaticProperties.ln;
		for (Iterator<PresContext> i = values().iterator() ; i.hasNext() ;) {
			str += i.next().toString ();
		}
		return str;
	}
}