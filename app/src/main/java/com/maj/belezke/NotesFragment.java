package com.maj.belezke;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;

/**
 * Fragment za prikaz enega zavihka s seznami zapiskov.
 */
public class NotesFragment extends Fragment {

    // Statične (skupne) spremenljivke za iskanje, razvrščanje in način prikaza
    public static String iskanje = "";
    public static String oznaka = "";
    public static int razvrstitev = NoteStorage.RAZVRSTI_NAJNOVEJSI;
    public static boolean mreza = false;

    private int kategorija = -1; // -1 = Vsi, 0 = Šola, 1 = Osebno, 2 = Ideje
    private RecyclerView recyclerView;
    private LinearLayout prazno;
    private TextView txtPrazno;
    private NotesAdapter adapter;
    private Note izbranZapisek;
    private boolean zadnjaMreza = false;

    /**
     * Ustvari novo instanco fragmenta z podano kategorijo.
     */
    public static NotesFragment newInstance(int kategorija) {
        NotesFragment fragment = new NotesFragment();
        Bundle args = new Bundle();
        args.putInt("kategorija", kategorija);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            kategorija = getArguments().getInt("kategorija", -1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerView);
        prazno = view.findViewById(R.id.prazno);
        txtPrazno = view.findViewById(R.id.txtPrazno);

        adapter = new NotesAdapter(requireContext(), new NotesAdapter.OnNoteListener() {
            @Override
            public void onNoteClick(Note zapisek) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).odpriUrejevalnik(zapisek.getId(), kategorija);
                }
            }

            @Override
            public void onNoteLongClick(Note zapisek) {
                izbranZapisek = zapisek;
            }

            @Override
            public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
                if (izbranZapisek != null && getActivity() != null) {
                    getActivity().getMenuInflater().inflate(R.menu.context_menu, menu);
                    String naslov = (izbranZapisek.getNaslov() == null || izbranZapisek.getNaslov().trim().isEmpty())
                            ? "Zapisek" : izbranZapisek.getNaslov();
                    menu.setHeaderTitle(naslov);

                    MenuItem itemPripni = menu.findItem(R.id.action_pripni);
                    if (itemPripni != null) {
                        itemPripni.setTitle(izbranZapisek.isPripet() ? "Odpni" : "Pripni na vrh");
                    }
                }
            }
        });

        zadnjaMreza = !mreza;
        osvezi();
    }

    @Override
    public void onResume() {
        super.onResume();
        osvezi();
    }

    /**
     * Osveži podatke in postavitev v RecyclerView.
     */
    public void osvezi() {
        if (getView() == null || !isAdded()) {
            return;
        }

        // LayoutManager zamenjaj SAMO, če se je način prikaza spremenil
        if (zadnjaMreza != mreza || recyclerView.getLayoutManager() == null) {
            zadnjaMreza = mreza;
            if (mreza) {
                recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
            } else {
                recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
            }
        }

        ArrayList<Note> seznam = NoteStorage.vrni(requireContext(), kategorija, iskanje, oznaka, razvrstitev);
        adapter.setZapiski(seznam, kategorija == -1);
        recyclerView.setAdapter(adapter);

        if (seznam.isEmpty()) {
            prazno.setVisibility(View.VISIBLE);
            if (iskanje != null && !iskanje.trim().isEmpty()) {
                txtPrazno.setText("Ni zadetkov za »" + iskanje + "«.");
            } else if (oznaka != null && !oznaka.trim().isEmpty()) {
                txtPrazno.setText("Ni zapiskov z oznako " + oznaka + ".");
            } else {
                txtPrazno.setText("Tukaj še ni zapiskov.\nKlikni »Nov zapisek« in dodaj prvega.");
            }
        } else {
            prazno.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        // Ker ViewPager2 drži več fragmentov hkrati, odgovori samo trenutno viden zavihek
        if (!isResumed() || izbranZapisek == null) {
            return false;
        }

        int id = item.getItemId();
        if (id == R.id.action_uredi) {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).odpriUrejevalnik(izbranZapisek.getId(), kategorija);
            }
            return true;
        } else if (id == R.id.action_pripni) {
            izbranZapisek.setPripet(!izbranZapisek.isPripet());
            NoteStorage.shrani(requireContext(), izbranZapisek);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).osveziVse();
            }
            return true;
        } else if (id == R.id.action_barva) {
            prikaziDialogZaBarvo(izbranZapisek);
            return true;
        } else if (id == R.id.action_podvoji) {
            Note kopija = izbranZapisek.kopija(NoteStorage.novId());
            String novNaslov = (izbranZapisek.getNaslov() == null || izbranZapisek.getNaslov().isEmpty())
                    ? "Kopija" : izbranZapisek.getNaslov() + " (kopija)";
            kopija.setNaslov(novNaslov);
            NoteStorage.shrani(requireContext(), kopija);
            Toast.makeText(requireContext(), "Zapisek podvojen", Toast.LENGTH_SHORT).show();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).osveziVse();
            }
            return true;
        } else if (id == R.id.action_deli) {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, izbranZapisek.getNaslov());
            String besedilo = (izbranZapisek.getBesedilo() != null ? izbranZapisek.getBesedilo() : "")
                    .replace("[x] ", "☑ ").replace("[ ] ", "☐ ");
            intent.putExtra(Intent.EXTRA_TEXT, izbranZapisek.getNaslov() + "\n\n" + besedilo);
            startActivity(Intent.createChooser(intent, "Deli zapisek"));
            return true;
        } else if (id == R.id.action_kopiraj) {
            ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                String besedilo = (izbranZapisek.getBesedilo() != null ? izbranZapisek.getBesedilo() : "")
                        .replace("[x] ", "☑ ").replace("[ ] ", "☐ ");
                String vsebina = izbranZapisek.getNaslov() + "\n" + besedilo;
                ClipData clip = ClipData.newPlainText("Zapisek", vsebina);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(requireContext(), "Kopirano v odložišče", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.action_izbrisi) {
            prikaziDialogZaIzbris(izbranZapisek);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void prikaziDialogZaBarvo(Note zapisek) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Izberi barvo")
                .setSingleChoiceItems(Note.IMENA_BARV, zapisek.getBarva(), (dialog, which) -> {
                    zapisek.setBarva(which);
                    NoteStorage.shrani(requireContext(), zapisek);
                    dialog.dismiss();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).osveziVse();
                    }
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }

    private void prikaziDialogZaIzbris(Note zapisek) {
        String naslov = (zapisek.getNaslov() == null || zapisek.getNaslov().isEmpty()) ? "brez naslova" : zapisek.getNaslov();
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Izbris zapiska")
                .setMessage("Ali res želiš izbrisati zapisek »" + naslov + "«?")
                .setPositiveButton("Izbriši", (dialog, which) -> {
                    NoteStorage.izbrisi(requireContext(), zapisek.getId());
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).pokaziRazveljavi(zapisek);
                    }
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }
}
