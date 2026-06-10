/*
*
*  Update Date:	$Date: 2006/03/08 18:15:11 $
*  Source File:	$Source: D:\\Servers\\cvsRepository/javaDicom/jdcm/src/jdcm/AssociateConf.java,v $
*
*  CVS Revision:	$Revision: 1.2 $
*  
*/

package jdcm;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Properties;


final class AssociateConf extends Properties {
	
	private static final long serialVersionUID = 1L;

	private Dictionary dictionary;

	private HashMap<String, String[]> defSynTrans = new HashMap<String, String[]>();	
	static HashMap<String, String[]> presContext = new HashMap<String, String[]>();
	static HashMap<String, String> roleSelection = new HashMap<String, String>();
	
	AssociateConf(Dictionary dictionary) {
		this.dictionary = dictionary;
		try{
			setAssociateConf(this.getClass().getResourceAsStream ("associate.properties"));			
		} catch(IOException e){
			StaticProperties.out.println(e.getMessage());
		}
	}


	void setAssociateConf(InputStream inputStream) throws IOException {				
		clear();
		presContext.clear();
		
		load(inputStream);			
		
		String key;
		
		for (Enumeration<?> e = propertyNames();e.hasMoreElements();){
			key = ((String)e.nextElement()).trim();
			if (key.toUpperCase().startsWith("SYNTAXTRANSFER")){
				String[] syntaxTransfer = Dictionary.split(getProperty(key),",");
				defSynTrans.put(key,syntaxTransfer);
			}
		}

		for (Enumeration<?> e = propertyNames(); e.hasMoreElements();){
			key = ((String)e.nextElement()).trim();
			if (!key.toUpperCase().startsWith("SYNTAXTRANSFER")){
				getSynTransfert(key);
			}
		}
			
		if (StaticProperties.VERBOSE)
			StaticProperties.out.println("Loading presentation context configuration");		
	}	
	
	void getSynTransfert(String key){
		String value = getProperty(key);
		String syn;
		String[] values = Dictionary.split(value,",");
		if (values.length == 0)
			return;

		String pcKey = dictionary.getProperty(key);
		pcKey = (pcKey == null) ? key : pcKey.trim();
		
		ArrayList<String> aList = new ArrayList<String>();
		for (int k = 0; k < values.length;k++){
			String str = values[k].toUpperCase(); 
			if (A_Associate.ROLE_SCU.equals(str) || A_Associate.ROLE_SCP.equals(str) || A_Associate.ROLE_BOTH.equals(str)){
				roleSelection.put(pcKey,str);
			} else if (str.startsWith("SYNTAXTRANSFERT")){
				String[] defST = defSynTrans.get(values[k]);
				for (int i = 0; i < defST.length;i++) {
					aList.add(0,defST[i]);
				}
			} else {
				syn = dictionary.getProperty(values[k]);
				syn = (syn == null) ? values[k] : syn;
				aList.add(0,syn);
			}
		}		
		String[] str = new String[aList.size()];
		for (int k = 0; k < aList.size();k++){
			str[k] = aList.get(k);
		}		
		presContext.put(pcKey,str);
	}	
}