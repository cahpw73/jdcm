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

class CodecRLE implements DCMCodec {

	private int count;
	private byte[] raw;
	private int height;
	private int width;
		
	CodecRLE() {
	}

	public void init(DicomSet dicomSet,String fromST,String toST) throws IOException{		
		height = dicomSet.getElement(0x0028,0x0010).getValueAsInt();
		width = dicomSet.getElement(0x0028,0x0011).getValueAsInt();
	}
	
	public byte[] decode(byte[] raw) throws IOException{		
		this.raw = raw;
		count = 0;
		// Read Header
		int numSegment = get4bytes();		
		for (int k = 0; k < 15; k++) {
			get4bytes();
		}
		int sizeSegment = height*width;
		byte rawSegment[] = new byte[sizeSegment*numSegment];
		int i = 0;
		for (int k = 0; k < numSegment;k++) {
			System.arraycopy(decompress(),0,rawSegment,i,sizeSegment);
			i += sizeSegment;
		} 
		return rawSegment;
	}

	public byte[] encode(byte[] raw) throws IOException {
		return null;
	}

	private int get4bytes(){
		int i = read();
		i += read() << 8;
		i += read() << 16;
		i += read() << 24;		
		return i;
	}
	
	private byte read() {		
		return raw[count++];
		
	}
	
	private byte[] decompress()  {
		int size =  width*height;
		int i = 0;		
		byte ab[] = new byte[size];
		while (i < size){
			byte b = read();
			if ((b >= 0) && (b <= 127)) {
				for (int j = 0; j < b+1;j++) {
					if (i < size) {
						ab[i++] = read(); 
					}
				}
			} else if ((b <= -1) && (b >= -127)) {
				byte b1 = read();
				for (int k = 0; k< -b+1;k++) {
					if (i < size){
						ab[i++] = b1;
					}
				}
			}
		}
		return ab;
	}
}