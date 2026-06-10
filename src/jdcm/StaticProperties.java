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


import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 *	Utility class for getting information about JDCM and for setting/getting global properties.
 *	
 */

final public class StaticProperties {

	private static Dictionary dictionary  = new Dictionary();
	private static AssociateConf associateConf = new AssociateConf(dictionary);
	
	StaticProperties() {		
	}
	
	/**
	 * <code>1.2.840.10008.1.2</code>	Implicit VR Little Endian: Default Transfer Syntax for DICOM
	 */		
	public static final String TS_LITTLE_ENDIAN_IMPLICIT	= "1.2.840.10008.1.2";
	
	/**
	 * <code>1.2.840.10008.1.2.1</code>	Explicit VR Little Endian
	 */
	public static final String TS_LITTLE_ENDIAN_EXPLICIT	= "1.2.840.10008.1.2.1";

	/**
	 * <code>1.2.840.10008.1.2.1.99</code>	Deflated Explicit VR Little Endian
	 */
	public static final String TS_LITTLE_ENDIAN_EXPLICIT_DEFLATED		= "1.2.840.10008.1.2.1.99";
	
	/**
	 * <code>1.2.840.10008.1.2.2</code>	    Explicit VR Big Endian
	 */
	public static final String TS_BIG_ENDIAN_EXPLICIT		= "1.2.840.10008.1.2.2";


	/**
	 * <code>1.2.840.10008.1.2.4.50</code>	Baseline(1)
	 */
	public static final String TS_JPEG_PROCESS_1			= "1.2.840.10008.1.2.4.50";		//	Baseline (1)
	
	/**
	 * <code>1.2.840.10008.1.2.4.51</code>	Extended(2,4)
	 */
	public static final String TS_JPEG_PROCESS_2_4			= "1.2.840.10008.1.2.4.51";		//	Extended (2, 4)
	
	/**
	 * <code>1.2.840.10008.1.2.4.57</code>  Lossless, non-hierar (14)
	 */
	public static final String TS_JPEG_PROCESS_14			= "1.2.840.10008.1.2.4.57";
	
	/**
	 * <code>1.2.840.10008.1.2.4.70</code>  Lossless, hierar., first-order pred
	 */
	public static final String TS_JPEG_LOSSLESS			= "1.2.840.10008.1.2.4.70";		//Lossless, hierar., first-order pred. 14, Select. Val. 1)
	
	/**
	 * <code>1.2.840.10008.1.2.4.80</code>	JPEG-LS Lossless Image Compression
	 */
	public static final String TS_JPEG_LS_LOSSLESS		= "1.2.840.10008.1.2.4.80";
	
	/**
	 * <code>1.2.840.10008.1.2.4.81</code>  JPEG-LS Lossy (Near-Lossless) Image Compression
	 */
	public static final String TS_JPEG_LS_LOSSY			= "1.2.840.10008.1.2.4.81";
	
	/**
	 * <code>1.2.840.10008.1.2.4.90</code>	JPEG 2000 Image Compression (Reversible)
	 */
	public static final String TS_JPEG_2000_LOSSLESS	= "1.2.840.10008.1.2.4.90";
	
	/**
	 * <code>1.2.840.10008.1.2.4.91</code> JPEG 2000 Image Compression (Irreversible)
	 */
	public static final String TS_JPEG_2000				= "1.2.840.10008.1.2.4.91";
	
	/**
	 * <code>1.2.840.10008.1.2.4.92</code> JPEG 2000 Part 2 Multi-component Image Compression (Lossless Only)
	 */
	public static final String TS_JPEG_2000_MULTI_COMPONENT_LOSSLESS	= "1.2.840.10008.1.2.4.92";
	
	/**
	 * <code>1.2.840.10008.1.2.4.93</code>	   JPEG 2000 Part 2 Multi-component Image Compression 
	 */
	public static final String TS_JPEG_2000_MULTI_COMPONENT			= "1.2.840.10008.1.2.4.93";		

	/**
	 * <code>1.2.840.10008.1.2.4.94</code>	   JPIP Referenced 
	 */
	public static final String TS_JPIP_REFERENCED			= "1.2.840.10008.1.2.4.94";
	
	/**
	 * <code>1.2.840.10008.1.2.4.95</code>	   JPIP Referenced Deflate 
	 */
	public static final String TS_JPIP_REFERENCED_DEFLATE			= "1.2.840.10008.1.2.4.95";
	
	/**
	 * <code>1.2.840.10008.1.2.5</code>	   Run Length Encoding, Lossless 
	 */
	public static final String TS_RLE_LOSSLESS			= "1.2.840.10008.1.2.5";		//Run Length Encoding, Lossless
		
	/**
	 * <code>1.2.840.10008.1.2.4.100</code> MPEG2 Main Profile @ Main Level
	 */
	public static final String TS_MPEG2					= "1.2.840.10008.1.2.4.100";
	
	/**
	 * <code>1.2.840.10008.1.2.6.1</code> RFC 2557 MIME encapsulation
	 */
	public static final String TS_RFC_2557_MIME					= "1.2.840.10008.1.2.6.1";
	
	private static String MAYOR_VERSION					= "1";
	private static String MINOR_VERSION					= "6";
	private static String PATCHES						= "4";
	
	//Verification
	/**
	 * <code>1.2.840.10008.1.1</code> Verification SOP Class
	 */
	public static final String SOPClass_Verification = "1.2.840.10008.1.1"; 

	// Infromation Model
	/**
	 *	Patient Root Query/Retrieve Information Model - MOVE SOP Class <code>1.2.840.10008.5.1.4.1.2.1.2</code> 
	 */ 
	public static final String SOPClass_PatientRootQueryRetrieveInformationModelMOVE = "1.2.840.10008.5.1.4.1.2.1.2";

	/**
	 *	<code>1.2.840.10008.5.1.4.1.2.2.2</code>.
	 *	 Study Root Query/Retrieve Information Model - MOVE SOP Class
	 */
	public static final String SOPClass_StudyRootQueryRetrieveInformationModelMOVE = "1.2.840.10008.5.1.4.1.2.2.2";	

	/**
	 *	<code>1.2.840.10008.5.1.4.1.2.3.2</code> Patient/Study Only Query/Retrieve Information Model - MOVE SOP Class
	 */
	public static final String SOPClass_PatientStudyOnlyQueryRetrieveInformationModelMOVE = "1.2.840.10008.5.1.4.1.2.3.2";

	/**
	 *	<code>1.2.840.10008.5.1.4.1.2.1.1</code> Patient Root Query/Retrieve Information Model - FIND SOP Class 
	 */
	public static final String SOPClass_PatientRootQueryRetrieveInformationModelFIND = "1.2.840.10008.5.1.4.1.2.1.1";

	/**
	 *	<code>1.2.840.10008.5.1.4.1.2.2.1</code> Study Root Query/Retrieve Information Model - FIND SOP Class
	 */
	public static final String SOPClass_StudyRootQueryRetrieveInformationModelFIND = "1.2.840.10008.5.1.4.1.2.2.1";

	/**
	 *	<code>1.2.840.10008.5.1.4.1.2.3.1</code> Patient/Study Only Query/Retrieve Information Model - FIND SOP Class
	 */
	public static final String SOPClass_PatientStudyOnlyQueryRetrieveInformationModelFIND = "1.2.840.10008.5.1.4.1.2.3.1";

	/**

	 */
	public static final String SOPClass_PatientRootQueryRetrieveInformationModelGET	= "1.2.840.10008.5.1.4.1.2.1.3";

	/**

	 */
	public static final String SOPClass_StudyRootQueryRetrieveInformationModelGET = "1.2.840.10008.5.1.4.1.2.2.3";

	/**
	 * <code>1.2.840.10008.5.1.4.1.2.3.3</code> Patient/Study Only Query/Retrieve Information Model - GET SOP Class
	 */
	public static final String SOPClass_PatientStudyOnlyQueryRetrieveInformationModelGET = "1.2.840.10008.5.1.4.1.2.3.3";

	
	// WorList
	/**
	 * <code>1.2.840.10008.5.1.4.31</code> Modality Worklist Infromation Model - FIND SOP Class
	 */
	public static final String SOPClass_ModalityWorklistInformationModelFIND	= "1.2.840.10008.5.1.4.31";

	/**

	 */
	public static final String SOPClass_GeneralPurposeWorklistInformationModelFIND	= "1.2.840.10008.5.1.4.32.1";
	
	/**
	 *  General Purpose Worklist Management Meta SOP Class.    <code>1.2.840.10008.5.1.4.32</code>
	 */
	public static final String MetaSOPClass_GeneralPurposeWorklistInformationModelFIND	= "1.2.840.10008.5.1.4.32";
	
	
	// Print
	
	/**
	 * <code>1.2.840.10008.5.1.1.15</code> BasicAnnotationBox 
	 */
	public static final String SOPClass_BasicAnnotationBox = "1.2.840.10008.5.1.1.15";
	
	/**
	 *  Basic Grayscale Print Management Meta SOP Class.  <code>1.2.840.10008.5.1.1.9</code>
	 */
	public static final String MetaSOPClass_BasicGrayscalePrintManagement = "1.2.840.10008.5.1.1.9";

	/**
	* <code>1.2.840.10008.5.1.1.1</code> Basic Film Session SOP Class 
	*/
	public static final String SOPClass_BasicFilmSession = "1.2.840.10008.5.1.1.1";
	
	/**
	 *<code>1.2.840.10008.5.1.1.2</code> Basic Film Box SOP Class 
	 */
	public static final String SOPClass_BasicFilmBox = "1.2.840.10008.5.1.1.2";
	
	/**
	 * <code>1.2.840.10008.5.1.1.16</code> Printer SOP Class
	 */
	public static final String SOPClass_Printer = "1.2.840.10008.5.1.1.16";
	
	/**
	 * <code>1.2.840.10008.5.1.1.4</code> Basic Grayscale Image Box SOP Class 
	 */
	public static final String SOPClass_BasicGrayscaleImageBox = "1.2.840.10008.5.1.1.4";
	
	/**
	 * <code>1.2.840.10008.5.1.1.18</code> Basic Color Print Management Meta SOP Class
	 */
	public static final String MetaSOPClass_BasicColorPrintManagement = "1.2.840.10008.5.1.1.18";
	
	/**
	 * <code>1.2.840.10008.5.1.1.4.1</code> Basic Color Image Box SOP Class
	 */
	public static final String SOPClass_BasicColorImageBox = "1.2.840.10008.5.1.1.4.1";
	
	/**
	 * <code>1.2.840.10008.5.1.1.32</code> Pull Stored Print Management Meta SOP Class
	 */
	public static final String MetaSOPClass_PullStoredPrintManagement = "1.2.840.10008.5.1.1.32";
	
	/**
	 * <code>1.2.840.10008.5.1.1.31</code> Pull Print Request SOP Class 
	 */
	public static final String SOPClass_PullPrintRequest = "1.2.840.10008.5.1.1.31";
	/**
	 * <code>1.2.840.10008.5.1.1.14</code> Print Job SOP Class  
	 */
	public static final String SOPClass_PrintJobSOPClass = "1.2.840.10008.5.1.1.14";
	
	/**
	 * <code>1.2.840.10008.5.1.1.17</code> Printer SOP Instance: Well-known Printer SOP Instance
	 */
	public static final String SOPInstance_Printer = "1.2.840.10008.5.1.1.17";
	
	/**
	 * <code>1.2.840.10008.5.1.1.16.376</code> Printer Configuration Retrieval SOP Class
	 */
	public static final String SOPClass_PrinterConfigurationRetrieval = "1.2.840.10008.5.1.1.16.376";
	
	/**
	 * <code>1.2.840.10008.5.1.1.17.376</code> Printer Configuration Retrieval SOP Instance: Well-known Printer SOP Instance
	 */
	public static final String SOPInstance_PrinterConfigurationRetrieval = "1.2.840.10008.5.1.1.17.376";
	
	/**
	 * <code>1.2.840.10008.5.1.1.22</code> VOI LUT Box SOP Class
	 */
	public static final String SOPClass_VOILUTBox = "1.2.840.10008.5.1.1.22";

	/**
	 * <code>1.2.840.10008.5.1.1.23</code> PresentationLUT SOP Class 
	 */
	public static final String SOPClass_PresentationLUT = "1.2.840.10008.5.1.1.23";
	
	/**
	 * <code>1.2.840.10008.5.1.1.24.1</code> Basic Print Image Overlay Box SOP Class
	 */
	public static final String SOPClass_BasicPrintImageOverlayBox = "1.2.840.10008.5.1.1.24.1";
	
	// Storage
	/**
	 * <code>1.2.840.10008.5.1.1.27</code> Stored Print Storage SOP Class 
	 */
	public static final String SOPClass_StoredPrintStorage = "1.2.840.10008.5.1.1.27";
	 
	/**
	 * <code>1.2.840.10008.5.1.1.29</code> Hardcopy Grayscale Image Storage SOP Class  
	 */
	public static final String SOPClass_HardcopyGrayscaleImageStorage = "1.2.840.10008.5.1.1.29";

	/**
	 * <code>1.2.840.10008.5.1.1.30</code> Hardcopy Color Image Storage SOP Class
	 */
	public static final String SOPClass_HardcopyColorImageStorage = "1.2.840.10008.5.1.1.30";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.1</code> Computed Radiography Image Storage SOP Class   
	 */
	public static final String SOPClass_ComputedRadiographyImageStorage = "1.2.840.10008.5.1.4.1.1.1";

	/**

	 */
	public static final String SOPClass_DigitalXRayImageStorageForPresentation = "1.2.840.10008.5.1.4.1.1.1.1";


	/**

	 */
	public static final String SOPClass_DigitalXRayImageStorageForProcessing = "1.2.840.10008.5.1.4.1.1.1.1.1";

	/**

	 */
	public static final String SOPClass_DigitalMammographyXRayImageStorageForPresentation = "1.2.840.10008.5.1.4.1.1.1.2";
	
	/**

	 */
	public static final String SOPClass_DigitalMammographyXRayImageStorageForProcessing = "1.2.840.10008.5.1.4.1.1.1.2.1";

	/**

	 */
	public static final String SOPClass_DigitalIntraoralXRayImageStorageForPresentation = "1.2.840.10008.5.1.4.1.1.1.3";
	
	/**

	 */
	public static final String SOPClass_DigitalIntraoralXRayImageStorageForProcessing = "1.2.840.10008.5.1.4.1.1.1.3.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.2</code> CT Image Storage SOP Class    
	 */
	public static final String SOPClass_CTImageStorage = "1.2.840.10008.5.1.4.1.1.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.2.1</code> Enhanced CT Image Storage SOP Class    
	 */
	public static final String SOPClass_EnhancedCTImageStorage = "1.2.840.10008.5.1.4.1.1.2.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.3.1</code> Ultrasound Multi-frame Image Storage SOP Class    
	 */
	public static final String SOPClass_UltrasoundMultiframeImageStorage = "1.2.840.10008.5.1.4.1.1.3.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.4</code> MR Image Storage SOP Class    
	 */
	public static final String SOPClass_MRImageStorage = "1.2.840.10008.5.1.4.1.1.4";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.4.1</code> Enhanced MR Image Storage SOP Class    
	 */
	public static final String SOPClass_EnhancedMRImageStorage = "1.2.840.10008.5.1.4.1.1.4.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.4.2</code> MR Spectroscopy Storage SOP Class    
	 */
	public static final String SOPClass_MRSpectroscopyStorage = "1.2.840.10008.5.1.4.1.1.4.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.6.1</code> Ultrasound Image Storage SOP Class
	 */
	public static final String SOPClass_UltrasoundImageStorage = "1.2.840.10008.5.1.4.1.1.6.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.7</code>. Secondary Capture Image Storage SOP Class
	 */
	public static final String SOPClass_SecondaryCaptureImageStorage = "1.2.840.10008.5.1.4.1.1.7";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.7.1</code>. Multi-frame Single Bit Secondary Capture Image Storage SOP Class
	 */
	public static final String SOPClass_MultiframeSingleBitSecondaryCaptureImageStorage = "1.2.840.10008.5.1.4.1.1.7.1"; 
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.7.2</code>. Multi-frame Grayscale Byte Secondary Capture Image Storage SOP Class
	 */
	public static final String SOPClass_MultiframeGrayscaleByteSecondaryCaptureImageStorage = "1.2.840.10008.5.1.4.1.1.7.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.7.3</code>. Multi-frame Grayscale Word Secondary Capture Image Storage SOP Class
	 */
	public static final String SOPClass_MultiframeGrayscaleWordSecondaryCaptureImageStorage = "1.2.840.10008.5.1.4.1.1.7.3";

	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.7.4</code> Multi-frame True Color Secondary Capture Image Storage SOP Class
	 */
	public static final String SOPClass_MultiframeTrueColorSecondaryCaptureImageStorage = "1.2.840.10008.5.1.4.1.1.7.4";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.8</code> Standalone Overlay Storage SOP Class
	 */
	public static final String SOPClass_StandaloneOverlayStorage = "1.2.840.10008.5.1.4.1.1.8";

	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.9</code> Standalone Curve Storage SOP Class
	 */
	public static final String SOPClass_StandaloneCurveStorage = "1.2.840.10008.5.1.4.1.1.9";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.9.1.1</code>. 12-lead ECG Waveform Storage SOP Class
	 */
	public static final String SOPClass_12leadECGWaveformStorage = "1.2.840.10008.5.1.4.1.1.9.1.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.9.1.2</code> General ECG Waveform Storage SOP Class
	 */
	public static final String SOPClass_GeneralECGWaveformStorage = "1.2.840.10008.5.1.4.1.1.9.1.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.9.1.3</code> Ambulatory ECG Waveform Storage SOP Class
	 */
	public static final String SOPClass_AmbulatoryECGWaveformStorage = "1.2.840.10008.5.1.4.1.1.9.1.3";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.9.2.1</code> Hemodynamic Waveform Storage SOP Class
	 */
	public static final String SOPClass_HemodynamicWaveformStorage = "1.2.840.10008.5.1.4.1.1.9.2.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.9.3.1</code> Cardiac Electrophysiology Waveform Storage SOP Class
	 */
	public static final String SOPClass_CardiacElectrophysiologyWaveformStorage = "1.2.840.10008.5.1.4.1.1.9.3.1";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.9.4.1</code> Basic Voice Audio Waveform Storage SOP Class 
	 */
	public static final String SOPClass_BasicVoiceAudioWaveformStorage = "1.2.840.10008.5.1.4.1.1.9.4.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.10</code> Standalone Modality LUT Storage SOP Class 
	 */
	public static final String SOPClass_StandaloneModalityLUTStorage = "1.2.840.10008.5.1.4.1.1.10";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.11</code> Standalone VOI LUT Storage SOP Class 
	 */
	public static final String SOPClass_StandaloneVOILUTStorage = "1.2.840.10008.5.1.4.1.1.11";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.11.1</code> Grayscale Softcopy Presentation State Storage SOP Class 
	 */
	public static final String SOPClass_GrayscaleSoftcopyPresentationStateStorage = "1.2.840.10008.5.1.4.1.1.11.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.12.1</code> X-Ray Angiographic Image Storage SOP Class 
	 */
	public static final String SOPClass_XRayAngiographicImageStorage = "1.2.840.10008.5.1.4.1.1.12.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.12.2</code> X-Ray Radiofluoroscopic Image Storage SOP Class 
	 */
	public static final String SOPClass_XRayRadiofluoroscopicImageStorage = "1.2.840.10008.5.1.4.1.1.12.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.20</code> Nuclear Medicine Image Storage SOP Class	 
	 */
	public static final String SOPClass_NuclearMedicineImageStorage = "1.2.840.10008.5.1.4.1.1.20";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.66</code> Raw Data Storage SOP Class 
	 */
	public static final String SOPClass_RawDataStorage = "1.2.840.10008.5.1.4.1.1.66";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.66.1</code> Spatial Registration Storage SOP Class 
	 */
	public static final String SOPClass_SpatialRegistrationStorage = "1.2.840.10008.5.1.4.1.1.66.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.66.2</code> Spatial Fiducials Storage SOP Class 
	 */
	public static final String SOPClass_SpatialFiducialsStorage = "1.2.840.10008.5.1.4.1.1.66.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.66.3</code> Deformable Spatial Registration SOP Class 
	 */
	public static final String SOPClass_DeformableSpatialRegistration = "1.2.840.10008.5.1.4.1.1.66.3";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.66.4</code> Segmentation Storage SOP Class 
	 */
	public static final String SOPClass_SegmentationStorage = "1.2.840.10008.5.1.4.1.1.66.4";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.1</code> VL Endoscopic Image Storage SOP Class 
	 */
	public static final String SOPClass_VLEndoscopicImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.1.1</code> Video Endoscopic Image Storage SOP Class 
	 */
	public static final String SOPClass_VideoEndoscopicImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.1.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.2</code> VL Microscopic Image Storage SOP Class 
	 */
	public static final String SOPClass_VLMicroscopicImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.2.1</code> Video Microscopic Image Storage SOP Class
	 */
	public static final String SOPClass_VideoMicroscopicImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.2.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.3</code> VL Slide-Coordinates Microscopic Image Storage SOP Class
	 */
	public static final String SOPClass_VLSlideCoordinatesMicroscopicImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.3";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.4</code> VL Photographic Image Storage SOP Class
	 */
	public static final String SOPClass_VLPhotographicImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.4";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.4.1</code> Video Photographic Image Storage SOP Class
	 */
	public static final String SOPClass_VideoPhotographicImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.4.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.5.1</code> Ophthalmic Photography 8 Bit Image Storage SOP Class
	 */
	public static final String SOPClass_OphthalmicPhotography8BitImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.5.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.5.2</code> Ophthalmic Photography 16 Bit Image Storage SOP Class
	 */
	public static final String SOPClass_OphthalmicPhotography16BitImageStorage = "1.2.840.10008.5.1.4.1.1.77.1.5.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.77.1.5.3</code> Stereometric Relationship Storage SOP Class
	 */
	public static final String SOPClass_StereometricRelationshipStorage = "1.2.840.10008.5.1.4.1.1.77.1.5.3";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.88.11</code> Basic Text SR SOP Class
	 */
	public static final String SOPClass_BasicTextSR = "1.2.840.10008.5.1.4.1.1.88.11";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.88.22</code> Enhanced SR SOP Class
	 */
	public static final String SOPClass_EnhancedSR = "1.2.840.10008.5.1.4.1.1.88.22";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.88.33</code> Comprehensive SR SOP Class
	 */
	public static final String SOPClass_ComprehensiveSR = "1.2.840.10008.5.1.4.1.1.88.33";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.88.40</code> Procedure Log Storage SOP Class
	 */
	public static final String SOPClass_ProcedureLogStorage = "1.2.840.10008.5.1.4.1.1.88.40";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.88.50</code> Mammography CAD SR SOP Class
	 */
	public static final String SOPClass_MammographyCADSR = "1.2.840.10008.5.1.4.1.1.88.50";

	/**
	 * <code>	1.2.840.10008.5.1.4.1.1.88.59</code> Key Object Selection Document SOP Class
	 */
	public static final String SOPClass_KeyObjectSelectionDocument = "1.2.840.10008.5.1.4.1.1.88.59";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.88.65</code> Chest CAD SR SOP Class
	 */
	public static final String SOPClass_ChestCADSR = "1.2.840.10008.5.1.4.1.1.88.65";

	/**
	 * <code>	1.2.840.10008.5.1.4.1.1.128</code> Positron Emission Tomography Image Storage SOP Class
	 */
	public static final String SOPClass_PositronEmissionTomographyImageStorage = "1.2.840.10008.5.1.4.1.1.128";

	/**
	 * <code>	1.2.840.10008.5.1.4.1.1.129</code> Standalone PET Curve Storage SOP Class
	 */
	public static final String SOPClass_StandalonePETCurveStorage = "1.2.840.10008.5.1.4.1.1.129";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.1</code> RT Image Storage SOP Class
	 */
	public static final String SOPClass_RTImageStorage = "1.2.840.10008.5.1.4.1.1.481.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.2</code> RT Dose Storage SOP Class
	 */
	public static final String SOPClass_RTDoseStorage = "1.2.840.10008.5.1.4.1.1.481.2";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.3</code> RT Structure Set Storage SOP Class
	 */
	public static final String SOPClass_RTStructureSetStorage = "1.2.840.10008.5.1.4.1.1.481.3";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.4</code> RT Beams Treatment Record Storage SOP Class
	 */
	public static final String SOPClass_RTBeamsTreatmentRecordStorage = "1.2.840.10008.5.1.4.1.1.481.4";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.5</code> RT Plan Storage SOP Class
	 */
	public static final String SOPClass_RTPlanStorage = "1.2.840.10008.5.1.4.1.1.481.5";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.6</code> RT Brachy Treatment Record Storage SOP Class
	 */
	public static final String SOPClass_RTBrachyTreatmentRecordStorage = "1.2.840.10008.5.1.4.1.1.481.6";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.7</code>RT Treatment Summary Record Storage SOP Class
	 */
	public static final String SOPClass_RTTreatmentSummaryRecordStorage = "1.2.840.10008.5.1.4.1.1.481.7";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.11.2</code>Color Softcopy Presentation State Storage SOP Class
	 */
	public static final String SOPClass_ColorSoftcopyPresentationStateStorage = "1.2.840.10008.5.1.4.1.1.11.2";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.11.3</code>Pseudo-Color Softcopy Presentation State Storage SOP Class
	 */
	public static final String SOPClass_PseudoColorSoftcopyPresentationStateStorage = "1.2.840.10008.5.1.4.1.1.11.3";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.11.4</code>Blending Softcopy Presentation State Storage SOP Class
	 */
	public static final String SOPClass_BlendingSoftcopyPresentationStateStorage = "1.2.840.10008.5.1.4.1.1.11.4";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.12.1.1</code>Enhanced XA Image Storage
	 */
	public static final String SOPClass_EnhancedXAImageStorage = "1.2.840.10008.5.1.4.1.1.12.1.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.12.2.1</code>Enhanced XRF Image Storage
	 */
	public static final String SOPClass_EnhancedXRFImageStorage = "1.2.840.10008.5.1.4.1.1.12.2.1";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.67</code>Real World Value Mapping Storage
	 */
	public static final String SOPClass_RealWorldValueMappingStorage = "1.2.840.10008.5.1.4.1.1.67";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.88.67</code>X-Ray Radiation Dose SR
	 */
	public static final String SOPClass_XRayRadiationDoseSR = "1.2.840.10008.5.1.4.1.1.88.67";
	
	/**
	 * <code>1.2.840.10008.5.1.4.1.1.104.1</code>Encapsulated PDF Storage
	 */
	public static final String SOPClass_EncapsulatedPDFStorage = "1.2.840.10008.5.1.4.1.1.104.1";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.8</code>RT Ion Plan Storage
	 */
	public static final String SOPClass_RTIonPlanStorage = "1.2.840.10008.5.1.4.1.1.481.8";

	/**
	 * <code>1.2.840.10008.5.1.4.1.1.481.9</code>RT Ion Beams Treatment Record Storage
	 */
	public static final String SOPClass_RTIonBeamsTreatmentRecordStorage = "1.2.840.10008.5.1.4.1.1.481.9";
	
	
	//MEDIA STORAGE DIRECTORY
	/**
	 * <code>1.2.840.10008.1.3.10</code> Media Storage Directory Storage SOP Class
	 */
	public static final String SOPClass_MediaStorageDirectoryStorage = "1.2.840.10008.1.3.10";
	
	//STUDY CONTENT NOTIFICATION
	/**
	 * <code>1.2.840.10008.1.9</code>	Basic Study Content Notification SOP Class
	 */
	public static final String SOPClass_BasicStudyContentNotification = "1.2.840.10008.1.9";
	
	//PATIENT MANAGEMENT
	/**
	 * <code>1.2.840.10008.3.1.2.1.4</code> Detached Patient Management Meta SOP Class 
	 */
	public static final String MetaSOPClass_DetachedPatientManagement = "1.2.840.10008.3.1.2.1.4";
	
	/**
	 *<code>1.2.840.10008.3.1.2.1.1</code> Detached Patient Management SOP Class 
	 */
	public static final String SOPClass_DetachedPatientManagement = "1.2.840.10008.3.1.2.1.1";
	
	/**
	 *<code>1.2.840.10008.3.1.2.2.1</code> Detached Visit Management SOP Class 
	 */
	public static final String SOPClass_DetachedVisitManagement = "1.2.840.10008.3.1.2.2.1";

	//STUDY MANAGEMENT SERVICE CLASS
	/**
	 * <code>1.2.840.10008.3.1.2.5.5</code> Detached Study Management Meta SOP Class
	 */
	public static final String MetaSOPClass_DetachedStudyManagement = "1.2.840.10008.3.1.2.5.5";
	
	/**
	 * <code>1.2.840.10008.3.1.2.3.1</code> Detached Study Management SOP Class
	 */
	public static final String SOPClass_DetachedStudyManagement= "1.2.840.10008.3.1.2.3.1";

	/**
	 * <code>1.2.840.10008.3.1.2.3.2</code> Study Component Management SOP Class
	 */
	public static final String SOPClass_StudyComponentManagement = "1.2.840.10008.3.1.2.3.2";

	/**
	 * <code>1.2.840.10008.3.1.2.3.3</code> Modality Performed Procedure Step SOP Class
	 */
	public static final String SOPClass_ModalityPerformedProcedureStep = "1.2.840.10008.3.1.2.3.3";

	/**
	 * <code>1.2.840.10008.3.1.2.3.4</code> Modality Performed Procedure Step Retrieve SOP Class
	 */
	public static final String SOPClass_ModalityPerformedProcedureStepRetrieve= "1.2.840.10008.3.1.2.3.4";

	/**
	 * <code>1.2.840.10008.3.1.2.3.5</code> Modality Performed Procedure Step Notification SOP Class
	 */
	public static final String SOPClass_ModalityPerformedProcedureStepNotification = "1.2.840.10008.3.1.2.3.5";

	/**
	 * <code>1.2.840.10008.3.1.2.6.1</code> Detached Interpretation Management SOP Class
	 */
	public static final String SOPClass_DetachedInterpretationManagement = "1.2.840.10008.3.1.2.6.1";

	/**
	 * <code>1.2.840.10008.5.1.4.32.2</code> General Purpose Scheduled Procedure Step SOP Class
	 */
	public static final String SOPClass_GeneralPurposeScheduledProcedureStep = "1.2.840.10008.5.1.4.32.2";

	/**
	 * <code>1.2.840.10008.5.1.4.32.3</code> General Purpose Performed Procedure Step SOP Class
	 */
	public static final String SOPClass_GeneralPurposePerformedProcedureStep = "1.2.840.10008.5.1.4.32.3";

	//RESULTS MANAGEMENT SERVICE CLASS
	/**
	 * <code>1.2.840.10008.3.1.2.5.4</code> Detached Results Management Meta SOP Class
	 */
	public static final String MetaSOPClass_DetachedResultsManagement = "1.2.840.10008.3.1.2.5.4";
	
	/**
	 * <code>1.2.840.10008.3.1.2.5.1</code> Detached Results Management SOP Class
	 */
	public static final String SOPClass_DetachedResultsManagement= "1.2.840.10008.3.1.2.5.1";

	//STORAGE COMMITMENT SERVICE
	/**
	 * <code>1.2.840.10008.1.20.1</code> Storage Commitment Push Model SOP Class
	 */
	public static final String SOPClass_StorageCommitmentPushModel = "1.2.840.10008.1.20.1";
	
	/**
	 *<code>1.2.840.10008.1.20.1.1</code> Storage Commitment Push Model SOP Instance 
	 */
	public static final String  SOPInstance_StorageCommitmentPushModel = "1.2.840.10008.1.20.1.1";
	
	/**
	 * <code>1.2.840.10008.5.1.1.25</code> Print Queue SOP Instance:  Well-known Print Queue SOP Instance
	 */
	public static final String SOPInstance_PrintQueue = "1.2.840.10008.5.1.1.25";

	/**
	 * <code>1.2.840.10008.5.1.1.26</code> Print Queue Management SOP Class 
	 */
	public static final String SOPClass_PrintQueueManagement = "1.2.840.10008.5.1.1.26";

	/**
	 * <code>1.2.840.10008.1.40</code> Procedural Event Logging SOP  Class 
	 */
	public static final String SOPClass_ProceduralEventLogging = "1.2.840.10008.1.40";

	/**
	 * <code>1.2.840.10008.1.40.1</code> Procedural Event Logging SOP Instance
	 */
	public static final String SOPInstance_ProceduralEventLogging = "1.2.840.10008.1.40.1";

	// Relevant Patient Information Query Service Class
	/**
	 * <code>1.2.840.10008.5.1.4.37.1</code> General Relevant Patient Information Query
	 */
	public static final String SOPClass_GeneralRelevantPatientInformationQuery = "1.2.840.10008.5.1.4.37.1";

	/**
	 * <code>1.2.840.10008.5.1.4.37.2</code> Breast Imaging Relevant Patient Information Query SOP Class 
	 */
	public static final String SOPClass_BreastImagingRelevantPatientInformationQuery = "1.2.840.10008.5.1.4.37.2";

	/**
	 * <code>1.2.840.10008.5.1.4.37.3</code> Cardiac Relevant Patient Information Query SOP Class
	 */
	public static final String SOPClass_CardiacRelevantPatientInformationQuery = "1.2.840.10008.5.1.4.37.3";

	//INSTANCE AVAILABILITY NOTIFICATION SERVICE CLASS
	/**
	 *<code>1.2.840.10008.5.1.4.33</code> Instance Availability Notification SOP Class 
	 */
	public static final String SOPClass_InstanceAvailabilityNotification = "1.2.840.10008.5.1.4.33";
	
	//MEDIA CREATION MANAGEMENT SERVICE CLASS
	/**
	 * <code>1.2.840.10008.5.1.1.33</code> Media Creation Management SOP Class UID 
	 */
	public static final String SOPClass_MediaCreationManagement = "1.2.840.10008.5.1.1.33";
	
	
	/**
	 *	AETitle  <code>(default: JDCM)</code>
	 */
	public static String AET 						= "JDCM";

	/**
	 * This is the organsation root used
	 */
	public static String ORG_ROOT = "1.2.68.0."+MAYOR_VERSION+"."+MINOR_VERSION+"."+PATCHES;

	/**
	 *	Implementation Class UID
	 */

	public static String IMPLEMENTATION_CLASS		= "1.2.68.0."+MAYOR_VERSION+"."+MINOR_VERSION+"."+PATCHES+".0";	

	/**
	 *	Implementation version UID
	 */
	public static String IMPLEMENTATION_VERSION		= "JDCM-V"+MAYOR_VERSION+"."+MINOR_VERSION+"."+PATCHES;
	
	/**
	 * DICOM Application Context Name
	 */
	public final static String APPLICATION_CONTEXT 				= "1.2.840.10008.3.1.1.1";

	/**
	 *	VERBOSE <code>(default: false)</code>
	 */
	public static boolean VERBOSE = false;

	/**
	 * Maximun Length Receive <code>(default: 16384)</code>
	 */
	public static int MAXIMUN_LENGTH = 16384;
	
	static int MAXIMUN_LENGTH_PEER   = 16384;
	
	static String ln = System.getProperty("line.separator");

	/**
	 * Print logout to a print-stream <code>(Default: System.out)</code> 
	 */
	public static PrintStream out = System.out;
	
	static boolean isLittleEndian(String syntaxTransfer){
		return !isBigEndian(syntaxTransfer);
	}

	static boolean isEncapsulated(String syntaxTransfer){
		return !(TS_LITTLE_ENDIAN_IMPLICIT.equals(syntaxTransfer) || TS_LITTLE_ENDIAN_EXPLICIT.equals(syntaxTransfer) || TS_BIG_ENDIAN_EXPLICIT.equals(syntaxTransfer) || TS_LITTLE_ENDIAN_EXPLICIT_DEFLATED.equals(syntaxTransfer));
	}

	static boolean isExplicit(String syntaxTransfer){
		return !isImplicit(syntaxTransfer);
	}

	static boolean isImplicit(String syntaxTransfer){
		return (TS_LITTLE_ENDIAN_IMPLICIT.equals(syntaxTransfer));
	}

	static boolean isBigEndian(String syntaxTransfer){
		return (TS_BIG_ENDIAN_EXPLICIT.equals(syntaxTransfer));
	}  

	/**
	 * Retrieve the Data Element description specified by group and element.
	 */
	public static String getDescription(int group,int element) {
		return dictionary.getDescription(group,element);
	}
	
	/**
	 * Retrieve the value represenation Data Element specified by group and element.   
	 */
	public static String getVR(int group,int element) {
		return dictionary.getVR(group,element);
	}

	/**
	 * Retrieve the UID descritption as defined in the dictionary properties
	 * @param UID
	 * @return description
	 */
	public static String getUIDDescription(String UID){
		if (UID == null){
			return "";
		}
		UID = UID.trim();		
		if ("".equals(UID)){
			return "";			
		}
		String res = dictionary.getProperty(UID);
		if (res == null)
			return "["+UID+"]";
		else 
			return "="+res;
	}
	
	static String getProperty(String key,String def){
		return dictionary.getProperty(key,def);
	}
	
	/**
	 * Retrieve a new UID
	 */
	public static String UIDGenerator(){
		return Dictionary.UIDGenerator();
	}
	
	
	/**
	 * Set private dictionary
	 * @param fileName path to private dictionary
	 */
	public static void setPrivateDictionary(String fileName) throws IOException {
		dictionary.setPrivateDictionary(fileName);
	}
	
	/**
	 * Set association configuration 
	 * @param fileName path to association configuration 
	 */
	public static void setAssociateConf(String fileName) throws IOException {
		FileInputStream file = new FileInputStream(fileName);
		associateConf.setAssociateConf(file);
	}
}