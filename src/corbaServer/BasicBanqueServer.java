package corbaServer;

import org.omg.CORBA.ORB;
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

public class BasicBanqueServer {
    
    // Implémentation interne qui étend IBanqueRemotePOA
    static class BanqueServiceImpl extends IBanqueRemotePOA {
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
            System.out.println("✗ Compte " + code + " non trouvé");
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
            System.out.println("✗ Retrait impossible sur compte " + code);
            return false;
        }
        
        @Override
        public Compte getCompte(int code) {
            Compte compte = comptes.get(code);
            System.out.println("✓ Consultation compte " + code);
            return compte;
        }
        
        @Override
        public Compte[] getComptes() {
            Compte[] result = comptes.values().toArray(new Compte[0]);
            System.out.println("✓ Liste de " + result.length + " comptes");
            return result;
        }
        
        @Override
        public double conversion(float mt) {
            double result = mt * 10.5;
            System.out.println("✓ Conversion: " + mt + " → " + result);
            return result;
        }
    }
    
    public static void main(String[] args) {
        try {
            System.out.println("🚀 Démarrage du serveur CORBA Banque...");
            
            // Initialiser ORB
            String[] orbArgs = {"-ORBInitialPort", "900"};
            ORB orb = ORB.init(orbArgs, null);
            
            // Obtenir le POA racine
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();
            
            // Créer le servant
            BanqueServiceImpl servant = new BanqueServiceImpl();
            
            // Méthode CORRECTE : utiliser servant_to_reference
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(servant);
            IBanqueRemote banqueRef = IBanqueRemoteHelper.narrow(ref);
            
            // Vérifier que la référence n'est pas nulle
            if (banqueRef == null) {
                System.err.println("❌ La référence CORBA est nulle");
                return;
            }
            
            // Obtenir le service de noms
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);
            
            // Lier l'objet
            NameComponent[] name = ncRef.to_name("Banque");
            ncRef.rebind(name, banqueRef);
            
            System.out.println("✅ Serveur CORBA Banque démarré avec succès!");
            System.out.println("📡 Service enregistré sous: 'Banque'");
            System.out.println("🌐 Port: 900");
            System.out.println("⏳ En attente de clients...");
            
            orb.run();
            
        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}