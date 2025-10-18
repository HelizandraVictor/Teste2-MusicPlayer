
        package com.example.teste2.teste2.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teste2.R;
import com.example.teste2.teste2.model.Musica;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Adapter para a tela de seleção de músicas.
 * Exibe uma lista de músicas com um CheckBox em cada item.
 *
 * ✅ ATUALIZADO:
 * - Corrige o bug de clique conflitante entre a linha e o CheckBox.
 * - Usa DiffUtil para atualizações de lista mais eficientes.
 * - Ajusta os IDs dos TextView para corresponder ao item_select_music.xml.
 */
public class SelectMusicAdapter extends RecyclerView.Adapter<SelectMusicAdapter.SelectMusicViewHolder> {

    private final List<Musica> allSongs = new ArrayList<>();
    private final Set<Long> selectedSongIds = new HashSet<>();

    /**
     * Define a lista de músicas a ser exibida usando DiffUtil.
     */
    public void setSongs(List<Musica> newSongs) {
        if (newSongs == null) {
            newSongs = new ArrayList<>();
        }

        final MusicDiffCallback diffCallback = new MusicDiffCallback(this.allSongs, newSongs);
        final DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(diffCallback);

        this.allSongs.clear();
        this.allSongs.addAll(newSongs);
        diffResult.dispatchUpdatesTo(this);
    }

    /**
     * Retorna um ArrayList contendo os IDs de todas as músicas selecionadas.
     * @return Uma lista de IDs (Long).
     */
    public ArrayList<Long> getSelectedSongIds() {
        return new ArrayList<>(selectedSongIds);
    }

    @NonNull
    @Override
    public SelectMusicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_select_music, parent, false);
        return new SelectMusicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SelectMusicViewHolder holder, int position) {
        Musica currentSong = allSongs.get(position);
        holder.bind(currentSong);
    }

    @Override
    public int getItemCount() {
        return allSongs.size();
    }

    class SelectMusicViewHolder extends RecyclerView.ViewHolder {
        private final TextView textMusicTitle;
        private final TextView textMusicArtist;
        private final CheckBox checkBox;

        public SelectMusicViewHolder(@NonNull View itemView) {
            super(itemView);
            textMusicTitle = itemView.findViewById(R.id.text_music_title);
            textMusicArtist = itemView.findViewById(R.id.text_music_artist);
            checkBox = itemView.findViewById(R.id.checkbox_select_music);
        }

        public void bind(final Musica musica) {
            textMusicTitle.setText(musica.getTitle());
            textMusicArtist.setText(musica.getArtist());
            checkBox.setChecked(selectedSongIds.contains(musica.getId()));

            checkBox.setOnCheckedChangeListener(null); // Remove listener antigo
            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedSongIds.add(musica.getId());
                } else {
                    selectedSongIds.remove(musica.getId());
                }
            });

            itemView.setOnClickListener(v -> checkBox.toggle());
        }
    }

    private static class MusicDiffCallback extends DiffUtil.Callback {
        private final List<Musica> oldList;
        private final List<Musica> newList;

        MusicDiffCallback(List<Musica> oldList, List<Musica> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() { return oldList.size(); }

        @Override
        public int getNewListSize() { return newList.size(); }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            return oldList.get(oldItemPosition).getId() == newList.get(newItemPosition).getId();
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            Musica oldItem = oldList.get(oldItemPosition);
            Musica newItem = newList.get(newItemPosition);
            return Objects.equals(oldItem.getTitle(), newItem.getTitle()) &&
                    Objects.equals(oldItem.getArtist(), newItem.getArtist());
        }
    }
}