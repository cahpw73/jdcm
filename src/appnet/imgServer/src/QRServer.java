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
 */
 
import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Properties;
import java.util.Set;

import jdcm.A_Associate;
import jdcm.A_Release;
import jdcm.C_Find;
import jdcm.C_Get;
import jdcm.C_Move;
import jdcm.C_Store;
import jdcm.DCMServer;
import jdcm.DicomElement;
import jdcm.DicomFile;
import jdcm.DicomSet;
import jdcm.DimseService;
import jdcm.StaticProperties;

public class QRServer extends DCMServer {

	protected String informationModel;
	protected static Properties properties;
	protected A_Associate associate;
	protected DicomRecord root;
	protected DicomDir dicomDir;
	private boolean filtre;
	
	// Patient Level
	private String patientID;
	private String patientName;
	
	// Study level
	private String studyDate;
	private String studyTime;
	private String accessionNumber; 
	private String studyID;
	private String studyInstanceUID;
	
	// Series level
	private String modality;
	private String seriesNumber;
	private String seriesInstanceUID;
	
	// Image level
	private String instanceNumber;
	private String SOPInstanceUID;

	private final static int LEVEL_PATIENT = 1;
	private final static int LEVEL_STUDY = 2;
	private final static int LEVEL_SERIES = 3;
	private final static int LEVEL_IMAGE = 4;	
	private int level;
	
	protected static String repositoryDirectory = "";
	
	public QRServer(Socket socket,DicomDir dicomDir) throws IOException {
		super(socket);
		this.dicomDir = dicomDir;
		root = dicomDir.getRoot();	
	}
	
	private void readDataSet(DicomSet dicomSet){
		DicomElement de;
		String strLevel = dicomSet.getElement(0x0008,0x0052).getValueAsString().toUpperCase();
		filtre = true;
		
		if ("PATIENT".equals(strLevel)){
			level = LEVEL_PATIENT;
			
			de = dicomSet.getElement(0x0010,0x0020);
			if (de != null)
				patientID = de.getValueAsString();

			de = dicomSet.getElement(0x0010,0x0010);
			if (de != null)
				patientName = de.getValueAsString();
				
			if ("".equals(patientID) && "".equals(patientName))
				filtre = false;
		} else if ("STUDY".equals(strLevel)){
			level = LEVEL_STUDY;

			de = dicomSet.getElement(0x0020,0x000D);
			if (de != null)
				studyInstanceUID = de.getValueAsString();

			de = dicomSet.getElement(0x0010,0x0020);
			if (de != null)
				patientID = de.getValueAsString();
			
			de = dicomSet.getElement(0x0010,0x0010);
			if (de != null)
				patientName = de.getValueAsString();
			///
			
			de = dicomSet.getElement(0x0008,0x0020);
			if (de != null)	
				studyDate = de.getValueAsString();
			
			de = dicomSet.getElement(0x0008,0x0030);
			if (de != null)	
				studyTime = de.getValueAsString();
			
			de = dicomSet.getElement(0x0008,0x0050);
			if (de != null)
				accessionNumber = de.getValueAsString();
			
			de =  dicomSet.getElement(0x0020,0x0010);
			if (de != null)
				studyID = de.getValueAsString();

			if ("".equals(studyDate) && "".equals(studyTime) && "".equals(accessionNumber) && "".equals(studyID) && "".equals(patientName) && "".equals(patientID))
				filtre = false;
				
		} else if ("SERIES".equals(strLevel)){
			level = LEVEL_SERIES;
			
			de = dicomSet.getElement(0x0010,0x0020);
			if (de != null)
				patientID = de.getValueAsString();
			
			de = dicomSet.getElement(0x0020,0x000D);
			if (de != null)
				studyInstanceUID = de.getValueAsString();
			
			de = dicomSet.getElement(0x0020,0x000E);
			if (de != null)
				seriesInstanceUID = de.getValueAsString();
			
			de = dicomSet.getElement(0x0008,0x0060);
			if (de != null)
				modality = de.getValueAsString();
				
			de = dicomSet.getElement(0x0020,0x0011);
			if (de != null)
				seriesNumber = de.getValueAsString();

			if ("".equals(modality) && "".equals(seriesNumber))
				filtre = false;
		} else if ("IMAGE".equals(strLevel)) {
			level = LEVEL_IMAGE;
			
			de = dicomSet.getElement(0x0010,0x0020);
			if (de != null)
				patientID = de.getValueAsString();
			
			de = dicomSet.getElement(0x0020,0x000D);
			if (de != null)
				studyInstanceUID = de.getValueAsString();
			
			de = dicomSet.getElement(0x0020,0x000E);
			if (de != null)
				seriesInstanceUID = de.getValueAsString();
			
			de = dicomSet.getElement(0x0008,0x0018);
			if (de != null)
				SOPInstanceUID = de.getValueAsString();
			
			de = dicomSet.getElement(0x0020,0x0013);
			if (de != null)
				instanceNumber = de.getValueAsString();
			
			if ("".equals(instanceNumber))
				filtre = false;
		}
	}
	
	private Iterator<DicomRecord> getRecordPatientRoot(DicomSet dicomSet){
		readDataSet(dicomSet);
		Iterator<DicomRecord> empty = (new ArrayList<DicomRecord>()).iterator();

		
		if (level == LEVEL_PATIENT){
			return root.getChilds();
		}
		
		DicomRecord dr = root.getChild(patientID);
		if (dr == null) return empty;
		if (level == LEVEL_STUDY){			
			return dr.getChilds();
		}
		
		DicomRecord dr2 = dr.getChild(studyInstanceUID);
		if (dr2 == null) return empty;
		if (level == LEVEL_SERIES) {
			return dr2.getChilds();		
		}

		DicomRecord dr3 = dr2.getChild(seriesInstanceUID);
		if (dr3 == null) return empty;
		if (level == LEVEL_IMAGE) {
			return dr3.getChilds();					
		}
		return empty;
	}

	private ArrayList<DicomSet> matchPatientRoot(DicomSet dicomSet){
		ArrayList<DicomSet> aList = new ArrayList<DicomSet>();
		Iterator<DicomRecord> dr = getRecordPatientRoot(dicomSet);				
		for (; dr.hasNext();){
			DicomSet dr2 = dr.next().getDicomSet();			
			switch (level) {
				case LEVEL_PATIENT:
					String pn = dr2.getElement(0x0010,0x0010).getValueAsString();
					String pID = dr2.getElement(0x0010,0x0020).getValueAsString();
					
					if (!filtre){
						aList.add(dr2);
					} else if (pn.startsWith(patientName)){
						aList.add(dr2); 
					} else if (patientID.startsWith(pID)){
						aList.add(dr2);
					}
					break;
				case LEVEL_STUDY:
					DicomElement de;
					de = dr2.getElement(0x0008,0x0020);					
					
					String str1;
					if (de != null)
						str1 = de.getValueAsString();
					else 
						str1 = "";					
					
					String str2;
					de = dr2.getElement(0x0008,0x0030);
					if (de != null)							
						str2 = de.getValueAsString();
					else
						str2 = "";
					
					String str3;
					de = dr2.getElement(0x0008,0x0050);
					if (de != null) 
						str3 = de.getValueAsString();
					else
						str3 = "";
						
					
					String str4;
					de = dr2.getElement(0x0020,0x0010);
					if (de != null)
						str4 = de.getValueAsString();
					else
						str4 = "";
						
						
					String str5;
					de =  dr2.getElement(0x0020,0x000D);
					if (de != null)
						str5 = de.getValueAsString();
					else
						str5 = "";

					if (!filtre){
						aList.add(dr2);
					} else if (str1.startsWith(studyDate)){
						aList.add(dr2); 
					} else if (str2.startsWith(studyTime)){
						aList.add(dr2);
					} else if (str3.startsWith(accessionNumber)) {
						aList.add(dr2);		
					} else if (str4.startsWith(studyID)) {
						aList.add(dr2);
					} else if (str5.startsWith(studyInstanceUID)) {
						aList.add(dr2);
					}	
				
					break;
				case LEVEL_SERIES:
					String str7 = dr2.getElement(0x0008,0x0060).getValueAsString();
					String str8 = dr2.getElement(0x0020,0x0011).getValueAsString();
					String str9 = dr2.getElement(0x0020,0x000E).getValueAsString();

					if (!filtre){
						aList.add(dr2);
					} else if (str7.matches(modality)){
						aList.add(dr2); 
					} else if (str8.matches(seriesNumber)){
						aList.add(dr2);
					} else if (str9.equals(seriesInstanceUID)) {
						aList.add(dr2);		
					}
													
					break;      
				case LEVEL_IMAGE:
					String str10 = dr2.getElement(0x0020,0x0013).getValueAsString();
					String str11 = dr2.getElement(0x0004,0x1511).getValueAsString();

					if (!filtre){
						aList.add(dr2);
					} else if (str10.matches(instanceNumber)){
						aList.add(dr2); 
					} else if (SOPInstanceUID.equals(str11)){
						aList.add(dr2);
					}
					break;
			}	
		}
		return aList;
	}

	//----------------- STUDY ROOT --------------
	public Iterator<DicomRecord> getRecordsStudyRoot(DicomSet dicomSet){
		readDataSet(dicomSet);
		Iterator<DicomRecord> patients = root.getChilds();
		DicomRecord dr = null; 
		
		if (level == LEVEL_STUDY){						
			ArrayList<DicomRecord> aList  = new ArrayList<DicomRecord>();
			for (; patients.hasNext();){
				dr =  patients.next();
				for (Iterator<DicomRecord> i = dr.getChilds(); i.hasNext();){
					aList.add(i.next());
				}	
			}
			return aList.iterator();		
		}

		for (; patients.hasNext();) {
			dr = patients.next().getChild(studyInstanceUID);
			if (dr != null)
				break;
		}
		Iterator<DicomRecord> series = null;
		if (dr != null) 
			series = dr.getChilds();
			
	
		if (level == LEVEL_SERIES){
			return series;	
		}
		
		Iterator<DicomRecord> images = null;
		DicomRecord drseries = dr.getChild(seriesInstanceUID);
		if (drseries != null) 
			images = drseries.getChilds();
		
		if (level == LEVEL_IMAGE) {						
			return images;
		}
		return null;
	}

	public ArrayList<DicomSet> matchStudyRoot(DicomSet dicomSet) {
		ArrayList<DicomSet> aList = new ArrayList<DicomSet>();
		Iterator<DicomRecord> dr = getRecordsStudyRoot(dicomSet);
		DicomSet dr2;
		DicomRecord dd;
		for (;dr.hasNext(); ) {
			dd = dr.next();
			dr2 = dd.getDicomSet();
			switch (level) {
			case LEVEL_STUDY:				
				DicomElement de;				
				de = dr2.getElement(0x0008,0x0020);					
					
				String str1;
				if (de != null)
					str1 = de.getValueAsString();
				else 
					str1 = "";					
					
				String str2;
				de = dr2.getElement(0x0008,0x0030);
				if (de != null)							
					str2 = de.getValueAsString();
				else
					str2 = "";
					
				String str3;
				de = dr2.getElement(0x0008,0x0050);
				if (de != null) 
					str3 = de.getValueAsString();
				else
					str3 = "";
					
				String str4;
				de = dr2.getElement(0x0020,0x0010);
				if (de != null)
					str4 = de.getValueAsString();
				else
					str4 = "";
						
						
				String str5;
				de =  dr2.getElement(0x0020,0x000D);
				if (de != null)
					str5 = de.getValueAsString();
				else
					str5 = "";

				String str6;
				de =  dr2.getElement(0x0010,0x0020);
				if (de != null)
					str6 = de.getValueAsString();
				else
					str6 = "";

				String str7;
				de =  dr2.getElement(0x0010,0x0010);
				if (de != null)
					str7 = de.getValueAsString();
				else
					str7 = "";
				
				if (!filtre || str1.startsWith(studyDate) || str2.startsWith(studyTime)
				|| str3.startsWith(accessionNumber) || str4.startsWith(studyID) || str5.startsWith(studyInstanceUID)
				|| str6.startsWith(patientID) || str7.startsWith(patientName)
				){
					DicomSet ds = new DicomSet();
					ds.setElement(dr2.getElement(0x0008,0x0020));
					ds.setElement(dr2.getElement(0x0008,0x0030));
					ds.setElement(dr2.getElement(0x0008,0x0050));
					ds.setElement(dr2.getElement(0x0020,0x0010));
					ds.setElement(dr2.getElement(0x0020,0x000D));
					
					if (dd.getParent() != null){
						ds.setElement(dd.getParent().getDicomSet().getElement(0x0010,0x0020));
						ds.setElement(dd.getParent().getDicomSet().getElement(0x0010,0x0010));
					}
					ds.setElement(dd.getParent().getDicomSet().getElement(0x0010,0x0020));
					ds.setElement(dd.getParent().getDicomSet().getElement(0x0010,0x0010));
					aList.add(ds);
				}

				
				break;
			case LEVEL_SERIES:
				String str17 = dr2.getElement(0x0008,0x0060).getValueAsString();
				String str18 = dr2.getElement(0x0020,0x0011).getValueAsString();
				String str19 = dr2.getElement(0x0020,0x000E).getValueAsString();

				if (!filtre){
					aList.add(dr2);
				} else if (str17.matches(modality)){
					aList.add(dr2); 
				} else if (str18.matches(seriesNumber)){
					aList.add(dr2);
				} else if (seriesInstanceUID.equals(str19)) {
					aList.add(dr2);		
				}
				break;
			case LEVEL_IMAGE:
				String str20 = dr2.getElement(0x0020,0x0013).getValueAsString();
				String str21 = dr2.getElement(0x0004,0x1511).getValueAsString();

				if (!filtre){
					aList.add(dr2);
				} else if (str20.matches(instanceNumber)){
					aList.add(dr2); 
				} else if (SOPInstanceUID.equals(str21)){
					aList.add(dr2);
				}			
			break;
			}					 	
		}
		return aList;
	}

	private void matchFiles(Iterator<DicomRecord> i,ArrayList<String> vec){
		for (; i.hasNext();){
			DicomRecord dr =  i.next();
			DicomSet dicomSet = dr.getDicomSet();
			String strLevel = dicomSet.getElement(0x0004,0x1430).getValueAsString().toUpperCase();		
		
			if ("IMAGE".equals(strLevel)){			
				String str = dicomSet.getElement(0x0004,0x1500).getValueAsString();				
				vec.add(repositoryDirectory+File.separatorChar+str);			
			} else{ 
				matchFiles(dr.getChilds(),vec);
			}
		}
	}
	
	private String getHost(String AET) {
		String value = properties.getProperty(AET);
		int index = value.indexOf(',');
		return value.substring(0,index);
	} 
	
	private int getPort(String AET){
		String value = properties.getProperty(AET);
		int index = value.indexOf(',');		
		return Integer.parseInt(value.substring(index+1,value.length()));
	}

	public HashMap<String, String[]> getPresContext(ArrayList<String> aList) {
		HashMap<String,Set<String>> hashMap = new HashMap<String,Set<String>>();
		Set<String> set;
		for (Iterator<String> i = aList.iterator(); i.hasNext();) {
			try {
				DicomFile dicomFile = new DicomFile(i.next());
				String sopClass = dicomFile.getAffectedSOPClassUID ();				
				set =  hashMap.get (sopClass);	
				if (set != null) {
					set.add (dicomFile.getTransferSyntaxUID());					
				} else {
					set = new HashSet<String>();
					set.add (dicomFile.getTransferSyntaxUID());
					hashMap.put(dicomFile.getAffectedSOPClassUID (),set);
				}			
			}catch(Exception ex) {}	
		}
		
		String SOPClassUID;
		HashMap<String,String[]> hashMapResult = new HashMap<String,String[]>();
		
		for (Iterator<String> i = hashMap.keySet().iterator();i.hasNext();) {
			SOPClassUID = i.next();
			set = hashMap.get(SOPClassUID);
			int k = 0;
			String[] str = new String[set.size()];
			for (Iterator<String> j = set.iterator();j.hasNext();){
				str[k] = j.next();
				k++;
			}
			hashMapResult.put(SOPClassUID,str);
		}
		return hashMapResult;
	}

	public void A_Associate(A_Associate associate) throws IOException {
		System.out.println();
		System.out.println("[A_Associate]");
		this.associate = associate;
		associate.readRQ();
		System.out.println("calling "+associate.getCallingEntity());
		System.out.println("called "+associate.getCalledEntity());		
		associate.writeRPS();
	}
	
	public void C_Find(C_Find cfind) throws IOException {
		System.out.println("[C_Find]");
		
		int messageID = cfind.getMessageID();
		DicomSet dicomSet = cfind.readRQ();
		System.out.println("RQ:");
		System.out.println(dicomSet);
		informationModel = cfind.getAffectedSOPClassUID();
		
		ArrayList<DicomSet> df;
		if (StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelFIND.equals(informationModel)){		
			 df = matchPatientRoot(dicomSet);
		} else if (StaticProperties.SOPClass_StudyRootQueryRetrieveInformationModelFIND.equals(informationModel)){
			df = matchStudyRoot(dicomSet);
		} else {
			throw new IOException("Information Model no supported");
		}

		System.out.println("LIST");
		for (Iterator<DicomSet> i = df.iterator(); i.hasNext() ;) {
						
			dicomSet = i.next();
			System.out.println(dicomSet);			
			cfind.setMessageIDBeingRespondedTo(messageID);			
			cfind.setStatus(DimseService.STATUS_PENDING);
			cfind.writeRPS(dicomSet);
		}
		cfind.setMessageIDBeingRespondedTo(messageID);
		cfind.setStatus(DimseService.STATUS_SUCCESS);
		cfind.writeRPS(null);
	}
	
	public void C_Move(C_Move cmove) throws IOException {
		System.out.println("[C_Move]");
		
		int messageID = cmove.getMessageID();
		DicomSet dicomSet = cmove.readRQ();

		System.out.println("RQ:");
		System.out.println(dicomSet);		
		Iterator<DicomRecord> dr;

		informationModel = cmove.getAffectedSOPClassUID();
		if (StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelMOVE.equals(informationModel)){		
			dr = getRecordPatientRoot(dicomSet);
		} else if (StaticProperties.SOPClass_StudyRootQueryRetrieveInformationModelMOVE.equals(informationModel)){
			dr = getRecordsStudyRoot(dicomSet);
		} else {
			throw new IOException("Information Model no supported");
		}
		
		ArrayList<String> df = new ArrayList<String>();
		matchFiles(dr,df);
		System.out.println(df);

		String storeSubOp = cmove.getCstoreSubOp();
		String peer = getHost(storeSubOp);
		int port = getPort(storeSubOp);
		HashMap<String, String[]> hashMap= getPresContext(df);
		C_Store store;
		Socket socket = new Socket(peer,port);
		A_Associate associate = new A_Associate(socket,StaticProperties.AET,storeSubOp,hashMap);
		associate.writeRQ();
		associate.readRPS();

		DicomFile dicomFile;
		int size = df.size();
		int successfully = 0;
		int failed = 0;
		System.out.println("LIST");		
		for (Iterator<String> i = df.iterator(); i.hasNext() ;) {
			String path = i.next();
			System.out.println(path);					
			try {
				size--;
				dicomFile = new DicomFile(path);
				store = new C_Store(associate);			
				store.setAffectedSOPClassUID(dicomFile.getAffectedSOPClassUID());					
				store.setAffectedSOPInstanceUID(dicomFile.getAffectedSOPInstanceUID());
				store.writeRQ(dicomFile.getDicomSet());
				store.readRPS();
				successfully++;		
			} catch(IOException ex) {
				ex.printStackTrace();
				failed++;	
			}
			
			cmove.setMessageIDBeingRespondedTo(messageID);
			cmove.setStatus(DimseService.STATUS_PENDING);
			cmove.setSubOpRemaining(size);
			cmove.setSubOpCompletedSuccessfully(successfully);
			cmove.setSubOpFailed(failed);
			cmove.setSubOpWarnings(0);
			cmove.writeRPS(null);
		}

		A_Release release = new A_Release(associate);
		release.writeRQ();
		release.readRPS();
		associate.close();
		socket.close();

		cmove.setMessageIDBeingRespondedTo(messageID);
		cmove.setStatus(DimseService.STATUS_SUCCESS);
		cmove.writeRPS(null);
	}
	
	public void C_Get(C_Get cget) throws IOException {
		System.out.println("C_Get");
		int messageID = cget.getMessageID();
		DicomSet dicomSet = cget.readRQ();
		
		Iterator<DicomRecord> dr;
		informationModel = cget.getAffectedSOPClassUID();
		if (StaticProperties.SOPClass_PatientRootQueryRetrieveInformationModelGET.equals(informationModel)){
			dr = getRecordPatientRoot(dicomSet);
		} else if (StaticProperties.SOPClass_StudyRootQueryRetrieveInformationModelGET.equals(informationModel)){
			dr = getRecordsStudyRoot(dicomSet);
		} else {
			throw new IOException("Information Model no supported");
		}
		
		ArrayList<String> df = new ArrayList<String>();
		matchFiles(dr,df);
		System.out.println(df);		

		DicomFile dicomFile;
		int size = df.size();
		int successfully = 0;
		int failed = 0;
		
		C_Store store;
		for (Iterator<String> i = df.iterator(); i.hasNext() ;) {
			try {
				size--;
				dicomFile = new DicomFile(i.next());
				store = new C_Store(associate);	
				store.setAffectedSOPClassUID(dicomFile.getAffectedSOPClassUID());			
				store.setAffectedSOPInstanceUID(dicomFile.getAffectedSOPInstanceUID());
				store.writeRQ(dicomFile.getDicomSet());
				store.readRPS();
				successfully++;
			} catch(IOException ex){
				ex.printStackTrace();
				failed++;
				dicomSet = null;
			}
			cget.setMessageIDBeingRespondedTo(messageID);
			cget.setStatus(DimseService.STATUS_PENDING);
			cget.setSubOpRemaining(size);
			cget.setSubOpCompletedSuccessfully(successfully);
			cget.setSubOpFailed(failed);
			cget.setSubOpWarnings(0);
			cget.writeRPS(null);
		}
		
		cget.setMessageIDBeingRespondedTo(messageID);
		cget.setStatus(DimseService.STATUS_SUCCESS);
		cget.writeRPS(null);			
	}
}