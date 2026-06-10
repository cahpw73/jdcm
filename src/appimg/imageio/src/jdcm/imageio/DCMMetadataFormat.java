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
import javax.imageio.metadata.IIOMetadataFormatImpl;

public class DCMMetadataFormat extends IIOMetadataFormatImpl {
	
	private static DCMMetadataFormat defaultInstance = new DCMMetadataFormat();

	private DCMMetadataFormat() {
		super("DCMMetadata_1.0", CHILD_POLICY_REPEAT);
		addElement("element", "DCMMetadata_1.0", CHILD_POLICY_EMPTY);
		addAttribute("element", "tag", DATATYPE_STRING, true, null);
		addAttribute("element", "value", DATATYPE_STRING, true, null);
	}

	public boolean canNodeAppear(String elementName, ImageTypeSpecifier imageType) {
		return elementName.equals("element");
	}

	public static DCMMetadataFormat getDefaultInstance() {
		return defaultInstance;
	}
}