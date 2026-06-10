package jdcm;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

final class A_AssociateRJ {
	
    private InputStream input;
    private OutputStream output;
    private int result; 
    private int source;
    private int reason;
  
  
    A_AssociateRJ(A_Associate associate)   throws IOException {    	
    	this.input  = associate.getInputStream();
    	this.output = associate.getOutputStream();
    }


    void readRQ()   throws IOException {
    	int type = input.read();   // type
		if (type == 0x03) 
			input.read(); // reserved
			
		input.read(); // length
		input.read();
		input.read();
		input.read();
			
		input.read(); // reserved
		result = input.read(); // result;
		source = input.read(); // source
		reason = input.read(); // reason    
    }
    
    void writeRQ()   throws IOException {
		output.write(0x03);
		output.write(0x00);
	
		output.write(0x00);  // length
		output.write(0x00);
		output.write(0x00);
		output.write(0x04);

	
		output.write(0x00);  // reserved
	
		output.write(result);
		output.write(source);
		output.write(reason);
    }
	
	void setResult(int reason) {
		this.reason = reason;	
	}
	
	int getResult() {
		return result;
	}
	
	void setSource(int source) {
		this.source = source;	
	}
	
	int getSource() {
		return source;
	}
	
	void setReason(int reason) {
		this.reason = reason;
	}
	
	int getReason(){
		return reason;
	}
	
	public String toString() {
		StringBuffer str = new StringBuffer("[Associate RJ]"+StaticProperties.ln);
		switch(result){
			case 1:
				str.append("rejected-permanent");
			break;
			case 2:
				str.append("rejected-transient");
			break;			 
		}
		str.append(StaticProperties.ln);
		if (source == 0x01) {
			switch(reason) {
				case 1:
					str.append("rejected-permanent");
					break;
				case 2:
					str.append("application-context-name-not-supported");
					break;
				case 3:
					str.append("calling-AE-title-not-recognized");
					break;
				case 7:
					str.append("called-AE-title-not-recognized");
				break;
			}
		} else if (source == 0x02) {
			switch(reason) {
				case 1:
					str.append("no-reason-given");
					break;
				case 2:
					str.append("protocol-version-not-supported");
					break;
			}			
		} else if (source == 0x03) {
			switch(reason) {
				case 1:
					str.append("temporary-congestion");
					break;
				case 2:
					str.append("local-limit-exceeded");
					break;
			}			
		}
		str.append(StaticProperties.ln);
		return str.toString();
	} 
}
