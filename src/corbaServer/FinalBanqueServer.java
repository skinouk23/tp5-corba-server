package corbaServer;

import org.omg.CORBA.ORB;
import org.omg.CORBA.SystemException;
import org.omg.CORBA.portable.InputStream;
import org.omg.CORBA.portable.OutputStream;
import org.omg.CORBA.portable.ResponseHandler;
import org.omg.CosNaming.NameComponent;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;
import corbaBanque.IBanqueRemotePOA;

import java.util.HashMap;
import java.util.Map;

public class FinalBanqueServer {
    
    // Implémentation interne du servant
    static class BanqueServant extends IBanqueRemotePOA {
        private Map<Integer, Compte> comptes = new HashMap<>();
        private int dernierCode = 0;
        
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
    
    public static void main(String[] args) {
        try {
            System.out.println("🚀 Démarrage du serveur CORBA Banque...");
            
            // Initialisation ORB
            ORB orb = ORB.init(args, null);
            
            // Récupération RootPOA
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();
            
            // Création du servant
            BanqueServant servant = new BanqueServant();
            
            // Obtention de la référence
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(servant);
            
            // Conversion vers l'interface
            IBanqueRemote banqueRef = IBanqueRemoteHelper.narrow(ref);
            
            // Vérification que la référence n'est pas nulle
            if (banqueRef == null) {
                System.err.println("❌ La référence CORBA est nulle");
                return;
            }
            
            // Service de nommage
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);
            
            // Enregistrement
            String name = "Banque";
            NameComponent[] path = ncRef.to_name(name);
            ncRef.rebind(path, banqueRef);
            
            System.out.println("✅ Serveur Banque CORBA démarré avec succès!");
            System.out.println("📡 Service enregistré sous: '" + name + "'");
            System.out.println("⏳ En attente de requêtes clients...");
            
            // Attente
            orb.run();
            
        } catch (Exception e) {
            System.err.println("❌ Erreur serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}