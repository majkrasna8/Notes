package com.maj.belezke;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter za prikaz seznama kartic zapiskov v RecyclerView.
 */
public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    /**
     * Poslušalec za klik in dolg klik na kartico zapiska.
     */
    public interface OnNoteListener extends View.OnCreateContextMenuListener {
        void onNoteClick(Note zapisek);
        void onNoteLongClick(Note zapisek);
    }

    private final Context context;
    private final ArrayList<Note> zapiski = new ArrayList<>();
    private boolean prikaziKategorijo = false;
    private final OnNoteListener listener;

    public NotesAdapter(Context context, OnNoteListener listener) {
        this.context = context;
        this.listener = listener;
    }

    /**
     * Posodobi podatke v adapterju in osveži prikaz.
     */
    public void setZapiski(List<Note> novi, boolean prikaziKategorijo) {
        this.zapiski.clear();
        if (novi != null) {
            this.zapiski.addAll(novi);
        }
        this.prikaziKategorijo = prikaziKategorijo;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note n = zapiski.get(position);

        // Naslov zapiska ali "Brez naslova" za prazen naslov
        String naslov = (n.getNaslov() == null || n.getNaslov().trim().isEmpty()) ? "Brez naslova" : n.getNaslov();
        holder.txtNaslov.setText(naslov);

        // Besedilo zapiska ali skrit prikaz za prazno besedilo
        if (n.getBesedilo() == null || n.getBesedilo().trim().isEmpty()) {
            holder.txtBesedilo.setVisibility(View.GONE);
            holder.txtNapredek.setVisibility(View.GONE);
        } else if (n.isSeznam()) {
            holder.txtBesedilo.setVisibility(View.VISIBLE);
            SpannableStringBuilder ssb = new SpannableStringBuilder();
            String[] vrstice = n.getBesedilo().split("\n");
            int barvaBled = ContextCompat.getColor(context, R.color.besedilo_zapiska_2);

            for (String v : vrstice) {
                String vTrim = v.trim();
                if (vTrim.isEmpty()) continue;

                if (ssb.length() > 0) ssb.append("\n");
                int start = ssb.length();

                if (vTrim.startsWith("[x] ")) {
                    ssb.append("☑ ").append(vTrim.substring(4));
                    int end = ssb.length();
                    ssb.setSpan(new StrikethroughSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    ssb.setSpan(new ForegroundColorSpan(barvaBled), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                } else if (vTrim.startsWith("[ ] ")) {
                    ssb.append("☐ ").append(vTrim.substring(4));
                } else {
                    ssb.append(vTrim);
                }
            }
            holder.txtBesedilo.setText(ssb);

            int[] napredek = n.napredek();
            if (napredek[1] > 0) {
                holder.txtNapredek.setVisibility(View.VISIBLE);
                holder.txtNapredek.setText("✓ " + napredek[0] + "/" + napredek[1]);
            } else {
                holder.txtNapredek.setVisibility(View.GONE);
            }
        } else {
            holder.txtBesedilo.setVisibility(View.VISIBLE);
            holder.txtBesedilo.setText(n.getBesedilo());
            holder.txtNapredek.setVisibility(View.GONE);
        }

        // Ikona pripete kartice
        holder.imgPripet.setVisibility(n.isPripet() ? View.VISIBLE : View.GONE);

        // Oznake (#hashtagi)
        ArrayList<String> oznake = n.vrniOznake();
        if (oznake.isEmpty()) {
            holder.txtOznake.setVisibility(View.GONE);
        } else {
            holder.txtOznake.setVisibility(View.VISIBLE);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < oznake.size(); i++) {
                if (i > 0) sb.append("  ");
                sb.append(oznake.get(i));
            }
            holder.txtOznake.setText(sb.toString());
        }

        // Oznaka kategorije (prikazana le v zavihku "Vsi")
        if (prikaziKategorijo && n.getKategorija() >= 0 && n.getKategorija() < Note.KATEGORIJE.length) {
            holder.txtKategorija.setVisibility(View.VISIBLE);
            holder.txtKategorija.setText(Note.KATEGORIJE[n.getKategorija()]);
        } else {
            holder.txtKategorija.setVisibility(View.GONE);
        }

        // Datum spremembe
        holder.txtDatum.setText(Note.lepDatum(n.getSpremenjen()));

        // Barva kartice
        int barvaRes = Note.BARVE[n.getBarva()];
        holder.kartica.setCardBackgroundColor(ContextCompat.getColor(context, barvaRes));

        // Nastavitev klikov
        holder.itemView.setOnClickListener(v -> listener.onNoteClick(n));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onNoteLongClick(n);
            return false; // Android samodejno prikaže context meni
        });
        holder.itemView.setOnCreateContextMenuListener(listener);
    }

    @Override
    public int getItemCount() {
        return zapiski.size();
    }

    /**
     * ViewHolder za posamezno kartico zapiska.
     */
    static class NoteViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView kartica;
        TextView txtNaslov, txtBesedilo, txtOznake, txtKategorija, txtNapredek, txtDatum;
        ImageView imgPripet;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            kartica = itemView.findViewById(R.id.kartica);
            txtNaslov = itemView.findViewById(R.id.txtNaslov);
            txtBesedilo = itemView.findViewById(R.id.txtBesedilo);
            txtOznake = itemView.findViewById(R.id.txtOznake);
            txtKategorija = itemView.findViewById(R.id.txtKategorija);
            txtNapredek = itemView.findViewById(R.id.txtNapredek);
            txtDatum = itemView.findViewById(R.id.txtDatum);
            imgPripet = itemView.findViewById(R.id.imgPripet);
        }
    }
}
