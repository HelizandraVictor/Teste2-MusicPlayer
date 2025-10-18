// ✅ CORREÇÃO 1: Nome do pacote corrigido
package com.example.teste2.teste2.adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teste2.R;
// ✅ CORREÇÃO 2: Imports corrigidos
import com.example.teste2.teste2.model.Playlist;
import com.example.teste2.teste2.view.SelectMusicActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Adapter para exibir uma lista de Playlists em um RecyclerView.
 * ✅ VERSÃO FINAL: Chamadas de método atualizadas para getPlaylistId() e Intent corrigido.
 */
public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {

    private final List<Playlist> playlists;
    private final OnPlaylistActionsListener listener;

    /**
     * Interface para lidar com ações em um item da playlist (clique ou exclusão).
     * A Activity que hospeda o RecyclerView deve implementar isso.
     */
    public interface OnPlaylistActionsListener {
        void onPlaylistClick(Playlist playlist);
        void onDeletePlaylist(Playlist playlist);
    }

    /**
     * ✅ CORREÇÃO 3: Construtor Simplificado.
     * Recebe apenas a interface do listener e inicializa uma lista vazia.
     *
     * @param listener O listener (geralmente a Activity) para lidar com as ações.
     */
    public PlaylistAdapter(OnPlaylistActionsListener listener) {
        this.playlists = new ArrayList<>(); // Inicializa a lista interna
        this.listener = listener; // Armazena o listener
        if (listener == null) {
            throw new IllegalArgumentException("OnPlaylistActionsListener não pode ser nulo");
        }
    }

    // --- Métodos Principais do Adapter ---

    @NonNull
    @Override
    public PlaylistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_playlist, parent, false);
        return new PlaylistViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaylistViewHolder holder, int position) {
        if (playlists != null && position >= 0 && position < playlists.size()) {
            Playlist currentPlaylist = playlists.get(position);
            holder.bind(currentPlaylist, listener);
        } else {
            Log.e("PlaylistAdapter", "Posição inválida ou lista de playlists nula na posição: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return playlists != null ? playlists.size() : 0;
    }

    /**
     * Atualiza a lista de playlists exibida pelo adapter usando DiffUtil.
     * @param newPlaylists A nova lista de playlists.
     */
    public void setPlaylists(List<Playlist> newPlaylists) {
        final List<Playlist> oldList = new ArrayList<>(this.playlists);
        final List<Playlist> currentNewList = (newPlaylists != null) ? new ArrayList<>(newPlaylists) : new ArrayList<>();

        final PlaylistDiffCallback diffCallback = new PlaylistDiffCallback(oldList, currentNewList);
        final DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(diffCallback);

        this.playlists.clear();
        this.playlists.addAll(currentNewList);
        diffResult.dispatchUpdatesTo(this);
    }

    // --- ViewHolder ---
    static class PlaylistViewHolder extends RecyclerView.ViewHolder {
        private final TextView textPlaylistName;
        private final TextView textPlaylistCount;
        private final ImageView optionsMenu;

        public PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);
            textPlaylistName = itemView.findViewById(R.id.textview_playlist_name);
            textPlaylistCount = itemView.findViewById(R.id.textview_song_count);
            optionsMenu = itemView.findViewById(R.id.button_playlist_options);
        }

        public void bind(final Playlist playlist, final OnPlaylistActionsListener listener) {
            if (playlist == null || listener == null) {
                Log.w("PlaylistViewHolder", "Tentando vincular playlist ou listener nulo.");
                return;
            }

            textPlaylistName.setText(playlist.getName());
            int songCount = playlist.getSongCount();
            textPlaylistCount.setText(String.format(Locale.getDefault(), "%d %s",
                    songCount, songCount != 1 ? "músicas" : "música"));

            itemView.setOnClickListener(v -> listener.onPlaylistClick(playlist));
            optionsMenu.setOnClickListener(v -> showPopupMenu(v.getContext(), v, playlist, listener));
        }

        /**
         * Exibe o menu popup para as opções da playlist.
         */
        private void showPopupMenu(Context context, View view, Playlist playlist, OnPlaylistActionsListener listener) {
            if (context == null || view == null || playlist == null || listener == null) return;

            PopupMenu popup = new PopupMenu(context, view);
            popup.getMenuInflater().inflate(R.menu.menu_playlist_item, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.action_add_songs_to_playlist) {
                    Intent intent = new Intent(context, SelectMusicActivity.class);
                    // ✅ CORRIGIDO: Usa getPlaylistId() e passa também o nome da playlist.
                    intent.putExtra(SelectMusicActivity.EXTRA_PLAYLIST_ID, playlist.getPlaylistId());
                    intent.putExtra(SelectMusicActivity.EXTRA_PLAYLIST_NAME, playlist.getName());
                    context.startActivity(intent);
                    return true;

                } else if (itemId == R.id.action_delete_playlist) {
                    new AlertDialog.Builder(context)
                            .setTitle("Apagar Playlist")
                            .setMessage("Tem certeza que deseja apagar a playlist '" + playlist.getName() + "'? Esta ação não pode ser desfeita.")
                            .setIcon(R.drawable.ic_delete_alert)
                            .setPositiveButton("Apagar", (dialog, which) -> {
                                listener.onDeletePlaylist(playlist);
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                    return true;
                }
                return false;
            });
            popup.show();
        }
    }

    // --- DiffUtil Callback ---
    private static class PlaylistDiffCallback extends DiffUtil.Callback {
        private final List<Playlist> oldList;
        private final List<Playlist> newList;

        PlaylistDiffCallback(@NonNull List<Playlist> oldList, @NonNull List<Playlist> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() { return oldList.size(); }

        @Override
        public int getNewListSize() { return newList.size(); }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            Playlist oldItem = oldList.get(oldItemPosition);
            Playlist newItem = newList.get(newItemPosition);
            // ✅ CORRIGIDO: Comparando pelo método correto getPlaylistId().
            return oldItem != null && newItem != null && oldItem.getPlaylistId() == newItem.getPlaylistId();
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            Playlist oldItem = oldList.get(oldItemPosition);
            Playlist newItem = newList.get(newItemPosition);
            if (oldItem == null || newItem == null) return false;
            return Objects.equals(oldItem.getName(), newItem.getName()) &&
                    oldItem.getSongCount() == newItem.getSongCount();
        }
    }
}
