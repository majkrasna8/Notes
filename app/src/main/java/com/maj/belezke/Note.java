package com.maj.belezke;

import android.text.format.DateUtils;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Model zapiska, ki vsebuje vse podatke o posameznem zapisku in pomožne metode.
 */
public class Note {

    // Polja zapiska
    private long id;
    private String naslov;
    private String besedilo;
    private int kategorija; // 0 = Šola, 1 = Osebno, 2 = Ideje
    private int barva;      // indeks barve (0-5)
    private boolean pripet;  // ali je zapisek pripet na vrh
    private boolean seznam;  // ali je zapisek seznam opravil z odkljukanjem
    private long spremenjen;// čas zadnje spremembe v milisekundah

    // Seznam imen kategorij za prikaz v UI
    public static final String[] KATEGORIJE = {"Šola", "Osebno", "Ideje"};

    // Resursi barv za ozadje kartic
    public static final int[] BARVE = {
            R.color.zapisek_0,
            R.color.zapisek_1,
            R.color.zapisek_2,
            R.color.zapisek_3,
            R.color.zapisek_4,
            R.color.zapisek_5
    };

    // Imena barv za izbirni dialog
    public static final String[] IMENA_BARV = {"Privzeta", "Rumena", "Zelena", "Modra", "Roza", "Vijolična"};

    /**
     * Konstruktor za nov zapisek s privzetimi vrednostmi.
     */
    public Note(long id, String naslov, String besedilo, int kategorija) {
        this.id = id;
        this.naslov = naslov;
        this.besedilo = besedilo;
        this.kategorija = kategorija;
        this.barva = 0;
        this.pripet = false;
        this.seznam = false;
        this.spremenjen = System.currentTimeMillis();
    }

    /**
     * Polni konstruktor za nalaganje iz JSON ali ustvarjanje kopij.
     */
    public Note(long id, String naslov, String besedilo, int kategorija, int barva, boolean pripet, boolean seznam, long spremenjen) {
        this.id = id;
        this.naslov = naslov;
        this.besedilo = besedilo;
        this.kategorija = kategorija;
        this.barva = barva;
        this.pripet = pripet;
        this.seznam = seznam;
        this.spremenjen = spremenjen;
    }

    /**
     * Združljivi konstruktor brez polja seznam za stare klice.
     */
    public Note(long id, String naslov, String besedilo, int kategorija, int barva, boolean pripet, long spremenjen) {
        this(id, naslov, besedilo, kategorija, barva, pripet, false, spremenjen);
    }

    // Getterji in setterji
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNaslov() { return naslov; }
    public void setNaslov(String naslov) { this.naslov = naslov; }

    public String getBesedilo() { return besedilo; }
    public void setBesedilo(String besedilo) { this.besedilo = besedilo; }

    public int getKategorija() { return kategorija; }
    public void setKategorija(int kategorija) { this.kategorija = kategorija; }

    public int getBarva() { return barva; }
    public void setBarva(int barva) { this.barva = barva; }

    public boolean isPripet() { return pripet; }
    public void setPripet(boolean pripet) { this.pripet = pripet; }

    public boolean isSeznam() { return seznam; }
    public void setSeznam(boolean seznam) { this.seznam = seznam; }

    public long getSpremenjen() { return spremenjen; }
    public void setSpremenjen(long spremenjen) { this.spremenjen = spremenjen; }

    /**
     * Izračuna število besed v besedilu zapiska.
     */
    public int steviloBesed() {
        if (besedilo == null || besedilo.trim().isEmpty()) {
            return 0;
        }
        return besedilo.trim().split("\\s+").length;
    }

    /**
     * Vrne seznam vseh oznak (#hashtagi), ki se nahajajo v naslovu ali besedilu zapiska.
     * Oznake so pretvorjene v male črke in brez podvajanja.
     */
    public ArrayList<String> vrniOznake() {
        ArrayList<String> oznake = new ArrayList<>();
        String skupnoBesedilo = (naslov != null ? naslov : "") + " " + (besedilo != null ? besedilo : "");
        Pattern pattern = Pattern.compile("#[\\p{L}\\p{N}_]+");
        Matcher matcher = pattern.matcher(skupnoBesedilo);
        while (matcher.find()) {
            String oznaka = matcher.group().toLowerCase(Locale.getDefault());
            if (!oznake.contains(oznaka)) {
                oznake.add(oznaka);
            }
        }
        return oznake;
    }

    /**
     * Izračuna napredek seznama opravil. Vrne polje {opravljene, vse}.
     */
    public int[] napredek() {
        if (besedilo == null || besedilo.trim().isEmpty()) {
            return new int[]{0, 0};
        }
        int opravljene = 0;
        int vse = 0;
        String[] vrstice = besedilo.split("\n");
        for (String v : vrstice) {
            String vTrim = v.trim();
            if (vTrim.startsWith("[x] ")) {
                opravljene++;
                vse++;
            } else if (vTrim.startsWith("[ ] ")) {
                vse++;
            }
        }
        return new int[]{opravljene, vse};
    }

    /**
     * Ustvari kopijo zapiska z novim ID-jem (za podvajanje).
     */
    public Note kopija(long novId) {
        return new Note(novId, naslov, besedilo, kategorija, barva, false, seznam, System.currentTimeMillis());
    }

    /**
     * Pretvori objekt v JSONObject za shranjevanje.
     */
    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("naslov", naslov);
        o.put("besedilo", besedilo);
        o.put("kategorija", kategorija);
        o.put("barva", barva);
        o.put("pripet", pripet);
        o.put("seznam", seznam);
        o.put("spremenjen", spremenjen);
        return o;
    }

    /**
     * Ustvari objekt Note iz JSONObject.
     */
    public static Note fromJson(JSONObject o) {
        long id = o.optLong("id", System.currentTimeMillis());
        String naslov = o.optString("naslov", "");
        String besedilo = o.optString("besedilo", "");
        int kategorija = o.optInt("kategorija", 0);
        int barva = o.optInt("barva", 0);
        boolean pripet = o.optBoolean("pripet", false);
        boolean seznam = o.optBoolean("seznam", false);
        long spremenjen = o.optLong("spremenjen", System.currentTimeMillis());
        return new Note(id, naslov, besedilo, kategorija, barva, pripet, seznam, spremenjen);
    }

    /**
     * Vrne lep formatiran niz datuma in časa (Danes, Včeraj ali datum).
     */
    public static String lepDatum(long cas) {
        if (DateUtils.isToday(cas)) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            return "Danes, " + sdf.format(new Date(cas));
        } else if (DateUtils.isToday(cas + DateUtils.DAY_IN_MILLIS)) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            return "Včeraj, " + sdf.format(new Date(cas));
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("d. M. yyyy", Locale.getDefault());
            return sdf.format(new Date(cas));
        }
    }

    /**
     * Vrne pravilen sklon samostalnika glede na število n za slovenski jezik.
     */
    public static String sklon(int n, String ena, String dve, String triStiri, String vec) {
        int mod = Math.abs(n) % 100;
        if (mod == 1) return ena;
        if (mod == 2) return dve;
        if (mod == 3 || mod == 4) return triStiri;
        return vec;
    }
}
