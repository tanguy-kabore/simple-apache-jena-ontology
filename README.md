# Application Météo avec Apache Jena

Application Java simple utilisant Apache Jena pour interroger l'ontologie météo à partir d'un fichier RDF local.

## Structure du projet

```
tp-meteo/
├── pom.xml                                    # Configuration Maven
├── meteo-2.rdf                                 # Ontologie météo
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── meteo/
│                   └── MeteoApp.java          # Classe principale
```

## Prérequis

- Java 11 ou supérieur
- Maven 3.6 ou supérieur

## Dépendances

- Apache Jena Core 4.9.0
- Apache Jena ARQ 4.9.0 (pour SPARQL)

## Compilation

```bash
mvn clean compile
```

## Exécution

L'application utilise le plugin Maven Shade pour créer un JAR exécutable avec toutes les dépendances incluses.

```bash
# Compiler et créer le JAR exécutable
mvn clean package

# Exécuter l'application
java -jar target\meteo-app-1.0-SNAPSHOT.jar
```

## Fonctionnalités

L'application effectue les requêtes SPARQL suivantes sur l'ontologie :

1. **Localités** : Liste toutes les localités avec leur nom et région
2. **Stations** : Liste toutes les stations météo et leur localisation
3. **Phénomènes** : Liste tous les phénomènes météorologiques (type, intensité, date)
4. **Mesures** : Liste toutes les mesures effectuées (type, valeur, date)
5. **Alertes d'inondation** : Liste les alertes d'inondation détectées
6. **Risques d'inondation** : Liste les localités à risque d'inondation

## Exemple de sortie

```
=== Application Météo avec Apache Jena ===

Modèle chargé avec succès!
Taille du modèle: 395 triplets

--- Localités ---
localite | nom | region
--------------------------------------------------------------------------------
http://www.semanticweb.org/ontometeo#bobo_dioulasso | Bobo-Dioulasso | Hauts-Bassins | 
http://www.semanticweb.org/ontometeo#ouagadougou | Ouagadougou | Centre |
http://www.semanticweb.org/ontometeo#dori | Dori | Sahel |

--- Stations ---
station | nom | localite
--------------------------------------------------------------------------------
http://www.semanticweb.org/ontometeo#station_dori | Station Dori | http://www.semanticweb.org/ontometeo#dori |
http://www.semanticweb.org/ontometeo#station_bobo | Station Bobo-Dioulasso | http://www.semanticweb.org/ontometeo#bobo_dioulasso |
http://www.semanticweb.org/ontometeo#station_ouaga | Station Ouagadougou | http://www.semanticweb.org/ontometeo#ouagadougou |

--- Phénomènes ---
phenomene | type | intensite | date
--------------------------------------------------------------------------------
http://www.semanticweb.org/ontometeo#precipitation_ouaga_2025 | precipitation | 25 | 2025-07-15T00:00:00 |
http://www.semanticweb.org/ontometeo#temperature_ouaga_2025 | temperature | 80 | 2025-07-15T00:00:00 |
http://www.semanticweb.org/ontometeo#temperature_bobo_2025 | temperature | 38 | 2025-04-10T00:00:00 |

--- Mesures ---
mesure | type | valeur | date
--------------------------------------------------------------------------------
http://www.semanticweb.org/ontometeo#temp_ouaga_2025 | temperature | 36.5 | 2025-07-15T00:00:00 |
http://www.semanticweb.org/ontometeo#pluie_ouaga_2025 | precipitation | 60.0 | |
http://www.semanticweb.org/ontometeo#precipitation_bobo_2025 | precipitation | 45.2 | 2025-07-15T00:00:00 |

--- Alertes d'Inondation ---
phenomene | type | intensite
--------------------------------------------------------------------------------
http://www.semanticweb.org/ontometeo#precipitation_ouaga_2025 | precipitation | 25 |

--- Localités à risque d'inondation ---
localite | nom | risque
--------------------------------------------------------------------------------
http://www.semanticweb.org/ontometeo#ouagadougou | Ouagadougou | true |
```

## Personnalisation

Pour modifier les requêtes ou ajouter de nouvelles fonctionnalités, éditez le fichier `src/main/java/com/meteo/MeteoApp.java`.

L'ontologie est chargée depuis le fichier `meteo-2.rdf` situé à la racine du projet.
