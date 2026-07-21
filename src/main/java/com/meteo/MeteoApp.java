package com.meteo;

import org.apache.jena.query.*;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.util.FileManager;

import java.io.InputStream;
import java.util.List;

public class MeteoApp {

    private static final String ONTOLOGY_FILE = "meteo-2.rdf";
    private static final String NS = "http://www.semanticweb.org/ontometeo#";

    public static void main(String[] args) {
        System.out.println("=== Application Météo avec Apache Jena ===\n");

        // Charger le modèle RDF
        Model model = loadModel();
        if (model == null) {
            System.err.println("Erreur lors du chargement du modèle RDF");
            return;
        }

        System.out.println("Modèle chargé avec succès!");
        System.out.println("Taille du modèle: " + model.size() + " triplets\n");

        // Exécuter différentes requêtes
        queryLocalites(model);
        queryStations(model);
        queryPhenomenes(model);
        queryMesures(model);
        queryAlertesInondation(model);
        queryRisqueInondation(model);

        // Fermer le modèle
        model.close();
    }

    private static Model loadModel() {
        try {
            Model model = ModelFactory.createDefaultModel();
            InputStream in = FileManager.get().open(ONTOLOGY_FILE);
            if (in == null) {
                System.err.println("Fichier non trouvé: " + ONTOLOGY_FILE);
                return null;
            }
            model.read(in, null);
            in.close();
            return model;
        } catch (Exception e) {
            System.err.println("Erreur de chargement: " + e.getMessage());
            return null;
        }
    }

    private static void queryLocalites(Model model) {
        System.out.println("--- Localités ---");
        
        String queryString = 
            "PREFIX onto: <" + NS + "> " +
            "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
            "SELECT ?localite ?nom ?region " +
            "WHERE { " +
            "  ?localite rdf:type onto:localite . " +
            "  ?localite onto:nom ?nom . " +
            "  ?localite onto:region ?region . " +
            "}";

        executeQuery(model, queryString);
    }

    private static void queryStations(Model model) {
        System.out.println("\n--- Stations ---");
        
        String queryString = 
            "PREFIX onto: <" + NS + "> " +
            "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
            "SELECT ?station ?nom ?localite " +
            "WHERE { " +
            "  ?station rdf:type onto:station . " +
            "  ?station onto:nom ?nom . " +
            "  ?station onto:seSitueDans ?localite . " +
            "  ?localite onto:nom ?localiteNom . " +
            "}";

        executeQuery(model, queryString);
    }

    private static void queryPhenomenes(Model model) {
        System.out.println("\n--- Phénomènes ---");
        
        String queryString = 
            "PREFIX onto: <" + NS + "> " +
            "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
            "SELECT ?phenomene ?type ?intensite ?date " +
            "WHERE { " +
            "  ?phenomene rdf:type onto:phenomene . " +
            "  ?phenomene onto:type ?type . " +
            "  OPTIONAL { ?phenomene onto:intensite ?intensite } . " +
            "  OPTIONAL { ?phenomene onto:date ?date } . " +
            "}";

        executeQuery(model, queryString);
    }

    private static void queryMesures(Model model) {
        System.out.println("\n--- Mesures ---");
        
        String queryString = 
            "PREFIX onto: <" + NS + "> " +
            "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
            "SELECT ?mesure ?type ?valeur ?date " +
            "WHERE { " +
            "  ?mesure rdf:type onto:mesure . " +
            "  ?mesure onto:type ?type . " +
            "  ?mesure onto:valeur ?valeur . " +
            "  OPTIONAL { ?mesure onto:date ?date } . " +
            "}";

        executeQuery(model, queryString);
    }

    private static void queryAlertesInondation(Model model) {
        System.out.println("\n--- Alertes d'Inondation ---");
        
        String queryString = 
            "PREFIX onto: <" + NS + "> " +
            "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
            "SELECT ?phenomene ?type ?intensite " +
            "WHERE { " +
            "  ?phenomene rdf:type onto:AlerteInondation . " +
            "  ?phenomene onto:type ?type . " +
            "  ?phenomene onto:intensite ?intensite . " +
            "}";

        executeQuery(model, queryString);
    }

    private static void queryRisqueInondation(Model model) {
        System.out.println("\n--- Localités à risque d'inondation ---");
        
        String queryString = 
            "PREFIX onto: <" + NS + "> " +
            "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
            "SELECT ?localite ?nom ?risque " +
            "WHERE { " +
            "  ?localite rdf:type onto:localite . " +
            "  ?localite onto:nom ?nom . " +
            "  ?localite onto:aRisqueInondation ?risque . " +
            "  FILTER (?risque = true) " +
            "}";

        executeQuery(model, queryString);
    }

    private static void executeQuery(Model model, String queryString) {
        try {
            Query query = QueryFactory.create(queryString);
            QueryExecution qexec = QueryExecutionFactory.create(query, model);

            ResultSet results = qexec.execSelect();

            if (!results.hasNext()) {
                System.out.println("Aucun résultat trouvé");
            } else {
                // Afficher les en-têtes
                List<String> varNames = results.getResultVars();
                System.out.println(String.join(" | ", varNames));
                System.out.println("-".repeat(80));

                // Afficher les résultats
                while (results.hasNext()) {
                    QuerySolution solution = results.next();
                    StringBuilder row = new StringBuilder();
                    for (String varName : varNames) {
                        if (solution.contains(varName)) {
                            row.append(solution.get(varName)).append(" | ");
                        } else {
                            row.append(" | ");
                        }
                    }
                    System.out.println(row.toString());
                }
            }

            qexec.close();
        } catch (Exception e) {
            System.err.println("Erreur lors de l'exécution de la requête: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
