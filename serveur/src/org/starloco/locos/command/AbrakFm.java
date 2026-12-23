package org.starloco.locos.command;

import org.starloco.locos.client.Player;
import org.starloco.locos.common.Formulas;
import org.starloco.locos.game.action.ExchangeAction;
import org.starloco.locos.game.world.World;
import org.starloco.locos.job.JobAction;
import org.starloco.locos.job.maging.Rune;
import org.starloco.locos.object.GameObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Fenetre de forgemagie du client (paquets EZ), limite de 101 et commandes .runes, .jets, .rune <stat> [pa|ra]. */
public final class AbrakFm {
    private AbrakFm() {}

    private static final int TYPE_RUNE = 78, TYPE_POTION = 26, SIGNATURE = 7508;

    /** nom court/long -> {rune simple, Pa, Ra} (0 = n'existe pas) */
    private static final Map<String, int[]> RUNES = new HashMap<>();
    /** effet (id) -> {rune simple, Pa, Ra} */
    public static final Map<Integer, int[]> RUNES_EFFET = new HashMap<>();
    public static final Map<Integer, String> NOMS = new HashMap<>();

    private static void rune(String hex, int[] ids, String... noms) {
        for (String n : noms) RUNES.put(n, ids);
        if (hex != null) for (String h : hex.split("/")) RUNES_EFFET.put(Integer.parseInt(h, 16), ids);
    }

    static {
        rune("76", new int[]{1519, 1545, 1551}, "fo", "force", "terre");
        rune("7c", new int[]{1521, 1546, 1552}, "sa", "sagesse", "sasa");
        rune("7e", new int[]{1522, 1547, 1553}, "ine", "intel", "intelligence", "feu");
        rune("7d", new int[]{1523, 1548, 1554}, "vi", "vita", "vitalite");
        rune("77", new int[]{1524, 1549, 1555}, "age", "agi", "agilite", "air");
        rune("7b", new int[]{1525, 1550, 1556}, "cha", "chance", "eau");
        rune("6f", new int[]{1557, 0, 0}, "pa");
        rune("80", new int[]{1558, 0, 0}, "pm", "pme");
        rune("75", new int[]{7438, 0, 0}, "po", "portee");
        rune("73", new int[]{7433, 0, 0}, "cri", "crit", "critique");
        rune("b2", new int[]{7434, 0, 0}, "so", "soin", "soins");
        rune("70/79", new int[]{7435, 0, 0}, "do", "dommage", "dommages");
        rune("8a", new int[]{7436, 10618, 10619}, "doper", "%do", "puissance");
        rune("dc", new int[]{7437, 0, 0}, "ren", "renvoi");
        rune("b6", new int[]{7442, 0, 0}, "invo", "invocation");
        rune("9e", new int[]{7443, 7444, 7445}, "pod", "pods");
        rune("e1", new int[]{7446, 10613, 0}, "pi", "piege");
        rune("e2", new int[]{7447, 10615, 10616}, "piper", "%piege");
        rune("ae", new int[]{7448, 7449, 7450}, "ini", "initiative");
        rune("b0", new int[]{7451, 10662, 0}, "prospe", "pp", "prospection");
        rune("f3", new int[]{7452, 0, 0}, "refeu");
        rune("f2", new int[]{7453, 0, 0}, "reair");
        rune("f1", new int[]{7454, 0, 0}, "reeau");
        rune("f0", new int[]{7455, 0, 0}, "reterre");
        rune("f4", new int[]{7456, 0, 0}, "reneutre");
        rune("d5", new int[]{7457, 0, 0}, "reperfeu", "%feu");
        rune("d4", new int[]{7458, 0, 0}, "reperair", "%air");
        rune("d2", new int[]{7459, 0, 0}, "repererre", "reperterre", "%terre");
        rune("d6", new int[]{7460, 0, 0}, "reperneutre", "%neutre");
        rune("d3", new int[]{7560, 0, 0}, "repereau", "%eau");
        rune(null, new int[]{10057, 0, 0}, "chasse");

        String[][] n = {
            {"7d", "Vitalite"}, {"76", "Force"}, {"7e", "Intelligence"}, {"7b", "Chance"}, {"77", "Agilite"},
            {"7c", "Sagesse"}, {"6f", "PA"}, {"80", "PM"}, {"75", "Portee"}, {"73", "Coups critiques"},
            {"b2", "Soins"}, {"70", "Dommages"}, {"79", "Dommages"}, {"8a", "% Dommages"}, {"ae", "Initiative"},
            {"9e", "Pods"}, {"b0", "Prospection"}, {"b6", "Invocations"}, {"e1", "Dommages pieges"},
            {"e2", "% Dommages pieges"}, {"dc", "Renvoi"}, {"d2", "% Res. terre"}, {"d3", "% Res. eau"},
            {"d4", "% Res. air"}, {"d5", "% Res. feu"}, {"d6", "% Res. neutre"}, {"f0", "Res. terre"},
            {"f1", "Res. eau"}, {"f2", "Res. air"}, {"f3", "Res. feu"}, {"f4", "Res. neutre"},
            {"9d", "- Pods"}, {"9a", "- Agilite"}, {"98", "- Chance"}, {"9b", "- Intelligence"},
            {"9c", "- Sagesse"}, {"99", "- Vitalite"}, {"9f", "- Force"},
        };
        for (String[] e : n) NOMS.put(Integer.parseInt(e[0], 16), e[1]);
    }

    public static JobAction atelier(Player p) {
        ExchangeAction<?> a = p.getExchangeAction();
        if (a == null || a.getType() != ExchangeAction.CRAFTING || !(a.getValue() instanceof JobAction)) return null;
        JobAction ja = (JobAction) a.getValue();
        return ja.isMaging() ? ja : null;
    }

    public static GameObject objetPose(JobAction ja) {
        for (int guid : ja.ingredients.keySet()) {
            GameObject o = World.world.getGameObject(guid);
            if (o == null) continue;
            int t = o.getTemplate().getType();
            if (t != TYPE_RUNE && t != TYPE_POTION && o.getTemplate().getId() != SIGNATURE) return o;
        }
        return null;
    }

    /** Certains modeles ont un maximum vide (7d#b###0d0+11) : 0. */
    private static int hexa(String s) {
        try { return Integer.parseInt(s, 16); } catch (NumberFormatException e) { return 0; }
    }

    /** Une ligne de jet : {effet, min, max, actuel} ; puis les exos/overs hors jets d'origine (min = max = 0). */
    public static List<int[]> lignes(GameObject o) {
        List<int[]> res = new ArrayList<>();
        Set<Integer> vus = new HashSet<>();
        for (String jet : o.getTemplate().getStrTemplate().split(",")) {
            String[] s = jet.split("#");
            if (s.length < 3 || s[0].isEmpty()) continue;
            int id;
            try { id = norme(Integer.parseInt(s[0], 16)); } catch (NumberFormatException e) { continue; }
            int min = hexa(s[1]), max = hexa(s[2]);
            if (max == 0) max = min;
            vus.add(id);
            res.add(new int[]{id, min, max, o.getStats().getEffect(id)});
        }
        for (Map.Entry<Integer, Integer> e : o.getStats().getEffects().entrySet())
            if (!vus.contains(e.getKey()) && e.getValue() != 0)
                res.add(new int[]{e.getKey(), 0, 0, e.getValue()});
        // Abrak : lignes exo vides (PA, PM, Portee, Invocation) pour pouvoir tenter un exo
        for (int exo : new int[]{0x6f, 0x80, 0x75, 0xb6})
            if (!vus.contains(exo) && o.getStats().getEffect(exo) == 0)
                res.add(new int[]{exo, 0, 0, 0});
        return res;
    }

    // ---------- limite de poids des exos (wiki.abrak.fr/metiers/forgemagie) ----------

    private static final double POIDS_MAX = 101.4001;

    private static int norme(int effet) { return effet == 112 ? 121 : effet; }   // dommages : 121 sur ce serveur

    /** Poids d'un seul point de cette stat (0 = pas de rune). Resistances : 4 en %, 5 en fixe, comme Abrak. */
    private static double poidsPoint(int effet) {
        if (effet >= 210 && effet <= 214) return 4;
        if (effet >= 240 && effet <= 244) return 5;
        double min = 0;
        for (Rune r : Rune.runes)
            if (r.getCharacteristic() == effet && (min == 0 || r.getWeight() / r.getBonus() < min)) min = r.getWeight() / r.getBonus();
        return min;
    }

    private static Map<Integer, Integer> natifs(GameObject o) {
        Map<Integer, Integer> m = new HashMap<>();
        for (int[] l : lignes(o)) if (l[2] > 0) m.merge(norme(l[0]), l[2], Integer::sum);
        return m;
    }

    /** null si la rune peut etre posee, sinon le message de refus (rune non consommee). */
    public static String refusExo(GameObject o, int effet, int bonus) {
        Map<Integer, Integer> actuels = new HashMap<>();
        for (Map.Entry<Integer, Integer> e : o.getStats().getEffects().entrySet()) actuels.merge(norme(e.getKey()), e.getValue(), Integer::sum);
        return refus(natifs(o), actuels, norme(effet), bonus, AbrakFm::poidsPoint);
    }

    /**
     * Sous le maximum d'origine : toujours permis. Au-dessus : la ligne entiere ne depasse pas 101,4 de poids,
     * et la somme de tout ce qui depasse l'origine (exos + overs) non plus.
     */
    static String refus(Map<Integer, Integer> natifs, Map<Integer, Integer> actuels, int effet, int bonus, java.util.function.IntToDoubleFunction poids) {
        int nouveau = actuels.getOrDefault(effet, 0) + bonus;
        if (nouveau <= natifs.getOrDefault(effet, 0)) return null;
        if (nouveau * poids.applyAsDouble(effet) > POIDS_MAX)
            return "Rune refusee : cette ligne depasserait 101 de poids. La rune n'est pas consommee.";
        double total = 0;
        Map<Integer, Integer> apres = new HashMap<>(actuels);
        apres.put(effet, nouveau);
        for (Map.Entry<Integer, Integer> e : apres.entrySet())
            total += Math.max(0, e.getValue() - natifs.getOrDefault(e.getKey(), 0)) * poids.applyAsDouble(e.getKey());
        return total > POIDS_MAX ? "Rune refusee : les exos de cet objet depasseraient 101 de poids. La rune n'est pas consommee." : null;
    }

    private static int quantiteSac(Player p, int templateId) {
        int n = 0;
        for (GameObject o : p.getItems().values())
            if (o.getTemplate().getId() == templateId && o.getPosition() == -1) n += o.getQuantity();
        return n;
    }

    private static int quantiteBanque(Player p, int templateId) {
        int n = 0;
        for (GameObject o : p.getAccount().getBank())
            if (o.getTemplate().getId() == templateId) n += o.getQuantity();
        return n;
    }

    public static String deplacerRunes(Player p, boolean ranger) {
        if (p.getFight() != null) return "Impossible en combat.";
        int n = 0;
        if (ranger) {
            JobAction ja = atelier(p);   // ne pas ranger une rune posee dans l'atelier
            Set<Integer> posees = ja == null ? new HashSet<>() : new HashSet<>(ja.ingredients.keySet());
            for (GameObject o : new ArrayList<>(p.getItems().values()))
                if (o.getTemplate().getType() == TYPE_RUNE && o.getPosition() == -1 && !posees.contains(o.getGuid())) {
                    p.addInBank(o.getGuid(), o.getQuantity(), false);
                    n++;
                }
            return n + " sorte(s) de runes rangee(s) en banque.";
        }
        for (GameObject o : new ArrayList<>(p.getAccount().getBank()))
            if (o.getTemplate().getType() == TYPE_RUNE) {
                p.removeFromBank(o.getGuid(), o.getQuantity());
                n++;
            }
        return n + " sorte(s) de runes sorties de la banque.";
    }

    /** Pose la rune (sac, sinon banque) et lance la fusion. Renvoie null si c'est parti, sinon le message d'erreur. */
    public static String appliquerRune(Player p, int runeId) {
        if (!estRune(runeId) && RUNES.values().stream().noneMatch(r -> r[0] == runeId)) return "Ce n'est pas une rune de forgemagie.";   // rune de chasse comprise
        return appliquerRune(p, runeId, true);
    }

    /** banque = false : la fenetre du client ne prend que dans le sac (la banque passe par "Runes en banque"). */
    private static synchronized String appliquerRune(Player p, int runeId, boolean banque) {
        JobAction ja = atelier(p);
        if (ja == null || objetPose(ja) == null) return "Ouvre un atelier de forgemagie et pose l'objet.";
        if (ja.getJobCraft() != null) return "Fusion deja en cours.";
        GameObject rune = p.getItemTemplate(runeId, 1);
        if (rune == null && banque) {
            for (GameObject b : new ArrayList<>(p.getAccount().getBank()))
                if (b.getTemplate().getId() == runeId) { p.removeFromBank(b.getGuid(), 1); break; }
            rune = p.getItemTemplate(runeId, 1);
        }
        if (rune == null) return banque ? "Tu n'as pas cette rune, ni sur toi ni en banque." : "Tu n'as pas cette rune sur toi (voir Runes en banque).";
        GameObject posee = runePosee(ja);
        if (posee != null && posee.getTemplate().getId() != runeId) {
            // une autre rune (Ga Pa...) est posee a la main : elle reste dans sa case, on la remet apres la fusion
            int garde = posee.getGuid(), qte = ja.ingredients.remove(garde);
            ja.ingredients.put(rune.getGuid(), 1);
            try {
                ja.fusionner(p);
            } finally {
                ja.ingredients.remove(rune.getGuid());   // fusion refusee : la rune du tableau n'a pas ete consommee
                GameObject o = p.getItems().get(garde);
                if (o != null) {
                    qte = Math.min(qte, o.getQuantity());
                    ja.ingredients.put(garde, qte);
                    p.send("EMKO+" + garde + "|" + qte);
                }
            }
            return null;
        }
        if (posee == null) {
            for (Map.Entry<Integer, Integer> e : new ArrayList<>(ja.ingredients.entrySet())) {
                GameObject o = World.world.getGameObject(e.getKey());
                if (o != null && o.getTemplate().getType() == TYPE_POTION) ja.addIngredient(p, e.getKey(), -e.getValue());
            }
            ja.addIngredient(p, rune.getGuid(), 1);
        }
        ja.fusionner(p);
        return null;
    }

    // ---------- fenetre de forgemagie du client (paquets EZ) ----------

    /** Etat de l'objet juste avant une fusion. */
    public static final class Photo {
        final int rune;
        final Map<Integer, Integer> jets;
        Photo(int rune, Map<Integer, Integer> jets) { this.rune = rune; this.jets = jets; }
    }

    private static GameObject runePosee(JobAction ja) {
        for (int guid : ja.ingredients.keySet()) {
            GameObject o = World.world.getGameObject(guid);
            if (o != null && o.getTemplate().getType() == TYPE_RUNE) return o;
        }
        return null;
    }

    private static GameObject potionPosee(JobAction ja) {
        for (int guid : ja.ingredients.keySet()) {
            GameObject o = World.world.getGameObject(guid);
            if (o != null && o.getTemplate().getType() == TYPE_POTION) return o;
        }
        return null;
    }

    private static Map<Integer, Integer> jets(GameObject o) {
        Map<Integer, Integer> m = new LinkedHashMap<>();
        if (o != null) for (int[] l : lignes(o)) m.put(l[0], l[3]);
        return m;
    }

    public static Photo photo(JobAction ja) {
        try {
            GameObject r = runePosee(ja);
            if (r == null) r = potionPosee(ja);
            return new Photo(r == null ? 0 : r.getTemplate().getId(), jets(objetPose(ja)));
        } catch (Exception e) { return null; }
    }

    /** Fin de fusion : "EZFresultat;rune;effet:ecart,effet:ecart;%succes,%neutre,%echec" (0 succes, 1 neutre, 2 echec) puis l'etat "EZE". */
    public static void resultat(Player p, JobAction ja, Photo avant) {
        if (p == null) return;
        try {
            if (avant != null && ja.fmResultat >= 0) {
                Map<Integer, Integer> apres = jets(objetPose(ja));
                Set<Integer> effets = new LinkedHashSet<>(avant.jets.keySet());
                effets.addAll(apres.keySet());
                StringBuilder b = new StringBuilder("EZF").append(ja.fmResultat).append(';').append(avant.rune).append(';');
                boolean premier = true;
                for (int e : effets) {
                    int d = apres.getOrDefault(e, 0) - avant.jets.getOrDefault(e, 0);
                    if (d == 0) continue;
                    if (!premier) b.append(',');
                    premier = false;
                    b.append(e).append(':').append(d);
                }
                p.send(b.append(';').append(ja.fmChances).toString());
            }
        } catch (Exception e) { e.printStackTrace(); }
        pousser(p);
    }

    /** Envoie l'etat a jour, seulement dans un atelier de forgemagie. */
    public static void pousser(Player p) {
        if (p != null && atelier(p) != null) p.send(paquet(p));
    }

    /** "EZE" seul sans objet pose, sinon "EZEguid;enCours|effet,min,max,actuel,rune,qte,pa,qte,ra,qte|..." */
    public static String paquet(Player p) {
        JobAction ja = atelier(p);
        GameObject o = ja == null ? null : objetPose(ja);
        if (o == null) return "EZE";
        StringBuilder b = new StringBuilder("EZE").append(o.getGuid()).append(';').append(ja.getJobCraft() != null ? 1 : 0);
        for (int[] l : lignes(o)) {
            if (!NOMS.containsKey(l[0])) continue;   // degats d'arme, effets speciaux : rien a forgemager
            boolean aLaMain = l[0] == 0x6f || l[0] == 0x80 || l[0] == 0x75;   // PA / PM / PO : rune posee a la main depuis l'inventaire, jamais en un clic
            b.append('|').append(l[0]).append(',').append(l[1]).append(',').append(l[2]).append(',').append(l[3]);
            int[] r = aLaMain ? null : RUNES_EFFET.get(l[0]);
            for (int t = 0; t < 3; t++) {
                int id = r == null ? 0 : r[t];
                b.append(',').append(id).append(',').append(id == 0 ? 0 : quantiteSac(p, id));
            }
        }
        return b.toString();
    }

    private static boolean estRune(int id) {
        return id > 0 && RUNES_EFFET.values().stream().anyMatch(r -> r[0] == id || r[1] == id || r[2] == id);
    }

    /** "EZQcout|effet,actuel,max,rune,banque,sac,pa,banque,sac,ra,banque,sac|..." (lignes qui ont des runes) */
    private static String paquetBanque(Player p, GameObject o) {
        StringBuilder b = new StringBuilder("EZQ").append(p.getBankCost());
        for (int[] l : lignes(o)) {
            int[] r = RUNES_EFFET.get(l[0]);
            if (r == null) continue;
            b.append('|').append(l[0]).append(',').append(l[3]).append(',').append(l[2]);
            for (int id : r)
                b.append(',').append(id).append(',').append(id == 0 ? 0 : quantiteBanque(p, id))
                 .append(',').append(id == 0 ? 0 : quantiteSac(p, id));
        }
        return b.toString();
    }

    /** "id:qte;id:qte" : passe ces runes de la banque au sac, au cout d'une ouverture de banque. */
    private static synchronized String transferer(Player p, String demande) {
        if (p.getFight() != null) return "Impossible en combat.";
        if (atelier(p) == null) return "Ouvre un atelier de forgemagie.";
        Map<Integer, Integer> voulu = new HashMap<>();
        for (String s : demande.split(";")) {
            String[] a = s.split(":");
            if (a.length != 2) continue;
            try {
                int id = Integer.parseInt(a[0]);
                int q = Math.min(Integer.parseInt(a[1]), quantiteBanque(p, id));
                if (q > 0 && estRune(id)) voulu.put(id, q);
            } catch (NumberFormatException e) { return null; }
        }
        if (voulu.isEmpty()) return "Aucune rune a transferer.";
        int cout = p.getBankCost();
        if (cout > 0 && !p.modKamasDisplay(-cout)) return "Pas assez de kamas.";
        int n = 0;
        for (Map.Entry<Integer, Integer> e : voulu.entrySet()) {
            int reste = e.getValue();
            for (GameObject o : new ArrayList<>(p.getAccount().getBank())) {
                if (reste <= 0) break;
                if (o.getTemplate().getId() != e.getKey()) continue;
                int q = Math.min(reste, o.getQuantity());
                p.removeFromBank(o.getGuid(), q);
                reste -= q;
                n += q;
            }
        }
        return n + " rune(s) transferee(s) de la banque.";
    }

    /** EZG : etat ; EZF : fusionner la rune posee ; EZR<id> : poser cette rune (du sac) et fusionner ; EZQ : contenu banque ; EZT : transfert. */
    public static void paquetClient(Player p, String packet) {
        if (packet.length() < 3) return;
        String arg = packet.substring(3);
        switch (packet.charAt(2)) {
            case 'G':
                p.send(paquet(p));
                break;
            case 'R': {
                int id;
                try { id = Integer.parseInt(arg); } catch (NumberFormatException e) { return; }
                if (!estRune(id)) return;
                String err = appliquerRune(p, id, false);
                if (err != null) {
                    p.sendMessage(err);
                    pousser(p);
                }
                break;
            }
            case 'F': {   // bouton "Fusionner" : la rune deja posee
                JobAction ja = atelier(p);
                // rune OU potion de forgemagie (element d'arme) posee a la main
                if (ja == null || objetPose(ja) == null || (runePosee(ja) == null && potionPosee(ja) == null)) pousser(p);
                else ja.fusionner(p);
                break;
            }
            case 'Q': {
                JobAction ja = atelier(p);
                GameObject o = ja == null ? null : objetPose(ja);
                if (o == null) p.sendMessage("Pose d'abord l'objet a forgemager.");
                else p.send(paquetBanque(p, o));
                break;
            }
            case 'T': {
                String msg = transferer(p, arg);
                if (msg != null) p.sendMessage(msg);
                pousser(p);
                break;
            }
        }
    }

    // ---------- commandes de chat ----------

    public static boolean runes(Player p, String msg) {
        p.sendMessage(deplacerRunes(p, msg.toLowerCase().contains("ranger")));
        return true;
    }

    public static boolean jets(Player p) {
        JobAction ja = atelier(p);
        GameObject o = ja == null ? null : objetPose(ja);
        if (o == null) {
            p.sendMessage("Ouvre un atelier de forgemagie et pose l'objet, puis tape .jets");
            return true;
        }
        StringBuilder sb = new StringBuilder("<b>" + o.getTemplate().getName() + "</b> (min - max : actuel)");
        for (int[] l : lignes(o)) {
            sb.append("\n").append(NOMS.getOrDefault(l[0], "Effet " + l[0])).append(" : ");
            if (l[1] == 0 && l[2] == 0) sb.append("exo / over <b>").append(l[3]).append("</b>");
            else sb.append(l[1]).append(" - ").append(l[2]).append(" : <b>").append(l[3]).append("</b>");
        }
        p.sendMessage(sb.toString());
        return true;
    }

    public static boolean rune(Player p, String msg) {
        String[] a = msg.trim().toLowerCase().split("\\s+");
        if (a.length < 2) {
            p.sendMessage("Utilisation : .rune <stat> [pa|ra]  (ex : .rune vita ra, .rune pa, .rune prospe pa)");
            return true;
        }
        int[] ids = RUNES.get(a[1]);
        if (ids == null) {
            p.sendMessage("Stat inconnue : " + a[1] + ". Ex : fo, sa, ine, vi, age, cha, pa, pm, po, cri, so, do, doper, ini, pod, prospe, invo, refeu, reperair...");
            return true;
        }
        int tier = a.length > 2 ? (a[2].equals("pa") ? 1 : a[2].equals("ra") ? 2 : 0) : 0;
        if (ids[tier] == 0) {
            p.sendMessage("Cette rune n'existe pas en " + a[2].toUpperCase() + ".");
            return true;
        }
        String err = appliquerRune(p, ids[tier]);
        if (err != null) p.sendMessage(err);
        return true;
    }
}
