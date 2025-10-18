package com.example.teste2.teste2.service;

/**
 * Classe Singleton simples para "segurar" a instância global do MusicService.
 * Isso permite que outras Activities (como a MusicListActivity) se comuniquem
 * com o serviço que já está em execução e vinculado à MainActivity, sem
 * a necessidade de se vincularem (bind) a ele também.
 *
 * ✅ VERSÃO FINAL: Funcional e essencial para o fluxo de usuário definido.
 */
public class MusicServiceHolder {

    // A variável estática que vai guardar a única instância do nosso serviço.
    private static MusicService instance;

    /**
     * Método estático para obter a instância do serviço que está em execução.
     * @return A instância do MusicService, ou null se o serviço não estiver em execução.
     */
    public static MusicService getInstance() {
        return instance;
    }

    /**
     * Método estático usado pelo MusicService para se registrar
     * quando ele é criado e se desregistrar quando é destruído.
     * @param service A instância do MusicService (this) ou null.
     */
    public static void setInstance(MusicService service) {
        instance = service;
    }
}
