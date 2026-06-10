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
 
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.security.KeyStore;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import javax.net.ServerSocketFactory;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import jdcm.A_Associate;
import jdcm.C_Echo;
import jdcm.C_Store;
import jdcm.DCMServer;
import jdcm.DicomElement;
import jdcm.DicomSet;
import jdcm.StaticProperties;





public class SSLStoreSCP extends DCMServer {
	private static boolean anonyme = true;
	private SimpleDateFormat dateFormatter,timeFormatter;
	private Calendar calendar;
	private DicomRecord root;  
	private int countDiff;
	private String callingEntity;
	private static String repositoryDirectory = "";	
	
	public SSLStoreSCP(Socket socket) throws IOException {	
		super(socket);
		
		dateFormatter = new SimpleDateFormat ("ddMMMMMyyyy",Locale.US);
		timeFormatter = new SimpleDateFormat ("HH'h'mm'm'ss's'",Locale.US);
		calendar = Calendar.getInstance();
		countDiff = 1;
		
	}


	public void A_Associate(A_Associate associate) throws IOException {
		associate.readRQ();
		if (StaticProperties.VERBOSE)	
			System.out.println(associate);
		
		callingEntity	= associate.getCallingEntity();
		associate.getCalledEntity();
		associate.writeRPS();
		
		root = new DicomRecord(callingEntity,callingEntity,DicomRecord.LEVEL_ROOT);
		if (StaticProperties.VERBOSE)	
			System.out.println(associate);
		
	}
	
	public void C_Echo(C_Echo cecho) throws IOException {
		cecho.readRQ();
		cecho.setStatus((short)0x0000);
		cecho.writeRPS(null);
		if (StaticProperties.VERBOSE)
			System.out.println(cecho);		
	}

	private void anonymizing(DicomSet dicomSet) {		
		byte[] value;
		int length;

		if (dicomSet != null) {				
			DicomElement patientName = dicomSet.getElement(0x0010,0x0010);
			if (patientName != null) {
				value = patientName.getValue ();
				length = value.length;
				for (int k = 0;k<length;k++)
					value[k] = 32;				
			}
		}
	}
	
	public void C_Store(C_Store cstore) throws IOException {		
		DicomSet dicomSet = cstore.readRQ();

		DicomRecord elementPatient 	= GetElementPatient(root,dicomSet);
		DicomRecord elementStudy	= GetElementStudy(elementPatient,dicomSet);
		DicomRecord elementSerie	= GetElementSerie(elementStudy,dicomSet);
		DicomRecord elementImage	= GetElementImage(elementSerie,dicomSet);
		
		String callingEntity		= root.getReferencedFileID();
		String patientName			= elementPatient.getReferencedFileID();
		String studyName			= elementStudy.getReferencedFileID();
		String serieName			= elementSerie.getReferencedFileID();
		String imageName			= elementImage.getReferencedFileID();
			
		String dirpath = repositoryDirectory+callingEntity+File.separatorChar+patientName+File.separatorChar+studyName+File.separatorChar+serieName;
		new File(dirpath).mkdirs();
			
		dirpath += File.separatorChar+imageName;
		
		try {
			//String ST = dimseService.getTransferSyntaxUID();
			
			if (anonyme)
				anonymizing(dicomSet);
			
			cstore.writeFile(dirpath);
			//DicomFile dicomFile = new DicomFile(dimseService.getDicomSet());
			//dicomFile.setTransferSyntaxUID(ST);
			//dicomFile.write(dirpath); 
			cstore.setStatus((short)0x0000);
			System.out.println("** "+dirpath);			
		} catch(IOException e) {
			e.printStackTrace();
			System.out.println("Failed received stream ");
			cstore.setStatus((short)0xA700);
		}
		cstore.writeRPS(null);
		
		if (StaticProperties.VERBOSE)
			System.out.println(cstore);
	}
	
	private String format(String str){
		if (str == null) str = "";
		int length = str.length();
		if (length >= 4)
			return str;
		else {
			int size = 4-length;
			char[] zero = new char[size];
			for(int k = 0;k< size;k++){
				zero[k] = '0';
			}
			return (new String(zero)).concat(str);
		}
	}
	
	private String formatDate(String str){
		
		try {
			if (str == null){
				str = "???";
				return str;
			}
		
			int length = str.length();		
			if (length < 8)	{
				return str;
			}
				
			int year 	= Integer.parseInt(str.substring(0,4));
			int month 	= Integer.parseInt(str.substring(4,6));
			int day		= Integer.parseInt(str.substring(6,8));			
		
			calendar.set(year,month,day);
		
			str = dateFormatter.format(calendar.getTime());
		} catch(Exception e) {
			str = "noDate";
		}
		return str;
	}
	
	private String formatTime(String str){
		try {
			int hours = 0,min = 0,sec = 0;
		
			if (str == null)
			{
				str = "???";
				return str;
			}
		
			int length = str.length();
			if (length >= 4)
			{
				hours = Integer.parseInt(str.substring(0,2));
				min = Integer.parseInt(str.substring(2,4));
				if (length >= 6)
					sec = Integer.parseInt(str.substring(4,6));
				else
					sec = 0;
			}
		
			calendar.set(2000,1,1,hours,min,sec);
			str = timeFormatter.format(calendar.getTime());
		} catch(Exception e) {
			str = "noDate";
		}
		return str;
	}

	private String filtre(String str) {
		str = str.replace('^',' ');
		str = str.replace('/',' ');
		str = str.replace('\\',' ');
		str = str.replace(':',' ');
		str = str.replace('*',' ');
		str = str.replace('?',' ');
		str = str.replace('"',' ');
		str = str.replace('<',' ');
		str = str.replace('>',' ');
		str = str.replace('|',' ');
		str = str.replace('.',' ');		
		str = str.trim();
		str = str.replace(' ','-');
		return str;
	}
	
	private DicomRecord GetElementPatient(DicomRecord root, DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement dicomElement = dicomSet.getElement(0x0010,0x0020);
		
		String key;
		if (dicomElement != null) {
			if (!dicomElement.getValueAsString().trim().equals("")) {
				key = dicomElement.getValueAsString();
			} else {
				key = "UnknownPatient";
			}
		} else {
			key = "UnknownPatient";
		}
		
		dicomRecord = root.getChild(key);
		
		if (dicomRecord == null) {
			String patientLabelName;
			dicomElement = dicomSet.getElement(0x0010,0x0010);
			if (dicomElement != null) {
				patientLabelName = filtre(dicomElement.getValueAsString());
				if ((patientLabelName == null) || (patientLabelName.trim().equals("")))
					patientLabelName = "Anonymous";
			} else {
				patientLabelName = "Anonymous";
			}
			
			dicomRecord = new DicomRecord(key,patientLabelName,DicomRecord.LEVEL_PATIENT);
			root.put(key,dicomRecord);			
		}
		return dicomRecord;
	}
	
	private DicomRecord GetElementStudy(DicomRecord patientElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement dicomElement = dicomSet.getElement(0x0020,0x000D);

		String key;
		if (dicomElement != null) {
			if (!dicomElement.getValueAsString().trim().equals("")) {
				key = dicomElement.getValueAsString();
			} else {
				key = "UnknownStudy";
			}			
		} else {
			key = "UnknownStudy";			
		}

		dicomRecord = patientElement.getChild(key);
		if (dicomRecord == null) {
			String studyLabelName;
			
			//Get study description
			String studyDescription;
			dicomElement = dicomSet.getElement(0x0008,0x1030);
			if (dicomElement != null){
				studyDescription = filtre(dicomElement.getValueAsString());
			} else
				studyDescription = "study";
				
			// Get Study date
			String studyDate;
			
			dicomElement = dicomSet.getElement(0x0008,0x0020);
			if (dicomElement != null)
				studyDate = formatDate(dicomElement.getValueAsString());
			else 
				studyDate = "noDate";
					
				// Get study time
			String studyTime;
			dicomElement = dicomSet.getElement(0x0008,0x0030);
			if (dicomElement != null)
				studyTime = formatTime(dicomElement.getValueAsString());
			else
				studyTime = "noTime";
			
			studyLabelName = studyDescription+"-"+studyDate+"-"+studyTime;			
						
			if (patientElement.containsValue(studyLabelName)) {
				studyLabelName += "-"+countDiff;
				countDiff++;
			}
			
			dicomRecord = new DicomRecord(key,studyLabelName,DicomRecord.LEVEL_STUDY);
			patientElement.put(key,dicomRecord);
		}
		return dicomRecord;		
				
	}
	
	private DicomRecord GetElementSerie(DicomRecord studyElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement dicomElement = dicomSet.getElement(0x0020,0x000E);
		
		String key;		
		if (dicomElement != null) {
			if (!dicomElement.getValueAsString().trim().equals("")) {
				key = dicomElement.getValueAsString();
			} else {
				key = "UnknownSerie";
			}			
		} else {
			key = "UnknownSerie";			
		}						

		dicomRecord = studyElement.getChild(key);
		
		if (dicomRecord == null) {
			String serieLabelName;
			
			// Get Modality
			String iType = dicomSet.getElement(0x0008,0x0060).getValueAsString();

			// Get serie number
			String serieNumber;
			dicomElement = dicomSet.getElement(0x0020,0x0011);
			if (dicomElement != null)
				serieNumber = format(dicomElement.getValueAsString());
			else
				serieNumber = "0000";
			
			// Get serie description
			String serieDescription;			
			dicomElement = dicomSet.getElement(0x0008,0x103E);
			if (dicomElement != null)
				serieDescription = filtre(dicomElement.getValueAsString());
			else
				serieDescription = "series";

			//Get serie fileName
			serieLabelName = iType+"-"+serieDescription+"-"+serieNumber;	
					
			if (studyElement.containsValue(serieLabelName)) {
				serieLabelName += "-"+countDiff;
				countDiff++;
			}
			
			dicomRecord = new DicomRecord(key,serieLabelName,DicomRecord.LEVEL_SERIES);			
			studyElement.put(key,dicomRecord);
		} 
		return dicomRecord;		
	}	

	private DicomRecord GetElementImage(DicomRecord serieElement,DicomSet dicomSet) {
		DicomRecord dicomRecord;
		DicomElement dicomElement = dicomSet.getElement(0x0008,0x0018);
		
		String key;
		if (dicomElement != null) {
			if (!dicomElement.getValueAsString().trim().equals("")) {
				key = dicomElement.getValueAsString();
			} else {
				key = "UnknownImage";
			}			
		} else {
			key = "UnknownImage";						
		}
		
		String imageLabelName;
		// Get modality
		String iType = dicomSet.getElement(0x0008,0x0060).getValueAsString();
				
		// Get image number		
		String imageNumber;		
		dicomElement = dicomSet.getElement(0x0020,0x0013);
		if (dicomElement != null)
			imageNumber = format(dicomElement.getValueAsString());
		else
			imageNumber = "0000";

		// Get serie number
		String serieNumber;		
		dicomElement = dicomSet.getElement(0x0020,0x0011);
		if (dicomElement != null)
			serieNumber = format(dicomElement.getValueAsString());
		else
			serieNumber = "0000";
			
		// image fileName
		imageLabelName = iType+"-"+serieNumber+"-"+imageNumber+".dcm";
		if (serieElement.containsValue(imageLabelName)) {
			imageLabelName = iType+"-"+serieNumber+"-"+imageNumber+"-"+countDiff+".dcm";
			countDiff++;
		}
			
		dicomRecord = new DicomRecord(key,imageLabelName,DicomRecord.LEVEL_IMAGE);
		
		serieElement.put(key,dicomRecord);
		return dicomRecord;
	}
	
	public static ServerSocketFactory getServerSocketFactory(String type,String trustStore,String password) {
		if (type.equals("TLS")) {
			SSLServerSocketFactory ssf = null;
			try {
				// set up key manager to do server authentication
				SSLContext ctx;
				KeyManagerFactory kmf;
				KeyStore ks;
				//"passphrase"
				char[] passphrase = password.toCharArray();

				ctx = SSLContext.getInstance("TLS");
				kmf = KeyManagerFactory.getInstance("SunX509");
				ks = KeyStore.getInstance("JKS");
								
				ks.load(new FileInputStream(trustStore), passphrase);
				kmf.init(ks, passphrase);
				ctx.init(kmf.getKeyManagers(), null, null);

				ssf = ctx.getServerSocketFactory();
				return ssf;
			} catch (Exception e) {
				e.printStackTrace();
			}
		} else {
			return ServerSocketFactory.getDefault();
		}
		return null;
	}
	
	private static void helpMessage(){
		System.out.println("jdcm: storescp "+StaticProperties.IMPLEMENTATION_VERSION);		
		System.out.println();
		System.out.println("storescp [options] [port] [directory]");
		System.out.println();
		System.out.println("parameters:");
		System.out.println("    port                tcp/ip port number to listen on (default: 5555)");
		System.out.println("    directory           repository directory");
		System.out.println();
		System.out.println("general options:");			
		System.out.println("	-h                  print this help text and exit");
		System.out.println("    --version           print version information and exit");
		System.out.println("	-v                  debug mode, print debug information");
		System.out.println();
		System.out.println("anonymous:");
		System.out.println("	-i                  print info patient in files (default anonymous)");
		System.out.println();		
		System.out.println("network options:");
		System.out.println("    -xf                 filename: string");
		System.out.println("                        use presentation Context from config file");
		System.out.println("    -aet                aetitle: string");
		System.out.println("                        set my AE title (default: JDCM)");
		System.out.println("    -pdu                number of bytes: integer [4096..131072]");
		System.out.println("                        set max receive pdu to n bytes (default: 16384)");
		System.out.println();
		System.out.println("transport layer security (TLS) options:");
		System.out.println("    -tls                use normal TCP/IP connection (default)");
		System.out.println("    +tls                private key file");
		System.out.println("                        password: string");
		System.out.println("                        use authenticated secure TLS connection");
		System.out.println("    +cf                 ciphersuite name: string");
		System.out.println("                        add ciphersuite to list of negotiated suites");
		System.out.println("    +cs                 trust store: string");
		System.out.println("    -rc                 requiere peer auth");
	}	

	private static ServerSocketFactory getServerSocketFactory(String privateKey,String password) {
		try {
			SSLServerSocketFactory ssf = null;

				// set up key manager to do server authentication
				SSLContext ctx;
				KeyManagerFactory kmf;
				KeyStore ks;

				char[] passphrase = password.toCharArray();

				ctx = SSLContext.getInstance("TLS");
				kmf = KeyManagerFactory.getInstance("SunX509");
				ks = KeyStore.getInstance("JKS");
				

				ks.load(new FileInputStream(privateKey), passphrase);
				kmf.init(ks, passphrase);
				ctx.init(kmf.getKeyManagers(), null, null);

				ssf = ctx.getServerSocketFactory();
				return ssf;
			} catch (Exception e) {
				e.printStackTrace();
			}
			return null;
	}

	
    public static ServerSocket buildServerSocket(boolean secure,String addCipher,int port,String privateKey,String password,String trustStore,boolean requierePeerAuth) throws Exception {
		ServerSocket serverSocket;
		if (secure){

			System.setProperty("javax.net.ssl.trustStore",trustStore);
			SSLServerSocketFactory	sslSrvFact	= (SSLServerSocketFactory)getServerSocketFactory(privateKey,password);
									serverSocket= (SSLServerSocket)sslSrvFact.createServerSocket(port);			
			
			((SSLServerSocket)serverSocket).setNeedClientAuth(requierePeerAuth);
			
			ArrayList<String> aList = new ArrayList<String>();	
			if (addCipher != null){
				aList.add(addCipher);
			}		
			aList.add("SSL_RSA_WITH_RC4_128_MD5");
			aList.add("SSL_RSA_WITH_RC4_128_SHA");
			aList.add("SSL_RSA_WITH_3DES_EDE_CBC_SHA");
			aList.add("SSL_DHE_DSS_WITH_3DES_EDE_CBC_SHA");
			aList.add("SSL_RSA_WITH_DES_CBC_SHA");
			aList.add("SSL_DHE_DSS_WITH_DES_CBC_SHA");
			aList.add("SSL_RSA_EXPORT_WITH_RC4_40_MD5");
			aList.add("SSL_DHE_DSS_EXPORT_WITH_DES40_CBC_SHA");
			aList.add("SSL_RSA_WITH_NULL_MD5");
			aList.add("SSL_RSA_WITH_NULL_SHA");
			aList.add("SSL_DH_anon_WITH_RC4_128_MD5");
			aList.add("SSL_DH_anon_WITH_3DES_EDE_CBC_SHA");
			aList.add("SSL_DH_anon_WITH_DES_CBC_SHA");
			aList.add("SSL_DH_anon_EXPORT_WITH_RC4_40_MD5");
			aList.add("SSL_DH_anon_EXPORT_WITH_DES40_CBC_SHA");
			

			String[] str = new String[aList.size()];
			for (int k = 0; k < aList.size();k++){
				str[k] = aList.get(k);
			}
			((SSLServerSocket)serverSocket).setEnabledCipherSuites(str);
		} else {
			serverSocket=new ServerSocket(port);
		}
		
    	return serverSocket;
    } 

	public static void main(String[] args){
		String privateKey = null;
	    String trustStore = null;
	    String password = null;
		String addCipher = null;
		boolean secure = false;
		boolean sortir 	= false;
		boolean requierePeerAuth = false;
		int port = 5555;
		String associateConf = null;
		
		try{
			int k = 0;
			if (args.length != 0) {
				while(!sortir && k < args.length){
					if (args[k].equals("-h")){
						SSLStoreSCP.helpMessage();
						System.exit(0);						
					} else if (args[k].equals("--version")) {
						System.out.println(StaticProperties.IMPLEMENTATION_VERSION);	
						System.exit(0);
					} else if (args[k].equals("-v")){
						StaticProperties.VERBOSE = true;
						k++;						
					} else if (args[k].equals("-i")){
						anonyme = false;
						k++;
					} else if (args[k].equals("-aet")){
						StaticProperties.AET = args[k+1];
						k += 2;
					} else if (args[k].equals("+tls")){
						secure = true; 
						privateKey = args[k+1];
						password = args[k+2];
						k += 3;			
					} else if (args[k].equals("-tls")){
						k += 1;
					} else if (args[k].equals("+cs")) {
						addCipher = args[k+1];
						k += 2;
					} else if(args[k].equals("+cf")){
						trustStore = args[k+1];
						k +=2; 
					} else if (args[k].equals("-rc")){
						requierePeerAuth = true;
						k +=1;
					} else if (args[k].equals("-pdu")) {
						StaticProperties.MAXIMUN_LENGTH = Integer.parseInt(args[k+1]);
						k += 2;
					} else if (args[k].equals("-xf")){
						associateConf = args[k+1];
						k += 2;						
					}else {										
						sortir = true;
					}				
				}

				if ((StaticProperties.MAXIMUN_LENGTH > 131072) || (StaticProperties.MAXIMUN_LENGTH < 4096)){
					System.out.println("Invalid value for option -pdu");
					System.exit(0);
				}
				
				if (k < args.length) {
					port = Integer.parseInt(args[k]);			
					k++;
				}
				
				if (k < args.length) {
					repositoryDirectory = args[k];
					if (!(repositoryDirectory.endsWith("/") || repositoryDirectory.endsWith("\\")))
						repositoryDirectory += "/";
					
					File directory = new File(repositoryDirectory);
					if(!directory.isDirectory()){
						System.out.println(repositoryDirectory+" Is not a directory!, use current directory");
						repositoryDirectory = "";
					} 
					k++;
				}
			}
			
			if (associateConf != null)
				StaticProperties.setAssociateConf(associateConf);

			SSLStoreSCP		sslStoreSCP;
			Socket			socket;
			ServerSocket	serverSocket = buildServerSocket(secure,addCipher,port,privateKey,password,trustStore,requierePeerAuth);
			System.out.println("Listen connection on port: "+port);
			
			while(true) {
				socket = serverSocket.accept();
				sslStoreSCP	= new SSLStoreSCP(socket);
				sslStoreSCP.start();
			}
								
		} catch (BindException e) {
			System.out.println("port "+port+" in use");			
		} catch (SocketException e) {
			System.out.println("socket error occurred");			
		}catch(IOException e){
			System.out.println(e.getMessage());			
			System.out.println("***** Connection closed");
		} catch(Exception e){
			e.printStackTrace();			
		}		
	}
}