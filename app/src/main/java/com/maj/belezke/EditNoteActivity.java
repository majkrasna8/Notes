package com.maj.belezke;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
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
    private boolean spremenjeno = false;

    // Elementi uporabniškega vmesnika
    private LinearLayout koren;
    private MaterialToolbar toolbar;
    private EditText txtNaslov;
    private EditText txtBesedilo;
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
        skupinaKategorij = findViewById(R.id.skupinaKategorij);
        chipSola = findViewById(R.id.chipSola);
        chipOsebno = findViewById(R.id.chipOsebno);
        chipIdeje = findViewById(R.id.chipIdeje);
        vrsticaBarv = findViewById(R.id.vrsticaBarv);
        txtInfo = findViewById(R.id.txtInfo);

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
            txtBesedilo.setText(zapisek.getBesedilo());
            izbranaBarva = zapisek.getBarva();
            pripet = zapisek.isPripet();
            izberiChip(zapisek.getKategorija());
        } else {
            setTitle("Nov zapisek");
            zapisek = new Note(-1, "", "", privzetaKategorija);
            izbranaBarva = 0;
            pripet = false;
            izberiChip(privzetaKategorija);
            txtNaslov.requestFocus();
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }

        // Obnovitev stanja po obratu zaslona
        if (savedInstanceState != null) {
            izbranaBarva = savedInstanceState.getInt("barva", izbranaBarva);
            pripet = savedInstanceState.getBoolean("pripet", pripet);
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
     * Obarva ozadje celotnega zaslona glede na izbrano barvo zapiska.
     */
    private void osveziOzadje() {
        koren.setBackgroundColor(ContextCompat.getColor(this, Note.BARVE[izbranaBarva]));
    }

    /**
     * Posodobi spodnjo informacijsko vrstico s številom besed, znakov in datumom.
     */
    private void osveziInfo() {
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
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_shrani) {
            shraniZapisek();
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
        String besedilo = txtBesedilo.getText().toString().trim();

        if (naslov.isEmpty() && besedilo.isEmpty()) {
            Toast.makeText(this, "Prazen zapisek ni bil shranjen", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Če je naslov prazen, uporabi prva besedila kot naslov
        if (naslov.isEmpty()) {
            int prvaVrstica = besedilo.indexOf('\n');
            if (prvaVrstica != -1) {
                naslov = besedilo.substring(0, prvaVrstica).trim();
            } else {
                naslov = besedilo;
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
        Note novZapisek = new Note(id, naslov, besedilo, kat, izbranaBarva, pripet, System.currentTimeMillis());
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
        String besedilo = txtBesedilo.getText().toString().trim();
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
