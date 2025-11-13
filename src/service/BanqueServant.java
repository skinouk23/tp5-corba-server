package service;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;
import corbaBanque.IBanqueRemotePOA;

import org.omg.CORBA.ORB;
import org.omg.CORBA.SystemException;
import org.omg.CORBA.portable.InputStream;
import org.omg.CORBA.portable.OutputStream;
import org.omg.CORBA.portable.ResponseHandler;
import org.omg.PortableServer.POA;

import java.util.HashMap;
import java.util.Map;

public class BanqueServant extends IBanqueRemotePOA {
    private Map<Integer, Compte> comptes = new HashMap<>();
    private int dernierCode = 0;
    private ORB orb;
    
    public void setORB(ORB orb_val) {
        orb = orb_val;
    }
    
    @Override
    public void creerCompte(Compte cpte) {
        if (cpte.code == 0) {
            cpte.code = ++dernierCode;
        }
        comptes.put(cpte.code, cpte);
        System.out.println("✓ Compte créé - Code: " + cpte.code + ", Solde: " + cpte.solde);
    }
    
    @Override
    public boolean verser(float mt, int code) {
        Compte compte = comptes.get(code);
        if (compte != null) {
            compte.solde += mt;
            System.out.println("✓ Versement de " + mt + " sur compte " + code);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean retirer(float mt, int code) {
        Compte compte = comptes.get(code);
        if (compte != null && compte.solde >= mt) {
            compte.solde -= mt;
            System.out.println("✓ Retrait de " + mt + " sur compte " + code);
            return true;
        }
        return false;
    }
    
    @Override
    public Compte getCompte(int code) {
        return comptes.get(code);
    }
    
    @Override
    public Compte[] getComptes() {
        return comptes.values().toArray(new Compte[0]);
    }
    
    @Override
    public double conversion(float mt) {
        return mt * 10.5;
    }

	@Override
	public OutputStream _invoke(String method, InputStream input, ResponseHandler handler) throws SystemException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String[] _all_interfaces(POA poa, byte[] objectId) {
		// TODO Auto-generated method stub
		return null;
	}
}