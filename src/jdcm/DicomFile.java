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

package jdcm;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 *	This class represents a DICOM Media Storage file.
 *
 *	@see DicomGroup
 *	@see DicomSet
 */
public class DicomFile {
	protected DicomSet dicomSet;
	protected DicomGroup metaFile = null;
	
	private String affectedSOPClassUID;
	private String affectedSOPInstanceUID;
	private String transferSyntaxUID;	
	private String fileName;
	private boolean isOffset = false;
	private boolean isMetaFile = false;
	private boolean isRead = false;	
	private InputBuffer inputBuffer;
	private ReadBuffer  input;
	
	/**
	 *	Constructs an DicomFile object associated with a specified Dicom file system.
	 *	@param file representation of file.
	 *  @throws IOException if this is not an Dicom part 10 format file.
	 */
	public DicomFile(File file) throws IOException {
		this(file.getAbsolutePath ());
	}

	
	/**
	 * Constructs an DicomFile object, using the provided dicomSet for the data set.
	 */
	public DicomFile(DicomSet dicomSet) {
		this.dicomSet = dicomSet;
		createMetaFile();
	}
	
	/**
	 *	Constructs an DicomFile object associated with a specified Dicom file system.
	 *  @param fileName path file name of Dicom file
	 *  @throws IOException if this is not an Dicom part 10 format file.
	 */		
	public DicomFile(String fileName) throws IOException {
		this.fileName = fileName;
		this.isRead = true;
		isOffset = readOffset();		
		if (!isOffset && StaticProperties.VERBOSE) 
			StaticProperties.out.println("Not offset in file");
		
		isMetaFile = readMetaFile();
		if (!isMetaFile && StaticProperties.VERBOSE)
			StaticProperties.out.println("Not metaFile in file");
		
					
		if (StaticProperties.isBigEndian(transferSyntaxUID)){
			input = new ReadMediaBigEndian(inputBuffer,transferSyntaxUID);
		}else{				 
			input = new ReadMediaLittleEndian(inputBuffer,transferSyntaxUID);
		}
		
		dicomSet = new DicomSet(input);
		inputBuffer.close();
		getAffectedSOPClassUID();
		getAffectedSOPInstanceUID();
		getTransferSyntaxUID();
	}
	
	private void createMetaFile() {
		getAffectedSOPClassUID();
		getAffectedSOPInstanceUID();
		getTransferSyntaxUID();
		metaFile = new DicomGroup(0x0002);

		byte[] val = new byte[2]; val[0] = 0x00; val[1] = 0x01;
		DicomElement dicomElement = new DicomElement(0x0002,0x0001,"OB",val);
		metaFile.setElement(dicomElement);


		dicomElement = new DicomElement(0x0002,0x0002,"UI",affectedSOPClassUID);
		metaFile.setElement(dicomElement);
				
		dicomElement = new DicomElement(0x0002,0x0003,"UI",affectedSOPInstanceUID);
		metaFile.setElement(dicomElement);

		dicomElement = new DicomElement(0x0002,0x0010,"UI",transferSyntaxUID);
		metaFile.setElement(dicomElement);
		
		dicomElement = new DicomElement(0x0002,0x0012,"UI",StaticProperties.IMPLEMENTATION_CLASS);
		metaFile.setElement(dicomElement);

		dicomElement = new DicomElement(0x0002,0x0013,"SH",StaticProperties.IMPLEMENTATION_VERSION);
		metaFile.setElement(dicomElement);
				
		metaFile.setLength (StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);		
	}
	
	private boolean readOffset() throws IOException {
		inputBuffer = new InputBuffer(new FileInputStream(fileName));
		input = new ReadMediaLittleEndian(inputBuffer,StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);
		input.readBytes(128);

		byte[] magic = input.readBytes(4);

		if (((magic[0] == 'D') && (magic[1] == 'I') && (magic[2] == 'C') && (magic[3] == 'M')) ) {
			return true;
		} else {
			inputBuffer.close();
			return false;
		}		
	}

	private boolean readMetaFile() throws IOException {
		if (!isOffset) {
			inputBuffer = new InputBuffer(new FileInputStream(fileName));
			input = new ReadMediaLittleEndian(inputBuffer,StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
			input.read2Int();
			input.read2Int();
			if (input.read4Int() > 65535)
				throw new IOException("Not Dicom-File-Format");							
			inputBuffer.close();
			
			inputBuffer = new InputBuffer(new FileInputStream(fileName));
			input = new ReadMediaLittleEndian(inputBuffer,StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
		}

		metaFile = new DicomGroup(input);
		
		if ((metaFile != null) && (metaFile.getGroup () == 2)){			
			transferSyntaxUID = metaFile.getElement (0x0010).getValueAsString ();
			return true;
		}else {
			metaFile = null;
			transferSyntaxUID = StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT;			
			inputBuffer = new InputBuffer(new FileInputStream(fileName));
			input = new ReadMediaLittleEndian(inputBuffer,StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT);
			return false;
		}
	}	

	/**
	 * Write this Dicom file object in file system.
	 *	@param	fileName 
	 */
	public void write(String fileName) throws IOException{		

		OutputBuffer outputBuffer = new OutputBuffer(new FileOutputStream(fileName));
		WriteBuffer output = new WriteMediaLittleEndian(outputBuffer,StaticProperties.TS_LITTLE_ENDIAN_EXPLICIT);
		
		//Macro.action2(output);
		output.writeBytes(0x00,128);
		output.writeString("DICM");
		
		if (isRead){
			createMetaFile();
		}
		
		metaFile.write(output);

		if (StaticProperties.isBigEndian(transferSyntaxUID)) {
			output = new WriteMediaBigEndian(outputBuffer,transferSyntaxUID);
		}else {
			output = new WriteMediaLittleEndian(outputBuffer,transferSyntaxUID);
		}		
		
		//XXX
		dicomSet.setLength(transferSyntaxUID,false);
		
		if (dicomSet != null) {
			//Macro.action3(dicomSet);
			dicomSet.write(output);
		}
		outputBuffer.close();			
	}

	
	/**
	 * Retrieves the data set contained in this Dicom file object.
	 */
	public DicomSet getDicomSet() {
		return dicomSet;
	}

	/**
	 * Retrieves the metaFile contained in this Dicom file object.
	 */	
	public DicomGroup getMetaFile() {
		return metaFile;
	}

	/**
	 *	Retrieves the affected SOP Class UID contained in this Dicom file object.
	 */
	public String getAffectedSOPClassUID() {
		DicomElement de = null;
		if (affectedSOPClassUID != null){
			return affectedSOPClassUID;
		} else if (metaFile != null){
			if ((de = metaFile.getElement(0x0002)) != null){
				affectedSOPClassUID = de.getValueAsString();				
			}
			return affectedSOPClassUID;
		} else if ((de = dicomSet.getElement(0x0008,0x0016)) != null){
			affectedSOPClassUID = de.getValueAsString();
			return affectedSOPClassUID;
		} else {
			return null;
		}
	}	
	
	/**
	 * Sets the affected SOP Class UID in this Dicom file object. 
	 * @param affectedSOPClassUID
	 */
	public void setAffectedSOPClassUID(String affectedSOPClassUID){
		this.affectedSOPClassUID = affectedSOPClassUID;
		createMetaFile();
	}
	/**
	 *	Retrieves the affected SOP instance UID contained in this Dicom file object.
	 */
	public String getAffectedSOPInstanceUID() {
		DicomElement de = null;
		if (affectedSOPInstanceUID != null){
			return affectedSOPInstanceUID;
		} else if (metaFile != null){
			if ((de = metaFile.getElement(0x0003)) != null){
				affectedSOPInstanceUID = de.getValueAsString();				
			}
			return affectedSOPInstanceUID;
		} else if ((de = dicomSet.getElement(0x0008,0x0018)) != null){
			affectedSOPInstanceUID = de.getValueAsString();
			return affectedSOPInstanceUID;
		} else {
			return null;
		}
	}

	/**
	 * Sets the affected SOP Instance UID in this Dicom file object.
	 * @param affectedSOPInstanceUID
	 */
	public void setAffectedSOPInstanceUID(String affectedSOPInstanceUID) {
		this.affectedSOPInstanceUID = affectedSOPInstanceUID;
		createMetaFile();
	}
	/**
	 *	Retrieves the transfer syntax UID contained in this Dicom file object.
	 */
	public String getTransferSyntaxUID() {
		DicomElement de = null;
		if (transferSyntaxUID != null){
			return transferSyntaxUID; 
		} else if (metaFile != null){
			if ((de = metaFile.getElement(0x0010)) != null){
				transferSyntaxUID = de.getValueAsString();
				return transferSyntaxUID; 
			}
		} 
		transferSyntaxUID = StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT;
		return transferSyntaxUID;
	}	

	/**
	 * Sets the transfer Syntax UID in this Dicom file object
	 * @param transferSyntaxUID
	 */
	public void setTransferSyntaxUID(String transferSyntaxUID) {
		this.transferSyntaxUID = transferSyntaxUID;
		createMetaFile();
	}
	
	public String toString() {
		StringBuffer str = new StringBuffer();
		str.append("# Dicom-File-Format"+StaticProperties.ln+StaticProperties.ln);
		if (!isOffset) {
			str.append("# No offset"+StaticProperties.ln);
		}
		if (isMetaFile){
			str.append("# Dicom-Meta-Information-Header"+StaticProperties.ln);
			str.append("# Used TransferSyntax: LittleEndianExplicit"+StaticProperties.ln);		
			str.append (metaFile);
		} else {
			str.append("# No Dicom-Meta-Information-Header"+StaticProperties.ln);
		}
		
		str.append(StaticProperties.ln+"# Dicom-Data-Set"+StaticProperties.ln);
		str.append("# Used TransferSyntax: "+transferSyntaxUID+StaticProperties.ln);
		str.append (dicomSet);
		return str.toString ();
	}
}