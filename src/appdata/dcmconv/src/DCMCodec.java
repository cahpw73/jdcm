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

import java.io.IOException;

import jdcm.DicomSet;


// An interface providing syntax transfer transcoding capability.
// Any DICOM image may be transcoded (written to a different syntax transfer than the one it was originally stored in) simply by performing a read operation followed by a write operation.
// An ImageCodec implementation is registered with the syntax Transfer.
public interface DCMCodec{

	// Called by the jdcm with data set information. 
	// It is always called before the first time that the decode or encode method is called.
	// A implementation of ImageCodec should override this method to retrieve dataset information. 
	void init(DicomSet dicomSet,String fromST,String toST) throws IOException;
	
	// Called by the jdcm to  start its decode execution. It is called after the init method and in each image frame decoding.
	byte[] decode(byte[] raw) throws IOException;

	// Called by the jdcm to start its encode execution. It is called after the init method and in each image frame encoding.
	byte[] encode(byte[] raw) throws IOException;
}