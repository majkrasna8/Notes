package com.maj.belezke;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Razred za upravljanje in shranjevanje zapiskov v JSON datoteko.
 */
public class NoteStorage {

    private static final String DATOTEKA = "zapiski.json";

    public static final int RAZVRSTI_NAJNOVEJSI = 0;
    public static final int RAZVRSTI_NAJSTAREJSI = 1;
    public static final int RAZVRSTI_NASLOV = 2;

    /**
     * Naloži vse zapiske iz datoteke. Če datoteka ne obstaja, ustvari začetne zapiske.
     */
    public static ArrayList<Note> naloziVse(Context context) {
        if (!context.getFileStreamPath(DATOTEKA).exists()) {
            ArrayList<Note> zacetni = new ArrayList<>();
            long sedaj = System.currentTimeMillis();

            zacetni.add(new Note(
                    sedaj,
                    "Dobrodošel v Beležkah 👋",
                    "Gumb Nov zapisek doda nov zapisek.\n• Dolg klik na zapisek odpre meni.\n• Potegni levo ali desno za menjavo zavihkov.\n• Meni ☰ v zgornjem kotu vsebuje dodatna orodja.",
                    2, 5, true, sedaj
            ));

            zacetni.add(new Note(
                    sedaj + 1,
                    "Test iz matematike",
                    "Snov: odvodi in integrali\n- ponovi naloge iz zvezka\n- reši vaje iz učbenika str. 112\n#izpit #nujno",
                    0, 3, false, sedaj - 3600000
            ));

            Note nakupovalni = new Note(
                    sedaj + 2,
                    "Nakupovalni seznam",
                    "[ ] mleko\n[ ] kruh\n[x] jajca\n[ ] olje za avto\n#trgovina",
                    1, 1, false, sedaj - 7200000
            );
            nakupovalni.setSeznam(true);
            zacetni.add(nakupovalni);

            shraniVse(context, zacetni);
            return zacetni;
        }

        ArrayList<Note> seznam = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.openFileInput(DATOTEKA), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String vrstica;
            while ((vrstica = reader.readLine()) != null) {
                sb.append(vrstica);
            }
            JSONArray array = new JSONArray(sb.toString());
            for (int i = 0; i < array.length(); i++) {
                seznam.add(Note.fromJson(array.getJSONObject(i)));
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
        return seznam;
    }

    /**
     * Shrani celoten seznam zapiskov v JSON datoteko.
     */
    public static void shraniVse(Context context, ArrayList<Note> seznam) {
        try {
            JSONArray array = new JSONArray();
            for (Note n : seznam) {
                array.put(n.toJson());
            }
            try (OutputStreamWriter writer = new OutputStreamWriter(
                    context.openFileOutput(DATOTEKA, Context.MODE_PRIVATE), StandardCharsets.UTF_8)) {
                writer.write(array.toString(2));
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Vrne nov unikaten ID glede na trenutni čas.
     */
    public static long novId() {
        return System.currentTimeMillis();
    }

    /**
     * Najde zapisek po njegovem ID-ju ali vrne null.
     */
    public static Note najdi(Context context, long id) {
        ArrayList<Note> vse = naloziVse(context);
        for (Note n : vse) {
            if (n.getId() == id) {
                return n;
            }
        }
        return null;
    }

    /**
     * Shrani ali posodobi posamezen zapisek.
     */
    public static void shrani(Context context, Note zapisek) {
        ArrayList<Note> vse = naloziVse(context);
        boolean najden = false;
        for (int i = 0; i < vse.size(); i++) {
            if (vse.get(i).getId() == zapisek.getId()) {
                vse.set(i, zapisek);
                najden = true;
                break;
            }
        }
        if (!najden) {
            vse.add(0, zapisek);
        }
        shraniVse(context, vse);
    }

    /**
     * Izbriše zapisek glede na ID.
     */
    public static void izbrisi(Context context, long id) {
        ArrayList<Note> vse = naloziVse(context);
        vse.removeIf(n -> n.getId() == id);
        shraniVse(context, vse);
    }

    /**
     * Izbriše vse zapiske iz dane kategorije (-1 pomeni vse zapiske).
     */
    public static void izbrisiKategorijo(Context context, int kat) {
        ArrayList<Note> vse = naloziVse(context);
        if (kat == -1) {
            vse.clear();
        } else {
            vse.removeIf(n -> n.getKategorija() == kat);
        }
        shraniVse(context, vse);
    }

    /**
     * Zbere vse unikatne oznake (#hashtage) iz vseh zapiskov in jih razvrsti po abecedi.
     */
    public static ArrayList<String> vseOznake(Context context) {
        ArrayList<Note> vse = naloziVse(context);
        ArrayList<String> oznake = new ArrayList<>();
        for (Note n : vse) {
            for (String o : n.vrniOznake()) {
                if (!oznake.contains(o)) {
                    oznake.add(o);
                }
            }
        }
        Collator kolator = Collator.getInstance(Locale.forLanguageTag("sl"));
        oznake.sort(kolator::compare);
        return oznake;
    }

    /**
     * Vrne filtrirane in razvrščene zapiske glede na kategorijo, iskalni niz, oznako in način razvrščanja.
     */
    public static ArrayList<Note> vrni(Context context, int kategorija, String iskanje, String oznaka, int razvrstitev) {
        ArrayList<Note> vse = naloziVse(context);
        ArrayList<Note> filtrirani = new ArrayList<>();
        String isciMalo = (iskanje != null) ? iskanje.trim().toLowerCase(Locale.getDefault()) : "";
        String isciOznaka = (oznaka != null) ? oznaka.trim().toLowerCase(Locale.getDefault()) : "";

        for (Note n : vse) {
            // Filtriranje po kategoriji (-1 pomeni vsi zapiski)
            if (kategorija != -1 && n.getKategorija() != kategorija) {
                continue;
            }
            // Filtriranje po nizu v naslovu ali besedilu
            if (!isciMalo.isEmpty()) {
                boolean ujemNaslov = n.getNaslov() != null && n.getNaslov().toLowerCase(Locale.getDefault()).contains(isciMalo);
                boolean ujemBesedilo = n.getBesedilo() != null && n.getBesedilo().toLowerCase(Locale.getDefault()).contains(isciMalo);
                if (!ujemNaslov && !ujemBesedilo) {
                    continue;
                }
            }
            // Filtriranje po oznaki (#hashtag)
            if (!isciOznaka.isEmpty()) {
                if (!n.vrniOznake().contains(isciOznaka)) {
                    continue;
                }
            }
            filtrirani.add(n);
        }

        // Pripeti zapiski morajo biti vedno na vrhu
        Collator kolator = Collator.getInstance(Locale.forLanguageTag("sl"));
        filtrirani.sort((n1, n2) -> {
            if (n1.isPripet() != n2.isPripet()) {
                return n1.isPripet() ? -1 : 1;
            }
            if (razvrstitev == RAZVRSTI_NAJSTAREJSI) {
                return Long.compare(n1.getSpremenjen(), n2.getSpremenjen());
            } else if (razvrstitev == RAZVRSTI_NASLOV) {
                String nas1 = n1.getNaslov() != null ? n1.getNaslov() : "";
                String nas2 = n2.getNaslov() != null ? n2.getNaslov() : "";
                return kolator.compare(nas1, nas2);
            } else {
                // RAZVRSTI_NAJNOVEJSI (privzeto)
                return Long.compare(n2.getSpremenjen(), n1.getSpremenjen());
            }
        });

        return filtrirani;
    }
}
