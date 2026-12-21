package com.maj.belezke;

import android.content.Intent;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Activity za ustvarjanje in urejanje posameznega zapiska.
 */
public class EditNoteActivity extends AppCompatActivity {

    private Note zapisek;
    private long zapisekId = -1;
    private int privzetaKategorija = 0;
    private int izbranaBarva = 0;
    private boolean pripet = false;
    private boolean jeSeznam = false;
    private boolean spremenjeno = false;

    // Elementi uporabniškega vmesnika
    private LinearLayout koren;
    private MaterialToolbar toolbar;
    private EditText txtNaslov;
    private EditText txtBesedilo;
    private LinearLayout postavkeSeznama;
    private MaterialButton btnDodajPostavko;
    private ChipGroup skupinaKategorij;
    private Chip chipSola, chipOsebno, chipIdeje;
    private LinearLayout vrsticaBarv;
    private TextView txtInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        // Povezava elementov vmesnika (findViewById)
        koren = findViewById(R.id.koren);
        toolbar = findViewById(R.id.toolbar);
        txtNaslov = findViewById(R.id.txtNaslov);
        txtBesedilo = findViewById(R.id.txtBesedilo);
        postavkeSeznama = findViewById(R.id.postavkeSeznama);
        btnDodajPostavko = findViewById(R.id.btnDodajPostavko);
        skupinaKategorij = findViewById(R.id.skupinaKategorij);
        chipSola = findViewById(R.id.chipSola);
        chipOsebno = findViewById(R.id.chipOsebno);
        chipIdeje = findViewById(R.id.chipIdeje);
        vrsticaBarv = findViewById(R.id.vrsticaBarv);
        txtInfo = findViewById(R.id.txtInfo);

        btnDodajPostavko.setOnClickListener(v -> {
            dodajVrstico("", false);
            spremenjeno = true;
            osveziInfo();
        });

        // Prilagoditev robov za sistemske vrstice in tipkovnico (Edge-to-Edge)
        ViewCompat.setOnApplyWindowInsetsListener(koren, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, Math.max(systemBars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });

        // Nastavitev orodne vrstice (Toolbar)
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Branje podatkov iz Intenta
        zapisekId = getIntent().getLongExtra("id", -1);
        privzetaKategorija = getIntent().getIntExtra("kategorija", 0);
        if (privzetaKategorija < 0) {
            privzetaKategorija = 0;
        }

        if (zapisekId != -1) {
            zapisek = NoteStorage.najdi(this, zapisekId);
            if (zapisek == null) {
                finish();
                return;
            }
            setTitle("Uredi zapisek");
            txtNaslov.setText(zapisek.getNaslov());
            izbranaBarva = zapisek.getBarva();
            pripet = zapisek.isPripet();
            jeSeznam = zapisek.isSeznam();
            if (jeSeznam) {
                prikaziSeznamIzBesedila(zapisek.getBesedilo());
            } else {
                txtBesedilo.setText(zapisek.getBesedilo());
            }
            izberiChip(zapisek.getKategorija());
        } else {
            setTitle("Nov zapisek");
            zapisek = new Note(-1, "", "", privzetaKategorija);
            izbranaBarva = 0;
            pripet = false;
            jeSeznam = false;
            izberiChip(privzetaKategorija);
            txtNaslov.requestFocus();
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }

        // Obnovitev stanja po obratu zaslona
        if (savedInstanceState != null) {
            izbranaBarva = savedInstanceState.getInt("barva", izbranaBarva);
            pripet = savedInstanceState.getBoolean("pripet", pripet);
            jeSeznam = savedInstanceState.getBoolean("jeSeznam", jeSeznam);
            spremenjeno = savedInstanceState.getBoolean("spremenjeno", false);
        }

        ustvariKrogceBarv();
        osveziOzadje();
        osveziInfo();

        // Poslušalec za gumb Nazaj (sistemska tipka)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                preveriInZapri();
            }
        });
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);

        // Poslušalci sprememb besedila in kategorij (dani v onPostCreate, da obrat zaslona ne šteje kot sprememba)
        TextWatcher tw = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                spremenjeno = true;
                osveziInfo();
            }
            @Override public void afterTextChanged(Editable s) {}
        };
        txtNaslov.addTextChangedListener(tw);
        txtBesedilo.addTextChangedListener(tw);

        skupinaKategorij.setOnCheckedStateChangeListener((group, checkedIds) -> spremenjeno = true);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("barva", izbranaBarva);
        outState.putBoolean("pripet", pripet);
        outState.putBoolean("jeSeznam", jeSeznam);
        outState.putBoolean("spremenjeno", spremenjeno);
    }

    /**
     * Dinamično ustvari 6 krogcev za izbiro barve v linijski postavitvi.
     */
    private void ustvariKrogceBarv() {
        vrsticaBarv.removeAllViews();
        for (int i = 0; i < Note.BARVE.length; i++) {
            final int indeks = i;
            View krogec = new View(this);
            int velikost = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 34, getResources().getDisplayMetrics());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(velikost, velikost);
            params.setMarginEnd((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics()));
            krogec.setLayoutParams(params);

            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(ContextCompat.getColor(this, Note.BARVE[i]));

            if (i == izbranaBarva) {
                shape.setStroke((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3, getResources().getDisplayMetrics()),
                        ContextCompat.getColor(this, R.color.primarna));
            } else {
                shape.setStroke((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics()),
                        ContextCompat.getColor(this, R.color.obroba_kartice));
            }

            krogec.setBackground(shape);
            krogec.setOnClickListener(v -> {
                izbranaBarva = indeks;
                spremenjeno = true;
                ustvariKrogceBarv();
                osveziOzadje();
            });

            vrsticaBarv.addView(krogec);
        }
    }

    /**
     * Dinamično ustvari eno vrstico seznama opravil z CheckBox, EditText in ImageButton.
     */
    private void dodajVrstico(String besedilo, boolean opravljeno) {
        LinearLayout vrstica = new LinearLayout(this);
        vrstica.setOrientation(LinearLayout.HORIZONTAL);
        vrstica.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams paramsVrstica = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        paramsVrstica.setMargins(0, 0, 0, (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, getResources().getDisplayMetrics()));
        vrstica.setLayoutParams(paramsVrstica);

        CheckBox cb = new CheckBox(this);
        cb.setChecked(opravljeno);

        EditText et = new EditText(this);
        et.setText(besedilo);
        LinearLayout.LayoutParams etParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        et.setLayoutParams(etParams);
        et.setBackground(null);
        et.setHint("Postavka…");
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);

        posodobiVrsticoStil(cb, et);

        ImageButton ib = new ImageButton(this);
        ib.setImageResource(R.drawable.ic_close);
        TypedValue outValue = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true);
        ib.setBackgroundResource(outValue.resourceId);
        ib.setOnClickListener(v -> {
            postavkeSeznama.removeView(vrstica);
            spremenjeno = true;
            osveziInfo();
        });

        cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            posodobiVrsticoStil(cb, et);
            spremenjeno = true;
            osveziInfo();
        });

        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                spremenjeno = true;
                osveziInfo();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        vrstica.addView(cb);
        vrstica.addView(et);
        vrstica.addView(ib);

        postavkeSeznama.addView(vrstica);
        if (besedilo.isEmpty() && !opravljeno) {
            et.requestFocus();
        }
    }

    private void posodobiVrsticoStil(CheckBox cb, EditText et) {
        if (cb.isChecked()) {
            et.setPaintFlags(et.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            et.setAlpha(0.5f);
        } else {
            et.setPaintFlags(et.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            et.setAlpha(1.0f);
        }
    }

    /**
     * Razčleni besedilo v posamezne vrstice in jih doda v prikaz seznama opravil.
     */
    private void prikaziSeznamIzBesedila(String rawBesedilo) {
        postavkeSeznama.removeAllViews();
        txtBesedilo.setVisibility(View.GONE);
        postavkeSeznama.setVisibility(View.VISIBLE);
        btnDodajPostavko.setVisibility(View.VISIBLE);

        if (rawBesedilo != null && !rawBesedilo.trim().isEmpty()) {
            String[] vrstice = rawBesedilo.split("\n");
            for (String v : vrstice) {
                String vTrim = v.trim();
                if (vTrim.isEmpty()) continue;
                if (vTrim.startsWith("[x] ")) {
                    dodajVrstico(vTrim.substring(4), true);
                } else if (vTrim.startsWith("[ ] ")) {
                    dodajVrstico(vTrim.substring(4), false);
                } else {
                    dodajVrstico(vTrim, false);
                }
            }
        }
        if (postavkeSeznama.getChildCount() == 0) {
            dodajVrstico("", false);
        }
    }

    /**
     * Preklopi način zapiska med navadnim besedilom in seznamom opravil.
     */
    private void preklopiNacin() {
        jeSeznam = !jeSeznam;
        spremenjeno = true;
        if (jeSeznam) {
            String trenutno = txtBesedilo.getText().toString();
            prikaziSeznamIzBesedila(trenutno);
        } else {
            String sestavljeno = sestaviBesediloIzPostavk();
            txtBesedilo.setText(sestavljeno);
            postavkeSeznama.removeAllViews();
            postavkeSeznama.setVisibility(View.GONE);
            btnDodajPostavko.setVisibility(View.GONE);
            txtBesedilo.setVisibility(View.VISIBLE);
        }
        invalidateOptionsMenu();
        osveziInfo();
    }

    /**
     * Sestavi niz iz vseh postavka seznama (neopravljene zgoraj, opravljene na koncu).
     */
    private String sestaviBesediloIzPostavk() {
        if (!jeSeznam) {
            return txtBesedilo.getText().toString().trim();
        }
        StringBuilder neopravljene = new StringBuilder();
        StringBuilder opravljene = new StringBuilder();
        for (int i = 0; i < postavkeSeznama.getChildCount(); i++) {
            View v = postavkeSeznama.getChildAt(i);
            if (v instanceof LinearLayout) {
                LinearLayout vrstica = (LinearLayout) v;
                if (vrstica.getChildCount() >= 2) {
                    CheckBox cb = (CheckBox) vrstica.getChildAt(0);
                    EditText et = (EditText) vrstica.getChildAt(1);
                    String vsebina = et.getText().toString().trim();
                    if (!vsebina.isEmpty()) {
                        if (cb.isChecked()) {
                            if (opravljene.length() > 0) opravljene.append("\n");
                            opravljene.append("[x] ").append(vsebina);
                        } else {
                            if (neopravljene.length() > 0) neopravljene.append("\n");
                            neopravljene.append("[ ] ").append(vsebina);
                        }
                    }
                }
            }
        }
        if (neopravljene.length() > 0 && opravljene.length() > 0) {
            return neopravljene.toString() + "\n" + opravljene.toString();
        } else if (neopravljene.length() > 0) {
            return neopravljene.toString();
        } else {
            return opravljene.toString();
        }
    }

    /**
     * Obarva ozadje celotnega zaslona glede na izbrano barvo zapiska.
     */
    private void osveziOzadje() {
        koren.setBackgroundColor(ContextCompat.getColor(this, Note.BARVE[izbranaBarva]));
    }

    /**
     * Posodobi spodnjo informacijsko vrstico s številom besed, znakov ali napredkom seznama ter datumom.
     */
    private void osveziInfo() {
        if (jeSeznam) {
            int opravljeno = 0;
            int skupaj = 0;
            for (int i = 0; i < postavkeSeznama.getChildCount(); i++) {
                View v = postavkeSeznama.getChildAt(i);
                if (v instanceof LinearLayout) {
                    LinearLayout vrstica = (LinearLayout) v;
                    if (vrstica.getChildCount() >= 2) {
                        CheckBox cb = (CheckBox) vrstica.getChildAt(0);
                        EditText et = (EditText) vrstica.getChildAt(1);
                        if (!et.getText().toString().trim().isEmpty()) {
                            skupaj++;
                            if (cb.isChecked()) opravljeno++;
                        }
                    }
                }
            }
            String izpis = opravljeno + "/" + skupaj + " opravljeno";
            if (zapisekId != -1 && zapisek != null) {
                txtInfo.setText(izpis + " · " + Note.lepDatum(zapisek.getSpremenjen()));
            } else {
                txtInfo.setText(izpis);
            }
        } else {
            String besedilo = txtBesedilo.getText().toString();
            int stBesed = 0;
            if (!besedilo.trim().isEmpty()) {
                stBesed = besedilo.trim().split("\\s+").length;
            }
            int stZnakov = besedilo.length();

            String izpisBesed = stBesed + " " + Note.sklon(stBesed, "beseda", "besedi", "besede", "besed");
            String izpisZnakov = stZnakov + " " + Note.sklon(stZnakov, "znak", "znaka", "znaki", "znakov");

            if (zapisekId != -1 && zapisek != null) {
                txtInfo.setText(izpisBesed + " · " + izpisZnakov + " · " + Note.lepDatum(zapisek.getSpremenjen()));
            } else {
                txtInfo.setText(izpisBesed + " · " + izpisZnakov);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.edit_menu, menu);
        if (zapisekId == -1) {
            MenuItem itemIzbrisi = menu.findItem(R.id.action_izbrisi);
            if (itemIzbrisi != null) {
                itemIzbrisi.setVisible(false);
            }
        }
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem itemPripni = menu.findItem(R.id.action_pripni);
        if (itemPripni != null && itemPripni.getIcon() != null) {
            itemPripni.getIcon().setAlpha(pripet ? 255 : 100);
        }
        MenuItem itemSeznam = menu.findItem(R.id.action_seznam);
        if (itemSeznam != null) {
            itemSeznam.setTitle(jeSeznam ? "Navadno besedilo" : "Seznam opravil");
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_shrani) {
            shraniZapisek();
            return true;
        } else if (id == R.id.action_seznam) {
            preklopiNacin();
            return true;
        } else if (id == R.id.action_pripni) {
            pripet = !pripet;
            spremenjeno = true;
            invalidateOptionsMenu();
            Toast.makeText(this, pripet ? "Zapisek bo pripet na vrh" : "Zapisek ni več pripet", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_deli) {
            prikaziDeli();
            return true;
        } else if (id == R.id.action_izbrisi) {
            prikaziDialogZaIzbris();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        preveriInZapri();
        return true;
    }

    /**
     * Shrani zapisek v datoteko ter vrne rezultat MainActivity-ju.
     */
    private void shraniZapisek() {
        String naslov = txtNaslov.getText().toString().trim();
        String besedilo = jeSeznam ? sestaviBesediloIzPostavk() : txtBesedilo.getText().toString().trim();

        if (naslov.isEmpty() && besedilo.isEmpty()) {
            Toast.makeText(this, "Prazen zapisek ni bil shranjen", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Če je naslov prazen, uporabi prva besedila kot naslov
        if (naslov.isEmpty()) {
            String cistoBesedilo = besedilo.replace("[x] ", "").replace("[ ] ", "");
            int prvaVrstica = cistoBesedilo.indexOf('\n');
            if (prvaVrstica != -1) {
                naslov = cistoBesedilo.substring(0, prvaVrstica).trim();
            } else {
                naslov = cistoBesedilo;
            }
            if (naslov.length() > 40) {
                naslov = naslov.substring(0, 40) + "…";
            }
        }

        int kat = 0;
        int checkedId = skupinaKategorij.getCheckedChipId();
        if (checkedId == R.id.chipOsebno) {
            kat = 1;
        } else if (checkedId == R.id.chipIdeje) {
            kat = 2;
        }

        long id = (zapisekId == -1) ? NoteStorage.novId() : zapisekId;
        Note novZapisek = new Note(id, naslov, besedilo, kat, izbranaBarva, pripet, jeSeznam, System.currentTimeMillis());
        NoteStorage.shrani(this, novZapisek);

        Intent resultIntent = new Intent();
        resultIntent.putExtra("sporocilo", zapisekId == -1 ? "Zapisek dodan" : "Zapisek posodobljen");
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    /**
     * Preveri neshranjene spremembe in po potrebi prikaži potrditveni dialog.
     */
    private void preveriInZapri() {
        if (!spremenjeno) {
            finish();
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Neshranjene spremembe")
                .setMessage("Želiš shraniti spremembe?")
                .setPositiveButton("Shrani", (dialog, which) -> shraniZapisek())
                .setNegativeButton("Zavrzi", (dialog, which) -> finish())
                .setNeutralButton("Prekliči", null)
                .show();
    }

    /**
     * Prikaže potrditveni dialog pred izbrisom zapiska.
     */
    private void prikaziDialogZaIzbris() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Izbris zapiska")
                .setMessage("Ali res želiš izbrisati ta zapisek?")
                .setPositiveButton("Izbriši", (dialog, which) -> {
                    NoteStorage.izbrisi(this, zapisekId);
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("sporocilo", "Zapisek izbrisan");
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }

    /**
     * Deli vsebino zapiska prek sistemskega menija za deljenje.
     */
    private void prikaziDeli() {
        String naslov = txtNaslov.getText().toString().trim();
        String besedilo = jeSeznam ? sestaviBesediloIzPostavk() : txtBesedilo.getText().toString().trim();
        besedilo = besedilo.replace("[x] ", "☑ ").replace("[ ] ", "☐ ");
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, naslov);
        intent.putExtra(Intent.EXTRA_TEXT, naslov + "\n\n" + besedilo);
        startActivity(Intent.createChooser(intent, "Deli zapisek"));
    }

    /**
     * Označi ustrezni Chip glede na številko kategorije.
     */
    private void izberiChip(int kategorija) {
        if (kategorija == 1) {
            chipOsebno.setChecked(true);
        } else if (kategorija == 2) {
            chipIdeje.setChecked(true);
        } else {
            chipSola.setChecked(true);
        }
    }
}
