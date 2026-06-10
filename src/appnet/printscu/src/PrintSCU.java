/*
*  You can use this software in any form and  for any  purpose,  provided
*  that  this  copyright  notice  and license appear on all copies of the
*  software.
*
*  THIS SOFTWARE IS MADE AVAILABLE, AS IS, AND WITHOUT WARRANTY REGARDING
*  THE SOFTWARE,  ITS  PERFORMANCE,  ITS  MERCHANTABILITY  OR FITNESS FOR
*  ANY  PARTICULAR  USE,  FREEDOM  FROM  ANY  COMPUTER  DISEASES  OR  ITS
*  CONFORMITY  TO  ANY  SPECIFICATION.  THE ENTIRE RISK AS TO QUALITY AND
*  PERFORMANCE OF THE SOFTWARE IS WITH THE USER.
*
*  
*/

import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;

import jdcm.A_Associate;
import jdcm.A_Release;
import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSequence;
import jdcm.DicomSet;
import jdcm.N_Action;
import jdcm.N_Create;
import jdcm.N_Delete;
import jdcm.N_Get;
import jdcm.N_Set;
import jdcm.StaticProperties;

public class PrintSCU {
	private static String remoteAET; 
	public static void main(String[] args) {
		try {
		StaticProperties.VERBOSE = true;
		
		remoteAET = "PRINTSCP"; 
			
    	Socket socket = new Socket("localhost",10006);
    		
    	HashMap<String, String[]> presConetxt = new HashMap<String, String[]>();
    	presConetxt.put(StaticProperties.MetaSOPClass_BasicGrayscalePrintManagement, new String[]{StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT});
    	presConetxt.put(StaticProperties.SOPClass_PresentationLUT,new String[]{StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT});
    	
		A_Associate associate = new A_Associate(socket,StaticProperties.AET,remoteAET,presConetxt);
		associate.writeRQ();
		
		System.out.println("before");
		if ((associate.readRPS() == A_Associate.ASSOCIATION_REJECTED)){			
				
			A_Release release = new A_Release(associate);
			release.writeRQ();
			release.readRPS();
				
			associate.close();
			socket.close();
			return;
		}
		
		
		/// N_GET
		N_Get get = new N_Get(associate);
		get.setRequestedSOPClassUID("1.2.840.10008.5.1.1.16"); // printer SOP class
		get.setRequestedSOPInstanceUID("1.2.840.10008.5.1.1.17"); // Printer SOP Instance Well-known Printer SOP Instance
		get.setPresContextID(3);
		get.writeRQ(null);
		
		
		// CREATE
		DicomSet ds = new DicomSet();
		ds.setElement(new DicomElement(0x2050,0x0020,"CS","IDENTITY"));
		System.out.println("Create PresentationLUTShape");
		N_Create create = new N_Create(associate);

		create.setPresContextID(1);
		create.setAffectedSOPClassUID(StaticProperties.SOPClass_PresentationLUT);
		
		
		create.writeRQ(ds);
		create.readRPS();
	
		String SOPIns1 = create.getAffectedSOPInstanceUID();
		
		// CREATE
		System.out.println("Create NumberOfCopies");
		ds = new DicomSet();
		ds.setElement(new DicomElement(0x2000,0x0010,"IS",1));
		
		
		create = new N_Create(associate);

		create.setPresContextID(3);
		create.setAffectedSOPClassUID("1.2.840.10008.5.1.1.1");
		
		//create.setAffectedSOPInstanceUID("");
		create.writeRQ(ds);
		create.readRPS();
		System.out.println(create);
		String SOPIns2 = create.getAffectedSOPInstanceUID();
		
		
		System.out.println("BasicFilmBoxSOPClass");
		

		create.setPresContextID(3);
		create.setAffectedSOPClassUID("1.2.840.10008.5.1.1.2");

		ds = new DicomSet();
		ds.setElement(new DicomElement(0x2010,0x0010,"ST","STANDARD\\1,1"));
		ds.setElement(new DicomElement(0x2010,0x0040,"CS","PORTRAIT"));
		ds.setElement(new DicomElement(0x2010,0x015e,"US",2000));
		ds.setElement(new DicomElement(0x2010,0x0160,"US",10));
			ArrayList<DicomSet> aList = new ArrayList<DicomSet>();
			DicomSet ds1 = new DicomSet();
			ds1.setElement(new DicomElement(0x0008,0x1150,"UI","1.2.840.10008.5.1.1.1"));
			ds1.setElement(new DicomElement(0x0008,0x1155,"UI",SOPIns2));
			aList.add(ds1);
			DicomSequence dseq = new DicomSequence(ds1,false);			
		ds.setElement(new DicomElement(0x2010,0x0500,"SQ",dseq));
		
			aList = new ArrayList<DicomSet>();
			DicomSet ds2 = new DicomSet();
			ds2.setElement(new DicomElement(0x0008,0x1150,"UI",StaticProperties.SOPClass_PresentationLUT));
			ds2.setElement(new DicomElement(0x0008,0x1155,"UI",SOPIns1));
			aList.add(ds2);
			dseq = new DicomSequence(ds2,false);
		ds.setElement(new DicomElement(0x2050,0x0500,"SQ",dseq));	
		System.out.println(ds);
		create.writeRQ(ds);
		System.out.println(create.readRPS());
		String SOPInst3 = create.getAffectedSOPInstanceUID(); 
		
		String  inst4 = create.getDicomSet().getElement(0x2010,0x0510).getSequence().getDicomSet(0).getElement(0x0008,0x1155).getValueAsString();
		System.out.println(inst4);
		
		N_Set set = new N_Set(associate);
		set.setPresContextID(3);
		set.setMessageID(5);
		set.setRequestedSOPClassUID("1.2.840.10008.5.1.1.4");
		set.setRequestedSOPInstanceUID(inst4);
		DicomSet ds5  = new DicomSet();
		ds5.setElement(new DicomElement(0x2020,0x0010,"US",1));
		
		
		DicomFile df = new DicomFile("D:/DCM/Images/dcmCollection/syntax-img/impl/US-monocolor-8-2.dcm");	
		
		DicomSet dpix = new DicomSet();
		
		dpix.setElement(df.getDicomSet().getElement(0x0028,0x0002));
		dpix.setElement(df.getDicomSet().getElement(0x0028,0x0004));
		dpix.setElement(df.getDicomSet().getElement(0x0028,0x0010));
		dpix.setElement(df.getDicomSet().getElement(0x0028,0x0011));
		dpix.setElement(df.getDicomSet().getElement(0x0028,0x0100));
		dpix.setElement(df.getDicomSet().getElement(0x0028,0x0101));
		dpix.setElement(df.getDicomSet().getElement(0x0028,0x0102));
		dpix.setElement(df.getDicomSet().getElement(0x0028,0x0103));
		dpix.setElement(df.getDicomSet().getElement(0x7fe0,0x0010));
		
		
		DicomSequence dseq2 = new DicomSequence(dpix,false);		
		ds5.setElement(new DicomElement(0x2020,0x0110,"SQ",dseq2));
		set.writeRQ(ds5);
		set.readRPS();
		
		N_Action action = new N_Action(associate);
		action.setPresContextID(3);
		action.setMessageID(6);
		action.setActionTypeID(1);
		action.setRequestedSOPClassUID("1.2.840.10008.5.1.1.2");
		action.setRequestedSOPInstanceUID(SOPInst3);
		action.writeRQ(null);
		action.readRPS();
		System.out.println(action);
		
		
		N_Delete delete = new N_Delete(associate);
		delete.setPresContextID(3);
		delete.setMessageID(7);
		delete.setRequestedSOPClassUID("1.2.840.10008.5.1.1.2");
		delete.setRequestedSOPInstanceUID(SOPInst3);
		delete.writeRQ(null);
		delete.readRPS();
		System.out.println(delete);
		
		delete.setPresContextID(3);
		delete.setMessageID(8);
		delete.setRequestedSOPClassUID("1.2.840.10008.5.1.1.1");
		delete.setRequestedSOPInstanceUID(SOPIns2);		
		delete.writeRQ(null);
		delete.readRPS();
		System.out.println(delete);
		
		delete.setPresContextID(3);
		delete.setMessageID(9);
		delete.setRequestedSOPClassUID(StaticProperties.SOPClass_PresentationLUT);
		delete.setRequestedSOPInstanceUID(SOPIns1);		
		delete.writeRQ(null);
		delete.readRPS();
		System.out.println(delete);
		
		/*
		C_Find find = new C_Find(associate);
			DicomSet dicomSet = findSCU.getDataSetQuery();
			find.setAffectedSOPClassUID(informationModel);
			find.writeRQ(dicomSet);
			
			int status = 0;
			DicomSet rps = null;
			do {
				rps = find.readRPS ();
				
				if (StaticProperties.VERBOSE){
					System.out.println();
					System.out.println(find.getCommandRPS());
					System.out.println(rps);
				}
								
				status = find.getStatus();
			} while(status == 0xFF00);
			*/			
			
			A_Release release = new A_Release(associate);
			release.writeRQ();
			release.readRPS();
			
			associate.close();
			socket.close();
		} catch(Exception e){
			e.printStackTrace();
		}
	}
}
