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

import java.net.BindException;
import java.net.ConnectException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

import java.io.IOException;
import java.io.FileInputStream;

import java.security.KeyStore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;

import java.util.StringTokenizer;

import javax.net.ServerSocketFactory;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import jdcm.A_Abort;
import jdcm.A_Associate;
import jdcm.A_Release;
import jdcm.C_Echo;
import jdcm.C_Find;
import jdcm.C_Move;
import jdcm.C_Store;
import jdcm.DCMServer;
import jdcm.DicomSet;
import jdcm.DimseService;


public class SSLDCMProxy extends DCMServer {
	
	private A_Associate associateRQ;
	private A_Associate associate;
	private static Properties properties; 
	private static int proxyPort;
	private static HashMap links;
	private static String fileProperties;
	private static Socket socketRQ;
	
	private static String trustStore = null;
	private static String keyStore = null; 
	private static String password = null;
	private static String addCipher = null;
	private static boolean secure = false;
	private static boolean requierePeerAuth = false;
				
	static String[] split(String value) {
		StringTokenizer st = new StringTokenizer(value,",");
		
		ArrayList aList = new ArrayList();
		while (st.hasMoreTokens()) {
			aList.add(st.nextToken());
		}
		
		String[] str = new String[aList.size()];
		for (int k = 0; k < aList.size();k++){
			str[k] = (String)aList.get(k);
		}
		return str;
	}
	
	public static void init() throws Exception {
		properties = new Properties();
		FileInputStream input = new FileInputStream(fileProperties);
		properties.load(input);
		
		// get proxy port
		proxyPort = Integer.parseInt(properties.getProperty("PROXY_PORT"));
		
		if (properties.getProperty("PROXY_SECURE").equalsIgnoreCase("yes")){
			secure = true;
		}
		if (properties.getProperty("REQUIERE_PEER_AUTH").equalsIgnoreCase("yes")){
			requierePeerAuth = true;
		}

		trustStore = properties.getProperty("TRUSTSTORE");
		keyStore   = properties.getProperty("KEYSTORE");
		addCipher  = properties.getProperty("ADDCIPHER");
		password = properties.getProperty("PASSWORD");

		links = new HashMap();		
		String value;
		int k = 1;
		String str[];
		do{
			value = properties.getProperty("LINK"+k);
			if(value != null){
				str = split(value);				
				links.put(str[0],str[1]);
			}			
			k++;
		}while(value != null);
	} 
	
	public SSLDCMProxy(Socket socket) throws IOException {
		super(socket);
	}
	
	public void A_Associate(A_Associate associate) throws IOException {
		System.out.println();
		System.out.println("[A_Associate]");
		this.associate = associate;
		associate.readRQ();
		System.out.println("calling "+associate.getCallingEntity());
		System.out.println("called "+associate.getCalledEntity());
		
		
		
		String value = (String)links.get(associate.getCallingEntity().toUpperCase());
		System.out.println("valueRQ "+value);
		if (value == null){
			associate.reject(A_Associate.REJECTED_PERMANENT,1);
			return;
		}
		boolean secure = false;
		String addCipher = null;
		
		String add = (String)properties.get(value);		
		String[] str = split(add);
		String host = str[0]; 
		int port =  Integer.parseInt(str[1]);
		
		if (str.length >= 3){
			if(str[2].equalsIgnoreCase("secure")){
				secure = true;
			} 
		}
		
		if (str.length >= 4) {
			addCipher = str[3];			
		}
		
		try{			
			socketRQ = buildSocket(secure,false,addCipher,host,port,keyStore,password,trustStore);
			associateRQ = new A_Associate(socketRQ,associate);
			
			associateRQ.writeRQ();
			System.out.println(associateRQ);
			associateRQ.readRPS();		
			associate.writeRPS();
			System.out.println(associate);		
		} catch(ConnectException e) {
			e.printStackTrace();
			associate.reject(0,0);
		}
	}

	public void A_Release(A_Release release) throws IOException {
		System.out.println();
		System.out.println("[A_Release]");
		
		try {
			release.readRQ ();
			
			A_Release releaseRQ = new A_Release(associateRQ);			
			releaseRQ.writeRQ ();
			releaseRQ.readRPS ();
			
			release.writeRPS ();
		} catch(IOException e) {
			//e.printStackTrace ();
		}
		associateRQ.close ();
		socketRQ.close();
	}
	
	public void A_Abort(A_Abort abort) throws IOException {
		System.out.println();
		System.out.println("[A_Abort]");
		try {			
			abort.readRQ();					
			A_Abort abortRQ = new A_Abort(associateRQ);
			abortRQ.writeRQ ();
			abortRQ.setReason(abort.getReason());
			abortRQ.setSource(abort.getSource());
			
			
		} catch(IOException e) {
			e.printStackTrace ();
		}
		associateRQ.close ();
		socketRQ.close();	
	}
	
	public void C_Echo(DimseService dimseService) throws IOException {
		System.out.println("[C_Echo]");
		
		C_Echo echo = (C_Echo) dimseService;
		DicomSet dicomSet = echo.readRQ();
		
		C_Echo echoRQ = new C_Echo(associateRQ);
		echoRQ.setPresContextID(echo.getPresContextID());
		echoRQ.writeRQ (null);
		
		echoRQ.readRPS ();
		echo.writeRPS(null);
	}
	
	public void C_Store(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[C_Store]");
		
		C_Store store = (C_Store) dimseService;
		DicomSet dicomSet = store.readRQ();
		C_Store storeRQ = new C_Store(associateRQ);
		storeRQ.setPresContextID(store.getPresContextID());
		storeRQ.setAffectedSOPInstanceUID(store.getAffectedSOPInstanceUID());
	
		storeRQ.writeRQ (dicomSet);
		storeRQ.readRPS ();
		
		store.writeRPS(null);
	}
	
	public void C_Move(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[C_Move]");
		
		C_Move move			= (C_Move) dimseService;
		DicomSet dicomSet = move.readRQ();	
		String cstoreSubOp = move.getCstoreSubOp ();
		String affectedSOPClass = move.getAffectedSOPClassUID();
		
		C_Move moveRQ = new C_Move(associateRQ);
		moveRQ.setPresContextID(move.getPresContextID());
		moveRQ.setCstoreSubOp (cstoreSubOp);
		moveRQ.writeRQ (dicomSet);
		
		int 	status;
		do {
			DicomSet rps = moveRQ.readRPS ();
			
					status 						= moveRQ.getStatus ();
			int 	subOpCompletedSuccessfully	= moveRQ.getSubOpCompletedSuccessfully();
			int 	subOpRemaining				= moveRQ.getSubOpRemaining();
			int 	subOpFailed					= moveRQ.getSubOpFailed();
			int 	subOpWarnings				= moveRQ.getSubOpWarnings();
						
			move.setStatus (status);			
			move.setSubOpCompletedSuccessfully(subOpCompletedSuccessfully);
			move.setSubOpRemaining(subOpRemaining);
			move.setSubOpFailed(subOpFailed);
			move.setSubOpWarnings(subOpWarnings);
			
			move.writeRPS(rps);
			
		} while(status != 0);
	}
	
	public void C_Find(DimseService dimseService) throws IOException {
		System.out.println();
		System.out.println("[C_Find]");
		
		C_Find find = (C_Find)dimseService;
		DicomSet dicomSet = find.readRQ();
		
		C_Find findRQ = new C_Find(associateRQ);
		findRQ.setPresContextID(find.getPresContextID());
		findRQ.writeRQ (dicomSet);
		
		int status;		
		do{
			DicomSet rps = findRQ.readRPS();			
			status = findRQ.getStatus ();			
			find.setStatus (status);
			find.writeRPS(rps);
			
			System.out.println();
			System.out.println(rps);
			System.out.println("status: "+status);
		} while(status != 0);
	}

	public void C_CancelRQ(DimseService dimseService){		
		System.out.println("C_CancelRQ");
		dimseService.writeCancelRQ();			
	}

	private static SSLSocketFactory getSocketFactory(String keyStore,String password) {
		try {
			SSLSocketFactory ssf = null;
			SSLContext ctx;
			KeyManagerFactory kmf;
			KeyStore ks;
				
			char[] passphrase = password.toCharArray();

			ctx = SSLContext.getInstance("TLS");
			kmf = KeyManagerFactory.getInstance("SunX509");
			ks = KeyStore.getInstance("JKS");
				
			ks.load(new FileInputStream(keyStore), passphrase);
			kmf.init(ks, passphrase);
			ctx.init(kmf.getKeyManagers(), null, null);

			ssf = ctx.getSocketFactory();
			return ssf;
		} catch (Exception e) {
			e.printStackTrace();
		}
			return null;
	}
	
	public static Socket buildSocket(boolean secure,boolean anonymous,String addCipher,String hostname,int port,String privateKey,String password,String trustStore) throws IOException {
		Socket socket;
		if (secure){
			System.setProperty("javax.net.ssl.trustStore",trustStore);
			
			SSLSocketFactory sslFact;
			if (anonymous)
				sslFact = (SSLSocketFactory)SSLSocketFactory.getDefault();
			else 
				sslFact = (SSLSocketFactory)getSocketFactory(privateKey,password);				
			
			
			socket = (SSLSocket)sslFact.createSocket(hostname,port);			
			ArrayList aList = new ArrayList();
			if (addCipher != null){
				aList.add(addCipher);
			}
			if (anonymous) {
				aList.add("SSL_DH_anon_WITH_RC4_128_MD5");
				aList.add("SSL_DH_anon_WITH_3DES_EDE_CBC_SHA");
				aList.add("SSL_DH_anon_WITH_DES_CBC_SHA");
				aList.add("SSL_DH_anon_EXPORT_WITH_RC4_40_MD5");
				aList.add("SSL_DH_anon_EXPORT_WITH_DES40_CBC_SHA");
			} else {
				aList.add("SSL_RSA_WITH_3DES_EDE_CBC_SHA");
			}

			String[] str = new String[aList.size()];
			for (int k = 0; k < aList.size();k++){
				str[k] = (String)aList.get(k);
			}

			((SSLSocket)socket).setEnabledCipherSuites(str);						 
			 // debug
			 String[] suite = ((SSLSocket)socket).getEnabledCipherSuites();
		} else {
			socket = new Socket(hostname,port);
		}
		return socket;		
	}
	
	private static ServerSocketFactory getServerSocketFactory(String keyStore,String password) {
		try {
			SSLServerSocketFactory ssf = null;

				SSLContext ctx;
				KeyManagerFactory kmf;
				KeyStore ks;
				char[] passphrase = password.toCharArray();

				ctx = SSLContext.getInstance("TLS");
				kmf = KeyManagerFactory.getInstance("SunX509");
				ks = KeyStore.getInstance("JKS");
				
				ks.load(new FileInputStream(keyStore), passphrase);
				kmf.init(ks, passphrase);
				ctx.init(kmf.getKeyManagers(), null, null);

				ssf = ctx.getServerSocketFactory();
				return ssf;
			} catch (Exception e) {
				e.printStackTrace();
			}
			return null;
	}
	
	public static ServerSocket buildServerSocket(boolean secure,String addCipher,int port,String keyStore,String password,String trustStore,boolean requierePeerAuth) throws Exception {
		ServerSocket serverSocket;
		if (secure){
			System.setProperty("javax.net.ssl.trustStore",trustStore);
			SSLServerSocketFactory	sslSrvFact	= (SSLServerSocketFactory)getServerSocketFactory(trustStore,password);
									serverSocket= (SSLServerSocket)sslSrvFact.createServerSocket(port);			
			((SSLServerSocket)serverSocket).setNeedClientAuth(requierePeerAuth);

			ArrayList aList = new ArrayList();	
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
				str[k] = (String)aList.get(k);
			}			
			
			((SSLServerSocket)serverSocket).setEnabledCipherSuites(str);
		} else {
			serverSocket=new ServerSocket(port);
		}
		
		return serverSocket;
	} 
				
	public static void main(String[] args) {
		int proxyPort 		= 3333;
		SSLDCMProxy		sslDcmProxy;
		
		try {
			if (args.length >= 1){
				fileProperties = args[0];
			} else{
				fileProperties = "confproxy.txt";
			}
			SSLDCMProxy.init();
			Socket			socket;
						
			ServerSocket	serverSocket = buildServerSocket(secure,addCipher,proxyPort,keyStore,password,trustStore,requierePeerAuth);
			System.out.println("Listen connection on port: "+proxyPort);
			while(true) {
				socket		= serverSocket.accept();				
				sslDcmProxy	= new SSLDCMProxy(socket);
				sslDcmProxy.start();
			}
		} catch (BindException e) {
			System.out.println("port "+proxyPort+" in use");			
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