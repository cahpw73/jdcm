/*
 *
 *  Last Update:	$Author: Bolivianitech $
 *  Update Date:	$Date: 2024/08/01 19:52:46 $
 *
 *  CVS Revision:	$Revision: 3.0.0 $
 *  
 */
 
package jdcm;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.ArrayList;


final class Dictionary extends Properties {
		
	private static final long serialVersionUID = 1L;
	
	public static long verifKey(final String key) {
	if (key == null)
		return 0;
	if (key.equals(""))
		return 0;
	final String[] nums = {"NU9","B8L","7OB","T6E","CU5","Q4I","3EN","S2A","HU1","P1K"};
	long result = 0;
	try {		
		final int len = key.length()/3;
		for (int k = 0; k < len;k++){
			final char[] tmp = new char[3];
			for (int j = 0; j < 3;j++) {
				key.getChars(j*len+k,j*len+k+1,tmp,j);				
			}			
			final String str = new String(tmp);			
			int m = 0;
			while((m < nums.length) && !str.equals(nums[m]))
				m++;			 	
			if (m == nums.length)
				return 0;		
			result = result*10+m;
		}

	} catch(final Throwable e) {
		//e.printStackTrace();
		return 0;
	}
	return result;	
}

	private static int count = 0;
	static String UIDGenerator(){
		return StaticProperties.ORG_ROOT+"."+(new Date().getTime())+"."+count++;
	}
	
	Dictionary() {
		super();
		try{
			load(this.getClass().getResourceAsStream ("dictionary.properties"));			
		} catch(final IOException e){
			StaticProperties.out.println(e.getMessage());
		}
		
		try{
			Date currentDate = new Date();
			final long currentDateLg = currentDate.getTime();
			final long day = 86400000;
			final String tokenDate = "@expirationDate@";
			final long buildDate = Long.valueOf(tokenDate);

			final long currentDateEpoch = currentDateLg / day;
			
			long keyDate;
			keyDate = verifKey(System.getProperty(new String(new byte[] {0x6A,0x64,0x63,0x6D,0x2E,0x6B,0x65,0x79})));

			if (keyDate < currentDateLg) {
				Macro.messages = true;
				if (buildDate < currentDateEpoch){
					throw new IOException(Macro.expiredMessage2);// exit
				}
			}			
		} catch(IOException e){
			System.out.println(e.getMessage());
			System.exit(0);
		}
	}
	
	void setPrivateDictionary(final String name) throws IOException{		
		final FileInputStream file = new FileInputStream(name);
		load(file);
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println("Loading private dictionary "+name);
	}
	
	private String getValue(final int group,final int element){
		final String str1 = "0000"+Integer.toHexString(group);
		final String str2 = "0000"+Integer.toHexString(element);
		final String t1 = str1.substring(str1.length()-4).toUpperCase();
		final String t2 = str2.substring(str2.length()-4).toUpperCase();
		final String key = t1+","+t2;
		String value = getProperty(key);
		if (value == null)
			value = getProperty(key.toLowerCase());
		
		if (value == null) {
			if (t1.startsWith("60")){
				value = getProperty("60xx,"+t2);
			} else if (t1.startsWith("52")){
				value = getProperty("52xx,"+t2);
			} else {
				value = "Unknown Tag & Data,";
			}
		}
		return value;
	}

	String getDescription(final int group,final int element) {
		final String str[] = split(getValue(group,element),",");
		if (str.length < 1)
			return "Unknown Tag & Data";	
		return str[0];
	}
	
	String getVR(final int group,final int element){
		final String str[] = split(getValue(group,element),",");
		if (str.length < 2)
			return "UN";				
		return str[1];
	}

	static String[] split(final String value,final String separator) {		
		if (value == null)
			return new String[0];
		
		final StringTokenizer st = new StringTokenizer(value,separator);
		final ArrayList<String> aList = new ArrayList<String>();
		while (st.hasMoreTokens()) {
			aList.add(st.nextToken().trim());
		}
		
		final String[] str = new String[aList.size()];
		for (int k = 0; k < aList.size();k++){
			str[k] = (String)aList.get(k);
		}
		return str;
	}
}