package com.example.teste2.teste2.Contrato;

import androidx.annotation.NonNull;
import com.example.teste2.teste2.model.Musica;

import java.util.List;

/**
 * Contrato para o padrão MVP (Model-View-Presenter) do Player de Música.
 * Define a interface de comunicação obrigatória entre a View e o Presenter.
 * ✅ VERSÃO FINAL E OTIMIZADA: Métodos sincronizados e sem redundância.
 */
public interface PlayerContrato {

    /**
     * Interface da View (implementada pela MainActivity).
     * Contém os métodos que o Presenter usará para atualizar a tela.
     */
    interface View {
        /**
         * Exibe os dados da música atual na tela (título, artista, duração).
         * @param musica O objeto Musica com os dados a serem exibidos.
         */
        void displayTrack(@NonNull Musica musica);

        /**
         * Atualiza a barra de progresso (SeekBar) e os textos de tempo.
         * @param currentPosition Posição atual da música em milissegundos.
         * @param duration Duração total da música em milissegundos.
         */
        void updateProgress(int currentPosition, int duration);

        /**
         * Atualiza o estado do botão de play/pause e a animação da capa.
         * @param isPlaying true se a música estiver tocando, false se pausado.
         */
        void updatePlaybackState(boolean isPlaying);

        /**
         * Atualiza o estado visual do botão de shuffle.
         * @param isEnabled true se o modo aleatório estiver ativado.
         */
        void updateShuffleState(boolean isEnabled);

        /**
         * Atualiza o estado visual do botão de repeat.
         * @param repeatMode O modo de repetição atual (NONE, ONE, ALL).
         */
        void updateRepeatState(int repeatMode);

        /**
         * Exibe uma mensagem curta para o usuário (ex: Toast).
         * @param message A mensagem a ser exibida.
         */
        void showMessage(String message);
    }

    /**
     * Interface do Presenter (implementada pelo PlayerPresenter).
     * Contém os métodos que a View usará para notificar sobre ações do usuário.
     * ✅ CORRIGIDO: Apenas os métodos realmente implementados pelo PlayerPresenter estão aqui.
     */
    interface Presenter {
        /**
         * Chamado quando o Presenter é iniciado para sincronizar a View.
         */
        void start();

        /**
         * Chamado quando a View é destruída para liberar recursos.
         */
        void destroy();

        /**
         * Chamado quando o usuário clica no botão play/pause.
         */
        void onPlayPauseClicked();

        /**
         * Chamado quando o usuário clica no botão de próxima música.
         */
        void onNextClicked();

        /**
         * Chamado quando o usuário clica no botão de música anterior.
         */
        void onPrevClicked();

        /**
         * Chamado quando o usuário clica no botão de shuffle.
         */
        void onShuffleClicked();

        /**
         * Chamado quando o usuário clica no botão de repeat.
         */
        void onRepeatClicked();

        /**
         * Chamado quando o usuário começa a arrastar a SeekBar.
         */
        void onSeekBarStarted();

        /**
         * Chamado quando o usuário solta a SeekBar.
         * @param position A posição em milissegundos para onde pular.
         */
        void onSeekBarReleased(int position);

        void onTrackSelected(List<Musica> playlist, Musica musica, int position);
    }
}
