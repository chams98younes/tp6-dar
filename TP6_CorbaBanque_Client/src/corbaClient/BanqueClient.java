package corbaClient;

import java.util.Properties;

import javax.naming.Context;
import javax.naming.InitialContext;

import org.omg.CORBA.ORB;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;

public class BanqueClient {
    public static void main(String[] args) {
        try {
            ORB orb = ORB.init(args, null);

            // a. Propriétés de l'annuaire JNDI (jndi.properties + ORB)
            Properties env = new Properties();
            env.put("java.naming.corba.orb", orb);
            Context ctx = new InitialContext(env);

            // b. Récupérer la référence de l'objet distant
            org.omg.CORBA.Object ref = (org.omg.CORBA.Object) ctx.lookup("BanqueService");

            // c. Convertir la référence en Stub (narrow)
            IBanqueRemote stub = IBanqueRemoteHelper.narrow(ref);

            // d. Appels distants : test de chaque méthode
            stub.creerCompte(new Compte(1, 1000f));
            stub.creerCompte(new Compte(2, 500f));

            stub.verser(250f, 1);
            stub.retirer(100f, 2);

            Compte c = stub.getCompte(1);
            System.out.println("getCompte(1) -> code=" + c.code + ", solde=" + c.solde);

            System.out.println("Liste des comptes :");
            for (Compte x : stub.getComptes()) {
                System.out.println("  code=" + x.code + ", solde=" + x.solde);
            }

            System.out.println("conversion(500 EUR) = " + stub.conversion(500f) + " DT");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
