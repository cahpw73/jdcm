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

package jdcm.imageio;


import java.io.IOException;
import java.io.File;

import java.util.Locale;

import javax.imageio.ImageReader;
import javax.imageio.spi.ImageReaderSpi;

import jdcm.StaticProperties;
import jdcm.DicomFile;

public class DCMImageReaderSpi extends ImageReaderSpi {
	
	static final String vendorName = "jdcm";
	static final String version = StaticProperties.IMPLEMENTATION_VERSION;
	static final String readerClassName = "jdcm.imageio.DCMImageReader";
	static final String[] names = {"dcm"};
	static final String[] suffixes = {"dcm"};
	static final String[] MIMETypes = {"image/x-dicom"};
	static final String[] writerSpiNames = {"jdcm.imageio.DCMImageWriterSpi"};
	
	// metadata stuff
	static final boolean supportsStandardStreamMetadataFormat = false;
	static final String nativeStreamMetadataFormatName = null;
	static final String nativeStreamMetadataFormatClassName = null;
	static final String[] extraStreamMetadataFormatNames = null;
	static final String[] extraStreamMetadataFormatClassNames = null;
	static final boolean supportsStandardImageMetadataFormat = false;
	static final String nativeImageMetadataFormatName = "jdcm.imageio.DCMMetadata_1.0";
	static final String nativeImageMetadataFormatClassName = "jdcm.imageio.DCMMetadata";
	static final String[] extraImageMetadataFormatNames = null;
	static final String[] extraImageMetadataFormatClassNames = null;
  	
  	@SuppressWarnings("unchecked")
	static Class[] DCM_INPUT_TYPE = {File.class};
  	
	public DCMImageReaderSpi() {
		super(vendorName, 
				version, 
				names, 
				suffixes, 
				MIMETypes, 
				readerClassName, 
				DCM_INPUT_TYPE, 
				writerSpiNames,
				supportsStandardStreamMetadataFormat,
				nativeStreamMetadataFormatName,
				nativeStreamMetadataFormatClassName,
				extraStreamMetadataFormatNames,
				extraStreamMetadataFormatClassNames,
				supportsStandardImageMetadataFormat,
				nativeImageMetadataFormatName,
				nativeImageMetadataFormatClassName,
				extraImageMetadataFormatNames,
				extraImageMetadataFormatClassNames);				
	}
	
	public String getDescription(Locale locale) {
		return "Dicom reader JDCM";
	}
	
	public boolean canDecodeInput(Object input) throws IOException {		
		if (!(input instanceof File)){
			return false;	
		}
		try {
			@SuppressWarnings("unused")
			DicomFile dicomFile = new DicomFile((File)input);
		} catch (IOException e) {
			return false;
		}
		return true;
	}
	
	public ImageReader createReaderInstance(Object extension) {
		return new DCMImageReader(this);
	}
	
	public static void main(String[] args) {
	}	
}