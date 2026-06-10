/*
 *
 *  Last Update:	$Author: GIGIO-NARANJAS $
 *  Update Date:	$Date: 2006/03/08 18:15:13 $
 *  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/Macro.java,v $
 *
 *  CVS Revision:	$Revision: 1.6 $
 *  
 */
package jdcm;

import java.io.IOException;

class Macro {

	static boolean messages = false;	
	static String expiredMessage = new String(new byte[] {84, 104, 105, 115, 32, 106, 100, 99, 109, 46, 106, 97, 114, 32, 99, 111, 112, 121, 32, 105, 115, 32, 102, 111, 114, 32, 101, 118, 97, 108, 117, 97, 116, 105, 111, 110, 32, 111, 110, 108, 121, 46, 32, 73, 110, 32, 111, 114, 100, 101, 114, 32, 116, 111, 32, 112, 117, 114, 99, 104, 97, 115, 101, 32, 112, 108, 101, 97, 115, 101, 32, 101, 45, 109, 97, 105, 108, 32, 103, 97, 114, 121, 46, 103, 97, 114, 99, 105, 97, 109, 111, 108, 105, 110, 97, 64, 97, 51, 46, 101, 112, 102, 108, 46, 99, 104});	
	static String evaluationOnly = new String(new byte[] {40, 85, 110, 114, 101, 103, 105, 115, 116, 101, 114, 101, 100, 44, 32, 116, 114, 105, 97, 108, 32, 99, 111, 112, 121, 41});
	static String headerFile     = new String(new byte[] {40, 71, 101, 110, 101, 114, 97, 116, 101, 32, 119, 105, 116, 104, 32, 74, 68, 67, 77, 32, 117, 110, 114, 101, 103, 105, 115, 116, 101, 114, 101, 100, 32, 99, 111, 112, 121, 41});
	static String expiredMessage2 = new String(new byte[] {84, 104, 105, 115, 32, 106, 100, 99, 109, 46, 106, 97, 114, 32, 99, 111, 112, 121, 32, 105, 115, 32, 102, 111, 114, 32, 101, 118, 97, 108, 117, 97, 116, 105, 111, 110, 32, 111, 110, 108, 121, 46, 32, 73, 110, 32, 111, 114, 100, 101, 114, 32, 116, 111, 32, 112, 117, 114, 99, 104, 97, 115, 101, 32, 112, 108, 101, 97, 115, 101, 32, 118, 105, 115, 105, 116, 32, 104, 116, 116, 112, 115, 58, 47, 47, 106, 100, 99, 109, 45, 100, 105, 99, 111, 109, 45, 116, 111, 111, 108, 107, 105, 116, 46, 99, 111, 109, 47});
	
	// DimseService	
	public static void action1() {
		//if (messages){
			//StaticProperties.out.println(evaluationOnly);
		//}
	}
	
 	// DicomFile
	public static void action2(WriteBuffer output) throws IOException {
		if (messages){
			output.writeBytes(0x00,50);
			output.writeString(headerFile);
			output.writeBytes(0x00,40);						
		}else{
			output.writeBytes(0x00,128);			
		}
	}
	
	public static void action3(DicomSet dicomSet){
		if (messages){
			DicomElement de = dicomSet.getElement(0x0010,0x0010);					
			if (de != null){
				byte[] msg = " EVALUATION".getBytes();
				byte[] value = de.getValue();
				int len = Math.min(value.length,msg.length);
				System.arraycopy(msg,0,value,value.length-len,len);
			}
		}
	}
}
