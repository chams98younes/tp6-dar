package corbaServer;

import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;

import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;

import service.BanqueImpl;

public class BanqueServer {
    public static void main(String[] args) {
        try {
            // a. Initialiser l'ORB
            ORB orb = ORB.init(args, null);

            // b. Initialiser le POA : référence sur RootPOA + activation du POAManager
            POA rootPOA = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootPOA.the_POAManager().activate();

            // c. Configurer l'annuaire JNDI (jndi.properties + ORB partagé)
            Properties env = new Properties();
            env.put("java.naming.corba.orb", orb);
            Context ctx = new InitialContext(env);

            // d. Créer le servant
            BanqueImpl servant = new BanqueImpl();

            // e. Enregistrer sa référence (ORB + annuaire de noms)
            org.omg.CORBA.Object ref = rootPOA.servant_to_reference(servant);
            ctx.rebind("BanqueService", ref);
            System.out.println("Serveur CORBA prêt : BanqueService enregistré.");

            // f. Mettre l'ORB en attente des requêtes clients
            orb.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
