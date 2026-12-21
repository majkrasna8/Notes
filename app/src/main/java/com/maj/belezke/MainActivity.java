package com.maj.belezke;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;

/**
 * Glavni zaslon aplikacije z drawer menijem, zavihki in seznami zapiskov.
 */
public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private CoordinatorLayout koren;
    private AppBarLayout appBar;
    private MaterialToolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ExtendedFloatingActionButton fab;
    private NavigationView navView;
    private TextView txtGlavaStevilo;

    // Launcher za urejevalnik zapiska (ActivityResult API)
    private ActivityResultLauncher<Intent> launcherUrejevalnik;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Omogoči Edge-to-Edge s prozorno in svetlo statusno vrstico
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Povezava elementov vmesnika
        drawerLayout = findViewById(R.id.drawer_layout);
        koren = findViewById(R.id.koren);
        appBar = findViewById(R.id.app_bar);
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager);
        fab = findViewById(R.id.fab);
        navView = findViewById(R.id.nav_view);

        View headerView = navView.getHeaderView(0);
        txtGlavaStevilo = headerView.findViewById(R.id.txtGlavaStevilo);

        // Nastavitev launcherja za urejevalnik zapiska
        launcherUrejevalnik = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String sporocilo = result.getData().getStringExtra("sporocilo");
                        if (sporocilo != null && !sporocilo.isEmpty()) {
                            Snackbar.make(koren, sporocilo, Snackbar.LENGTH_SHORT)
                                    .setAnchorView(fab)
                                    .show();
                        }
                        osveziVse();
                    }
                }
        );

        // Branje SharedPreferences za shranjene nastavitve
        SharedPreferences sp = getSharedPreferences("nastavitve", MODE_PRIVATE);
        NotesFragment.razvrstitev = sp.getInt("razvrstitev", NoteStorage.RAZVRSTI_NAJNOVEJSI);
        NotesFragment.mreza = sp.getBoolean("mreza", false);

        // Prilagoditev robov za statusno in navigacijsko vrstico
        ViewCompat.setOnApplyWindowInsetsListener(appBar, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        ViewCompat.setOnApplyWindowInsetsListener(fab, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) v.getLayoutParams();
            int margin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
            params.bottomMargin = margin + systemBars.bottom;
            params.rightMargin = margin + systemBars.right;
            v.setLayoutParams(params);
            return insets;
        });

        // Nastavitev Toolbar in Hamburger stikala za drawer
        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Povezava ViewPager2 in TabLayout
        TabsPagerAdapter adapter = new TabsPagerAdapter(this);
        viewPager.setAdapter(adapter);

        final String[] naslovi = {"Vsi", "Šola", "Osebno", "Ideje"};
        final int[] ikone = {R.drawable.ic_notes, R.drawable.ic_school, R.drawable.ic_person, R.drawable.ic_lightbulb};

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(naslovi[position]);
            tab.setIcon(ikone[position]);
        }).attach();

        // Ob menjavi zavihka označi ustrezno postavko v stranskem meniju
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0: navView.setCheckedItem(R.id.nav_vsi); break;
                    case 1: navView.setCheckedItem(R.id.nav_sola); break;
                    case 2: navView.setCheckedItem(R.id.nav_osebno); break;
                    case 3: navView.setCheckedItem(R.id.nav_ideje); break;
                }
            }
        });

        // Poslušalec izbire postavk v stranskem meniju (Drawer)
        navView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_vsi) {
                viewPager.setCurrentItem(0);
            } else if (id == R.id.nav_sola) {
                viewPager.setCurrentItem(1);
            } else if (id == R.id.nav_osebno) {
                viewPager.setCurrentItem(2);
            } else if (id == R.id.nav_ideje) {
                viewPager.setCurrentItem(3);
            } else if (id == R.id.nav_statistika) {
                prikaziStatistiko();
            } else if (id == R.id.nav_izvozi) {
                izvoziZapiske();
            } else if (id == R.id.nav_o_aplikaciji) {
                prikaziOAplikaciji();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Klik na FAB (Nov zapisek)
        fab.setOnClickListener(v -> {
            int zavihek = viewPager.getCurrentItem();
            int kat = (zavihek == 0) ? 0 : zavihek - 1;
            odpriUrejevalnik(-1, kat);
        });

        // Upravljanje s tipko Nazaj
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (NotesFragment.oznaka != null && !NotesFragment.oznaka.isEmpty()) {
                    NotesFragment.oznaka = "";
                    posodobiPodnaslov();
                    osveziVse();
                } else if (viewPager.getCurrentItem() != 0) {
                    viewPager.setCurrentItem(0);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        osveziVse();
    }

    /**
     * Odpre urejevalnik zapiska. ID -1 pomeni nov zapisek.
     */
    public void odpriUrejevalnik(long id, int kategorija) {
        Intent intent = new Intent(this, EditNoteActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("kategorija", kategorija);
        launcherUrejevalnik.launch(intent);
    }

    /**
     * Osveži vsebino vseh fragmentov in posodobi števce ter značke.
     */
    public void osveziVse() {
        for (Fragment f : getSupportFragmentManager().getFragments()) {
            if (f instanceof NotesFragment) {
                ((NotesFragment) f).osvezi();
            }
        }
        posodobiStevce();
        posodobiPodnaslov();
    }

    /**
     * Posodobi podnaslov v orodni vrstici (Toolbar) glede na aktivni filter oznake.
     */
    private void posodobiPodnaslov() {
        if (getSupportActionBar() != null) {
            if (NotesFragment.oznaka != null && !NotesFragment.oznaka.isEmpty()) {
                getSupportActionBar().setSubtitle("Oznaka: " + NotesFragment.oznaka);
            } else {
                getSupportActionBar().setSubtitle(null);
            }
        }
    }

    /**
     * Prikaže dialog za izbiro filtra po oznaki (#hashtag).
     */
    private void prikaziDialogZaOznake() {
        ArrayList<String> vseOznake = NoteStorage.vseOznake(this);
        if (vseOznake.isEmpty()) {
            Toast.makeText(this, "Ni še nobene oznake. V besedilo napiši npr. #nujno", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] moznosti = new String[vseOznake.size() + 1];
        moznosti[0] = "Vsi zapiski (brez filtra)";
        for (int i = 0; i < vseOznake.size(); i++) {
            moznosti[i + 1] = vseOznake.get(i);
        }

        int izbranIndeks = 0;
        if (NotesFragment.oznaka != null && !NotesFragment.oznaka.isEmpty()) {
            for (int i = 0; i < vseOznake.size(); i++) {
                if (vseOznake.get(i).equalsIgnoreCase(NotesFragment.oznaka)) {
                    izbranIndeks = i + 1;
                    break;
                }
            }
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Filtriraj po oznaki")
                .setSingleChoiceItems(moznosti, izbranIndeks, (dialog, which) -> {
                    if (which == 0) {
                        NotesFragment.oznaka = "";
                    } else {
                        NotesFragment.oznaka = vseOznake.get(which - 1);
                    }
                    posodobiPodnaslov();
                    osveziVse();
                    dialog.dismiss();
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }

    /**
     * Izračuna število zapiskov po kategorijah ter posodobi značke na zavihkih in v glavi drawerja.
     */
    private void posodobiStevce() {
        ArrayList<Note> vse = NoteStorage.naloziVse(this);
        int stVsi = vse.size();
        int stSola = 0, stOsebno = 0, stIdeje = 0;
        for (Note n : vse) {
            if (n.getKategorija() == 0) stSola++;
            else if (n.getKategorija() == 1) stOsebno++;
            else if (n.getKategorija() == 2) stIdeje++;
        }

        // Posodobi značke na zavihkih
        nastaviZnacko(0, stVsi);
        nastaviZnacko(1, stSola);
        nastaviZnacko(2, stOsebno);
        nastaviZnacko(3, stIdeje);

        // Posodobi število v glavi drawerja
        String sklon = Note.sklon(stVsi, "zapisek", "zapiska", "zapiski", "zapiskov");
        txtGlavaStevilo.setText("Skupaj " + stVsi + " " + sklon);
    }

    /**
     * Nastavi ali odstrani značko (Badge) na podanem zavihku.
     */
    private void nastaviZnacko(int tabIndex, int count) {
        TabLayout.Tab tab = tabLayout.getTabAt(tabIndex);
        if (tab != null) {
            if (count > 0) {
                BadgeDrawable badge = tab.getOrCreateBadge();
                badge.setNumber(count);
                badge.setBackgroundColor(ContextCompat.getColor(this, R.color.poudarek));
                badge.setBadgeTextColor(ContextCompat.getColor(this, R.color.na_poudarku));
            } else {
                tab.removeBadge();
            }
        }
    }

    /**
     * Prikaže Snackbar z možnostjo razveljavitve izbrisa zapiska.
     */
    public void pokaziRazveljavi(Note izbrisan) {
        osveziVse();
        Snackbar.make(koren, "Zapisek izbrisan", Snackbar.LENGTH_LONG)
                .setAnchorView(fab)
                .setAction("Razveljavi", v -> {
                    NoteStorage.shrani(this, izbrisan);
                    osveziVse();
                })
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        // Nastavitev iskalnika SearchView
        MenuItem itemIskanje = menu.findItem(R.id.action_iskanje);
        SearchView searchView = (SearchView) itemIskanje.getActionView();
        if (searchView != null) {
            searchView.setQueryHint("Išči po zapiskih…");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    NotesFragment.iskanje = newText;
                    osveziVse();
                    return true;
                }
            });
        }

        itemIskanje.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                NotesFragment.iskanje = "";
                osveziVse();
                return true;
            }
        });

        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem itemPogled = menu.findItem(R.id.action_pogled);
        if (itemPogled != null) {
            if (NotesFragment.mreza) {
                itemPogled.setIcon(R.drawable.ic_list);
                itemPogled.setTitle("Prikaži kot seznam");
            } else {
                itemPogled.setIcon(R.drawable.ic_grid);
                itemPogled.setTitle("Prikaži kot mrežo");
            }
        }

        MenuItem itemRazvrsti = menu.findItem(R.id.action_razvrsti);
        if (itemRazvrsti != null && itemRazvrsti.hasSubMenu()) {
            SubMenu sub = itemRazvrsti.getSubMenu();
            if (sub != null) {
                if (NotesFragment.razvrstitev == NoteStorage.RAZVRSTI_NAJSTAREJSI) {
                    sub.findItem(R.id.action_razvrsti_najstarejsi).setChecked(true);
                } else if (NotesFragment.razvrstitev == NoteStorage.RAZVRSTI_NASLOV) {
                    sub.findItem(R.id.action_razvrsti_naslov).setChecked(true);
                } else {
                    sub.findItem(R.id.action_razvrsti_najnovejsi).setChecked(true);
                }
            }
        }

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        SharedPreferences sp = getSharedPreferences("nastavitve", MODE_PRIVATE);

        if (id == R.id.action_pogled) {
            NotesFragment.mreza = !NotesFragment.mreza;
            sp.edit().putBoolean("mreza", NotesFragment.mreza).apply();
            invalidateOptionsMenu();
            osveziVse();
            return true;
        } else if (id == R.id.action_razvrsti_najnovejsi) {
            NotesFragment.razvrstitev = NoteStorage.RAZVRSTI_NAJNOVEJSI;
            sp.edit().putInt("razvrstitev", NotesFragment.razvrstitev).apply();
            item.setChecked(true);
            osveziVse();
            return true;
        } else if (id == R.id.action_razvrsti_najstarejsi) {
            NotesFragment.razvrstitev = NoteStorage.RAZVRSTI_NAJSTAREJSI;
            sp.edit().putInt("razvrstitev", NotesFragment.razvrstitev).apply();
            item.setChecked(true);
            osveziVse();
            return true;
        } else if (id == R.id.action_razvrsti_naslov) {
            NotesFragment.razvrstitev = NoteStorage.RAZVRSTI_NASLOV;
            sp.edit().putInt("razvrstitev", NotesFragment.razvrstitev).apply();
            item.setChecked(true);
            osveziVse();
            return true;
        } else if (id == R.id.action_oznake) {
            prikaziDialogZaOznake();
            return true;
        } else if (id == R.id.action_izbrisi_vse) {
            prikaziDialogZaIzbrisVseh();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Prikaže dialog za potrditev izbrisa vseh zapiskov v trenutnem zavihku.
     */
    private void prikaziDialogZaIzbrisVseh() {
        int tabPos = viewPager.getCurrentItem();
        final String imeZavihka;
        final int kat;
        if (tabPos == 0) {
            imeZavihka = "vsi zapiski";
            kat = -1;
        } else {
            imeZavihka = Note.KATEGORIJE[tabPos - 1];
            kat = tabPos - 1;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Izbris zapiskov")
                .setMessage("Ali res želiš izbrisati vse zapiske v zavihku " + imeZavihka + "? Tega ni mogoče razveljaviti.")
                .setPositiveButton("Izbriši vse", (dialog, which) -> {
                    NoteStorage.izbrisiKategorijo(this, kat);
                    osveziVse();
                    Snackbar.make(koren, "Zapiski izbrisani", Snackbar.LENGTH_SHORT)
                            .setAnchorView(fab)
                            .show();
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }

    /**
     * Prikaže okno s statistiko zapiskov.
     */
    private void prikaziStatistiko() {
        ArrayList<Note> vse = NoteStorage.naloziVse(this);
        int stSola = 0, stOsebno = 0, stIdeje = 0, stPripetih = 0, skupajBesed = 0;
        Note najdaljsi = null;
        int maxBesed = -1;

        for (Note n : vse) {
            if (n.getKategorija() == 0) stSola++;
            else if (n.getKategorija() == 1) stOsebno++;
            else if (n.getKategorija() == 2) stIdeje++;

            if (n.isPripet()) stPripetih++;

            int besede = n.steviloBesed();
            skupajBesed += besede;
            if (besede > maxBesed) {
                maxBesed = besede;
                najdaljsi = n;
            }
        }

        String sporocilo = "Skupno število zapiskov: " + vse.size() + "\n" +
                "📚 Šola: " + stSola + "\n" +
                "👤 Osebno: " + stOsebno + "\n" +
                "💡 Ideje: " + stIdeje + "\n" +
                "📌 Pripeti zapiski: " + stPripetih + "\n" +
                "✍️ Skupno besed: " + skupajBesed + " " + Note.sklon(skupajBesed, "beseda", "besedi", "besede", "besed") + "\n";

        if (najdaljsi != null) {
            String naslov = (najdaljsi.getNaslov() == null || najdaljsi.getNaslov().isEmpty()) ? "Brez naslova" : najdaljsi.getNaslov();
            sporocilo += "🏆 Najdaljši zapisek: »" + naslov + "« (" + maxBesed + " " + Note.sklon(maxBesed, "beseda", "besedi", "besede", "besed") + ")";
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Statistika zapiskov")
                .setMessage(sporocilo)
                .setPositiveButton("V redu", null)
                .show();
    }

    /**
     * Izvozi vse zapiske kot združeno besedilo z ACTION_SEND.
     */
    private void izvoziZapiske() {
        ArrayList<Note> vse = NoteStorage.naloziVse(this);
        if (vse.isEmpty()) {
            Snackbar.make(koren, "Ni zapiskov za izvoz", Snackbar.LENGTH_SHORT)
                    .setAnchorView(fab)
                    .show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("MOJE BELEŽKE\n");
        sb.append("====================\n\n");

        for (Note n : vse) {
            sb.append("[").append(Note.KATEGORIJE[n.getKategorija()]).append("] ");
            sb.append(n.getNaslov().isEmpty() ? "Brez naslova" : n.getNaslov()).append("\n");
            String lepBesedilo = (n.getBesedilo() != null ? n.getBesedilo() : "")
                    .replace("[x] ", "☑ ").replace("[ ] ", "☐ ");
            sb.append(lepBesedilo).append("\n");
            sb.append("— ").append(Note.lepDatum(n.getSpremenjen())).append("\n\n");
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Moje beležke");
        intent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(intent, "Izvozi vse zapiske"));
    }

    /**
     * Prikaže okno z informacijami o aplikaciji.
     */
    private void prikaziOAplikaciji() {
        new MaterialAlertDialogBuilder(this)
                .setIcon(R.mipmap.ic_launcher_round)
                .setTitle("Beležke 1.0")
                .setMessage("Preprosta in pregledna aplikacija za upravljanje z osebnimi, šolskimi in idejnimi zapiski.\n\n" +
                        "Avtor: Maj\n" +
                        "Šola: Elektrotehniška in računalniška šola Nova Gorica\n" +
                        "Predmet: Mobilne aplikacije")
                .setPositiveButton("Zapri", null)
                .show();
    }
}
