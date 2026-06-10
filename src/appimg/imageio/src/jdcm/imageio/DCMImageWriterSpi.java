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

import javax.imageio.ImageTypeSpecifier;
import javax.imageio.spi.ImageWriterSpi;
import javax.imageio.ImageWriter;
import java.util.Locale;

import jdcm.StaticProperties;

public class DCMImageWriterSpi extends ImageWriterSpi {
	
	static final String vendorName="jdcm";
	static final String version = StaticProperties.IMPLEMENTATION_VERSION;
	static final String writerClassName = "jdcm.imageio.DCMImageWriter";
	static final String[] names = {"dcm"};	
	static final String[] suffixes = {"dcm"};
	static final String[] MIMETypes = {"image/x-dicom"};
	static final String[] readerSpiNames = {"jdcm.imageio.DCMImageReaderSpi"};
	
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
	static final Class[] DCM_OUTPUT_TYPE = {java.io.File.class};
			
	public DCMImageWriterSpi() {
		super(vendorName,version,
			names,suffixes,MIMETypes,
			writerClassName,
			DCM_OUTPUT_TYPE,
			readerSpiNames,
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
	
	public boolean canEncodeImage(ImageTypeSpecifier imageType) {
		System.out.println ("canEncodeImage");
		
		int numBands = imageType.getNumBands();
		System.out.println("numBands:"+numBands);
		
		int numComponents = imageType.getNumComponents();
		System.out.println("numComponents:"+numComponents);
		
		int bitsPerBand = imageType.getBitsPerBand(0);
		System.out.println("bitsPerBand:"+bitsPerBand);

		return (numBands == 1) || (numBands == 3);
	}
	
	public String getDescription(Locale locale) {
		return null;
	}
	
	public ImageWriter createWriterInstance(Object extension) {
		return new DCMImageWriter(this);
	}
	
}