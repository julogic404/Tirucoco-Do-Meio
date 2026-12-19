# Changelog

Todas as alterações relevantes deste projeto ficam registadas neste ficheiro.

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o projeto usa [Versionamento Semântico](https://semver.org/lang/pt-BR/) (`X.Y.Z`).

## [Não lançado]

Nada por agora.

## [1.0.1] - AAAA-MM-DD

### Adicionado
- **Como jogar** no ecrã Sobre, a explicar o objetivo do jogo e as linhas que valem (`|`, `—`, `\`, `/`).
- Botão **Verificar atualizações** no Sobre, a seguir ao GitHub, com a resposta na própria janela (já tem a versão mais recente, erro, ou atualização disponível).
- Fundo de ecrã **Auto**, que usa o fundo que combina com o tabuleiro escolhido. Passa a ser o valor por omissão.
- Regra de início de partida: **quem ganha começa a partida seguinte**. Depois de um empate, a vez de começar alterna.
- **Idioma por app** (Android 13 ou superior): o idioma pode ser mudado nas definições do sistema e o nome da app na lista de apps acompanha-o.
- Nome da app em inglês: **Poop Outta Middle**.
- Workflow `apk.yml`, que gera só o APK assinado, sem o AAB.
- Ficheiros `LICENSE` (Apache 2.0), `README`, `CHANGELOG`, `CONTRIBUTING`, `SECURITY` e `CODE_OF_CONDUCT`.
- Cabeçalho de licença Apache 2.0 e crédito a JuLogic 404 em todos os ficheiros de código, recursos e configuração aplicáveis.

### Alterado
- Todo o código passou para português: classes, ficheiros, pacotes (`adaptadores`, `modelos`), layouts, drawables XML, animações, ids de views, chaves de textos, cores, dimensões, estilos, `res/xml`, fontes, funções e variáveis. A tabela completa está em `MAPEAMENTO.md`.
- O idioma escolhido dentro da app passa a usar o mecanismo oficial do AppCompat e fica guardado entre execuções.

### Corrigido
- **Splash** saltada quando as animações do sistema estavam desligadas ou o poupar-bateria estava ativo. O tempo mínimo passou a ser medido pelo relógio do sistema.
- A **verificação de atualizações** falhava em silêncio. Agora indica o motivo (sem internet, JSON inválido, `apk_url` em falta) e tenta de novo quando falha.
- O idioma escolhido dentro da app voltava ao do sistema ao fechar e reabrir.
- **Barras de progresso das conquistas** já vinham preenchidas (nível 1 contava como 1 de 5, 10 e 20; os itens grátis contavam em "Colecionador" e "Mil caras"). Agora começam vazias e só contam o que foi ganho.

## [1.0.0] - AAAA-MM-DD

### Adicionado
- Primeira versão pública: tabuleiro 3 × 3 com 3 peças por jogador e vitória por linhas que passam pelo centro.
- Modos de jogo: contra o computador (Fácil, Normal, Difícil e Mestre), 2 jogadores no mesmo dispositivo e 2 jogadores por Bluetooth ou Wi-Fi Direct.
- Níveis e XP, conquistas e missões diárias e semanais.
- Estilos de peças, 10 estilos de tabuleiro, 10 fundos de ecrã e câmara ajustável.
- Efeitos sonoros, música de fundo, português e inglês.
- Atualizações dentro da app, com verificação de SHA-256 e de assinatura.

[Não lançado]: ../../compare/v1.0.1...HEAD
[1.0.1]: ../../compare/v1.0.0...v1.0.1
[1.0.0]: ../../releases/tag/v1.0.0
