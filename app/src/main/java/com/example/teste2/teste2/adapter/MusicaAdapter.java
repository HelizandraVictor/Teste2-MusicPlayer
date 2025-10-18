package com.example.teste2.teste2.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView; // ✅ 1. Importar ImageView
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide; // ✅ 2. Importar Glide
import com.example.teste2.R;
import com.example.teste2.teste2.model.Musica;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Adapter para exibir uma lista de músicas no RecyclerView.
 * ✅ VERSÃO ATUALIZADA: Implementa Glide para capas de álbum.
 */
public class MusicaAdapter extends ListAdapter<Musica, MusicaAdapter.MusicaViewHolder> {

    private OnMusicClickListener clickListener;
    private OnMusicOptionsListener optionsListener;

    public interface OnMusicClickListener {
        void onMusicClick(Musica musica, int position);
    }

    public interface OnMusicOptionsListener {
        void onMusicOptionsClicked(View view, Musica musica);
    }

    public MusicaAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnMusicClickListener(OnMusicClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnMusicOptionsListener(OnMusicOptionsListener listener) {
        this.optionsListener = listener;
    }

    @NonNull
    @Override
    public MusicaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_musica, parent, false);
        return new MusicaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MusicaViewHolder holder, int position) {
        Musica musica = getItem(position);
        if (musica != null) {
            holder.bind(musica);
        }
    }

    // Métodos de compatibilidade (que as suas Activities usam)
    public void atualizarLista(List<Musica> novaLista) {
        submitList(novaLista);
    }

    public List<Musica> getListaDeMusicas() {
        return getCurrentList();
    }


    // --- ViewHolder ---

    class MusicaViewHolder extends RecyclerView.ViewHolder {
        private final TextView textTitle;
        private final TextView textArtist;
        private final TextView textDuracao;
        private final View optionsView;
        private final ImageView imageAlbumArt; // ✅ 3. NOVA VARIÁVEL

        MusicaViewHolder(@NonNull View itemView) {
            super(itemView);

            textTitle = itemView.findViewById(R.id.textTituloMusica);
            textArtist = itemView.findViewById(R.id.textArtistaMusica);
            textDuracao = itemView.findViewById(R.id.textDuracao);
            optionsView = itemView.findViewById(R.id.button_song_options);
            // ✅ 4. INICIALIZAR A VIEW (com o ID do XML)
            imageAlbumArt = itemView.findViewById(R.id.image_album_art_item);
        }

        void bind(final Musica musica) {
            // Define os textos
            if (textTitle != null) {
                textTitle.setText(musica.getTitle() != null ? musica.getTitle() : "Título desconhecido");
            }
            if (textArtist != null) {
                textArtist.setText(musica.getArtist() != null ? musica.getArtist() : "Artista desconhecido");
            }
            if (textDuracao != null) {
                textDuracao.setText(formatDuration(musica.getDuration()));
            }

            // --- ✅ 5. LÓGICA DO GLIDE ---
            if (imageAlbumArt != null) {
                Glide.with(itemView.getContext())
                        .load(musica.getAlbumArtUri()) // Usa o método helper do Musica.java
                        .placeholder(R.drawable.default_album_art) // Imagem padrão
                        .error(R.drawable.default_album_art) // Imagem de falha
                        .centerCrop()
                        .into(imageAlbumArt);
            }
            // --- Fim do Glide ---

            // --- Listeners (sem alteração) ---
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    int currentPosition = getBindingAdapterPosition();
                    if (currentPosition != RecyclerView.NO_POSITION) {
                        clickListener.onMusicClick(getItem(currentPosition), currentPosition);
                    }
                }
            });

            if (optionsView != null) {
                if (optionsListener != null) {
                    optionsView.setVisibility(View.VISIBLE);
                    optionsView.setOnClickListener(v -> {
                        int currentPosition = getBindingAdapterPosition();
                        if (currentPosition != RecyclerView.NO_POSITION) {
                            optionsListener.onMusicOptionsClicked(v, getItem(currentPosition));
                        }
                    });
                } else {
                    optionsView.setVisibility(View.GONE);
                }
            }
        }
    }

    // --- Métodos Auxiliares (sem alteração) ---

    private String formatDuration(Long durationMs) {
        if (durationMs == null || durationMs <= 0) {
            return "0:00";
        }
        long totalSeconds = durationMs / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    private static final DiffUtil.ItemCallback<Musica> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Musica>() {
                @Override
                public boolean areItemsTheSame(@NonNull Musica oldItem, @NonNull Musica newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Musica oldItem, @NonNull Musica newItem) {
                    return Objects.equals(oldItem.getTitle(), newItem.getTitle()) &&
                            Objects.equals(oldItem.getArtist(), newItem.getArtist()) &&
                            Objects.equals(oldItem.getDuration(), newItem.getDuration());
                }
            };
}