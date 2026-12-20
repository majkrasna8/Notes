package com.maj.belezke;

import android.content.Context;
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
        } else {
            holder.txtBesedilo.setVisibility(View.VISIBLE);
            holder.txtBesedilo.setText(n.getBesedilo());
        }

        // Ikona pripete kartice
        holder.imgPripet.setVisibility(n.isPripet() ? View.VISIBLE : View.GONE);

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
        TextView txtNaslov, txtBesedilo, txtKategorija, txtDatum;
        ImageView imgPripet;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            kartica = itemView.findViewById(R.id.kartica);
            txtNaslov = itemView.findViewById(R.id.txtNaslov);
            txtBesedilo = itemView.findViewById(R.id.txtBesedilo);
            txtKategorija = itemView.findViewById(R.id.txtKategorija);
            txtDatum = itemView.findViewById(R.id.txtDatum);
            imgPripet = itemView.findViewById(R.id.imgPripet);
        }
    }
}
