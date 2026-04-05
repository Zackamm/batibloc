README – Simulation de construction à partir de plans PDF



Cours : GLO-2004 / IFT-2007  

Hiver 2026

Université Laval



**1. Description du projet**



Ce projet consiste à développer une application permettant d’importer un plan de bâtiment sous forme de fichier PDF et de manipuler les différentes vues du plan.



Les plans de bâtiments contiennent généralement plusieurs pages représentant différentes façades ou détails techniques. L’application transforme donc chaque page du PDF en une vue afin que l’utilisateur puisse travailler avec celles qui sont pertinentes.



Cette première version du logiciel permet principalement de :



* importer un fichier PDF
* visualiser les différentes pages du plan
* supprimer les vues inutiles
* rogner les vues pour garder seulement la partie correspondant au bâtiment
* entrer l’échelle associée à chaque vue



Ces fonctionnalités servent de base pour les étapes suivantes du projet, où le logiciel permettra éventuellement de calculer le nombre de blocs nécessaires pour construire les murs du bâtiment.



**2. Fonctionnalités disponibles**



**a. Importation d’un plan PDF**



L’utilisateur peut importer un fichier PDF contenant plusieurs pages.



Lors de l’importation :



* &nbsp;chaque page du PDF devient une vue dans l’application
* l’image de la page est affichée dans l’interface
* toutes les vues peuvent ensuite être manipulées individuellement



**b. Visualisation des vues**



Après l’importation, l’utilisateur peut :



* naviguer entre les différentes vues
* afficher la page souhaitée
* consulter les plans importés



Cela permet de parcourir facilement les différentes façades du bâtiment.



**c. Suppression de vues**



Certains plans contiennent des pages qui ne sont pas nécessaires (par exemple la page titre ou des détails techniques).



L’application permet donc de :



* sélectionner une vue
* supprimer une ou plusieurs vues



Cela permet généralement de conserver seulement les vues représentant les façades du bâtiment.



**d. Rognage des vues**



Une page de plan peut contenir beaucoup d’éléments qui ne sont pas utiles pour la construction.



L’utilisateur peut donc rogner l’image afin de conserver seulement la partie correspondant au bâtiment.



Le rognage :



* s’effectue directement sur l’image
* s’applique uniquement à la vue sélectionnée
* permet de préparer correctement les vues pour les prochaines étapes du projet



**e. Échelle du plan**



L’utilisateur doit également entrer l’échelle du plan pour chaque vue.



L’échelle est importante car elle permettra plus tard de calculer les dimensions réelles des zones du bâtiment.



Chaque vue peut avoir sa propre échelle.



**3. Architecture de l’application**



L’application utilise une structure simple séparant les différentes responsabilités du système :



* La vue : gère l’interface et l’affichage
* Le contrôleur : reçoit les actions de l’utilisateur et coordonne les opérations
* Le domaine : contient la logique et les données du projet



Le contrôleur a été conçu pour respecter les contraintes demandées dans l’énoncé :



* il ne retourne pas directement d’objets complexes du domaine
* ses méthodes publiques n’utilisent pas d’objets complexes comme paramètres
* il sert d’intermédiaire entre la vue et la logique du programme



Lorsque nécessaire, des DTO (Data Transfer Objects) sont utilisés pour transmettre seulement les informations nécessaires à l’interface.



**4. Exécution de l’application**



L’application est fournie sous forme de fichier .jar.



Prérequis : Java 25



Lancer l’application



Dans un terminal : java -jar nom-du-projet.jar



**5. Scénario d’utilisation**



Voici le scénario principal qui peut être réalisé avec l’application :



* Lancer le fichier .jar
* Importer un fichier PDF contenant plusieurs pages
* Visualiser les différentes vues créées à partir du PDF
* Supprimer les vues qui ne sont pas nécessaires
* Rogner les vues pour garder seulement la partie utile
* Entrer l’échelle pour chaque vue



Après ces étapes, les vues sont prêtes pour les prochaines fonctionnalités du projet.



**6. Utilisation typique**



Un exemple d’utilisation :



l’utilisateur importe un plan PDF de plusieurs pages



* il supprime la page titre et les pages techniques
* il conserve seulement les pages représentant les façades du bâtiment
* il rogne les images pour ne garder que la partie du bâtiment
* il entre l’échelle correspondante pour chaque vue



Le projet est alors prêt pour la prochaine étape : l’identification des zones et le calcul des blocs nécessaires pour la construction.



**7. Évolutions futures**



Les prochaines versions du logiciel permettront notamment :



* de définir des zones de murs
* de représenter des ouvertures (portes et fenêtres)
* de gérer différentes formes de zones (rectangles, triangles, triangles tronqués)
* de calculer automatiquement le nombre de blocs nécessaires
* d’estimer le coût total du projet
