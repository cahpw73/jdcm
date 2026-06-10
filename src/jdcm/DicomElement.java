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
import java.io.EOFException;
import java.util.ArrayList;


/**
 * This class encapsulates a DICOM data element.
 * A DICOM Data Element represents a specifically identified piece of information that has an group and element number, a Value Representation (VR) and a Value Multiplicity(VM).
 * @see DicomSequence
 */

final public class DicomElement {

	private int group = 0;
	private int element = 0;
	private String vr;
	private int lengthValue = 0;
	private byte[] value;	
	private ArrayList<Object> values = new ArrayList<Object>();
	private boolean isNull;	
	private boolean undefined = false;
	private String syntaxTransfer = StaticProperties.TS_LITTLE_ENDIAN_IMPLICIT;;
	
	private DicomSequence sequence 	= null;	

	DicomElement(ReadBuffer input) throws IOException{
		undefined	= false;
		isNull 		= false;		
		syntaxTransfer = input.getSyntaxTransfer();
		group = input.read2Int();
		if (group == 0x0000FFFF) {
			isNull = true;	
			throw new EOFException(); // Reaching end of file				
		} else  {
			element = input.read2Int();
				
			if (StaticProperties.isExplicit(syntaxTransfer)){
				vr = input.readString(2);
				if (vr.equals("OF") || vr.equals("OB") || vr.equals("OW") || vr.equals("SQ") || vr.equals("UN")){
					input.readString(2);
					lengthValue = input.read4Int();
					undefined = (lengthValue == 0xFFFFFFFF);
				} else if (vr.equals("UT")){
					input.readString(2);
					lengthValue = input.read4Int();
					undefined = false;					
				} else {
					
					lengthValue = input.read2Int();	
					undefined = (lengthValue == 0x0000FFFF);
				}
			} else {
				lengthValue = input.read4Int();		
				undefined = (lengthValue == 0xFFFFFFFF);				
				vr = getVR();				
			}

			if (vr.equals("SQ")) {
				if(undefined) {
					sequence = new DicomSequence(input);
					lengthValue = sequence.getLength(syntaxTransfer);
				} else {
					sequence = new DicomSequence(input,lengthValue,true);
					lengthValue = sequence.getLength(syntaxTransfer);
				}
			} else if(StaticProperties.isEncapsulated(syntaxTransfer) && (group == 0x7FE0) && (element ==0x0010)) {
				sequence = new DicomSequence(input,lengthValue,3.14);	
				lengthValue = sequence.getLength(syntaxTransfer);				
			} else {
				if (undefined) {
					sequence = new DicomSequence(input);
					lengthValue = sequence.getLength(syntaxTransfer);					
				}else {	
					value = input.readBytes(lengthValue);
				}
			}
		}
	}

	/**
	 *	Constructs a Dicom Element with a group, element numbers, Value Representation (VR) and a single <code>int</code> value.
	 *	@param group
	 *	@param element
	 *	@param vr	SL,UL,IS,US,SS 
	 *	@param value
	 */
	public DicomElement(int group,int element,String vr,int value) {		
		this.group 		= group;
		this.element	= element;
		
		String tmpVR = StaticProperties.getVR(group,element);
		if (tmpVR.equals(""))
			this.vr = vr;
		else 
			this.vr = tmpVR;
								
		if (!isVRInt())
			new IllegalArgumentException("vr is not equal SL,UL,IS US SS");

		setValue(value);
	}

	/**
	 *	Constructs a Dicom Element with a group, element numbers, Value Representation (VR) and a mutiple <code>int</code> values.
	 *	@param group
	 *	@param element
	 *	@param vr	SL,UL,IS,US,SS 
	 *	@param value
	 */
	public DicomElement(int group,int element,String vr,int[] value) {
		this.group = group;
		this.element = element;
		
		String tmpVR = StaticProperties.getVR(group,element);		
		if (tmpVR.equals("") || (tmpVR.length() >2))
			this.vr = vr;
		else 
			this.vr = tmpVR;

		if (!isVRInt())
			new IllegalArgumentException("vr is not equal SL,UL,IS US SS");
		
		if (value != null)
			setValue(value);
	}

	/**
	 *	Constructs a Dicom Element with a group, element numbers, Value Representation (VR) and a array byte <code>byte[]</code> value.
	 *	@param group
	 *	@param element
	 *	@param vr	OB,OW,AT
	 *	@param value
	 */
	public DicomElement(int group,int element,String vr,byte[] value) {
		this.group 		= group;
		this.element 	= element;
		this.vr = vr;

		if (!isVRByte()) 
			new IllegalArgumentException("vr is not equal OB,OW,AT");
		
		if (value != null)
			setValue(value);
	}

	/**
	 *	Constructs a Dicom Element with a group, element numbers, Value Representation (VR) and a <code>String</code> value.
	 *	@param group
	 *	@param element
	 *	@param vr AE,AS,CS,DS,IS,LO,LT,PN,SH,SS,ST,UI,UN,UT,DT,DA,TM,AT 
	 *	@param value
	 */
	public DicomElement(int group,int element,String vr,String value) {
		this.group 		= group;
		this.element 	= element;

		String tmpVR = StaticProperties.getVR(group,element);		
		if (tmpVR.equals(""))
			this.vr = vr;
		else 
			this.vr = tmpVR;
		
		if (!isVRString())
			new IllegalArgumentException("vr is not equal AE,AS,CS,DS,IS,LO,LT,PN,SH,SS,ST,UI,UN,UT,DT,DA,TM");
		
		if (value != null)
			setValue(value);	
	}
	
	/**
	 *	Constructs a Dicom Element with a group, element numbers, Value Representation (VR) and a multiple <code>String</code> value.
	 * @param group
	 * @param element
	 * @param vr AE,AS,CS,DS,IS,LO,LT,PN,SH,SS,ST,UI,UN,UT,DT,DA,TM,AT
	 * @param value
	 */
	public DicomElement(int group,int element,String vr,String[] value) {
		this.group 		= group;
		this.element 	= element;

		String tmpVR = StaticProperties.getVR(group,element);		
		if (tmpVR.equals(""))
			this.vr = vr;
		else 
			this.vr = tmpVR;

		if (!isVRString())
			new IllegalArgumentException("vr is not equal AE,AS,CS,DS,IS,LO,LT,PN,SH,SS,ST,UI,UN,UT,DT,DA,TM,SL,UL,IS,US,SS");
		
		if (value != null)		
			setValue(value);		
	}

	/**
	 * Constructs a Dicom Element with a group, element numbers, Value Representation (VR) and a <code>double</code> value.
	 * @param group
	 * @param element
	 * @param vr FL,FD,OF
	 * @param value
	 */
	public DicomElement(int group,int element,String vr,double value) {
		this.group 		= group;
		this.element 	= element;

		String tmpVR = StaticProperties.getVR(group,element);		
		if (tmpVR.equals(""))
			this.vr = vr;
		else 
			this.vr = tmpVR;
		
		if (!isVRDouble()){
			new IllegalArgumentException("vr is not equal FL,FD,OF");
		}
		setValue(value);	
	}

	/**
	 * Constructs a Dicom Element with a group, element numbers, Value Representation (VR) and a multiple <code>double</code> value.
	 * @param group
	 * @param element
	 * @param vr FL,FD,OF
	 * @param value
	 */
	public DicomElement(int group,int element,String vr,double[] value) {
		this.group 		= group;
		this.element 	= element;

		String tmpVR = StaticProperties.getVR(group,element);		
		if (tmpVR.equals(""))
			this.vr = vr;
		else 
			this.vr = tmpVR;
		
		if (!isVRDouble()){
			new IllegalArgumentException("vr is not equal FL,FD,OF");
		}
		
		if (value != null)
			setValue(value);
	}

	/**
	 * Constructs a Dicom Element with a group, element numbers, Value Representation (VR) and a sequence.
	 * @param group
	 * @param element
	 * @param vr SQ OB OW
	 * @param sequence
	 */
	public DicomElement(int group,int element,String vr,DicomSequence sequence) {
		this.group = group;
		this.element = element;
		
		this.vr = vr;
		this.sequence = sequence;
		
		undefined = sequence.isUndefLength();
	}
	
	void setValue(int value) {
		int[] tmp = new int[1];
		tmp[0] = value;
		setValue(tmp);	
	}
	
	void setValue(String value){
		String[] tmp = new String[1];
		tmp[0] = value;
		setValue(tmp);
	}
	
	void setValue(double value){
		double[] tmp = new double[1];
		tmp[0] = value;
		setValue(tmp);	
	}
	
	void setValue(int[] values) {
		int intValue;

		if (vr.equals("US") || vr.equals("SS")){
			this.value = new byte[values.length*2];
		} else if (vr.equals("SL") || vr.equals("UL")){
			this.value = new byte[values.length*4];
		} else if(vr.equals("IS")) {
			String tmp = "";
			for (int k = 0; k < values.length; k++){
				intValue = values[k];
				if (k != 0) tmp += "\\";
				tmp += Integer.toString(intValue);				
			}
			if ((tmp.length() % 2) == 1)
				tmp += " ";
			this.value = tmp.getBytes();
			lengthValue = this.value.length;
			return;
		}
		
		lengthValue = this.value.length;		
		for (int k = 0; k < values.length; k++){
			intValue = values[k];			
			this.values.add(Integer.valueOf(values[k]));
			
			if (vr.equals("SL") || vr.equals("UL")) {				
				int b1 = intValue & 0x000000FF;
				int b2 = (intValue >> 8)& 0x000000FF;
				int b3 = (intValue >> 16)& 0x000000FF;
				int b4 = (intValue >> 24)& 0x000000FF;
				
				this.value[0+k*4] = (byte)b1;
				this.value[1+k*4] = (byte)b2;
				this.value[2+k*4] = (byte)b3;
				this.value[3+k*4] = (byte)b4;
			} else if (vr.equals("US") || vr.equals("SS")) {		
				int b1 = intValue & 0x000000FF;
				int b2 = (intValue >> 8) & 0x000000FF;
				
				this.value[0+k*2] = (byte)b1;
				this.value[1+k*2] = (byte)b2;			
			}			
		}
	}	

	void setValue(byte[] value) {		
		if ((value.length % 2) == 1) {
			lengthValue = value.length+1;
			byte[] byteValue = new byte[lengthValue];
			if (vr.equals ("UI")) { 
				for (int k = 0; k < lengthValue;k++) 
				{
					byteValue[k] = 0x00;
				}
			} else {
				for (int k = 0; k < lengthValue;k++) {
					byteValue[k] = 0x20;
				}				
			}
			System.arraycopy(value,0,byteValue,0,value.length);
			this.value = byteValue;
		} else {
			lengthValue = value.length;	
			this.value = value;
		}
	}
	
	void setValue(String[] value){
		String tmp = "";
		if (vr.equals("AT")){
			getATAsByte(value);
			return;
		}
		for (int k = 0; k < value.length; k++){
			if (k != 0) tmp += "\\"; 
			tmp += value[k]; 
			this.values.add(value[k]);
		}
		setValue(tmp.getBytes());
	}
	
	void setValue(double[] values){
		if (vr.equals("FL") || vr.equals("OF")){
			int tmp;
			this.value = new byte[values.length*4];
			for (int k = 0; k < values.length;k++) {
				this.values.add(Double.valueOf(values[k]));
				tmp = Float.floatToIntBits((float)values[k]);
				int b1 = tmp & 0x000000FF;
				int b2 = (tmp >> 8)& 0x000000FF;
				int b3 = (tmp >> 16)& 0x000000FF;
				int b4 = (tmp >> 24)& 0x000000FF;				
				this.value[0+k*4] = (byte)b1;
				this.value[1+k*4] = (byte)b2;
				this.value[2+k*4] = (byte)b3;
				this.value[3+k*4] = (byte)b4;				
			}
		} else if (vr.equals("FD")){
			long tmp;
			this.value = new byte[values.length*8];
			for (int k = 0; k < values.length;k++) {
				this.values.add(Double.valueOf(values[k]));				
				tmp = Double.doubleToLongBits(values[k]);	
				long b1 =  tmp & 0x000000FF;
				long b2 = (tmp >> 8)	& 0x000000FF;
				long b3 = (tmp >> 16)& 0x000000FF;
				long b4 = (tmp >> 24)& 0x000000FF;
				long b5 = (tmp >> 32)& 0x000000FF;
				long b6 = (tmp >> 40)& 0x000000FF;
				long b7 = (tmp >> 48)& 0x000000FF;
				long b8 = (tmp >> 56)& 0x000000FF;				
				this.value[0+k*4] = (byte)b1;
				this.value[1+k*4] = (byte)b2;
				this.value[2+k*4] = (byte)b3;
				this.value[3+k*4] = (byte)b4;
				this.value[4+k*4] = (byte)b5;
				this.value[5+k*4] = (byte)b6;
				this.value[6+k*4] = (byte)b7;
				this.value[7+k*4] = (byte)b8;								
			}
		}
		lengthValue = this.value.length;
	}
	
	/**
	 *	Retrieve the first value of the dicom element as an <code>int</code>.
     * <p> The <code>getValueAsInt()</code> method for class <code>DicomElement</code>
     * has the same effect as: <pre><code> getValueAsInt(0) </code></pre>
	 *	@return Return the value if VR is equals to SL, UL, SS, IS otherwise 0 
	 */
	public int getValueAsInt() {
		return getValueAsInt(0);
	}

	/**
	 *	Retrieve the index value of the dicom element as an <code>int</code>.
	 *	@param index
	 *	@return Return the value if VR is equals to SL, UL, SS, IS otherwise 0 
	 */
	public int getValueAsInt(int index){		
		if (!isVRInt()){
			return 0;
		}
		
		if (index < values.size())
			return ((Integer) values.get(index)).intValue();
		
		if (value == null)
			return 0;	
		int size = value.length;				
		if (size == 0)
			return 0;

		if (vr.equals("IS")){
			int i = 0;		
			byte[] strBytes = new byte[size];
			String tmp;
			for (int k = 0;k< size;k++){			
				if ((value[k] < 0x20) || (value[k] > 0x7f)) {
					strBytes[i] = (byte)0x20;
					i++;	
				} else if (value[k] == 0x5c){
					tmp = new String(strBytes).trim();
					values.add(Integer.valueOf(tmp));				
					for (int j = 0; j < i; j++){
						strBytes[j] = (byte)0x20;
					}
					i = 0;
				} else{
					strBytes[i] = value[k];
					i++;
				}			
			}
			
			tmp = new String(strBytes).trim();
			try {
				values.add(Integer.valueOf(tmp));
			} catch(NumberFormatException e){
				values.add(Integer.valueOf(0));
			}
			if (index < values.size())
				return ((Integer) values.get(index)).intValue();
			else
				return 0;
		}	
		byte[] tmpValue; 
		if (StaticProperties.isBigEndian (syntaxTransfer)){
			tmpValue = inverseEndian();
		}else {
			tmpValue = value;
		}
		
		int k = 0,tmp = 0;		
		do {
			if (vr.equals ("SL") || vr.equals ("UL")){				
				int b1 = tmpValue[k]&0x000000FF;
				int b2 = tmpValue[k+1]&0x000000FF;
				int b3 = tmpValue[k+2]&0x000000FF;
				int b4 = tmpValue[k+3]&0x000000FF;

				tmp =  (b4<< 24 | b3 << 16 | b2 << 8 | b1);
				values.add(Integer.valueOf(tmp));
				k +=4;	
			} else if (vr.equals ("SS") || vr.equals ("US")){				
				int b1 = tmpValue[k]&0x000000FF;
				int b2 = tmpValue[k+1]&0x000000FF;
				tmp =  (((b2<< 8) | b1) &0x0000ffff);
				values.add(Integer.valueOf(tmp));
				k += 2;
			} 
		}while(k < value.length);

		if (index < values.size())
			return ((Integer) values.get(index)).intValue();
		else
			return 0;
	}



	/**
	 *	Retrieve the first value of the dicom element as an <code>double</code>.
     * <p> The <code>getValueAsDouble()</code> method for class <code>DicomElement</code>
     * has the same effect as: <pre><code> getValueAsDouble(0) </code></pre>
	 *	@return Return the value if VR is equals to FL, FD, OF otherwise 0.0 
	 */
	public double getValueAsDouble() {
		return getValueAsDouble(0);
	}

	/**
	 *	Retrieve the index value of the dicom element as an <code>double</code>.
	 *	@param index
	 *	@return Return the value if VR is equals to FL, FD, OF otherwise 0.0 
	 */
	public double getValueAsDouble(int index) {
		if (!isVRDouble())
			return 0.0;
			
		if (index < values.size())
			return ((Double) values.get(index)).doubleValue();

		if (value == null)
			return 0.0;
				
		int size = value.length;				
		if (size == 0)
			return 0.0;

		byte[] tmpValue; 
		if (StaticProperties.isBigEndian (syntaxTransfer)){
			tmpValue = inverseEndian();
		}else {
			tmpValue = value;
		}
				
		if (vr.equals("FL") || vr.equals("OF")){
			int tmp;
			for (int k = 0; k < size/4;k += 4) {
				int b1 = tmpValue[k]&0x00000000000000FF;
				int b2 = tmpValue[k+1]&0x00000000000000FF;
				int b3 = tmpValue[k+2]&0x00000000000000FF;
				int b4 = tmpValue[k+3]&0x00000000000000FF;
				tmp =  (b4<< 24 | b3 << 16 | b2 << 8 | b1);
				values.add(Double.valueOf(Float.intBitsToFloat(tmp)));								
			}			
		} else if (vr.equals("FD")) {
			long tmp;
			for (int k = 0; k < size/8;k += 8) {
				long b1 = tmpValue[k]&0x000000FF;
				long b2 = tmpValue[k+1]&0x000000FF;
				long b3 = tmpValue[k+2]&0x000000FF;
				long b4 = tmpValue[k+3]&0x000000FF;
				long b5 = tmpValue[k+4]& 0x000000FF;
				long b6 = tmpValue[k+5]&0x000000FF;
				long b7 = tmpValue[k+6]&0x000000FF;
				long b8 = tmpValue[k+7]&0x000000FF;				
				tmp =  (b8 << 56 |b7 << 48 | b6<< 40 | b5 << 32 | b4<< 24 | b3 << 16 | b2 << 8 | b1);
				values.add(Double.valueOf(Double.longBitsToDouble(tmp)));								
			}			
		}

		if (index < values.size())
			return ((Double) values.get(index)).doubleValue();
		else
			return 0.0;
	}

	/**
	 *	Return value as String
	 */
	public String getValueAsString(){
		
		if(value == null)
			return "";
		int size = value.length;
		if (size == 0)
			return "";
			
		String tmp = "";
		if (isVRString()){
			if (vr.equals("AT")){
				for (int k = 0; k < size;k += 4) {
					tmp += getValueAsString(k/4);
				}
				return tmp;
			}			

			byte[] strBytes = new byte[size];		
			for (int k = 0;k< size;k++){			
				if ((value[k] < 0x20) || (value[k] > 0x7f)) {
					strBytes[k] = (byte)0x20;				
				} else{
					strBytes[k] = value[k];
				}			
			}
			tmp = new String(strBytes);
			return tmp.trim();
		} else if (isVRInt()) {
			getValueAsInt(0);
			for (int k = 0; k < values.size();k++){
				if (k != 0) tmp += "\\"; 
				tmp += ((Integer) values.get(k)).toString(); 	
			}
			return tmp;
		}else if (isVRDouble()) {
			getValueAsDouble(0);
			for (int k = 0; k < values.size();k++){
				if (k != 0) tmp += "\\";				
				tmp += ((Double) values.get(k)).toString(); 	
			}			
			return tmp;
		}	
		return "";
	}

	private byte[] getATAsByte(String[] value){
		String[] tmpParse;
		int element,group;
		this.value = new byte[value.length*4];
		for (int k = 0; k < value.length; k++){
			this.values.add(value[k]);			
			tmpParse = Dictionary.split(value[k],",");
			element = Integer.parseInt(tmpParse[0],16);
			group = Integer.parseInt(tmpParse[1],16);
			this.value[k*4] = (byte)group;
			this.value[k*4+1] =(byte)(group >> 8);
			this.value[k*4+2] = (byte)element;
			this.value[k*4+3] =(byte)(element >> 8);
		}
		return null;		
	}
	
	private String getATAsString(int index){
		byte[] tmp;
		if (syntaxTransfer.equals(StaticProperties.TS_BIG_ENDIAN_EXPLICIT)){
			tmp = inverseEndian();
		} else {
			tmp = this.value;
		}
		int group   = (tmp[index*4]) | (tmp[index*4+1] << 8);
		int element = (tmp[index*4+2]) | (tmp[index*4+3] << 8);
		return "("+formatString(Integer.toHexString(group),"0",4,0)+","+formatString(Integer.toHexString(element),"0",4,0)+")";
	}
	/**
	 *	Retrieve the index value of the dicom element as an <code>String</code>.
	 *	@param index
	 *	@return Return the value if VR is equals to AE,AS,CS,DS,IS,LO,LT,PN,SH,SS,ST,UI,UN,UT,DT,DA,TM otherwise "".  
	 */
	public String getValueAsString(int index){
		if (!isVRString()) {
			//vr is not equal AE,AS,CS,DS,IS,LO,LT,PN,SH,SS,ST,UI,UN,UT,DT,DA,TM
			return "";
		}
		
		if (index < values.size())
			return ((String) values.get(index));
			
		if (value == null)
			return "";	
		int size = value.length;				
		if (size == 0)
			return "";
		
		if (vr.equals("AT")){
			return getATAsString(index);	
		}
		
		int kindex = 0;
		int i = 0;		
		byte[] strBytes = new byte[size];		

		for (int k = 0;k< size;k++){			
			if ((value[k] < 0x20) || (value[k] > 0x7f)) {
				strBytes[i] = (byte)0x20;
				i++;	
			} else if (value[k] == 0x5c){

				values.add(new String(strBytes).trim());
				kindex++;
				for (int j = 0; j < i; j++){
					strBytes[j] = (byte)0x20;
				}
				i = 0;
			} else{
				strBytes[i] = value[k];
				i++;
			}			
		}
		values.add(new String(strBytes).trim());
		if (index < values.size())
			return ((String) values.get(index));
		else
			return ""; 
	}

	/**
	 * Retrieve the value multiplicity of the dicom element. 
	 */
	public int getVM(){
		if (values.isEmpty()){
			if (isVRInt())
				getValueAsInt(0);
			else if (isVRString()){
				getValueAsString(0);
			} else if (isVRDouble()) {
				getValueAsDouble(0);
			}				
		}
		return values.size();	  
	}
	
	private byte[] inverseEndian(){
		
		if (!(vr.equals("SS") || vr.equals("US") || vr.equals("SL") || vr.equals("UL")|| vr.equals("OW") || vr.equals("AT") || vr.equals("FL") || vr.equals("FD") || vr.equals("OF")))
			return value;
			
		int k = 0;
		int size = value.length;
		byte[] tmp = new byte[size];
		if (vr.equals("OW")){
			for (k = 0; k< size;k += 2){
				tmp[k] = value[k+1];
				tmp[k+1] = value[k];					
			}
			return tmp;
		}		
		
		do {
			if ( vr.equals("SS") || vr.equals("US")) {				
				tmp[k] = value[k+1];
				tmp[k+1] = value[k];	
				k += 2;
			} else if (vr.equals("OF") || vr.equals("UL") || vr.equals("SL") || vr.equals("FL")) {			
				tmp[k] = value[k+3];
				tmp[k+1] = value[k+2];
				tmp[k+2] = value[k+1];
				tmp[k+3] = value[k];	
				k += 4;
			} else if (vr.equals("FD")) {
				tmp[k]   = value[k+7];
				tmp[k+1] = value[k+6];
				tmp[k+2] = value[k+5];
				tmp[k+3] = value[k+4];	
				tmp[k+4] = value[k+3];
				tmp[k+5] = value[k+2];
				tmp[k+6] = value[k+1];
				tmp[k+7] = value[k];	
				k += 8;				
			} else if (vr.equals("AT")) { // see
				tmp[k]   = value[k+1];
				tmp[k+1] = value[k];
				tmp[k+2] = value[k+3];
				tmp[k+3] = value[k+2];	
				k += 4;							
			}
		} while(k < size);		
		return tmp;	
	}
	
	/**
	 * Retrieve the sequence for SQ OW and OB dicom elements
	 * @return return null if sequence is not present.
	 */
	public DicomSequence getSequence(){
		return sequence;
	}
	
	/**
	 * Retrieve the array byte value of the dicom element
	 */
	public byte[] getValue() {
		return value;
	}
	
	boolean getIsNull(){
		return isNull;
	}

	/**
	 * Retrieves the group number of the dicom element 
	 */
	public int getGroup(){
		return group;
	}

	/**
	 *	Retrieve the element number of the dicom element
	 */
	public int getElement() {
		return element;
	}

	/**
	 * Retrieves the data element's Value Representation
	 */
	public String getVR() {
		if (vr == null)
			vr = StaticProperties.getVR(group,element); 
		return vr;
	}

	
	void setLength(String syntaxTransfer,boolean createGroupLength){
		if (vr.equals("SQ") && (sequence != null))
			sequence.setLength(syntaxTransfer,createGroupLength);
	}
	
	int getLength(String syntaxTransfer){

		if (vr.equals("SQ")){
			if (StaticProperties.isExplicit(syntaxTransfer)){
				return sequence.getLength(syntaxTransfer) + 12;
			} else {
				return sequence.getLength(syntaxTransfer) + 8;
			}
		} else if (( vr.equals("OF") || vr.equals("OB") || vr.equals("OW") || vr.equals("UN") || vr.equals("UT")) && 
			StaticProperties.isExplicit(syntaxTransfer)) {
			return lengthValue + 12;
		} else {
			return lengthValue + 8;
		}

	}

	/**
	 *	Is delimitation tag
	 */
	boolean isItemDelimitation(){
		return (( group == 0xfffe) &&( element == 0xe00d));
	}
	
	private boolean isVRString(){
		return (vr.equals("AE") || vr.equals("AS") || vr.equals("CS") || vr.equals("DS")|| vr.equals("IS")|| vr.equals("LO")|| vr.equals("LT")|| vr.equals("PN")|| vr.equals("SH")|| vr.equals("SS")|| vr.equals("ST")|| vr.equals("UI")|| vr.equals("UN")|| vr.equals("UT")|| vr.equals("DT")|| vr.equals("DA")|| vr.equals("TM")  || vr.equals("AT"));
	}
	
	private boolean isVRInt() {
		return (vr.equals("SL") || vr.equals("UL") || vr.equals("IS") || vr.equals("US") || vr.equals("SS"));		
	}
	
	private boolean isVRDouble(){
		return (vr.equals("FL") || vr.equals("FD") || vr.equals("OF"));
	}
	
	private boolean isVRByte() {
		return (vr.equals("OB") ||  vr.equals("OW"));
	}
	
	
	void write(WriteBuffer output) throws IOException {
		output.write2Int(group);
		output.write2Int(element);
		
		if (vr.equals("SQ")){
			lengthValue = sequence.getLength(output.getSyntaxTransfer());			
		}

		if (StaticProperties.isExplicit(output.getSyntaxTransfer())){
			output.writeString(vr);
			if (vr.equals("OB") || vr.equals("OW") || vr.equals("SQ") || vr.equals("UN")|| vr.equals("OF")){
				output.writeBytes(0x00,2);
				if (StaticProperties.isEncapsulated(output.getSyntaxTransfer()) && (group == 0x7FE0) && (element ==0x0010)){
					output.write4Int(0xFFFFFFFF);
				}else{
					output.write4Int(lengthValue);
				}
			} else if (vr.equals("UT")) {
				output.writeBytes(0x00,2);
				output.write4Int(lengthValue);
			} else {
				output.write2Int((int) lengthValue);
			}			
		} else {
			if(undefined)
				output.write4Int(0xFFFFFFFF);
			else
				output.write4Int(lengthValue);
		}

		if (vr.equals("SQ")) {
			sequence.write(output);				
		} else if(StaticProperties.isEncapsulated(output.getSyntaxTransfer()) && (group == 0x7FE0) && (element ==0x0010)) {
			sequence.write(output);		
		} else {
			if (undefined) {
				sequence.write(output);
			} else {
				if (value != null)	{
					if (value.length > 0) {
						if (StaticProperties.isBigEndian (syntaxTransfer) !=  StaticProperties.isBigEndian (output.getSyntaxTransfer()))
							output.writeBytes(inverseEndian());
						else 
							output.writeBytes(getValue());
						
					}
				}
			}
		}
	}
	
	static String formatString(String chaine,String caracter,int size,int cote){
		String str = new String();
		
		int spaceSize = size-chaine.length();
		if (spaceSize > 0){
			 for (int k = 0; k < spaceSize ; k++) {
				str = str +caracter;
			}
		}
		
		String res;
		if (cote == 0){
			 res = str + chaine;	
		} else {
			res = chaine + str;
		}
		return res;
	}
	
	public String toString() {		
		StringBuffer str  = new StringBuffer();
		int space = 60;
	
		str.append ("(").append (formatString(Integer.toHexString(group),"0",4,0)).append (",").append (formatString(Integer.toHexString(element),"0",4,0)).append (") ");
		str.append (vr).append("  ");
		
		if (vr.equals("SQ")) {
			if (sequence.isUndefLength()){
				str.append (formatString("(Sequence undefined length)"," ",space,1)).append("# ").append("u/l").append(" ").append(StaticProperties.getDescription(group,element));
			} else {
				str.append (formatString("(Sequence explicit length)"," ",space,1)).append("# ").append(lengthValue).append(" ").append(StaticProperties.getDescription(group,element));
			}
			str.append(StaticProperties.ln).append (sequence);
		} else if (isVRByte()){
			
			if (sequence != null ){				
				str.append(formatString("(Pixel sequence)"," ",space,1)).append("# ").append("u/l").append(" ").append(StaticProperties.getDescription(group,element)).append(StaticProperties.ln).append (sequence);
			} else {
				str.append (formatString("Array bytes"," ",space,1));	
			}
		} else if (isVRString() || isVRInt() || isVRDouble()){
			String valStr = getValueAsString();
			if (valStr.equals("")){
				valStr = "(no value available)";
			}else if (isVRString()){
				if (vr.equals("UI")){
					valStr = StaticProperties.getUIDDescription(valStr);
				} else {
					valStr = "["+valStr+"]";
				}
			} else if (isVRInt()){
				if (group == 0x0000 && ((element == 0x0100) || (element == 0x0900))){
					String hex = formatString(Integer.toHexString(Integer.parseInt(valStr)),"0",4,0);
					valStr = StaticProperties.getProperty(hex,hex);
				}
			}
			str.append (formatString(valStr," ",space,1));
		} else if ((group == 0xfffe) && (element == 0xe00d)) {
			str.append(formatString("na (ItemDelimitationItem)"," ",space,1));
		} else {
			str.append (formatString(""," ",space,1));
		}
			
		if (sequence == null){
			str.append("# ").append(lengthValue).append(" ").append(StaticProperties.getDescription(group,element));
		} 
		str.append(StaticProperties.ln);
		
		return str.toString ();
	}	
}