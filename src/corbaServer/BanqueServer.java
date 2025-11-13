package corbaServer;

import org.omg.CORBA.ORB;
import org.omg.CosNaming.NameComponent;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;

import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;
import service.BanqueServant;

public class BanqueServer {
    public static void main(String[] args) {
        try {
            System.out.println("🚀 Démarrage du serveur CORBA Banque...");
            
            // Initialisation ORB
            ORB orb = ORB.init(args, null);
            
            // Récupérer une référence vers le POA
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();
            
            // Créer le servant
            BanqueServant servant = new BanqueServant();
            servant.setORB(orb);
            
            // Obtenir une référence vers le servant
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(servant);
            IBanqueRemote href = IBanqueRemoteHelper.narrow(ref);
            
            // Obtenir une référence vers le naming service
            org.omg.CORBA.Object objRef = orb.resolve_initial_references("NameService");
            NamingContextExt ncRef = NamingContextExtHelper.narrow(objRef);
            
            // Lier l'objet dans le naming service
            String name = "Banque";
            NameComponent[] path = ncRef.to_name(name);
            ncRef.rebind(path, href);
            
            System.out.println("🎉 Serveur Banque CORBA prêt et en attente...");
            
            // Attendre les invocations
            orb.run();
            
        } catch (Exception e) {
            System.err.println("ERROR: " + e);
            e.printStackTrace();
        }
    }
}