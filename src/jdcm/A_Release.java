/*

 *
 *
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

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 *
 *	The <code>A_Release</code> class represents a association release.
 *	@see A_Associate
 *	@see A_Abort
 */

final public class A_Release {

	private InputStream input;
	private OutputStream output;

	/**
	 *	Contructs a release request of this association
	 *  @param associate The association
	 */

	public A_Release(A_Associate associate) throws IOException {
		this.input	= associate.getInputStream();
		this.output = associate.getOutputStream();
	}

	

	/**
	 *	Receive a release message
	 */
	public void readRQ() throws IOException{
		int head = input.read();// le PDU type es deja lu au debut
		if (head == 0x05) 
			input.read(); // reserved
		input.read(); // length
		input.read(); // length
		input.read(); // length
		input.read();// length
		input.read(); // reserved
		input.read(); // reserved
		input.read(); // reserved
		input.read();// reserved
	}

	/**
	 *	Send a Release response
	 */
	public void writeRPS() throws IOException{
		output.write(0x06); 
		output.write(0x00);
		output.write(0x00); // length
		output.write(0x00);
		output.write(0x00);
		output.write(0x04);
		output.write(0x00); // reserved
		output.write(0x00);
		output.write(0x00);
		output.write(0x00);	
	}

	/**
	 *	Send a release request 
	 */
	public void writeRQ() throws IOException{	
		output.write(0x05); 
		output.write(0x00);
		output.write(0x00); // length
		output.write(0x00);
		output.write(0x00);
		output.write(0x04);
		output.write(0x00); // reserved
		output.write(0x00);
		output.write(0x00);
		output.write(0x00);			
	}

	/**
	 *	Receive a release response
	 */

	public void readRPS() throws IOException{
		input.read();  // Type packet
		input.read(); // reserved
		input.read(); // length
		input.read(); // length
		input.read(); // length
		input.read();// length
		input.read(); // reserved
		input.read(); // reserved
		input.read(); // reserved
		input.read();// reserved		
	}

	public String toString() {
		return "Release association";
	}
}