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
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 *
 *	The class <code>A_Abort</code> represents a Association Abort.
 *	The two relevant parameters are the source and the reason of the abort.
 *	
 *	@see A_Associate 
 *	@see A_Release
 */
final public class A_Abort
{
	private int source;
	private int reason;
	private InputStream input;
	private OutputStream output;
	
	/**
	 *  Constructs a Abort message in association.
	 *  @param associate the association
	 */	
	public A_Abort(A_Associate associate) throws IOException {
		this.input 	= associate.getInputStream();
		this.output = associate.getOutputStream();
		source = 0;
		reason = 0;
	}

	/**
	 *  Recive a Abort message.
	 */	
	public void readRQ()  throws IOException{
		int head = input.read();
		if (head == 0x07) 
			input.read(); // reserved
		input.read(); // length
		input.read();
		input.read();
		input.read();
		input.read(); // reserved
		input.read(); // reserved
		source = input.read(); // source
		reason = input.read(); // reason		
	}
	
	/**
	 *	Send a Abort message
	 */
	public void writeRQ()  throws IOException{
		output.write(0x07); // type
		output.write(0x00); // reserved
		output.write(0x00); //  length
		output.write(0x00);
		output.write(0x00);
		output.write(0x04);
		output.write(0x00); // reserved
		output.write(0x00); // reserved
		output.write(source); // reserved service user
		output.write(reason); // reserved service provider		
	}
	
	/**
	 *	Retrieve the source abort.
	 */
	public int getSource() {
		return source;
	}

	/**
	 *  Set the source field.
	 *  @param source
	 *  <p>
	 *  <ul>
	 *  <li>0 - DICOM UL service-user
	 *  <li>1 - DICOM UL service-provider
	 *  </ul>
	 */
	public void setSource(int source) {
		this.source = source;
	}


	/**
	 * Set the reason field.
	 * @param reason
	 * <p> 
	* If  the Source field has the value 2 <I>DICOM UL service provider</I> reason shall take one of the following.<p>
	* <ul>
	*<li>0 - reason-not-specified
	*<li>1 - unrecognized-PDU
	*<li>2 - unexpected-PDU
	*<li>3 - reserved
	*<li>4 - unrecognized-PDU parameter
	*<li>5 - unexpected-PDU parameter
	*<li>6 - invalid-PDU-parameter value
	* </ul> 
	*/
	public void setReason(int reason) {
		this.reason = reason;
	}
	
	/**
	 *	Retrieve the reason field
	 */
	public int getReason() {
		return reason;
	}
	
	public String toString() {
		StringBuffer str = new StringBuffer("[A_Abort]"+StaticProperties.ln);
		if (source == 0x02) {
			switch(reason){
				case 0x00:
					str.append("reason-not-specified");
				break;
				case 0x01:
					str.append("unrecognized-PDU");
				break;
				case 0x02:
					str.append("unexpected-PDU");
				break;
				case 0x04:
					str.append("unrecognized-PDU parameter");
				break;
				case 0x05:
					str.append("unexpected-PDU parameter");
				break;
				case 0x06:
					str.append("invalid-PDU-parameter value");
				break;
			}
			str.append(StaticProperties.ln);
		} 
		return str.toString ();		
	}	
}