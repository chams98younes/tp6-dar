package service;

import java.util.HashMap;
import java.util.Map;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemotePOA;

/**
 * Servant CORBA : hérite de IBanqueRemotePOA (généré par idlj)
 * et implémente le code métier de IBanqueRemoteOperations.
 */
public class BanqueImpl extends IBanqueRemotePOA {

    // 1 EUR = 3.4 TND (taux indicatif)
    private static final double TAUX_EUR_TND = 3.4;

    private final Map<Integer, Compte> comptes = new HashMap<Integer, Compte>();

    @Override
    public synchronized void creerCompte(Compte cpte) {
        if (comptes.containsKey(cpte.code)) {
            System.out.println("Création refusée : le compte " + cpte.code + " existe déjà.");
            return;
        }
        comptes.put(cpte.code, cpte);
        System.out.println("Compte créé : code=" + cpte.code + ", solde=" + cpte.solde);
    }

    @Override
    public synchronized void verser(float mt, int code) {
        Compte c = comptes.get(code);
        if (c == null) {
            System.out.println("Versement impossible : compte " + code + " inexistant.");
            return;
        }
        c.solde += mt;
        System.out.println("Versement de " + mt + " sur le compte " + code);
    }

    @Override
    public synchronized void retirer(float mt, int code) {
        Compte c = comptes.get(code);
        if (c == null) {
            System.out.println("Retrait impossible : compte " + code + " inexistant.");
            return;
        }
        if (c.solde < mt) {
            System.out.println("Retrait refusé : solde insuffisant sur le compte " + code);
            return;
        }
        c.solde -= mt;
        System.out.println("Retrait de " + mt + " sur le compte " + code);
    }

    @Override
    public synchronized Compte getCompte(int code) {
        Compte c = comptes.get(code);
        if (c == null) {
            // IDL sans exception : on renvoie un compte "vide" (code = -1)
            return new Compte(-1, 0f);
        }
        return new Compte(c.code, c.solde);
    }

    @Override
    public synchronized Compte[] getComptes() {
        Compte[] tab = new Compte[comptes.size()];
        int i = 0;
        for (Compte c : comptes.values()) {
            tab[i++] = new Compte(c.code, c.solde);
        }
        return tab;
    }

    @Override
    public double conversion(float mt) {
        return mt * TAUX_EUR_TND;
    }
}
