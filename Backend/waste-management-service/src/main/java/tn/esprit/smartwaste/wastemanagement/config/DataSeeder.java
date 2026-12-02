package tn.esprit.smartwaste.wastemanagement.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.entity.*;
import tn.esprit.smartwaste.wastemanagement.repository.*;

import java.util.Map;

/**
 * Données de DÉMONSTRATION, insérées une seule fois quand la base est vide.
 * Désactivable avec app.seed.enabled=false.
 * Les facteurs d'impact ci-dessous sont des valeurs de démonstration : l'équipe doit les remplacer
 * par des facteurs sourcés (ADEME, US EPA WARM...) avant la soutenance, via PUT /api/impact/factors/{id}.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String DEMO_SOURCE =
            "VALEUR DE DÉMONSTRATION - à remplacer par un facteur sourcé (ex. ADEME Base Empreinte, US EPA WARM)";
    private static final String VALORISATION_SOURCE =
            "Texte de démonstration - à compléter avec une source publique citée (ex. ANGed, ADEME)";

    private final WasteCategoryRepository categories;
    private final WasteItemRepository items;
    private final SortingRuleRepository rules;
    private final SeparationGuidelineRepository guidelines;
    private final ValorisationInfoRepository valorisations;
    private final ImpactFactorRepository impactFactors;

    public DataSeeder(WasteCategoryRepository categories, WasteItemRepository items, SortingRuleRepository rules,
                      SeparationGuidelineRepository guidelines, ValorisationInfoRepository valorisations,
                      ImpactFactorRepository impactFactors) {
        this.categories = categories;
        this.items = items;
        this.rules = rules;
        this.guidelines = guidelines;
        this.valorisations = valorisations;
        this.impactFactors = impactFactors;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categories.count() > 0) {
            log.info("MS4 : base déjà remplie, aucune donnée de démonstration ajoutée");
            return;
        }

        // ---------- Catégories ----------
        categories.save(new WasteCategory("PLASTIC", "Plastique", "jaune", true));
        categories.save(new WasteCategory("PAPER_CARDBOARD", "Papier et carton", "bleu", true));
        categories.save(new WasteCategory("GLASS", "Verre", "vert", true));
        categories.save(new WasteCategory("METAL", "Métal", "jaune", true));
        categories.save(new WasteCategory("TEXTILE", "Textiles et vêtements", "conteneur textile", true));
        categories.save(new WasteCategory("ELECTRONIC", "Petits appareils électroniques", "point de collecte", true));
        categories.save(new WasteCategory("HAZARDOUS", "Déchets dangereux", "point de collecte dédié", false));
        categories.save(new WasteCategory("BULKY", "Encombrants", "centre de collecte", false));
        categories.save(new WasteCategory("GENERAL", "Déchets ordinaires", "gris", false));

        // ---------- Objets + règles ----------
        WasteItem pizza = item("PAPER_CARDBOARD", "Boîte de pizza", "علبة بيتزا", "Pizza box", "carton", "Bac bleu");
        rule(pizza, 1, Map.of("clean", false), SortingDecision.POUBELLE_ORDINAIRE,
                "Un carton souillé par des graisses ne peut pas être recyclé : jetez-le avec les déchets ordinaires.");
        rule(pizza, 2, Map.of(), SortingDecision.RECYCLER,
                "Une boîte propre et sèche se recycle avec les papiers et cartons.");

        WasteItem bottle = item("PLASTIC", "Bouteille en plastique", "قارورة بلاستيكية", "Plastic bottle", "PET", "Bac jaune");
        rule(bottle, 1, Map.of(), SortingDecision.RECYCLER, "Videz la bouteille ; le bouchon peut rester vissé.");

        WasteItem yogurt = item("PLASTIC", "Pot de yaourt", "علبة ياغورت", "Yogurt pot", "PS", "Bac jaune");
        rule(yogurt, 1, Map.of(), SortingDecision.RECYCLER, "Videz bien le pot, inutile de le laver.");

        WasteItem battery = item("HAZARDOUS", "Pile", "بطارية", "Battery", "métaux lourds", "Point de collecte dédié");
        rule(battery, 1, Map.of(), SortingDecision.DEPOT_DANGEREUX,
                "Les piles contiennent des métaux toxiques : déposez-les dans un point de collecte dédié.");

        WasteItem bulb = item("HAZARDOUS", "Ampoule basse consommation", "مصباح موفر للطاقة", "Energy-saving bulb",
                "verre + mercure", "Point de collecte dédié");
        rule(bulb, 1, Map.of(), SortingDecision.DEPOT_DANGEREUX,
                "Ces ampoules contiennent du mercure : ne les cassez pas et rapportez-les en point de collecte.");

        WasteItem jar = item("GLASS", "Bocal en verre", "مرطبان زجاجي", "Glass jar", "verre", "Bac vert");
        rule(jar, 1, Map.of(), SortingDecision.RECYCLER, "Retirez le couvercle (à trier avec les métaux) et videz le bocal.");

        WasteItem can = item("METAL", "Canette", "علبة مشروب معدنية", "Drink can", "aluminium", "Bac jaune");
        rule(can, 1, Map.of(), SortingDecision.RECYCLER, "Videz la canette, inutile de l'écraser.");

        WasteItem phone = item("ELECTRONIC", "Téléphone portable", "هاتف محمول", "Mobile phone", "électronique", "Centre de recyclage");
        rule(phone, 1, Map.of(), SortingDecision.CENTRE_UNIQUEMENT,
                "Les appareils électroniques se déposent dans un centre qui les accepte (métaux et batterie à récupérer).");

        WasteItem clothes = item("TEXTILE", "Vêtement usé", "ملابس مستعملة", "Old clothes", "textile", "Conteneur textile");
        rule(clothes, 1, Map.of("soiled", true), SortingDecision.POUBELLE_ORDINAIRE,
                "Un textile mouillé ou souillé ne peut pas être valorisé.");
        rule(clothes, 2, Map.of(), SortingDecision.RECYCLER,
                "Déposez les vêtements propres et secs, dans un sac fermé, au conteneur textile.");

        WasteItem mattress = item("BULKY", "Matelas", "فراش", "Mattress", "mousse + ressorts", "Centre de collecte");
        rule(mattress, 1, Map.of(), SortingDecision.CENTRE_UNIQUEMENT,
                "Un matelas est un encombrant : déposez-le dans un centre de collecte ou demandez un ramassage.");

        item("PAPER_CARDBOARD", "Journal", "جريدة", "Newspaper", "papier", "Bac bleu");   // sans règle : décision par défaut
        WasteItem tissue = item("GENERAL", "Mouchoir usagé", "منديل مستعمل", "Used tissue", "papier souillé", "Bac gris");
        rule(tissue, 1, Map.of(), SortingDecision.POUBELLE_ORDINAIRE,
                "Les mouchoirs et essuie-tout usagés ne se recyclent pas.");

        // ---------- Consignes ----------
        guidelines.save(new SeparationGuideline("PLASTIC", "Videz les emballages, inutile de les laver. Ne les imbriquez pas.",
                "Bouteilles, flacons, pots, barquettes, films", "Jouets, objets en plastique dur, emballages très sales"));
        guidelines.save(new SeparationGuideline("PAPER_CARDBOARD", "Aplatissez les cartons. Gardez-les secs.",
                "Journaux, cartons propres, boîtes, papiers", "Cartons gras ou mouillés, mouchoirs, papier peint"));
        guidelines.save(new SeparationGuideline("GLASS", "Videz les contenants et retirez les bouchons et couvercles.",
                "Bouteilles, bocaux, pots en verre", "Vaisselle, miroirs, vitres, ampoules"));
        guidelines.save(new SeparationGuideline("METAL", "Videz les contenants.",
                "Canettes, boîtes de conserve, couvercles, aérosols vides", "Objets métalliques volumineux (centre de collecte)"));
        guidelines.save(new SeparationGuideline("TEXTILE", "Vêtements propres et secs, dans un sac fermé.",
                "Vêtements, linge de maison, chaussures liées par paire", "Textiles mouillés ou souillés"));
        guidelines.save(new SeparationGuideline("ELECTRONIC", "Ne démontez pas l'appareil. Retirez les piles si possible.",
                "Téléphones, chargeurs, petits appareils", "Gros électroménager (encombrants)"));
        guidelines.save(new SeparationGuideline("HAZARDOUS", "Gardez le produit dans son emballage d'origine, fermé.",
                "Piles, ampoules basse consommation, peintures, produits chimiques", "Déchets ordinaires"));

        // ---------- Valorisation ----------
        valorisations.save(new ValorisationInfo("PLASTIC", "Tri, broyage, lavage puis fonte en granulés.",
                "Nouvelles bouteilles, fibres textiles, tuyaux", VALORISATION_SOURCE));
        valorisations.save(new ValorisationInfo("PAPER_CARDBOARD", "Mise en pâte avec de l'eau, puis désencrage.",
                "Carton d'emballage, papier recyclé", VALORISATION_SOURCE));
        valorisations.save(new ValorisationInfo("GLASS", "Broyage puis fusion du calcin.",
                "Nouvelles bouteilles et bocaux, recyclables sans fin", VALORISATION_SOURCE));
        valorisations.save(new ValorisationInfo("METAL", "Tri magnétique ou par courants de Foucault, puis fonte.",
                "Nouvelles canettes, pièces métalliques", VALORISATION_SOURCE));

        // ---------- Facteurs d'impact (DÉMONSTRATION) ----------
        impactFactors.save(new ImpactFactor("PLASTIC", 1.5, 5.0, 10.0, DEMO_SOURCE));
        impactFactors.save(new ImpactFactor("PAPER_CARDBOARD", 0.9, 4.0, 25.0, DEMO_SOURCE));
        impactFactors.save(new ImpactFactor("GLASS", 0.3, 0.7, 1.0, DEMO_SOURCE));
        impactFactors.save(new ImpactFactor("METAL", 4.0, 14.0, 5.0, DEMO_SOURCE));

        log.info("MS4 : données de démonstration ajoutées ({} catégories, {} objets, {} règles)",
                categories.count(), items.count(), rules.count());
    }

    private WasteItem item(String category, String fr, String ar, String en, String material, String bin) {
        WasteItem item = new WasteItem(category, fr, ar, en, material, bin);
        item.setStatus(ItemStatus.PUBLISHED);
        return items.save(item);
    }

    private void rule(WasteItem item, int priority, Map<String, Object> conditions,
                      SortingDecision decision, String explanation) {
        rules.save(new SortingRule(item.getId(), priority, conditions, decision, explanation));
    }
}
