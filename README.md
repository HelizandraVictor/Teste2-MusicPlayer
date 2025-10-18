Relatório do Projeto: Leitor de Música Avançado para Android
Este documento serve como o README oficial e o relatório técnico detalhado do projeto do Leitor de Música para Android. Ele descreve a arquitetura da solução, as bibliotecas utilizadas e os desafios de implementação encontrados.

Visão Geral do Projeto
O objetivo deste projeto foi desenvolver um leitor de música nativo para Android, focado não apenas na reprodução de mídia local, mas também na gestão de dados do utilizador (playlists) e na integração de serviços web de terceiros (reconhecimento de música).
 Funcionalidades Implementadas
Leitor de Mídia Completo: Funcionalidade padrão de Play, Pause, Próxima, Anterior, modo Aleatório (Shuffle) e Repetição .

Serviço em Segundo Plano: Utiliza um MediaBrowserServiceCompat para garantir que a música continue a tocar mesmo quando a aplicação está minimizada ou o ecrã está desligado.

Controlo Nativo do Sistema: Integra-se com o MediaSessionCompat para exibir controlos de mídia na notificação e no ecrã de bloqueio.

Gestão de Biblioteca: Faz a varredura (scan) do MediaStore do dispositivo para encontrar todos os ficheiros de áudio, com filtros para excluir áudios de voz (ex: WhatsApp Voice Notes).

Sistema de Playlists (Room DB): Permite ao utilizador:

Criar e apagar playlists.

Adicionar músicas do dispositivo a qualquer playlist.

Remover músicas de uma playlist específica.

Visualizar as músicas dentro de cada playlist.

Reconhecimento de Música (ACRCloud): Uma funcionalidade "Descobrir" (semelhante ao Shazam) que utiliza o microfone para gravar o som ambiente e identificar a música que está a tocar.

Interface Reativa:

Utiliza RecyclerView com ListAdapter para uma exibição eficiente e animada das listas.

Carregamento de capas de álbum em tempo real usando a biblioteca Glide.

Animação de capa de álbum rotativa durante a reprodução.

1. Relatório de Arquitetura
Para responder aos diferentes desafios da aplicação, foi implementada uma arquitetura híbrida, combinando os pontos fortes do MVP (Model-View-Presenter) e do MVVM (Model-View-ViewModel).

A. Model-View-Presenter (MVP) para o Player Principal
A tela principal do leitor (MainActivity), que controla a reprodução em tempo real, foi implementada com MVP.

Justificativa da Escolha: A UI do player tem um estado complexo e de alta frequência (a SeekBar atualiza a cada segundo, os botões play/pause mudam instantaneamente, o título da música troca). Usar MVP permite isolar esta lógica complexa de estado num Presenter.

Componentes:

Model (Modelo): O MusicService. Ele é a "fonte da verdade" absoluta. Gere o MediaPlayer e a fila de reprodução, e não tem nenhuma referência à MainActivity.

View (Visão): A MainActivity. A sua única responsabilidade é ser "burra" (dumb). Ela implementa PlayerContrato.View e só faz duas coisas:

Reagir: Atualiza a tela apenas quando o Presenter manda (ex: view.displayTrack(...), view.updateProgress(...)).

Reportar: Avisa o Presenter quando o utilizador clica em algo (ex: presenter.onPlayPauseClicked()).

Presenter (Apresentador): O PlayerPresenter. Este é o "cérebro" da UI do player. Ele liga a View ao Modelo e faz toda a lógica de apresentação.

Recebe comandos da View (ex: "utilizador clicou em next").

Dá ordens ao Modelo (ex: musicService.playNext()).

Inicia um Handler (loop) que, a cada segundo, consulta o Modelo (musicService.getCurrentPosition()) e manda a View atualizar a SeekBar (view.updateProgress(...)).

B. Model-View-ViewModel (MVVM) para Gestão de Dados
Para todas as outras telas (PlaylistActivity, PlaylistDetailsActivity, MusicListActivity), foi usada a arquitetura MVVM com componentes do Android Jetpack.

Justificativa da Escolha: Estas telas são "data-driven" (orientadas a dados). Elas simplesmente exibem listas que vêm de uma base de dados. O MVVM com LiveData é a arquitetura padrão e mais robusta para isto.

Componentes:

Model (Modelo): A base de dados Room (AppDatabase) e os Repositórios (MusicRepository, PlaylistRepository). O repositório é a única fonte de dados para o resto da app, escondendo a complexidade de onde os dados vêm (seja do MediaStore do Android ou da base de dados Room).

View (Visão): As Activities (ex: PlaylistActivity). A sua única responsabilidade é observar o ViewModel.

ViewModel (Visor-Modelo): O PlaylistViewModel e o MusicViewModel. O ViewModel expõe os dados para a View através de LiveData. Quando a PlaylistActivity é criada, ela "subscreve" ao playlistViewModel.getAllPlaylists(). Quando uma nova playlist é adicionada à base de dados, o LiveData notifica a PlaylistActivity automaticamente, que redesenha a lista.

2. Estrutura Organizada do Código-Fonte
O código-fonte no pacote com.example.teste2.teste2 foi organizado por funcionalidade para seguir os princípios de arquitetura limpa:

com.example.teste2.teste2
│
├── adapter/          (Adaptadores para os RecyclerViews)
│   ├── MusicaAdapter.java
│   └── PlaylistAdapter.java
│
├── Contrato/         (Interfaces/Contratos do padrão MVP)
│   └── PlayerContrato.java
│
├── database/         (Componentes da Base de Dados Room)
│   ├── AppDatabase.java
│   ├── MusicaDao.java
│   └── PlaylistDao.java
│
├── model/            (Entidades de dados / Tabelas do Room)
│   ├── Musica.java
│   ├── Playlist.java
│   └── PlaylistMusicaCrossRef.java
│
├── Presenter/        (Lógica de apresentação do MVP)
│   └── PlayerPresenter.java
│
├── repository/       (Repositórios - Abstração da fonte de dados)
│   ├── MusicRepository.java
│   └── PlaylistRepository.java
│
├── service/          (Serviços de background para áudio)
│   ├── MusicService.java
│   └── MusicServiceHolder.java
│
├── view/             (Activities e Fragments - A camada de UI)
│   ├── CreatePlaylistDialogFragment.java
│   ├── MainActivity.java
│   ├── MusicListActivity.java
│   ├── PlaylistActivity.java
│   ├── PlaylistDetailsActivity.java
│   └── SelectMusicActivity.java
│
└── viewmodel/        (ViewModels do padrão MVVM)
    ├── MusicViewModel.java
    └── PlaylistViewModel.java
3. Relatório de Bibliotecas e Tecnologias
Para construir a aplicação, foram utilizadas as seguintes bibliotecas-chave:

Android Jetpack - Room:

Propósito: Biblioteca de persistência de dados. Utilizada para criar e gerir a base de dados SQLite local que armazena todas as playlists (Playlist), as músicas (Musica) e a tabela de relação N-para-N entre elas (PlaylistMusicaCrossRef).

Android Jetpack - ViewModel & LiveData:

Propósito: Componentes centrais da arquitetura MVVM. O ViewModel armazena os dados da UI de forma consciente do ciclo de vida (sobrevivendo a rotações de ecrã), e o LiveData é usado como um "observador" que atualiza a UI automaticamente quando os dados na base de dados mudam.

Android Jetpack - MediaBrowserServiceCompat & MediaSessionCompat:

Propósito: A espinha dorsal do leitor de música. O MediaBrowserServiceCompat permite que a música toque num serviço separado em segundo plano (background). O MediaSessionCompat comunica com o sistema Android para exibir e controlar a reprodução a partir da notificação e do ecrã de bloqueio.

Glide (com.github.bumptech.glide):

Propósito: Carregamento e cache de imagens. Foi usada para carregar as capas dos álbuns (via albumId e ContentUris) de forma assíncrona e eficiente, evitando que a UI "congele" ao tentar carregar imagens pesadas.

ACRCloud SDK (Ficheiro .jar local):

Propósito: Biblioteca de terceiros para reconhecimento de música. Foi usada para implementar a funcionalidade "Descobrir", que utiliza o microfone, grava um trecho de áudio, envia para os servidores do ACRCloud e recebe uma resposta em JSON com os metadados da música.

AndroidX AppCompat, Material Components, RecyclerView:

Propósito: Bibliotecas padrão de UI do Android para criar as listas (RecyclerView com ListAdapter), os layouts responsivos (ConstraintLayout) e os componentes visuais como botões, barras de ferramentas e diálogos (AlertDialog).

4. Relatório de Dificuldades Encontradas
Durante o desenvolvimento, vários desafios técnicos significativos foram encontrados.

4.1. Dificuldade: FOREIGN KEY constraint failed (Falha ao Salvar Playlists)
Problema: Ao tentar adicionar músicas a uma playlist, a operação falhava silenciosamente. O Toast de sucesso era exibido, mas as músicas não apareciam na PlaylistDetailsActivity. O logcat mostrava um SQLiteConstraintException.

Causa: A tabela Musica estava definida com @PrimaryKey(autoGenerate = true). O MusicRepository carregava as músicas do MediaStore (ex: ID 1000777341), mas o Room ignorava esse ID e gerava um novo ID interno (ex: 1). Quando o PlaylistRepository tentava ligar a Playlist ID: 1 à Musica ID: 1000777341 (o ID que vinha da seleção), a base de dados falhava, pois a música com ID 1000777341 não existia na tabela Musica.

Solução:

A entidade Musica foi alterada para @PrimaryKey(autoGenerate = false).

O MusicRepository foi modificado para capturar o MediaStore.Audio.Media._ID e usar musica.setId(id) antes de salvar no Room.

Foi obrigatório desinstalar a app do dispositivo para apagar a base de dados antiga e corrompida. Após a reinstalação, o Room criou a nova base de dados com a estrutura correta.

4.2. Dificuldade: Crash Crítico de ANR (Application Not Responding)
Problema: A aplicação congelava e sofria um "Application Not Responding" (ANR) cerca de 5 a 10 segundos após ser iniciada, tornando-a inutilizável.

Causa: O MusicService era iniciado usando ContextCompat.startForegroundService(). Esta função exige que o serviço chame startForeground() (para mostrar uma notificação) dentro de 5 segundos. O código estava a esperar que uma música fosse selecionada para, só então, construir a notificação e chamar startForeground(), o que era tarde demais.

Solução: O MusicService foi modificado. No método onCreate(), uma notificação "placeholder" (vazia, apenas com o título "Serviço de música em execução") é criada e startForeground() é chamado imediatamente. Mais tarde, quando uma música é selecionada, essa mesma notificação é atualizada (NotificationManager.notify()) com os detalhes e a capa da música.

4.3. Dificuldade: UI do Player Não Sincronizada
Problema: Ao clicar numa música na lista (RecyclerView) da MainActivity, a música começava a tocar, mas o TextView do título, o nome do artista e a SeekBar não atualizavam.

Causa: Violação da arquitetura MVP. A MainActivity (View), ao receber o clique na lista, estava a falar diretamente com o MusicService (Model), contornando o PlayerPresenter. O Presenter, que controla o loop de atualização da UI, não sabia que a música tinha mudado.

Solução: O fluxo foi refeito para respeitar o MVP:

O PlayerContrato.Presenter foi atualizado com um novo método: onTrackSelected(List<Musica> playlist, Musica musica, int position).

A MainActivity, ao receber o clique (onMusicItemClick), agora apenas chama presenter.onTrackSelected(...).

O PlayerPresenter recebe este comando e faz o seu trabalho: manda o MusicService tocar a nova música e, imediatamente, manda a MainActivity atualizar a UI com view.displayTrack(musica).

4.4. Dificuldade: Conflito de SDK (ACRCloud) e Nomes de Pacote
Problema: A app sofria crashes aleatórios, incluindo NullPointerException e IllegalStateException. Os métodos do SDK do ACRCloud (ex: getMusicList) não eram encontrados.

Causa: Inconsistência nos nomes dos pacotes (ex: ...teste2.view vs ...teste2.teste2.view). Além disso, a implementação do IACRCloudListener estava incorreta, pois a versão do SDK (1.3.30) esperava um onResult(ACRCloudResult result) e não onResult(String result), como muitas documentações online sugeriam.

Solução:

Foi feita uma refatoração completa para padronizar todo o código-fonte (pacotes, import statements) e o AndroidManifest.xml para usar a estrutura com.example.teste2.teste2.*.

O método onResult foi corrigido para aceitar ACRCloudResult e, dentro dele, extrair o JSON manualmente usando result.getResult().

Como Compilar e Executar
Clonar o Repositório:

Bash

git clone [URL-DO-SEU-REPOSITORIO-AQUI]
Abrir no Android Studio:

Abra o projeto no Android Studio.

O Gradle irá sincronizar e descarregar as dependências (como Glide, Room, etc.).

Adicionar Dependências Locais (Obrigatório):

Este projeto usa um ficheiro .jar local para o ACRCloud.

Certifique-se de que o ficheiro acrcloud-universal-sdk-1.3.30.jar está na pasta app/libs.

Certifique-se de que as pastas jniLibs (com os ficheiros .so) estão em app/src/main/.

Configurar Chaves da API (Obrigatório):

Para a funcionalidade de reconhecimento de música funcionar, você precisa de chaves do ACRCloud.

Abra o ficheiro: app/src/main/java/com/example/teste2/teste2/view/MainActivity.java.

Encontre o método configurarACRCloud() (per_to da linha 420).

Insira as suas credenciais:

Java

private void configurarACRCloud() {
    this.mConfig = new ACRCloudConfig();
    this.mConfig.host = "SEU_HOST_AQUI"; // <-- Substitua isto
    this.mConfig.accessKey = "SUA_ACCESS_KEY_AQUI"; // <-- Substitua isto
    this.mConfig.accessSecret = "SEU_ACCESS_SECRET_AQUI"; // <-- Substitua isto
    // ... (o resto do método)
}
Compilar e Executar:

Aperte Run no Android Studio para instalar a app no seu emulador ou dispositivo.

